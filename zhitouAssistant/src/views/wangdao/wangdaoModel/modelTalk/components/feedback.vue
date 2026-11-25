<template>
    <el-dialog
        id="dialog"
        :model-value="visible"
        :title="'反馈'"
        :before-close="handleClose"
        :draggable="true"
        width="1000"
        :close-on-click-modal="false">
        <div class="content">
            <div class="text">
                你的反馈将帮助我们进一步优化
            </div>
            <div class="search-rate columnFlex">
                <div class="text" style="margin-bottom: 0;">
                    答案准确度评分
                </div>
                <el-rate v-model="answerScore"/>
            </div>
            <div class="file-search-rate columnFlex" v-if="chatItem.quote && chatItem.quote[0] && !chatItem.quote[0].domain">
                <div class="text">
                    文件检索准确度评分
                </div>
                <div class="search-rate columnFlex" v-for="(item, index) in chatItem.quote" :key="index">
                    {{ item.title }}
                    <el-rate v-model="fileScore[index].score"/>
                </div>
            </div>
            <div class="correct-answer">
                <div class="text">
                    请输入您认为的更优答案
                </div>
                <el-input type="textarea" v-model="answerBetter"></el-input>
            </div>
        </div>
        <div class="button-area rowFlex">
            <el-button type="primary" @click="submit">提交</el-button>
        </div>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted } from 'vue'
import { ElMessage } from "element-plus";
export default defineComponent({
    props: {
        close: {
            type: Function,
        },
        chatItem: {
            type: Object
        },
        feedbackCallback: {
            type: Function
        },
        callback: {
            type: Function
        }
    },
    setup(props) {
        const state = reactive({
            visible: true,
            answerBetter: undefined,
            rawAnswer: undefined,
            answerScore: undefined,
            formRef: ref(null),
            fileScore: []
        });
        const handleClose = () => {
            props.close()
        }
        const validate = () => {
            if(!state.answerScore){       
                //把score为0的值 设置为undefined 下同
                state.answerScore = undefined
            }
            let len = state.fileScore.length
            let flag = false
            for(let i = 0;i < len;i++){
                if(state.fileScore[i].score){
                    flag = true
                }else{
                    state.fileScore[i].score = undefined
                }
            }
            if(flag || state.answerScore){
                return true
            }else{
                ElMessage.error('请至少选择一项进行评分')
                return false
            }
        }
        const submit = () => {
            let data = {
                id : props.chatItem.id || props.chatItem.message.id,
                answerBetter: state.answerBetter,
                answerScore: state.answerScore || undefined,
                fileScore: state.fileScore,
                answerEditFlag: !(state.answerBetter == state.rawAnswer)
            }
            props.callback(handleClose)
            if(validate()){
                props.feedbackCallback(0, data, () => {
                    props.callback()
                    handleClose()
                })
            }
        }
        onMounted(() => {
            if(props.chatItem.quote){
                state.fileScore = []
                props.chatItem.quote.forEach((item) => {
                    state.fileScore.push({
                        name: item.title,
                        score: undefined,
                        url: item.file_url
                    })
                })
            }
            if(props.chatItem.response && props.chatItem?.response[0]){
                state.answerBetter = props.chatItem?.response[0].content
                state.rawAnswer = props.chatItem?.response[0].content
            }
        })
        return {
            submit,
            handleClose,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.button-area{
    justify-content: center;
}
.button-area{
    margin-top: 20px;
}
.text{
    font-size: 20px;
    margin-bottom: 10px;
}
:deep(.el-textarea__inner){
    height: 200px;
}
</style>
