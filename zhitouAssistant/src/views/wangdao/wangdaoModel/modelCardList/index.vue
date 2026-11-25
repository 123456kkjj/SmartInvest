<template>
  <ModelLayout :dialogueData="dialogueData" :modelId="defaultModelData.id" :defaultModelData="defaultModelData">
    <div class="content">
        <div style="font-size:20px;padding:32px 0 24px 38px" v-if="modelcateData.length>0">{{ isNoBrandEnv ? '助手超市' : getBrandName + '助手超市' }}</div>
        <!--卡片大模型-->
        <Card v-model:cardData="modelcateData" no-background  v-if="modelcateData.length>0"/>
    </div>
  </ModelLayout>
</template>

<script>
import { toRefs, reactive, watch, onBeforeMount } from 'vue'
import { useRouter } from 'vue-router'
import ModelLayout from '../component/modelLayout.vue'
import Card from '../component/card.vue'
import { getModelList } from '../service/api'
import { getHistoryRecord } from '../service/api'
import { useRoute } from 'vue-router'
import { isNoBrandEnv, getBrandName } from '@/utils/env'
export default {
    components:{
        ModelLayout,
        Card,
    },
    setup(){
        const router = useRouter()
        const route = useRoute()
        const state = reactive({
            dialogueData:[],
            modelcateData:[],
            isShow:true,
            defaultModelData:{}
        })
        //获取列表信息接口
        const getList = () =>{
            getModelList().then(res => {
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
       onBeforeMount(()=>{
             getList()
       })
        return {
            router,
            ...toRefs(state),
            isNoBrandEnv,
            getBrandName,
        }
    }
}
</script>

 <style lang="scss" scoped>
.content {
    margin: 0 auto;
    width: max-content;
}
.card-content {
    margin-left:18px;height:auto;background:none
}
</style>