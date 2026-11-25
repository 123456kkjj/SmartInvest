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
    <!-- 推荐问题（按钮类型） -->
    <template v-else-if="chatItem.message.qa_type == 'button' && chatItem.message.nodes && JSON.stringify(chatItem.message.nodes) != '{}'">
        <span class="tip" style="padding-left: 6px;">大家都在问</span>
        <div class="rowFlex tip-buttons" style="width: 100%; flex-flow:row wrap">
            <el-button v-for="(item1, index) in chatItem.message.nodes" :key="'1'+index" size="small"  @click="submit(item1, true, 'button_id')">{{ item1 }}</el-button>
        </div>
    </template>
    <!-- 按钮类型 推荐问题 -->
    <template v-else-if="chatItem.message.qa_type == 'button' && chatItem.message.recommend_questions">
        <span style="padding-left: 4px;" class="tip">请问您是不是查找以下问题？</span>
        <span class="question" v-for="(item1, index) in chatItem.message.recommend_questions" :key="'1'+index" style="line-height: 25px" @click="submit(item1,)">{{ item1 }}</span>
    </template>
    <!-- 关键字类型 推荐问题 -->
    <template v-else-if="chatItem.message.qa_type == 'keyword_recommend'">
        <span style="padding-left: 4px;" class="tip">请问您是不是查找以下问题？</span>
        <span class="question" v-for="(item1, index) in chatItem.message.recommend_questions" :key="'1'+index" style="line-height: 25px" @click="submit(item1,)">{{ item1 }}</span>
    </template>
    <!-- TableQA类型和AQI接入类型 -->
    <template v-else-if="chatItem.message.qa_type == 'TableQA' || chatItem.message.qa_type == 'API接入'">
        {{chatItem.message.answer}}
    </template>
        <template v-else>
        {{chatItem.message}}
    </template>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs } from 'vue'
import feedbackBlock from "./feedbackBlock.vue"
import { ElMessage } from "element-plus";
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
        evaluateType: {
            type: Number,
            default: 0,
        },
    },
    setup(props) {
        const state = reactive({
            feedbackResult : props.chatItem?.message?.feedbackResult || null ,
        })
        const submit = (val,control=true, type="question") => {
            if(!props.sendAble){
                props.callback(val, control, type)
            }else{
                ElMessage.warning('正在返回答案中')
            }  
        }
        return {
            submit,
            ...toRefs(state),
        }
    },
})
</script>
<style lang="scss" scoped>
.tip{
    padding-bottom: 3px;font-weight: bold;color: rgba(0,0,0,0.85);font-family: PingFangSC-Medium
}
.el-button+.el-button{
    margin-left: 6px;
}
.tip-buttons{
    .el-button{
        height: 26px;
        color: #0068FB;
        background-color: #fff;
        border-radius: 2px;
        border: 1px solid #0068FB;
        margin-bottom: 6px;
        padding: 2px 8px;
    }
    .el-button:first-child{
        margin-left: 6px;
    }
    .el-button:hover{
        background: #ECF4FF;
    }
}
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