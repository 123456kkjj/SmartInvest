<template>
    <div class="container">
        <div class="outline-box" ref="boxRef">
            <!-- 联动虚线层 -->
            <svg class="link-svg" v-show="page.line.show">
                <path v-if="page.line.d1" class="link-path" :class="[page.line.moving && 'no-anim']" :d="page.line.d1" :style="{ d: `path('${page.line.d1}')` }" />
                <path v-if="page.line.d2" class="link-path" :class="[page.line.moving && 'no-anim']" :d="page.line.d2" :style="{ d: `path('${page.line.d2}')` }" />
            </svg>
            <!-- 左侧：招标文件 / 关键信息抽取 -->
            <div class="panel left-panel" :style="leftPanelStyle">
                <div class="left-tabs">
                    <div class="left-tab" v-for="tab in page.leftTabs" :key="tab.value"
                        :class="[page.leftTab === tab.value && 'active']"
                        @click="switchLeftTab(tab.value)">
                        <img class="tab-icon" :src="tab.icon" alt="" />
                        <span>{{ tab.label }}</span>
                    </div>
                </div>
                <div class="panel-body" ref="leftBodyRef" @scroll="onPanelScroll">
                    <!-- 招标文件：原文件（pdf/word/txt/图片 原始渲染，非解析后文本） -->
                    <template v-if="page.leftTab === 'file'">
                        <div class="table-title">招标文件</div>
                        <div class="file-origin" v-loading="page.fileLoading">
                            <template v-if="page.fileType === 'pdf'">
                                <div class="pdf-page" v-for="item in page.numPages" :key="item"
                                    :class="[isPdfPageActive(item) && 'region-active']">
                                    <pdf :src="page.fileUrl" :page="item" style="width:100%"></pdf>
                                    <!-- 当前联动卡片命中文本的高亮框 -->
                                    <div v-if="activePdfMark && activePdfMark.page === item" class="pdf-hit-mark" :style="pdfMarkStyle(activePdfMark)"></div>
                                    <!-- 虚线联动锚点：定位到命中卡片标题的文本位置 -->
                                    <span v-for="cid in pdfCardsOnPage(item)" :key="cid" class="line-anchor" :data-left-key="cid" :style="pdfAnchorStyle(cid)"></span>
                                </div>
                            </template>
                            <div v-else-if="page.fileType === 'word'" ref="wordRef" class="word-preview"></div>
                            <div v-else-if="page.fileType === 'txt'" class="file-text">
                                <p v-for="(para, pi) in txtParas" :key="pi" class="file-para"
                                    :data-left-key="txtParaCardMap[pi] || null"
                                    :class="[txtParaCardMap[pi] && txtParaCardMap[pi] === page.activeBasisId && 'region-active']">{{ para }}</p>
                            </div>
                            <img v-else-if="page.fileType === 'image'" class="doc-img" :src="page.fileUrl" alt="招标文件原文" />
                            <div v-else class="extract-empty">暂无招标文件原文</div>
                        </div>
                    </template>
                    <!-- 关键信息抽取：第2步抽取内容（含手动编辑/插入） -->
                    <template v-else>
                        <div class="table-title">关键信息抽取</div>
                        <template v-if="extractSections.length">
                            <div class="kv-section" v-for="(sec, si) in extractSections" :key="si">
                                <div class="kv-sec-title">{{ sec.tabLabel }} · {{ sec.title }}</div>
                                <div class="kv-row" v-for="row in sec.rows" :key="row.key"
                                    :data-left-key="row.cardId || null"
                                    :class="[row.cardId && row.cardId === page.activeBasisId && 'region-active']">
                                    <span class="kv-label">{{ row.label }}</span>
                                    <span class="kv-value">{{ row.value }}</span>
                                </div>
                            </div>
                        </template>
                        <div v-else class="extract-empty">暂无关键信息抽取内容</div>
                    </template>
                </div>
            </div>
            <!-- 分栏拖拽：拖动调整左栏宽度，双击复位 -->
            <div class="col-resizer" :class="[{ disabled: !cols.canResize, dragging: cols.dragging === 'left' }]" title="拖动调整栏宽，双击复位"
                @mousedown="startResize('left', $event)" @dblclick="resetResize"></div>
            <!-- 中间：响应依据 -->
            <div class="panel mid-panel" :style="midPanelStyle">
                <div class="panel-title">
                    <svg class="title-icon" viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M20.24 12.24a6 6 0 0 0-8.49-8.49L5 10.5V19h8.5z"/><path d="M16 8 2 22"/><path d="M17.5 15H9"/></svg>
                    <span>响应依据</span>
                </div>
                <div class="panel-body" @scroll="onPanelScroll"
                    v-loading="page.outlineLoading" element-loading-text="大纲生成中，请稍后...">
                    <div class="basis-card" v-for="card in page.basisList" :key="card.id"
                        :data-card-id="card.id"
                        :class="[card.color, page.activeBasisId === card.id && 'active']"
                        @click="clickBasis(card)">
                        <div class="basis-top">
                            <span class="basis-type">{{ card.type }}</span>
                            <span class="basis-score">{{ card.score === null || card.score === undefined ? '未评分' : `${card.score}分` }}</span>
                        </div>
                        <div class="basis-title">{{ card.title }}</div>
                    </div>
                </div>
            </div>
            <!-- 分栏拖拽：拖动调整中栏宽度，双击复位 -->
            <div class="col-resizer" :class="[{ disabled: !cols.canResize, dragging: cols.dragging === 'mid' }]" title="拖动调整栏宽，双击复位"
                @mousedown="startResize('mid', $event)" @dblclick="resetResize"></div>
            <!-- 右侧：技术/服务方案大纲编辑 -->
            <div class="panel right-panel">
                <div class="panel-title">
                    <svg class="title-icon" viewBox="0 0 24 24" fill="none" aria-hidden="true"><path d="M4 6h16M4 12h10M4 18h13"/></svg>
                    <span>技术/服务方案大纲编辑</span>
                    <div class="panel-title-actions">
                        <el-button class="top-next-btn" type="primary" @click="nextStep">
                            <span>下一步</span>
                            <svg class="next-bird" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                                <path d="M16 7h.01" stroke="#FFD23F" stroke-width="2.4"/>
                                <path d="M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20"/>
                                <path d="m20 7 2 .5-2 .5"/>
                                <path d="M10 18v3M14 17.75V21"/>
                                <path d="M7 18a6 6 0 0 0 3.84-10.61"/>
                            </svg>
                        </el-button>
                    </div>
                </div>
                <div class="panel-body" ref="rightBodyRef" @scroll="onPanelScroll"
                    v-loading="page.outlineLoading" element-loading-text="大纲生成中，请稍后...">
                    <div class="chapter" v-for="(ch, ci) in page.chapters" :key="ch.data.id"
                        :data-chapter-index="ci"
                        :class="[page.activeChapter === ci && 'active']"
                        @click="activateChapter(ci)">
                        <div class="chapter-head">
                            <img class="chapter-icon" src="@/assets/img/aiDoc/tender/icon_outline.png" alt="" />
                            <el-input v-if="page.activeChapter === ci" v-model="ch.data.label"
                                class="chapter-title-input" size="small" placeholder="请输入章节标题" />
                            <span v-else>{{ getChapterTitle(ch, ci) }}</span>
                        </div>
                        <div class="chapter-body">
                            <!-- 章级撰写要点（新格式目录的章概述，无小节的章仅展示此内容） -->
                            <template v-if="page.activeChapter === ci">
                                <el-input v-if="getChapterContent(ch)" class="chapter-content-input"
                                    type="textarea" :autosize="{ minRows: 2 }" placeholder="请输入本章撰写要点"
                                    :model-value="getChapterContent(ch)"
                                    @update:model-value="setChapterContent(ch, $event)" />
                            </template>
                            <div v-else-if="getChapterContent(ch)" class="chapter-content">{{ getChapterContent(ch) }}</div>
                            <div class="section" v-for="(sec, si) in ch.children" :key="sec.data.id">
                                <section-node :node="sec" :level="2" :editable="page.activeChapter === ci"
                                    :no="`${ci + 1}.${si + 1}`" @addChild="addSubSection" @removeChild="removeSubSection" @updateNode="updateSectionNode" />
                            </div>
                            <div class="add-section" v-if="page.activeChapter === ci" @click="addSubSection(ch, 1)">
                                <img src="@/assets/img/aiDoc/tender/icon_add.png" alt="" />
                                <span>添加子章节</span>
                            </div>
                        </div>
                        <div class="chapter-ops" v-if="page.activeChapter === ci" @click.stop>
                            <span class="op-btn" :class="[ci === 0 && 'disabled']" @click="moveChapter(ci, -1)">
                                <img src="@/assets/img/aiDoc/tender/icon_up.png" alt="" />上移
                            </span>
                            <span class="op-btn" :class="[ci === page.chapters.length - 1 && 'disabled']" @click="moveChapter(ci, 1)">
                                <img src="@/assets/img/aiDoc/tender/icon_down.png" alt="" />下移
                            </span>
                            <span class="op-btn" @click="removeChapter(ci)">
                                <img src="@/assets/img/aiDoc/tender/icon_del.png" alt="" />删除本章
                            </span>
                            <span class="op-btn" @click="openSubDialog(ci)">
                                <el-icon><Bottom /></el-icon>设为子章节
                            </span>
                            <div class="ops-right">
                                <el-button type="primary" size="small" @click="saveChapters">保存</el-button>
                                <el-button size="small" @click="cancelEdit(ci)">取消</el-button>
                            </div>
                        </div>
                    </div>
                    <div class="add-chapter" @click="addChapter">
                        <img src="@/assets/img/aiDoc/tender/icon_add.png" alt="" />
                        <span>添加下一章</span>
                    </div>
                </div>
            </div>
        </div>
        <!-- 设为子章节：选择目标章节/子章节（树形，有子章节可展开选择） -->
        <el-dialog v-model="page.subDialog.visible" title="设为子章节" :width="480" append-to-body
            :close-on-click-modal="false" class="sub-dialog">
            <div class="sub-dialog-tip">将"{{ page.subDialog.label }}"移动到所选节点下，作为其子章节</div>
            <el-tree class="sub-target-tree" :data="subTargetTree" node-key="id" highlight-current
                default-expand-all :expand-on-click-node="false" empty-text="暂无可选目标章节"
                :props="{ label: 'label', children: 'children', disabled: 'disabled' }"
                @node-click="onSubTargetClick" />
            <template #footer>
                <div class="sub-dialog-footer">
                    <el-button type="primary" @click="confirmSetSub">确定</el-button>
                    <el-button @click="page.subDialog.visible = false">取消</el-button>
                </div>
            </template>
        </el-dialog>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { chatMessages } from '@/agent/messages'
