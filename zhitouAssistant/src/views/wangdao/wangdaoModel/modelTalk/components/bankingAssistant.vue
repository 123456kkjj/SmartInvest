<template>
    <!-- 对于FAQ类型 置信度0.7分界线区分 -->
    <template v-if="(chatItem.message.qa_type == 'FAQ' && chatItem.message.confidence >= 0.7)">
        {{chatItem.message.answer}}
        <div class="advise-button">
            <feedbackBlock :chatItem="chatItem" :evaluateType="evaluateType" v-model:feedbackResult="feedbackResult"></feedbackBlock>
        </div>
    </template>
    <template v-else-if="(chatItem.message.qa_type == 'FAQ' && chatItem.message.confidence < 0.7)">
        {{chatItem.message.default}}
    </template>
    <!-- 关键字类型 推荐问题 -->
    <template v-else-if="chatItem.message.qa_type == 'keyword_recommend'">
        <span style="padding-left: 4px;" class="tip">请问您是不是查找以下问题？</span>
        <span class="question" v-for="(item1, index) in chatItem.message.recommend_questions" :key="'1'+index" style="line-height: 25px" @click="submit(item1,)">{{ item1 }}</span>
    </template>
    <template v-else>
        {{chatItem.message}}
    </template>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs } from 'vue'
import { ElMessage } from "element-plus";
import feedbackBlock from "./feedbackBlock.vue"
import modal from "@/utils/modal"
export default defineComponent({
    components: {
        feedbackBlock
    },
    props: {
        chatItem: {
            type: Object
        },
        callback: {
            type: Function
        },
        sendAble: {
            type: Boolean,
            default: false,
        },
        feedbackCallback: {
            type:Function
        },
        evaluateType: {
            type: Number,
            default: 0,
        },
    },
    setup(props) {
        const state = reactive({
            feedbackResult : props.chatItem?.message?.feedbackResult,
        })
        const submit = (val,control="true", type="question") => {
            if(!props.sendAble){
                props.callback(val, control, type)
            }else{
                ElMessage.warning('正在返回答案中')
            } 
        }
        return {
            submit,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.question{
    width: 100%;
    font-size: 15px;
    padding-left: 4px;
    color: #0068FB;
    cursor: pointer;
    line-height: 30px;
}
.question:hover{
    background: #EFEFEF;
}

.advise-button{
    width: 100%;
    text-align: right;
    border-radius: 2px 2px 2px 2px;
    border: none;
    justify-content: flex-end;
    font-size: 15px;
    line-height: 22px;
    color: rgba(0,0,0,0.85);
}
</style>