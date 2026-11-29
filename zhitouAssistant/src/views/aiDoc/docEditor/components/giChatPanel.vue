<template>
    <transition name="gi-slide">
        <div class="gi-chat-panel" v-show="visible">
            <!-- 标题栏 -->
            <div class="gi-header">
                <div class="gi-title">
                    <img class="gi-title-icon" src="@/assets/img/brand/xinge-mark.svg" alt="" />
                    <span>信鸽问答</span>
                </div>
                <div class="gi-tools">
                    <div class="gi-tool" title="新对话" @click="resetChat">
                        <el-icon><Refresh /></el-icon>
                    </div>
                    <div class="gi-tool gi-close" title="关闭" @click="handleClose">
                        <el-icon><Close /></el-icon>
                    </div>
                </div>
            </div>
            <!-- 消息列表 -->
            <div class="gi-body" ref="msgListRef">
                <!-- 机器人欢迎语 -->
                <div class="msg-row bot" v-if="welcome">
                    <img class="avatar" src="@/assets/img/brand/xinge-mark.svg" alt="" />
                    <div class="bubble bot-bubble welcome">{{ welcome }}</div>
                </div>
                <div class="msg-row" v-for="(item, index) in chatData" :key="index" :class="item.type">
                    <!-- 用户提问 -->
                    <template v-if="item.type === 'user'">
                        <div class="bubble user-bubble">{{ item.answer.message }}</div>
                    </template>
                    <!-- 机器人回答 -->
                    <template v-else>
                        <img class="avatar" src="@/assets/img/brand/xinge-mark.svg" alt="" />
                        <div class="bubble bot-bubble">
                            <div class="bot-answer" v-html="renderAnswer(item.answer)"></div>
                        </div>
                    </template>
                </div>
            </div>
            <!-- 底部输入区 -->
            <div class="gi-footer">
                <el-input
                    v-model="inputText"
                    type="textarea"
                    :rows="2"
                    resize="none"
                    placeholder="请输入您的问题，Enter 发送"
                    @keydown.enter="handleKeyDown"
                ></el-input>
                <el-button
                    type="primary"
                    round
                    class="send-btn"
                    :disabled="btnDisabled"
                    @click="submit(inputText)"
                >发送</el-button>
            </div>
        </div>
    </transition>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { Close, Refresh } from '@element-plus/icons-vue'
