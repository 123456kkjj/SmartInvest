<template>
  <div class="general-model-box">
    <div class="general-model-left" :style="{height:clientHeight}">
        <div class="g-text-center" v-if="!isNoBrandEnv">
            <img class="wangdao-logo" :src="getBrandLogoUrl" v-if="getBrandLogoUrl" />
            <div class="tit" v-else>{{ getBrandName }}</div>
        </div>       
        <div class="rowFlex" style="margin: 0 28px;" :class="isNoBrandEnv && 'g-m-t-40'">
            <div class="dialogue-btn rowFlex w-full" @click="toTalk">
                <el-icon class="g-m-r-4" size="16" color="#000"><Plus /></el-icon>
                新建对话
            </div>
            <!-- <div class="dialogue-btn rowFlex" @click="router.push('/modelTalkSingle')">
                <el-icon class="g-m-r-4" size="16" color="#000"><ChatLineRound /></el-icon>
                模型
            </div>
            <div class="dialogue-btn rowFlex" :class="isLawEnv && 'w-full'" @click="toTalk">
                <el-icon class="g-m-r-4" size="16" color="#000"><Plus /></el-icon>
                新建对话
            </div> -->
        </div>
        <div class="history-dialogue">
            <div class="history-header rowFlex">
                <el-tabs v-model="activeName" class="demo-tabs" :class="isLaw? 'law-tabs' :''">
                    <el-tab-pane label="历史对话" name="first" :style="{height:historyListHeight}"></el-tab-pane>
                    <el-tab-pane label="推荐对话" name="second" :style="{height:historyListHeight}" v-if="!isSingleModelTalk"></el-tab-pane>
                </el-tabs>
                <div v-if="isLaw" class="switch-btn rowFlex" @click="swtichknow">
                    <img class="toggle" src="~@/assets/img/wangdaomodel/lawSwitch.png" />
                    <template v-if="isKnow">知识库</template>
                    <template v-else>对话窗口</template>
                </div>

            </div>
            <div class="history-list">
                <template v-if="activeName == 'first'">
                    <div class="dialogue-item rowFlex" v-for="(item, index) in dialogueData" :key="item.chatNo" @click="checkHistoryDetail(item.chatNo, index)" :title="item.question">
                        <el-icon><CopyDocument /></el-icon>
                        <div class="dialogue-item-cont" style="width:184px;margin-right:8px">{{ item.question }}</div>
                        <el-icon style="cursor: pointer;" @click.stop="handleDelete(item, index)"><Delete /></el-icon>
                    </div>
                </template>
                <template v-else-if="activeName == 'second'">
                    <div class="dialogue-item rowFlex" v-for="(item,index) in defaultModelData.faqList" :key="index" @click="goChat(item)" :title="item">
                        <el-icon><CopyDocument /></el-icon>
                        <div class="dialogue-item-cont">{{ item }}</div>
                    </div>
                </template>
            </div>
        </div>
        
    </div>
    <div class="general-model-right columnFlex">
       <Header :name="getModelName" @stopTTS="stopTTS"></Header>
       <div class="right-content" id="rightContent">
            <knowledge v-if="isLaw && !isKnow" :modelId="defaultModelData.id"></knowledge>
            <slot v-else></slot>
       </div>
    </div>
  </div>
</template>

