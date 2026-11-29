<template>
    <div class="container">
        <div class="extract-box">
            <!-- 左侧：招标文件预览 -->
            <div class="doc-panel">
                <div class="doc-header">
                    <span class="doc-tag-text">招标文件</span>
                    <div class="doc-title">{{ docTitle }}</div>
                    <!-- 镂空按钮：全屏查看原文件 -->
                    <div class="view-origin-btn" v-if="page.fileType && page.fileUrl" @click="openFullscreen">查看原文件</div>
                </div>
                <div class="doc-preview" ref="previewRef" v-loading="page.previewLoading" @mouseup="onDocMouseup">
                    <!-- pdf 原始文件 -->
                    <template v-if="page.fileType === 'pdf'">
                        <div class="pdf-page" v-for="item in page.numPages" :key="item" :ref="el => setPdfPageRef(el, item)">
                            <pdf :src="page.fileUrl" :page="item" style="width:100%"></pdf>
                            <!-- 透明文本层：canvas 渲染的 pdf 无法划词，叠加一层可选择的透明文字 -->
                            <div class="pdf-text-layer">
                                <span v-for="(span, spanIndex) in (page.pdfTextItems[item] || [])" :key="spanIndex" :style="span.style">{{ span.text }}</span>
                            </div>
                            <div class="pdf-mark" v-for="(mark, markIndex) in (page.pdfMarks[item] || [])" :key="markIndex" :style="mark"></div>
                        </div>
                    </template>
                    <!-- word 原始文件 -->
                    <div v-else-if="page.fileType === 'word'" ref="wordRef" class="word-preview"></div>
                    <!-- txt 原始文件 -->
                    <pre v-else-if="page.fileType === 'txt'" class="txt-preview"><template v-for="(seg, segIndex) in txtSegments" :key="segIndex"><span v-if="seg.mark" class="extract-mark">{{ seg.text }}</span><template v-else>{{ seg.text }}</template></template></pre>
                    <!-- 图片 原始文件 -->
                    <img v-else-if="page.fileType === 'image'" class="doc-img" :src="page.fileUrl" alt="招标文件预览" />
                    <!-- 无文件或不支持的格式：设计稿占位图 -->
                    <img v-else class="doc-img" src="@/assets/img/aiDoc/tender/doc_preview.png" alt="招标文件预览" />
                    <!-- 选中文本后出现的插入关键信息按钮 -->
                    <div class="insert-info-btn" v-if="page.selBtn.show"
                        :style="{ left: page.selBtn.left + 'px', top: page.selBtn.top + 'px' }"
                        @mousedown.prevent @click="openInsertDialog">插入关键信息</div>
                </div>
            </div>
            <!-- 右侧：招标关键信息 -->
            <div class="info-panel">
                <div class="info-title">
                    <span>招标关键信息</span>
                    <div class="info-title-actions">
                        <span class="export-btn" @click="exportKeyInfo">导出</span>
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
                <div class="info-tabs">
                    <div class="tab-item" v-for="tab in page.tabs" :key="tab.value"
                        :class="[page.activeTab === tab.value && 'active']"
                        @click="page.activeTab = tab.value">{{ tab.label }}</div>
                </div>
                <div class="info-content" v-loading="page.extractLoading">
                    <template v-if="page.tabSections[page.activeTab]?.length">
                        <div class="info-section" v-for="section in page.tabSections[page.activeTab]" :key="section.title">
                            <div class="section-header" title="右键可删除该分组" @contextmenu.prevent="openSectionMenu($event, section)">
                                <el-icon class="section-icon"><component :is="section.icon" /></el-icon>
                                <span>{{ section.title }}</span>
                            </div>
                            <div class="section-table">
                                <div class="section-row" v-for="row in section.rows" :key="row.label">
                                    <!-- 点击标签可在左侧文档定位高亮该行的值，右键弹出删除节点菜单 -->
                                    <div class="row-label" title="点击在原文中定位，右键可删除该节点"
                                        @click="locateValue(row.value)"
                                        @contextmenu.prevent="openRowMenu($event, section, row)">{{ row.label }}</div>
                                    <el-input class="row-value" :class="[row.highlight && 'highlight']"
                                        v-model="row.value" type="textarea" autosize />
                                </div>
                            </div>
                        </div>
                    </template>
                    <div class="info-empty" v-else>{{ page.extractLoading ? '关键信息提取中...' : '暂无数据' }}</div>
                </div>
            </div>
        </div>
        <!-- 招标原文件全屏查看 -->
        <el-dialog v-model="page.previewVisible" fullscreen append-to-body class="doc-fullscreen-dialog" :show-close="false">
            <div class="fullscreen-header">
                <span class="fullscreen-title">{{ docTitle }}</span>
            </div>
            <div class="fullscreen-body" ref="fullScrollRef" @scroll="onFullScroll">
                <div class="fullscreen-preview">
                    <pdf v-if="page.fileType === 'pdf'" v-for="item in page.numPages" :key="item" :src="page.fileUrl" :page="item" style="width:100%"></pdf>
                    <div v-else-if="page.fileType === 'word'" ref="wordFullRef" class="word-preview"></div>
                    <pre v-else-if="page.fileType === 'txt'" class="txt-preview">{{ page.txtContent }}</pre>
                    <img v-else-if="page.fileType === 'image'" class="doc-img" :src="page.fileUrl" alt="招标文件预览" />
                </div>
            </div>
            <!-- 关闭按钮固定右上角，滚动内容时一直显示 -->
            <div class="fullscreen-close" @click="page.previewVisible = false">
                <el-icon><Close /></el-icon>
            </div>
            <!-- 返回顶部 -->
            <div class="back-top" v-show="page.showBackTop" @click="backToTop">
                <el-icon><Top /></el-icon>
                <span>返回顶部</span>
            </div>
        </el-dialog>
        <!-- 插入关键信息弹窗 -->
        <el-dialog v-model="page.insertVisible" title="插入关键信息" :width="600" append-to-body
            :close-on-click-modal="false" class="insert-dialog">            <div class="insert-panel">
                <el-form label-position="left" label-width="90px">
                    <el-form-item required label="所属分类:">
                        <el-select v-model="insertForm.tab" style="width: 100%">
                            <el-option v-for="t in page.tabs" :key="t.value" :label="t.label" :value="t.value" />
                        </el-select>
                    </el-form-item>
                    <el-form-item label="分组标题:">
                        <el-input v-model="insertForm.section" placeholder="默认：其他" maxlength="50" />
                    </el-form-item>
                    <el-form-item label="信息标题:">
                        <el-input v-model="insertForm.label" placeholder="默认：补充项" maxlength="50" />
                    </el-form-item>
                    <el-form-item required label="内容:">
                        <el-input v-model="insertForm.value" type="textarea" :rows="5" maxlength="2000" show-word-limit />
                    </el-form-item>
                </el-form>
            </div>
            <template #footer>
                <div class="insert-footer">
                    <el-button type="primary" @click="confirmInsert">确定</el-button>
                    <el-button @click="page.insertVisible = false">取消</el-button>
                </div>
            </template>
        </el-dialog>
        <!-- 关键信息右键操作菜单：删除当前节点/分组 -->
        <teleport to="body">
            <div v-if="page.ctxMenu.show" class="ctx-menu-mask" @click="closeCtxMenu" @contextmenu.prevent="closeCtxMenu">
                <div class="ctx-menu" :style="{ left: page.ctxMenu.left + 'px', top: page.ctxMenu.top + 'px' }" @click.stop>
                    <div class="ctx-menu-item" @click="confirmDeleteNode">
                        <img src="@/assets/img/aiDoc/tender/icon_del.png" alt="" />
                        <span>{{ page.ctxMenu.type === 'section' ? '删除当前分组' : '删除当前节点' }}</span>
                    </div>
                </div>
            </div>
        </teleport>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onBeforeUnmount, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import pdf from 'vue3-pdf'
