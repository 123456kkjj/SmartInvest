
<template>
    <div class="box" :class="[isDebugPreview && 'debug-preview']" @click.left="hideRightMenu">
        <!-- 左侧：目录（大纲章节），向导第四步强制展示 -->
        <catalog v-if="showCatalog || page.catalog.length" class="catalog-box" :data="page.catalog" :loadingKey="page.genKey" @generate="onCatalogGenerate" @rename="onCatalogRename" @nodeAction="onNodeAction" @locate="onCatalogLocate"></catalog>
        <div class="g-flex-1 editor-column">
            <editor :docBaseInfo="info" :catalog="page.catalog" v-model:changeArea="changeArea" v-model:data="article" @onChooseMenu="onChooseMenu" @stopCreateArticle="stopCreateArticle" @judgeCreateDocId="judgeCreateDocId" @setBidTemplateId="onSetBidTemplateId" ref="editorRef"></editor>

        </div>
        <!-- 右侧内容加工区域（可收缩） -->
        <div class="opt-area" :class="[page.optCollapsed && 'collapsed']">
            <div class="opt-toggle" :title="page.optCollapsed ? '展开' : '收起'" @click.stop="page.optCollapsed = !page.optCollapsed">
                <img class="toggle-arrow" src="@/assets/img/aiDoc/tender/collapse_arrow.png" alt="" />
            </div>
            <div class="optimization-box" :class="[info.status !== 'end' && 'disabled']">
                <optimization :type="chooseMenuInfo.type" :textParams="chooseMenuInfo.textParams" :article="article" @replaceText="replaceText" @insertText="insertText" @insertContent="insertContentToEditor"></optimization>
            </div>
        </div>
        <!-- 信鸽问答：页面右缘浮动按钮（可拖拽） + 右侧滑出聊天面板 -->
        <div ref="giChatEntryRef" class="gi-chat-entry"
            :class="[giChatVisible && 'active', giChatPos && 'custom-pos', giDragging && 'dragging']"
            :style="giChatStyle" title="信鸽问答（可拖动）"
            @mousedown.stop.prevent="onGiChatDragStart" @click.stop="onGiChatEntryClick">
            <!-- 信鸽内涵的桌面机器人：显示器头（屏内“飞信”图标）+ 阶梯鸽翼 + 笔记本书桌场景 -->
            <svg class="gi-chat-icon" viewBox="0 0 64 64" fill="none" xmlns="http://www.w3.org/2000/svg">
                <defs>
                    <filter id="giSealShadow" x="-40%" y="-40%" width="180%" height="180%">
                        <feDropShadow dx="0" dy=".6" stdDeviation=".6" flood-color="#7A5A10" flood-opacity=".35" />
                    </filter>
                </defs>
                <!-- 机器人本体：外层 gi-pigeon 负责跟随鼠标，内层 gi-bob 负责呼吸浮动 -->
                <g class="gi-pigeon">
                    <g class="gi-bob">
                        <!-- 桌面投影 -->
                        <ellipse cx="32" cy="53.8" rx="11.5" ry="1.7" fill="#004F3B" fill-opacity=".28" />
                        <!-- 肩后鸽翼：阶梯块面，hover 时轻振 -->
                        <g class="gi-wing-l">
                            <path d="M26 34.6V27.4H22V24h-4.4v-2.8h-3.2V25h2.2v3h2.2v6.6z" fill="#DDF4EC"
                                stroke="#9FD6C6" stroke-width=".8" stroke-linejoin="round" />
                        </g>
                        <g class="gi-wing-r">
                            <path d="M38 34.6V27.4h4V24h4.4v-2.8h3.2V25h-2.2v3h-2.2v6.6z" fill="#DDF4EC"
                                stroke="#9FD6C6" stroke-width=".8" stroke-linejoin="round" />
                        </g>
                        <!-- 颈部 + 机身 + 金色腰线 -->
                        <rect x="30" y="23.4" width="4" height="4.4" rx="1" fill="#0A6B55" />
                        <rect x="26.4" y="25.2" width="11.2" height="11.6" rx="2" fill="#FFFFFF" stroke="#9FD6C6"
                            stroke-width=".8" />
                        <rect x="26.4" y="25.2" width="11.2" height="2.2" rx="1.1" fill="#DDF2EA" />
                        <rect x="28.4" y="30.2" width="7.2" height="1.5" rx=".75" fill="#E8C36A" />
                        <!-- 信鸽冠羽（方块羽，压在被头遮住根部） -->
                        <g fill="#FFFFFF" stroke="#9FD6C6" stroke-width=".6">
                            <rect x="30.8" y="7" width="2.4" height="3" rx="1.2" />
                            <rect x="28.4" y="7.4" width="2.2" height="2.6" rx="1.1"
                                transform="rotate(-22 29.5 8.7)" />
                            <rect x="33.4" y="7.4" width="2.2" height="2.6" rx="1.1"
                                transform="rotate(22 34.5 8.7)" />
                        </g>
                        <!-- 显示器头 -->
                        <rect x="20.8" y="9" width="22.4" height="16" rx="2.8" fill="#FDFEFD" stroke="#15806A"
                            stroke-width=".9" />
                        <rect x="22.8" y="11" width="18.4" height="12" rx="1.8" fill="#073A30" />
                        <!-- 屏内“飞信”：白信封 + 双翼 + 火漆封印（取信鸽传书之意） -->
                        <path d="M25.6 17.4 29 14.2v4z" fill="#FFFFFF" fill-opacity=".9" />
                        <path d="M38.4 17.4 35 14.2v4z" fill="#FFFFFF" fill-opacity=".9" />
                        <rect x="28.6" y="14" width="6.8" height="5.4" rx=".9" fill="#FFFFFF" />
                        <path d="M28.9 14.4 32 16.9 35.1 14.4" stroke="#073A30" stroke-width=".8"
                            stroke-linejoin="round" />
                        <circle cx="32" cy="16.9" r=".85" fill="#E8C36A" />
                        <!-- 笔记本：屏盖背面 + 火漆鸽纹 + 底座 -->
                        <rect x="20" y="36" width="24" height="15.4" rx="2.6" fill="#F2FBF7" stroke="#9FD6C6"
                            stroke-width=".9" />
                        <rect x="22" y="38.1" width="20" height="10.4" rx="1.6" fill="#E1F4EC" stroke="#C3E8DC"
                            stroke-width=".8" />
                        <g filter="url(#giSealShadow)">
                            <circle cx="32" cy="43.4" r="2.3" fill="#E8C36A" stroke="#B8901F" stroke-width=".4" />
                        </g>
                        <path d="M29.2 43.2c-1.4-.6-2.4-1.6-3-2.8M34.8 43.2c1.4-.6 2.4-1.6 3-2.8" stroke="#E8C36A"
                            stroke-width="1.2" stroke-linecap="round" />
                        <rect x="21.6" y="50.4" width="20.8" height="3.8" rx="1.8" fill="#0A6B55" />
                        <path d="M22.4 51.2h19.2" stroke="#4FD6B4" stroke-opacity=".55" stroke-width="1"
                            stroke-linecap="round" />
                    </g>
                </g>
            </svg>
        </div>
        <giChatPanel v-model:visible="giChatVisible" :doc-id="String(info.docId || '')" :get-tender-content="getTenderContentForChat"></giChatPanel>
        <!-- 我的文档直达的独立页面：左下角侧边菜单收缩开关（向导内嵌时由向导 outline/index.vue 提供） -->
        <div class="menu-toggle" v-if="isStandalone" @click.stop="toggleMenu">
            <el-icon class="menu-toggle-icon"><Expand v-if="menuCollapsedSelf" /><Fold v-else /></el-icon>
            <span>{{ menuCollapsedSelf ? '展开菜单' : '收起菜单' }}</span>
        </div>
    </div>

    <!-- 知识库选择弹窗：点击生成/批量生成时先选择知识库文件 -->
    <knowledgeSelect ref="knowledgeSelectRef" @generate="doCatalogGenerate" @extract="onCatalogExtract"></knowledgeSelect>

    <!-- 商务素材选择弹窗：从原文档抽取时选择用于填充的素材 -->
    <materialSelect ref="materialSelectRef" @confirm="onMaterialSelectConfirm"></materialSelect>

    <!-- 添加同级/子级章节弹窗（沿用图片库弹窗样式） -->
    <el-dialog v-model="page.addDialog.show" :title="page.addDialog.isSibling ? '添加同级章节' : '添加子章节'"
        :width="480" class="lib-dialog" :close-on-click-modal="false">
        <div class="modal-card">
            <el-form label-position="left" label-width="90px">
                <el-form-item required label="章节名称:">
                    <el-input v-model="page.addDialog.name" placeholder="请输入章节名称" maxlength="100"
                        @keydown.enter="confirmAddSection" />
                </el-form-item>
            </el-form>
        </div>
        <template #footer>
            <div class="modal-footer">
                <el-button type="primary" @click="confirmAddSection">保存</el-button>
                <el-button @click="page.addDialog.show = false">取消</el-button>
            </div>
        </template>
    </el-dialog>

    <!-- 文档生成加载弹窗 -->
    <div class="gen-loading" v-if="page.genKey">
        <div class="gen-loading-box">
            <el-icon class="is-loading" :size="30"><Loading /></el-icon>
            <div class="gen-loading-text">内容生成中，请稍候...</div>
        </div>
    </div>

    <!-- <div class="progress-box" :class="[page.percentage.isShow && 'active']">
        <el-progress class="progress" :percentage="page.percentage.progress" :stroke-width="15" striped striped-flow :show-text="false" :duration="20" />
        <div class="">生成文章中，请稍后...</div>
    </div> -->
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs, onBeforeUnmount, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import store from '@/store'
import editor from './components/editor.vue'
import optimization from './components/optimization.vue'
import catalog from './components/catalog.vue'
import knowledgeSelect from './components/knowledgeSelect.vue'
import materialSelect from './components/materialSelect.vue'
import giChatPanel from './components/giChatPanel.vue'
import { sseService, setErrorMessage, setTiper, clearTiper, scrollToBottom } from '@/utils/sse';
import { getArticle } from './service/article'
import { copyHandler, simulateProgress } from '@/utils'

