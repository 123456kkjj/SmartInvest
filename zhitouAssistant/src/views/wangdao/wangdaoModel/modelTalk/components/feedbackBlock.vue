<template>
    <!-- 点赞点踩评价 -->
    <template v-if="evaluateType == 1">
        <el-button @click="feedback(chatItem.message, 1, chatItem.index)" :disabled="feedbackResult == true || feedbackResult == false" link size="small">
            <template #default>
                <div class="agree rowFlex" v-if="feedbackResult == null">
                    满意 <div class="agree-bg"></div>
                </div>
                <div class="rowFlex" :class="feedbackResult == false && 'opacity'" v-else>
                    满意 <div class="fix-agree"></div>
                </div>
            </template>
        </el-button>
        <el-button @click="feedback(chatItem.message, 0, chatItem.index)" :disabled="feedbackResult == true || feedbackResult == false" link size="small">
            <div class="disagree rowFlex" v-if="feedbackResult == null">
                不满意
                <div class="disagree-bg"></div>
            </div>
            <div class="rowFlex" :class="feedbackResult == true && 'opacity'" v-else>
                不满意 <div class="fix-disagree"></div>
            </div>
        </el-button>
    </template>
    <!-- 星级评价 -->
    <template v-if="evaluateType == 2">
        <el-button type="primary" round @click="feedback(chatItem.id, 0, chatItem.index)" :disabled="feedbackResult == false" size="small">
            评价
        </el-button>
    </template>
</template>
<script lang="ts">
import modal from "@/utils/modal"
import { defineComponent } from 'vue'
import { ElMessage } from "element-plus";
import { feedbackLike, feedbackDislike } from '../../service/api'
export default defineComponent({
    props: {
        evaluateType: {
            type: Number,
            default: 0,
        },
        /* feedback: {
            type: Function,
        }, */
        chatItem: {
            type: Object
        },
        feedbackResult: {
            type: Boolean,
            default: null
        }
    },
    setup(props, {emit}) {
        const feedbackChangeStatus = () => {
            emit('update:feedbackResult', false)
        }
        const feedbackCallback = (val, data, callback) => {
            let api = null
            if(val == 0){//不满意
                api = feedbackDislike
            }else{
                api = feedbackLike
            }
            api(data).then((res) => {
                ElMessage.success('感谢您的评论')
                callback()
            })
        }
        const feedback = (id, val, index) => {
            if(val == 0){
                let components = null
                components = () => import('./feedback.vue')
                modal({
                    component: components,
                    chatItem: props.chatItem,
                    callback: feedbackChangeStatus,
                    feedbackCallback: feedbackCallback
                }) 
            }else if(val == 1){
                let id = props.chatItem?.message?.id || props.chatItem?.id
                // 点赞点踩评价
                if(props.evaluateType == 1){
                    feedbackCallback(1,id, () => { emit('update:feedbackResult', true) })
                    
                }else if(props.evaluateType == 2){
                    // 星级评价
                    feedbackCallback(1,id,feedbackChangeStatus)
                }
            }
        }
        return {
            feedback
        }
    },
})
</script>
<style lang="scss" scoped>
.agree:hover{
    color: #FF9A00;
    .agree-bg{
        background: url('@/assets/img/wangdaomodel/agree-hover.png');
        background-size: 100% 100%;
    }
}
.disagree:hover{
    color: #FF9A00;
    .disagree-bg{
        background: url('@/assets/img/wangdaomodel/disagree-hover.png');
        background-size: 100% 100%;
    }
}
.agree-bg, .fix-agree, .bright-agree{
    width: 20px;
    height: 20px;
    margin-left: 4px;
    margin-right: 8px;
    background: url('@/assets/img/wangdaomodel/agree.png');
    background-size: 100% 100%;
}
.bright-agree{
    margin-right: 4px;
    background: url('@/assets/img/wangdaomodel/agree-hover.png');
    background-size: 100% 100%;
}
.disagree-bg, .fix-disagree, .bright-disagree{
    width: 20px;
    height: 20px;
    margin-left: 4px;
    background: url('@/assets/img/wangdaomodel/disagree.png');
    background-size: 100% 100%;
}
.opacity {
    opacity: 0.3;
}
</style>