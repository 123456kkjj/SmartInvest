<template>
  <div></div>
</template>

<script>
import { reactive, toRefs, computed, onBeforeMount, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import { ElMessage } from "element-plus"
import { toTalkConversion, getToken } from '@/utils/auth'

export default {
    components:{
    },
    setup(){
        const router = useRouter()
        const state = reactive({
        })

        const init = () => {
            const t = getToken()
            if (!t) {
                router.push('/login')
            }

            toTalkConversion()
        }
        onBeforeMount(() => {
        })
        onMounted(() => {
            init()
        });
        return {
            ...toRefs(state),
        }
    }
    
}
</script>

<style lang="scss" scoped>
</style>