import { createEmptyArticle, getArticleDetail, stopWrite,configPageQuery,stopConversation } from './service/api'
import { ElMessageBox, ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import modal, { destroyAllModals } from '@/utils/modal'
import EventBus from '@/utils/eventBus';
import useScrollToBottom from '@/utils/useScrollToBottom'
import { tileData ,treeDataToMarkdown,treeDataToString ,treeDataToOne,transBreakToPara,processHtmlData,transformTreeData }from './service/editor'
import moment from 'moment'
import { DifyWriteApiKey, DifyFillApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'
import { templateDetail } from '@/views/aiDoc/template/service/api'
import axios from 'axios'
import { getToken } from '@/utils/auth'
import { parseFileWithMineruFull } from '../outline/components/service/mineru'
import { writeAgentInfo , toStop } from '@/agent/api'
import { chatMessages } from '@/agent/messages'
import { knowledgeRetrieve } from '../knowledge/service/api'
import { createSmartScroll } from '@/utils/smartScroll'
import { debounce, deepCopy } from '@/utils/index'
import MarkdownIt from 'markdown-it'
import { loadStyledTenderDoc, extractStyledSection, loadBidTemplateDoc, extractSectionFromStyledDoc } from './components/service/styledSectionExtract'
import { normalizeBlankUnderlines } from '@/assets/js/tinyEditorConfig'

let smartScroll
let sse
// markdown 渲染（标书智写返回的生成内容为 markdown 格式）
// html: true——MinerU 解析结果中的表格是原生 <table> HTML，默认 html:false 会把标签
// 转义成纯文本，表格源码直接显示在正文里（"未转换成视图"问题）
const mdRender = new MarkdownIt({ html: true })
export default defineComponent({
    components: {
        editor,
        optimization,
        catalog,
        knowledgeSelect,
        materialSelect,
        giChatPanel,
        Loading,
    },
    props: {
        // 左侧菜单是否收起（向导第四步传入，展开菜单时联动收起内容加工区域）
        menuCollapsed: {
            type: Boolean,
            default: false,
        },
        // 是否强制展示左侧目录（向导第四步标书智写传入）
        showCatalog: {
            type: Boolean,
            default: false,
        },
        // 向导传入的表单数据（含第三步生成的大纲 outline、关键信息 extract 等）
        data: {
            type: Object,
            default: () => ({}),
        },
    },
    setup(prop) {
        const route = useRoute()
        const editorRef = ref()
        const knowledgeSelectRef = ref()
        const materialSelectRef = ref()
        const router = useRouter()
        // GI智能问答面板显隐
        const giChatVisible = ref(false)
        // GI智能问答浮动入口：支持拖拽定位，位置持久化；鸽子随鼠标靠近轻微位移
        const giChatEntryRef = ref<HTMLElement>()
        const giChatPos = ref<{ left: number; top: number } | null>(null)
        const giDragging = ref(false)
        const giChatStyle = computed(() => giChatPos.value
            ? { left: `${giChatPos.value.left}px`, top: `${giChatPos.value.top}px` }
            : {})
        let giDragState: { startX: number; startY: number; left: number; top: number; moved: boolean } | null = null
        let giDragJustEnded = false
        // 鸽子感应半径（px）与最大位移/倾角：靠近时朝向鼠标移动，但限制在原位附近
        const GI_PIGEON_RANGE = 170
        const GI_PIGEON_SHIFT = 5
        const GI_PIGEON_TILT = 8
        let giPigeonRaf = 0

        function onGiChatDragStart(e: MouseEvent) {
            const el = giChatEntryRef.value
            if (!el || e.button !== 0) return
            const rect = el.getBoundingClientRect()
            giDragState = { startX: e.clientX, startY: e.clientY, left: rect.left, top: rect.top, moved: false }
            giDragging.value = false
            window.addEventListener('mousemove', onGiChatDragMove)
            window.addEventListener('mouseup', onGiChatDragEnd)
        }

        function onGiChatDragMove(e: MouseEvent) {
            const drag = giDragState
            const el = giChatEntryRef.value
            if (!drag || !el) return
            const dx = e.clientX - drag.startX
            const dy = e.clientY - drag.startY
            if (!drag.moved && Math.hypot(dx, dy) < 4) return
            drag.moved = true
            giDragging.value = true
            const w = el.offsetWidth || 62
            const h = el.offsetHeight || 51
            giChatPos.value = {
                left: Math.min(Math.max(0, drag.left + dx), window.innerWidth - w),
                top: Math.min(Math.max(0, drag.top + dy), window.innerHeight - h),
            }
        }

        function onGiChatDragEnd() {
            const moved = !!giDragState?.moved
            giDragState = null
            giDragging.value = false
            window.removeEventListener('mousemove', onGiChatDragMove)
            window.removeEventListener('mouseup', onGiChatDragEnd)
            if (moved) {
                // 拖拽结束后紧随的 click 不应触发展开/收起
                giDragJustEnded = true
                setTimeout(() => { giDragJustEnded = false }, 0)
                if (giChatPos.value) {
                    localStorage.setItem('giChatEntryPos', JSON.stringify(giChatPos.value))
                }
            }
        }

        function onGiChatEntryClick() {
            if (giDragJustEnded) return
            giChatVisible.value = !giChatVisible.value
        }

        // 鼠标靠近时鸽子朝鼠标方向轻微移动并带一点倾斜，离开后回位（营造“送标书”的呼应感）
        function onGiChatMouseMove(e: MouseEvent) {
            if (giPigeonRaf) return
            giPigeonRaf = requestAnimationFrame(() => {
                giPigeonRaf = 0
                const el = giChatEntryRef.value
                if (!el) return
                if (giChatVisible.value) {
                    el.style.setProperty('--pigeon-x', '0px')
                    el.style.setProperty('--pigeon-y', '0px')
                    el.style.setProperty('--pigeon-r', '0deg')
                    return
                }
                const rect = el.getBoundingClientRect()
                const dx = e.clientX - (rect.left + rect.width / 2)
                const dy = e.clientY - (rect.top + rect.height / 2)
                const dist = Math.hypot(dx, dy)
                if (dist > GI_PIGEON_RANGE) {
                    el.style.setProperty('--pigeon-x', '0px')
                    el.style.setProperty('--pigeon-y', '0px')
                    el.style.setProperty('--pigeon-r', '0deg')
                    return
                }
                const k = 1 - dist / GI_PIGEON_RANGE
                const ux = dx / (dist || 1)
                const uy = dy / (dist || 1)
                el.style.setProperty('--pigeon-x', `${(ux * GI_PIGEON_SHIFT * k).toFixed(2)}px`)
                el.style.setProperty('--pigeon-y', `${(uy * GI_PIGEON_SHIFT * 0.7 * k).toFixed(2)}px`)
                el.style.setProperty('--pigeon-r', `${(ux * GI_PIGEON_TILT * k).toFixed(2)}deg`)
            })
        }
        const state = reactive({
            article: '',
            paragraph:'',//段落内容
            catalog:[],//文章左侧总目录
            businessCatalog:[],//商务标目录
            technologyCatalog:[],//技术标目录
            info: {
                title: '', // 文章标题
                docId: '', // 文章唯一ID
                writeId: '', // 写作id，每次可以不一样，理解为对话id
                status: '', // 文章状态, start, progress, end
                renderScene: '', // 渲染方式，第一次生成create、获取历史history
                taskId:'',// 每次会话的任务id
                bidContent: '', // 招标文件文本内容（随文档保存 docSave.bidContent，详情回显）
                bidTemplateId: '', // 投标文件模板文件 id（第1步 extractBidTemplate 抽取结果，随 docSave 保存进文档，详情回显）
            },
            // 文章的浮动按钮信息
            chooseMenuInfo: {
                type: '', // 选中的润色类型
                textParams: {}, // 选中文本的参数
            },
            // 数据中转区
            changeArea: {
                serialNumber: 0, // 执行序号，每次递增，以触发监听事件
                replaceText: '',
                insertText: '',
                isFullText: false, // 是否全文
            },
            page: {
                percentage: {
                    progress: 0,
                    isShow: false,
                },
                optCollapsed: false, // 右侧内容加工区域是否收起
                optAutoCollapsed: false, // 右侧内容加工区域是否因展开左侧菜单被自动收起（用于收起菜单时自动展开回来）
                catalog: [], // 目录章节（大纲数据）
                genKey: '', // 正在生成中的目录节点id
                addDialog: { show: false, target: null as any, isSibling: false, name: '' }, // 添加同级/子级章节弹窗
            },
            // 生成内容的模型数据，
            currentModelData: {
                id:'',
                welcome:'',
                name:''
            }, 
        })
        const getbidFormData = computed(() => {
            return {
                configId: state.currentModelData.id,
            }
        })
        // 获取登陆人id
        const userId = computed(() => {
            return localStorage.getItem("userId")
        })
        // 同一次向导流程内"退出编辑器再进入"（URL 无 docId）复用上次创建的文档，
        // 否则会新建空文档，看起来像"退出后内容就没了"（刷新因 URL 带 docId 所以正常）
        const DOC_CACHE_KEY = 'aiDocDocCache'
        const getBidFormKey = () => {
            try {
                const f = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
                return `${f.title || ''}#${f.fileSign || ''}#${JSON.stringify(f.outline || []).length}`
            } catch (e) {
                return ''
            }
        }
        const readDocCache = (): { docId: string, key: string } | null => {
            try {
                return JSON.parse(sessionStorage.getItem(DOC_CACHE_KEY) || 'null')
            } catch (e) {
                return null
            }
        }
        const writeDocCache = (docId: string) => {
            try {
                sessionStorage.setItem(DOC_CACHE_KEY, JSON.stringify({ docId, key: getBidFormKey() }))
            } catch (e) {
                console.warn('文档缓存失败', e)
            }
        }
        const initArticle = () => {
            const hasHistory = route.query.docId
            const from = route.query.from
            // 无需生成，获取模版数据
            if (from) {
                console.log('initArticle-from---',from);
                getTemplateData()
            // 无需生成，获取历史文章数据
            } else if (hasHistory) {
                console.log('initArticle-hasHistory----',hasHistory);
                getArticleData()
            }
            // 需要生成：不再自动生成全文，正文由左侧目录逐段/批量生成
            else {
                // 同一份标书（大纲/标题未变）再次进入：复用上次文档，恢复已生成正文
                const cached = readDocCache()
                if (cached && cached.docId && cached.key === getBidFormKey()) {
                    console.log('initArticle-复用上次文档---', cached.docId)
                    router.replace({ query: { ...route.query, docId: cached.docId } })
                    getArticleData(cached.docId)
                    return
                }
                console.log('initArticle-生成文章---');
                state.info.status = 'end'
                state.info.renderScene = 'create'
                // 预创建文章id，保证生成内容后可直接保存
                const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
                state.info.title = aiDocForm.title || '标书' + moment(new Date()).format('YYYYMMDDHHmmss')
                createArticleId().then(docId => {
                    state.info.docId = String(docId)
                    writeDocCache(state.info.docId)
                    router.push({
                        query: {
                            docId: state.info.docId
                        }
                    })
                })
            }
        }
        
        const scrollToBottom = useScrollToBottom('tinyEditor')
        // 流式分片回调中的滚动到底部：smartScroll.forceScrollToBottom / scrollToBottom.scroll 都会读写
        // scrollHeight/scrollTop 触发强制同步重排（reflow），每个分片执行在大文档下加剧主线程繁忙；
        // 且原来每个分片还新建 setTimeout（每秒数十个 timer 堆积）。统一合并为单一 pending timer——
        // 高频分片期间两个滚动各只执行一次（50ms 内多次分片只滚动一回）
        let scrollTimer: ReturnType<typeof setTimeout> | null = null
        const scheduleScrollToBottom = () => {
            if (scrollTimer) return
            scrollTimer = setTimeout(() => {
                scrollTimer = null
                smartScroll?.forceScrollToBottom()
                scrollToBottom.scroll()
            }, 50)
        }
        
        // 流式接口实时生成文章
        const streamArticle1 = () => {
            showProgress()
             const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
             const oneDimArr = tileData(aiDocForm?.outline)
             const markdownString = treeDataToString(oneDimArr);
             const question = '根据大纲生成全文'
             
            getArticle({
                onStart: async (params) => {
                    // successProgress()
                    console.log('onStart----');
                    state.info.status = 'start'
                    state.info.renderScene = 'create'
                    // state.info.docId = params.docId
                    // state.info.writeId = params.writeId // 这里开始没有生成id等内容
                    // state.info.title = params?.title  
                    state.article = ''
                 
                    // router.push({
                    //     query: {
                    //         docId: state.info.docId //params.docId,
                    //     }
                    // })
                },
                onArticle: async (data) => {
                    // hideProgress()
                    // console.log('onArticle----',data);
                    if(data.code === 500){
                        hideProgress()
                        ElMessage.warning('网络繁忙，请稍后重试')
                    } else if(data.code === 0){
                        
                        state.info.status = 'progress'

                        state.info.writeId = data.data.conversation_id // 写作id，每次可以不一样，理解为对话id
                        state.info.taskId = data.data.task_id //任务id
                        if(data.data.answer){
                            hideProgress()
                            state.article = data.data.answer
                        }
                        // state.article += data.data.answer

                        scheduleScrollToBottom()
                    }
                },
                onEnd: (params) => {
                    console.log('onEnd----');
                    state.info.status = 'end'
                    hideProgress()
                    // sessionStorage.removeItem('aiDocForm')
                    // 在生成文章后生成一个文章id
                    state.info.title = aiDocForm?.title || '标书' + moment(new Date()).format('YYYYMMDDHHmmss') //params.title
                    const docContentObj = JSON.parse(sessionStorage.getItem('prevPageDocContent') || '{}')
                    console.log('docContentObj',docContentObj);
                    createEmptyArticle({title: docContentObj?.title || state.info.title}).then(res => {
                         const docId = res.data
                         state.info.docId = String(docId)
                          router.push({
                            query: {
                                docId: state.info.docId //params.docId,
                            }
                        })
                    })
                },
                onError: () => {
                    state.info.status = 'error'
                    hideProgress()
                    
                    nextTick(() => {
                        alertReloadMsg()
                    })
                },
                onFormEmpty: () => {
                    hideProgress()
                },
                config: {
                    url: '/api/app/wd/chat/sendMsg',
                    method: 'post',
                     body: {
                        inputs:{ frame:markdownString },
                        query: question, //内容+问题
                        userId: userId.value,
                        configId: state.currentModelData.id,
                    }
                }
            })
        }
        // 调用dify  接口
        const streamArticle2 = () => {
            console.log('调用dify  接口');
            
             showProgress()
             const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
             const aiDocFile = JSON.parse(sessionStorage.getItem('aiDocFile') || '{}')
             console.log('aiDocForm--',aiDocForm);
             const oneDimArr = tileData(aiDocForm?.outline)
             const markdownString = treeDataToString(oneDimArr);
             const question = '根据大纲生成全文'
             state.catalog = aiDocForm.catalog || []
             const { technical, other } = splitCatalog(aiDocForm.catalog);
             state.businessCatalog = other || []
             state.technologyCatalog = technical || []
            
             chatMessages({
                onStart: async (params) => {
                    console.log('onStart----'); 
                    state.info.status = 'start'
                    state.info.renderScene = 'create'
                    state.info.title = aiDocForm.title || '标书' + moment(new Date()).format('YYYYMMDDHHmmss') //params.title

                    const docId = await createArticleId()
                    state.info.docId = String(docId)
                    state.article = ''

                    router.push({
                        query: {
                            docId: state.info.docId
                        }
                    })
                },
                onPending: async (data) => {
                    console.log('onPending----',);
                     if(data.task_id){
                        state.info.taskId = data.task_id //任务id
                     }
                     if(data.conversation_id){
                         state.info.writeId = data.conversation_id // 写作id，每次可以不一样，理解为对话id
                     }
                    //  if(data.message_id){
                    //     data.message_id = state.messageId //消息唯一 ID
                    //  }
                    //  if(data.workflow_run_id){
                    //     data.workflow_run_id = state.workflowRunId //工作流 ID
                    //  }
                    if(data.answer){
                        hideProgress()
                        state.info.status = 'progress'
                        // console.log('内容----',data.answer);
                        state.article += data.answer

                        // 滚动由 scheduleScrollToBottom 统一节流（原每分片直接 forceScrollToBottom 触发 reflow）
                        // const isUserAtBottom = smartScroll?.getIsUserAtBottom()
                        // if (isUserAtBottom) {
                        //     smartScroll?.forceScrollToBottom()
                        // }
                    }
                    scheduleScrollToBottom()
                },
                onEnd: (res) => {
                    console.log('onEnd----',);
                    state.info.status = 'end'
                    hideProgress()
                    // sessionStorage.removeItem('aiDocForm')
                    // 在生成文章后生成一个文章id
                    // const docContentObj = JSON.parse(sessionStorage.getItem('prevPageDocContent') || '{}')
                    // createEmptyArticle({title: docContentObj?.title || state.info.title}).then(res => {
                    //      const docId = res.data
                    //      state.info.docId = String(docId)
                    //       router.push({
                    //         query: {
                    //             docId: state.info.docId //params.docId,
                    //         }
                    //     })
                    // })
                },
                onError: (error) => {
                    state.info.status = 'error'
                    hideProgress()
                    
                    nextTick(() => {
                        alertReloadMsg()
                    })
                },
                onClose: (data) => {
                    console.log('onClose----');
                    hideProgress()
                },
                config: {
                    header: DifyWriteApiKey,
                    url: '/api/v1/chat-messages',
                    method: 'post',
                    body: {
                        "response_mode": "streaming",
                        // "conversation_id": "",
                        "files": aiDocFile,//[],
                        // "parent_message_id": null,
                        inputs:{ 
                            frame:markdownString,
                            project_name: aiDocForm?.title, 
                            },
                        query: question, //内容+问题
                        "user": state.currentModelData.name || userID,
                    }
                }
            })
        }
        // 调用dify  接口-分节点
        const streamArticle = () => {
            console.log('调用dify  接口-分节点 streamArticle');
            
             showProgress()
             const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
             const aiDocFile = JSON.parse(sessionStorage.getItem('aiDocFile') || '{}')
             console.log('aiDocForm--',aiDocForm);
             const oneDimArr = tileData(aiDocForm?.outline)
             const markdownString = treeDataToString(oneDimArr);

             state.catalog = aiDocForm.outline || []
             const convertedData = transformTreeData(state.catalog);
            //  console.log('convertedData',convertedData);
             const { technical, other } = splitCatalog(convertedData);
            //  console.log(technical, other);
             state.businessCatalog = other || []
             state.technologyCatalog = technical || []
             const question = '生成标书内容'
        
             chatMessages({
                onStart: async (params) => {
                    console.log('onStart----'); 
                    state.info.status = 'start'
                    state.info.renderScene = 'create'
                    state.info.title = aiDocForm.title || '标书' + moment(new Date()).format('YYYYMMDDHHmmss') //params.title

                    const docId = await createArticleId()
                    state.info.docId = String(docId)
                    // state.article = ''
                    let oneStr = processHtmlData(state.businessCatalog)//addContbusinessCatalog()
                    // console.log('oneStr',oneStr);
                    state.article = oneStr +'\n' + state.article;
                    
                    router.push({
                        query: {
                            docId: state.info.docId
                        }
                    })
                },
                onPending: async (data) => {
                    console.log('onPending----',);
                     if(data.task_id){
                        state.info.taskId = data.task_id //任务id
                     }
                     if(data.conversation_id){
                         state.info.writeId = data.conversation_id // 写作id，每次可以不一样，理解为对话id
                     }
                    if(data.answer){
                        hideProgress()
                        state.info.status = 'progress'
                        state.article += data.answer

                        // 滚动由 scheduleScrollToBottom 统一节流（原每分片直接 forceScrollToBottom 触发 reflow）
                    }
                        scheduleScrollToBottom()
                },
                onEnd: (res) => {
                    console.log('onEnd----',);
                    state.info.status = 'end'
                    // console.log('本来内容----',state.article);
                    hideProgress()
                },
                onError: (error) => {
                    state.info.status = 'error'
                    hideProgress()
                    
                    nextTick(() => {
                        alertReloadMsg()
                    })
                },
                onClose: (data) => {
                    console.log('onClose----');
                    hideProgress()
                },
                config: {
                    header: DifyWriteApiKey,
                    url: '/api/v1/chat-messages',
                    method: 'post',
                    body: {
                        "response_mode": "streaming",
                        // "conversation_id": "",
                        "files": aiDocFile,//[],
                        // "parent_message_id": null,
                        inputs:{ 
                            frame: markdownString ,
                            project_name: aiDocForm?.title, 
                            },
                        query: question, //内容+问题
                        "user": state.currentModelData.name || userID,
                    }
                }
            })
        }
        //节点文章生成
        const streamParagraph = (nodeData) => {
            console.log('节点文章生成 streamParagraph');
            
             showProgress()
             const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
             const aiDocFile = JSON.parse(sessionStorage.getItem('aiDocFile') || '{}')
             console.log('aiDocForm--',aiDocForm);
             console.log('aiDocFile--',aiDocFile);
          
             const question = '生成标书内容'
             chatMessages({
                onStart: async (params) => {
                    console.log('onStart----'); 
                    state.info.status = 'start'
                    state.info.renderScene = 'create'
                    state.info.title = aiDocForm.title || '标书' + moment(new Date()).format('YYYYMMDDHHmmss') //params.title

                    const docId = await createArticleId()
                    state.info.docId = String(docId)
                    state.paragraph= ''
                    router.push({
                        query: {
                            docId: state.info.docId
                        }
                    })
                },
                onPending: async (data) => {
                    console.log('onPending----',);
                     if(data.task_id){
                        state.info.taskId = data.task_id //任务id
                     }
                     if(data.conversation_id){
                         state.info.writeId = data.conversation_id // 写作id，每次可以不一样，理解为对话id
                     }
                    if(data.answer){
                        // hideProgress()
                        state.info.status = 'progress'

                        state.paragraph += data.answer
                       
                    }
                },
                onEnd: (res) => {
                    console.log('onEnd----',state.paragraph);
                    state.info.status = 'end'
                    // 生成全部内容后把内容查找插入到相应位置
                    const temp = deepCopy(state.paragraph)
                    state.paragraph = transBreakToPara(temp)
                    console.log('节点段落内容----',state.paragraph);
                    // state.article = getFullText(state.article,state.paragraph)
                    state.article = replaceContentInArticle(getCurrentArticle(), state.paragraph);

                    hideProgress()
                    // state.paragraph = ''
                },
                onError: (error) => {
                    state.info.status = 'error'
                    hideProgress()
                    
                    nextTick(() => {
                        alertReloadMsg()
                    })
                },
                onClose: (data) => {
                    console.log('onClose----');
                    hideProgress()
                },
                config: {
                    header: DifyWriteApiKey,
                    url: '/api/v1/chat-messages',
                    method: 'post',
                    body: {
                        "response_mode": "streaming",
                        "files": aiDocFile,//[],
                        inputs:{ 
                            frame: nodeData ,
                            project_name: aiDocForm?.title, 
                            },
                        query: question, //内容+问题
                        "user": state.currentModelData.name || userID,
                    }
                }
            })
        }
        //第一次加载补全商务目录
        const addContbusinessCatalog =()=>{
             let oneNodeData = state.businessCatalog
                oneNodeData = oneNodeData.map(item => {
                     item.root=true
                     return item
                })  
                let oneStr = ''
                let oneNode = treeDataToOne(oneNodeData)
                // oneNode = oneNode.map(item=>{
                //     return `<h3>${item}</h3>`
                // })
                oneStr = oneNode.join('\n')
                // console.log('transBreakToPara(oneNode)',transBreakToPara(oneNode));
                return transBreakToPara(oneStr)
        }
         const extractTitle=(html) =>{
            const parser = new DOMParser();
            const doc = parser.parseFromString(html, 'text/html');
            const heading = doc.querySelector('h1, h2, h3, h4, h5, h6');
            return heading ? heading.textContent.trim() : null;
        }
        // 加生成的段落内容替换到相应位置渲染全文
        const getFullText = (article, paragraph)=>{
            // 创建DOM解析器
            const parser = new DOMParser();
            
            // 解析文章和段落
            const articleDoc = parser.parseFromString(article, 'text/html');
            const paragraphDoc = parser.parseFromString(paragraph, 'text/html');
             // 获取段落中的所有标题
            const paragraphHeadings = paragraphDoc.querySelectorAll('h1, h2, h3, h4, h5, h6');
            
            if (paragraphHeadings.length === 0) {
                throw new Error('段落中没有找到标题');
            }
            
            // 获取第一个和最后一个标题
            const firstHeading = paragraphHeadings[0];
            const lastHeading = paragraphHeadings[paragraphHeadings.length - 1];
            console.log(firstHeading,lastHeading);
            // 在文章中查找第一个匹配的标题
            const articleHeadings = articleDoc.querySelectorAll('h1, h2, h3, h4, h5, h6');
            let firstMatchIndex = -1;
            let lastMatchIndex = -1;
            
            for (let i = 0; i < articleHeadings.length; i++) {
                if (articleHeadings[i].textContent === firstHeading.textContent) {
                    firstMatchIndex = i;
                    break;
                }
            }
            
            if (firstMatchIndex === -1) {
                throw new Error('在文章中没有找到匹配的标题: ' + firstHeading.textContent);
            }
             // 在文章中查找最后一个匹配的标题
            for (let i = firstMatchIndex; i < articleHeadings.length; i++) {
                if (articleHeadings[i].textContent === lastHeading.textContent) {
                    lastMatchIndex = i;
                    break;
                }
            }
            
            if (lastMatchIndex === -1) {
                throw new Error('在文章中没有找到匹配的标题: ' + lastHeading.textContent);
            }
            
            // 获取第一个匹配标题的父元素
            const parentElement = articleHeadings[firstMatchIndex].parentNode;
             // 计算需要删除的节点范围
            const startNode = articleHeadings[firstMatchIndex];
            const endNode = articleHeadings[lastMatchIndex];
            
            let currentNode = startNode;
            let nodesToRemove = [];
             // 收集需要删除的节点
            while (currentNode) {
                nodesToRemove.push(currentNode);
                if (currentNode === endNode) break;
                currentNode = currentNode.nextElementSibling;
            }
            
            // 删除旧内容
            nodesToRemove.forEach(node => parentElement.removeChild(node));
            
            // 插入新内容
            const tempDiv = document.createElement('p');
            tempDiv.innerHTML = paragraph;
            
            while (tempDiv.firstChild) {
                parentElement.insertBefore(tempDiv.firstChild, articleHeadings[firstMatchIndex] || null);
            }
            
            // 返回更新后的HTML
            return articleDoc.body.innerHTML;
   
        }
        const replaceContentInArticle = (article: string, paragraph: string): string => {
            // 创建DOM解析器
            const parser = new DOMParser();
            
            // 解析文章和段落
            const articleDoc = parser.parseFromString(article, 'text/html');
            const paragraphDoc = parser.parseFromString(paragraph, 'text/html');
            
            // 获取段落中的所有标题
            const paragraphHeadings = Array.from(paragraphDoc.querySelectorAll('h1, h2, h3, h4, h5, h6'));
            
            if (paragraphHeadings.length === 0) {
                // 如果没有标题，直接将段落内容追加到文章末尾
                const articleBody = articleDoc.body;
                const paragraphBody = paragraphDoc.body;
                while (paragraphBody.firstChild) {
                    articleBody.appendChild(paragraphBody.firstChild.cloneNode(true));
                }
                return articleBody.innerHTML;
            }
            
            // 处理每个标题块
            for (let i = 0; i < paragraphHeadings.length; i++) {
                const currentHeading = paragraphHeadings[i];
                const nextHeading = i < paragraphHeadings.length - 1 ? paragraphHeadings[i + 1] : null;
                
                // 获取当前标题到下一个标题之间的所有内容
                const contentNodes = getNodesBetween(currentHeading, nextHeading, paragraphDoc);
                
                // 在文章中查找匹配的标题（基于文本内容模糊匹配）
                const matchingHeading = findMatchingHeadingByText(articleDoc, currentHeading);
                console.log('匹配的内容',matchingHeading);
                if (matchingHeading) {
                    // 找到匹配的标题，替换内容
                    replaceHeadingContent(matchingHeading, contentNodes, articleDoc);
                } else {
                    // 没有找到匹配的标题，将内容添加到文章末尾
                    appendToArticleEnd(contentNodes, articleDoc);
                }
            }
            
            return articleDoc.body.innerHTML;
        };

        // 辅助函数：提取标题的纯文本内容（忽略编号）
        const extractTitleText = (heading: Element): string => {
            let text = heading.textContent || '';

            // 移除可能的前导编号（如 "1.1 " 或 "2.1.1 "）
            text = text.replace(/^\d+(\.\d+)*\s/, '');

            return text.trim();
        };
        // 按标题文本在文章中查找标题元素（忽略前导编号、不限级别）
        const findHeadingByText = (doc: Document, text: string): Element | null => {
            const target = String(text || '').trim()
            if (!target) return null
            const plainTarget = target.replace(/^\d+(\.\d+)*\s/, '')
            const headings = doc.querySelectorAll('h1, h2, h3, h4, h5, h6')
            for (let i = 0; i < headings.length; i++) {
                const t = (headings[i].textContent || '').trim()
                if (t === target || extractTitleText(headings[i]) === plainTarget) return headings[i]
            }
            return null
        }
        // 生成内容 markdown 预处理：中文序号标题（一、xxx）转 markdown 标题；孤立列表序号（"1." 单独成行）与下一行合并
        const preprocessGenerateMarkdown = (text: string): string => {
            // 返回内容中的字面 \n（反斜杠+n 两个字符）统一转为真实换行，避免被当作文字展示
            const lines = String(text || '').replace(/\\n/g, '\n').split('\n')
            const result: string[] = []
            for (let i = 0; i < lines.length; i++) {
                const line = lines[i]
                // 跳过代码块内容，避免误处理
                if (/^\s*```/.test(line)) {
                    result.push(line)
                    i++
                    while (i < lines.length && !/^\s*```/.test(lines[i])) {
                        result.push(lines[i])
                        i++
                    }
                    if (i < lines.length) result.push(lines[i])
                    continue
                }
                // 装饰性角标/列表符开头的编号标题（如 "▪3、xxx"、"- 3、xxx"）：去掉符号，避免标题前渲染出多余方块/圆点
                const bulletMatch = line.match(/^\s*(?:[-*+]|[▪▫■□●○◆◇▶►※•·])\s*(\d+、\s*.+)$/)
                if (bulletMatch) {
                    result.push(bulletMatch[1])
                    continue
                }
                // 中文序号标题（一、二、...）转为 markdown 标题
                const zhMatch = line.match(/^\s*([一二三四五六七八九十百]+)、\s*(.+)$/)
                if (zhMatch) {
                    result.push(`#### ${zhMatch[1]}、${zhMatch[2]}`)
                    continue
                }
                // 孤立的有序列表序号（如 "1." 单独成行），与下一行内容合并
                if (/^\s*\d+\.\s*$/.test(line)) {
                    let j = i + 1
                    while (j < lines.length && !lines[j].trim()) j++
                    if (j < lines.length) {
                        result.push(`${line.trim()} ${lines[j].trim()}`)
                        i = j
                        continue
                    }
                }
                result.push(line)
            }
            // 去除段落内的单个换行：相邻普通文本行直接拼接（标题、列表、代码块、表格等结构行不动）
            // 两侧均为英文/数字时补一个空格，避免单词粘连；其余（中文场景）直接相连
            // 编号项（2.xxx，点后可无空格）与待补充横线行（含 ___）不合并：
            // 合并进同一段落后 text-indent 只作用于首行，会造成各行缩进不一致、不对齐
            const isTextLine = (l: string) => {
                const t = l.trim()
                if (!t) return false
                if (/^(#{1,6}\s|[-*+]\s|>|```|\||---+|\d+\.|\d+、)/.test(t)) return false
                if (/[_＿]{3,}/.test(t)) return false
                return true
            }
            // 编号项/待补充横线这类"纯文本结构行"：与普通文本相邻时需空行分隔，
            // 否则 markdown-it 把单个换行当作段内软换行，渲染时折叠成空格流到同一行
            const isPlainStructural = (l: string) => {
                const t = l.trim()
                if (!t) return false
                if (/^(#{1,6}\s|[-*+]\s|>|```|\||---+)/.test(t)) return false
                return /^(\d+\.|\d+、)/.test(t) || /[_＿]{3,}/.test(t)
            }
            const merged: string[] = []
            let inCode = false
            result.forEach((line) => {
                if (/^\s*```/.test(line)) inCode = !inCode
                const prev = merged[merged.length - 1]
                if (!inCode && prev !== undefined && isTextLine(prev) && isTextLine(line)) {
                    const next = line.trim()
                    merged[merged.length - 1] = /[A-Za-z0-9]$/.test(prev) && /^[A-Za-z0-9]/.test(next) ? `${prev} ${next}` : prev + next
                } else {
                    if (!inCode && prev !== undefined && prev.trim() && line.trim()
                        && !/^\s*```/.test(prev) && !/^\s*```/.test(line)
                        && (isPlainStructural(prev) || isPlainStructural(line))) {
                        merged.push('')
                    }
                    merged.push(line)
                }
            })
            // 待补充横线（下划线）长度封顶，避免超出版心换行
            // 有序列表行（如 "2. xxx"）转义点号：避免 markdown-it 渲染成 <ol>，
            // 列表自带左 padding 与相邻段落的 2em 首行缩进不一致，造成各行不对齐
            // 下划线转义（\_）：避免 markdown-it 把 __ 当作加粗语法，横线被渲染成嵌套 <strong>
            return merged
                .map(l => l.replace(/^(\s*)(\d+)\.\s+/, '$1$2\\. '))
                .join('\n')
                .replace(/[_＿]{21,}/g, '____________________')
                .replace(/_/g, '\\_')
        }
        // 生成内容中的普通段落（p）统一加 2em 首行缩进，标题（h1-h6）不缩进
        const indentGeneratedParagraphs = (html: string): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(html || '', 'text/html')
            doc.body.querySelectorAll('p').forEach((p: HTMLElement) => {
                p.style.textIndent = '2em'
            })
            return doc.body.innerHTML
        }
        // 生成 HTML 清洗：
        // 1. 待补充横线：超长下划线封顶、短下划线补足，最终转为 <u> 下划线元素（线在文字下方，与 Word 格式一致）
        // 2. 编号式列表转普通段落：ol/li 自带左 padding，与相邻段落的 2em 首行缩进不一致会不对齐；
        //    ul/ol 的 li 均为"数字、"开头时去掉列表圆点角标；其余 ol 恢复编号文本转段落
        // 3. 标题/段落/列表项开头的装饰性角标（▪•● 等）去掉，避免标题前多出方块/圆点
        const cleanGeneratedHtml = (html: string): string => {
            // 段首空白/&nbsp;/全角空格（Word 缩进残留）去掉，避免与统一的首行缩进叠加成双份缩进
            const strippedHtml = String(html || '').replace(/(<p(\s[^>]*)?>)([\s 　]|&nbsp;)+/gi, '$1')
            const parser = new DOMParser()
            const doc = parser.parseFromString(strippedHtml, 'text/html')
            // docx-preview 页面包装（section=页边距盒、article=内层正文流容器）只服务页面布局：
            // 上游模板/智能体回答把它带进正文时，页边距与编辑器版心叠加内容被挤到中间一条，
            // 且标题块嵌套在包装内逃过去重——统一拍平
            doc.body.querySelectorAll('section, article').forEach((sec) => {
                sec.replaceWith(...Array.from(sec.childNodes))
            })
            // 上游（抽取/智能体转述）转义过的表格 HTML 还原为真实表格元素：
            // 文本节点里出现 <table>/</td> 这类标签文本，说明 HTML 被转义成了纯文本，
            // 不还原的话表格源码会原样显示在正文里
            const escapedWalker = doc.createTreeWalker(doc.body, NodeFilter.SHOW_TEXT)
            const escapedNodes: Node[] = []
            let escapedNode: Node | null
            while ((escapedNode = escapedWalker.nextNode())) {
                const v = escapedNode.nodeValue || ''
                if (/<table[\s>]/i.test(v) || /<\/(table|thead|tbody|tr|td|th)>/i.test(v)) escapedNodes.push(escapedNode)
            }
            escapedNodes.forEach((node) => {
                const tpl = doc.createElement('template')
                tpl.innerHTML = node.nodeValue || ''
                node.parentNode?.replaceChild(tpl.content, node)
            })
            const capTextWalker = doc.createTreeWalker(doc.body, NodeFilter.SHOW_TEXT)
            let capNode: Node | null
            while ((capNode = capTextWalker.nextNode())) {
                capNode.nodeValue = (capNode.nodeValue || '')
                    .replace(/[_＿]{21,}/g, '____________________') // 超长横线封顶，避免超出版心换行
                    // 短下划线（1~3 个）：智能体常把长填空横线坍缩成单个 _，补足为标准填空横线
                    .replace(/(?<![_＿])[_＿]{1,3}(?![_＿])/g, '__________')
            }
            // 填空横线转为 <u> 下划线元素（线在文字下方，与 Word 格式一致；html-docx 导出可保留），而非一串 _ 字符
            const blankWalker = doc.createTreeWalker(doc.body, NodeFilter.SHOW_TEXT)
            const blankNodes: Node[] = []
            let blankNode: Node | null
            while ((blankNode = blankWalker.nextNode())) {
                if (/[_＿]{3,}/.test(blankNode.nodeValue || '')) blankNodes.push(blankNode)
            }
            blankNodes.forEach((node) => {
                const frag = doc.createDocumentFragment()
                ;(node.nodeValue || '').split(/([_＿]{3,})/).forEach((part) => {
                    if (/^[_＿]{3,}$/.test(part)) {
                        const u = doc.createElement('u')
                        // 下划线宽度与原横线长度近似（_ 约 0.5em，nbsp 约 0.25em，按 2 倍换算），封顶 24 个 nbsp（≈6em，与占位条宽度上限一致）
                        u.innerHTML = '&nbsp;'.repeat(Math.min(part.length * 2, 24))
                        frag.appendChild(u)
                    } else if (part) {
                        frag.appendChild(doc.createTextNode(part))
                    }
                })
                node.parentNode?.replaceChild(frag, node)
            })
            doc.body.querySelectorAll('ul, ol').forEach((list) => {
                const items = Array.from(list.children).filter(el => el.tagName === 'LI')
                if (!items.length) return
                // 编号项（"1、"或"1."开头）列表转普通段落：列表默认左 padding 与段落首行缩进不一致，会参差不齐
                const isNumList = items.every(li => /^\s*\d+[、.．]/.test(li.textContent || ''))
                if (list.tagName === 'UL' && !isNumList) return
                const start = parseInt(list.getAttribute('start') || '1', 10)
                items.forEach((li, idx) => {
                    const p = doc.createElement('p')
                    // ul 的编号在文本里，原样保留；ol 的编号由列表渲染，转为段落时补回文本
                    p.innerHTML = list.tagName === 'OL' && !isNumList ? `${start + idx}. ${li.innerHTML}` : li.innerHTML
                    list.parentNode.insertBefore(p, list)
                })
                list.remove()
            })
            doc.body.querySelectorAll('h1, h2, h3, h4, h5, h6, p, li').forEach((el) => {
                const walker = doc.createTreeWalker(el, NodeFilter.SHOW_TEXT)
                const first = walker.nextNode()
                if (first) first.nodeValue = (first.nodeValue || '').replace(/^\s*[▪▫■□●○◆◇▶►※•·]\s*/, '')
            })
            // 表格规范化：占满版心宽度、实线边框（无边框表格在编辑器里只显示虚线辅助线）、
            // 清除 docx/上游带来的固定行高，行高按一行内容自适应；单元格内段落去掉外边距防止撑高行
            doc.body.querySelectorAll('table').forEach((table: HTMLElement) => {
                table.style.width = '100%'
                table.style.borderCollapse = 'collapse'
                table.style.border = '1px solid #000'
                table.removeAttribute('height')
                table.querySelectorAll('tr').forEach((tr: HTMLElement) => {
                    tr.style.removeProperty('height')
                    tr.removeAttribute('height')
                })
                table.querySelectorAll('td, th').forEach((cell: HTMLElement) => {
                    cell.style.border = '1px solid #000'
                    cell.style.padding = '2px 6px'
                    cell.style.removeProperty('height')
                    cell.removeAttribute('height')
                    cell.querySelectorAll('p').forEach((p: HTMLElement) => {
                        p.style.margin = '0'
                    })
                    // 完全空的单元格补 &nbsp;：没有任何内容的 td 会塌缩成一条细线，
                    // 补一个空格让空行保持一行文字的高度
                    if (!cell.textContent?.trim() && !cell.querySelector('img, video, table')) {
                        cell.innerHTML = '&nbsp;'
                    }
                })
            })
            // 正文统一宋体、1.5 倍行距；字号尊重内容自带内联值（restoreTemplateStyles 已从模板恢复原有格式），
            // 无内联字号时兜底小四（12pt），标题（h1-h6）保持原有字号字重
            doc.body.querySelectorAll('p, li, td, th, span, font, u, strong, em, b, i, a, div').forEach((el: HTMLElement) => {
                if (el.closest('h1, h2, h3, h4, h5, h6')) return
                el.style.fontFamily = "'宋体', SimSun, serif"
                if (!el.style.fontSize) el.style.fontSize = '12pt'
                el.style.lineHeight = '1.5'
            })
            // 正文段落统一首行缩进 2 字符：先清掉 Word 来源的缩进残留（悬挂缩进、左内边距），
            // 再统一设置；表格单元格、居中/右对齐段落不缩进
            doc.body.querySelectorAll('p').forEach((p: HTMLElement) => {
                if (p.closest('h1, h2, h3, h4, h5, h6')) return
                p.style.removeProperty('padding-left')
                p.style.removeProperty('margin-left')
                const align = (p.style.textAlign || p.getAttribute('align') || '').replace(/\s/g, '')
                if (p.closest('td, th') || align === 'center' || align === 'right') {
                    p.style.textIndent = '0'
                    return
                }
                p.style.textIndent = '2em'
            })
            // 下划线填空统一转为定宽占位条（封顶 6em）：
            // 从原文档抽取的模板带着 Word 整行宽的下划线空白串（<u>+空格/nbsp），
            // 智能体填充后原样返回，不收敛会远超版心显得过长
            return normalizeBlankUnderlines(doc.body.innerHTML)
        }
        // 模板填充返回的内容常丢失模板内联排版样式（智能体生成不保留样式细节），导致抽取内容显示偏小、
        // 格式未还原。按类别统计恢复（模板是"原有格式"的权威来源）：正文 p 字号/字体众数、居中块字号众数、
        // 各 h 层级样式——节内排版通常统一，统计恢复不依赖逐块文本配对（智能体改写填空后配对脆弱）。
        // 块级字号恢复后清掉子孙内联元素的 font-size（智能体转述的小字号会覆盖块级继承）
        const restoreTemplateStyles = (contentHtml: string, templateHtml: string): string => {
            if (!contentHtml || !templateHtml) return contentHtml
            const parser = new DOMParser()
            const contentDoc = parser.parseFromString(String(contentHtml), 'text/html')
            const tplDoc = parser.parseFromString(String(templateHtml), 'text/html')
            const STYLE_PROPS = ['font-size', 'font-family', 'text-align', 'font-weight', 'text-indent', 'line-height']
            const isCenter = (el: HTMLElement) => /center/i.test(el.style.textAlign || el.getAttribute('align') || '')
            const modeOf = (vals: string[]): string => {
                const count = new Map<string, number>()
                vals.filter(Boolean).forEach(v => count.set(v, (count.get(v) || 0) + 1))
                let best = ''
                let max = 0
                count.forEach((n, v) => { if (n > max) { max = n; best = v } })
                return best
            }
            const tplPs = Array.from(tplDoc.body.querySelectorAll('p')) as HTMLElement[]
            const bodyPs = tplPs.filter(p => !isCenter(p) && (p.textContent || '').trim())
            const centerPs = tplPs.filter(p => isCenter(p) && (p.textContent || '').trim())
            const bodySize = modeOf(bodyPs.map(p => p.style.fontSize))
            const bodyFamily = modeOf(bodyPs.map(p => p.style.fontFamily))
            const centerSize = modeOf(centerPs.map(p => p.style.fontSize))
            // 各 h 层级的完整排版样式（模板该节有对应层级标题时才有）
            const hStyle: Record<string, Record<string, string>> = {}
            ;(['h1', 'h2', 'h3', 'h4', 'h5', 'h6'] as const).forEach((tag) => {
                const el = tplDoc.body.querySelector(tag) as HTMLElement | null
                if (!el) return
                const st: Record<string, string> = {}
                STYLE_PROPS.forEach((prop) => { const v = el.style.getPropertyValue(prop); if (v) st[prop] = v })
                if (Object.keys(st).length) hStyle[tag] = st
            })
            let restored = 0
            const blocks = Array.from(contentDoc.body.querySelectorAll('p, h1, h2, h3, h4, h5, h6')) as HTMLElement[]
            blocks.forEach((cb) => {
                if (!(cb.textContent || '').trim()) return
                const tag = cb.tagName.toLowerCase()
                if (/^h[1-6]$/.test(tag)) {
                    const st = hStyle[tag]
                    if (!st) return // 模板该节无此层级标题：保留编辑器标题样式
                    Object.entries(st).forEach(([k, v]) => cb.style.setProperty(k, v))
                } else if (isCenter(cb) && centerSize) {
                    // 居中大标题类内容：恢复居中 + 模板居中块字号
                    cb.style.setProperty('text-align', 'center')
                    cb.style.setProperty('font-size', centerSize)
                    if (bodyFamily) cb.style.setProperty('font-family', bodyFamily)
                } else if (bodySize) {
                    cb.style.setProperty('font-size', bodySize)
                    if (bodyFamily) cb.style.setProperty('font-family', bodyFamily)
                } else {
                    return
                }
                // 清掉子孙内联元素上的 font-size，让块级恢复的字号生效
                cb.querySelectorAll('[style]').forEach((el) => (el as HTMLElement).style.removeProperty('font-size'))
                restored++
            })
            console.log('[extract] 模板样式恢复:', `内容块 ${blocks.length}，恢复 ${restored}`,
                `正文字号 ${bodySize || '无'}，居中 ${centerSize || '无'}`)
            return contentDoc.body.innerHTML
        }
        // 打开历史文档/模板时的整篇正文格式归一化（已保存文档可能带有 Word 原生的悬挂缩进、
        // 左内边距、未转换的编号列表，与统一格式混排会缩进参差不齐）：
        // 编号列表转普通段落、清除缩进残留，正文统一宋体小四（12pt）、1.5 倍行距、首行缩进 2 字符；
        // 标题（h1-h6）、表格单元格、居中/右对齐段落除外（居中段落字号不强制，保护封面大标题）
        const normalizeArticleFormat = (html: string): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(
                String(html || '').replace(/(<p(\s[^>]*)?>)([\s 　]|&nbsp;)+/gi, '$1'),
                'text/html')
            doc.body.querySelectorAll('ul, ol').forEach((list) => {
                const items = Array.from(list.children).filter(el => el.tagName === 'LI')
                if (!items.length) return
                const isNumList = items.every(li => /^\s*\d+[、.．]/.test(li.textContent || ''))
                if (list.tagName === 'UL' && !isNumList) return
                const start = parseInt(list.getAttribute('start') || '1', 10)
                items.forEach((li, idx) => {
                    const p = doc.createElement('p')
                    p.innerHTML = list.tagName === 'OL' && !isNumList ? `${start + idx}. ${li.innerHTML}` : li.innerHTML
                    list.parentNode.insertBefore(p, list)
                })
                list.remove()
            })
            doc.body.querySelectorAll('p').forEach((p: HTMLElement) => {
                if (p.closest('h1, h2, h3, h4, h5, h6')) return
                p.style.removeProperty('padding-left')
                p.style.removeProperty('margin-left')
                const align = (p.style.textAlign || p.getAttribute('align') || '').replace(/\s/g, '')
                const excluded = align === 'center' || align === 'right'
                if (!excluded) {
                    p.style.fontFamily = "'宋体', SimSun, serif"
                    p.style.fontSize = '12pt'
                    p.style.lineHeight = '1.5'
                }
                if (p.closest('td, th') || excluded) {
                    p.style.textIndent = '0'
                    return
                }
                p.style.textIndent = '2em'
            })
            // 段落内联元素字号跟随正文（标题、居中段落内除外）
            doc.body.querySelectorAll('span, font, u, strong, em, b, i, a').forEach((el: HTMLElement) => {
                if (el.closest('h1, h2, h3, h4, h5, h6')) return
                const p = el.closest('p')
                const align = p ? (p.style.textAlign || p.getAttribute('align') || '').replace(/\s/g, '') : ''
                if (align === 'center' || align === 'right') return
                el.style.fontFamily = "'宋体', SimSun, serif"
                el.style.fontSize = '12pt'
            })
            return doc.body.innerHTML
        }
        // 标题文本是否一致（忽略前导编号）
        const isSameOutlineTitle = (a: string, b: string): boolean => {
            const ta = String(a || '').trim()
            const tb = String(b || '').trim()
            if (!ta || !tb) return false
            return ta === tb || ta.replace(/^\d+(\.\d+)*\s/, '') === tb.replace(/^\d+(\.\d+)*\s/, '')
        }
        // 按左侧大纲顺序展开的标题列表（章 -> 各级子章节，递归）
        const getOrderedCatalogTitles = (): string[] => {
            const titles: string[] = []
            const walk = (nodes) => {
                (nodes || []).forEach((n: any) => {
                    if (n?.data?.label) titles.push(n.data.label)
                    walk(n?.children)
                })
            }
            walk(state.page.catalog)
            return titles
        }
        // 按大纲顺序找到应插入的位置：排在当前标题之后且已存在于文章中的第一个标题
        const findInsertBeforeNode = (doc: Document, titleText: string): Element | null => {
            const titles = getOrderedCatalogTitles()
            const idx = titles.findIndex(t => isSameOutlineTitle(t, titleText))
            if (idx === -1) return null
            for (let i = idx + 1; i < titles.length; i++) {
                const h = findHeadingByText(doc, titles[i])
                if (h) return h
            }
            return null
        }
        // 文章中不存在该标题时，按大纲顺序插入（找不到位置则追加到文末）；level 为标题层级（章=1，子章节最深 4）
        const ensureHeading = (article: string, label: string, level = 1): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(article || '', 'text/html')
            if (findHeadingByText(doc, label)) return doc.body.innerHTML
            const h = doc.createElement(`h${Math.min(Math.max(level, 1), 6)}`)
            h.textContent = label
            const beforeNode = findInsertBeforeNode(doc, label)
            if (beforeNode) {
                beforeNode.parentNode.insertBefore(h, beforeNode)
            } else {
                doc.body.appendChild(h)
            }
            return doc.body.innerHTML
        }
        // 删除指定标题及其下内容（用于批量生成前清理零散生成的小节，避免重复）
        const removeSectionByTitle = (article: string, titleText: string): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(article || '', 'text/html')
            const target = findHeadingByText(doc, titleText)
            if (!target) return article
            const level = parseInt(target.tagName.substring(1))
            const toRemove: Element[] = [target]
            let next = target.nextElementSibling
            while (next) {
                if (/^H[1-6]$/.test(next.tagName) && parseInt(next.tagName.substring(1)) <= level) break
                toRemove.push(next)
                next = next.nextElementSibling
            }
            toRemove.forEach(n => n.remove())
            return doc.body.innerHTML
        }
        // 标题纯文本（去掉"第X章"/"（一）"/"X.Y"/"A4、"等编号前缀），用于编号变动后的标题匹配
        const plainTitle = (text = ''): string => {
            return String(text || '').trim()
                .replace(/^第[一二三四五六七八九十\d]+(?:章|部分)\s*/, '')
                .replace(/^[（(][一二三四五六七八九十]+[）)]\s*/, '') // （一）（二）式章节编号
                .replace(/^[A-Za-z]\d+(\.\d+)*[、.．]?\s*/, '') // A4、资格证明文件 式字母+数字编号
                .replace(/^\d+(\.\d+)*\s*/, '')
                .trim()
        }
        // 标题归一化（宽松）：在 plainTitle 基础上去括号及其内容、标点、空白，
        // 用于目录与原文"同名不同写法"的章节匹配
        // （如目录"总公司投标授权书" vs 原文"总公司投标授权书（分支机构适用）"）
        const normTitleLoose = (s = ''): string => plainTitle(s)
            .replace(/[（(【[][^）)】\]]*[）)】\]]/g, '')
            .replace(/[\s　，,、。；;：:/／\-—_（）()【】[\]《》<>]/g, '')
        // 标题宽松判等：归一化后相等 / 互相包含（短名是全称一部分，如"资格声明" ⊂ "资格声明及相关证书"），
        // 或字符覆盖率达 0.7（如"法人代表证明书" vs "法定代表人证明书"，7/8=0.875）。
        // 覆盖率分母用【较长串】：短串高占比只说明短标题被长标题部分包含，是"局部共享词组"而非同名
        // （如"公司授权书格式" vs "法定代表人证明或公司授权书"共享"公司授权书"，5/11=0.45 不达阈值，
        //  若按短串 5/7=0.71 会误判同名——父节标题被当成目标小节标题，导致抽取定位偏到父节）
        const isTitleLike = (a = '', b = ''): boolean => {
            const x = normTitleLoose(a)
            const y = normTitleLoose(b)
            if (!x || !y) return false
            if (x === y || x.includes(y) || y.includes(x)) return true
            const [sh, lg] = x.length <= y.length ? [x, y] : [y, x]
            if (sh.length < 2) return false
            let hit = 0
            const rest = lg.split('')
            for (const ch of sh) {
                const idx = rest.indexOf(ch)
                if (idx > -1) { hit++; rest.splice(idx, 1) }
            }
            return hit / lg.length >= 0.7
        }
        // 按纯文本在文章中查找标题（编号变动后仍能命中）
        const findHeadingByPlain = (doc: Document, label: string): Element | null => {
            const plain = plainTitle(label)
            if (!plain) return null
            const headings = doc.querySelectorAll('h1, h2, h3, h4, h5, h6')
            for (let i = 0; i < headings.length; i++) {
                if (plainTitle(headings[i].textContent || '') === plain) return headings[i]
            }
            return null
        }
        // 文章标题与目录节点按出现顺序一一配对（同名章节按顺序对应，避免同名标题错配）
        const pairHeadings = (doc: Document): Map<string, Element> => {
            const headings = Array.from(doc.querySelectorAll('h1, h2, h3, h4, h5, h6')) as Element[]
            const used = new Set<number>()
            const pairs = new Map<string, Element>()
            const walk = (nodes) => {
                (nodes || []).forEach((n: any) => {
                    const plain = plainTitle(n?.data?.label || '')
                    if (plain) {
                        const hi = headings.findIndex((el, i) => !used.has(i) && plainTitle(el.textContent || '') === plain)
                        if (hi > -1) {
                            used.add(hi)
                            pairs.set(n.data.id, headings[hi])
                        }
                    }
                    walk(n?.children)
                })
            }
            walk(state.page.catalog)
            return pairs
        }
        // 目录重排（上移/下移）后，正文按目录顺序整体重排：
        // 正文只含已生成章节的子集，单块移动会与目录错位，故按目录同级序号重排各级标题块
        const reorderArticleByCatalog = (article: string): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(article || '', 'text/html')
            // 目录节点 → 同级序号（章为顶层下标，子章节为父节点内下标）
            const siblingOrder = new Map<string, number>()
            const markOrder = (nodes) => {
                (nodes || []).forEach((n: any, i: number) => {
                    if (n?.data?.id) siblingOrder.set(n.data.id, i)
                    markOrder(n?.children)
                })
            }
            markOrder(state.page.catalog)
            // 标题元素 → 目录节点id（按出现顺序配对）
            const headingNodeId = new Map<Element, string>()
            pairHeadings(doc).forEach((h, id) => headingNodeId.set(h, id))
            const orderOf = (heading: Element | null): number | null => {
                if (!heading) return null
                const id = headingNodeId.get(heading)
                return id !== undefined && siblingOrder.has(id) ? siblingOrder.get(id)! : null
            }
            // 递归重排：container 为同级元素列表，按 level 级标题分块，块内递归下一级
            const reorderLevel = (container: Element[], level: number): Element[] => {
                if (level > 6 || !container.length) return container
                const blocks: { heading: Element | null; els: Element[] }[] = []
                let cur: { heading: Element | null; els: Element[] } = { heading: null, els: [] }
                container.forEach(el => {
                    const isH = /^H[1-6]$/.test(el.tagName)
                    const lv = isH ? parseInt(el.tagName.substring(1)) : 99
                    if (lv === level) {
                        if (cur.heading || cur.els.length) blocks.push(cur)
                        cur = { heading: el, els: [el] }
                    } else {
                        cur.els.push(el)
                    }
                })
                if (cur.heading || cur.els.length) blocks.push(cur)
                // 块内内容递归下一级标题
                blocks.forEach(b => {
                    if (b.heading) b.els = [b.heading, ...reorderLevel(b.els.slice(1), level + 1)]
                })
                // 有目录序号的块按序号排序后回填到原位置；未配对块（前言、生成内容自带标题等）原位不动
                const paired = blocks.filter(b => orderOf(b.heading) !== null)
                paired.sort((b1, b2) => orderOf(b1.heading)! - orderOf(b2.heading)!)
                let p = 0
                return blocks.flatMap(b => (orderOf(b.heading) !== null ? paired[p++] : b).els)
            }
            const reordered = reorderLevel(Array.from(doc.body.children) as Element[], 1)
            doc.body.innerHTML = ''
            reordered.forEach(el => doc.body.appendChild(el))
            return doc.body.innerHTML
        }
        // 目录编号重排后，同步正文标题文本（按顺序配对，同名章节一一对应，避免误改同名/生成内容自带标题）
        const syncArticleHeadings = (article: string): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(article || '', 'text/html')
            const pairs = pairHeadings(doc)
            const walk = (nodes) => {
                (nodes || []).forEach((n: any) => {
                    const label = n?.data?.label || ''
                    const h = label ? pairs.get(n?.data?.id) : null
                    if (h && (h.textContent || '').trim() !== label) h.textContent = label
                    walk(n?.children)
                })
            }
            walk(state.page.catalog)
            return doc.body.innerHTML
        }
        // 用生成内容整体替换指定标题下的内容；标题不存在则按大纲顺序插入（找不到位置则追加到文末）
        const replaceSectionContent = (article: string, titleText: string, innerHtml: string, headingTag = 'h2'): string => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(article || '', 'text/html')
            const tmp = doc.createElement('div')
            tmp.innerHTML = innerHtml
            // 空白节点（空标题、空段落、纯空白文本节点）去掉，避免生成内容带多余空行
            const isBlankNode = (n: any): boolean => {
                if (n.nodeType === 3) return !n.textContent.trim()
                if (n.nodeType !== 1) return false
                if (n.querySelector('img, table, video, iframe, hr')) return false
                const text = (n.textContent || '').replace(/\u00a0/g, '').trim()
                return !text
            }
            // 生成内容中与本段标题相同的标题（markdown 返回可能自带标题），去掉避免重复显示
            // 判等兼容物化编号的残留形态：编号与文字间可无空格、可连写多个编号
            // （"2.1法定代表人证明格式"/"2.1 2.1 法定代表人证明格式"），只剥一次会判不等导致重复标题
            const titleTrim = String(titleText || '').trim()
            const stripLeadNums = (s: string) => s.trim().replace(/^(\d+(\.\d+)*[.．、]?\s*)+/, '')
            const plainTitle = stripLeadNums(titleTrim)
            const newNodes = Array.from(tmp.childNodes).filter((n: any) => {
                if (isBlankNode(n)) return false
                if (n.nodeType !== 1) return true
                const t = (n.textContent || '').trim()
                const isSameTitle = !!t && (t === titleTrim || stripLeadNums(t) === plainTitle)
                // 整段由"编号+标题"重复构成的也视为重复标题（智能体把模板里章节标题与节内
                // 居中重复标题粘进同一段，如"2.1 法定代表人证明格式2.1 法定代表人证明格式"）
                const compact = (s: string) => s.replace(/[\s　]+/g, '')
                const segs = plainTitle ? compact(t).split(compact(plainTitle)) : [compact(t)]
                const isRepeatedTitle = segs.length > 2 && segs.every(s => s === '' || /^\d+(\.\d+)*$/.test(s))
                // h 标签重复标题直接去掉；模板抽取内容里的标题常是带样式的 p 块（docx-preview 不生成 h），
                // 与标题同文的短块同样去掉（正文句子不会与标题完全同文）
                if (/^H[1-6]$/.test(n.tagName)) return !isSameTitle && !isRepeatedTitle
                if ((isSameTitle && t.length <= titleTrim.length + 5) || isRepeatedTitle) return false
                return true
            })
            const target = findHeadingByText(doc, titleText)
            if (!target) {
                const h = doc.createElement(headingTag)
                h.textContent = titleText
                const beforeNode = findInsertBeforeNode(doc, titleText)
                if (beforeNode) {
                    beforeNode.parentNode.insertBefore(h, beforeNode)
                    newNodes.forEach(n => beforeNode.parentNode.insertBefore(n, beforeNode))
                } else {
                    doc.body.appendChild(h)
                    newNodes.forEach(n => doc.body.appendChild(n))
                }
                return doc.body.innerHTML
            }
            const level = parseInt(target.tagName.substring(1))
            // 删除该标题下的旧内容（到同级或更高级标题为止）
            let stopNode: Element | null = null
            let next = target.nextElementSibling
            const toRemove: Element[] = []
            while (next) {
                if (/^H[1-6]$/.test(next.tagName) && parseInt(next.tagName.substring(1)) <= level) {
                    stopNode = next
                    break
                }
                toRemove.push(next)
                next = next.nextElementSibling
            }
            toRemove.forEach(n => n.remove())
            // 插入新内容
            newNodes.forEach(n => target.parentNode.insertBefore(n, stopNode))
            return doc.body.innerHTML
        }

        // 辅助函数：基于文本内容查找匹配的标题（不限标题级别，替换范围以文章中实际标题级别为准）
        const findMatchingHeadingByText = (articleDoc: Document, heading: Element): Element | null => {
            const headingText = extractTitleText(heading);
            console.log('headingText',headingText);

            // 查找所有级别的标题
            const headings = articleDoc.querySelectorAll('h1, h2, h3, h4, h5, h6');
            // console.log('headings',headings);
            for (let i = 0; i < headings.length; i++) {
                const currentHeadingText = extractTitleText(headings[i]);
                console.log('currentHeadingText',currentHeadingText);
                if (currentHeadingText === headingText) {
                    return headings[i];
                }
            }
            
            return null;
        };

        // 辅助函数：获取两个节点之间的所有节点
        const getNodesBetween = (startNode: Node, endNode: Node | null, doc: Document): Node[] => {
            const nodes: Node[] = [];
            let currentNode = startNode.nextSibling;
            
            while (currentNode && currentNode !== endNode) {
                nodes.push(currentNode.cloneNode(true));
                currentNode = currentNode.nextSibling;
            }
            
            return nodes;
        };

        // 辅助函数：替换标题下的内容
        const replaceHeadingContent = (heading: Element, newContent: Node[], articleDoc: Document) => {
            // 找到下一个同级或更高级别的标题
            let nextNode = heading.nextElementSibling;
            const headingLevel = parseInt(heading.tagName.substring(1));
            
            // 删除旧内容
            // const nodesToRemove: Node[] = [];
            const nodesToRemove: Element[] = [];
            while (nextNode) {
                const isHigherLevelHeading = 
                    nextNode.tagName.match(/^H[1-6]$/i) && 
                    parseInt(nextNode.tagName.substring(1)) <= headingLevel;
                    
                if (isHigherLevelHeading) {
                    break;
                }
                
                nodesToRemove.push(nextNode);
                nextNode = nextNode.nextElementSibling;
            }
            
            // 实际删除节点
            nodesToRemove.forEach(node => node.remove());
            
            // 插入新内容
            const parent = heading.parentNode;
            if (!parent) return;
            
            // 找到插入点的参考节点
            let insertBeforeNode: Node | null = null;
            let sibling = heading.nextSibling;
            while (sibling) {
                if (sibling.nodeType === 1) { // Element node
                    const element = sibling as Element;
                    if (element.tagName.match(/^H[1-6]$/i)) {
                        const siblingLevel = parseInt(element.tagName.substring(1));
                        if (siblingLevel <= headingLevel) {
                            insertBeforeNode = sibling;
                            break;
                        }
                    }
                }
                sibling = sibling.nextSibling;
            }
            
            // 插入新内容
            newContent.forEach(node => {
                parent.insertBefore(node, insertBeforeNode);
            });
        };

        // 辅助函数：将内容添加到文章末尾
        const appendToArticleEnd = (content: Node[], articleDoc: Document) => {
            const body = articleDoc.body;
            content.forEach(node => {
                body.appendChild(node);
            });
        }
        // 辅助函数：在文章中查找匹配的标题
        const findMatchingHeading = (articleDoc: Document, heading: Element): Element | null => {
            const headingText = heading.textContent?.trim();
            const headingLevel = heading.tagName;
            
            if (!headingText) return null;
            
            // 查找相同文本内容和级别的标题
            const headings = articleDoc.querySelectorAll(headingLevel);
            for (let i = 0; i < headings.length; i++) {
                if (headings[i].textContent?.trim() === headingText) {
                    return headings[i];
                }
            }
            
            return null;
        };

        //多节点数据获取成一个string
        const getStrData = (data) => {
                let oneNodeData = data.isArray?data: [data]
                oneNodeData = oneNodeData.map(item => {
                    item.root=true
                    return item
                })
                const oneNode = treeDataToOne(oneNodeData)
                const oneStr = oneNode.join('\n')
                return oneStr
        }

        // 从正文标题推导目录（历史文档保存时 outline 为空的兜底）：h1 为章，h2 为其子章节
        const buildOutlineFromArticle = (article: string) => {
            const parser = new DOMParser()
            const doc = parser.parseFromString(article || '', 'text/html')
            const chapters: any[] = []
            let current: any = null
            doc.body.querySelectorAll('h1, h2').forEach((h, i) => {
                const label = (h.textContent || '').trim()
                if (!label) return
                const node = {
                    children: [],
                    data: { id: `art-h-${i}-${label.slice(0, 10)}`, label, text: label, content: [] },
                }
                if (h.tagName === 'H1') {
                    chapters.push(node)
                    current = node
                } else if (current) {
                    current.children.push(node)
                } else {
                    chapters.push(node)
                }
            })
            return chapters
        }
        // 解析保存的大纲：兼容双重编码字符串、非字符串、节点未按 data 包裹等形态；
        // 统一输出 data 包裹的章节节点（catalog 组件依赖 data.id / data.label）
        const parseSavedOutline = (raw): any[] => {
            let data: any = raw
            for (let i = 0; i < 2 && typeof data === 'string'; i++) {
                try {
                    data = JSON.parse(data)
                } catch (e) {
                    console.warn('大纲解析失败', e)
                    data = null
                    break
                }
            }
            if (!Array.isArray(data) || !data.length) return []
            // 根节点包裹结构：唯一根且 children 是数组，取其 children 作为章节列表（含空数组）
            const list = data.length === 1 && Array.isArray(data[0]?.children) ? data[0].children : data
            const norm = (nodes, prefix): any[] => (nodes || []).map((n, i) => {
                const d = n?.data || {}
                const label = d.label || n?.label || ''
                return {
                    children: norm(n?.children, `${prefix}-${i}`),
                    data: {
                        id: d.id || n?.id || `saved-${prefix}-${i}`,
                        label,
                        text: d.text || label,
                        content: d.content || [],
                    },
                }
            })
            return norm(list, 'ch')
        }
        // 安全写 aiDocForm 缓存：剔除 parseText/parseBlocks 大字段（超 5MB 限额会抛 QuotaExceededError），
        // 历史残留的大字段也一并清掉；写失败仅告警，不阻断业务流程
        const saveAiDocForm = (patch: Record<string, any>) => {
            try {
                const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
                const { parseText, parseBlocks, ...rest } = aiDocForm as any
                sessionStorage.setItem('aiDocForm', JSON.stringify({ ...rest, ...patch }))
            } catch (e) {
                console.warn('aiDocForm 缓存失败', e)
            }
        }
        const getArticleData = (docIdArg?: string) => {
            const docId = docIdArg || String(route.query.docId)
            getArticleDetail(docId).then((res: any) => {
               console.log('getArticleDetail',res);
                state.info.renderScene = 'history'
                state.info.status = 'end'
                state.info.docId = docId
                state.info.title = res.data.title
                // 招标文件文本内容：向导传入的解析全文优先，历史文档从详情 bidContent 回显（供从原文档抽取使用）
                state.info.bidContent = prop.data?.parseText || res.data.bidContent || ''
                // 投标文件模板文件 id：向导传入优先，历史文档从详情 bidTemplateId 回显；有值则预下载渲染模板（不阻塞）
                console.log('[bid-template] 详情返回 bidTemplateId:', res.data.bidTemplateId, '| 向导传入:', prop.data?.bidTemplateFile?.fileId)
                state.info.bidTemplateId = prop.data?.bidTemplateFile?.fileId || res.data.bidTemplateId || ''
                if (state.info.bidTemplateId) loadBidTemplateDoc(String(state.info.bidTemplateId))
                state.article = normalizeArticleFormat(res.data.content || '')
                // 左侧目录：历史文档以自身保存的大纲为准
                // （sessionStorage 的 aiDocForm 可能是空文档/其他文档的残留，不可作为目录来源）
                const outline = parseSavedOutline(res.data.outline)
                console.log('解析后的大纲----', outline)
                state.catalog = outline
                if (outline.length) {
                    state.page.catalog = outline
                    // 同步回 aiDocForm（根节点包裹结构）：生成本段/批量生成的 outline 入参也从这里取
                    saveAiDocForm({ outline: [{ children: outline, data: { id: 'root', label: '' } }] })
                } else {
                    // 文档保存的 outline 为空时的目录取舍：
                    // - 向导第四步（prop.data 带大纲）：保留向导传入的完整目录——
                    //   正文标题推导只含已生成内容的章节，直接覆盖会丢掉未生成的章节（如第4章）；
                    // - 我的文档直接打开（page.catalog 是 aiDocForm 残留，可能是别的文档的）：不可信，
                    //   从正文标题推导兜底
                    const fromWizard = !!(prop.data?.outline?.length && state.page.catalog.length)
                    const catalog = fromWizard ? state.page.catalog : buildOutlineFromArticle(state.article)
                    state.page.catalog = catalog
                    if (catalog.length) {
                        saveAiDocForm({ outline: [{ children: catalog, data: { id: 'root', label: '' } }] })
                    }
                }
                const convertedData = transformTreeData(state.catalog);
                console.log(state.catalog);
                // outline 为空时不做技术标/商务标拆分（splitCatalog 依赖根节点 children，空数组会报错）
                if (convertedData.length) {
                    const { technical, other } = splitCatalog(convertedData); //state.catalog
                    state.businessCatalog = other || []
                    state.technologyCatalog = technical || []
                } else {
                    state.businessCatalog = []
                    state.technologyCatalog = []
                }
            }).catch((err) => {
                // 详情拉取失败时不再静默空白（原先无 catch，页面只剩会话里的目录，像"内容消失"）
                console.error('获取文章详情失败', err)
                // 缓存的 docId 可能已被删除：清掉缓存，下次进入重新创建
                sessionStorage.removeItem(DOC_CACHE_KEY)
                ElMessage.error('文档加载失败，请刷新页面重试')
            })
        }
        const getTemplateData = () => {
            const docContentObj = JSON.parse(sessionStorage.getItem('prevPageDocContent') || '{}')
            state.info.renderScene = 'history'
            state.info.docId = ''
            state.info.title = docContentObj?.title
            state.article = normalizeArticleFormat(docContentObj?.content || '')
            state.catalog = docContentObj?.outline || []
            // const { technical, other } = splitCatalog(state.catalog);
            // state.businessCatalog = other || []
            // state.technologyCatalog = technical || []

            nextTick(() => {
                state.info.status = 'end'
            })
        }
        const judgeCreateDocId = async () => {
            const from = route.query.from
            const docId = route.query.docId

            // 模板来源的文章内容，当初次修改时，需要初始化文章id
            if (from && !docId) {
                const docId = await createArticleId()
                state.info.docId = String(docId)
                
                nextTick(() => {
                    editorRef.value.saveDoc()
                })

                router.push({
                    query: {
                        docId: docId,
                    }
                })
            }
        }
        // 临时入口（编辑器"上传原文档"按钮）：补传招标文件抽取的模板文件 id 写入文档信息，随后由编辑器触发保存
        const onSetBidTemplateId = (fileId: any) => {
            state.info.bidTemplateId = fileId || ''
        }
        const createArticleId = async () => {
            const docContentObj = JSON.parse(sessionStorage.getItem('prevPageDocContent') || '{}')
            const data = {
                title: docContentObj?.title || state.info.title 
            }
            return await createEmptyArticle(data).then(res => {
                return res.data
            })
        }
        const toStopConversation = ()=>{
            const params = {
                configId: state.currentModelData.id,//应用id
                conversationId:state.info.writeId, //会话id
                taskId:state.info.taskId, //任务id
                userId:userId.value, //用户id
            }
            stopConversation(params)
        }
        const stop = ()=>{
             const params = {
                taskId:state.info.taskId, //任务id
                user:state.currentModelData.name || userID
            }
            toStop(params)
        }
        const stopCreateArticle = () => {
            // if (sse) {
            //     sse.close()
            //     sse = null
            // }
            state.info.status = 'end'
            stop()
            // toStopConversation() 
            // stopWrite(state.info.writeId)
        }
        const replaceText = (params) => {
            state.changeArea.serialNumber++
            state.changeArea.replaceText = params.text
            state.changeArea.isFullText = params.isFullText || false
        }
        const insertText = (text) => {
            state.changeArea.serialNumber++
            state.changeArea.insertText = text
        }
        // 素材库/图片库内容插入到编辑器（图片插入到最后鼠标操作区域，无则插入末尾）
        const insertContentToEditor = (content, type) => {
            if (type === 'image') {
                editorRef.value?.insertImageContent(content)
                return
            }
            editorRef.value?.insertGeneratedContent(content)
        }
        const onChooseMenu = (params) => {
            // 触发内容加工时，展开右侧面板
            state.page.optCollapsed = false
            if (params.type === 'aiChat') {
                state.chooseMenuInfo.type = params.type
                state.chooseMenuInfo.textParams = {}
            }
            else if (params.type === 'copy') {
                const text = params.textParams.selectedText
                copyHandler(text)
            }
            // 智能填写：选中正文文案后弹"选择素材"，素材与选中文案一起交由智能体回填选区
            else if (params.type === 'smartFill') {
                const text = (params.textParams.selectedText || '').trim()
                if (!text) {
                    ElMessage.warning('请先选中要回填的文案')
                    return
                }
                materialSelectRef.value?.open(
                    { data: { id: `smartFill_${Date.now()}`, label: text.slice(0, 30) }, __smartFill: true },
                    { smartFill: true }
                )
            }
            else {
                state.chooseMenuInfo.type = params.type
                state.chooseMenuInfo.textParams = params.textParams
            }
        }
        const hideRightMenu = (e) => {
            editorRef.value.hideRightMenu(e)
        }
        const showProgress = () => {
            // state.page.percentage.isShow = true
            // simulateProgress(60000, (progress) => {
            //     if (state.page.percentage.isShow) {
            //         state.page.percentage.progress = progress
            //     }
            // })

            modal({
                title: '提示',
                time: 10000,
                tips: '生成文章中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })
        }
        const successProgress = () => {
            // state.page.percentage.progress = 100

            // setTimeout(() => {
            //     state.page.percentage.isShow = false
            // }, 1000)
            
            // setTimeout(() => {
            //     state.page.percentage.progress = 0
            // }, 2000)

            setTimeout(() => {
                destroyAllModals()
            }, 1000)
        }
        const hideProgress = () => {
            // state.page.percentage.isShow = false

            // setTimeout(() => {
            //     state.page.percentage.progress = 0
            // }, 1000)

            destroyAllModals()
        }
        const alertReloadMsg = () => {
            ElMessageBox.confirm('生成文章异常，是否重新生成文章？', '提示',
                {
                    confirmButtonText: '确认',
                    cancelButtonText: '取消',
                    type: 'warning',
                }
            ).then(() => {
                streamArticle()
            }).catch(() => {
                
            })

        }
        
        // 校对完成内容设置
        EventBus.on('editor/check/save', (content: string) => {
            state.article = content
        })
        const getDefaultConfig = async() =>{
             // 获取dify 应用基本信息（标书智写应用）
            await writeAgentInfo().then(res=>{
                state.currentModelData = res.data
            }).catch(err => {
                console.warn('获取标书智写应用信息失败，user 使用兜底值', err)
            })
            // await configPageQuery({pageNo:1,pageSize:20}).then((res:any)=>{
            //     let configData = res?.records?.find(item=>item.appName === '罗')
            //     state.currentModelData = {
            //     ...configData,
            //     }
            // })
        }
        const initSmartScroll = () => {
          setTimeout(() => {
                const iframe = document.querySelector('#tinyEditor_ifr') as HTMLIFrameElement
                if (!iframe || !iframe.contentWindow || !iframe.contentDocument) {
                    console.warn('iframe not ready')
                    return
                }

                const iframeDoc = iframe.contentDocument
                // 滚动容器为文档根元素（页面样式下 body 为居中的 Word 页面，滚动在 html 上）
                const scrollableContainer = (iframeDoc.scrollingElement || iframeDoc.documentElement || iframeDoc.body) as HTMLElement

                if (!scrollableContainer) {
                    console.warn('scrollable container not found')
                    return
                }

                smartScroll = createSmartScroll({
                    container: scrollableContainer
                })
            }, 1000)
        }
        const onBeforeUnload = (event) => {
            event.preventDefault();
            event.returnValue = "";
        }
        // 将大纲数据分离为技术标和商务标
        const splitCatalog = (data)=>{
            // 深拷贝原始数据
            const clonedData = JSON.parse(JSON.stringify(data));
            // 定位到封面与目录的 children 数组
            const coverChildren = clonedData[0].children  //[0] .children;
            // console.log('coverChildren',coverChildren);
            // 查找技术部分的索引
            const techIndex = coverChildren.findIndex(
                (item) => (item.label.indexOf('技术部分')!== -1 || item.label.indexOf('技术方案')!== -1) //=== "技术部分" 
            );
            if (techIndex === -1) {
                // 未找到技术部分时返回完整数据作为其他部分
                return {
                technical: [],
                other: clonedData
                };
            }
            // console.log('techIndex',techIndex);
            // 提取技术部分（保持树形结构）
            const technicalSection = [coverChildren[techIndex]];
            // 创建其他部分的副本（移除技术部分）
            const otherData = JSON.parse(JSON.stringify(clonedData));
            otherData[0].children.splice(techIndex, 1); //[0].children
            
            return {
                technical: technicalSection,
                other: otherData
            };
        }
        // 分离出技术与上午部分
        const separateData=(originalData) =>{
         const technicalSection = originalData.children.find(item => item.label === '技术部分');
            const businessSections = originalData.children.filter(item => item.label !== '技术部分');

            return {
                technical: {
                    ...technicalSection,
                    children: technicalSection?.children || []
                },
                other: {
                    id: 'business-section',
                    label: '商务部分',
                    children: businessSections.map(section => ({...section}))
                }
            };
            
        }
        // 补齐章节序号：大纲数据来源不一（第1步 markdown / 第3步 JSON / 手动新增），统一在进入第四步时补编号
        // 章补"第X章"，子章节按父级编号递归补"X.Y[.Z...]"（支持最深 4 级），已带编号的不重复补
        const chapterNums = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']
        const addOutlineNums = (chapters) => {
            const numberChildren = (nodes, prefix) => {
                (nodes || []).forEach((sec, si) => {
                    if (!sec) return
                    if (!sec.data) sec.data = { id: sec.id || `sec-${prefix}-${si}`, label: sec.label || '', text: sec.label || '' }
                    const secLabel = sec.data.label || ''
                    if (secLabel && !/^\d+(\.\d+)+/.test(secLabel)) {
                        const numberedSec = `${prefix}.${si + 1} ${secLabel}`
                        sec.data.label = numberedSec
                        sec.data.text = numberedSec
                    }
                    const num = (sec.data.label || '').match(/^(\d+(\.\d+)+)/)
                    numberChildren(sec.children, num ? num[1] : `${prefix}.${si + 1}`)
                })
            }
            ;(chapters || []).forEach((ch, ci) => {
                if (!ch) return
                // 兼容平铺结构（label 直接在节点上）
                if (!ch.data) ch.data = { id: ch.id || `ch-${ci}`, label: ch.label || '', text: ch.label || '' }
                const label = ch.data.label || ''
                if (label && !/^第.+(章|部分)/.test(label)) {
                    const numbered = `第${chapterNums[ci] || ci + 1}章 ${label}`
                    ch.data.label = numbered
                    ch.data.text = numbered
                }
                numberChildren(ch.children, String(ci + 1))
            })
            return chapters
        }
        // 上/下移后按位置强制重排编号：章改"第N章"，子节点改"N.K[.M]"，仅替换编号前缀，保留标题正文
        const renumberOutline = (chapters) => {
            const stripChapter = (label = '') => String(label).replace(/^第[一二三四五六七八九十\d]+(?:章|部分)\s*/, '')
            const stripNum = (label = '') => String(label).replace(/^\d+(\.\d+)*\s*/, '')
            const renumChildren = (nodes, prefix) => {
                (nodes || []).forEach((sec, si) => {
                    if (!sec?.data) return
                    const no = `${prefix}.${si + 1}`
                    sec.data.label = `${no} ${stripNum(sec.data.label || '')}`
                    sec.data.text = sec.data.label
                    renumChildren(sec.children, no)
                })
            }
            ;(chapters || []).forEach((ch, ci) => {
                if (!ch?.data) return
                ch.data.label = `第${ci + 1}章 ${stripChapter(ch.data.label || '')}`
                ch.data.text = ch.data.label
                renumChildren(ch.children, String(ci + 1))
            })
            return chapters
        }
        // 初始化目录：优先取向导第三步直接传入的大纲（v-model:data），其次读 sessionStorage
        const initCatalog = () => {
            const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
            const outline = (prop.data?.outline?.length ? prop.data.outline : aiDocForm?.outline) || []
            const root = outline[0]
            if (root?.children?.length) {
                // 补齐编号后写回，后续段落生成的 outline/title 入参也带编号
                addOutlineNums(root.children)
                // 只回写大纲：prop.data 含 parseText/parseBlocks（解析全文+结构化块，体积超 5MB），
                // 整体写入 sessionStorage 会抛 QuotaExceededError，导致下面的目录赋值不执行、目录不显示
                saveAiDocForm({ outline })
            }
            state.page.catalog = root?.children || []
        }
        // 文章基准内容：以编辑器 TinyMCE 实例的实时内容为准（用户在编辑器里的手动修改/删除不会同步回 state.article；
        // 仅编辑器未就绪时才回退 state.article，避免拿陈旧内容合并导致已删除内容被恢复）
        const getCurrentArticle = () => {
            const live = editorRef.value?.getLiveContent?.()
            if (typeof live === 'string') return live
            return state.article || ''
        }
        // 定位节点在大纲中的祖先链（[章, ..., 当前节点]），用于多级子章节的标题层级与祖先标题补全
        const findNodePath = (nodes, id, path: any[] = []): any[] | null => {
            for (const n of nodes || []) {
                const p = [...path, n]
                if (n?.data?.id === id) return p
                const found = findNodePath(n?.children, id, p)
                if (found) return found
            }
            return null
        }
        // 目录：生成本段 / 批量生成 —— 先弹窗选择知识库文件（可不选直接生成）
        const onCatalogGenerate = (node) => {
            if (isDebugPreview) {
                ElMessage.info('预览模式，未连接后端，无法生成')
                return
            }
            if (state.page.genKey) return
            knowledgeSelectRef.value?.open(node)
        }
        // 目录变更（新增子章节/修改标题）后落盘缓存：目录节点为 form.outline 的引用，对象本身已同步，这里写 sessionStorage
        const persistOutlineCache = () => {
            const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
            const outline = (prop.data?.outline?.length ? prop.data.outline : aiDocForm?.outline) || []
            if (outline.length) {
                saveAiDocForm({ outline })
            }
        }
        // 目录右键菜单操作：上移/下移/添加同级/添加子级/删除（"编辑"由目录组件内处理）
        const onNodeAction = (action, node, level) => {
            const path = findNodePath(state.page.catalog, node.data.id) || [node]
            const parentNode = path.length > 1 ? path[path.length - 2] : null
            const siblings = parentNode ? (parentNode.children || []) : state.page.catalog
            const idx = siblings.findIndex(n => n?.data?.id === node.data.id)
            if (action === '上移' || action === '下移') {
                const target = action === '上移' ? idx - 1 : idx + 1
                if (target < 0 || target >= siblings.length) return
                ;[siblings[idx], siblings[target]] = [siblings[target], siblings[idx]]
                // 编号随位置重排（含各级子节点）；正文按目录顺序整体重排并同步标题编号
                renumberOutline(state.page.catalog)
                let article = getCurrentArticle()
                article = reorderArticleByCatalog(article)
                article = syncArticleHeadings(article)
                state.article = article
                persistOutlineCache()
            } else if (action === '删除') {
                ElMessageBox.confirm(`确定删除“${node.data.label}”及其全部子章节吗？`, '提示', { type: 'warning' }).then(() => {
                    siblings.splice(idx, 1)
                    persistOutlineCache()
                }).catch(() => {})
            } else if (action === '插入当前标题到文档') {
                const label = String(node.data.label || '').trim()
                if (!label) return
                const article = getCurrentArticle()
                const doc = new DOMParser().parseFromString(article || '', 'text/html')
                if (findHeadingByText(doc, label)) {
                    ElMessage.info('文档中已存在该标题')
                    return
                }
                // 按大纲顺序插入到对应章节位置（找不到后置章节则追加到文末）
                state.article = ensureHeading(article, label, level)
                ElMessage.success('已插入到文档对应位置')
            } else if (action === '添加同级' || action === '添加子级') {
                if (action === '添加子级' && level >= 4) {
                    ElMessage.info('最多支持添加4级子章节')
                    return
                }
                state.page.addDialog = { show: true, target: node, isSibling: action === '添加同级', name: '' }
            }
        }
        // 添加同级/子级章节弹窗确认：名称由用户输入，编号按插入位置自动生成
        const confirmAddSection = () => {
            const { target, isSibling } = state.page.addDialog
            const name = String(state.page.addDialog.name || '').trim()
            if (!name) {
                ElMessage.warning('请输入章节名称')
                return
            }
            const newNode = {
                children: [],
                data: {
                    id: `chapter-${new Date().getTime()}-${Math.floor(Math.random() * 1000000)}`,
                    label: name,
                    text: name,
                    content: [],
                },
            }
            if (isSibling) {
                // 追加到同级末尾，编号按位置自增，避免与既有编号重复
                const path = findNodePath(state.page.catalog, target.data.id) || [target]
                const parentNode = path.length > 1 ? path[path.length - 2] : null
                const siblings = parentNode ? (parentNode.children = parentNode.children || []) : state.page.catalog
                siblings.push(newNode)
            } else {
                target.children = target.children || []
                target.children.push(newNode)
            }
            addOutlineNums(state.page.catalog) // 编号按插入位置自增补齐
            persistOutlineCache()
            state.page.addDialog.show = false
        }
        // 目录：修改章节标题（保留用户输入原样，不重新编号）
        const onCatalogRename = (node, title) => {
            node.data.label = title
            node.data.text = title
            persistOutlineCache()
        }
        // 单个最次级节点的生成（标书智写应用，走工作流）：知识库检索 → 工作流调用 → 按节点层级替换正文，返回是否成功。
        // nodeIds 为勾选的知识库节点id，空数组表示不选知识库；length 为单段字数区间（如 "1000-5000"），空字符串表示不限制。
        // manageGenKey=false（批量流程内）时不在此处操作"生成中"锁，也不逐条弹提示，由批量流程统一管理
        const runSectionGenerate = async (node, nodeIds: any[] = [], length = '', manageGenKey = true): Promise<boolean> => {
            const label = node?.data?.label || ''
            if (!label) return false
            if (manageGenKey) state.page.genKey = node.data.id
            const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
            // 左侧大纲转 markdown 文本
            const outlineStr = treeDataToString(tileData(aiDocForm?.outline))
            const title = label // 需要生成的段落
            // 节点层级（章=1，子章节最深 4）→ 正文标题标签 h1~h4
            const nodePath = findNodePath(state.page.catalog, node.data.id) || [node]
            const headingTag = `h${Math.min(nodePath.length, 6)}`
            // 选择了知识库文件：按选定节点id与待生成标题检索，检索结果 data 转 JSON 字符串传入 knowledge
            let knowledge = 'null' // 不选知识库时与 Dify 测试面板一致，传字符串 null
            if (nodeIds.length) {
                try {
                    const res: any = await knowledgeRetrieve({ nodeIds, query: title, topK: 5 })
                    knowledge = JSON.stringify(res?.data ?? {})
                } catch (e) {
                    if (manageGenKey) {
                        state.page.genKey = ''
                        ElMessage.warning('知识库检索失败，请稍后重试')
                    }
                    return false
                }
            }
            const reqBody = {
                inputs: {
                    tender: prop.data?.parseText || aiDocForm?.parseText || state.info.bidContent || aiDocForm?.extract || '', // 招标文件解析内容（MinerU 全文），兜底关键信息提取结果
                    outline: outlineStr, // 左侧大纲
                    title, // 需要生成的段落
                    knowledge, // 知识库检索结果 JSON 字符串；不选知识库时传字符串 null
                    length: length || '', // 单段字数区间（如 "1000-5000"），空字符串表示不限制
                },
                user: state.currentModelData.name || userID,
                response_mode: 'streaming',
            }
            console.log('标书生成请求----', JSON.parse(JSON.stringify(reqBody)))
            return new Promise<boolean>((resolve) => {
                let settled = false
                let watchdog: any = null
                const done = (ok: boolean, msg = '') => {
                    if (settled) return
                    settled = true
                    if (watchdog) clearTimeout(watchdog)
                    if (manageGenKey) {
                        state.page.genKey = ''
                        if (msg) ElMessage.warning(msg)
                    }
                    resolve(ok)
                }
                // 兜底：超过 5 分钟仍未结束则自动解除“生成中”，避免永久卡住
                watchdog = setTimeout(() => done(false, '生成超时，请重试'), 300000)
                chatMessages({
                    onStart: async () => {},
                    onPending: async () => {},
                    onEnd: (res) => {
                        console.log('标书生成返回----', res)
                        const outputs = res?.data?.outputs || {}
                        const answer = outputs.answer ?? outputs.text ?? outputs.out
                        if (res?.data?.status === 'succeeded' && answer) {
                            // 返回内容兼容 markdown 与 html：含块级 HTML 标签直接使用（保持原样），否则按 markdown 渲染
                            const answerText = String(answer)
                            const isHtmlAnswer = /<(p|h[1-6]|table|thead|tbody|tr|td|div|ul|ol|li|section|article|br|img)(\s|>|\/)/i.test(answerText)
                            const contentHtml = cleanGeneratedHtml(isHtmlAnswer
                                ? answerText.replace(/\\n/g, '\n') // 字面 \n 统一转为真实换行，避免被当作文字展示
                                : indentGeneratedParagraphs(mdRender.render(preprocessGenerateMarkdown(answerText))))
                            let article = getCurrentArticle()
                            // 补全祖先标题（章 → 各级父章节），保证嵌套段落有挂载点
                            nodePath.slice(0, -1).forEach((p, pi) => {
                                article = ensureHeading(article, p?.data?.label || '', pi + 1)
                            })
                            // 生成数据上方补充本段标题，按节点层级替换内容
                            article = replaceSectionContent(article, label, contentHtml, headingTag)
                            state.article = article
                            done(true)
                        } else {
                            done(false, res?.data?.status !== 'stopped' ? (res?.data?.error || '生成失败，请稍后重试') : '')
                        }
                    },
                    onError: (err) => {
                        console.error('标书生成失败----', err)
                        done(false, err?.body ? `生成失败：${err.body}` : '网络繁忙，请稍后重试')
                    },
                    onClose: () => done(false, ''),
                    config: {
                        header: DifyWriteApiKey,
                        url: 'v1/workflows/run',
                        method: 'post',
                        body: reqBody
                    }
                })
            })
        }
        // 知识库选择后执行生成；节点有子级时（批量生成）一律往下拆解，遍历最次级（叶子）节点逐个送智能体生成
        const doCatalogGenerate = async (node, nodeIds: any[] = [], length = '') => {
            if (state.page.genKey) return
            if (!(node?.children || []).filter(c => c?.data?.label).length) {
                // 生成本段：叶子节点直接生成
                await runSectionGenerate(node, nodeIds, length)
                return
            }
            // 向下拆解到最次级节点（中间层级不生成，只保留标题挂载点）
            const collectLeaves = (n): any[] => {
                const children = (n?.children || []).filter(c => c?.data?.label)
                if (!children.length) return n?.data?.label ? [n] : []
                return children.flatMap(collectLeaves)
            }
            const leaves = collectLeaves(node)
            if (!leaves.length) return
            state.page.genKey = node.data.id // 批量期间锁定，"生成中"状态挂在批量根节点上
            // 先清理本批次覆盖到的既有章节内容（含中间层级），避免旧的零散内容与新内容重复
            const collectAll = (n): any[] => [n, ...(n?.children || []).flatMap(collectAll)]
            let article = getCurrentArticle()
            collectAll(node).forEach((n) => {
                const t = n?.data?.label || ''
                if (t) article = removeSectionByTitle(article, t)
            })
            state.article = article
            let failed = 0
            for (const leaf of leaves) {
                const ok = await runSectionGenerate(leaf, nodeIds, length, false)
                if (!ok) failed++
            }
            state.page.genKey = ''
            if (failed) ElMessage.warning(`批量生成完成：${leaves.length - failed} 个成功，${failed} 个失败`)
            else ElMessage.success(`批量生成完成，共生成 ${leaves.length} 个段落`)
        }
        // 目录：点击标题，右侧编辑器联动滚动到对应章节区域
        const onCatalogLocate = (node) => {
            const found = editorRef.value?.scrollToHeading?.(node?.data?.label || '')
            if (found === false) ElMessage.info('该章节暂无正文内容，请先生成')
        }
        // 目录：从原文档抽取 —— 先弹窗选择商务素材
        const onCatalogExtract = (node) => {
            if (isDebugPreview) {
                ElMessage.info('预览模式，未连接后端，无法抽取')
                return
            }
            if (state.page.genKey) return
            materialSelectRef.value?.open(node)
        }
        // 基于 MinerU content_list 结构化块的公共工具
        const blockTextOf = (b: any): string => String(b?.text ?? b?.title ?? '').trim()
        const isTitleBlock = (b: any): boolean => b?.type === 'title' || typeof b?.text_level === 'number'
        const levelOfBlock = (b: any): number => Math.min(Math.max(b?.text_level || 1, 1), 6)
        // 目录一级章纯标题集合：原文档的章标题可能无编号（如"封面"）或未被 MinerU 识别为标题块，
        // 与一级章同名的短行视为章节标题/边界。只取一级章：下级小节标题不入集，
        // 避免整章抽取时被自身小节标题截断
        const getChapterPlainTitles = (): Set<string> => {
            const set = new Set<string>()
            ;(state.page.catalog || []).forEach(n => {
                const p = plainTitle(n?.data?.label || '')
                if (p) set.add(p)
            })
            return set
        }
        // 与目录一级章同名的短行判定（无编号章标题，如"企业经营情况声明"）：
        // 长句/标点结尾的是正文，不算；目录与原文写法略差异时按宽松判等
        // （如目录"法人代表证明书" 也能命中原文边界"法定代表人证明书"）
        const looksLikeCatalogTitle = (t: string, chapterTitles: Set<string>): boolean => {
            const s = String(t || '').replace(/[#*]/g, '').trim()
            if (!s || s.length > 40) return false
            if (/[。，；：,;.…:]$/.test(s)) return false
            const p = plainTitle(s)
            if (!p) return false
            if (chapterTitles.has(p)) return true
            for (const ct of chapterTitles) {
                if (isTitleLike(p, ct)) return true
            }
            return false
        }
        // 章节标题候选块：文本互相包含/宽松判等匹配，从后往前（真实模板位于文末格式章节）
        // [from, to)：搜索范围（祖先链缩窄时只在父章节范围内找候选）
        const findSectionTitleMatches = (blocks: any[], plain: string, from = 0, to = blocks.length): number[] => {
            const matches: number[] = []
            // 目录条目（标题后跟点号/省略号+页码，如 "2.法定代表人证明或公司授权书…45"）：跳过，
            // 多标题文档（目录页+正文双套章节）中避免祖先链缩窄/目标匹配命中目录区
            const isTocText = (t: string) => /[.·…‥]{2,}\s*\d{1,4}\s*$/.test(t) || /(\.\s*){2,}\d{1,4}\s*$/.test(t)
            blocks.forEach((b, i) => {
                if (i < from || i >= to) return
                if (!isTitleBlock(b)) return
                const t = blockTextOf(b).replace(/[#*]/g, '')
                if (!t || Math.abs(t.length - plain.length) > 20) return
                if (isTocText(t)) return
                if (!(t.includes(plain) || plain.includes(t) || isTitleLike(t, plain))) return
                // 短行仅允许与目标同名/近似（如"封面"），避免噪声
                if (t.length < 4 && !isTitleLike(t, plain)) return
                matches.push(i)
            })
            // 兜底：MinerU 未把章节标题识别为标题块时（如居中大标题"封面"被识别为正文块），
            // 允许与目标标题同名/近似的非标题块作为起点
            if (!matches.length) {
                blocks.forEach((b, i) => {
                    if (i < from || i >= to) return
                    if (isTitleBlock(b)) return
                    const t = blockTextOf(b).replace(/[#*]/g, '')
                    if (!t || t.length > 40) return
                    if (isTocText(t)) return
                    if (isTitleLike(t, plain)) matches.push(i)
                })
            }
            // 诊断日志：标题候选数与各候选块内容，匹配错起始位置（如居中重复标题）时可见
            console.log('[extract] 结构化块标题匹配:', `"${plain}"`, '候选:', matches.length,
                matches.map(i => `#${i}:"${blockTextOf(blocks[i]).slice(0, 30)}"(lv${levelOfBlock(blocks[i])})`))
            return matches
        }
        // 章节在结构化块中的范围 [start, end)：同级或更高级标题为边界；
        // 冒号结尾的"标题"多为表单填写项标签（如"供应商名称（盖章）："），MinerU 常因加粗误判为标题块，
        // 不作为边界，避免底部签署区被整体截断。
        // 同名候选（如"响应文件组成"清单 vs 文末格式模板"1、响应函"）可能有多处命中：
        // 优先取匹配度高的候选（完全相等 > 互相包含 > 宽松判等），同分从后往前（真实模板在文末）；
        // 允许候选标题下无内容（如"如有格式自拟"的空模板节），不再以正文长度作入选门槛
        const findSectionBlockRange = (blocks: any[], plain: string, from = 0, to = blocks.length): { start: number, end: number } | null => {
            // 去编号/空白后的标题文本：用于识别"1、响应函"后的居中重复标题"响 应 函"（MinerU 常把表单内居中大标题识别为同级标题），
            // 同名重复标题是章节内的装饰性标题，不是边界
            const stripTitleNo = (s: string) => String(s || '')
                .replace(/[#*\s　]/g, '')
                .replace(/^第[一二三四五六七八九十\d]+[章部分]/, '')
                .replace(/^[（(][一二三四五六七八九十]+[）)]/, '') // （一）（二）式章节编号
                .replace(/^[A-Za-z]\d+(\.\d+)*[、.．]/, '') // A4、资格证明文件 式字母+数字编号
                .replace(/^\d+(\.\d+)*[、.．]/, '')
            // 章级编号短行（第X章/部分、（一）式、A4 式字母+数字编号）：MinerU 可能漏识别为标题块或层级判错，
            // 但它们一定是同级章节边界——不截断会把后续章节内容整体抽进来。
            // 长句/标点结尾/冒号结尾的是正文条款或表单填写项，不算边界
            const looksLikeChapterHead = (t: string): boolean => {
                const s = String(t || '').replace(/[#*]/g, '').trim()
                if (!s || s.length > 30) return false
                if (/[。，；：,;.…:]$/.test(s)) return false
                return /^第[一二三四五六七八九十\d]+[章部分]/.test(s)
                    || /^[（(][一二三四五六七八九十]+[）)]/.test(s)
                    || /^[A-Za-z]\d+[、.．\s]/.test(s)
            }
            // 候选匹配度评分：去编号/空白/前导分隔符后完全相等=3 > 互相包含=2 > 宽松判等=1；
            // 按 匹配度降序 → 位置从后往前 排序
            const norm = (s: string) => stripTitleNo(s).replace(/^[、.．:：\s]+/, '')
            const plainNorm = norm(plain)
            const scoreOf = (i: number): number => {
                const t = blockTextOf(blocks[i]).replace(/[#*]/g, '')
                if (norm(t) && norm(t) === plainNorm) return 3
                if (t.includes(plain) || plain.includes(t)) return 2
                return 1
            }
            const ordered = findSectionTitleMatches(blocks, plain, from, to)
                .map(i => ({ i, s: scoreOf(i) }))
                .sort((a, b) => b.s - a.s || b.i - a.i)
            let first: { start: number, end: number } | null = null
            let firstBounded: { start: number, end: number } | null = null
            for (const { i: start } of ordered) {
                const lv = levelOfBlock(blocks[start])
                const startNorm = stripTitleNo(blockTextOf(blocks[start]))
                // 起始标题的多级点编号深度（"2.1"=2），用于识别 MinerU 漏标的同级编号小节边界
                const startNumDepth = (blockTextOf(blocks[start]).match(/^\s*(\d+(?:\.\d+)+)\s+\S/)?.[1].match(/\d+/g) || []).length
                let end = to
                let total = 0
                let bounded = false
                for (let j = start + 1; j < to; j++) {
                    const b = blocks[j]
                    // 章级编号短行（第X章 / A4、式）：无论 MinerU 是否识别为标题块，都是同级章节边界
                    // （同名重复标题除外，如"1、响应函"后的居中重复标题"响 应 函"）
                    if (looksLikeChapterHead(blockTextOf(b))) {
                        // 同名重复标题跳过用包含判定：居中大标题常是节标题的简略版
                    // （节"法定代表人证明格式"内的居中标题"法定代表人证明"），完全相等会漏判导致正文截断
                    const bNormT = stripTitleNo(blockTextOf(b))
                    if (bNormT && startNorm && (bNormT === startNorm || startNorm.includes(bNormT))) continue
                        console.log('[extract] 结构化块截取终止于章级编号行:', `"${blockTextOf(b)}"`,
                            '（起始标题:', `"${blockTextOf(blocks[start])}"`, `level=${lv}）`)
                        end = j
                        bounded = true
                        break
                    }
                    // 多级点编号短行（"2.2 公司授权书格式" 式小节标题）：MinerU 漏识别为标题块时兜底，
                    // 不截断会把下一小节内容整体抽进来（补充来源越界，如 2.2 的内容补进 2.1）。
                    // 要求编号后带空白（"1.2倍" 这类正文数字不算）；长句/标点结尾的是正文条款，不算
                    if (startNumDepth) {
                        const bt = blockTextOf(b).replace(/[#*]/g, '').trim()
                        const dm = bt.match(/^(\d+(?:\.\d+)+)\s+\S/)
                        if (dm && bt.length <= 30 && !/[。，；：,;.…:]$/.test(bt)
                            && (dm[1].match(/\d+/g) || []).length <= startNumDepth) {
                            const bNormT = stripTitleNo(bt)
                            if (!(bNormT && startNorm && (bNormT === startNorm || startNorm.includes(bNormT)))) {
                                console.log('[extract] 结构化块截取终止于编号小节行:', `"${bt}"`,
                                    '（起始标题:', `"${blockTextOf(blocks[start])}"`, `level=${lv}）`)
                                end = j
                                bounded = true
                                break
                            }
                        }
                    }
                    // 与目录一级章同名的无编号短行（如"企业经营情况声明"）：同为章节边界
                    // （原文档章标题无编号、MinerU 未识别为标题块时兜底）
                    if (looksLikeCatalogTitle(blockTextOf(b), getChapterPlainTitles())) {
                        // 同名重复标题跳过用包含判定：居中大标题常是节标题的简略版
                    // （节"法定代表人证明格式"内的居中标题"法定代表人证明"），完全相等会漏判导致正文截断
                    const bNormT = stripTitleNo(blockTextOf(b))
                    if (bNormT && startNorm && (bNormT === startNorm || startNorm.includes(bNormT))) continue
                        console.log('[extract] 结构化块截取终止于目录同名行:', `"${blockTextOf(b)}"`,
                            '（起始标题:', `"${blockTextOf(blocks[start])}"`, `level=${lv}）`)
                        end = j
                        bounded = true
                        break
                    }
                    // 含冒号的无编号"标题块"多为称呼行/表单行（MinerU 常把加粗短行误判为标题，
                    // 如"致：广州航运交易有限公司/..."——冒号在中间、结尾无冒号，仅排除结尾冒号会漏）；
                    // 带"第X章"编号的真实标题含冒号时走 looksLikeChapterHead 分支，不受此排除影响
                    if (isTitleBlock(b) && levelOfBlock(b) <= lv && !/[:：]/.test(blockTextOf(b))) {
                        // 与起始标题同名的居中重复标题（如"响 应 函"）不是章节边界，跳过继续截
                        // 同名重复标题跳过用包含判定：居中大标题常是节标题的简略版
                    // （节"法定代表人证明格式"内的居中标题"法定代表人证明"），完全相等会漏判导致正文截断
                    const bNormT = stripTitleNo(blockTextOf(b))
                    if (bNormT && startNorm && (bNormT === startNorm || startNorm.includes(bNormT))) continue
                        // 诊断日志：章节被误识别为标题的块提前截断时可见
                        console.log('[extract] 结构化块截取终止于标题块:', `"${blockTextOf(b)}"`, `level=${levelOfBlock(b)}`,
                            '（起始标题:', `"${blockTextOf(blocks[start])}"`, `level=${lv}）`)
                        end = j
                        bounded = true
                        break
                    }
                    total += blockTextOf(b).length
                    if (total > 20000) { end = j; bounded = true; break }
                }
                const range = { start, end }
                if (!first) first = range
                // 第一个有边界的候选直接命中（允许空章节）；都无边界时退回首个候选保底
                if (bounded) { firstBounded = range; break }
            }
            return firstBounded || first
        }
        // 同名小节在不同章下串号（如"资格证明"与"格式"章节下都有"法定代表人授权委托书"）：
        // 按目录祖先链（章→节，只用标题文本匹配，不依赖章节编号）逐级缩窄搜索范围，
        // 目标小节只在父章节范围内查找；任一祖先未命中或缩窄后找不到目标时回退全局匹配保底
        const findScopedSectionBlockRange = (blocks: any[], plain: string, ancestors: string[] = []): { start: number, end: number } | null => {
            let from = 0, to = blocks.length
            for (const ap of ancestors) {
                if (!ap) continue
                const r = findSectionBlockRange(blocks, ap, from, to)
                if (!r) {
                    console.log('[extract] 结构化块祖先章节未命中，保持当前范围:', ap)
                    continue
                }
                from = r.start + 1
                to = r.end
            }
            const scoped = findSectionBlockRange(blocks, plain, from, to)
            if (scoped) return scoped
            if (from > 0 || to < blocks.length) {
                console.log('[extract] 结构化块祖先范围内未命中，回退全局匹配:', plain)
                return findSectionBlockRange(blocks, plain, 0, blocks.length)
            }
            return null
        }
        // 基于 MinerU content_list 结构化块的章节抽取：标题层级准确（text_level），
        // 页眉页脚/页码已被 MinerU 分离，表格保留 HTML 结构，天然覆盖完整的一页或多页
        const extractSectionFromBlocks = (blocks: any[], plain: string, ancestors: string[] = []): string => {
            const escHtml = (s: string) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            const range = findScopedSectionBlockRange(blocks, plain, ancestors)
            if (!range) return ''
            const lv = levelOfBlock(blocks[range.start])
            const parts: string[] = [`<h${lv}>${escHtml(blockTextOf(blocks[range.start]))}</h${lv}>`]
            let total = parts[0].length
            for (let j = range.start + 1; j < range.end && total <= 20000; j++) {
                const b = blocks[j]
                if (b?.type === 'table' && b?.table_body) {
                    parts.push(String(b.table_body)) // 表格保留 MinerU 输出的 HTML 结构
                    total += String(b.table_body).length
                } else if (b?.type === 'image') {
                    // 图片不送给智能体，但保留占位标记——模板页中的图形区域（如身份证复印件框）常在 MinerU 里是 image 块，
                    // 直接丢弃会导致该块位置信息整体丢失，智能体不知道这里本来有内容
                    parts.push('<p>[图片区域]</p>')
                    total += 10
                } else if (b?.type === 'image_caption' || b?.type === 'table_caption') {
                    // 图片/表格题注是有效文本（图形区域里的文字常被 MinerU 识别为题注），保留
                    const t = blockTextOf(b)
                    if (t) {
                        parts.push(`<p>${escHtml(t)}</p>`)
                        total += t.length
                    }
                } else if (b?.type === 'header' || b?.type === 'footer' || b?.type === 'page_number') {
                    continue // 页眉/页脚/页码不送给智能体
                } else {
                    const t = blockTextOf(b)
                    if (!t) continue
                    parts.push(`<p>${escHtml(t)}</p>`)
                    total += t.length
                }
            }
            console.log('[extract] 结构化块抽取:', `"${blockTextOf(blocks[range.start])}"`, '→ 块数:', parts.length, '总长度:', total)
            return parts.join('')
        }
        // 投标文件模板抽取：文档关联了模板文件 id（第1步 extractBidTemplate）时，
        // 从模板 docx（docx-preview 带样式渲染，结构规整无 OCR 噪声）按标题抽取对应章节，送智能填写智能体。
        // 边界除同级/更高级编号标题外，再叠加"与目录一级章同名的短行"判定，
        // 模板章标题无编号或编号样式未被识别时也能在下一章开头截断
        const extractFromBidTemplate = async (label: string): Promise<string> => {
            const fileId = state.info.bidTemplateId
            if (!fileId) return ''
            try {
                const doc = await loadBidTemplateDoc(String(fileId))
                if (!doc) return ''
                const html = extractSectionFromStyledDoc(doc, label,
                    (t: string) => looksLikeCatalogTitle(t, getChapterPlainTitles()))
                if (html) console.log('[extract] 使用投标文件模板抽取:', label, '长度:', html.length)
                else console.log('[extract] 投标文件模板未匹配到章节，回退原抽取路径:', label)
                return html
            } catch (e) {
                console.warn('[extract] 投标文件模板抽取失败，回退原抽取路径:', label, e)
                return ''
            }
        }
        // 按目录标题从原文档（招标文件）匹配对应章节（如资格证明文件、商务/技术偏离表），
        // 抽取章节内容并转为 HTML，作为模板填充智能体的 template 入参。
        // docx 招标文件优先走带样式抽取：按文件 id 重新下载原文，docx-preview 渲染出带字体/字号/缩进的 HTML，
        // 章节边界仍由 MinerU parseBlocks（text_level）决定；PDF 或渲染失败时回退 MinerU 文本路径
        const extractSectionFromOriginal = async (label: string, ancestors: string[] = []): Promise<string> => {
            const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
            const plain = plainTitle(label)
            if (!plain) return ''
            // 祖先链纯标题（章→节）：同名小节防串章的范围缩窄依据，编号不参与匹配
            const ancestorPlains = ancestors.map(a => plainTitle(a)).filter(Boolean)
            const blocks = prop.data?.parseBlocks
            // markdown 全文兜底抽取：按标题行定位章节并截取（保留 MinerU markdown 结构）。
            // 历史文档没有 parseBlocks（结构化块体积超 sessionStorage 限额不落缓存），bidContent 是唯一可用的 MinerU 文本来源
            const extractFromMarkdown = (parseText: string): string => {
                if (!parseText) return ''
                const lines = String(parseText).split('\n')
                const mdLevel = (l: string) => {
                    const m = l.match(/^\s*(#{1,6})\s/)
                    return m ? m[1].length : 0
                }
                // 目录条目（标题后跟点号/省略号+页码，如 "4、法定代表人/负责人授权委托书.. .33"）：跳过，避免抽到目录页
                const isTocLine = (t: string) => /[.·…‥]{2,}\s*\d{1,4}\s*$/.test(t) || /(\.\s*){2,}\d{1,4}\s*$/.test(t)
                // 编号行的层级：第X章=1 < 中文序号（一、）=2 < 阿拉伯数字条目（4、）=3 < 多级编号（1.1=4，越深越大）；非编号行=0
                // A4、资格证明文件 式字母+数字编号视为章级（=1）；A4.1 多级字母编号与数字多级编号同规则
                const patternRank = (t: string): number => {
                    if (/^第[一二三四五六七八九十\d]+[章部分]/.test(t)) return 1
                    if (/^[（(][一二三四五六七八九十]+[）)]/.test(t)) return 1 // （一）式章节编号
                    if (/^[A-Za-z]\d+[、.．\s]/.test(t)) return 1
                    if (/^[一二三四五六七八九十]+、/.test(t)) return 2
                    if (/^\d+、/.test(t)) return 3
                    const am = t.match(/^[A-Za-z]\d+(\.\d+)+/)
                    if (am) return 3 + am[0].split('.').length
                    const dm = t.match(/^\d+(\.\d+)+/)
                    if (dm) return 3 + dm[0].split('.').length
                    return 0
                }
                // 页码/页脚行（原文件分页残留）："- 33 -"、"·33·"、纯数字行、"第 33 页 共 50 页"
                const isPageNoLine = (l: string): boolean => {
                    const t = l.trim()
                    if (!t) return false
                    return /^[-–—·•\s]*\d{1,4}[-–—·•\s]*$/.test(t) || /^第\s*\d{1,4}\s*页/.test(t)
                }
                // 行归一化：去 #*/空白/章级前缀/条目编号，用于识别同名重复标题（如"1、响应函"后的居中标题"## 响 应 函"）
                const normLineKey = (s: string) => String(s || '')
                    .replace(/[#*\s　]/g, '')
                    .replace(/^第[一二三四五六七八九十\d]+[章部分]/, '')
                    .replace(/^[（(][一二三四五六七八九十]+[）)]/, '') // （一）（二）式章节编号
                    .replace(/^[A-Za-z]\d+(\.\d+)*[、.．]/, '') // A4、资格证明文件 式字母+数字编号
                    .replace(/^\d+(\.\d+)*[、.．]/, '')
                // 截取 start 行到下一个同级/更高级标题之间的内容（上限 20000，覆盖多页模板）。
                // 边界按匹配行自身的编号层级判定：匹配"4、xxx"到下一个"5、"停；匹配"三、资格证明文件"时，
                // 其下"1、2、"子条目不截断，到下一个"四、"/"第X章"才停；模板里的编号条款（"1."长句）不参与边界
                const chapterTitles = getChapterPlainTitles()
                // limit：截取范围上限（祖先链缩窄时为父章节末行），防止边界误判时截到下一章
                const sliceSection = (start: number, limit: number = lines.length): { text: string, bounded: boolean, end: number } => {
                    const startLevel = mdLevel(lines[start])
                    const startRank = patternRank(lines[start].trim())
                    const startNorm = normLineKey(lines[start])
                    const isBoundary = (l: string): boolean => {
                        const t = l.trim()
                        if (!t) return false
                        // 冒号结尾的"标题"多为表单填写项标签（如"供应商名称（盖章）："），不作为章节边界
                        if (/[:：]\s*$/.test(t.replace(/[#*]/g, '').trim())) return false
                        const lv = mdLevel(l)
                        // 与起始行同名的居中重复标题（如"## 响 应 函"）是章节内装饰性标题，不是边界；
                        // 用包含判定覆盖简略版（节"法定代表人证明格式"内的居中标题"法定代表人证明"）
                        const lk0 = normLineKey(l)
                        if (lv > 0 && startNorm && lk0 && (lk0 === startNorm || startNorm.includes(lk0))) return false
                        if (startLevel > 0) {
                            // 同级或更高级的 markdown 标题是边界；含冒号的同级标题多为称呼行/表单行误判，不作边界
                            if (lv > 0 && lv <= startLevel && /[:：]/.test(t)) return false
                            return lv > 0 && lv <= startLevel
                        }
                        // 匹配行非 markdown 标题时，任何 markdown 标题都是边界；
                        // 但含冒号的无编号标题行多为称呼行/表单行（MinerU 把加粗短行误判为标题，
                        // 如"## 致：XX公司"），不作边界；带编号的真实标题走下方 patternRank 分支，不受影响
                        if (lv > 0) {
                            if (/[:：]/.test(t)) return false
                            return true
                        }
                        // 与目录一级章同名的无编号短行（如"企业经营情况声明"）是章节边界；
                        // 与起始行同名（章节内重复出现的居中大标题）除外
                        if (looksLikeCatalogTitle(t, chapterTitles)) {
                            // 与起始行同名（含简略版居中标题）的除外——章节内重复出现的居中大标题不是边界
                            const lk = normLineKey(l)
                            if (startNorm && lk && (lk === startNorm || startNorm.includes(lk))) return false
                            return true
                        }
                        const rank = patternRank(t)
                        if (!rank) return false
                        // 长句/以标点结尾的编号行是正文条款，不算边界
                        if (t.length > 30 || /[。，；：,;.…]$/.test(t)) return false
                        // 匹配行无编号时，只在章/中文序号处停止（阿拉伯数字条目视为其子内容，避免截断）
                        if (!startRank) return rank <= 2
                        return rank <= startRank
                    }
                    const collected = [lines[start]]
                    let bounded = false
                    let end = limit
                    for (let i = start + 1; i < limit; i++) {
                        if (collected.join('\n').length > 20000) { bounded = true; end = i; break }
                        if (isBoundary(lines[i])) {
                            // 诊断日志：章节被编号边界行提前截断时可见（核对是否为误判）
                            console.log('[extract] markdown 截取终止于边界行:', lines[i].trim().slice(0, 50))
                            bounded = true
                            end = i
                            break
                        }
                        if (isPageNoLine(lines[i])) continue // 跳过分页残留的页码/页脚行
                        collected.push(lines[i])
                    }
                    // markdown 图片替换为占位标记（MinerU 图片为相对路径，不送给智能体，
                    // 但保留位置信息——模板页中的图形区域（如身份证复印件框）常在 markdown 里是图片）
                    return { text: collected.join('\n').replace(/!\[[^\]]*\]\([^)]*\)/g, '\n[图片区域]\n'), bounded, end }
                }
                // 只匹配标题行：markdown 标题（# 开头，MinerU 识别的标题块），或带章节编号且形如标题的短行
                // （编号开头、短、不以句读结尾），或与目标完全同名的无编号短行（如"封面"，
                // 原文档章标题无编号且 MinerU 未识别为标题时的兜底）；正文条款/清单里提及章节名的行
                // （如"(4)法定代表人/负责人授权委托书（如有）；"）不参与匹配，避免把正文当章节起点。
                // 同类候选内从后往前取（真实模板在文末格式章节，文首目录/清单在前面）
                const looksLikeTitle = (t: string): boolean => {
                    if (t.length > 40) return false
                    if (/[。，；：,;.…:]$/.test(t)) return false
                    return true
                }
                const findLineCandidates = (p: string, from: number, to: number): number[] => {
                    const found: number[] = []
                    for (let i = from; i < to; i++) {
                        const t = lines[i].replace(/[#*]/g, '').trim()
                        if (!t || Math.abs(t.length - p.length) > 20) continue
                        if (!(t.includes(p) || p.includes(t) || isTitleLike(t, p))) continue
                        if (isTocLine(t)) continue
                        // 短行仅允许与目标同名/近似（如"封面"），避免噪声
                        if (t.length < 4 && !isTitleLike(t, p)) continue
                        // 标题行：markdown 标题 / 带编号的短标题 / 与目标同名近似的无编号短行（如"封面"）
                        const isTitleLine = mdLevel(lines[i]) > 0
                            || (patternRank(t) > 0 && looksLikeTitle(t))
                            || (isTitleLike(t, p) && looksLikeTitle(t))
                        if (!isTitleLine) continue
                        found.push(i)
                    }
                    return found
                }
                // 祖先链缩窄（与结构化块路径同理，只用标题文本、不依赖编号）：逐级定位父章节行范围，
                // 目标小节只在父章节内找候选，避免同名小节串章；祖先未命中/缩窄后无候选时回退全局匹配
                let lineFrom = 0
                let lineTo = lines.length
                for (const ap of ancestorPlains) {
                    const ancOrdered = findLineCandidates(ap, lineFrom, lineTo).reverse()
                    let ancPicked: { start: number, end: number } | null = null
                    let ancFallback: { start: number, end: number } | null = null
                    for (const s of ancOrdered) {
                        const r = sliceSection(s, lineTo)
                        const bodyLen = r.text.length - lines[s].length
                        if (!ancFallback && r.text && bodyLen > 10) ancFallback = { start: s, end: r.end }
                        if (r.bounded && bodyLen > 50) { ancPicked = { start: s, end: r.end }; break }
                    }
                    const anc = ancPicked || ancFallback
                    if (!anc) {
                        console.log('[extract] markdown 祖先章节未命中，保持当前范围:', ap)
                        continue
                    }
                    lineFrom = anc.start + 1
                    lineTo = anc.end
                }
                let candidates = findLineCandidates(plain, lineFrom, lineTo)
                if (!candidates.length && (lineFrom > 0 || lineTo < lines.length)) {
                    console.log('[extract] markdown 祖先范围内未命中，回退全局匹配:', plain)
                    lineFrom = 0
                    lineTo = lines.length
                    candidates = findLineCandidates(plain, lineFrom, lineTo)
                }
                // 章节 markdown → HTML：下划线转义（\_），避免 __ 被当作加粗语法，
                // 模板里的填空横线（如 声明：____ 是注册于 ____）以文本横线原样保留进 HTML
                const renderSection = (text: string): string => mdRender.render(text.replace(/_/g, '\\_'))
                // 候选匹配度：去编号/空白/前导分隔符后完全相等=3 > 互相包含=2 > 宽松判等=1；
                // 按 匹配度降序 → 位置从后往前 排序（真实模板在文末）。
                // 允许候选标题下无内容（如"如有格式自拟"的空模板节），不再以正文长度作入选门槛
                const plainKey = normLineKey(plain).replace(/^[、.．:：\s]+/, '')
                const scoreOf = (i: number): number => {
                    const t = lines[i].replace(/[#*]/g, '').trim()
                    const key = normLineKey(t).replace(/^[、.．:：\s]+/, '')
                    if (key && key === plainKey) return 3
                    if (t.includes(plain) || plain.includes(t)) return 2
                    return 1
                }
                const ordered = candidates.map(i => ({ i, s: scoreOf(i) })).sort((a, b) => b.s - a.s || b.i - a.i)
                // 诊断日志：标题候选数与各候选的行内容/匹配度，匹配错起始位置时可见
                console.log('[extract] markdown 标题匹配:', `"${plain}"`, '标题候选:', ordered.length,
                    ordered.map(o => `L${o.i}:"${lines[o.i].replace(/[#*]/g, '').trim().slice(0, 30)}"(匹配度${o.s})`))
                // 第一个有边界的候选直接命中；都无边界时退回首个候选保底
                let fallback = ''
                for (const { i: start } of ordered) {
                    const { text, bounded } = sliceSection(start, lineTo)
                    if (bounded) return renderSection(text)
                    if (!fallback) fallback = text
                }
                return fallback ? renderSection(fallback) : ''
            }
            // 切片缺失块补充（MinerU OCR）：带样式切片里 [图片区域] 的图片不送智能体，图中文字拿不到；
            // DrawingML 文本框虽已在渲染前解浮（flattenDrawingTextboxes），嵌套文本框/非常规结构仍可能缺块。
            // 两类缺失都只有 MinerU 结构化块能补：逐块对比，切片文本中不存在的 OCR 块原样补到切片末尾。
            // 补充前去掉本节标题（模板已有，避免重复输出）；直接插入模式（不调智能体）同样依赖此补充
            const supplementMissingBlocks = (html: string): string => {
                // 补充来源：MinerU 结构化块（向导在场时）+ markdown 全文兜底（历史文档 bidContent）
                const sources: string[] = []
                if (Array.isArray(blocks) && blocks.length) {
                    const ocrHtml = extractSectionFromBlocks(blocks, plain, ancestorPlains)
                    if (ocrHtml) sources.push(ocrHtml)
                }
                const mdSource = extractFromMarkdown(prop.data?.parseText || aiDocForm?.parseText || state.info.bidContent || '')
                if (mdSource) sources.push(mdSource)
                if (!sources.length) {
                    console.log('[extract] 切片缺失块补充：无可用 OCR/文本来源，跳过:', plain)
                    return html
                }
                const norm = (s: string) => String(s || '')
                    .replace(/<[^>]+>/g, '')
                    .replace(/^[（(]?\d+[）).、．]?\s*/, '') // 前导列表编号：parseBlocks 是"2.xxx"文本，markdown 是 ol 列表（编号不在文本里），比较时剔除
                    .replace(/[_＿]/g, '') // 填空横线：Word 表单与 markdown 的横线位置/长度不一致，比较时剔除
                    .replace(/[（(]/g, '(').replace(/[）)]/g, ')')
                    .replace(/[，,]/g, ',').replace(/[；;]/g, ';').replace(/[：:]/g, ':').replace(/[。．.]/g, '.')
                    .replace(/[\s　]+/g, '')
                const base = norm(html)
                try {
                    const missing: string[] = []
                    sources.forEach(src => {
                        const doc = new DOMParser().parseFromString(src, 'text/html')
                        const h = doc.body.querySelector('h1, h2, h3, h4, h5, h6')
                        if (h && plainTitle(h.textContent || '') === plain) h.remove()
                        Array.from(doc.body.children).forEach((el: HTMLElement) => {
                            // 标题块模板里已有（切片边界就是标题），只补内容块；同一文本不重复补
                            if (/^H[1-6]$/.test(el.tagName)) return
                            const t = norm(el.textContent || '')
                            if (t.length >= 2 && !base.includes(t) && !missing.some(m => norm(m) === t)) missing.push(el.outerHTML)
                        })
                    })
                    if (!missing.length) return html
                    console.log('[extract] 切片缺失块补充（MinerU OCR）:', plain, missing.length, '块:',
                        missing.map(m => norm(m).slice(0, 16)).join(' | '))
                    return `${html}\n${missing.join('\n')}`
                } catch (e) {
                    return html
                }
            }
            // 文档存在投标文件模板文件 id 时，优先从模板 docx 中抽取（结构规整、带样式、无 OCR 噪声）
            const fromTemplate = await extractFromBidTemplate(label)
            if (fromTemplate) return supplementMissingBlocks(fromTemplate)
            const tenderFileName = prop.data?.tenderFileName || aiDocForm?.tenderFileName || ''
            // docx 招标文件：原文 Blob 在 IndexedDB（step1 解析时写入），docx-preview 渲染出带样式 HTML，
            // 章节边界仍由 MinerU parseBlocks（text_level）决定
            if (/\.docx$/i.test(String(tenderFileName)) && Array.isArray(blocks) && blocks.length) {
                const range = findScopedSectionBlockRange(blocks, plain, ancestorPlains)
                if (range) {
                    const styledDoc = await loadStyledTenderDoc()
                    if (styledDoc) {
                        const stopText = range.end < blocks.length ? blockTextOf(blocks[range.end]) : ''
                        const styled = extractStyledSection(styledDoc, blockTextOf(blocks[range.start]), stopText)
                        if (styled) {
                            console.log('[extract] 使用 docx 原文带样式抽取:', plain)
                            return supplementMissingBlocks(styled)
                        }
                    }
                    console.log('[extract] docx 带样式抽取不可用，回退 MinerU 抽取:', plain)
                }
            }
            // 优先用上传解析时的 content_list 结构化块抽取（标题层级准确、表格保留 HTML、无页码页眉噪声）
            if (Array.isArray(blocks) && blocks.length) {
                const html = extractSectionFromBlocks(blocks, plain, ancestorPlains)
                if (html) return html
                console.log('[extract] 结构化块未匹配到章节，回退 markdown 全文匹配:', plain)
            }
            const parseText = prop.data?.parseText || aiDocForm?.parseText || state.info.bidContent || ''
            return extractFromMarkdown(parseText)
        }
        // 图片库图片随素材传给智能体时，相对路径拼接服务源（与图片库页面一致）
        const absImageUrl = (url = '') => {
            if (!url || url.startsWith('http')) return url
            try {
                const host = process.env.VUE_APP_APIHOST || ''
                if (host.startsWith('http')) return new URL(host).origin + url
            } catch (e) { /* ignore */ }
            return url
        }
        // HTML 转"页面效果"纯文本：DOMParser 解析后按块级元素补换行、表格单元格补制表符，再取 textContent，不带任何标签
        // （不用 innerText：它依赖真实渲染，隐藏元素在部分浏览器/内核下直接返回空串，会导致素材内容丢失）
        const htmlToPageText = (html: string): string => {
            if (!html) return ''
            const doc = new DOMParser().parseFromString(html, 'text/html')
            // 图片（公章/签字扫描图等）无文字内容：替换为占位标记，保留位置信息
            doc.body.querySelectorAll('img').forEach(img => img.replaceWith(doc.createTextNode('[图片]')))
            doc.body.querySelectorAll('br').forEach(br => br.replaceWith(doc.createTextNode('\n')))
            // 表格：单元格之间制表符分隔、行尾换行，保留行列结构
            doc.body.querySelectorAll('td,th').forEach(cell => cell.appendChild(doc.createTextNode('\t')))
            doc.body.querySelectorAll('tr,p,div,h1,h2,h3,h4,h5,h6,li,table,ul,ol,blockquote,pre,section,article,header,footer')
                .forEach(el => el.appendChild(doc.createTextNode('\n')))
            const text = doc.body.textContent || ''
            return text.replace(/[ \t]*\n[ \t]*/g, '\n').replace(/\n{3,}/g, '\n\n').trim()
        }
        // 智能问答对话上下文：最新标书正文（以编辑器实时内容为准）转纯文本；每次提问由问答面板按需调用，
        // 编辑器里的任何修改（生成/替换/手动增删）都会在下一次对话时随 inputs.tender_content 上送，无需前端 watch 同步
        const MAX_TENDER_CONTENT = 50000
        const getTenderContentForChat = (): string => {
            const text = htmlToPageText(getCurrentArticle())
            if (text.length <= MAX_TENDER_CONTENT) return text
            // 超长截断：保留开头主体结构（章节标题都在前部顺序生成），并标注已截断
            return text.slice(0, MAX_TENDER_CONTENT) + '\n……(标书内容过长，已截断)'
        }
        // 商务素材内容获取：优先 templateContent（HTML）包成 .html 文件 → /manage/sys/pdf/convert 转 PDF → MinerU OCR 解析；
        // templateContent 为空（扫描件上传解析无文本，如法定代表人证明/公章页）时，回退下载素材原文件 → 转 PDF → OCR；
        // 统一转成"页面效果"纯文本交给智能体；均不可用时回退 templateContent 直接取纯文本
        const loadMaterialContent = async (templateId: string): Promise<string> => {            const res: any = await templateDetail(templateId)
            const detail = res?.data || {}
            const templateContent: string = detail.templateContent || ''
            const fileInfo = detail.fileInfo || {}
            const templateName: string = detail.templateName || fileInfo.originalName || '商务素材'
            const fallback = htmlToPageText(templateContent)
            console.log('[material] 加载素材:', templateId, templateName, 'templateContent 长度:', templateContent.length)
            try {
                let sourceFile: File | null = null
                if (templateContent) {
                    // HTML 字符串包成完整文档的 .html 文件
                    const html = `<!DOCTYPE html><html><head><meta charset="UTF-8"></head><body>${templateContent}</body></html>`
                    sourceFile = new File([html], `${templateName}.html`, { type: 'text/html' })
                } else if (fileInfo.fileUrl) {
                    // 扫描件：templateContent 为空，下载素材原文件送 OCR（minio 地址带 /api 前缀，网关校验登录态需带 token）
                    const headers: Record<string, string> = {}
                    const token = getToken()
                    if (token) {
                        headers['X-Token'] = token
                        headers['Authorization'] = token
                    }
                    const resp = await axios.get(fileInfo.fileUrl, { responseType: 'blob', headers })
                    // blob 响应下错误体也是 Blob：按内容嗅探，避免把 JSON 错误页当成素材文件
                    const headText = (await (resp.data as Blob).slice(0, 16).text()).trimStart()
                    if (headText.startsWith('{') || headText.startsWith('<')) {
                        console.error('[material] 素材原文件下载返回非文件内容:', fileInfo.fileUrl, (await (resp.data as Blob).text()).slice(0, 500))
                        throw new Error('素材原文件下载失败')
                    }
                    sourceFile = new File([resp.data as Blob], fileInfo.originalName || templateName)
                    console.log('[material] 素材原文件下载完成:', fileInfo.originalName, '大小:', sourceFile.size)
                }
                if (!sourceFile) {
                    console.warn('[material] 素材无 templateContent 且无原文件地址，内容为空:', templateName)
                    return ''
                }
                // parseFileWithMineruFull 内部：非 PDF 先经 /manage/sys/pdf/convert 转 PDF，再提交 MinerU OCR
                const parsed = await parseFileWithMineruFull(sourceFile)
                // Markdown 先渲染成 HTML 再取页面纯文本，与兜底路径格式一致（均为无标签的页面效果文本）
                const renderedHtml = mdRender.render(parsed.markdown || '')
                const pageText = htmlToPageText(renderedHtml)
                console.log('[material] 素材转 PDF + OCR 解析完成（纯文本）:', templateName,
                    'markdown 长度:', (parsed.markdown || '').length, 'HTML 长度:', renderedHtml.length, '纯文本长度:', pageText.length)
                return pageText || fallback
            } catch (e) {
                console.warn('[material] 素材转 PDF/OCR 失败，回退 templateContent 纯文本:', templateName || templateId, e)
                return fallback
            }
        }
        // 图片库图片 OCR 识别：下载图片 → 转 PDF → MinerU OCR，识别文本随素材传给智能体解析；
        // 失败/无文本时返回空串（调用方仅传占位说明 + img 标签，不影响主流程）
        const loadImageOcrText = async (img: any): Promise<string> => {
            const name = img?.imageName || '未命名'
            const url = absImageUrl(img?.url || '')
            if (!url) return ''
            try {
                // minio 地址带 /api 前缀，网关校验登录态需带 token（与素材原文件下载一致）
                const headers: Record<string, string> = {}
                const token = getToken()
                if (token) {
                    headers['X-Token'] = token
                    headers['Authorization'] = token
                }
                const resp = await axios.get(url, { responseType: 'blob', headers })
                // blob 响应下错误体也是 Blob：按内容嗅探，避免把 JSON 错误页当成图片
                const headText = (await (resp.data as Blob).slice(0, 16).text()).trimStart()
                if (headText.startsWith('{') || headText.startsWith('<')) {
                    console.error('[material] 图片下载返回非文件内容:', url)
                    return ''
                }
                const fileName = /\.[a-z0-9]+$/i.test(name) ? name : `${name}.png`
                const file = new File([resp.data as Blob], fileName)
                // parseFileWithMineruFull 内部：图片非 PDF，先经 /manage/sys/pdf/convert 转 PDF，再提交 MinerU OCR
                const parsed = await parseFileWithMineruFull(file)
                const renderedHtml = mdRender.render(parsed.markdown || '')
                const pageText = htmlToPageText(renderedHtml)
                console.log('[material] 图片 OCR 识别完成:', name,
                    'markdown 长度:', (parsed.markdown || '').length, '纯文本长度:', pageText.length)
                return pageText
            } catch (e) {
                console.warn('[material] 图片 OCR 识别失败:', name, e)
                return ''
            }
        }
        // 图片库图片素材段拼接：占位说明 + OCR 识别内容 + img 标签（img 保证图片本身随填充结果进入文档）
        const appendImageParts = async (parts: string[], images: any[] = []) => {
            for (const img of images) {
                const name = img?.imageName || '未命名'
                parts.push(`<p>[图片：${name}]</p>`)
                const ocrText = await loadImageOcrText(img)
                if (ocrText) parts.push(`[图片OCR识别内容]\n${ocrText}`)
                parts.push(`<p><img src="${absImageUrl(img?.url)}"></p>`)
            }
        }
        // 素材选择确认后执行模板填充：原文档章节 HTML 作为 template，所选素材作为填充素材，结果写回对应章节。
        // selections: { materialIds: 商务素材, knowledgeIds: 知识库节点, images: 图片库图片 }，可多选或不选
        // 第2步招标关键信息的"基础信息"（项目信息/甲方信息/代理机构信息），
        // 组装为纯文本传给填充智能体（工作流入参 tender_data），供填充时取用项目名称/采购人/代理机构等
        const buildTenderData = (): string => {
            const aiDocForm = JSON.parse(sessionStorage.getItem('aiDocForm') || '{}')
            const view = prop.data?.extractView || aiDocForm?.extractView || {}
            const sections = view.base || []
            const lines: string[] = []
            sections.forEach(sec => {
                const rows = (sec?.rows || []).filter(r => String(r?.value ?? '').trim())
                if (!rows.length) return
                lines.push(`【${sec.title}】`)
                rows.forEach(r => lines.push(`${r.label}：${String(r.value).trim()}`))
            })
            return lines.join('\n')
        }
        // 从整章抽取结果中截出"章节标题与首个子章节标题之间"的引导文案：
        // 命中任一子标题（标题样短行、去编号后与目录子标题同名）时截断其后内容；
        // 未命中说明抽取结果不含层级结构，返回空（不能把整章内容当作引导文案，否则与子节点重复）
        const cutIntroAtChildTitles = (html: string, childLabels: string[] = []): string => {
            const plains = childLabels.map(l => plainTitle(l)).filter(Boolean)
            if (!html || !plains.length) return ''
            const doc = new DOMParser().parseFromString(`<div>${html}</div>`, 'text/html')
            const wrap = doc.body.firstElementChild
            if (!wrap) return ''
            const children = Array.from(wrap.children)
            let cutIdx = -1
            for (let i = 0; i < children.length; i++) {
                const t = String(children[i].textContent || '').trim()
                if (!t || t.length > 40 || /[。，；：,;.…:]$/.test(t)) continue
                const p = plainTitle(t)
                if (p && plains.some(cp => p === cp || isTitleLike(p, cp))) { cutIdx = i; break }
            }
            if (cutIdx === -1) return ''
            // 引导内容 = 首个子标题之前的部分；仅剩章节标题本身（无实际文案）时视为无引导内容
            const intro = children.slice(0, cutIdx)
            const hasBody = intro.slice(1).some(el =>
                el.tagName === 'TABLE' || String(el.textContent || '').trim())
            if (!hasBody) return ''
            return intro.map(el => (el as HTMLElement).outerHTML).join('')
        }
        // 固定格式块保真：智能体填充模板时常改写/丢失末尾的签章、日期、"注"等样板块，
        // 这些块在标书模板里必须原样保留。模板中有而回答中没有的样板块按模板顺序原样补回末尾
        // （抽取模板的块自带内联样式，补回后不破坏原有格式）
        const preserveTemplateBoilerplate = (answerHtml: string, templateHtml: string): string => {
            if (!answerHtml || !templateHtml) return answerHtml
            const parser = new DOMParser()
            // 判存归一化：去空白、统一中英文冒号分号，覆盖智能体对标点的半全角改写
            const norm = (s: string) => String(s || '').replace(/[\s　]+/g, '').replace(/[:：;；]/g, ':')
            // 关键词/结尾判断基于去空白文本："日    期："这类分散排版的标签行也能命中
            const isSignatureLabel = (t: string) => {
                const c = t.replace(/[\s　]+/g, '')
                return /[:：]$/.test(c) && c.length <= 40
                    && /公章|签字|签名|盖章|日期|单位名称|地址|邮编|联系电话|开户|账号/.test(c)
            }
            const isNoteHead = (t: string) => /^注\s*[:：]/.test(t)
            const isNoteItem = (t: string) => /^\d+\s*[.、．)]/.test(t) || /^[（(]\d+[）)]/.test(t)
            // 图片占位块同样是结构样板块：智能体丢失后签章/贴图区整体消失，需补回
            const isImgPlaceholder = (t: string) => /^\[图片区域\]/.test(t)
            let tplDoc: Document
            let ansDoc: Document
            try {
                tplDoc = parser.parseFromString(templateHtml, 'text/html')
                ansDoc = parser.parseFromString(String(answerHtml), 'text/html')
            } catch (e) { return answerHtml }
            const ansNorm = norm(ansDoc.body.textContent || '')
            const missing: string[] = []
            let noteRun = false
            Array.from(tplDoc.body.children).forEach((el: HTMLElement) => {
                const t = (el.textContent || '').trim()
                if (!t) return
                // "注"头及其后续编号条目是一个整体样板块，中间不断档地延续
                if (isNoteHead(t)) noteRun = true
                else if (noteRun && isNoteItem(t)) { /* 延续注条目 */ }
                else noteRun = false
                const isBoiler = isSignatureLabel(t) || isNoteHead(t) || (noteRun && isNoteItem(t)) || isImgPlaceholder(t)
                if (!isBoiler) return
                if (!ansNorm.includes(norm(t))) missing.push(el.outerHTML)
            })
            if (!missing.length) return answerHtml
            console.log('[extract] 补回智能体丢失的模板样板块:', missing.map(m => m.replace(/<[^>]+>/g, '').trim().slice(0, 24)))
            return `${answerHtml}\n${missing.join('\n')}`
        }
        // 单个最次级节点的抽取填充：按标题从原文档抽取章节作为 template，所选素材作为 ocr，
        // 交由填充智能体处理后将结果写回本章节，返回是否成功。
        // materialHtml 为商务素材+图片的汇总内容（批量时只加载一次）；知识库按本节点标题逐节点检索。
        // introOnly=true（批量时有子级的节点）时只抽"标题与首个子章节标题之间"的引导文案，无则跳过（不算失败）。
        // manageGenKey=false（批量流程内）时不操作"生成中"锁、不逐条弹提示，由批量流程统一管理
        const runSectionExtract = async (node, selections: any = {}, materialHtml = '', manageGenKey = true, introOnly = false): Promise<boolean> => {
            const label = node?.data?.label || ''
            if (!label) return false
            if (manageGenKey) state.page.genKey = node.data.id
            const parts: string[] = []
            if (materialHtml) parts.push(materialHtml)
            if ((selections.knowledgeIds || []).length) {
                // 与生成流程一致：按勾选节点 id 与本节点标题检索知识库
                try {
                    const res: any = await knowledgeRetrieve({ nodeIds: selections.knowledgeIds, query: label, topK: 5 })
                    const text = JSON.stringify(res?.data ?? {})
                    if (text && text !== '{}') parts.push(text)
                } catch (e) {
                    if (manageGenKey) {
                        state.page.genKey = ''
                        ElMessage.warning('获取素材内容失败，请稍后重试')
                    }
                    return false
                }
            }
            // 节点层级（章=1，子章节最深 4）→ 正文标题标签 h1~h4；
            // 祖先链（章→节标题）传入原文档抽取：同名小节只在父章节范围内匹配，防止串章
            const nodePath = findNodePath(state.page.catalog, node.data.id) || [node]
            const ancestors = nodePath.slice(0, -1).map(n => String(n?.data?.label || '')).filter(Boolean)
            // 原文档未匹配到对应章节时，以标题作为模板兜底；引导文案模式只截"标题与首个子章节标题之间"的内容
            let templateHtml = (await extractSectionFromOriginal(label, ancestors)) || ''
            if (introOnly) {
                templateHtml = cutIntroAtChildTitles(templateHtml, (node?.children || []).map(c => c?.data?.label || ''))
                if (!templateHtml) {
                    console.log('[extract] 标题与子章节之间无引导文案，跳过:', label)
                    return true
                }
            }
            if (!templateHtml) templateHtml = `<p>${label}</p>`
            // 抽取的原文档章节（HTML）
            console.log('[extract] 抽取原文档章节----', label, '长度:', templateHtml.length)
            const headingTag = `h${Math.min(nodePath.length, 6)}`
            const reqBody = {
                inputs: {
                    template: templateHtml, // 按标题从原文档抽取的章节内容（HTML）
                    ocr: parts.join('\n'), // 所选商务素材内容（HTML），工作流入参名为 ocr
                    tender_data: buildTenderData(), // 第2步招标关键信息-基础信息（纯文本）
                },
                user: state.currentModelData.name || userID,
                response_mode: 'streaming',
            }
            console.log('模板填充请求----', JSON.parse(JSON.stringify(reqBody)))
            return new Promise<boolean>((resolve) => {
                let settled = false
                let watchdog: any = null
                const done = (ok: boolean, msg = '') => {
                    if (settled) return
                    settled = true
                    if (watchdog) clearTimeout(watchdog)
                    if (manageGenKey) {
                        state.page.genKey = ''
                        if (msg) ElMessage.warning(msg)
                    }
                    resolve(ok)
                }
                // 兜底：超过 5 分钟仍未结束则自动解除“生成中”，避免永久卡住
                watchdog = setTimeout(() => done(false, '生成超时，请重试'), 300000)
                chatMessages({
                    onStart: async () => {},
                    onPending: async () => {},
                    onEnd: (res) => {
                        console.log('模板填充返回----', res)
                        const outputs = res?.data?.outputs || {}
                        const answer = outputs.text ?? outputs.answer ?? outputs.result ?? outputs.output ?? outputs.content
                        if (res?.data?.status === 'succeeded' && answer) {
                            // 先从模板恢复排版样式（还原原有格式），再做统一清理（无字号处兜底小四）
                            const preserved = preserveTemplateBoilerplate(String(answer).replace(/\\n/g, '\n'), templateHtml)
                            const contentHtml = cleanGeneratedHtml(restoreTemplateStyles(preserved, templateHtml))
                            let article = getCurrentArticle()
                            // 补全祖先标题（章 → 各级父章节），保证嵌套段落有挂载点
                            nodePath.slice(0, -1).forEach((p, pi) => {
                                article = ensureHeading(article, p?.data?.label || '', pi + 1)
                            })
                            // 按节点层级替换本章节内容，写入富文本
                            article = replaceSectionContent(article, label, contentHtml, headingTag)
                            state.article = article
                            done(true)
                        } else {
                            done(false, res?.data?.status !== 'stopped' ? (res?.data?.error || '抽取失败，请稍后重试') : '')
                        }
                    },
                    onError: (err) => {
                        console.error('模板填充失败----', err)
                        done(false, err?.body ? `抽取失败：${err.body}` : '网络繁忙，请稍后重试')
                    },
                    onClose: () => done(false, ''),
                    config: {
                        header: DifyFillApiKey,
                        url: 'v1/workflows/run',
                        method: 'post',
                        body: reqBody
                    }
                })
            })
        }
        // 不选素材的直接插入：从原文档抽取章节（含 MinerU OCR 缺失块补充），清洗后直接写入富文本，
        // 不调智能体。introOnly=true（有子级的节点）时只插"标题与首个子章节之间的引导文案"，
        // 与 AI 批量任务的拆解口径一致；返回是否成功写入
        const directExtractInsert = async (node, introOnly = false): Promise<boolean> => {
            const label = node?.data?.label || ''
            if (!label) return false
            console.log('[extract] 直接插入（不选素材，不调智能体）----', label, introOnly ? '(仅引导文案)' : '')
            const nodePath = findNodePath(state.page.catalog, node.data.id) || [node]
            const ancestors = nodePath.slice(0, -1).map(n => String(n?.data?.label || '')).filter(Boolean)
            let html = (await extractSectionFromOriginal(label, ancestors)) || ''
            if (introOnly) {
                html = cutIntroAtChildTitles(html, (node?.children || []).map(c => c?.data?.label || ''))
                if (!html) {
                    console.log('[extract] 标题与子章节之间无引导文案，跳过:', label)
                    return true // 中间层级允许无引导文案，不算失败
                }
            }
            if (!html) {
                ElMessage.warning(`未从原文档抽取到章节内容：${label}`)
                return false
            }
            const contentHtml = cleanGeneratedHtml(html)
            // 批量直接插入时各轮间隔极短，编辑器实时内容（节流渲染）还来不及落地上一轮写入，
            // 用 state.article（本轮自己刚写入的正文）作基准，避免后轮覆盖前轮只剩最后一节
            let article = state.article || getCurrentArticle()
            // 补全祖先标题（章 → 各级父章节），保证嵌套段落有挂载点
            nodePath.slice(0, -1).forEach((p, pi) => {
                article = ensureHeading(article, p?.data?.label || '', pi + 1)
            })
            const headingTag = `h${Math.min(nodePath.length, 6)}`
            article = replaceSectionContent(article, label, contentHtml, headingTag)
            state.article = article
            return true
        }
        // 不选素材的批量直接插入：任务展开与 AI 批量一致（DFS 叶子抽本段、中间层级抽引导文案），
        // 先清理本批次覆盖到的既有章节内容，避免旧的零散内容与新内容重复
        const doDirectExtract = async (node) => {
            state.page.genKey = node.data.id
            try {
                // 叶子节点：直接抽取本段
                if (!(node?.children || []).filter(c => c?.data?.label).length) {
                    const ok = await directExtractInsert(node)
                    if (ok) ElMessage.success('已从原文档抽取并插入')
                    return
                }
                const tasks: { node: any, intro: boolean }[] = []
                const dfs = (n) => {
                    const children = (n?.children || []).filter(c => c?.data?.label)
                    if (n?.data?.label) tasks.push({ node: n, intro: children.length > 0 })
                    children.forEach(dfs)
                }
                dfs(node)
                if (!tasks.length) return
                const collectAll = (n): any[] => [n, ...(n?.children || []).flatMap(collectAll)]
                let article = getCurrentArticle()
                collectAll(node).forEach((n) => {
                    const t = n?.data?.label || ''
                    if (t) article = removeSectionByTitle(article, t)
                })
                state.article = article
                let failed = 0
                for (const task of tasks) {
                    const ok = await directExtractInsert(task.node, task.intro)
                    if (!ok) failed++
                }
                if (failed) ElMessage.warning(`批量抽取完成：${tasks.length - failed} 个成功，${failed} 个失败`)
                else ElMessage.success(`批量抽取完成，共插入 ${tasks.length} 个段落`)
            } finally {
                state.page.genKey = ''
            }
        }
        // 素材选择确认后执行模板填充；节点有子级时（批量抽取）往下拆解，遍历最次级（叶子）节点逐个抽取填充
        const doDocExtract = async (node, selections: any = {}) => {
            if (state.page.genKey) return
            const label = node?.data?.label || ''
            // 未选择任何素材（商务素材/知识库/图片）：抽取内容直接插入富文本，不调智能体；
            // 有子级的节点仍按批量口径循环内部章节，只是每步不调智能体
            const noMaterials = !(selections.materialIds || []).length
                && !(selections.knowledgeIds || []).length
                && !(selections.images || []).length
            if (noMaterials) {
                await doDirectExtract(node)
                return
            }
            state.page.genKey = node.data.id
            console.log('[extract] 素材选择----', label, JSON.parse(JSON.stringify({
                materialIds: selections.materialIds || [],
                knowledgeIds: selections.knowledgeIds || [],
                images: (selections.images || []).length,
            })))
            // 商务素材 + 图片汇总（templateContent 转 PDF + OCR 解析，统一为无标签的页面纯文本；批量时只加载一次）
            const parts: string[] = []
            try {
                for (const templateId of selections.materialIds || []) {
                    const content = await loadMaterialContent(templateId)
                    if (content) parts.push(content)
                }
            } catch (e) {
                state.page.genKey = ''
                ElMessage.warning('获取素材内容失败，请稍后重试')
                return
            }
            // 图片库图片：先 OCR 识别，识别文本随素材传给智能体解析；img 标签照常传递（写回正文时图片一并进入文档）
            await appendImageParts(parts, selections.images || [])
            const materialHtml = parts.join('\n') // 允许为空（不选素材，仅按原文档抽取填充）
            console.log('[extract] ocr 素材内容汇总----', '段数:', parts.length, '总长度:', materialHtml.length)
            // 叶子节点：直接抽取本段（"生成中"锁移交单节点流程管理）
            if (!(node?.children || []).filter(c => c?.data?.label).length) {
                state.page.genKey = ''
                await runSectionExtract(node, selections, materialHtml, true)
                return
            }
            // 批量抽取：按目录顺序（DFS）向下遍历——有子级的节点先抽"标题与首个子章节之间的引导文案"，
            // 叶子节点抽本段内容；中间层级只保留标题挂载点
            const tasks: { node: any, intro: boolean }[] = []
            const dfs = (n) => {
                const children = (n?.children || []).filter(c => c?.data?.label)
                if (n?.data?.label) tasks.push({ node: n, intro: children.length > 0 })
                children.forEach(dfs)
            }
            dfs(node)
            if (!tasks.length) {
                state.page.genKey = ''
                return
            }
            // 先清理本批次覆盖到的既有章节内容（含中间层级），避免旧的零散内容与新内容重复
            const collectAll = (n): any[] => [n, ...(n?.children || []).flatMap(collectAll)]
            let article = getCurrentArticle()
            collectAll(node).forEach((n) => {
                const t = n?.data?.label || ''
                if (t) article = removeSectionByTitle(article, t)
            })
            state.article = article
            let failed = 0
            for (const task of tasks) {
                const ok = await runSectionExtract(task.node, selections, materialHtml, false, task.intro)
                if (!ok) failed++
            }
            state.page.genKey = ''
            if (failed) ElMessage.warning(`批量抽取完成：${tasks.length - failed} 个成功，${failed} 个失败`)
            else ElMessage.success(`批量抽取完成，共生成 ${tasks.length} 个段落`)
        }
        // 智能填写：选中正文文案（多为用户手动拷贝的表单/段落）+ 所选素材，交由智能体回填后替换选区。
        // template 为选区 HTML（点击快捷菜单时捕获，含下划线填空占位条），ocr 为所选素材内容
        const doSmartFill = async (node, selections: any = {}) => {
            if (state.page.genKey) return
            state.page.genKey = node.data.id
            const templateHtml = editorRef.value?.page?.smartFillSelectedHtml
                || `<p>${String((state.chooseMenuInfo.textParams as any)?.selectedText || node?.data?.label || '')}</p>`
            // 汇总三类素材内容：商务素材（templateContent 转 PDF + OCR 解析，统一为无标签的页面纯文本）+ 知识库检索结果 + 图片标记（与从原文档抽取一致）
            const parts: string[] = []
            try {
                for (const templateId of selections.materialIds || []) {
                    const content = await loadMaterialContent(templateId)
                    if (content) parts.push(content)
                }
                if ((selections.knowledgeIds || []).length) {
                    const res: any = await knowledgeRetrieve({ nodeIds: selections.knowledgeIds, query: node?.data?.label || '', topK: 5 })
                    const text = JSON.stringify(res?.data ?? {})
                    if (text && text !== '{}') parts.push(text)
                }
            } catch (e) {
                state.page.genKey = ''
                ElMessage.warning('获取素材内容失败，请稍后重试')
                return
            }
            // 图片库图片：先 OCR 识别，识别文本随素材传给智能体解析；img 标签照常传递（回填时图片一并进入文档）
            await appendImageParts(parts, selections.images || [])
            const materialHtml = parts.join('\n') // 允许为空（不选素材，仅按选中文案回填）
            const reqBody = {
                inputs: {
                    template: templateHtml, // 选中的正文文案（HTML）
                    ocr: materialHtml, // 所选商务素材内容（HTML），工作流入参名为 ocr
                    tender_data: buildTenderData(), // 第2步招标关键信息-基础信息（纯文本）
                },
                user: state.currentModelData.name || userID,
                response_mode: 'streaming',
            }
            console.log('智能填写请求----', JSON.parse(JSON.stringify(reqBody)))
            chatMessages({
                onStart: async () => {},
                onPending: async () => {},
                onEnd: (res) => {
                    state.page.genKey = ''
                    console.log('智能填写返回----', res)
                    const outputs = res?.data?.outputs || {}
                    const answer = outputs.text ?? outputs.answer ?? outputs.result ?? outputs.output ?? outputs.content
                    if (res?.data?.status === 'succeeded' && answer) {
                        const contentHtml = cleanGeneratedHtml(String(answer).replace(/\\n/g, '\n'))
                        editorRef.value?.replaceSelectedContent(contentHtml)
                    } else if (res?.data?.status !== 'stopped') {
                        ElMessage.warning(res?.data?.error || '智能填写失败，请稍后重试')
                    }
                },
                onError: (err) => {
                    state.page.genKey = ''
                    console.error('智能填写失败----', err)
                    ElMessage.warning(err?.body ? `智能填写失败：${err.body}` : '网络繁忙，请稍后重试')
                },
                onClose: () => {},
                config: {
                    header: DifyFillApiKey,
                    url: 'v1/workflows/run',
                    method: 'post',
                    body: reqBody
                }
            })
        }
        // 素材弹窗确认分发：目录"从原文档抽取"走章节替换；快捷菜单"智能填写"（伪节点带 __smartFill）走选区回填
        const onMaterialSelectConfirm = (node, selections) => {
            if (node?.__smartFill) doSmartFill(node, selections)
            else doDocExtract(node, selections)
        }
        // 我的文档直达的独立页面（/aiDoc/docEditor）：没有向导容器，菜单收起开关由本页自行接管；
        // 进入默认收起/离开恢复由布局层（aiDocLayout）统一处理
        const isStandalone = route.path === '/aiDoc/docEditor'
        const menuCollapsedSelf = computed(() => store.getters.isMenuCollapse)
        const toggleMenu = () => {
            store.commit('others/updateDict', { name: 'isMenuCollapse', value: !menuCollapsedSelf.value })
        }
        // 左侧菜单展开时，联动收起右侧内容加工区域；收起菜单时再自动展开回来
        // 独立页面状态取自全局 store，向导内嵌时取自向导传入的 prop
        watch(() => isStandalone ? menuCollapsedSelf.value : prop.menuCollapsed, (val, oldVal) => {
            if (oldVal === true && val === false) {
                if (!state.page.optCollapsed) {
                    state.page.optCollapsed = true
                    state.page.optAutoCollapsed = true
                }
            } else if (oldVal === false && val === true) {
                if (state.page.optAutoCollapsed) {
                    state.page.optCollapsed = false
                    state.page.optAutoCollapsed = false
                }
            }
        })
        // 免登录预览模式（无后端调试，/docEditorDebug 路由直达）
        const isDebugPreview = route.path === '/docEditorDebug'
        // 预览模式：示例目录 + 示例正文，不走任何后端接口
        const initDebugPreview = () => {
            const genNode = (id, label, children = []) => ({
                children,
                data: { id, label, text: label, content: [] },
            })
            state.info.status = 'end'
            state.info.title = '湛江城发集团人工智能大模型管理平台招标文件'
            state.page.catalog = [
                genNode('d1', '第一章 对招标项目需求理解', [
                    genNode('d1-1', '1.1 招标人业务理解'),
                    genNode('d1-2', '1.2 项目需求范围定位'),
                    genNode('d1-3', '1.3 项目现状及需求分析'),
                ]),
                genNode('d2', '第二章 项目需求范围定位', [
                    genNode('d2-1', '2.1 项目使用方组织结构与职能'),
                    genNode('d2-2', '2.2 项目使用方业务需求'),
                ]),
                genNode('d3', '第三章 项目现状及需求分析', [
                    genNode('d3-1', '3.1 项目现状分析'),
                    genNode('d3-2', '3.2 需求分析'),
                ]),
            ]
            state.article = [
                '<h1>第一章 对招标项目需求理解</h1>',
                '<h2>第一节 招标人业务理解</h2>',
                '<h3>一、招标人企业性质与职能理解</h3>',
                '<p><strong>1.企业性质分析</strong></p>',
                '<p>数字湛江网络建设有限公司属于地方国有资本控股的数字化基础设施运营平台公司。其主要特征在于专注于城市级数字政府及国有资产数字化建设，涵盖数据管理、智能化服务和信息化支持等多个领域。从行业属性来看，该公司处于信息技术与政务服务的交叉领域，具备较强的公共服务职能和技术导向特性。在业务范围上，该公司致力于为地方国有企业提供数字化解决方案，推动智慧城市建设及国资数字化治理进程。</p>',
                '<p><strong>2.职能定位解读</strong></p>',
                '<p>作为城市级数字政府/国资数字化建设主体，数字湛江网络建设有限公司的核心职能包括统筹湛江市国有资产数字化治理、推动国企AI能力集约化建设和统一赋能。具体而言，公司在区域发展中承担以下关键任务：一是通过技术手段提升国有资产的管理效率，确保资源合理配置；</p>',
            ].join('')
        }
        onMounted(async () => {
            // 独立页面的菜单默认收起/离开恢复由布局层（aiDocLayout）统一接管，此处不再重复设置（避免卸载钩子顺序竞态）
            // 预览模式：跳过登录态接口与文章生成
            if (isDebugPreview) {
                initDebugPreview()
                return
            }
            initCatalog()
            // 招标文件文本内容：向导第1步解析的招标文件全文，随文档保存并在保存时上送
            state.info.bidContent = prop.data?.parseText || ''
            // 投标文件模板文件 id：向导第1步模板抽取结果，随文档保存
            state.info.bidTemplateId = prop.data?.bidTemplateFile?.fileId || ''
            // 模板文件预下载渲染（不阻塞主流程），后续"从原文档抽取"直接使用
            if (state.info.bidTemplateId) loadBidTemplateDoc(String(state.info.bidTemplateId))
            await getDefaultConfig() //获取默认配置
            await initArticle()
            initSmartScroll()
            
            window.addEventListener("beforeunload", onBeforeUnload);
            // 恢复上次拖拽位置（越界时回收进视口）
            try {
                const saved = localStorage.getItem('giChatEntryPos')
                const pos = saved ? JSON.parse(saved) : null
                if (pos && typeof pos.left === 'number' && typeof pos.top === 'number') {
                    giChatPos.value = {
                        left: Math.min(Math.max(0, pos.left), window.innerWidth - 62),
                        top: Math.min(Math.max(0, pos.top), window.innerHeight - 51),
                    }
                }
            } catch (e) {
                localStorage.removeItem('giChatEntryPos')
            }
            window.addEventListener('mousemove', onGiChatMouseMove)
        })
        onBeforeUnmount(() => {
            window.removeEventListener("beforeunload", onBeforeUnload);
            window.removeEventListener('mousemove', onGiChatMouseMove)
            window.removeEventListener('mousemove', onGiChatDragMove)
            window.removeEventListener('mouseup', onGiChatDragEnd)
        })
        return {
            ...toRefs(state),
            editorRef,
            stopCreateArticle,
            onChooseMenu,
            replaceText,
            insertText,
            hideRightMenu,
            showProgress,
            streamArticle,
            judgeCreateDocId,
            onSetBidTemplateId,
            getDefaultConfig,
            getbidFormData,
            toStopConversation,
            streamArticle1,
            streamArticle2,
            stop,
            splitCatalog,
            getFullText,
            getStrData,
            addContbusinessCatalog,
            streamParagraph,
            extractTitle,
            replaceContentInArticle,
            getNodesBetween,
            findMatchingHeadingByText,
            replaceHeadingContent,
            appendToArticleEnd,
            extractTitleText,
            findMatchingHeading,
            separateData,
            onCatalogGenerate,
            onNodeAction,
            confirmAddSection,
            onCatalogRename,
            doCatalogGenerate,
            onCatalogLocate,
            knowledgeSelectRef,
            materialSelectRef,
            onCatalogExtract,
            doDocExtract,
            doSmartFill,
            onMaterialSelectConfirm,
            insertContentToEditor,
            isDebugPreview,
            isStandalone,
            menuCollapsedSelf,
            toggleMenu,
            giChatVisible,
            giChatPos,
            giChatEntryRef,
            giChatStyle,
            giDragging,
            onGiChatDragStart,
            onGiChatEntryClick,
            getTenderContentForChat,
        }
    },
})
</script>
<style lang="scss" scoped>
.box {
    display: flex;
    padding: 16px;
    width: 100%;
    height: 100%;
    background: var(--aiDoc-container-bg) no-repeat;
    background-size: cover;
    background-position: center center;
    box-sizing: border-box;
    overflow-x: auto;
    // 免登录预览模式：无布局容器，占满视口
    &.debug-preview {
        height: 100vh;
    }
}

.catalog-box {
    margin-right: 12px;
}

// 独立页面（我的文档直达）：左下角侧边菜单收缩开关，样式与向导第四步一致
.menu-toggle {
    position: fixed;
    left: 16px;
    bottom: 16px;
    z-index: 100;
    display: flex;
    align-items: center;
    padding: 8px 12px;
    background: #FFFFFF;
    border: 1px solid #E0E6F9;
    border-radius: 8px;
    box-shadow: 0px 2px 8px 0px rgba(43,108,246,0.15);
    font-size: 14px;
    color: #2B6CF6;
    cursor: pointer;
    .menu-toggle-icon {
        margin-right: 4px;
        font-size: 15px;
    }
}

// 中间编辑器列：占满剩余宽度并与左右栏等高
.editor-column {
    min-width: 0;
    height: 100%;
}

.optimization-box {
    width: 360px;
    height: 100%; // 与左侧目录、中间编辑器保持垂直高度一致
    overflow: hidden;
    transition: width 0.3s ease, opacity 0.3s ease;
    &.disabled {
        pointer-events: none; // 禁用点击事件
        cursor: not-allowed;
    }
}
// 右侧内容加工区域（可收缩）
.opt-area {
    position: relative;
    height: 100%; // 撑满容器，保证右栏与目录、编辑器等高
    margin-left: 12px;
    transition: margin 0.3s ease;
    .opt-toggle {
        position: absolute;
        left: -4px;
        top: 50%;
        transform: translateY(-50%);
        z-index: 6;
        display: flex;
        align-items: center;
        justify-content: center;
        width: 16px;
        height: 56px;
        background: #2B6CF6;
        border-radius: 4px 0 0 4px;
        cursor: pointer;
        .toggle-arrow {
            width: 8px;
            height: 8px;
            transition: transform 0.3s ease;
        }
    }
    &.collapsed {
        margin-left: 0;
        .optimization-box {
            width: 0;
            opacity: 0;
        }
        .opt-toggle {
            left: -16px;
            .toggle-arrow {
                transform: rotate(180deg);
            }
        }
    }
}

// GI智能问答：页面右缘垂直居中浮动按钮（浮于内容加工面板之上）
.gi-chat-entry {
    position: fixed;
    right: 12px;
    top: 60%;
    transform: translateY(-50%);
    z-index: 999;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 64px;
    height: 64px;
    border-radius: 50%;
    cursor: grab;
    user-select: none;
    transition: transform 0.2s ease, opacity 0.3s ease;
    &:hover {
        transform: translateY(-50%) scale(1.08);
    }
    // 拖拽定位后改用 left/top，去掉默认的垂直居中位移
    &.custom-pos {
        right: auto;
        top: auto;
        transform: none;
        &:hover {
            transform: scale(1.08);
        }
    }
    // 拖拽中：取消过渡与 hover 放大，避免跟手延迟
    &.dragging {
        cursor: grabbing;
        transition: none;
        transform: none;
        &:hover {
            transform: none;
        }
    }
    // 面板展开时隐藏浮动按钮（面板自带关闭按钮）
    &.active {
        opacity: 0;
        pointer-events: none;
    }
    .gi-chat-icon {
        display: block;
        width: 64px;
        height: 64px;
        overflow: visible;
    }
    // 鸽子层：靠近鼠标时朝鼠标方向轻微位移+倾斜，离开后平滑回位
    .gi-pigeon {
        transform-box: fill-box;
        transform-origin: 50% 65%;
        transform: translate(var(--pigeon-x, 0px), var(--pigeon-y, 0px)) rotate(var(--pigeon-r, 0deg));
        transition: transform 0.18s ease-out;
    }
    // 信鸽整体呼吸浮动
    .gi-bob {
        animation: gi-chat-bob 3.2s ease-in-out infinite;
    }
    // 肩后鸽翼轻微振翅；hover 时频率加快，呼应“送信”
    .gi-wing-l,
    .gi-wing-r {
        transform-box: fill-box;
        animation-duration: 3.2s;
        animation-timing-function: ease-in-out;
        animation-iteration-count: infinite;
    }
    .gi-wing-l {
        transform-origin: 95% 80%;
        animation-name: gi-chat-flap-l;
    }
    .gi-wing-r {
        transform-origin: 5% 80%;
        animation-name: gi-chat-flap-r;
    }
    &:hover .gi-wing-l,
    &:hover .gi-wing-r {
        animation-duration: 0.85s;
    }
}

@keyframes gi-chat-bob {
    0%,
    100% {
        transform: translateY(0);
    }
    50% {
        transform: translateY(-1.2px);
    }
}

@keyframes gi-chat-flap-l {
    0%,
    100% {
        transform: rotate(0deg);
    }
    50% {
        transform: rotate(3deg);
    }
}

@keyframes gi-chat-flap-r {
    0%,
    100% {
        transform: rotate(0deg);
    }
    50% {
        transform: rotate(-3deg);
    }
}

.progress-box {
    position: fixed;
    top: 0;
    left: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    line-height: 40px;
    color: #FFF;
    opacity: 0;
    transition: all 0.3s ease-in-out;
    z-index: -1;

    &.active {
        opacity: 1;
        z-index: 10;
    }
}

.progress {
    width: 80%;
}

// 文档生成加载弹窗
.gen-loading {
    position: fixed;
    top: 0;
    left: 0;
    z-index: 999;
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.35);
}
.gen-loading-box {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 28px 48px;
    background: #FFFFFF;
    border-radius: 12px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
    .is-loading {
        color: #2B6CF6;
    }
    .gen-loading-text {
        margin-top: 12px;
        font-size: 15px;
        color: #1D2129;
    }
}
/* ===== 信鸽智投 · 标书智写外壳 ===== */
.box {
    background:
        url('@/assets/img/brand/xinge-map.svg') no-repeat right -30px top 40px / 1100px auto,
        var(--aiDoc-container-bg) no-repeat;
    background-size: auto, cover;
}
.menu-toggle {
    background: linear-gradient(180deg, #FFFFFF, #F7FDFB);
    border: 1px solid #D8EEE7;
    border-radius: 12px;
    box-shadow: 0 14px 28px -22px rgba(7, 86, 66, .4);
    color: #00795C;
}
.opt-area .opt-toggle {
    background: linear-gradient(180deg, #00795C, #00A97F 55%, #19C6C6);
    border-radius: 6px 0 0 6px;
}
.gen-loading-box {
    border-radius: 18px;
    border: 1px solid #D8EEE7;
    box-shadow: 0 30px 60px -34px rgba(7, 86, 66, .38);
    .is-loading {
        color: #00A97F;
    }
    .gen-loading-text {
        color: #0B2A24;
    }
}
</style>
<!-- 添加章节弹窗：el-dialog teleport 到 body，外壳样式需用全局选择器（沿用图片库 lib-dialog 样式） -->
<style lang="scss">
.el-dialog.lib-dialog {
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

    // 白色表单面板与居中按钮（沿用图片库弹窗模式）
    .modal-card {
        background: #FFF;
        border-radius: 8px;
        padding: 32px 24px 8px;
    }
    .modal-footer {
        display: flex;
        justify-content: center;
    }
}
</style>
