<template>
    <!-- 欢迎语 -->
    <div class="welcome" v-if="chatItem.message" v-html="chatItem.message"></div>
    <div :class="feedbackResult == false?'mask':''">
        <g-md-render class="md" :data="chatItem?.response?.[0]?.content" v-if="chatItem.response && chatItem.response.length"></g-md-render>
        <el-collapse v-if="isExitQuote" v-model="activeName">
            <el-collapse-item>
                <template #title>
                    <div class="quote-title rowFlex" @click="() => {open = !open}" name="1">
                        <span style="color: #999999;">知识库匹配结果</span>
                        <div class="rowFlex">
                            <span style="color: #0068FB;" v-if="!open">展开</span>
                            <span style="color: #0068FB;" v-else>收起</span>
                            <img class="toggle" :class="open?'rotate':''" src="~@/assets/img/wangdaomodel/expand-arrow.png" />
                        </div>
                    </div>
                </template>
                <div class="quote-area">
                    <template v-for="(item,index) in chatItem.quote" :key="index">
                        <div class="g-m-b-16" style="align-items: center;" v-if="item.file_list?.length > 0">
                            <div class="quote_domain">{{item.domain}}的相关结果</div>
                            <div v-for="(item1,index1) in item.file_list" :key="index1" class="quote_article" style="align-items: center;">
                                <div class="quote_title rowFlex">参考知识[{{index1+1}}] <div class="quote_title_text"  @click="checkPdf(item1.file_url.trim())">{{item1.title}}</div> </div>
                                <div class="quote_text" v-html="item1.text"></div>
                            </div>
                        </div>
                    </template>
                </div>
            </el-collapse-item> 
        </el-collapse>
        <template v-if="chatItem.recommend_questions && chatItem.recommend_questions.length">
            <el-divider content-position="left">猜你想问</el-divider>
                <div class="recommend font-over" v-for="(question, index) in chatItem.recommend_questions" :key="index" @click="handleCallback('question', question)">{{ question }}</div>
        </template>
        <!-- <div class="advise-button" v-if="evaluateType && chatItem.id">
          <feedbackBlock :chatItem="chatItem" :evaluateType="evaluateType" v-model:feedbackResult="feedbackResult"></feedbackBlock>
        </div> -->
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs } from 'vue'
// import feedbackBlock from "./feedbackBlock.vue"
import { ElMessage } from 'element-plus'
export default defineComponent({
    props: {
        chatItem: {
            type: Object
        },
        callback: {
            type: Function
        },
        questionCallback: {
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
    components: {
        // feedbackBlock
    },
    setup(prop) {
        const state = reactive({
            feedbackResult : prop.chatItem.feedbackResult,
            open: false,
            activeName: undefined,
        })
        const checkPdf = (fileurl) => {
            // 如果是doc，需要改成docx
            const url = fileurl.replace(/docx?$/g, 'docx')
            prop.callback(url)
        }
        const handleCallback = (type, data) => {
            let realData = data
            if(['recommend', 'question'].includes(type)){
                realData = {
                    val: data,
                    raw: prop.chatItem,
                }
            }else{
                ElMessage.info('暂未开放')
            }
            prop.questionCallback(data)
        }
        const isExitQuote = computed(() => {
            const hasQuote = prop.chatItem.quote
            const hasFile = prop.chatItem.quote?.some(item => item.file_list.length > 0)
            return hasQuote && hasFile
        })
        return {
            checkPdf,
            ...toRefs(state),
            isExitQuote,
            handleCallback,
        }
    },
})
</script>
<style lang="scss" scoped>
.quote_domain{
    font-size: 15px;
    font-weight: bold;
    color: #333333;
    margin-bottom: 8px;
}
.quote_title_text{
    color:#0068FB;
    text-decoration:underline;
    cursor: pointer;
}
.quote-area{
    font-size: 15px;
    background: #F3F6F9;
    padding: 16px;
    padding-top: 8px;
    .quote_article{
        margin-bottom: 21px;
    }
    .quote_article:last-of-type{
        margin-bottom: 0;
    }
    .g-m-b-16:last-of-type{
        margin-bottom: 0 !important;
    }
}
.quote-title{
    width: 100%;
    padding: 0 16px;
    font-size: 15px;
    justify-content: space-between;
    .toggle{
        width: 20px;
        height: 20px;
        margin-left:2px;
        transform: rotate(180deg);
    }
    .rotate{
        transform: rotate(0deg);
    }
}
.el-collapse{
    border: none;
    margin-top: 16px;
    :deep(.el-collapse-item__header){
        height: 37px;
        background: #F3F6F9;
        border: none;
    }
    :deep(.el-collapse-item__arrow){
        display: none;
    }
    :deep(.el-collapse-item__content){
        padding-bottom: 0;
    }
}
.advise-button{
    width: 100%;
    text-align: right;
    border-radius: 2px 2px 2px 2px;
    border: none;
    justify-content: flex-end;
    font-size: 15px;
    line-height: 22px;
    //margin-top: 10px;
    color: rgba(0,0,0,0.85);
}
.recommend{
    box-sizing: border-box;
    font-size: 13px;
    color: #2A5BF4;
    background: #fff;
    line-height: 24px;
    //margin: 6px 0px;
    padding: 0 8px;
    cursor: pointer;
    max-width: calc(100%);
    border-radius: 12px 12px 12px 12px;
}
.el-divider--horizontal{
    margin: 16px 0px 16px 30px;
    min-width: 100px;
    width: calc(100% - 30px);
}
:deep(.el-divider__text){
    background: transparent;
    font-size: 13px;
    left: -50px;
}
</style>