import axios from 'axios'
import request from '@/utils/request'
import { renderAsync } from 'docx-preview'
import { ElMessage, ElMessageBox } from 'element-plus'
import { debounce } from '@/utils'
import { chatMessages } from '@/agent/messages'
import { keyAgentInfo } from '@/agent/api'
import { DifyKeyApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'
import { openDownloadDialog } from '@/utils/download'
import { exportHTMLTextToWord } from '../../docEditor/components/service/utils'
import { parseExtractToTabs } from './service/extractParse'
import { normChar, normalizeStr, findMatch, buildNormalized } from './service/textMatch'

export default defineComponent({
    name: 'stepExtract',
    components: {
        pdf,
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
        const router = useRouter()
        const wordRef = ref()
        const wordFullRef = ref() // 全屏弹窗中的 word 渲染容器
        const fullScrollRef = ref() // 全屏弹窗内容滚动容器
        const previewRef = ref() // 左侧文档预览容器
        // pdf 文档对象与页元素不走响应式，避免 pdf.js 内部私有字段被 Proxy 破坏
        let pdfDoc: any = null
        // 本地上传的原始文件，渲染时直接复用，避免 axios 请求 blob: 地址报错
        let rawFile: File | null = null
        // 跨组件重挂载缓存本地上传的原始文件（按文件名匹配）：向导切回第1步时 fileList 被深拷贝，raw File 会丢失
        let cachedRawFile: { name: string, file: File } | null = null
        const pdfPageEls: Record<number, HTMLElement> = {}
        const setPdfPageRef = (el, pageNum) => {
            if (el) pdfPageEls[pageNum] = el
            else delete pdfPageEls[pageNum]
        }
        const state = reactive({
            page: {
                activeTab: 'base',
                tabs: [
                    { label: '基础信息', value: 'base' },
                    { label: '资格审查', value: 'qualification' },
                    { label: '采购需求', value: 'purchase' },
                    { label: '评分标准', value: 'score' },
                    { label: '废标项', value: 'reject' },
                ],
                // 设计稿示例数据，接口失败时兜底展示
                tabSections: {
                    base: [
                        {
                            title: '项目信息',
                            icon: 'Document',
                            rows: [
                                { label: '标题', value: '城发集团人工智能大模型管理平台招标文件' },
                                { label: '项目名称', value: '湛江城发集团人工智能大模型管理平台', highlight: true },
                                { label: '项目编号', value: 'GFSGG46465869' },
                                { label: '项目地点', value: 'XX市' },
                                { label: '项目预算', value: '5646W' },
                            ],
                        },
                        {
                            title: '甲方信息',
                            icon: 'User',
                            rows: [
                                { label: '标题', value: '城发集团人工智能大模型管理平台招标文件' },
                                { label: '采购人', value: '赵五' },
                            ],
                        },
                        {
                            title: '代理机构信息',
                            icon: 'OfficeBuilding',
                            rows: [
                                { label: '标题', value: '城发集团人工智能大模型管理平台招标文件' },
                                { label: '采购人', value: '赵五' },
                            ],
                        },
                    ],
                    qualification: [],
                    purchase: [],
                    score: [],
                    reject: [],
                },
                extractLoading: false, // 关键信息提取中
                agentUser: '', // 关键信息提取应用的用户标识
                // 原始招标文件预览
                fileUrl: '',
                fileType: '', // pdf | word | txt | image | ''(占位图)
                numPages: 0,
                txtContent: '',
                previewLoading: false,
                previewVisible: false, // 原文件全屏查看弹窗
                showBackTop: false, // 全屏查看是否显示返回顶部
                // 选中文本后出现的"插入关键信息"浮动按钮
                selBtn: { show: false, left: 0, top: 0 },
                selText: '', // 当前选中的文本
                insertVisible: false, // 插入关键信息弹窗
                // 手动插入的关键信息（随表单保存，回退步骤时恢复）
                manualInfo: [] as any[],
                // 当前定位高亮：pdf 为各页高亮块坐标，txt 为高亮分段关键词
                pdfMarks: {},
                txtMarks: [] as string[],
                // pdf 透明文本层：各页可划词选择的文字块（canvas 本身不支持选择）
                pdfTextItems: {} as Record<number, any[]>,
                // 关键信息右键操作菜单：删除当前节点（row）/ 当前分组（section）
                ctxMenu: { show: false, left: 0, top: 0, type: '' as 'row' | 'section' | '', section: null as any, row: null as any },
            },
            // 插入关键信息弹窗表单：所属分类 / 分组标题 / 信息标题 / 内容
            insertForm: {
                tab: 'base',
                section: '其他',
                label: '补充项',
                value: '',
            },
        })
        // 招标文件标题：取第1步上传文件名，无则用设计稿示例
        const docTitle = computed(() => {
            return prop.data?.title || '湛江城发集团人工智能大模型管理平台'
        })
        const getFileType = (name = '') => {
            const lower = name.toLowerCase()
            if (/\.pdf(\?|$)/.test(lower)) return 'pdf'
            if (/\.(doc|docx)(\?|$)/.test(lower)) return 'word'
            if (/\.txt(\?|$)/.test(lower)) return 'txt'
            if (/\.(png|jpe?g|gif|bmp|webp)(\?|$)/.test(lower)) return 'image'
            return ''
        }
        const loadPdf = (url) => {
            state.page.previewLoading = true
            const loadingTask = pdf.createLoadingTask(url)
            loadingTask.promise.then((res) => {
                pdfDoc = res
                state.page.numPages = res.numPages
                nextTick(() => renderPdfTextLayers())
            }).catch((e) => {
                console.error('pdf 加载失败', e)
                state.page.fileType = ''
            }).finally(() => {
                state.page.previewLoading = false
            })
        }
        // pdf 透明文本层：按页把文字块以透明 span 覆盖在 canvas 上，使 pdf 可以划词选择
        const pdfTextDonePages = new Set<number>()
        let pdfTextRetryTimer: any = null
        const renderPdfTextLayers = async () => {
            if (!pdfDoc || state.page.fileType !== 'pdf') return
            let pending = 0
            for (let n = 1; n <= pdfDoc.numPages; n++) {
                if (pdfTextDonePages.has(n)) continue
                const el = pdfPageEls[n]
                // canvas 未渲染完成时容器无尺寸，稍后重试
                if (!el || !el.clientWidth || !el.clientHeight) {
                    pending++
                    continue
                }
                const pdfPage = await pdfDoc.getPage(n)
                const { items } = await pdfPage.getTextContent()
                const viewport = pdfPage.getViewport({ scale: 1 })
                const scaleX = el.clientWidth / viewport.width
                const scaleY = el.clientHeight / viewport.height
                // 坐标换算与 locateInPdf 一致：pdf 原点在左下角，转为相对页容器的 css 坐标
                state.page.pdfTextItems[n] = items
                    .filter((item) => item.str)
                    .map((item) => {
                        const height = item.height || Math.abs(item.transform[3]) || 0
                        return {
                            text: item.str,
                            style: {
                                left: item.transform[4] * scaleX + 'px',
                                top: (viewport.height - item.transform[5] - height) * scaleY + 'px',
                                fontSize: Math.max(height * scaleY, 1) + 'px',
                            },
                        }
                    })
                pdfTextDonePages.add(n)
            }
            if (pending) {
                clearTimeout(pdfTextRetryTimer)
                pdfTextRetryTimer = setTimeout(renderPdfTextLayers, 300)
            }
        }
        // 窗口尺寸变化时 canvas 尺寸变化，文本层需按新尺寸重算
        const onWindowResize = debounce(() => {
            if (state.page.fileType !== 'pdf') return
            pdfTextDonePages.clear()
            state.page.pdfTextItems = {}
            renderPdfTextLayers()
        }, 300)
        // 拉取 word 文件内容为 File 对象（本地文件直接复用内存中的 File，远程 blob 地址才走请求）
        const fetchWordFile = async (url) => {
            if (rawFile) return rawFile
            const res = await axios.get(url, { responseType: 'blob' })
            const typeArr = url.split('.')
            const type = 'file.' + typeArr[typeArr.length - 1]
            return new File([res.data], type)
        }
        const loadWord = (url) => {
            state.page.previewLoading = true
            fetchWordFile(url).then(async (file) => {
                await nextTick()
                // ignoreWidth/ignoreHeight：不按原始页宽渲染，按容器宽度占满压缩显示
                return renderAsync(file, wordRef.value, undefined, { ignoreWidth: true, ignoreHeight: true })
            }).catch((e) => {
                console.error('word 加载失败', e)
                state.page.fileType = ''
            }).finally(() => {
                state.page.previewLoading = false
            })
        }
        const loadTxt = (url) => {
            state.page.previewLoading = true
            // 本地文件直接读内存中的 File，远程地址才走请求
            const read: Promise<string> = rawFile ? rawFile.text() : axios.get(url).then(res => res.data)
            read.then((text) => {
                state.page.txtContent = text
            }).catch((e) => {
                console.error('txt 加载失败', e)
                state.page.fileType = ''
            }).finally(() => {
                state.page.previewLoading = false
            })
        }
        // 初始化原始文件预览
        const initPreview = () => {
            const file: any = (prop.fileList || []).find((item: any) => item.status === 'success') || prop.fileList?.[0]
            // 本地上传的文件优先用本地 File 对象生成 blob 地址预览；
            // Dify 返回的 preview_url 是相对路径且需鉴权，前端无法直接访问；
            // raw 被深拷贝销毁时按文件名回退到组件缓存的 File
            const sameFile = cachedRawFile && (file?.name === cachedRawFile.name || file?.data?.fileName === cachedRawFile.name)
            const localFile = file?.raw instanceof Blob ? file.raw : (sameFile ? cachedRawFile?.file : null)
            if (file?.raw instanceof Blob) cachedRawFile = { name: file.name || file.raw.name, file: file.raw }
            const url = localFile ? URL.createObjectURL(localFile) : (file?.data?.fileUrl || file?.targetUrl || '')
            rawFile = localFile || null
            pdfDoc = null
            state.page.numPages = 0
            state.page.txtContent = ''
            state.page.pdfMarks = {}
            state.page.txtMarks = []
            state.page.pdfTextItems = {}
            pdfTextDonePages.clear()
            clearTimeout(pdfTextRetryTimer)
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
        watch(() => prop.fileList, () => {
            initPreview()
        }, { deep: true })
        // 点击预览区全屏查看原文件
        const openFullscreen = () => {
            if (!state.page.fileType || !state.page.fileUrl) return
            state.page.previewVisible = true
            state.page.showBackTop = false
            if (state.page.fileType === 'word') {
                // word 需要在弹窗容器里重新渲染一次
                nextTick(() => {
                    fetchWordFile(state.page.fileUrl).then((file) => {
                        return renderAsync(file, wordFullRef.value, undefined, { ignoreWidth: true, ignoreHeight: true })
                    }).catch((e) => {
                        console.error('word 全屏渲染失败', e)
                    })
                })
            }
        }
        // 全屏查看滚动超过一屏后显示返回顶部
        const onFullScroll = (e) => {
            state.page.showBackTop = e.target.scrollTop > 200
        }
        const backToTop = () => {
            fullScrollRef.value?.scrollTo({ top: 0, behavior: 'smooth' })
        }
        // 文档区域选择文本：出现"插入关键信息"浮动按钮
        const onDocMouseup = () => {
            const sel = window.getSelection()
            const text = sel?.toString().trim() || ''
            const root = previewRef.value
            if (!text || !root || !sel.rangeCount || !root.contains(sel.getRangeAt(0).commonAncestorContainer)) {
                state.page.selBtn.show = false
                return
            }
            const rect = sel.getRangeAt(0).getBoundingClientRect()
            const box = root.getBoundingClientRect()
            // 定位到选区末尾下方，水平居中；防止超出容器左右边界
            let left = rect.right - box.left + root.scrollLeft
            const top = rect.bottom - box.top + root.scrollTop + 8
            left = Math.min(Math.max(left, 60), box.width - 60)
            state.page.selBtn = { show: true, left, top }
            state.page.selText = text
        }
        // 点击"插入关键信息"：打开弹窗，内容默认填入选中文案
        const openInsertDialog = () => {
            state.insertForm = {
                tab: state.page.activeTab || 'base',
                section: '其他',
                label: '补充项',
                value: state.page.selText,
            }
            state.page.insertVisible = true
            state.page.selBtn.show = false
        }
        // 向指定分类插入一行关键信息（分组标题相同则并入已有分组）
        const insertRow = (tab, secTitle, rowLabel, value) => {
            const sections = state.page.tabSections[tab] || (state.page.tabSections[tab] = [])
            let sec = sections.find(s => s.title === secTitle)
            if (!sec) {
                sec = { title: secTitle, icon: 'Document', rows: [] }
                sections.push(sec)
            }
            sec.rows.push({ label: rowLabel, value, highlight: false })
        }
        // 弹窗确认插入
        const confirmInsert = () => {
            const { tab, section, label, value } = state.insertForm
            if (!String(value || '').trim()) {
                ElMessage.warning('内容不能为空')
                return
            }
            const secTitle = String(section || '').trim() || '其他'
            const rowLabel = String(label || '').trim() || '补充项'
            const text = String(value).trim()
            insertRow(tab, secTitle, rowLabel, text)
            // 手动插入的信息随表单保存，回退步骤再进入时恢复
            state.page.manualInfo.push({ tab, section: secTitle, label: rowLabel, value: text })
            emit('update:data', { ...prop.data, manualInfo: state.page.manualInfo, extractView: state.page.tabSections })
            state.page.insertVisible = false
            ElMessage.success('已插入关键信息')
        }
        // 文本转义：导出拼接 HTML 时避免内容里的 <>& 破坏结构，换行转 <br>
        const escapeHtml = (val) => String(val ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
        // 右键信息行：弹出删除当前节点菜单（贴边时向屏幕内收拢）
        const openRowMenu = (e: MouseEvent, section, row) => {
            state.page.ctxMenu = {
                show: true,
                left: Math.min(e.clientX, window.innerWidth - 160),
                top: Math.min(e.clientY, window.innerHeight - 60),
                type: 'row',
                section,
                row,
            }
        }
        // 右键分组标题：弹出删除当前分组菜单
        const openSectionMenu = (e: MouseEvent, section) => {
            state.page.ctxMenu = {
                show: true,
                left: Math.min(e.clientX, window.innerWidth - 160),
                top: Math.min(e.clientY, window.innerHeight - 60),
                type: 'section',
                section,
                row: null,
            }
        }
        const closeCtxMenu = () => {
            state.page.ctxMenu.show = false
        }
        // 确认删除节点/分组：同步移除手动插入记录，避免重新抽取时被追加回来
        const confirmDeleteNode = () => {
            const { type, section, row } = state.page.ctxMenu
            closeCtxMenu()
            if (!section) return
            const tab = state.page.activeTab
            if (type === 'row') {
                ElMessageBox.confirm(`确定删除节点"${row?.label || ''}"吗？`, '提示', { type: 'warning' }).then(() => {
                    const idx = section.rows.indexOf(row)
                    if (idx > -1) section.rows.splice(idx, 1)
                    state.page.manualInfo = state.page.manualInfo.filter(m =>
                        !(m.tab === tab && m.section === section.title && m.label === row.label && m.value === row.value))
                    syncExtractView()
                    ElMessage.success('已删除')
                }).catch(() => {})
            } else {
                ElMessageBox.confirm(`确定删除分组"${section.title}"及其全部内容吗？`, '提示', { type: 'warning' }).then(() => {
                    const list = state.page.tabSections[tab] || []
                    const idx = list.indexOf(section)
                    if (idx > -1) list.splice(idx, 1)
                    state.page.manualInfo = state.page.manualInfo.filter(m =>
                        !(m.tab === tab && m.section === section.title))
                    syncExtractView()
                    ElMessage.success('已删除')
                }).catch(() => {})
            }
        }
        // 导出全部关键信息为 Word
        const exportKeyInfo = () => {
            const cell = 'style="border:1px solid #86909C;padding:6px 12px;"'
            const cellLabel = 'style="border:1px solid #86909C;padding:6px 12px;background:#F0F5FF;width:30%;"'
            // 标题同时写内联样式、align 属性和样式表：Word 对 h1 的内联 text-align 支持不稳定，三者叠加确保居中
            let html = `<h1 class="key-info-title" align="center" style="text-align:center;">招标关键信息</h1>`
            let has = false
            state.page.tabs.forEach((tab) => {
                const sections = state.page.tabSections[tab.value] || []
                if (!sections.length) return
                has = true
                html += `<h2>${escapeHtml(tab.label)}</h2>`
                sections.forEach((sec) => {
                    html += `<h3>${escapeHtml(sec.title)}</h3>`
                    html += '<table style="border-collapse:collapse;width:100%;">'
                    sec.rows.forEach((row) => {
                        html += `<tr><td ${cellLabel}>${escapeHtml(row.label)}</td><td ${cell}>${escapeHtml(row.value).replace(/\n/g, '<br>')}</td></tr>`
                    })
                    html += '</table>'
                })
            })
            if (!has) {
                ElMessage.warning('暂无可导出的关键信息')
                return
            }
            openDownloadDialog({
                fileName: '招标关键信息.docx',
                download: (fileName) => exportHTMLTextToWord(html, {
                    title: fileName.replace(/\.docx$/i, ''),
                    css: '.key-info-title{text-align:center;}',
                }),
            })
        }
        // 空值占位横杆
        const EMPTY_TEXT = '—'
        // 清除上一次定位高亮
        const clearMarks = () => {
            state.page.pdfMarks = {}
            state.page.txtMarks = []
            const root = wordRef.value
            if (!root) return
            root.querySelectorAll('span.extract-mark').forEach((el) => {
                const parent = el.parentNode as Node
                while (el.firstChild) parent.insertBefore(el.firstChild, el)
                parent.removeChild(el)
            })
            root.normalize()
        }
        // pdf：逐页搜索各段文本，命中页按文本坐标叠加高亮块并滚动到首个命中页
        const locateInPdf = async (keywords: string[]) => {
            if (!pdfDoc) return
            const marks: Record<number, any[]> = {}
            let firstEl: HTMLElement | null = null
            for (let n = 1; n <= pdfDoc.numPages; n++) {
                const pdfPage = await pdfDoc.getPage(n)
                const { items } = await pdfPage.getTextContent()
                // 拼接归一化文本，记录每个字符所属的文本块下标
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
                const el = pdfPageEls[n]
                if (!el) continue
                const viewport = pdfPage.getViewport({ scale: 1 })
                const scaleX = el.clientWidth / viewport.width
                const scaleY = el.clientHeight / viewport.height
                const pageMarks: any[] = []
                keywords.forEach((keyword) => {
                    const [hitIndex, hitLength] = findMatch(norm, keyword)
                    if (hitIndex === -1) return
                    const hitItems = [...new Set(charItem.slice(hitIndex, hitIndex + hitLength))]
                    // pdf 坐标原点在左下角，换算为相对页容器的 css 坐标
                    hitItems.forEach((itemIndex) => {
                        const item = items[itemIndex]
                        const height = item.height || Math.abs(item.transform[3]) || 0
                        pageMarks.push({
                            left: item.transform[4] * scaleX + 'px',
                            top: (viewport.height - item.transform[5] - height) * scaleY + 'px',
                            width: item.width * scaleX + 'px',
                            height: height * scaleY + 'px',
                        })
                    })
                    if (!firstEl) firstEl = el
                })
                if (pageMarks.length) marks[n] = pageMarks
            }
            state.page.pdfMarks = marks
            const target = firstEl
            if (target) nextTick(() => target.scrollIntoView({ behavior: 'smooth', block: 'center' }))
        }
        // word：单个关键词在渲染后的 DOM 中跨文本节点查找并包裹高亮 span，返回首个高亮元素
        const highlightKeywordInDom = (root: HTMLElement, keyword: string): HTMLElement | null => {
            const walker = document.createTreeWalker(root, NodeFilter.SHOW_TEXT)
            const nodes: Text[] = []
            let node: any
            while ((node = walker.nextNode())) {
                if (node.nodeValue && node.nodeValue.trim()) nodes.push(node)
            }
            // 拼接归一化文本，记录每个字符对应的节点与偏移
            let norm = ''
            const charMap: { nodeIndex: number; offset: number }[] = []
            nodes.forEach((textNode, nodeIndex) => {
                const str = textNode.nodeValue || ''
                for (let i = 0; i < str.length; i++) {
                    const nc = normChar(str[i])
                    if (!nc) continue
                    norm += nc
                    charMap.push({ nodeIndex, offset: i })
                }
            })
            const [hitIndex, hitLength] = findMatch(norm, keyword)
            if (hitIndex === -1) return null
            const hitChars = charMap.slice(hitIndex, hitIndex + hitLength)
            // 合并同一节点内连续字符，得到若干待包裹区间
            const ranges: { nodeIndex: number; start: number; end: number }[] = []
            hitChars.forEach(({ nodeIndex, offset }) => {
                const last = ranges[ranges.length - 1]
                if (last && last.nodeIndex === nodeIndex && last.end === offset) {
                    last.end = offset + 1
                } else {
                    ranges.push({ nodeIndex, start: offset, end: offset + 1 })
                }
            })
            // 倒序包裹，先切分靠后的区间，保证靠前区间的偏移不受影响
            let firstMark: HTMLElement | null = null
            for (let i = ranges.length - 1; i >= 0; i--) {
                const { nodeIndex, start, end } = ranges[i]
                const textNode = nodes[nodeIndex]
                textNode.splitText(end)
                const mid = textNode.splitText(start)
                const mark = document.createElement('span')
                mark.className = 'extract-mark'
                mid.parentNode?.insertBefore(mark, mid)
                mark.appendChild(mid)
                if (i === 0) firstMark = mark
            }
            return firstMark
        }
        // word：逐段定位，全部高亮后滚动到首个命中处
        const locateInWord = (keywords: string[]) => {
            const root = wordRef.value
            if (!root) return
            let firstMark: HTMLElement | null = null
            keywords.forEach((keyword) => {
                const mark = highlightKeywordInDom(root, keyword)
                if (!firstMark && mark) firstMark = mark
            })
            const target = firstMark
            target?.scrollIntoView({ behavior: 'smooth', block: 'center' })
        }
        // txt：记录分段关键词，由 txtSegments 分段渲染高亮
        const locateInTxt = (segments: string[]) => {
            state.page.txtMarks = segments
            nextTick(() => {
                const mark = document.querySelector('.doc-preview .txt-preview .extract-mark')
                mark?.scrollIntoView({ behavior: 'smooth', block: 'center' })
            })
        }
        // 点击右侧值，在左侧文档中定位并高亮
        const locateValue = (value: string) => {
            const text = (value || '').trim()
            if (!text || text === EMPTY_TEXT) return
            clearMarks()
            // 按分号/换行拆成多段分别定位，避免整段不匹配导致部分信息未被标识
            const segments = text.split(/[；;\n]+/).map(s => s.trim()).filter(s => normalizeStr(s).length >= 2)
            if (!segments.length) return
            const keywords = segments.map(s => normalizeStr(s))
            if (state.page.fileType === 'pdf') {
                locateInPdf(keywords)
            } else if (state.page.fileType === 'word') {
                locateInWord(keywords)
            } else if (state.page.fileType === 'txt') {
                locateInTxt(segments)
            }
        }
        // txt 预览按当前高亮关键词拆分为普通/高亮片段
        const txtSegments = computed(() => {
            const content = state.page.txtContent
            if (!content) return []
            const keywords = state.page.txtMarks.map((s: string) => normalizeStr(s)).filter((k: string) => k.length >= 2)
            if (!keywords.length) return [{ text: content, mark: false }]
            const { norm, map } = buildNormalized(content)
            // 各段关键词的命中区间（原串下标）
            const ranges: { start: number; end: number }[] = []
            keywords.forEach((keyword) => {
                const [hitIndex, hitLength] = findMatch(norm, keyword)
                if (hitIndex === -1) return
                ranges.push({ start: map[hitIndex], end: map[hitIndex + hitLength - 1] + 1 })
            })
            if (!ranges.length) return [{ text: content, mark: false }]
            ranges.sort((a, b) => a.start - b.start)
            const segs: { text: string; mark: boolean }[] = []
            let cursor = 0
            ranges.forEach(({ start, end }) => {
                if (start < cursor) return // 跳过与前面重叠的区间
                if (start > cursor) segs.push({ text: content.slice(cursor, start), mark: false })
                segs.push({ text: content.slice(start, end), mark: true })
                cursor = end
            })
            if (cursor < content.length) segs.push({ text: content.slice(cursor), mark: false })
            return segs.filter((seg) => seg.text)
        })
        // 解析关键信息提取结果到各 tab 分组（解析逻辑与第3步共用，见 service/extractParse.ts）
        const parseExtractAnswer = (answer) => {
            const tabs = parseExtractToTabs(answer)
            if (!tabs) return false
            Object.keys(state.page.tabSections).forEach(tab => {
                state.page.tabSections[tab] = tabs[tab] || []
            })
            return true
        }
        // 解析文本转纯文本（form.summary 为 <p> 拼接的 html）
        const stripHtml = (html) => String(html || '').replace(/<[^>]+>/g, '\n').replace(/\n{2,}/g, '\n').trim()
        // 调用关键信息提取应用：工作流方式，输入为上一步标书解析出来的文本
        const runExtract = async () => {
            // 优先使用 MinerU 解析全文（form.parseText），summary 仅含标题骨架，作为兜底
            const parseText = prop.data?.parseText || stripHtml(prop.data?.summary)
            if (!parseText) {
                console.warn('无上一步解析文本，跳过关键信息提取')
                return
            }
            state.page.extractLoading = true
            try {
                if (!state.page.agentUser) {
                    const info: any = await keyAgentInfo().catch(() => null)
                    state.page.agentUser = info?.data?.name || userID
                }
                chatMessages({
                    onStart: async () => {},
                    onPending: async () => {},
                    onEnd: (res) => {
                        state.page.extractLoading = false
                        console.log('关键信息提取返回----', res)
                        const outputs = res?.data?.outputs || {}
                        const answer = outputs.text ?? outputs.answer
                        if (res?.data?.status === 'succeeded' && parseExtractAnswer(answer)) {
                            // 重新抽取后覆盖展示，手动插入的信息追加回来
                            state.page.manualInfo.forEach((m) => insertRow(m.tab, m.section, m.label, m.value))
                            // 抽取结果存到表单，供下一步大纲生成使用
                            emit('update:data', { ...prop.data, extract: answer, manualInfo: state.page.manualInfo, extractView: state.page.tabSections })
                            return
                        }
                        ElMessage.warning(res?.data?.error || '关键信息提取失败，展示示例数据')
                    },
                    onError: () => {
                        state.page.extractLoading = false
                        ElMessage.warning('网络繁忙，请稍后重试')
                    },
                    onClose: () => {
                        // 流关闭但未收到 workflow_finished：结束 loading，避免一直转圈
                        if (state.page.extractLoading) {
                            state.page.extractLoading = false
                            ElMessage.warning('关键信息提取异常结束，展示示例数据')
                        }
                    },
                    config: {
                        header: DifyKeyApiKey,
                        url: 'v1/workflows/run',
                        method: 'post',
                        body: {
                            inputs: { text_input: parseText },
                            user: state.page.agentUser,
                            response_mode: 'streaming',
                        }
                    }
                })
            } catch (e) {
                state.page.extractLoading = false
                ElMessage.warning('关键信息提取失败，展示示例数据')
            }
        }
        // 展示结构（含手动修改/插入）持久化到表单：切换步骤、回退、第3步展示均以此为准
        const syncExtractView = () => {
            emit('update:data', { ...prop.data, manualInfo: state.page.manualInfo, extractView: state.page.tabSections })
        }
        // 值编辑为输入框连续输入，防抖同步
        const syncExtractViewDebounced = debounce(syncExtractView, 400)
        watch(() => state.page.tabSections, () => {
            syncExtractViewDebounced()
        }, { deep: true })
        const nextStep = async () => {
            if (state.page.extractLoading) {
                ElMessage.info('关键信息提取中，请稍后')
                return
            }
            // 没有启用模型时不能进入大纲生成；否则会在生成阶段才报“模型未配置”。
            try {
                const res: any = await request({ url: '/agent/model-config/list', method: 'get' })
                const modelList = res?.data || []
                const hasEnabledModel = Array.isArray(modelList) && modelList.some((item: any) => item.enabled)
                if (!hasEnabledModel) {
                    ElMessageBox.confirm(
                        '当前没有启用的模型配置，无法生成大纲。请先到“模型设置”中配置并启用模型。',
                        '未配置模型',
                        {
                            confirmButtonText: '去配置模型',
                            cancelButtonText: '取消',
                            type: 'warning',
                        }
                    ).then(() => router.push('/personal/modelConfig')).catch(() => {})
                    return
                }
            } catch (e) {
                ElMessage.error('检查模型配置失败，请稍后重试')
                return
            }
            syncExtractView()
            emit('nextStep')
        }
        onMounted(() => {
            initPreview()
            window.addEventListener('resize', onWindowResize)
            // 恢复手动插入的关键信息（回退步骤再进入时）
            state.page.manualInfo = prop.data?.manualInfo || []
            // 已有持久化的展示结构（含编辑/插入）时直接恢复，不重新抽取
            if (prop.data?.extractView) {
                Object.keys(state.page.tabSections).forEach(tab => {
                    state.page.tabSections[tab] = prop.data.extractView[tab] || []
                })
                emit('update:isChangeStep', false)
                return
            }
            // 已有提取结果（如从顶部 tab 回退到本步骤）时直接渲染，不重新抽取
            if (prop.data?.extract && parseExtractAnswer(prop.data.extract)) {
                state.page.manualInfo.forEach((m) => insertRow(m.tab, m.section, m.label, m.value))
                emit('update:isChangeStep', false)
                return
            }
            runExtract()
            emit('update:isChangeStep', false)
        })
        onBeforeUnmount(() => {
            window.removeEventListener('resize', onWindowResize)
            clearTimeout(pdfTextRetryTimer)
        })
        return {
            ...toRefs(state),
            wordRef,
            wordFullRef,
            fullScrollRef,
            previewRef,
            docTitle,
            txtSegments,
            setPdfPageRef,
            locateValue,
            nextStep,
            openFullscreen,
            onFullScroll,
            backToTop,
            onDocMouseup,
            openInsertDialog,
            confirmInsert,
            exportKeyInfo,
            openRowMenu,
            openSectionMenu,
            closeCtxMenu,
            confirmDeleteNode,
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
.extract-box {
    display: flex;
    gap: 16px;
    width: calc(100% - 24px);
    margin: 0 auto;
    flex: 1;
    min-height: 0;
}
// 左侧招标文件预览卡片
.doc-panel {
    flex: 0 0 42%;
    background: #FFFFFF;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #EFF0F3;
    padding: 20px 24px;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    min-width: 0;
    overflow: hidden;
}
.doc-header {
    display: flex;
    align-items: center;
    .doc-tag {
        width: 60px;
        height: 22px;
        margin-right: 12px;
        flex-shrink: 0;
    }
    .doc-title {
        flex: 1;
        min-width: 0;
        font-size: 18px;
        font-weight: 600;
        color: #1D2129;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }
    // 镂空按钮：全屏查看原文件（右上角）
    .view-origin-btn {
        margin-left: 16px;
        flex-shrink: 0;
        display: flex;
        align-items: center;
        justify-content: center;
        height: 32px;
        padding: 0 18px;
        box-sizing: border-box;
        font-size: 14px;
        color: #2B6CF6;
        border: 1px solid #2B6CF6;
        border-radius: 16px;
        background: transparent;
        cursor: pointer;
        transition: all 0.2s ease;
        &:hover {
            background: rgba(43, 108, 246, 0.08);
        }
    }
}
.doc-preview {
    position: relative;
    margin-top: 16px;
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    border: 1px solid #E0E6F9;
    border-radius: 8px;
    // 选中文本后出现的"插入关键信息"浮动按钮
    .insert-info-btn {
        position: absolute;
        z-index: 6;
        transform: translateX(-50%);
        padding: 6px 14px;
        border-radius: 16px;
        background: #2B6CF6;
        box-shadow: 0 4px 10px rgba(43, 108, 246, 0.3);
        font-size: 13px;
        color: #FFFFFF;
        white-space: nowrap;
        cursor: pointer;
        transition: opacity 0.2s ease;
        &:hover {
            opacity: 0.9;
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
    .txt-preview {
        margin: 0;
        padding: 12px;
        font-size: 13px;
        color: #4E5969;
        line-height: 22px;
        white-space: pre-wrap;
        word-break: break-all;
    }
    // 点击右侧值后左侧文档中的定位高亮
    .pdf-page {
        position: relative;
    }
    // pdf 透明文本层：覆盖在 canvas 上提供划词选择，文字本身不可见
    .pdf-text-layer {
        position: absolute;
        inset: 0;
        overflow: hidden;
        line-height: 1;
        user-select: text;
        span {
            position: absolute;
            color: transparent;
            white-space: pre;
            cursor: text;
            &::selection {
                background: rgba(43, 108, 246, 0.3);
            }
        }
    }
    .pdf-mark {
        position: absolute;
        pointer-events: none;
        background: rgba(43, 108, 246, 0.3);
        border-radius: 2px;
    }
    :deep(.extract-mark) {
        background: rgba(43, 108, 246, 0.3);
        border-radius: 2px;
    }
}
// 招标原文件全屏查看弹窗
.fullscreen-header {
    flex: 0 0 auto;
    display: flex;
    align-items: center;
    justify-content: center;
    height: 54px;
    border-bottom: 1px solid #EEF1F7;
    .fullscreen-title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        max-width: 70%;
    }
}
.fullscreen-body {
    flex: 1;
    min-height: 0;
    overflow-y: auto;
}
// 关闭按钮固定右上角，不随内容滚动
.fullscreen-close {
    position: fixed;
    top: 12px;
    right: 20px;
    z-index: 10;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 32px;
    height: 32px;
    border-radius: 50%;
    font-size: 18px;
    color: #4E5969;
    cursor: pointer;
    transition: all 0.2s ease;
    &:hover {
        color: #2B6CF6;
        background: rgba(43, 108, 246, 0.08);
    }
}
// 返回顶部
.back-top {
    position: fixed;
    right: 32px;
    bottom: 40px;
    z-index: 10;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 10px 14px;
    border-radius: 8px;
    background: #FFFFFF;
    box-shadow: 0 4px 12px rgba(29, 43, 79, 0.15);
    font-size: 13px;
    color: #2B6CF6;
    cursor: pointer;
    transition: opacity 0.2s ease;
    .el-icon {
        font-size: 18px;
        margin-bottom: 2px;
    }
    &:hover {
        opacity: 0.85;
    }
}
.fullscreen-preview {
    max-width: 960px;
    margin: 0 auto;
    .doc-img {
        width: 100%;
        display: block;
    }
    .word-preview {
        :deep(.docx-wrapper) {
            background: transparent;
            padding: 0;
        }
        :deep(.docx-wrapper > section.docx) {
            width: 100% !important;
            margin: 0 !important;
            box-shadow: none;
        }
    }
    .txt-preview {
        margin: 0;
        padding: 12px;
        font-size: 15px;
        color: #4E5969;
        line-height: 24px;
        white-space: pre-wrap;
        word-break: break-all;
    }
}
// 右侧招标关键信息卡片
.info-panel {
    flex: 1;
    min-width: 0;
    border-radius: 12px;
    border: 1px solid #E0E6F9;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    padding: 20px 24px;
    box-sizing: border-box;
    display: flex;
    flex-direction: column;
    overflow: hidden;
}
.info-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 18px;
    font-weight: 600;
    color: #1D2129;
    // 导出关键信息
    .export-btn {
        padding: 5px 16px;
        border: 1px solid #2B6CF6;
        border-radius: 14px;
        font-size: 14px;
        font-weight: 400;
        color: #2B6CF6;
        cursor: pointer;
        transition: all 0.2s ease;
        &:hover {
            background: rgba(43, 108, 246, 0.08);
        }
    }
}
.info-tabs {
    margin-top: 16px;
    display: flex;
    gap: 12px;
    .tab-item {
        width: 104px;
        height: 30px;
        line-height: 30px;
        text-align: center;
        font-size: 13px;
        color: #686680;
        border: 1px solid #DEE3F4;
        border-radius: 6px;
        cursor: pointer;
        &.active {
            color: #FFFFFF;
            background: #2B6CF6;
        }
    }
}
.info-content {
    margin-top: 16px;
    flex: 1;
    min-height: 0;
    overflow-y: auto;
}
.info-section {
    margin-bottom: 16px;
    border: 1px solid #DEE3F4;
    border-radius: 8px;
    overflow: hidden;
    .section-header {
        display: flex;
        align-items: center;
        padding: 6px 16px;
        font-size: 13px;
        line-height: 14px;
        font-weight: 500;
        color: #2B6CF6;
        background: #FDFDFD;
        border-radius: 6px 6px 0px 0px;
        border-bottom: 1px solid #DEE3F4;
        .section-icon {
            margin-right: 8px;
            font-size: 15px;
        }
    }
    .section-row {
        display: flex;
        border-bottom: 1px solid #DEE3F4;
        &:last-child {
            border-bottom: none;
        }
        .row-label {
            flex: 0 0 180px;
            padding: 6px 16px;
            font-size: 13px;
            line-height: 1.5;
            color: #4E5969;
            background: #E9F1FC;
            border-right: 1px solid #DEE3F4;
            box-sizing: border-box;
            cursor: pointer;
            &:hover {
                color: #2B6CF6;
            }
        }
        // 值可编辑（el-input textarea 融入行样式）
        .row-value {
            flex: 1;
            min-width: 0;
            :deep(.el-textarea__inner) {
                padding: 6px 16px;
                font-size: 13px;
                line-height: 1.5;
                color: #1D2129;
                background: #F8F9FF;
                border: none;
                border-radius: 0;
                box-shadow: none;
                white-space: pre-line;
                word-break: break-all;
            }
            &.highlight {
                :deep(.el-textarea__inner) {
                    color: #2B6CF6;
                }
            }
        }
    }
}
.info-empty {
    margin-top: 16px;
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 13px;
    color: #86909C;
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
// 插入关键信息弹窗：白色表单面板 + 居中底部按钮（与知识库新建文件夹弹窗一致）
.insert-panel {
    background: #FFF;
    border-radius: 8px;
    padding: 40px 24px 24px;
}
.insert-footer {
    display: flex;
    justify-content: center;
}
// 关键信息右键操作菜单：全屏透明遮罩 + 悬浮菜单
.ctx-menu-mask {
    position: fixed;
    inset: 0;
    z-index: 3000;
}
.ctx-menu {
    position: fixed;
    min-width: 140px;
    padding: 4px;
    background: #FFFFFF;
    border-radius: 8px;
    box-shadow: 0 4px 16px rgba(29, 43, 79, 0.16);
    .ctx-menu-item {
        display: flex;
        align-items: center;
        padding: 8px 12px;
        border-radius: 6px;
        font-size: 14px;
        color: #F53F3F;
        cursor: pointer;
        transition: background 0.2s ease;
        img {
            width: 14px;
            height: 14px;
            margin-right: 6px;
        }
        &:hover {
            background: #FEF0F0;
        }
    }
}
/* ===== 信鸽智投 · 关键信息抽取 ===== */
.doc-panel,
.info-panel {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border: 1px solid #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 1px 0 rgba(255, 255, 255, .95) inset, 0 28px 50px -40px rgba(7, 86, 66, .45);
}
.doc-panel {
    padding: 18px 20px;
}
.doc-header {
    .doc-tag-text {
        flex-shrink: 0;
        display: inline-flex;
        align-items: center;
        height: 24px;
        padding: 0 10px;
        margin-right: 12px;
        border-radius: 6px;
        background: linear-gradient(120deg, #00795C, #00A97F 55%, #19C6C6);
        color: #FFFFFF;
        font-size: 10px;
        letter-spacing: .1em;
        box-shadow: 0 8px 14px -12px rgba(0, 121, 92, .6);
    }
    .doc-title {
        font-size: 16px;
        color: #0B2A24;
    }
    .view-origin-btn {
        height: 30px;
        padding: 0 15px;
        border: 1px solid #00A97F;
        border-radius: 9px;
        color: #00795C;
        background: #F2FDF9;
        font-size: 13px;
        &:hover {
            background: #E5FBF3;
        }
    }
}
.doc-preview {
    border: 1px solid #D8EEE7;
    border-radius: 12px;
    background: #FBFFFD;
    box-shadow: inset 0 0 0 1px rgba(255, 255, 255, .7);
    .insert-info-btn {
        background: linear-gradient(120deg, #00795C, #00A97F 55%, #19C6C6);
        box-shadow: 0 8px 18px -10px rgba(0, 121, 92, .55);
    }
    .pdf-text-layer span::selection {
        background: rgba(0, 169, 127, .24);
    }
    .pdf-mark {
        background: rgba(0, 169, 127, .22);
    }
    .extract-mark {
        background: rgba(0, 169, 127, .22);
    }
}
.info-panel {
    padding: 18px 20px;
}
.info-title {
    font-size: 17px;
    color: #0B2A24;
    align-items: center;
    .export-btn {
        // span 默认是 inline，height/padding 不生效会让文字贴在上沿，改为 inline-flex 垂直居中
        display: inline-flex;
        align-items: center;
        justify-content: center;
        height: 30px;
        line-height: 1;
        padding: 0 15px;
        border: 1px solid var(--el-color-primary);
        border-radius: 9px;
        color: #fff;
        background: var(--el-color-primary);
        font-size: 13px;
        &:hover {
            border-color: var(--el-color-primary-dark-2);
            background: var(--el-color-primary-dark-2);
        }
    }
}
.info-tabs {
    gap: 8px;
    margin-top: 14px;
    padding-bottom: 2px;
    border-bottom: 1px solid #E9F7F2;
    .tab-item {
        width: auto;
        min-width: 84px;
        height: 32px;
        line-height: 30px;
        padding: 0 12px;
        border: 1px solid #D8EEE7;
        border-radius: 9px;
        background: #FFFFFF;
        font-size: 13px;
        color: #5A7B73;
        &.active {
            color: #FFFFFF;
            border-color: transparent;
            background: linear-gradient(120deg, #00795C, #00A97F 55%, #19C6C6);
            box-shadow: 0 10px 18px -14px rgba(0, 121, 92, .55);
        }
    }
}
.info-section {
    border: 1px solid #E9F7F2;
    border-radius: 12px;
    box-shadow: 0 12px 24px -26px rgba(7, 86, 66, .35);
    .section-header {
        padding: 8px 14px;
        background: #ECFDF7;
        border-bottom: 1px solid #E9F7F2;
        border-radius: 11px 11px 0 0;
        color: #00795C;
        font-weight: 700;
        .section-icon {
            color: #00A97F;
        }
    }
    .section-row {
        border-bottom: 1px solid #E9F7F2;
        .row-label {
            flex: 0 0 160px;
            color: #5A7B73;
            background: #F7FDFB;
            border-right: 1px solid #E9F7F2;
            padding: 8px 14px;
            &:hover {
                color: #00795C;
            }
        }
        .row-value {
            :deep(.el-textarea__inner) {
                background: #FFFFFF;
                color: #123A32;
                padding: 8px 14px;
            }
            &.highlight {
                :deep(.el-textarea__inner) {
                    color: #E2552B;
                    background: #FFF4EF;
                }
            }
        }
    }
}
.info-empty {
    color: #8AA9A0;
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
.fullscreen-header {
    border-bottom-color: #E9F7F2;
    .fullscreen-title {
        color: #0B2A24;
    }
}
.fullscreen-close {
    color: #5A7B73;
    &:hover {
        color: #00795C;
        background: #ECFDF7;
    }
}
.back-top {
    color: #00795C;
    box-shadow: 0 14px 28px -22px rgba(7, 86, 66, .45);
}
.insert-panel {
    background: transparent;
    padding: 28px 24px 20px;
}
</style>
<!-- el-dialog 通过 append-to-body 挂载到 body，外壳样式需用全局选择器 -->
<style lang="scss">
.el-dialog.doc-fullscreen-dialog {
    .el-dialog__header {
        display: none;
    }
    .el-dialog__body {
        display: flex;
        flex-direction: column;
        height: 100%;
        padding: 0;
        overflow: hidden;
    }
}
// 插入关键信息弹窗外壳：蓝色渐变底 + 右下角装饰图（与知识库新建文件夹弹窗一致）
.el-dialog.insert-dialog {
    border-radius: 12px;
    overflow: hidden;
    background: linear-gradient(180deg, #FFFFFF 0%, #F2FDF8 100%);
    border: 1px solid #D8EEE7;
    box-shadow: 0 30px 60px -34px rgba(7, 86, 66, .38);

    .el-dialog__header {
        padding: 16px 20px 12px;
        margin-right: 0;
    }

    .el-dialog__title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
    }

    .el-dialog__body {
        padding: 0 16px 16px;
    }

    .el-dialog__footer {
        padding: 4px 16px 20px;
    }

    // 底部常规按钮背景透明
    .el-button--default {
        background: transparent;
    }
}

/* 关键信息提取：放大双栏高度 + 右上角「下一步」 */
.extract-box {
    min-height: calc(100vh - 240px);
}
.doc-panel {
    display: flex;
    flex-direction: column;
}
.info-title-actions {
    display: flex;
    align-items: center;
    gap: 10px;
}
.top-next-btn {
    height: 32px;
    padding: 0 16px;
    border-radius: 9px;
    font-size: 13px;
    display: inline-flex;
    align-items: center;
    gap: 6px;
    letter-spacing: .04em;
}
.top-next-btn .next-bird {
    width: 15px;
    height: 15px;
    fill: none;
}
</style>