import { outlineAgentInfo } from '@/agent/api'
import { DifyOutlineApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'
import { toTreeData3 } from '../../docEditor/service/editor'
import { parseExtractToTabs } from './service/extractParse'
import { normalizeStr, findMatch, fuzzyMatch, pickBestMatch, normChar } from './service/textMatch'
import sectionNode from './sectionNode.vue'
import pdf from 'vue3-pdf'
import axios from 'axios'
import { renderAsync } from 'docx-preview'

export default defineComponent({
    name: 'stepOutline',
    components: {
        pdf,
        sectionNode,
    },
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        fileList: {
            type: Array,
            default: () => []
        },
        isChangeStep: {
            type: Boolean,
        },
    },
    setup(prop, { emit }) {
        const boxRef = ref()
        const leftBodyRef = ref()
        const rightBodyRef = ref()
        const wordRef = ref() // 左侧招标文件原文 word 渲染容器
        // pdf 文档对象不走响应式，避免 pdf.js 内部私有字段被 Proxy 破坏
        let pdfDoc: any = null
        // 本地上传的原始文件，渲染时直接复用，避免 axios 请求 blob: 地址报错
        let rawFile: File | null = null
        // 跨组件重挂载缓存本地上传的原始文件（按文件名匹配）：向导切回第1步时 fileList 被深拷贝，raw File 会丢失
        let cachedRawFile: { name: string, file: File } | null = null
        const genId = () => `chapter-${new Date().getTime()}-${Math.floor(Math.random() * 1000000)}`
        // 生成树节点（与 toTreeData3 节点结构一致）
        const genNode = (label, children = [], content = []) => {
            return {
                children,
                data: {
                    id: genId(),
                    label,
                    text: label,
                    content,
                },
            }
        }
        // 设计稿示例章节（无真实大纲数据时的兜底）
        const mockChapters = () => {
            const list = [
                genNode('对招标项目需求理解', [
                    genNode('招标人业务理解', [], ['数字湛江网络建设有限公司的企业性质和职能、城乡集团的组织结构和业务范围、城乡集团现有的信息化基础和数字化水平、城乡集团内部知识管理的现状和痛点、城乡集团对智能办公和知识流通的迫切需求；']),
                    genNode('项目需求范围定位', [], ['人工智能大模型管理平台的整体采购范围、AI节点GPU服务器的功能定位、应用服务器的支撑作用、人工智能管理平台的核心功能、AI应用系统的具体应用场景、实施服务的具体内容边界、项目采购标的的完整性要求；']),
                    genNode('项目现状及需求分析', [], ['城乡集团现有的IT基础设施状况、现有知识管理和信息共享的方式和效率、现有办公协作工具的功能缺陷、大模型技术应用的空白点、员工对AI辅助办公的期望、知识库建设和维护的现状问题、与湛江国资一体化门户的集成需求；']),
                ]),
            ]
            const others = ['总体技术方案', '技术功能', '实施方案', '售后服务', '硬件、软件功能和性能满足度', '商务要求总体技术方案', '平台功能与技术要求']
            others.forEach(title => {
                list.push(genNode(title, [
                    genNode(`${title}概述`, [], ['待补充']),
                    genNode(`${title}要点`, [], ['待补充']),
                ]))
            })
            return list
        }
        const state = reactive({
            page: {
                leftTab: 'file',
                leftTabs: [
                    { label: '招标文件', value: 'file', icon: require('@/assets/img/aiDoc/tender/icon_file.png') },
                    { label: '关键信息抽取', value: 'extract', icon: require('@/assets/img/aiDoc/tender/icon_chat.png') },
                ],
                // 中间响应依据卡片（设计稿示例数据，待后端接口接入后替换）
                basisList: [
                    { id: 1, type: '投标方案', title: '对招标项目需求理解', score: 10, color: 'blue' },
                    { id: 2, type: '投标方案', title: '总体技术方案', score: 10, color: 'blue' },
                    { id: 3, type: '投标方案', title: '技术功能', score: 10, color: 'blue' },
                    { id: 4, type: '投标方案', title: '实施方案', score: 10, color: 'blue' },
                    { id: 5, type: '技术方案', title: '售后服务', score: 10, color: 'teal' },
                    { id: 6, type: '技术方案', title: '硬件、软件功能和性能满足度', score: 10, color: 'teal' },
                    { id: 7, type: '商务要求', title: '总体技术方案', score: 10, color: 'purple' },
                    { id: 8, type: '商务要求', title: '平台功能，技术要求', score: 10, color: 'purple' },
                ],
                activeBasisId: 0, // 当前选中的响应依据
                activeChapter: -1, // 当前联动的大纲章节
                chapters: [] as any[],
                outlineLoading: false, // 大纲生成中
                agentUser: '', // 大纲生成应用的用户标识
                // 联动虚线
                line: {
                    show: false,
                    d1: '',
                    d2: '',
                    moving: false, // 滚动中：禁用路径过渡动画，防止虚线跟随滞后错位
                },
                // 设为子章节弹窗：源章索引 / 目标节点 id / 源章展示标题
                subDialog: { visible: false, ci: -1, targetId: '', label: '' },
                // 左侧招标文件原文预览
                fileUrl: '',
                fileType: '', // pdf | word | txt | image | ''(无文件)
                numPages: 0,
                fileLoading: false,
                txtContent: '',
                pdfCardPages: {} as Record<number, any>, // 响应依据卡片 id → 命中标题的 pdf 页码及文本块百分比坐标（虚线联动锚点/高亮）
            },
        })
        const chapterNums = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']
        // 数字 → 中文数字（1-99）：11→十一、20→二十、21→二十一；renumberChapters 保留原中文编号风格时用
        // （chapterNums 数组只到 10，直接 chapterNums[i] 在 11 章以后会降级成阿拉伯数字导致风格混排）
        const toChineseNum = (n: number): string => {
            if (n <= 10) return chapterNums[n - 1] || String(n)
            if (n < 20) return '十' + chapterNums[n - 11]
            const ten = Math.floor(n / 10), one = n % 10
            return chapterNums[ten - 1] + '十' + (one ? chapterNums[one - 1] : '')
        }
        // 章节标题编号解析：第X部分/第X章（中文或数字）、X.Y 前缀 → 数字，用于响应依据联动章节
        const CN_NUM: Record<string, number> = { 一: 1, 二: 2, 三: 3, 四: 4, 五: 5, 六: 6, 七: 7, 八: 8, 九: 9 }
        const cnToNum = (s: string) => {
            if (/^\d+$/.test(s)) return parseInt(s, 10)
            if (s === '十') return 10
            if (s.includes('十')) {
                const [a, b] = s.split('十')
                return (a ? CN_NUM[a] || 0 : 1) * 10 + (b ? CN_NUM[b] || 0 : 0)
            }
            return CN_NUM[s] || 0
        }
        const parseChapterNo = (label = '') => {
            const m = label.match(/^第([一二三四五六七八九十\d]+)(?:部分|章)/)
            if (m) return cnToNum(m[1])
            const m2 = label.match(/^(\d+)(?:\.\d+)*\s*/)
            return m2 ? parseInt(m2[1], 10) : 0
        }
        const getChapterTitle = (ch, ci) => {
            const label = ch.data?.label || ''
            if (/^第.+(章|部分)/.test(label)) return label
            return `第${chapterNums[ci] || ci + 1}章 ${label}`
        }
        // 章级撰写要点（新格式目录的章概述/编制指引）
        const getChapterContent = (ch) => {
            const content = ch.data?.content
            return Array.isArray(content) ? content.join('\n') : ''
        }
        const setChapterContent = (ch, val) => {
            ch.data.content = String(val ?? '').split('\n')
        }
        // 添加子章节：章下/小节下均可添加，最深 4 级（章=1 级）；编号按插入位置自增（如 7.1.2）
        const addSubSection = (node, level) => {
            if (level >= 4) {
                ElMessage.info('最多支持添加4级子章节')
                return
            }
            node.children = node.children || []
            const nextIdx = node.children.length + 1
            let prefix = ''
            if (level === 1) {
                // 章下小节：取章标题编号（第X章 / X），兜底按章当前顺序
                prefix = String(parseChapterNo(node.data?.label || '') || state.page.chapters.indexOf(node) + 1)
            } else {
                const m = (node.data?.label || '').match(/^(\d+(\.\d+)*)/)
                prefix = m ? m[1] : ''
            }
            const no = prefix ? `${prefix}.${nextIdx}` : ''
            node.children.push(genNode(no ? `${no} 新子章节` : '新子章节', [], ['待补充']))
        }
        // 小节节点编辑写回（标题/撰写要点，撰写要点按行拆分为 content 数组）
        const updateSectionNode = (node, field, val) => {
            if (field === 'content') {
                node.data.content = String(val ?? '').split('\n')
            } else {
                node.data[field] = val
            }
        }
        // 删除子章节：按节点 id 递归定位并移除（章节树为引用，删除即同步）
        const removeSubSection = (node) => {
            ElMessageBox.confirm(`确定删除子章节"${node.data?.label || ''}"吗？`, '提示', { type: 'warning' }).then(() => {
                const removeFrom = (list) => {
                    const idx = list.findIndex(item => item.data?.id === node.data?.id)
                    if (idx > -1) {
                        list.splice(idx, 1)
                        return true
                    }
                    return list.some(item => removeFrom(item.children || []))
                }
                removeFrom(state.page.chapters)
                renumberChapters() // 删除小节后重排编号，保证连续
                ElMessage.success('已删除')
            }).catch(() => {})
        }
        // 贝塞尔虚线路径
        const curve = (p1, p2) => {
            const mx = (p1.x + p2.x) / 2
            return `M ${p1.x} ${p1.y} C ${mx} ${p1.y}, ${mx} ${p2.y}, ${p2.x} ${p2.y}`
        }
        // 计算左右联动虚线位置
        const updateLines = () => {
            const cont = boxRef.value
            if (!cont || !state.page.activeBasisId) {
                state.page.line.show = false
                return
            }
            const cardEl = cont.querySelector(`[data-card-id="${state.page.activeBasisId}"]`)
            if (!cardEl) {
                state.page.line.show = false
                return
            }
            const cRect = cont.getBoundingClientRect()
            const cardRect = cardEl.getBoundingClientRect()
            const cardY = cardRect.top + cardRect.height / 2 - cRect.top
            const cardLeft = { x: cardRect.left - cRect.left, y: cardY }
            const cardRight = { x: cardRect.right - cRect.left, y: cardY }
            // 左侧区域 → 卡片
            let d1 = ''
            const leftEl = cont.querySelector(`[data-left-key="${state.page.activeBasisId}"]`)
            if (leftEl && leftBodyRef.value) {
                const r = leftEl.getBoundingClientRect()
                const body = leftBodyRef.value.getBoundingClientRect()
                const y = Math.min(Math.max(r.top + r.height / 2, body.top + 12), body.bottom - 12) - cRect.top
                d1 = curve({ x: body.right - cRect.left, y }, cardLeft)
            }
            // 卡片 → 右侧章节
            let d2 = ''
            const rightEl = cont.querySelector(`[data-chapter-index="${state.page.activeChapter}"]`)
            if (rightEl && rightBodyRef.value) {
                const r = rightEl.getBoundingClientRect()
                const body = rightBodyRef.value.getBoundingClientRect()
                const y = Math.min(Math.max(r.top + 20, body.top + 12), body.bottom - 12) - cRect.top
                d2 = curve(cardRight, { x: body.left - cRect.left, y })
            }
            state.page.line.d1 = d1
            state.page.line.d2 = d2
            state.page.line.show = !!(d1 || d2)
        }
        // 平滑滚动到目标区域
        const scrollToEl = (container, el) => {
            if (!container || !el) return
            const cRect = container.getBoundingClientRect()
            const eRect = el.getBoundingClientRect()
            const top = container.scrollTop + (eRect.top - cRect.top) - (cRect.height - eRect.height) / 2
            container.scrollTo({ top, behavior: 'smooth' })
        }
        let scrollEndTimer = null
        const onPanelScroll = () => {
            // 滚动时实时重算虚线，保持联动贴合
            if (!state.page.line.show) return
            state.page.line.moving = true
            updateLines()
            // 滚动停止后恢复过渡动画（点击卡片的连线动画仍生效）
            clearTimeout(scrollEndTimer)
            scrollEndTimer = setTimeout(() => {
                state.page.line.moving = false
            }, 200)
        }
        // 当前编辑章节的快照，用于"取消"时还原
        let editSnapshot: any = null
        const snapshotChapter = () => {
            const ch = state.page.chapters[state.page.activeChapter]
            editSnapshot = ch ? JSON.parse(JSON.stringify(ch)) : null
        }
        // 点击章节：激活并进入编辑状态（编辑前留存快照）
        const activateChapter = (ci) => {
            if (state.page.activeChapter !== ci) editSnapshot = null // 切换章节，上一章修改保留
            state.page.activeChapter = ci
            if (!editSnapshot) snapshotChapter()
        }
        const clickBasis = (card) => {
            state.page.activeBasisId = card.id
            // 真实数据按 大纲章编号 联动章节：优先按章节标题中的编号匹配（章节被移动/删除后仍准确），兜底按卡片顺序
            const chapterNo = card.chapterNo ?? card.id
            let chapterIdx = -1
            if (chapterNo) {
                const idx = state.page.chapters.findIndex(ch => parseChapterNo(ch.data?.label || '') === chapterNo)
                chapterIdx = idx > -1 ? idx : Math.min(chapterNo - 1, state.page.chapters.length - 1)
            }
            state.page.activeChapter = chapterIdx
            editSnapshot = null
            snapshotChapter()
            state.page.line.show = false // 先淡出，滚动完成后重绘
            nextTick(() => {
                const cont = boxRef.value
                scrollToEl(leftBodyRef.value, cont?.querySelector(`[data-left-key="${card.id}"]`))
                scrollToEl(rightBodyRef.value, cont?.querySelector(`[data-chapter-index="${state.page.activeChapter}"]`))
                setTimeout(updateLines, 480)
            })
        }
        const switchLeftTab = (tab) => {
            state.page.leftTab = tab
            if (tab === 'file') {
                // 切回招标文件：v-if 重建出的 word 容器是空 DOM，需重新渲染（pdf/txt/图片随组件重建自动恢复）
                nextTick(() => {
                    if (state.page.fileType === 'word' && state.page.fileUrl) loadWord(state.page.fileUrl)
                    updateLines()
                })
                return
            }
            nextTick(updateLines)
        }
        // 章节操作（chapters 为 form.outline 根节点的 children 引用，操作即同步）
        const moveChapter = (ci, dir) => {
            const target = ci + dir
            if (target < 0 || target >= state.page.chapters.length) return
            const arr = state.page.chapters
            ;[arr[ci], arr[target]] = [arr[target], arr[ci]]
            renumberChapters() // 交换后重排章号与小节编号
            state.page.activeChapter = target
            nextTick(updateLines)
        }
        const removeChapter = (ci) => {
            ElMessageBox.confirm('确定删除本章吗？', '提示', { type: 'warning' }).then(() => {
                state.page.chapters.splice(ci, 1)
                renumberChapters() // 删除后重排章号与小节编号
                state.page.activeChapter = -1
                state.page.line.show = false
                editSnapshot = null
            }).catch(() => {})
        }
        const addChapter = () => {
            // 新章节编号按当前章数自增
            const chNo = state.page.chapters.length + 1
            state.page.chapters.push(genNode(`第${chNo}章 新章节`, [
                genNode(`${chNo}.1 小节标题`, [], ['待补充']),
            ]))
            renumberChapters() // 新增后统一规范章号与小节编号
            const ci = state.page.chapters.length - 1
            activateChapter(ci) // 新增章节直接进入编辑状态
            nextTick(() => {
                const cont = boxRef.value
                scrollToEl(rightBodyRef.value, cont?.querySelector(`[data-chapter-index="${ci}"]`))
            })
        }
        // 保存：将编辑后的章节写回 form.outline 并同步给父组件
        const saveChapters = () => {
            const root = prop.data?.outline?.[0]
            const newRoot = root
                ? { ...root, children: state.page.chapters }
                : { ...genNode(prop.data?.title || '方案大纲'), children: state.page.chapters }
            emit('update:data', { ...prop.data, outline: [newRoot] })
            editSnapshot = null
            ElMessage.success('已保存')
        }
        // 取消：还原本章编辑前的内容
        const cancelEdit = (ci) => {
            const ch = state.page.chapters[ci]
            if (editSnapshot && ch && editSnapshot.data?.id === ch.data?.id) {
                state.page.chapters.splice(ci, 1, JSON.parse(JSON.stringify(editSnapshot)))
            }
            editSnapshot = null
            ElMessage.info('已取消修改')
        }
        // 去除标题前缀编号（第X章/第X部分/X.Y 等），用于章节降级为小节后重排编号
        const stripNo = (label = '') => String(label)
            .replace(/^第[一二三四五六七八九十\d]+(?:章|部分)\s*/, '')
            .replace(/^\d+(\.\d+)*[、.．]?\s*/, '')
        // 重排章下全部小节编号（X.Y / X.Y.Z），保证移动/删除后编号连续且与展示一致
        const renumberSections = (chapter, ci) => {
            if (!chapter) return
            const prefix = String(parseChapterNo(chapter.data?.label || '') || ci + 1)
            const walk = (node, pre) => {
                (node.children || []).forEach((child, i) => {
                    const no = `${pre}.${i + 1}`
                    child.data.label = `${no} ${stripNo(child.data.label)}`
                    child.data.text = child.data.label
                    walk(child, no)
                })
            }
            walk(chapter, prefix)
        }
        // 重排章号与小节编号：标题自带"第X章/第X部分"前缀的按当前顺序改写，章下小节同步重排
        // （上移/下移/删除/设为子章节/添加章等结构变更后调用，保证章号连续）
        // 编号风格保留原样：原是阿拉伯数字（第1章）重排后仍阿拉伯；原是中文数字（第一章）仍中文
        const renumberChapters = () => {
            state.page.chapters.forEach((ch, i) => {
                const label = ch.data?.label || ''
                const m = label.match(/^第([一二三四五六七八九十\d]+)(章|部分)/)
                if (m) {
                    const num = /\d/.test(m[1]) ? String(i + 1) : toChineseNum(i + 1)
                    ch.data.label = `第${num}${m[2]}${label.slice(m[0].length)}`
                    ch.data.text = ch.data.label
                }
                renumberSections(ch, i)
            })
        }
        // 设为子章节：候选目标树（排除当前章及其子树；按被移动章子树深度限制可选目标层级，整体最深 4 级）
        const subTargetTree = computed(() => {
            const { ci } = state.page.subDialog
            const src = state.page.chapters[ci]
            if (ci < 0 || !src) return []
            const depthOf = (node) => 1 + Math.max(0, ...(node.children || []).map(depthOf))
            const maxTargetLevel = 4 - depthOf(src) // 挂到目标下后整棵子树不得超过 4 级
            const build = (nodes, level) => nodes.map(n => ({
                id: n.data?.id,
                label: n.data?.label,
                disabled: level > maxTargetLevel,
                children: n.children?.length ? build(n.children, level + 1) : [],
            }))
            return build(state.page.chapters.filter((_, i) => i !== ci), 1)
        })
        const openSubDialog = (ci) => {
            if (state.page.chapters.length <= 1) {
                ElMessage.info('暂无其他章节可选')
                return
            }
            state.page.subDialog = { visible: true, ci, targetId: '', label: getChapterTitle(state.page.chapters[ci], ci) }
        }
        const onSubTargetClick = (data) => {
            state.page.subDialog.targetId = data?.disabled ? '' : data?.id || ''
        }
        // 确认设为子章节：摘出当前章 → 剥离章号 → 挂到目标节点 children 末尾 → 重排目标章小节编号
        const confirmSetSub = () => {
            const { ci, targetId } = state.page.subDialog
            if (!targetId) {
                ElMessage.warning('请选择目标章节')
                return
            }
            const ch = state.page.chapters[ci]
            if (!ch) return
            // 先移除（目标若在源章之后，章索引随之下移，故移除后再定位目标所属章）
            state.page.chapters.splice(ci, 1)
            let target: any = null
            let targetCi = -1
            const findIn = (nodes) => nodes.some(n => {
                if (n.data?.id === targetId) { target = n; return true }
                return findIn(n.children || [])
            })
            for (let i = 0; i < state.page.chapters.length; i++) {
                if (findIn([state.page.chapters[i]])) { targetCi = i; break }
            }
            if (!target) { // 兜底：目标不存在则还原
                state.page.chapters.splice(ci, 0, ch)
                return
            }
            // 剥离"第X章"前缀，降级为小节标题（编号由 renumberSections 统一重排）
            ch.data.label = stripNo(ch.data.label)
            ch.data.text = ch.data.label
            target.children = target.children || []
            target.children.push(ch)
            renumberChapters() // 章减少后章号前移（如原第3章变第2章），目标章小节编号同步重排
            state.page.subDialog.visible = false
            // 结构变化：源章快照已失效，激活目标章便于查看结果并继续编辑
            editSnapshot = null
            state.page.line.show = false
            activateChapter(targetCi)
            ElMessage.success('已设为子章节')
        }
        // 初始化章节：取第1步生成的大纲树（引用），无则使用示例数据
        const initChapters = () => {
            const root = prop.data?.outline?.[0]
            if (root?.children?.length) {
                state.page.chapters = root.children
            } else {
                state.page.chapters = mockChapters()
            }
        }
        // 解析文本转纯文本（form.summary 为 <p> 拼接的 html）
        const stripHtml = (html) => String(html || '').replace(/<[^>]+>/g, '\n').replace(/\n{2,}/g, '\n').trim()
        // 响应依据卡片标题 → 左侧原文/关键信息行的锚点（保持虚线联动）
        // 归一化（去空白/全角转半角）后比较：精确包含取最长标题（更具体），模糊匹配取相似度最高，避免错配到措辞相近的卡片
        const findCardIdByText = (text) => {
            const norm = normalizeStr(String(text || ''))
            if (!norm) return null
            let exactCard: any = null
            let exactLen = 0
            let fuzzyCard: any = null
            let fuzzyScore = 0
            state.page.basisList.forEach((c) => {
                const title = normalizeStr(c.title || '')
                if (title.length < 2) return
                if (norm.includes(title)) {
                    if (title.length > exactLen) {
                        exactLen = title.length
                        exactCard = c
                    }
                    return
                }
                const [start, , score] = fuzzyMatch(norm, title)
                if (start !== -1 && score > fuzzyScore) {
                    fuzzyScore = score
                    fuzzyCard = c
                }
            })
            return exactCard ? exactCard.id : (fuzzyCard ? fuzzyCard.id : null)
        }
        // ====== 左侧招标文件原文预览（pdf/word/txt/图片） ======
        const getFileType = (name = '') => {
            const lower = name.toLowerCase()
            if (/\.pdf(\?|$)/.test(lower)) return 'pdf'
            if (/\.(doc|docx)(\?|$)/.test(lower)) return 'word'
            if (/\.txt(\?|$)/.test(lower)) return 'txt'
            if (/\.(png|jpe?g|gif|bmp|webp)(\?|$)/.test(lower)) return 'image'
            return ''
        }
        // pdf：逐页提取文本后全局匹配卡片标题（精确优先、跳过目录条目、模糊取最优页），
        // 命中位置换算为相对页容器的百分比坐标，锚点/高亮直接定位到文字块而非页首
        const buildPdfCardPages = async () => {
            if (!pdfDoc || !state.page.basisList.length) return
            // 先解析全部页的文本（归一化 + 每个字符所属文本块），避免每个卡片重复解析
            const pages: { norm: string; items: any[]; charItem: number[]; viewport: any }[] = []
            for (let n = 1; n <= pdfDoc.numPages; n++) {
                const pdfPage = await pdfDoc.getPage(n)
                const { items } = await pdfPage.getTextContent()
                let norm = ''
                const charItem: number[] = []
                items.forEach((item, itemIndex) => {
                    for (const ch of item.str || '') {
                        const nc = normChar(ch)
                        if (!nc) continue
                        norm += nc
                        charItem.push(itemIndex)
                    }
                })
                pages.push({ norm, items, charItem, viewport: pdfPage.getViewport({ scale: 1 }) })
            }
            const norms = pages.map(p => p.norm)
            const map: Record<number, any> = {}
            state.page.basisList.forEach((c) => {
                const title = normalizeStr(c.title || '')
                if (title.length < 2) return
                const hit = pickBestMatch(norms, title)
                if (!hit) return
                const { items, charItem, viewport } = pages[hit.index]
                // 命中文本块的包围盒（pdf 坐标原点在左下角 → 相对页容器的百分比，容器缩放无需重算）
                const hitItems = [...new Set(charItem.slice(hit.start, hit.start + hit.len))] as number[]
                if (!hitItems.length) return
                let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity
                hitItems.forEach((ii) => {
                    const item = items[ii]
                    const height = item.height || Math.abs(item.transform[3]) || 0
                    const x = item.transform[4]
                    const y = item.transform[5]
                    minX = Math.min(minX, x)
                    maxX = Math.max(maxX, x + (item.width || 0))
                    minY = Math.min(minY, y)
                    maxY = Math.max(maxY, y + height)
                })
                map[c.id] = {
                    page: hit.index + 1,
                    left: (minX / viewport.width) * 100,
                    top: ((viewport.height - maxY) / viewport.height) * 100,
                    width: ((maxX - minX) / viewport.width) * 100,
                    height: ((maxY - minY) / viewport.height) * 100,
                }
            })
            state.page.pdfCardPages = map
        }
        const loadPdf = (url) => {
            state.page.fileLoading = true
            const loadingTask = pdf.createLoadingTask(url)
            loadingTask.promise.then((res) => {
                pdfDoc = res
                state.page.numPages = res.numPages
                buildPdfCardPages()
            }).catch((e) => {
                console.error('pdf 加载失败', e)
                state.page.fileType = ''
            }).finally(() => {
                state.page.fileLoading = false
            })
        }
        // 拉取 word 文件内容为 File 对象（本地文件直接复用内存中的 File，远程 blob 地址才走请求）
        const fetchWordFile = async (url) => {
            if (rawFile) return rawFile
            const res = await axios.get(url, { responseType: 'blob' })
            const typeArr = url.split('.')
            const type = 'file.' + typeArr[typeArr.length - 1]
            return new File([res.data], type)
        }
        // word：渲染后在段落 DOM 上标记锚点属性（段落级全局最优匹配优先，整篇归一化文本兜底跨段落/跨 run 的标题）
        const applyWordAnchors = () => {
            const root = wordRef.value
            if (!root || !state.page.basisList.length) return
            root.querySelectorAll('[data-left-key]').forEach((el) => el.removeAttribute('data-left-key'))
            const paras = Array.from(root.querySelectorAll('p')) as HTMLElement[]
            const paraNorms = paras.map(p => normalizeStr(p.textContent || ''))
            // 整篇归一化文本 + 每个字符所属段落下标
            let docNorm = ''
            const charPara: number[] = []
            paras.forEach((p, pi) => {
                for (const ch of (p.textContent || '')) {
                    const nc = normChar(ch)
                    if (!nc) continue
                    docNorm += nc
                    charPara.push(pi)
                }
            })
            state.page.basisList.forEach((card) => {
                const title = normalizeStr(card.title || '')
                if (title.length < 2) return
                let hitPara = -1
                // 段落级：精确命中优先（跳过目录条目），无精确命中取模糊相似度最高的段落
                const hit = pickBestMatch(paraNorms, title)
                if (hit) hitPara = hit.index
                if (hitPara === -1 && docNorm) {
                    const [start] = findMatch(docNorm, title)
                    if (start !== -1) hitPara = charPara[start]
                }
                if (hitPara > -1) paras[hitPara].setAttribute('data-left-key', String(card.id))
            })
        }
        const loadWord = (url) => {
            state.page.fileLoading = true
            fetchWordFile(url).then(async (file) => {
                await nextTick()
                // ignoreWidth/ignoreHeight：不按原始页宽渲染，按容器宽度占满压缩显示
                return renderAsync(file, wordRef.value, undefined, { ignoreWidth: true, ignoreHeight: true })
            }).then(() => {
                applyWordAnchors()
            }).catch((e) => {
                console.error('word 加载失败', e)
                state.page.fileType = ''
            }).finally(() => {
                state.page.fileLoading = false
            })
        }
        const loadTxt = (url) => {
            state.page.fileLoading = true
            // 本地文件直接读内存中的 File，远程地址才走请求
            const read: Promise<string> = rawFile ? rawFile.text() : axios.get(url).then(res => res.data)
            read.then((text) => {
                state.page.txtContent = text
            }).catch((e) => {
                console.error('txt 加载失败', e)
                state.page.fileType = ''
            }).finally(() => {
                state.page.fileLoading = false
            })
        }
        // 初始化招标文件原文预览
        const initPreview = () => {
            const file: any = (prop.fileList || []).find((item: any) => item.status === 'success') || prop.fileList?.[0]
            // 本地上传的文件优先用本地 File 对象生成 blob 地址预览；
            // raw 被深拷贝销毁时按文件名回退到组件缓存的 File
            const sameFile = cachedRawFile && (file?.name === cachedRawFile.name || file?.data?.fileName === cachedRawFile.name)
            const localFile = file?.raw instanceof Blob ? file.raw : (sameFile ? cachedRawFile?.file : null)
            if (file?.raw instanceof Blob) cachedRawFile = { name: file.name || file.raw.name, file: file.raw }
            const url = localFile ? URL.createObjectURL(localFile) : (file?.data?.fileUrl || file?.targetUrl || '')
            rawFile = localFile || null
            pdfDoc = null
            state.page.numPages = 0
            state.page.txtContent = ''
            state.page.pdfCardPages = {}
            state.page.fileUrl = url
            state.page.fileType = getFileType(file?.name || url)
            if (!url) return
            if (state.page.fileType === 'pdf') {
                loadPdf(url)
            } else if (state.page.fileType === 'word') {
                loadWord(url)
            } else if (state.page.fileType === 'txt') {
                loadTxt(url)
            }
        }
        // pdf 页上的锚点卡片 id 列表
        const pdfCardsOnPage = (pageNum) => {
            return Object.entries(state.page.pdfCardPages)
                .filter(([, v]) => v.page === pageNum)
                .map(([cid]) => Number(cid))
        }
        const isPdfPageActive = (pageNum) => pdfCardsOnPage(pageNum).includes(state.page.activeBasisId)
        // 当前联动卡片在 pdf 页上的命中位置（高亮框）
        const activePdfMark = computed(() => state.page.pdfCardPages[state.page.activeBasisId] || null)
        const pdfMarkStyle = (mark) => ({
            left: mark.left + '%',
            top: mark.top + '%',
            width: mark.width + '%',
            height: mark.height + '%',
        })
        // 锚点定位到命中文本的左边缘垂直中心，虚线 y 轴取锚点位置
        const pdfAnchorStyle = (cid) => {
            const mark = state.page.pdfCardPages[cid]
            if (!mark) return {}
            return { left: mark.left + '%', top: (mark.top + mark.height / 2) + '%' }
        }
        // txt 原文分段与锚点
        const txtParas = computed(() => {
            return String(state.page.txtContent || '').split(/\n+/).map(s => s.trim()).filter(Boolean)
        })
        const txtParaCardMap = computed(() => {
            const map = {}
            const norms = txtParas.value.map(p => normalizeStr(p))
            // 卡片标题 → 最佳命中段落（精确优先、跳过目录条目、模糊取最相似段落）
            state.page.basisList.forEach((c) => {
                const title = normalizeStr(c.title || '')
                if (title.length < 2) return
                const hit = pickBestMatch(norms, title)
                if (hit && map[hit.index] === undefined) map[hit.index] = c.id
            })
            return map
        })
        // 左-关键信息抽取 tab：第2步关键信息抽取内容（优先持久化的展示结构，含手动编辑/插入）
        const extractTabDefs = [
            { value: 'base', label: '基础信息' },
            { value: 'qualification', label: '资格审查' },
            { value: 'purchase', label: '采购需求' },
            { value: 'score', label: '评分标准' },
            { value: 'reject', label: '废标项' },
        ]
        const extractSections = computed(() => {
            let tabs = prop.data?.extractView
            if (!tabs || typeof tabs !== 'object') {
                tabs = parseExtractToTabs(prop.data?.extract)
            }
            if (!tabs) return []
            const list: any[] = []
            let rowSeq = 0
            extractTabDefs.forEach(t => {
                (tabs[t.value] || []).forEach((sec: any) => {
                    list.push({
                        tabLabel: t.label,
                        title: sec.title,
                        rows: (sec.rows || []).map((row: any) => ({
                            key: ++rowSeq,
                            label: row.label,
                            value: row.value,
                            cardId: findCardIdByText(row.label) || findCardIdByText(row.value),
                        })),
                    })
                })
            })
            return list
        })
        // ===== 评分标准解析：评分只能来自“评分标准”tab，不能由模型猜 =====
        const parseScoreNumber = (value) => {
            if (value === null || value === undefined || value === '') return null
            if (typeof value === 'number') return Number.isFinite(value) ? value : null
            const match = String(value).replace(/,/g, '').match(/-?\d+(?:\.\d+)?/)
            if (!match) return null
            const num = Number(match[0])
            return Number.isFinite(num) ? num : null
        }
        const getScoreCriteria = () => {
            let tabs: any = prop.data?.extractView
            if (!tabs || typeof tabs !== 'object') {
                try { tabs = parseExtractToTabs(prop.data?.extract || '') } catch (e) { tabs = null }
            }
            const scoreSections = Array.isArray(tabs?.score) ? tabs.score : []
            const rows: Array<{ label: string; value: number }> = []
            scoreSections.forEach((section) => {
                (section?.rows || []).forEach((row) => {
                    const label = String(row?.label || section?.title || '').trim()
                    const value = parseScoreNumber(row?.value)
                    if (label && value !== null) rows.push({ label, value })
                })
            })
            return rows
        }
        // 将大纲生成返回的 JSON 渲染到页面三个区域
        // 新格式：{目录名称, 目录:[{章编号,章标题,章类型,所属分卷,撰写要点,小节:[{小节编号,小节标题,撰写要点}],响应评分项}], 响应依据:[{评分因素,分值,章类型,评审性质,大纲章编号}]}
        // 旧格式：{大纲名称, 大纲:[{编号,章标题,所属部分,小节:[...],响应评分项}], 响应依据:[...]}
        const applyOutlineResult = (answer) => {
            let data: any = answer
            if (typeof answer === 'string') {
                const text = answer.replace(/```(?:json)?/gi, '').trim()
                try {
                    data = JSON.parse(text)
                } catch (e) {
                    // 返回文本混有说明性内容时，截取首个 { 到末个 } 的 JSON 片段再解析
                    const start = text.indexOf('{')
                    const end = text.lastIndexOf('}')
                    if (start > -1 && end > start) {
                        try {
                            data = JSON.parse(text.slice(start, end + 1))
                        } catch (e2) {
                            return false
                        }
                    } else {
                        return false
                    }
                }
            }
            // 右侧：大纲章节树（结构与 toTreeData3 节点一致，供下一步标书智写使用）
            // 标题保留段落编号（第X章 / X.Y），后续标书智写按段落生成时需要用到
            let rootName = ''
            let chapterNodes: any[] = []
            if (Array.isArray(data?.目录) && data.目录.length) {
                // 新格式两层结构：章 → 小节
                rootName = data.目录名称
                chapterNodes = data.目录.map((ch: any, ci: number) => {
                    const rawCh = ch.章标题 || ''
                    const chLabel = /^第.+章/.test(rawCh) ? rawCh : `第${ch.章编号 || chapterNums[ci] || ci + 1}章 ${rawCh}`
                    return genNode(chLabel,
                        (ch.小节 || []).map((sec: any) => {
                            const rawSec = sec.小节标题 || '小节'
                            const secLabel = /^\d+(\.\d+)+/.test(rawSec) ? rawSec : (sec.小节编号 ? `${sec.小节编号} ${rawSec}` : rawSec)
                            return genNode(secLabel, [], sec.撰写要点 ? [sec.撰写要点] : [])
                        }),
                        ch.撰写要点 ? [ch.撰写要点] : [],
                    )
                })
            } else if (Array.isArray(data?.大纲) && data.大纲.length) {
                // 旧格式两层结构：章 → 小节
                rootName = data.大纲名称
                chapterNodes = data.大纲.map((ch: any, ci: number) => {
                    const rawTitle = ch.章标题 || ''
                    const chLabel = /^第.+章/.test(rawTitle) ? rawTitle : `第${chapterNums[ci] || ci + 1}章 ${rawTitle}`
                    return genNode(chLabel,
                        (ch.小节 || []).map((sec: any, si: number) => {
                            const rawSec = sec.小节标题 || '小节'
                            const secLabel = /^\d+(\.\d+)+/.test(rawSec) ? rawSec : `${ci + 1}.${si + 1} ${rawSec}`
                            return genNode(secLabel, [], sec.撰写要点 ? [sec.撰写要点] : [])
                        }),
                    )
                })
            } else {
                return false
            }
            const root = genNode(rootName || prop.data?.title || '方案大纲', chapterNodes)
            emit('update:data', { ...prop.data, outline: [root] })
            state.page.chapters = chapterNodes
            // 中间：响应依据卡片
            const colorMap: any = { '投标方案': 'blue', '投标函件': 'blue', '价格方案': 'blue', '技术方案': 'teal', '资格证明文件': 'teal', '商务方案': 'purple', '商务要求': 'purple', '服务方案': 'blue', '其他资料': 'purple' }
            const basis = Array.isArray(data.响应依据) ? data.响应依据 : []
            // 评分以智能体返回值为唯一来源：只做字段名/数字格式兼容，不做任何兜底或改写。
            state.page.basisList = basis.map((item: any, i: number) => {
                const type = item.章类型 || item.部分类型 || item.所属部分 || '投标方案'
                const title = item.评分因素 || ''
                const score = parseScoreNumber(
                    item.分值 ?? item.分数 ?? item.score ?? item.points ?? item['分值（分）']
                )
                return {
                    id: i + 1,
                    type,
                    title,
                    score,
                    color: colorMap[type] || 'blue',
                    chapterNo: parseInt(item.大纲章编号, 10) || 0, // 大纲章编号形如 7，联动到第X章
                }
            })
            return true
        }
        // 调用大纲生成应用：工作流方式直接调 Dify，输入为上一步标书解析出来的文本
        const runOutline = async () => {
            // 已有真实大纲数据（如从第1步带入）则不重复生成
            if (prop.data?.outline?.[0]?.children?.length) return
            // 优先使用 MinerU 解析全文（form.parseText），summary 仅含标题骨架，作为兜底
            const parseText = prop.data?.parseText || stripHtml(prop.data?.summary)
            if (!parseText) {
                console.warn('无上一步解析文本，跳过大纲生成')
                return
            }
            // 把上一步的结构化关键信息和评分标准一起传给本地 Agent；
            // 分值只能来自 score_input，不能让模型凭空生成。
            let extractView: any = prop.data?.extractView
            if (!extractView || typeof extractView !== 'object') {
                try { extractView = parseExtractToTabs(prop.data?.extract || '') } catch (e) { extractView = {} }
            }
            const scoreRows = getScoreCriteria()
            state.page.outlineLoading = true
            try {
                if (!state.page.agentUser) {
                    const info: any = await outlineAgentInfo().catch(() => null)
                    state.page.agentUser = info?.data?.name || userID
                }
                chatMessages({
                    onStart: async () => {},
                    onPending: async () => {},
                    onEnd: (res) => {
                        console.log('DifyOutline', res.data);
                        
                        state.page.outlineLoading = false
                        const outputs = res?.data?.outputs || {}
                        let answer = outputs.answer ?? outputs.out ?? outputs.text
                        // 输出变量名随工作流调整时，遍历 outputs 找包含大纲结构（目录/大纲）的值
                        if (answer === undefined || answer === null) {
                            answer = Object.values(outputs).find((v: any) => {
                                let d: any = v
                                if (typeof v === 'string') {
                                    try {
                                        d = JSON.parse(v.replace(/```(?:json)?/gi, '').trim())
                                    } catch (e) {
                                        return false
                                    }
                                }
                                return d && typeof d === 'object' && (Array.isArray(d.目录) || Array.isArray(d.大纲))
                            })
                        }
                        if (res?.data?.status === 'succeeded' && answer) {
                            // 优先按 JSON 结构渲染（大纲名称/大纲/响应依据）
                            if (applyOutlineResult(answer)) return
                            // 兼容 markdown 文本大纲
                            try {
                                const tree = toTreeData3(answer)
                                if (tree?.[0]?.children?.length) {
                                    emit('update:data', { ...prop.data, outline: tree })
                                    state.page.chapters = tree[0].children
                                    return
                                }
                            } catch (e) {
                                console.error('大纲解析失败', e)
                            }
                        }
                        ElMessage.warning(res?.data?.error || '大纲生成失败，展示示例数据')
                    },
                    onError: () => {
                        state.page.outlineLoading = false
                        ElMessage.warning('网络繁忙，请稍后重试')
                    },
                    onClose: () => {
                        // 流关闭但未收到 workflow_finished：结束 loading，避免一直转圈
                        if (state.page.outlineLoading) {
                            state.page.outlineLoading = false
                            ElMessage.warning('大纲生成异常结束，展示示例数据')
                        }
                    },
                    config: {
                        header: DifyOutlineApiKey,
                        url: 'v1/workflows/run',
                        method: 'post',
                        body: {
                            inputs: {
                                text_input: parseText,
                                extract_input: JSON.stringify(extractView || {}),
                                score_input: JSON.stringify(scoreRows || []),
                            },
                            user: state.page.agentUser,
                            response_mode: 'streaming',
                        }
                    }
                })
            } catch (e) {
                state.page.outlineLoading = false
                ElMessage.warning('大纲生成失败，展示示例数据')
            }
        }
        const nextStep = () => {
            if (state.page.outlineLoading) {
                ElMessage.info('大纲生成中，请稍后')
                return
            }
            emit('nextStep')
        }
        // ===== 三栏宽度拖拽（只影响本页布局，不改数据与联动逻辑）=====
        const RESIZE_KEY = 'aiDocOutlineCols'
        const LEFT_MIN = 22, LEFT_MAX = 50, MID_MIN = 220, MID_MAX = 420, RIGHT_MIN = 320
        const DEFAULT_LEFT = 34, DEFAULT_MID = 260
        const clampNum = (v: number, min: number, max: number) => Math.min(Math.max(v, min), max)
        // 宽度存“百分比 + 像素”，换分辨率后按当前宽度重新夹取
        const cols = reactive({
            leftPct: DEFAULT_LEFT,
            midW: DEFAULT_MID,
            dragging: '' as '' | 'left' | 'mid',
            canResize: true, // 小屏禁用拖拽，退回固定比例
        })
        const leftPanelStyle = computed(() => (cols.canResize ? { flex: `0 0 ${cols.leftPct}%` } : {}))
        const midPanelStyle = computed(() => (cols.canResize ? { flex: `0 0 ${cols.midW}px` } : {}))

        let dragStartX = 0
        let dragStartLeft = 0
        let dragStartMid = 0
        let lineRaf = 0
        // 拖拽过程中栏宽变化：用 rAF 节流重算虚线/锚点坐标，避免联动错位
        const scheduleUpdateLines = () => {
            if (lineRaf) return
            lineRaf = requestAnimationFrame(() => {
                lineRaf = 0
                if (state.page.line.show) updateLines()
            })
        }
        const onResizeMove = (e: MouseEvent) => {
            const boxW = boxRef.value?.clientWidth || 0
            if (!boxW) return
            const delta = e.clientX - dragStartX
            if (cols.dragging === 'left') {
                // 左栏上限同时受“右栏最小宽度”约束
                const maxByPanel = ((boxW - cols.midW - RIGHT_MIN) / boxW) * 100
                cols.leftPct = clampNum(dragStartLeft + (delta / boxW) * 100, LEFT_MIN, Math.max(LEFT_MIN, Math.min(LEFT_MAX, maxByPanel)))
            } else if (cols.dragging === 'mid') {
                const leftPx = (cols.leftPct / 100) * boxW
                const maxByPanel = boxW - leftPx - RIGHT_MIN
                cols.midW = Math.round(clampNum(dragStartMid + delta, MID_MIN, Math.max(MID_MIN, Math.min(MID_MAX, maxByPanel))))
            }
            scheduleUpdateLines()
        }
        const persistCols = () => {
            try {
                localStorage.setItem(RESIZE_KEY, JSON.stringify({ leftPct: cols.leftPct, midW: cols.midW }))
            } catch (e) {
                // 忽略本地存储不可用
            }
        }
        const endResize = () => {
            if (!cols.dragging) return
            cols.dragging = ''
            document.body.style.cursor = ''
            document.body.style.userSelect = ''
            window.removeEventListener('mousemove', onResizeMove)
            window.removeEventListener('mouseup', endResize)
            persistCols()
            scheduleUpdateLines()
        }
        const startResize = (which: 'left' | 'mid', e: MouseEvent) => {
            if (!cols.canResize) return
            e.preventDefault()
            cols.dragging = which
            dragStartX = e.clientX
            dragStartLeft = cols.leftPct
            dragStartMid = cols.midW
            document.body.style.cursor = 'col-resize'
            document.body.style.userSelect = 'none'
            window.addEventListener('mousemove', onResizeMove)
            window.addEventListener('mouseup', endResize)
        }
        const resetResize = () => {
            cols.leftPct = DEFAULT_LEFT
            cols.midW = DEFAULT_MID
            try {
                localStorage.removeItem(RESIZE_KEY)
            } catch (e) {
                // 忽略
            }
            scheduleUpdateLines()
        }
        const restoreCols = () => {
            try {
                const saved = JSON.parse(localStorage.getItem(RESIZE_KEY) || 'null')
                if (saved && Number.isFinite(Number(saved.leftPct))) cols.leftPct = clampNum(Number(saved.leftPct), LEFT_MIN, LEFT_MAX)
                if (saved && Number.isFinite(Number(saved.midW))) cols.midW = clampNum(Number(saved.midW), MID_MIN, MID_MAX)
            } catch (e) {
                // 忽略
            }
        }
        const syncCanResize = () => {
            cols.canResize = window.innerWidth >= 1280
        }
        const onResize = () => {
            syncCanResize()
            if (state.page.line.show) updateLines()
        }
        onMounted(() => {
            initChapters()
            initPreview()
            runOutline()
            restoreCols()
            syncCanResize()
            window.addEventListener('resize', onResize)
            emit('update:isChangeStep', false)
            // 默认选中响应依据的第一个节点
            nextTick(() => {
                const first = state.page.basisList[0]
                if (first) clickBasis(first)
            })
        })
        watch(() => prop.fileList, () => {
            initPreview()
        }, { deep: true })
        // 响应依据卡片更新后，重建原文锚点（pdf 页锚点 / word 段落锚点）
        watch(() => state.page.basisList, () => {
            buildPdfCardPages()
            applyWordAnchors()
        }, { deep: true })
        onBeforeUnmount(() => {
            window.removeEventListener('resize', onResize)
            endResize()
            if (lineRaf) cancelAnimationFrame(lineRaf)
            clearTimeout(scrollEndTimer)
        })
        return {
            ...toRefs(state),
            cols,
            leftPanelStyle,
            midPanelStyle,
            startResize,
            resetResize,
            boxRef,
            leftBodyRef,
            rightBodyRef,
            wordRef,
            pdfCardsOnPage,
            isPdfPageActive,
            activePdfMark,
            pdfMarkStyle,
            pdfAnchorStyle,
            txtParas,
            txtParaCardMap,
            extractSections,
            getChapterTitle,
            getChapterContent,
            setChapterContent,
            addSubSection,
            updateSectionNode,
            removeSubSection,
            activateChapter,
            clickBasis,
            switchLeftTab,
            onPanelScroll,
            moveChapter,
            removeChapter,
            openSubDialog,
            onSubTargetClick,
            confirmSetSub,
            subTargetTree,
            addChapter,
            saveChapters,
            cancelEdit,
            nextStep,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    width: 100%;
    height: 100%;
    margin: 0 auto;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
}
.outline-box {
    position: relative;
    display: flex;
    gap: 16px;
    width: calc(100% - 24px);
    margin: 0 auto;
    flex: 1;
    min-height: 0;
}
// 分栏拖拽手柄：10px 热区，用负边距吃掉 gap，保证栏间距与原来一致(16px)
.col-resizer {
    position: relative;
    flex: 0 0 10px;
    margin: 0 -13px;
    align-self: stretch;
    cursor: col-resize;
    z-index: 5;
    border-radius: 6px;
    transition: background-color 0.15s ease;
    &::after {
        content: '';
        position: absolute;
        top: 8px;
        bottom: 8px;
        left: 50%;
        width: 2px;
        margin-left: -1px;
        border-radius: 1px;
        background: transparent;
        transition: background-color 0.15s ease;
    }
    &:hover {
        background: rgba(0, 169, 127, 0.06);
    }
    &:hover::after,
    &.dragging::after {
        background: rgba(0, 169, 127, 0.45);
    }
    &.disabled {
        pointer-events: none;
        cursor: default;
    }
}
// 联动虚线
.link-svg {
    position: absolute;
    inset: 0;
    width: 100%;
    height: 100%;
    pointer-events: none;
    z-index: 5;
}
.link-path {
    stroke: #2B6CF6;
    stroke-width: 1.5;
    fill: none;
    stroke-dasharray: 6 4;
    transition: d 0.45s ease, opacity 0.3s ease;
    &.no-anim {
        transition: none; // 滚动中实时跟随，不做过渡
    }
}
.panel {
    background: #FFFFFF;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #E0E6F9;
    padding: 16px 20px;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    min-width: 0;
    overflow: hidden;
}
.panel-body {
    margin-top: 12px;
    flex: 1;
    min-height: 0;
    overflow-y: auto;
}
.panel-title {
    display: flex;
    align-items: center;
    font-size: 16px;
    font-weight: 600;
    color: #1D2129;
    .title-icon {
        width: 22px;
        height: 22px;
        margin-right: 8px;
    }
}
// 左侧
.left-panel {
    flex: 0 0 34%;
}
.left-tabs {
    display: flex;
    border-bottom: 1px solid #EBEDF3;
    .left-tab {
        display: flex;
        align-items: center;
        padding: 4px 4px 10px;
        margin-right: 28px;
        font-size: 15px;
        color: #686680;
        cursor: pointer;
        border-bottom: 2px solid transparent;
        margin-bottom: -1px;
        transition: color 0.3s ease, border-color 0.3s ease;
        .tab-icon {
            width: 18px;
            height: 18px;
            margin-right: 6px;
        }
        &.active {
            color: #2B6CF6;
            font-weight: 600;
            border-bottom-color: #2B6CF6;
        }
    }
}
.table-title {
    font-size: 15px;
    font-weight: 600;
    color: #1D2129;
    text-align: center;
    margin: 4px 0 10px;
}
// 招标文件原文
.file-origin {
    .pdf-page {
        position: relative;
        border-radius: 4px;
        &.region-active {
            box-shadow: inset 2px 0 0 #2B6CF6;
        }
        // 虚线联动锚点（不可见，定位到命中文本左边缘垂直中心）
        .line-anchor {
            position: absolute;
            left: 0;
            top: 0;
            width: 1px;
            height: 1px;
        }
        // 当前联动卡片命中文本的高亮框
        .pdf-hit-mark {
            position: absolute;
            pointer-events: none;
            background: rgba(43, 108, 246, 0.25);
            border-radius: 2px;
        }
    }
    .doc-img {
        width: 100%;
        display: block;
    }
    .word-preview {
        padding: 8px;
        box-sizing: border-box;
        :deep(.docx-wrapper) {
            background: transparent;
            padding: 0;
        }
        // 页面宽度占满容器，超出部分按比例压缩
        :deep(.docx-wrapper > section.docx) {
            width: 100% !important;
            margin: 0 !important;
            padding: 0 !important;
            box-shadow: none;
        }
    }
}
.file-text {
    .file-para {
        margin: 0 0 8px;
        padding: 2px 6px;
        border-radius: 4px;
        font-size: 14px;
        color: #4E5969;
        line-height: 22px;
        word-break: break-all;
        &.region-active {
            background: #E9F1FC;
            box-shadow: inset 2px 0 0 #2B6CF6;
        }
    }
}
// 关键信息抽取（第2步内容）
.kv-section {
    margin-bottom: 12px;
    .kv-sec-title {
        margin-bottom: 4px;
        font-size: 14px;
        font-weight: 600;
        color: #1D2129;
    }
    .kv-row {
        display: flex;
        padding: 6px 8px;
        border-radius: 4px;
        font-size: 13px;
        line-height: 1.6;
        &.region-active {
            background: #E9F1FC;
            box-shadow: inset 2px 0 0 #2B6CF6;
        }
        .kv-label {
            flex: 0 0 110px;
            color: #4E5969;
            word-break: break-all;
        }
        .kv-value {
            flex: 1;
            min-width: 0;
            color: #1D2129;
            white-space: pre-line;
            word-break: break-all;
        }
    }
}
.extract-empty {
    padding: 40px 0;
    text-align: center;
    font-size: 13px;
    color: #86909C;
}
// 中间：响应依据
.mid-panel {
    flex: 0 0 260px;
    background: linear-gradient(180deg, #F4F8FF 0%, #FBF6FC 100%);
    // 隐藏滚动条，保留滚轮滑动
    .panel-body {
        scrollbar-width: none; // Firefox
        -ms-overflow-style: none; // IE/Edge
        &::-webkit-scrollbar {
            display: none; // Chrome/Safari
        }
    }
    .basis-card {
        position: relative;
        border-radius: 10px;
        padding: 12px 14px;
        margin-bottom: 14px;
        cursor: pointer;
        border: 1.5px solid transparent;
        transition: border-color 0.3s ease, box-shadow 0.3s ease, transform 0.3s ease;
        .basis-top {
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .basis-type {
            font-size: 15px;
            font-weight: 500;
        }
        .basis-score {
            font-size: 14px;
        }
        .basis-title {
            margin-top: 4px;
            font-size: 15px;
            font-weight: 600;
            color: #1D2129;
            line-height: 20px;
        }
        &.blue {
            background: #EAF1FE;
            border-color: #8FB2F5;
            .basis-type, .basis-score { color: #2B6CF6; }
        }
        &.teal {
            background: #E5FAF6;
            border-color: #6FD6C9;
            .basis-type, .basis-score { color: #12A493; }
        }
        &.purple {
            background: #F2EDFA;
            border-color: #BBA3DE;
            .basis-type, .basis-score { color: #7B5DC7; }
        }
        &.active {
            border-width: 2px;
            box-shadow: 0 4px 12px rgba(43, 108, 246, 0.18);
            &::before, &::after {
                content: '';
                position: absolute;
                top: 50%;
                transform: translateY(-50%);
                width: 4px;
                height: 20px;
                border-radius: 2px;
                background: #2B6CF6;
            }
            &::before { left: -3px; }
            &::after { right: -3px; }
        }
    }
}
// 右侧：大纲编辑
.right-panel {
    flex: 1;
}
.chapter {
    border: 1px solid #DEE3F4;
    border-radius: 10px;
    margin-bottom: 14px;
    overflow: hidden;
    transition: border-color 0.3s ease, box-shadow 0.3s ease;
    &.active {
        border-color: #2B6CF6;
        box-shadow: 0 4px 12px rgba(43, 108, 246, 0.12);
        .chapter-head {
            background: #EAF2FE;
        }
    }
    .chapter-head {
        display: flex;
        align-items: center;
        padding: 10px 16px;
        font-size: 15px;
        font-weight: 600;
        color: #2B6CF6;
        background: #FDFDFD;
        border-bottom: 1px solid #DEE3F4;
        transition: background 0.3s ease;
        cursor: pointer;
        .chapter-icon {
            width: 18px;
            height: 18px;
            margin-right: 8px;
        }
        .chapter-title-input {
            flex: 1;
            :deep(.el-input__wrapper) {
                background: #FFFFFF;
            }
        }
    }
    .chapter-body {
        padding: 12px 20px;
        .chapter-content {
            margin-bottom: 12px;
            font-size: 14px;
            color: #4E5969;
            line-height: 24px;
            white-space: pre-wrap;
        }
        .chapter-content-input {
            margin-bottom: 12px;
            :deep(.el-textarea__inner) {
                font-size: 14px;
                color: #4E5969;
                line-height: 24px;
            }
        }
        .section {
            margin-bottom: 12px;
        }
        .add-section {
            display: flex;
            align-items: center;
            padding: 4px 0;
            font-size: 14px;
            color: #2B6CF6;
            cursor: pointer;
            img {
                width: 14px;
                height: 14px;
                margin-right: 4px;
            }
        }
    }
    .chapter-ops {
        display: flex;
        align-items: center;
        flex-wrap: wrap;
        row-gap: 8px;
        padding: 10px 16px;
        border-top: 1px solid #EBEDF3;
        .op-btn {
            display: flex;
            align-items: center;
            flex-shrink: 0;
            white-space: nowrap;
            margin-right: 24px;
            font-size: 14px;
            color: #2B6CF6;
            cursor: pointer;
            img {
                width: 14px;
                height: 14px;
                margin-right: 4px;
            }
            .el-icon {
                font-size: 15px;
                margin-right: 4px;
            }
            &.disabled {
                color: #C4C9D4;
                cursor: not-allowed;
                img {
                    opacity: 0.4;
                }
                .el-icon {
                    opacity: 0.4;
                }
            }
        }
        .ops-right {
            margin-left: auto;
            flex-shrink: 0;
            white-space: nowrap;
        }
    }
}
.add-chapter {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 12px 0;
    font-size: 15px;
    color: #2B6CF6;
    cursor: pointer;
    img {
        width: 14px;
        height: 14px;
        margin-right: 6px;
    }
}
// 设为子章节弹窗
.sub-dialog-tip {
    margin-bottom: 12px;
    font-size: 14px;
    color: #4E5969;
    line-height: 22px;
}
.sub-target-tree {
    max-height: 360px;
    overflow: auto;
    :deep(.el-tree-node__content) {
        height: 32px;
        font-size: 14px;
    }
}
.sub-dialog-footer {
    display: flex;
    justify-content: center;
}
.footer {
    display: flex;
    justify-content: center;
    margin: 48px 0 0px;
    .next-btn {
        width: 140px;
        height: 40px;
        border-radius: 8px;
        font-size: 15px;
        .next-icon {
            margin-left: 4px;
        }
    }
}
/* ===== 信鸽智投 · 大纲生成 ===== */
.panel {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border: 1px solid #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 1px 0 rgba(255, 255, 255, .95) inset, 0 28px 50px -40px rgba(7, 86, 66, .45);
}
.link-path {
    stroke: #C9A227;
    opacity: .7;
}
.panel-title {
    color: #0B2A24;
    .title-icon {
        width: 18px;
        height: 18px;
        margin-right: 8px;
        stroke: #00A97F;
        fill: none;
        stroke-width: 1.6;
        stroke-linecap: round;
        stroke-linejoin: round;
    }
}
.left-panel {
    flex: 0 0 33%;
}
.left-tabs {
    border-bottom-color: #E9F7F2;
    .left-tab {
        color: #5A7B73;
        padding-bottom: 9px;
        .tab-icon {
            display: none;
        }
        &.active {
            color: #00795C;
            border-bottom-color: #00A97F;
        }
    }
}
.table-title {
    color: #0B2A24;
}
.file-text .file-para {
    color: #43635B;
    &.region-active {
        background: #ECFDF7;
        box-shadow: inset 2px 0 0 #00A97F;
        color: #00795C;
    }
}
.kv-section .kv-sec-title {
    color: #0B2A24;
}
.kv-row {
    &.region-active {
        background: #ECFDF7;
        box-shadow: inset 2px 0 0 #00A97F;
    }
    .kv-label {
        color: #5A7B73;
    }
    .kv-value {
        color: #123A32;
    }
}
.mid-panel {
    flex: 0 0 264px;
    background: linear-gradient(155deg, #00795C 0%, #00A97F 44%, #19C6C6 100%);
    border-color: transparent;
    box-shadow: 0 30px 52px -34px rgba(0, 121, 92, .7), inset 0 1px 0 rgba(255, 255, 255, .35), inset 0 0 0 1px rgba(232, 195, 106, .3);
    .panel-title {
        color: #FFFFFF;
        .title-icon {
            stroke: #FFFFFF;
        }
    }
}
.basis-card {
    background: rgba(255, 255, 255, .96);
    border: 1px solid rgba(255, 255, 255, .65);
    border-left: 4px solid #FFC53D;
    border-radius: 14px;
    box-shadow: 0 12px 24px -20px rgba(0, 80, 60, .5);
    &.blue {
        background: #FFFFFF;
        border-color: #D8EEE7;
        border-left-color: #00A97F;
        .basis-type, .basis-score { color: #00795C; }
    }
    &.teal {
        background: #FFFFFF;
        border-color: #D8EEE7;
        border-left-color: #19C6C6;
        .basis-type, .basis-score { color: #0E7F6B; }
    }
    &.purple {
        background: #FFFFFF;
        border-color: #D8EEE7;
        border-left-color: #C9A227;
        .basis-type, .basis-score { color: #A67C00; }
    }
    .basis-title {
        color: #0B2A24;
    }
    .basis-score {
        font-weight: 800;
    }
    &.active {
        border-width: 1px;
        box-shadow: 0 0 0 2px #FFC53D, 0 18px 30px -18px rgba(60, 20, 120, .28);
        &::before, &::after {
            background: #C9A227;
        }
    }
}
.right-panel {
    .panel-body {
        counter-reset: chapter;
    }
}
.chapter {
    border: 1px solid #E9F7F2;
    border-radius: 14px;
    background: #FFFFFF;
    box-shadow: 0 10px 22px -26px rgba(7, 86, 66, .4);
    counter-increment: chapter;
    &.active {
        border-color: #B9ECDC;
        background: linear-gradient(180deg, #F3FDF9, #FFFFFF);
        box-shadow: 0 0 0 3px rgba(0, 169, 127, .09), 0 18px 32px -24px rgba(0, 121, 92, .4);
        .chapter-head {
            background: #ECFDF7;
        }
    }
    .chapter-head {
        padding: 10px 16px;
        color: #0B2A24;
        background: #FBFEFC;
        border-bottom-color: #E9F7F2;
        &::before {
            content: counter(chapter, decimal-leading-zero);
            flex-shrink: 0;
            width: 30px;
            font-size: 18px;
            font-weight: 800;
            line-height: 1;
            color: #00A97F;
            letter-spacing: -.02em;
        }
        .chapter-icon {
            display: none;
        }
        .chapter-title-input {
            :deep(.el-input__wrapper) {
                background: #FFFFFF;
            }
        }
    }
    &.active .chapter-head::before {
        color: #C08A1E;
    }
    .chapter-body {
        .chapter-content {
            color: #43635B;
        }
        .add-section {
            color: #00795C;
        }
    }
    .chapter-ops {
        border-top-color: #E9F7F2;
        .op-btn {
            color: #00795C;
            &.disabled {
                color: #C4D8D1;
            }
        }
        .ops-right {
            :deep(.el-button--primary) {
                background: linear-gradient(120deg, #00795C, #00A97F 55%, #19C6C6) !important;
                border: none;
                border-radius: 9px;
            }
            :deep(.el-button--default) {
                border-radius: 9px;
            }
        }
    }
}
.add-chapter {
    color: #00795C;
    border: 1px dashed #A9E6D5;
    border-radius: 12px;
    background: #F2FDF9;
}
.footer {
    margin: 26px 0 6px;
    .next-btn {
        width: 150px;
        height: 46px;
        border-radius: 14px;
        font-size: 15px;
        letter-spacing: .06em;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        gap: 8px;
        .next-icon {
            margin-left: 4px;
        }
        .next-bird {
            width: 18px;
            height: 18px;
            stroke: #FFFFFF;
            fill: none;
            stroke-width: 1.5;
            stroke-linecap: round;
            stroke-linejoin: round;
        }
    }
}
.sub-dialog-tip {
    color: #5A7B73;
}
.sub-dialog-footer {
    :deep(.el-button--primary) {
        border-radius: 10px;
    }
}

/* 大纲生成：拉高三栏高度 + 右上角「下一步」 */
.outline-box {
    min-height: calc(100vh - 230px);
}
.panel-title-actions {
    margin-left: auto;
    display: flex;
    align-items: center;
}
.top-next-btn {
    height: 32px;
    padding: 0 16px;
    border-radius: 9px;
    font-size: 13px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
}
.top-next-btn .next-bird {
    width: 15px;
    height: 15px;
    fill: none;
}
</style>