<script>
import { toRefs, reactive, onMounted,watch, nextTick, computed, onBeforeMount  } from 'vue'
import { useRouter,useRoute } from 'vue-router'
import { Plus,CopyDocument,Tools,Delete} from '@element-plus/icons-vue'
import Header from './Header.vue'
import knowledge from '../knowledge/index.vue'
import { getModelList,deleteObj } from '../service/api'
import { ElMessageBox,ElMessage} from "element-plus"
import { isNoBrandEnv, getBrandLogoUrl, getBrandName } from '@/utils/env'
import store from '@/store'
export default {
    components:{
        Plus,
        Header,
        // Tools,
        CopyDocument,
        Delete,
        knowledge
    },
    props:{
        dialogueData:{
            type:Array
        },
        
        defaultModelData:{
            type:Object,
        },
        inputText:{
            type:String
        },
        exampleChat:{
            type:Function
        },
        getHistoryList:{
            type:Function
        },
        checkList: {
            type:Array
        },
        logo: {
            type: String,
            default: 'grg',
        },
        isChating: {
            type: Boolean,
        },
        isSingleModelTalk: {
            type: Boolean,
        },
        newConversationCB: {
            type: Function
        }
    },
    setup(props,{emit}){
        const router = useRouter()
        const route= useRoute()
        const state = reactive({
            activeName:'first',
            btnDisabled:false,
            clientHeight:'500px',
            historyListHeight:'500px',
            isKnow: true,
            page: {
                chatHistoryIndex: -1,
                singleModelTalkTitle: '',
            }
        })


        const isLawEnv = computed(() => {
            const extend = ['law', 'lawCopLogin', 'oa', 'huadu']
            const isLaw = extend.includes(process.env.VUE_APP_MODE)
            return isLaw
        })
        const goChat = (item) => {
            judgeToChatTab()
            if (props.isChating) {
                ElMessage.warning('正在返回答案中')
                return
            }
            
            stopTTS()
            if(router.currentRoute.value.fullPath == '/modelCardList'){
                const query = {
                    inputText:item,
                    chatNo:props.defaultModelData.id,
                    modelData: props.defaultModelData,
                    konwset: props.defaultModelData.faqMap
                }
                toModelTalk(query)
            }else{
                emit('update:inputText',item)
                emit('update:checkList',props.defaultModelData.faqMap[item].split(","))
                emit('exampleChat',item)
            }
        }

        const toModelTalk = (query, isNewTalk = false) => {
            localStorage.setItem('chatQuery', JSON.stringify(query))
            emit('chatQueryChange',query, isNewTalk)

            if (props.isSingleModelTalk) {
                router.push({path:'/modelTalkSingle', query: { ...route.query } })
            }
            else {
                router.push({path:'/modelTalk', query: { ...route.query } })
            }
        }

        const judgeToChatTab = () => {
            if (!state.isKnow) {
                swtichknow()
            }
        }
        const checkHistoryDetail = (id, index) => {
            judgeToChatTab()
            if (props.isChating) {
                ElMessage.warning('正在返回答案中')
                return
            }
            state.page.chatHistoryIndex = index
            stopTTS()
            const query = {
                chatNo: id,
                modelData: props.defaultModelData
            }
            toModelTalk(query)
        }
        //获取默认模型
        //获取列表信息接口
        const getList = () =>{
            getModelList().then(res => {
                res.data.forEach((item,index)=>{
                    if(item.defaultKey){
                        const query = {
                            modelData: item
                        }
                        toModelTalk(query)
                    }
                })
            })
        }
        // 停止语音输入
        const stopASR = () => {
            emit('stopASR')
        }
        // 停止TTS
        const stopTTS = () => {
            emit('stopTTS')
        }
        const toHelper = () => {
            stopTTS()
            router.push('/modelCardList')
        }
        const toTalk = ()=>{
            // 停止当前监听
            stopASR()
            stopTTS()

            if (props.newConversationCB) {
                const { isNeedReturn } = props.newConversationCB()
                if (isNeedReturn) {
                    return
                }
            }

            // 判断是否需要进入模型对话页面
            const isNeedToSingle = judgeToSingleTalk()
            if (isNeedToSingle) {
                router.push('/modelTalkSingle')
                return
            }

            // 停止当前对话，且重新新建一个新对话
            newConversation()
        }
        const newConversation = () => {
            // 重新新建一个新对话
            state.isKnow = true
            const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
            if(chatQuery && chatQuery.modelData){
                const query = {
                    modelData: props.defaultModelData
                }
                toModelTalk(query, true)
            }else{
                getList()
            }
            //新建对话 根据route中chatNo做一个区分
            //没有chatNo是新建对话之后，再新建一个
            //有chatNo是从历史对话直接新建对话
            const cQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
            if(cQuery.chatNo){
                emit('addChat')
            }else{
                emit('addChat', true)
            }
        }
        const judgeToSingleTalk = () => {
            const isNeedToPath = ['/modelCardList', '/modelindex']
            const isNeed = isNeedToPath.includes(route.path)
            return isNeed
        }
        const getModelName = computed(() => {
            let name = ''
            const defaultModelName = props.defaultModelData?.modelName
            const isCardListPage = router.currentRoute.value.fullPath == '/modelCardList'
            const isSingleModelTalk = router.currentRoute.value.fullPath == '/modelTalkSingle'
            if (isCardListPage) {
                name = isNoBrandEnv.value ? '助手超市' : getBrandName.value + '助手超市'
            }
            else if (isSingleModelTalk) {
                name = state.page.singleModelTalkTitle
            }
            else if (defaultModelName) {
                name = defaultModelName
            }
            else {
                name = '通用大模型'
            }
            return name
        })
        //删除历史对话
        const handleDelete = (item, index)=>{
            if (props.isChating) {
                ElMessage.warning('正在返回答案中')
                return false
            }

            stopASR()
            stopTTS()
            ElMessageBox.confirm('确定删除历史对话吗', "提示").then(() => {
                deleteObj(item.chatNo).then((res)=>{
                    emit('getHistoryList',props.defaultModelData.id)
                    ElMessage.success('删除成功')

                    // （删除的是激活下标的）新建一个新对话
                    const isActiveIndex = index == state.page.chatHistoryIndex
                    if (isActiveIndex) {
                        toTalk()
                        state.page.chatHistoryIndex = -1
                    }
                })
            })
        }
        // 初始化容器高度
        const initContentStyle = () => {
            setTimeout(() => {
                setContentH()
            }, 300)
            window.addEventListener('resize', () => {
                setContentH()
            })
        }
        const isLaw = computed(() => {
            if(props.defaultModelData.modelType == 5){
                return true
            }else{
                return false
            }
        })
        const setContentH = () => {
            const clientH = document.body.clientHeight
            const leftOtherContentH = 210
            state.clientHeight = clientH +'px'
            state.historyListHeight = (clientH - leftOtherContentH)+'px'
        }
        const swtichknow = () => {
            state.isKnow = !state.isKnow

            if (!state.isKnow) {
                stopASR()
                stopTTS()
            }
        }
        
        onBeforeMount(() => {
            store.dispatch('dict/getDict', ['default_model_talk_single_title']).then(res => {
                state.page.singleModelTalkTitle = res?.[0]?.[0]?.value
            })
        })
        onMounted(()=>{
            initContentStyle()
        })
        return {
            isLaw,
            route,
            router,
            toTalk,
            swtichknow,
            handleDelete,
            checkHistoryDetail,
            ...toRefs(state),
            goChat,
            isLawEnv,
            toHelper,
            getModelName,
            isNoBrandEnv,
            getBrandLogoUrl,
            getBrandName,
        }
    }
}
</script>

