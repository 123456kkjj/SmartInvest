<template>
    <div id="editor—wrapper">
        <div id="toolbar-container" @click.left="rightMenuShow = false">
            <!-- 工具栏 -->
            <!-- <div class="record rowFlex" @click="handleRecord">
                <img src="@/assets/img/aiDoc/record.png" />
                <div>问数记录</div>
            </div> -->
        </div>
        <div id="editor-container" @click.left="leftClick" @mouseup="mouseup" @click.right="showMenu"><!-- 编辑器 --></div>
        <!-- 打印所需的dom -->
        <div id="print" style="display:none"></div>
    </div>

    <div class="right-menu" :style="rightMenuStyle" v-if="rightMenuShow">
        <rightMenu @choose="chooseMenu" />
    </div>
    <record-list v-model:visible="visible"></record-list>
</template>

<script>
import { toRefs, reactive, watch, onMounted, onBeforeUnmount, h, createApp, getCurrentInstance, defineAsyncComponent, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useRoute } from 'vue-router'
import store from '@/store'

import { createEditor, createToolbar, DomEditor, SlateElement, Boot, SlateEditor, SlateNode } from '@wangeditor/editor'
import '@wangeditor/editor/dist/css/style.css'
import * as echarts from 'echarts';
import { ElMessage } from 'element-plus'

import rightMenu from './rightMenu.vue'

import insertDom from '@/utils/insertDom.ts' 
import modal from "@/utils/modal"
import RecordList from './recordList.vue'
import { getToken } from '@/utils/auth';

import { menus, editorConfig, toolbarConfig } from './service/menu.js'
import { tileData, toRichText, getChooseDom, isChoose, getMarkId, getChooseText, getChooseId, newDom, mountDom, dataTransToPieData, getPrevDom, updateT } from './service/editor'
import { docWrite, saveDoc } from '../service/api'
import { disConnectSSE } from '@/views/wangdao/wangdaoModel/service/api.ts'
import { sseService, setErrorMessage } from '@/utils/sse';
import { scrollToCenter } from '@/utils'
// 注册右键菜单
const module = {
  menus,
}
Boot.registerModule(module)


