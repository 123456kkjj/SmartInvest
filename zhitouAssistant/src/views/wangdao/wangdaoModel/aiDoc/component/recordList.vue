<template>
    <!-- 提问记录 -->
    <div class="content columnFlex" v-if="visible">
        <div class="record-welcome">
            <img  src="@/assets/img/aiDoc/record-bot.png" alt="欢迎">
            <span>您好！AI助手愿您拥有美好的一天！</span>
        </div>
        <template v-for="(item,index) in records" :key="index">   
            <div class="record-content rowFlex" :style="{justifyContent: 'flex-end'}">
                <div class="answer-user">
                    {{item.writeExtras}}
                </div>
                <img src="@/assets/img/aiDoc/answer-user.png" alt="头像" style="margin-left:6px"/>
            </div>
            <div class="record-content rowFlex" :style="{justifyContent:'flex-start'}">
                <img src="@/assets/img/aiDoc/answer-bot.png" alt="头像" style="margin-right:6px"/>
                <div class="answer-bot columnFlex">
                    {{item.writeResponseParse?.response?.content || ''}}
                    <div class="pie-class" v-if="item.writeResponseParse?.response?.graph?.type === 'pie'">
                        <g-pie :data="item.pieGraph"></g-pie>
                    </div>
                    <div class="erchart-class" v-if="item.writeResponseParse?.response?.graph?.type === 'bar'">
                        <g-bar :data="item.barGraph"></g-bar>
                    </div>
                </div>
            </div>
        </template>  
        <img class="close-img" src="@/assets/img/aiDoc/close.png" alt="关闭"  @click="handleClose" style="cursor: pointer;">
    </div> 
</template>
<script>
import { toRefs,reactive, onMounted, watch } from 'vue'
import { docRecords } from '../service/api'
import { dataTransToPieData } from './service/editor'
export default {
    components:{
    },
    props:{
        visible: {
            type: Boolean,
        },
    },
    setup(props,{emit}){
       const state = reactive({           
            records: [],
       })
        watch(() => props.visible, (newVal) => {
            if (newVal) {
                getRecords()
            }
        })
        const handleClose = () => {
            emit('update:visible', false)
        }
        const getRecords = () => {
            const data = JSON.parse(localStorage.getItem('articleInfo'))
            const d = {
                chatNo: data.article.chatNo,
                writeType: 'qa'
            }
            docRecords(d).then(res => {
                state.records = res.data.map(item => {
                    item.writeResponseParse = JSON.parse(item.writeResponse)
                    const isBar = item.writeResponseParse?.response?.graph?.type === 'bar'
                    const isPie = item.writeResponseParse?.response?.graph?.type === 'pie'
                    if (isPie) {
                        item.pieGraph = {
                            ...dataTransToPieData(item.writeResponseParse?.response?.graph),
                            labelLineLength:30,
                            position:['50%','60%'],
                        }
                    }
                    if (isBar) {
                        item.barGraph = {
                            ...item.writeResponseParse?.response?.graph,
                            barWidth:16,
                        }
                    }
                })
                state.records = res.data
            })
        }
        onMounted(() =>{
            console.log(props.visible,'props.visible')
        })
        return {
            handleClose,
           ...toRefs(state) 
        }
    }
}
</script>
<style lang="scss" scoped>
.content{
    width: 358px;
    height: calc(100% - 112px);
    background: #F7FAFF;
    box-shadow: 2px 4px 24px 0px rgba(174,180,197,0.44);
    background-image: url('@/assets/img/aiDoc/record-bg.png');
    background-repeat: no-repeat;
    animation: slideInLeft 0.5s ease forwards;
    position: absolute;
    top:68px;
    right: 0;
    z-index: 3;
    padding: 12px;
    justify-content: flex-start;
    overflow-y: scroll;
}
.close-img{
    position: absolute;
    top:10px;
    right: 10px;
    z-index: 1;  

}
@keyframes slideInLeft {
    0% { transform: translateX(100%); } /* 初始位置为右侧超出视口 */
    100% { transform: translateX(0); } /* 最终位置为原点（居中）*/
}
.record-welcome{
    margin-top: 30px;
    position: relative;
    width: 156px;
    height: 54px;
    background: linear-gradient(342deg, rgba(222,131,243,0.6) 5%, rgba(248,216,255,0.6) 23%, rgba(12,83,255,0.6) 48%, rgba(135,170,255,0.6) 76%, rgba(197,214,255,0.6) 100%,);
    border-top-left-radius: 26px;
    border-top-right-radius: 26px;
    border-bottom-right-radius: 26px;
    border-image: linear-gradient(158deg, rgba(152.0000061392784, 250.60000330209732, 254.00000005960464, 1), rgba(255, 255, 255, 1), rgba(253.64602625370026, 245.97344756126404, 255, 1)) 1 1;
    font-size: 15px;
    opacity:1 ;
    font-family: Source Han Sans CN, Source Han Sans CN;
    font-weight: 400;
    color: #FFFFFF;
    line-height: 22px;
    padding: 30px 10px 10px 64px;
    margin-bottom: 16px;
   img{
        position: absolute;
        top: -22px;
        left: 10px;
        width: 60px;
        height: 60px;
    }
}
.record-content{
    justify-content: center;
    align-items: flex-start;
    margin-bottom: 16px;
    color: #4E5A6A;
    width: 100%;
    .answer-user{
        width: 264px;
        padding: 8px;
        background: rgba(1,74,251,0.8);
        color: #FFFFFF;
        line-height: 20px;
        font-size: 13px;
        border-top-left-radius: 10px;
        border-bottom-right-radius: 10px;
        border-bottom-left-radius: 10px;
    }
    .answer-bot{
        margin-top: 16px;
        width: 264px;
        padding: 8px;
        background: rgba(222,228,243,0.5);
        line-height: 20px;
        font-size: 13px;
        border-bottom-left-radius: 10px;
        border-top-right-radius: 10px;
        border-bottom-right-radius: 10px;
    }
    .pie-class{
        width:calc(100% - 20px);
        height:400px;
        margin-left:10px;
        background: #fff;
        margin-top: 10px;
    }
    .erchart-class{
        width:calc(100% - 20px);
         margin-top: 10px;
        height:300px;
        margin-left:10px;
         background: #fff
    }
}
</style>