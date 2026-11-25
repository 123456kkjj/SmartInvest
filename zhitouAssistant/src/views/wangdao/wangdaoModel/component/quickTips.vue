<template>
<div style="font-size:15px;padding:32px 0 24px 38px">{{tipsName}}</div>
  <div class="tips rowFlex">
    <div v-for="(item,index) in tipsData" :key="index" @click="goChat(item)" class="tips-item" :title="item">
        {{item}}
    </div>
</div>
</template>

<script>
import { useRouter } from 'vue-router'
export default {
    props:{
        tipsData:{
            type:Array
        },
        tipsName:{
            type:String
        },
        inputText:{
            type:String
        }
    },
    setup(props,{emit}){
        const router = useRouter()
         const goChat = (item) => {
            emit('update:inputText',item)
        }
        return{
            router,
            goChat
        }
    }
}
</script>

<style lang="scss" scoped>
.tips{
    padding: 0 16px;
    flex-wrap: wrap;
    width: calc(100% - 50px);
    margin-left:10px;
    height: 96px;
    overflow: scroll;
    .tips-item{
        width: 250px;
        height: 34px;
        background: rgba(255,255,255,0.5);
        border-radius: 2px;
        border: 1px solid #FFFFFF;
        text-align: center;
        line-height: 36px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        cursor: pointer;
        margin:0 12px 12px 12px;
        padding: 0 6px;
    }
}
</style>