let leftClickEvent // 左边点击event的暂存位置
let editor
export default {
    components:{
        rightMenu,
        RecordList,
    },
    setup(){
        const router = useRouter()
        const route = useRoute()
        const state = reactive({
            modelId: undefined,
            visible:false,
            input: '',
            askQuestionShow: false,
            askQuestionStyle: {
            },
            titleList: [],
            oneLevelTitle: [],
            rightMenuShow: false,
            rightMenuStyle: {
                top: 0,
                left: 0,
            },
            
            lastCursorDom: null, // 最后光标所在的dom
            selection: null, // 选中区域内容
            selectionText: '', // 选中的文本
            selectionId: '', // 选中区域的id
            requesting: false, // 是否正在请求

            reConnectCount: 10, // 重连次数
            lastTimeArticle: '', 
        })

        const initEchart = () => {
            const chart = echarts.init(document.getElementById('newEle'));
            const option = {
                title: {
                text: 'ECharts 入门示例'
                },
                tooltip: {},
                legend: {
                data: ['销量']
                },
                xAxis: {
                data: ['衬衫', '羊毛衫', '雪纺衫', '裤子', '高跟鞋', '袜子']
                },
                yAxis: {},
                series: [
                {
                    name: '销量',
                    type: 'bar',
                    data: [5, 20, 36, 10, 10, 20]
                }
                ]
            };

            chart.setOption(option);
        }

        const initEditor = (text) => {
            // 编辑器配置
            const eConfig = {
                ...editorConfig,
                onChange(editor) {
                    // 当问数功能开启时，不响应
                    const container = document.querySelector('#askQuestion')
                    if (container) {
                        return false
                    }
                    
                    edit()
                    if (editor.selection) {
                        state.selection = editor.selection
                    }
                }
            }
            
            editor = createEditor({
                selector: '#editor-container',
                html: text,
                config: eConfig,
                mode: 'simple', // or 'simple' 'default'
            })
    
            const toolbar = createToolbar({
                editor,
                selector: '#toolbar-container',
                config: toolbarConfig,
                mode: 'default',
            })
            bindAIWrite()
        }

        // 编辑内容时，更新树
        const edit = () => {
            // 当删除整段落时，选中的内容就是段落元素了，所以存在不用获取parentNode
            const anchorLine = document.getSelection().anchorNode.parentNode.closest('[data-slate-node="element"]') || document.getSelection().anchorNode.closest('[data-slate-node="element"]')
            const params = getPrevDom(anchorLine)
            const newText = document.getSelection().anchorNode.textContent
            
            console.log(params)
            // 无内容时，不执行
            if (!params) {
                return
            }
            if (params.line < 0) {
                return
            }
            updateT(params.id, {
                type: 'replaceLine',
                text: newText,
                index: params.line,
            })

            const chatId = Number(sessionStorage.getItem('chatId'))
            saveDoc(chatId)
        }

        // 监听AI写作按钮
        const bindAIWrite = () => {
            const el = document.querySelectorAll('[data-slate-node="element"]')
            el.forEach(ele => {
                ele.onclick = (e) => {
                    // 只有点击标题（的按钮），才会有AI写作
                    const titleType = ['h1', 'h2', 'h3', 'h4', 'h5', 'h6']
                    const isTitle = titleType.includes(e.target.tagName.toLocaleLowerCase())
                    if (isTitle) {
                        const isRequesting = store.getters.sseRequesting
                        if (isRequesting) {
                            ElMessage('AI生成中，请稍后')
                            return
                        }
                        
                        // 隐藏按钮
                        e.target.setAttribute('class', 'hide-ai-btn')
                        // 发送请求
                        AIWrite({
                            id: state.selectionId,
                            type: 'gen',
                            text: state.selectionText,
                        })
                    }
                }
            })
        }

        const AIWrite = ({ id, type, text, add_on = '', history = [] }) => {
            const data = JSON.parse(localStorage.getItem('articleInfo'))
            const article = data.article.response
            const chatNo = data.article.chatNo

            const d = {
                clientId: state.clientId,
                modelId: state.modelId,
                chatNo,
                id,
                text,
                type,
                article,
                add_on,
                history,
            }
            let param = {
                url: '/api/chat/doc/write',
                method: 'post',
                body: d
            }
            state.sse = new sseService(param, processData, openCallback, closeCallback)
            state.sse.send()
        }
        const processData = (evt) => {
            const cQuery = localStorage.getItem('chatQuery')
            const chatQuery = cQuery && JSON.parse(cQuery)
            const data = JSON.parse(evt.data)
            mainText(data)
        }
        const openCallback = (response) => {
            if(response.status != 200){
                //接口报错 清除提示语
                ElMessage.info('网络繁忙，请稍后重试')
            }
        }
        const closeCallback = () => {}
        const rebuildRich = () => {
            const chatId = Number(sessionStorage.getItem('chatId'))
            saveDoc(chatId)

            editor.destroy()
            initTreeData()
            nextTick(() => {
                initGraph()
            })
        }

        const mountAskQ = (type, add_on) => {
            // 插入新的div
            const newId = 'askQuestion'
            // const target = getChooseDom(editor)
            const target = state.lastCursorDom
            const newEle = newDom(newId)
            mountDom(newEle, target)

            let comp
            if (type === 'cus') {
                comp = () => import('./chatInDoc.vue')
            }
            else {
                comp = () => import('./askQuestion.vue')
            }

            // 挂载组件到div
            let config = {
                eleId: newId,
                component: comp,
                AIType: type,
                insert: (targetId, text) => {
                    const askQContent = store.getters.askQContent
                    console.log(askQContent)
                    mainText(askQContent, {
                        needInsert: true,
                        text,
                    })
                },
                replaceText: (targetId, text) => {
                    const oldText = state.selectionText.trim()
                    updateT(targetId, {
                        type: 'replace',
                        oldText,
                        text,
                    })

                    rebuildRich()
                },
                send: (text, history) => {
                    AIWrite({
                        id: state.selectionId,
                        type,
                        text: state.selectionText,
                        add_on: add_on || text,
                        history,
                    })
                    store.commit("doc/setSseRequesting", true)
                    store.commit("doc/setAskQContent", null) // 重置
                },
                destroyCallback: (targetId, text) => {
                    enabledOutsidePointerEvents()
                    state.askQuestionShow = false
                }
            }
         
            insertDom(config)

            // 组件挂载完成后，禁止外部区域点击操作
            disabledOutsidePointerEvents()

            // 更新状态
            state.askQuestionShow = true
        }
        // 禁止问数容器之外，区域点击操作
        const disabledOutsidePointerEvents = () => {
            // 滑动到中间位置
            setTimeout(() => {
                const scrollEle = document.getElementById('editor-container')
                const ele = document.getElementById('askQuestion')
                scrollToCenter(scrollEle, ele)
            }, 100)
    
            // 禁止外部区域点击操作
            const editorContainer = document.getElementById('editor-container')
            editorContainer.style.pointerEvents = 'none'
            editorContainer.style.userSelect = 'none'

            const style = document.createElement('style')
            style.id = 'disable-pointer-events-after';
            style.textContent = `
            #editor-container h2::after,
            #editor-container h3::after,
            #editor-container h4::after {
                pointer-events: none !important;
            }
            `
            document.head.appendChild(style)
        }

        // 允许问数容器之外，区域点击操作
        const enabledOutsidePointerEvents = () => {
            const editorContainer = document.getElementById('editor-container')
            editorContainer.style.pointerEvents = 'auto'
            editorContainer.style.userSelect = 'auto'

            const existingStyle = document.getElementById('disable-pointer-events-after');
            if (existingStyle) {
                existingStyle.remove();
            }
        }

        //问数记录
        const handleRecord = ()=>{
                // modal({
                //     component: () => import('./recordList.vue')
                // })
                state.visible = true
                console.log(state.visible,'33')
                
        }

        // 当问数功能开启时，鼠标点击是否落在问数容器外
        const isOpenBoxAndClickOutBox = (e) => {
            // 获取是否打开了问数容器元素
            if (!state.askQuestionShow) {
                return false
            }

            // 获取点击位置的元素
            const clickTarget = e.target
            
            // 判断点击元素是否在问数容器外
            const isOutContainer = clickTarget.closest('#askQuestion') === null
            
            return isOutContainer
        }
        // 左键点击
        const leftClick = (e) => {
            // 当问数功能开启时，鼠标点击是否落在问数容器外，落在外部则不响应
            const isClickOutBox = isOpenBoxAndClickOutBox(e)
            if (isClickOutBox) {
                e.preventDefault()
                e.stopPropagation() // 阻止事件冒泡
                return false
            }
            
            const ischoose = isChoose(editor)
            if (!ischoose) {
                e.preventDefault()
                leftClickEvent = e
                state.rightMenuShow = false
            }
        }
        // 右键点击，展示菜单
        const showMenu = (e) => {
            // 当问数功能开启时，鼠标点击是否落在问数容器外，落在外部则不响应
            const isClickOutBox = isOpenBoxAndClickOutBox(e)
            if (isClickOutBox) {
                e.preventDefault()
                e.stopPropagation() // 阻止事件冒泡
                return false
            }

            const isInAskQuestion = e.target.closest('[id="askQuestion"]')
            if (isInAskQuestion) {
                return
            }
            e.preventDefault()
            state.rightMenuShow = true
            state.rightMenuStyle.left = e.pageX + 'px'
            state.rightMenuStyle.top = e.pageY + 'px'
        }
        // 鼠标选择后抬起
        const mouseup = (e) => {
            // 点击落在文本、元素中时，则认为落在editor范围内
            const isInEditor = e.target.closest('[data-slate-node="element"]')
            // console.log(e, isInEditor)
            if (!isInEditor) {
                return
            }

            const ischoose = isChoose(editor)
            const isLeftMouseUp = e.button === 0
            // 左键
            if (isLeftMouseUp && ischoose) {
                showMenu(e)
            } else {
                state.selection = null
            }

            // 记录选中的文本内容
            state.selectionText = getChooseText(editor)

            // selectionId
            const titleTag = ['h1', 'h2', 'h3', 'h4', 'h5', 'h6']
            const isTitle = titleTag.includes(e.target.tagName.toLocaleLowerCase())
            state.lastCursorDom = e.target.closest('[data-slate-node="element"]')
            state.selectionId = getMarkId(state.lastCursorDom)
        }

        // 选中右键菜单
        const chooseMenu = (title) => {
            if (state.selection) {
                editor.select(state.selection)
            }
            const ele = document.getElementById('askQuestion')
            if (!ele) {
                let type = ''
                switch (title) {
                    case '问数': type = 'qa'; mountAskQ(type); break;
                    case '续写': type = 'con'; mountAskQ(type); break;
                    case '缩短篇幅': type = 'shk'; mountAskQ(type); break;
                    case '扩写篇幅': type = 'exp'; mountAskQ(type); break;
                    // case '润色': type = 'mod'; break;
                    case '口语化': type = 'mod'; mountAskQ(type, title); break;
                    case '更活泼': type = 'mod'; mountAskQ(type, title); break;
                    case '更正式': type = 'mod'; mountAskQ(type, title); break;
                    case '党政风': type = 'mod'; mountAskQ(type, title); break;
                    case '提问': type = 'cus'; mountAskQ(type); break;
                }
                if (type) {
                    // 给选中的文字背景色
                    const targetDom = state.lastCursorDom?.children?.[1]?.querySelectorAll('span')?.[0]?.querySelectorAll('span')?.[0]
                    printBg(targetDom)
                }
            } else {
                ElMessage('请先关闭当前插入框')
            }
            if (title !== '润色') {
                state.rightMenuShow = false
            }
            return ''
        }

        // 给选中的文字背景色
        const printBg = (targetDom) => {
            if (!targetDom) {
                return
            }
            const txt = state.selectionText
            const newTxt = targetDom?.innerText?.replace(txt, `<span class="choose-text">${txt}</span>`)
            targetDom.innerHTML = newTxt
        }

        const initTreeData = () => {
            const d = localStorage.getItem('articleInfo')
            const data = d && JSON.parse(d)
            if (!data) {
                ElMessage('请返回上级页面生成文章大纲')
                return
            }

            // 平铺数据，并将数据转换成富文本格式
            const arr = tileData(data.article.response)
            const text = toRichText(arr)
            initEditor(text)
            judgeHideBtn()
        }

        const judgeHideBtn = () => {
            const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
            const article = articleInfo?.article?.response
            if (article && article.length) {
                deepJudge(article)
            }
        }
        
        const deepJudge = (arr) => {
            arr.forEach(data => {
                const isNotEmpty = data.data.content.length !== 0
                if (isNotEmpty) {
                    hideBtn(data.data.id)
                }
                if (data.children && data.children.length) {
                    deepJudge(data.children)
                }
            })
        }
        
        // 根据段落ID，增加隐藏class
        const hideBtn = (paragraphId) => {
            const paragraphs = document.querySelectorAll('[data-slate-editor]')[0].children
            const pLen = paragraphs.length
            for (let i = 0; i < pLen; i++) {
                const dom = paragraphs[i]
                const key = dom.children[0].querySelectorAll('em')[0].innerText
                if (key === paragraphId) {
                    dom.classList.add('hide-ai-btn')
                }
            }
        }

        const mainText = (data, config = {}) => {
            const isBegin = data.code === 1
            const isEnd = data.code === 0
            const isText = Boolean(data.response)
            const isAIWrite = data?.response?.type === 'gen' // AI写作
            const isOTL = data?.response?.type === 'otl' // 生成目录

            if (isOTL) {
                sessionStorage.setItem('otlName', data.response.content)
            }

            const needInsert = config?.needInsert // 需要插入

            if (isBegin) {
                state.requesting = true
                store.commit("doc/setSseRequesting", true)
            }
            if (isEnd) {
                state.requesting = false
                store.commit("doc/setSseRequesting", false)

                // 结束之前如果是AI写作
                const isAIW = store.getters.askQContent?.response?.type === 'gen'
                const id = store.getters.askQContent?.response?.id
                const text = store.getters.askQContent?.response?.content
                // 当文章插入状态完成时，才重置
                if (isAIW && store.getters.docInserting) {
                    // AI写作推送完成时，更新树的内容
                    updateT(id, {
                        type: 'add',
                        text,
                    })
                    store.commit("doc/setDocInserting", false)
                    rebuildRich()
                }
            }

            if (isText) {
                store.commit("doc/setAskQContent", data)
                
                // AI写作
                if (isAIWrite)  {
                    store.commit("doc/setDocInserting", true)
                    
                    const lineDom = state.lastCursorDom.nextSibling
                    const idLeaf = lineDom.children[0].getElementsByTagName('em')[0].getElementsByTagName('span')[0]
                    const textLeaf = lineDom.children[1].getElementsByTagName('span')[0].getElementsByTagName('span')[0]
    
                    // 更新dom上面的内容
                    const id = data.response.id
                    const text = data.response.content
                    idLeaf.innerHTML = id
                    textLeaf.innerHTML = text
                }

                // 其他生成的内容
                if (needInsert) {
                    const lineDom = state.lastCursorDom
                    const id = data.response.id
                    const graph = data.response.graph
                    const text = config?.text || data.response.content // 使用传入的文本、或最新一条请求的响应
                    
                    // 更新树的内容
                    updateT(id, {
                        type: 'add',
                        text,
                    })

                    // 图表
                    if (graph) {
                        // 更新图形的数据，对应文章id
                        const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
                        const aId = articleInfo?.article?.chatNo
                        const graphs = JSON.parse(localStorage.getItem('graph') || "{}")

                        let matchArt = false
                        for (let articleId in graphs) {
                            // 匹配的文章ID
                            const isMatch = articleId === articleInfo?.article?.chatNo
                            if (isMatch) {
                                matchArt = true

                                // 匹配的段落ID
                                let isMatchGara = false
                                for (let graphId in graphs[articleId]) {
                                    if (graphId === id) {
                                        isMatchGara = true
                                        graphs[articleId][id].push(graph)
                                    }
                                }

                                if (!isMatchGara) {
                                    graphs[articleId][id] = [{ ...graph }]
                                }
                            } else {
                                delete graphs[articleId]
                            }
                        }

                        if (!matchArt) {
                            graphs[aId] = {}
                            graphs[aId][id] = [{ ...graph }]
                        }

                        // 完整格式
                        // {
                        //     文章ID： {
                        //         段落ID：[
                        //             ...graphJSON
                        //         ]
                        //     }
                        // }
                      
                        localStorage.setItem('graph', JSON.stringify(graphs))
                    }

                    setTimeout(() => {
                        rebuildRich()
                    }, 0)

                }
            }

        }

        const initGraph = () => {
            const graphs = JSON.parse(localStorage.getItem('graph') || "{}")
            const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
            const articleId = articleInfo?.article?.chatNo
            const data = graphs[articleId]
            if (data) {
                // 遍历段落
                // const garapraphIds = Object.keys(data)
                for (let garagraphId in data) {
                    // const index = garapraphIds.findIndex(garagraphId)

                    const gs = data[garagraphId]
                    // 遍历段落内多个图形
                    for (let i = 0; i < gs.length; i++) {
                        // 单个图形
                        const graph = gs[i]
                        // 渲染到editor
                        const garapraphDom = document.querySelectorAll('div[data-slate-editor]')[0].children
                        // 逐个段落，找出最后一个匹配id 的段落
                        const garagraphDomL = garapraphDom.length

                        let matchIndex = null
                        for (let j = 0; j < garagraphDomL; j++) {
                            const gId = garapraphDom[j].children[0].querySelectorAll('em')[0].innerText
                            const isMatch = garagraphId === gId
                            if (isMatch) {
                                matchIndex = Number(j) + i
                            }
                        }
                        const target = garapraphDom[matchIndex]

                        // 渲染时间随图形第几个递增，防止dom的挂载位置不正确导致冲突
                        setTimeout(() => {
                            mountGraph(matchIndex, target, graph)
                        }, 100 + 100 * i)
                    }

                }
            }
        }

        const mountGraph = (index, lineDom, graph) => {
            // 克隆一个富文本dom，把id和class改成图表的
            let cloneChart = lineDom.cloneNode(true)
            cloneChart.id = `w-e-element-new-chart-${new Date().getTime()}`
            const graphId = `w-e-element-new-graph-${new Date().getTime()}`
            const graphClass = `editor-graph`
            cloneChart.children[1].getElementsByTagName('span')[0].getElementsByTagName('span')[0].id = graphId
            cloneChart.children[1].getElementsByTagName('span')[0].getElementsByTagName('span')[0].class = graphClass
            cloneChart.children[1].getElementsByTagName('span')[0].getElementsByTagName('span')[0].innerHTML = ''
            // 插入
            mountDom(cloneChart, lineDom)

            // 挂载图形到dom
            let config = {
                eleId: graphId,
                showClose:true
            }
            if (graph.type === 'bar') {
                config = {
                    ...config,
                    data: {
                        ...graph,
                        barWidth: graph.x.length > 4 ? null : 80,
                    },
                    component: () => import('@/components/statistics/bar/bar.vue'),
                }
            } else if (graph.type === 'pie') {
                config = {
                    ...config,
                    data: {
                        ...dataTransToPieData(graph),
                    },
                    component: () => import('@/components/statistics/pie/pie.vue'),
                }
            }
            insertDom(config)
        }

        // 监听键盘删除操作
        const listenKeyboardDel = (e) => {
            const top = document.getElementById('editor-container').scrollTop
            if (e && (e.keyCode === 8 || e.keyCode === 46)){ // 按 Backspace Delete，滚动条保持不动
                setTimeout(() => {
                    document.getElementById('editor-container').scrollTop = top
                }, 10)
            }
        }
        const init = () => {
            initTreeData()
            nextTick(() => {
                initGraph()
            })
            window.addEventListener("keydown", listenKeyboardDel, true)
    
            //因为PC可以账号在多个电脑同时登录；使用随机数区分
            state.clientId = localStorage.getItem('username')+'_pc_' + String(Math.random() * 10000000).slice(0, 6)
            sessionStorage.setItem('clientId', state.clientId)
    
            const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
            state.modelId = Number(chatQuery.modelData.id)
        }

        onMounted(() => {
            init()
        })

        onBeforeUnmount(() => {
            window.removeEventListener("keydown", listenKeyboardDel, true)
        })

        return {
            initEchart,
            handleRecord,
            rebuildRich,
            mountAskQ,
            mainText,
            leftClick,
            showMenu,
            mouseup,
            chooseMenu,
            processData,
            ...toRefs(state),
        }
    }
}
</script>

 <style lang="scss" scoped>
 #editor—wrapper {
    padding: 20px;
    width: 1038px;
    box-sizing: border-box;
    background: #FFF;
    overflow: hidden;
    border-radius: 8px;
    margin: 16px;
    position: relative;
}
#toolbar-container {
    border-bottom: 1px solid #ccc;
    position: relative;
}
:deep #editor-container {
    position: relative;
    height: calc(100vh - 182px);
    overflow: auto;
    [data-slate-editor] > * {
    }
    [data-slate-editor] {
        & > h1,
        & > h2,
        & > h3,
        & > h4 {
            pointer-events: none;
            position: relative;
            width: max-content;
            display: flex;
            align-items: center;
            &.hide-ai-btn::after {
                // cursor: not-allowed;
                display: none;
            }
        }
        // & > h1::after,
        & > h2::after,
        & > h3::after,
        & > h4::after {
            content: "AI写作";
            width: 94px;
            padding: 0 10px 0 34px;
            box-sizing: border-box;

            color: rgba(1, 104, 251, 1);
            line-height: 28px;
            border-radius: 4px;
            border: 1px solid rgba(1, 104, 251, 1);


            background: url('@/assets/img/aiDoc/bot.png') no-repeat;
            background-size: 20px 20px;
            background-color: rgba(227,238,255,0.51);
            background-position: 10px center;

            font-size: 16px;
            cursor: pointer;
            pointer-events: auto;
        }
    }
}

