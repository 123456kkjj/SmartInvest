<template>
    <div class="box g-flex-1">
        <template v-for="item in chatList" :key="item">
            <!-- 欢迎语 -->
            <div class="welcome rowFlexBegin" v-if="item.role === 'welcome'">
                <img class="welcome-icon" src="@/assets/img/chat/bot_icon.png" alt="">
                <div class="welcome-text">{{ item.text }}</div>
            </div>

            <!-- AI回答 -->
            <div class="bot rowFlexBegin" v-if="item.role === 'assistant'">
                <!-- <img class="icon-40" :src="getBrandLogoNoText" alt="" v-if="getBrandLogoNoText">
                <el-icon :size="30"><ChatDotRound /></el-icon> -->
    
                <div class="content left">
                    <el-icon class="is-loading" v-if="item.status === 'start'"><Loading /></el-icon>
                    <g-md-render class="markdown" :data="item.text" v-if="item.text"></g-md-render>
                </div>
            </div>
    
            <!-- 用户内容 -->
            <div class="user rowFlexEnd" v-else-if="item.role === 'user'">
                
                <div class="user-chat rowFlexEnd w-full">
                    <template v-if="item.fileList?.length > 0">
                        <div class="w-full rowFlexEnd flex-wrap-wrap">
                            <g-file-info :file="item" v-for="(item, index) in item.fileList" :key="String(index)"></g-file-info>
                        </div>
                    </template>
                    
                    <div class="content right g-m-r-6">{{ item.text }}</div>
                </div>
                <!-- <el-icon :size="30"><Avatar /></el-icon> -->
            </div>
        </template>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick } from "vue"
import modal from "@/utils/modal"
import { useRouter } from 'vue-router'
import { getBrandLogoNoText } from '@/utils/env'

export default defineComponent({
    props: {
        chatList: {
            type: Array,
            default: () => []
        },
    },
    setup() {
        const router = useRouter()
        const state = reactive({
            
        })
          
        onMounted(() => {
        })
        return {
            ...toRefs(state),
            getBrandLogoNoText,
        }
    }
})
</script>
<style lang="scss" scoped>
.box {
    padding: 20px 20px 0;
    box-sizing: border-box;
}
.welcome {
    position: relative;
    margin-top: 24px;
    max-width: 426px;
    min-height: 102px;
    box-sizing: border-box;
    background: url('@/assets/img/chat/welcome_bg.png');
    background-size: auto 100%;
    // background-repeat: no-repeat;
}
.bot {
    margin-top: 24px;
    width: 100%;
}
.user {
    margin-top: 24px;
    width: 100%;
    display: flex;
    align-items: flex-start;
    justify-items: flex-end;
    // flex-direction: column;
}
.user-chat {
    flex-direction: column;
}
.content {
    padding: 12px 16px;
    box-sizing: border-box;
    word-break: break-all;
    
    font-size: 15px;
    line-height: 22px;
    &.left {
        color: #3D3D3D;
        background: #FFF;
        border-radius: 0 12px 12px 12px;
    }
    &.right {
        color: #FFF;
        background: rgba(42, 91, 244, 1);
        border-radius: 12px 0 12px 12px;
    }
}
.welcome-text {
    margin: 24px 40px 0 124px;
    font-weight: 700;
    font-size: 20px;
    color: #042EB0;
    line-height: 30px;
}
.welcome-icon {
    width: 80px;
    position: absolute;
    top: -10px;
    left: 12px;
}
</style>
