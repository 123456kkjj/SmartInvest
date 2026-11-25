<template>
    <!-- <ul class="list">
    </ul> -->
    <img class="chat-btn" src="@/assets/img/chat/interrupt.png" v-if="isChating" @click="closeAnswer"/>
</template>
<script lang="ts">
import { ElMessage } from 'element-plus';
import { defineComponent, reactive, toRefs, ref, onMounted } from 'vue'
import { stopChat } from '../service/api'
export default defineComponent({
    props: {
        isChating: {
            type: Boolean,
            default: false,
        },
        chatNo: {
            type: Number
        },
        dataId: {
            type: Number,
        },
        chatItem: {
            type: Object
        },
    },
    setup(props) {
        const state = reactive({
            loading: false
        });
        const getMessage = () => {
            return props.chatItem?.answer?.response[0]?.content || props.chatItem?.answer?.message
        }
        const closeAnswer = () => {
            if(state.loading){
                return
            }
            state.loading = true
            stopChat(props.dataId).then((res) => {
                ElMessage.info('已中断内容')
            }).finally(() => {
                state.loading = false
            })
        }
        return {
            closeAnswer,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.chat-btn{
    margin-right: 6px;
    padding: 6px;
    cursor: pointer;
    color: #384D6B;
    border-radius: 0;
    &:hover{
        background: rgba(42,91,244,0.08);
    }
}
</style>