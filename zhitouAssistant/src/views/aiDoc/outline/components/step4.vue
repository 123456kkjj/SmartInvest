<template>
    <div class="container g-flex g-flex-row-center h-full ">
        <div class="mindmap-content">
            <outline ref="mindmap" showAbstract :abstractInfo="data" :data="page.outlineTree" @regenerateOutline="regenerateOutline"></outline>
        </div>

        <div class="footer">
            <el-button @click="$emit('prevStep')">上一步</el-button>
            <el-button type="primary" @click="nextStep" :loading="page.loading">下一步</el-button>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, onBeforeMount, onMounted, reactive, ref, toRefs, watch } from 'vue'
import outline from './outline/index.vue'
import { useRouter } from 'vue-router'
import { completionId ,toTreeData2,toTreeData22,tileData,extractMarkdownOutline,toElTreeData } from '@/views/aiDoc/docEditor/service/editor.js'
import { DifyStepApiKey } from '@/utils/header'
import { chatMessages } from './service/messages'
import { ElMessageBox, ElMessage } from "element-plus"
import modal, { destroyAllModals } from '@/utils/modal'
import pageData  from './service/step3PageService'

export default defineComponent({
    name:'step4',
    props: {
        data: {
            type: Object,
            default: () => {}
        },
    },
    components: {
        outline,
        // docLayout,
    },
    setup(prop, {emit}) {
        const router = useRouter()
        const mindmap = ref()
        const state = reactive({
            form: {
                outline: [],
                conversationId:'',
                messageId:'',
                agentUser:'',
                summary:'',
            },
            page: {
                loading: false,
                outlineTree: {},
            },
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
        }, { deep: true })
        
        const nextStep = () => {
            // 更新树形数据，到form表单中
            const mapData = mindmap.value.getMapData().root
            const treeData = completionId([mapData], 'updateLabel')
            console.log(treeData)
            state.form.outline = treeData

            emit('nextStep')
        }
        const showProgress = () => {
            modal({
                title: '提示',
                time: '10000',
                tips: '生成大纲中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })
        }
        const hideProgress = () => {
            destroyAllModals()
        }
        const toOutline = (data)=>{
            // console.log('outdata---',data);
            const markdownContent = extractMarkdownOutline(data);
            // console.log('markdownContent---',markdownContent);
            let temp = toTreeData22(markdownContent);
            // console.log('outline---',temp);
            state.form.outline = temp
            initTree()
            //console.log('转化摘要',temp);
            // let oneArray = tileData(temp)
            // oneArray = oneArray.map(item =>`<p>${item.text}</p>`)
            // state.form.summary = oneArray.join('') //toRichText(oneArray)
        }
        // 调用会话id-生成大纲
        const getChatMessage = ()=>{
            let question = '生成大纲'
            let selectKey = '大纲'
            // showProgress()
            chatMessages({
                onStart: async (params) => {
                    showProgress()
                    console.log('onStart----'); 
                },
                onPending: async (data) => {
                    // console.log('onPending----',data);
                },
                onEnd: (res) => {
                    console.log('onEnd----',res.data);
                    // state.isChatting = false
                    // state.isAnswerStart = false
                    if(res.data){
                        if(res.data.status === 'succeeded') {// 执行状态:running / succeeded / failed / stopped
                            let outsData = res.data.outputs.answer;
                            toOutline(outsData)
       
                        }else if(res.data.status === 'failed'){
                            ElMessage.warning('大纲生成失败，请稍后重试')//res.data.error||
                        } else if(res.data.status === 'stopped'){
                            ElMessage.info('工作流已被手动停止')
                        }else if(res.data.status === 'running'){
                            ElMessage.warning('工作流仍在运行中，请稍后查看结果')
                        }else{
                            ElMessage.warning(`未知状态: ${res.data.status}`)
                        }
                    }else{
                        ElMessage.warning(`未知状态`)
                    }
                   hideProgress()
                },
                onError: (error) => {
                    console.log(error);
                    // ElMessage.warning('网络繁忙，请稍后重试')
                    hideProgress()
                },
                onClose: (data) => {
                    console.log('onClose----');
                    hideProgress()
                },
                config: {
                    header: DifyStepApiKey,
                    url: '/v1/chat-messages',
                    method: 'post',
                    body: {
                        response_mode: "streaming",
                        user: state.form.agentUser,
                        query: question,
                        conversation_id:state.form.conversationId,
                        inputs: {
                            "select": selectKey
                        },
                        parent_message_id:state.form.messageId,
                    }
                }
            })
        }
        const initTree = () => {
            const articleInfo = state.form.outline || []
            const tree = completionId(articleInfo, 'updateText')
            // console.log('tree---', tree);
            state.page.outlineTree = tree[0]
            // console.log(' state.page.outlineTree---', tree[0]);
            // getChatMessage()
        }
        const initData = () => {
            (state as any).form = JSON.parse(JSON.stringify(prop.data))
            
            emit('update:isChangeStep', false)
        }
        const regenerateOutline = ()=>{
            getChatMessage()
        }
        onMounted(() => {
            initData()
            setTimeout(() => {
                getChatMessage()
            }, 100)
            // initTree()
        })
        return {
            ...toRefs(state),
            mindmap,
            nextStep,
            getChatMessage,
            toOutline,
            showProgress,
            hideProgress,
            regenerateOutline,
            pageData,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    width: 100%;
    height: 100%;
    box-sizing: border-box;
}
.left-content-title{
    font-size: 16px;
    font-family: PingFang SC, PingFang SC;
    font-weight: 500;
    color: #1D212A;
    line-height: 32px;
    margin: 10px;
}
.mindmap-content{
    box-sizing: border-box;
    // margin: 20px;
    width: 100%;
    height: 100%;
    min-width: 850px;
}
.left-content{
    box-sizing: border-box;
    width: 320px;
    height: 435px;
    margin-left: 10px;
    background: linear-gradient(180deg, #E8F2FF 0%, rgba(240,244,255,0) 100%);
    border-radius: 20px 20px 20px 20px;
    color: #4E5A6A;
    line-height: 24px;
    padding: 16px;
}
.footer {
    position: fixed;
    bottom: 40px;
    left: calc(50% + 200px);
    transform: translateX(-50%);
}
</style>