<style lang="scss" scoped>
.demo-tabs {
    flex: 1;
}
:deep .el-tabs__nav-scroll{
    //width: 60%!important;
    margin: 0 auto!important;
    display: flex;
    justify-content: center;
}
.law-tabs{
    width: 130px;
    flex: none;
    :deep .el-tabs__nav-scroll{
        display: block;
    }
    :deep(.el-tabs__item){
        padding: 0 8px;
    }
}
:deep(.el-tabs__content){
    display: none;
}
.general-model-box {
   // min-width: 1400px;
    width: 100%;
    // height: 100%;
    display: flex;
    background: #F3F6F9;
    overflow: hidden;
    background-image: url('@/assets/img/wangdaomodel/model-talk-bg.png');
    background-size: cover;
    
    :deep .el-tabs__item {
        font-family: PingFangSC-Regular, PingFang SC;
        font-weight: 400;
        color: #333333;
    }
    :deep .el-tabs__nav .is-active {
        color: #fff !important;
    }
    :deep .el-tabs__active-bar {
        height: 3px;
        background-color: #fff;
    }
.general-model-left {
    width: 282px;
    background: url(~@/assets/img/wangdaomodel/left_bg.png) no-repeat;
    background-size: 100% 100%;
    .history-dialogue {
        margin-top: 24px;
        height: calc(100% - 170px);
    }
    .header{
        width:174px;
        height:30px;
        background: red;
    }
    .wangdao-logo{
        width: 220px;
        margin: 24px 0;
    }
    .dialogue-btn {
        width: 100px;
        height: 36px;
        background: rgba(255,255,255,0.5);
        box-shadow: 0px 2px 4px 0px rgba(0,0,0,0.1);
        border-radius: 2px;
        border: 1px solid #FFFFFF;
        backdrop-filter: blur(6px);
        text-align: center;
        justify-content: center;
        cursor: pointer;
        &+.dialogue-btn {
            margin-left: 20px;
        }
    }
    .switch-btn{
        width: 78px;
        font-size: 15px;
        color: #0068FB;
        cursor: pointer;
        .toggle{
            width: 20px;
            height: 20px;
            margin-right:2px;
        }
    }
    .history-list{
        height: calc(100% - 40px);
        width: 100%;
        margin-top: 10px;
        overflow-y: scroll;
    }
    .history-header{
        padding: 0 17px;
        //width: 100%;
        width: calc(100% - 34px);
        height: 30px;
        //border-bottom: 1px solid #fff;
        font-size: 16px;
        text-align: center;
        line-height: 24px;
        margin-top: 50px;
        justify-content: space-between;
        color: #fff;
    }
    .dialogue-item {
        height: 44px;
        width: 238px;
        margin-bottom: 10px;
        background: rgba(255,255,255,0.3);
        border-radius: 2px;
        margin-left: 14px;
        margin-right: 18px;
        padding-left: 10px;
        font-size: 15px;
        cursor: pointer;
        .dialogue-item-cont{
            cursor: pointer;
            width: 210px;
            overflow: hidden; //超出隐藏
            text-overflow: ellipsis; //设置超出部分以省略号展示
            white-space: nowrap;
            -webkit-box-orient: vertical; //伸缩盒弹性盒子的排列方式
            margin-left: 8px;
        }
    }
}
    .general-model-right {
        width: calc(100% - 282px);
        // min-width: 1050px;
        height: 100%;
        justify-content: center;
        align-items: center;
        .right-content {
            width: 100%;
            height: calc(100vh - 48px);
            overflow: hidden;
            // overflow-y: auto;
        }
        
        
    }

}
.tit {
    margin-top: 30px;
    margin-bottom: 30px;
    min-width: 180px;
	font-weight: 500;
}
</style>