<template>
    <div class="container">
        <img class="img" src="~@/assets/img/layout/404.svg" alt="">
        <div class="g-text-center box">
            <div class="tips">查无此页或无权限访问</div>
            <el-button type="primary" @click="goLogin"><el-icon class="g-p-r-8"><HomeFilled /></el-icon>返回登录</el-button>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, computed, ref, onMounted,watch ,reactive,toRefs, onBeforeUnmount} from "vue";
import { useRouter } from 'vue-router'
import '@/assets/css/layout.scss'
import { getToken } from "@/utils/auth";
import { ElMessage } from "element-plus";
export default defineComponent({
    name: "layout",
    setup() {
        const state = reactive({
        })
        const router = useRouter()
        const goLogin = () => {
            router.push('/login')
        }
        onMounted(() => {
            const token = getToken()
            if(!token && process.env.VUE_APP_MODE === 'lawCopLogin'){
                ElMessage.warning('请从协同办公平台登录')
            }
            else if (!token && process.env.VUE_APP_MODE === 'oa') {
                ElMessage.warning('请从OA平台登录')
            }
            else if (!token) {
                ElMessage.warning('请检查是否拥有对应权限')
            }
        })
        return {
            ...toRefs(state),
            goLogin,
        }
    }
})
</script>
<style lang="scss" scoped>
.container {
    display: flex;
    flex-direction: column;
    padding-top: 300px;
    .img {
        display: block;
        margin: 0 auto;
        width: 500px;
    }
}
.box {
    margin: 0 auto;
    width: 800px;
    .tips {
        font-size: 24px;
        font-weight: 500;
        color: #333333;
        line-height: 33px;
        margin-bottom: 20px;
    }
}
</style>
