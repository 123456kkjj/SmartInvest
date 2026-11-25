<template>
    <div class="box columnFlex">
        <chat-area class="chat-area-box" :chatList="chatList" ref="chatAreaRef"></chat-area>
        <input-area class="input-area-box" maxlength="10000" :chatLoading="page.chatLoading" :isChating="isChating" @submit="inputSubmit" @stopChat="stopChat"></input-area>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, onBeforeMount, watch, computed } from "vue"
import pageData from "./service/pageService"
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { useRouter } from 'vue-router'
import chatArea from './component/chatArea.vue'
import inputArea from './component/inputArea.vue'
import store from '@/store'
import { sendMessage } from './service/chat'
import { getDictValue } from '@/utils'
import { aiStop } from './service/api'
import { createSmartScroll } from '@/utils/smartScroll'

let smartScroll
export default defineComponent({
    props: {
        docId: {
            type: Number || String,
        }
    },
    components: {
        chatArea,
        inputArea,
    },
    setup(prop, { emit }) {
        const router = useRouter()
        const chatAreaRef = ref()
        const state = reactive({
            chatList: [],
            writeId: undefined, // 流水号，第一次发送为空，后面才带上，用作多轮对话
            page: {
                chatLoading: false,
            }
        })

        watch(() => store.getters.aiDoc_chat_config, () => {
            uploadWelcome()
        }, { deep: true })

        const isChating = computed(() => {
            return state.chatList?.some((item) => item.status !== 'end')
        })

        const uploadWelcome = () => {
            const val = getDictValue('aiDoc_chat_config', 'welcome')
            if (!val) {
                return
            }

            // 填充欢迎语
            const data = {
                status: 'end',
                info: {},
                text: val,
                role: 'welcome',
            }
            state.chatList.push(data)
        }
        const inputSubmit = (params) => {
            // 填充用户发送数据
            const initData = {
                status: 'end',
                info: {},
                text: params.text,
                role: 'user',
                fileList: params.fileList
            }
            state.chatList.push(initData)

            send(params)

            nextTick(() => {
                smartScroll.forceScrollToBottom()
            })
        }
        const send = (params) => {
            const data = {
                docId: prop.docId,
                question: params.text,
                reference: params.fileList?.map(item => item.id),
                writeId: state.writeId,
            }
            state.page.chatLoading = true
            sendMessage({
                data: data,
                onStart: (data) => {
                    const initData = {
                        status: 'start',
                        info: data,
                        text: '',
                        role: 'assistant',
                    }
                    if (data.writeId) {
                        state.writeId = data.writeId
                    }
                    state.chatList.push(initData)

                    state.page.chatLoading = false
                },
                onProgress: (data) => {
                    const index = state.chatList.length - 1
                    state.chatList[index].status = 'message'
                    state.chatList[index].text += data.content

                    const isUserAtBottom = smartScroll.getIsUserAtBottom()
                    if (isUserAtBottom) {
                        smartScroll.forceScrollToBottom()
                    }
                },
                onEnd: (params) => {
                    const index = state.chatList.length - 1
                    state.chatList[index].status = 'end'

                    state.page.chatLoading = false
                },
            })
        }
        const stopChat = () => {
            state.page.chatLoading = true
            aiStop(state.writeId).finally(() => {
                state.page.chatLoading = false
            })
        }
        const initSmartScroll = () => {
            setTimeout(() => {
                if (!chatAreaRef.value?.$el) {
                    return
                }

                smartScroll = createSmartScroll({
                    container: chatAreaRef.value?.$el
                })
            }, 10)
        }
        
        onBeforeMount(() => {
            store.dispatch("dict/getDict", ['aiDoc_chat_config']);
        })
        onMounted(() => {
            uploadWelcome()

            initSmartScroll()
        })
        return {
            ...toRefs(state),
            pageData,
            send,
            inputSubmit,
            isChating,
            stopChat,
            chatAreaRef,
        }
    }
})
</script>
<style lang="scss" scoped>
.box {
    z-index: 10;
    overflow: hidden;
    height: 100%;
}
.chat-area-box {
    overflow: hidden;
    overflow-y: auto;
    width: 100%;
    flex: 1;
}
.input-area-box {
    width: 100%;
    // height: 200px;
}
</style>
