<template>
  <ModelLayout :dialogueData="dialogueData" :defaultModelData="defaultModelData" v-model:inputText="inputText" @getHistoryList="getHistoryList">
    <div class="box">
        <div class="model-talk-index-box">
            <!--模型欢迎语-->
            <Title :defaultModelData="defaultModelData" />
            <div style="font-size:15px;padding:32px 0 24px 38px" v-if="modelcateData.length>0">行业大模型</div>
            <!--卡片大模型-->
            <Card v-model:cardData="modelcateData" style="margin-left:38px;align-items:flex-start"  v-if="modelcateData.length>0" />
            <!--输入框-->
            <div class="chat-footer">
                <el-input type="textarea" :rows="3" v-model="inputText" @keyup.enter="goGeneralModel(inputText)"></el-input>
                <el-button class="submitBtn" :disabled="btnDisabled" type="primary" style="margin: 0 10px" @click="goGeneralModel(inputText)">发送</el-button>
            </div>
        </div>
    </div>
  </ModelLayout>
</template>

<script>
import { toRefs, reactive, watch, onBeforeMount, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import ModelLayout from '../component/modelLayout.vue'
import Title from '../component/title.vue'
import Card from '../component/card.vue'
import { getModelList,getHistoryRecord } from '../service/api'

export default {
    components:{
        ModelLayout,
        Title,
        Card
    },
    setup(){
        const router = useRouter()
        const route = useRoute()
        const state = reactive({
            activeName:'first',
            dialogueData:[],
            modelcateData:[],
            isShow:true,
            inputText:'',
            btnDisabled:false,
            defaultModelData:{}
        })
 
        const goGeneralModel = (text) => {
            if(state.defaultModelData.useType == 1) {
                const query = {
                    modelData: state.defaultModelData,
                    inputText:text
                }
                localStorage.setItem('chatQuery', JSON.stringify(query))
                router.push({path:'/modelTalk'})
            }else if(state.defaultModelData.useType == 2) {
                window.open(state.defaultModelData.modelUrl)
            }
        }
    
        
        watch(
            () => route.query,(val) => {
                checkDefaultModel()             
            },
            () => state.modelcateData,(val) => {
                console.log('----',val)           
            },
        ); 


        //获取列表信息接口
        const getList = () =>{
            getModelList().then(res => {
                console.log(res)
                res.data.forEach((item,index)=>{
                    if(item.defaultKey){
                        state.defaultModelData = item 
                        getHistoryList(item.id)                      
                    }
                    if(item.showKey){
                        state.modelcateData.push(item)
                    }
                })
            })
        }

        //获取历史问题
        const getHistoryList = (id) =>{
            getHistoryRecord(id).then(res=>{
                state.dialogueData = res.data
            })
        }
        //判断是否是默认大模型
        const checkDefaultModel = ()=>{
            state.modelcateData = []
            if(route.query.modelData){
                console.log('route.query', route.query, JSON.parse(route.query.modelData)
                );
                state.defaultModelData = JSON.parse(route.query.modelData)
                getHistoryList(state.defaultModelData.id)
            }else{
                getList()
            }
        }
       onBeforeMount(()=>{
            checkDefaultModel()
       })

        return {
            router,
            getHistoryList,
            ...toRefs(state),
            goGeneralModel,
            
        }
    }
}
</script>

 <style lang="scss" scoped>
 .box {
    width: 100%;
    height: calc(100vh - 60px);
    overflow: hidden;
    overflow-y: auto;
 }

.model-talk-index-box {
    margin:0 auto;
    width: 930px;
    .chat-footer{
        padding: 0 0 50px;
        width: 882px;
        margin: 0 auto;
        margin-left: 36px;
        backdrop-filter: blur(10px);
        height: 80px;
        padding-left: 54px;
        // background: #F3F6F9;
        // background-image: url('@/assets/img/wangdaomodel/model-talk-bg.png');
        // background-size: cover;
        position: fixed;
        bottom: 0;
        .el-textarea__inner {
            padding-right: 80px;
        }
    }
    .submitBtn {
        position: absolute;
        right: 15px;
        top: 25%;
    }
}
</style>