<template>
    <div class="print-list w-full h-full columnFlex g-flex-1 overflow-hidden overflow-y-auto">
        <div class="w-full g-flex g-m-t-16 g-m-b-16">
            <el-button color="#EEECFF" round @click="submit">重新生成</el-button>
            <el-button color="#EEECFF" round @click="$emit('cancel')">返回编辑</el-button>
        </div>
        <ul class="w-full g-flex-1 overflow-hidden overflow-y-auto">
            <li class="item" v-for="item in chatList" :key="item">
                <div class="content g-m-b-16">
                    <el-icon is-loading v-if="item.status === 'start'"><Loading /></el-icon>
                    <span v-html="item.text"></span>  
                    <!-- <g-md-render class="md-info" :data="item.text"></g-md-render> -->
                </div>
                <div class="rowFlexBetween" v-if="item.status === 'end'">
                    <div>
                        <el-button size="small" @click="insertText(item.text)">插入</el-button>
                        <el-button size="small" @click="replaceText(item.text)">替换</el-button>
                        <el-button size="small" @click="copyHandler(item.text)">复制</el-button>
                    </div>
                    <div class="date">{{ timestampTransform(item.finishTimestamp) }}</div>
                </div>
            </li>
        </ul>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import { ElMessage } from 'element-plus'
import { getAiModify } from '../service/aiModify'
import { copyHandler, timestampTransform } from '@/utils';
import { sentenceSuggesstion } from '../service/api'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        // 场景：mod，rew，con，chk，ins
        scene: {
            type: String,
        }
    },
    components: {
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const state = reactive({
            page: {
                // loading: false,
                // status: '', // 文章状态, start, progress, end
            },
            chatList: [],
        })
        
        const hasLoading = computed(() => {
            return state.chatList.some(item => item.status === 'start' || item.status === 'progress')
        })
        const submit = () => {
            if (hasLoading.value) {
                ElMessage.warning('当前正在生成中')
                return
            }

            if (Object.keys(prop.data)?.length == 0) {
                return
            }

            const isIns = prop.scene === 'ins'
            if (isIns) {
                submitIns()
            }
            else {
                submitAiModify()
            }
            
        }
        // 灵感
        const submitIns = () => {
            // 表单数据
            const data = {
                ...prop.data,
                excludeSentenceIds: state.chatList?.map(item => item?.sourceData?.id)?.filter(item => !!(item))
            }

            // 加载中
            const initData = {
                text: '',
                finishTimestamp: 0,
                status: 'start',
                sourceData: undefined,
            }
            state.chatList.unshift(initData)

            // 发送请求
            sentenceSuggesstion(data).then(res => {
                state.chatList[0].sourceData = res.data
                state.chatList[0].text = res.data?.sentenceContent || '没有其他建议了'
                state.chatList[0].status = 'end'
                state.chatList[0].finishTimestamp = new Date().getTime()
            })
        }
        // AI润色等
        const submitAiModify = () => {
            getAiModify({
                data: prop.data,
                onStart: (params) => {
                    const initData = {
                        text: '',
                        finishTimestamp: 0,
                        status: 'start',
                    }
                    state.chatList.unshift(initData)
                },
                onArticle: (text) => {
                    state.chatList[0].status = 'progress'
                    state.chatList[0].text += text
                },
                onEnd: (params) => {
                    state.chatList[0].status = 'end'
                    state.chatList[0].finishTimestamp = new Date().getTime()
                },
            })
        }
        const replaceText = (text) => {
            emit('replaceText', text)
        }
        const insertText = (text) => {
            emit('insertText', text)
        }

        onMounted(() => {
            submit()
        })
        return {
            ...toRefs(state),
            submit,
            copyHandler,
            replaceText,
            insertText,
            timestampTransform,
            hasLoading,
        }
    },
})
</script>
<style lang="scss" scoped>
.print-list {
    padding: 0 20px 20px;
    box-sizing: border-box;
}
.footer {
    width: 100%;
    text-align: right;
}
.item {
    margin-bottom: 10px;
    padding: 16px 16px 12px;
    width: 100%;
    box-sizing: border-box;
    background: rgba(230,237,250,0.5);
    border-radius: 8px 8px 8px 8px;
    border: 1px solid #E2E7F3;
    &:last-of-type {
        margin-bottom: 0;
    }
}
.content {
    font-size: 15px;
    color: #535456;
    line-height: 20px;
}
.date {
    font-size: 13px;
    color: #8A8C8E;
    line-height: 12px;
}
</style>