#newEle {
    width: 100%;
    height: 300px;
}
:deep .w-e-text-container{
    em{
        display: none
    }
    h1 {
        width: unset !important;
        display: block !important;
        font-size: 29px;
        font-weight: 500;
        text-align: center;
    }
    h2 {
        font-size: 21px;
        font-weight: 500;
        font-family: SimHei, "微软雅黑" !important;
        // > span:first-of-type {
        //     text-indent: 42px;
        // }
    }
    h3 {
        font-size: 21px;
        font-weight: 400;
        font-family: KaiTi, "楷体" !important;
        // > span:first-of-type {
        //     text-indent: 42px;
        // }
    }
    h4 {
        font-size: 21px;
        font-weight: 400;
    }
    p {
        font-size: 21px;
        text-indent: 42px;
        // font-weight: 400;
        font-family: FangSong, "宋体" !important;
    }
}
.record{
    position:absolute;
    right: 0px;
    top:10px;
    z-index: 1;
    width: 100px;
    cursor: pointer;
    img{
        width: 14px;
        margin-right: 4px;
    }
}
:deep .w-e-hover-bar {
    padding: 0;
    .w-e-bar-item {
        padding: 0;
        &:first-of-type {
            button {
                font-weight: 500;
            }
        }
        button {
            min-width: 170px;
            width: 100%;
            justify-content: space-between;
            display: flex;
            position: relative;
            svg {
                display: absolute;
                top: 50%;
                right: 0;
                transform: rotate(-90deg);
                width: 20px;
            }
        }
        .w-e-select-list {
            left: calc(100% + 8px);
            top: 4px;
            margin-top: 0;
        }
    }
    display: block;
}
:deep .w-e-select-list {
    z-index: 2;
}
.right-menu {
    position: fixed;
    z-index: 99;
}
:deep div[eleid|="w-e-element-new-graph"] {
    padding: 0 100px !important;
    width: 100% !important;
    height: 400px !important;
    // > *:first-child {
    //     width: 100% !important;
    //     height: 500px !important;
    // }
}
:deep .choose-text {
    background: rgb(179, 215, 254);
}
</style>