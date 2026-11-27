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
                <div class="item-footer" v-if="item.status === 'end'">
                    <div class="actions">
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
import { copyHandler, timestampTransform } from '@/utils';
import { sentenceSuggesstion } from '../service/api'
import { chatMessages } from '@/agent/messages'
import { DifyPolishApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'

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
        // AI润色等（标书润色工作流）
        const submitAiModify = () => {
            const initData = {
                text: '',
                finishTimestamp: 0,
                status: 'start',
            }
            state.chatList.unshift(initData)
            let answer = ''
            let finished = false
            const finish = (text) => {
                if (finished) return
                finished = true
                state.chatList[0].text = text || answer
                state.chatList[0].status = 'end'
                state.chatList[0].finishTimestamp = new Date().getTime()
            }
            // 任务类型映射：续写=con，精简=shk，扩写=exp，润色=mod，改写等自定义=cus
            const scene = prop.data?.type
            const addOn = prop.data?.add_on || {}
            let taskType = 'mod'
            if (scene === 'con') taskType = 'con'
            else if (addOn.length === '尽量精简') taskType = 'shk'
            else if (addOn.length === '尽量扩写') taskType = 'exp'
            else if (scene === 'rew') taskType = 'cus'
            // 附加要求：改写说明 + 优化方向/语言风格/长度要求
            const parts = []
            if (scene === 'rew') parts.push('改写')
            if (addOn.requirements?.length) parts.push(`优化方向：${addOn.requirements.join('、')}`)
            if (addOn.style?.length) parts.push(`语言风格：${addOn.style.join('、')}`)
            if (addOn.length) parts.push(`长度要求：${addOn.length}`)
            chatMessages({
                onStart: async () => {},
                onPending: async (data) => {
                    state.chatList[0].status = 'progress'
                    if (data?.answer) {
                        answer += data.answer
                        state.chatList[0].text = answer
                    }
                },
                onEnd: (res) => {
                    const outputs = res?.data?.outputs || {}
                    finish((outputs.answer ?? outputs.text ?? outputs.out) || answer)
                },
                onClose: () => {
                    finish(answer)
                },
                onError: (err) => {
                    state.chatList.shift()
                    console.error('内容加工失败----', err)
                    ElMessage.warning(err?.body ? `生成失败：${err.body}` : '网络繁忙，请稍后重试')
                },
                config: {
                    header: DifyPolishApiKey,
                    url: 'v1/workflows/run',
                    method: 'post',
                    body: {
                        inputs: {
                            text: prop.data?.text || '', // 待处理文本
                            pre_text: prop.data?.pre_text || '', // 上文
                            next_text: prop.data?.next_text || '', // 下文
                            type: taskType, // 任务类型：con续写/shk缩写/exp扩写/mod润色/cus自定义
                            add_on: parts.join('；'), // 附加要求
                        },
                        user: userID,
                        response_mode: 'streaming',
                    }
                }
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
.item-footer {
    display: flex;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 8px 12px;
    margin-top: 4px;
}
.actions {
    display: flex;
    flex-wrap: nowrap;
    align-items: center;
    gap: 8px;
}
.actions :deep(.el-button) {
    margin-left: 0;
}
.date {
    margin-left: auto;
    flex: 0 0 auto;
    white-space: nowrap;
    font-size: 13px;
    color: #8A8C8E;
    line-height: 20px;
}
</style>