import MarkdownIt from 'markdown-it'
import { chatMessages } from '@/agent/messages'
import { DifyAnswerApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'

// 智能体回答按 markdown 渲染
const mdRender = new MarkdownIt()

export default defineComponent({
    components: {
        Close,
        Refresh,
    },
    props: {
        visible: {
            type: Boolean,
            default: false,
        },
        // 当前标书文档ID：会话以「用户 + 文档」为边界，换文档即重置会话（防串话）
        docId: {
            type: String,
            default: '',
        },
        // 获取最新标书正文（纯文本）：由宿主 docEditor 注入，提问时随对话上送做上下文解析
        // 不直接复制内容成 prop 字符串：正文可能数万字，按需在提问时读取，保证每次对话拿到的都是编辑器里的最新内容
        getTenderContent: {
            type: Function,
            default: null,
        },
    },
    emits: ['update:visible'],
    setup(props, { emit }) {
        const msgListRef = ref()
        const state = reactive({
            conversationId: '', // Dify 会话 id（多轮上下文）
            lastTenderContent: '', // 上次已上送的标书内容（变化检测基准；组件重建/新会话时随 conversationId 一并重置）
            chatData: [] as any[],
            inputText: '',
            btnDisabled: true,
            waitBtnDisabled: false,
            welcome: '您好，我是智能回答助手，有什么问题都可以问我~',
            waittingIndex: 1,
            waittingTimer: null as any,
            waittingText: [
                '正在为您生成对话',
                '正在为您生成对话.',
                '正在为您生成对话..',
                '正在为您生成对话...',
            ],
        })

        const handleClose = () => {
            emit('update:visible', false)
        }

        // 会话续接：sessionStorage 按「用户 + 文档」隔离，随标签页关闭自动失效，与"一次编辑会话"语义一致
        const currentUserId = () => localStorage.getItem('userId') || userID
        const storageKey = (docId: string) => `gi-chat:${currentUserId()}:${docId || ''}`
        const persistConversation = () => {
            try {
                if (!state.conversationId) return
                sessionStorage.setItem(storageKey(props.docId), state.conversationId)
            } catch (e) { /* 隐私模式下不可写，忽略 */ }
        }
        const restoreConversation = (docId: string) => {
            try {
                return sessionStorage.getItem(storageKey(docId)) || ''
            } catch (e) {
                return ''
            }
        }

        // 清空当前对话（用户主动开新对话）
        const resetChat = () => {
            clearTiper()
            state.conversationId = ''
            state.lastTenderContent = ''
            state.chatData = []
            state.waitBtnDisabled = false
            try { sessionStorage.removeItem(storageKey(props.docId)) } catch (e) { /* ignore */ }
        }

        const scrollToBottom = () => {
            nextTick(() => {
                const element = msgListRef.value
                if (element) {
                    element.scrollTop = element.scrollHeight
                }
            })
        }

        // 设置等待回答时的提示语
        const setTiper = () => {
            clearTiper()
            state.chatData.push({
                type: 'bot',
                answer: { msg: state.waittingText[0], tiping: true },
            })
            state.waittingTimer = setInterval(() => {
                const len = state.waittingText.length
                state.chatData[state.chatData.length - 1].answer.msg =
                    state.waittingText[state.waittingIndex]
                state.waittingIndex = (state.waittingIndex + 1) % len
            }, 300)
        }
        // 清除等待回答时的提示语
        const clearTiper = () => {
            state.waittingIndex = 1
            if (state.waittingTimer) {
                clearInterval(state.waittingTimer)
                state.waittingTimer = null
                state.chatData.pop()
            }
        }

        // 过滤模型思考内容：推理模型（如 DeepSeek-R1）的思考过程以 <think>...</think> 混在回答流里，
        // 流式分片中会出现未闭合的半截标签，统一按"完整块剔除 + 未闭合块截断"处理
        const stripThinking = (text = '') => {
            const out = String(text).replace(/<think>[\s\S]*?<\/think>/g, '')
            const open = out.indexOf('<think>')
            return open > -1 ? out.slice(0, open) : out
        }

        // 回答渲染：等待提示纯文本，正式回答按 markdown 渲染；思考中（只有 <think> 内容）显示占位文案
        const renderAnswer = (answer: any) => {
            if (answer?.tiping) return answer.msg || ''
            if (answer?.thinking) return '正在思考中...'
            return mdRender.render(answer?.message || '')
        }

        // 组装对话上送的 inputs：标书"变化才上送"——
        // ① 内容有变化（或本会话首次提问）：携带最新标书全文，并更新已上送基准；
        // ② 同一会话内内容无修改：tender_content 传空，不重复上送全文
        //    （Dify 侧见空值即知无更新，可沿用已存内容/会话变量，编排按空值处理）。
        // 注：Dify inputs 无跨轮记忆，本轮传空则本轮 prompt 中无标书全文，未变化轮需 Dify 编排端
        // 配合会话变量（Chatflow）复用已存内容，或接受参考对话历史作答。
        const buildTenderInputs = () => {
            const inputs: Record<string, any> = {}
            try {
                const content = props.getTenderContent?.() || ''
                if (!content.trim()) return inputs
                if (content !== state.lastTenderContent) {
                    inputs.tender_content = content
                    state.lastTenderContent = content
                } else if (state.conversationId) {
                    inputs.tender_content = ''
                } else {
                    inputs.tender_content = content
                    state.lastTenderContent = content
                }
            } catch (e) { /* 获取标书内容失败不影响正常提问 */ }
            return inputs
        }

        // 提问：直连 Dify 智能回答助手（/v1/chat-messages 流式），conversationId 维持多轮上下文
        // inputs.tender_content 按"变化才上送"策略组装（见 buildTenderInputs）
        const submit = (val: any, control: any = true) => {
            clearTiper()
            if (!val) {
                ElMessage.warning('输入内容不能为空')
                return
            }
            if (state.waitBtnDisabled) {
                ElMessage.warning('正在返回答案中')
                return
            }
            state.inputText = ''
            state.waitBtnDisabled = true
            if (control) {
                state.chatData.push({
                    type: 'user',
                    answer: { message: val }
                })
            }
            setTiper()
            let botItem: any = null
            chatMessages({
                onStart: () => {},
                onPending: (data: any) => {
                    const chunk = data?.answer || ''
                    if (!chunk) return
                    if (!botItem) {
                        clearTiper()
                        botItem = { type: 'bot', answer: { message: '', raw: '', thinking: false } }
                        state.chatData.push(botItem)
                    }
                    // 必须经响应式数组代理更新：直接改 botItem 原始对象会绕过 Vue 响应式，界面不刷新
                    const reactiveItem = state.chatData[state.chatData.length - 1]
                    // 累积原始回答流，展示文本由 stripThinking 派生（流式分片中 <think> 标签可能跨块，需对全文过滤）
                    reactiveItem.answer.raw = (reactiveItem.answer.raw || '') + chunk
                    const visible = stripThinking(reactiveItem.answer.raw)
                    reactiveItem.answer.message = visible
                    // 过滤后暂无可展示内容（还在思考中）：显示思考占位，正式内容流出后自动替换
                    reactiveItem.answer.thinking = !visible.trim()
                    scrollToBottom()
                },
                onEnd: () => {},
                onClose: (data: any) => {
                    clearTiper()
                    if (data?.conversation_id) state.conversationId = data.conversation_id
                    persistConversation()
                    state.waitBtnDisabled = false
                    scrollToBottom()
                },
                onError: (err: any) => {
                    clearTiper()
                    state.waitBtnDisabled = false
                    if (!botItem) {
                        state.chatData.push({
                            type: 'bot',
                            answer: { message: err?.body ? String(err.body) : '网络繁忙，请稍后重试' },
                        })
                    }
                },
                config: {
                    header: DifyAnswerApiKey,
                    url: '/api/v1/chat-messages',
                    method: 'post',
                    body: {
                        response_mode: 'streaming',
                        conversation_id: state.conversationId || '',
                        // 文档ID供服务端校验会话归属，换文档不会串话
                        doc_id: props.docId || '',
                        inputs: buildTenderInputs(),
                        query: val,
                        user: currentUserId(),
                    },
                },
            })
        }

        const handleKeyDown = (e: any) => {
            if (e.ctrlKey && e.keyCode == 13) {
                state.inputText += '\n'
            } else {
                e.preventDefault()
                if (!state.inputText && !state.waitBtnDisabled) {
                    ElMessage.warning('输入内容不能为空')
                } else if (state.waitBtnDisabled) {
                    ElMessage.warning('正在返回答案中')
                } else {
                    submit(state.inputText)
                }
            }
        }

        watch(
            () => state.chatData.length,
            () => {
                scrollToBottom()
            }
        )
        watch(
            () => state.inputText,
            (val) => {
                state.btnDisabled = val && !state.waitBtnDisabled ? false : true
            }
        )
        watch(
            () => state.waitBtnDisabled,
            (val) => {
                state.btnDisabled = state.inputText && !val ? false : true
            }
        )

        // 换文档：清空当前上下文，并恢复目标文档自己的会话（各文档会话互不影响，避免串话）
        watch(
            () => props.docId,
            (newDocId) => {
                clearTiper()
                state.conversationId = restoreConversation(newDocId)
                state.lastTenderContent = ''
                state.chatData = []
                state.waitBtnDisabled = false
            }
        )

        onMounted(() => {
            state.conversationId = restoreConversation(props.docId)
        })

        onBeforeUnmount(() => {
            clearTiper()
        })

        return {
            ...toRefs(state),
            msgListRef,
            handleClose,
            resetChat,
            renderAnswer,
            submit,
            handleKeyDown,
        }
    },
})
</script>
<style lang="scss" scoped>
.gi-chat-panel {
    position: fixed;
    top: 60px; // 预留页面头部高度
    right: 0;
    bottom: 0;
    z-index: 1000;
    display: flex;
    flex-direction: column;
    width: 400px;
    background: linear-gradient(180deg, #FFFFFF 0%, #F5FCF9 100%);
    border-left: 1px solid #D8EEE7;
    border-radius: 18px 0 0 18px;
    box-shadow: -24px 0 48px -32px rgba(7, 86, 66, .45);
    overflow: hidden;
}

.gi-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 56px;
    padding: 0 16px;
    background:
        url('@/assets/img/brand/xinge-pigeon.svg') no-repeat right -26px center / 210px auto,
        linear-gradient(100deg, #00795C 0%, #00A97F 55%, #19C6C6 100%);
    color: #fff;
    flex-shrink: 0;
    border-bottom: 1px solid rgba(232, 195, 106, .35);
    .gi-title {
        display: flex;
        align-items: center;
        font-size: 15px;
        font-weight: 600;
        letter-spacing: .04em;
        .gi-title-icon {
            width: 28px;
            height: 28px;
            margin-right: 8px;
            border-radius: 50%;
            box-shadow: 0 4px 10px -6px rgba(0, 60, 45, .4);
        }
    }
    .gi-tools {
        display: flex;
        align-items: center;
        gap: 4px;
    }
    .gi-tool {
        display: flex;
        align-items: center;
        justify-content: center;
        width: 28px;
        height: 28px;
        border-radius: 50%;
        cursor: pointer;
        font-size: 16px;
        transition: background 0.2s ease;
        &:hover {
            background: rgba(255, 255, 255, 0.2);
        }
    }
}

.gi-body {
    flex: 1;
    padding: 18px 14px;
    overflow-y: auto;
    background:
        radial-gradient(360px 240px at 100% 100%, rgba(75, 227, 191, .12), transparent 70%),
        linear-gradient(180deg, #F3FDF9 0%, #FBFEFC 62%, #FFFFFF 100%);
    .msg-row {
        display: flex;
        align-items: flex-start;
        margin-bottom: 16px;
        &.user {
            justify-content: flex-end;
        }
        .avatar {
            width: 32px;
            height: 32px;
            margin-right: 8px;
            flex-shrink: 0;
            border-radius: 50%;
            box-shadow: 0 4px 10px -8px rgba(7, 86, 66, .5);
        }
        .bubble {
            max-width: calc(100% - 60px);
            padding: 10px 12px;
            border-radius: 12px;
            font-size: 14px;
            line-height: 22px;
            word-break: break-word;
            box-sizing: border-box;
        }
        .user-bubble {
            background: linear-gradient(120deg, #00795C 0%, #00A97F 55%, #19C6C6 100%);
            color: #fff;
            border-top-right-radius: 2px;
            white-space: pre-wrap;
            box-shadow: 0 8px 18px -14px rgba(0, 121, 92, .5);
        }
        .bot-bubble {
            background: #FFFFFF;
            color: #123A32;
            border: 1px solid #E9F7F2;
            border-top-left-radius: 2px;
            box-shadow: 0 10px 22px -20px rgba(7, 86, 66, .45);
            .bot-answer {
                :deep(p) {
                    margin: 0 0 8px;
                    &:last-child {
                        margin-bottom: 0;
                    }
                }
            }
            &.welcome {
                color: #123A32;
            }
        }
    }
}

.gi-footer {
    display: flex;
    align-items: flex-end;
    padding: 12px;
    border-top: 1px dashed #D8EEE7;
    background: rgba(255, 255, 255, .82);
    flex-shrink: 0;
    :deep(.el-textarea__inner) {
        border-radius: 12px;
        background: #FBFEFC;
    }
    .send-btn {
        margin-left: 8px;
        flex-shrink: 0;
    }
}

// 右侧滑出动画
.gi-slide-enter-active,
.gi-slide-leave-active {
    transition: transform 0.3s ease, opacity 0.3s ease;
}
.gi-slide-enter-from,
.gi-slide-leave-to {
    transform: translateX(100%);
    opacity: 0;
}
</style>
