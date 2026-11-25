<template>
    <div class="g-flex box" @click="$emit('toggleWebContent')">
        <img class="icon-12 g-m-r-6" src="@/assets/img/chat/internet.svg" alt="">
        <span class="g-m-r-6">已搜索到{{ data?.length || 0 }}个网页</span>
        <el-icon class="icon-14"><ArrowRight /></el-icon>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs } from 'vue'
export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
    },
    components: {

    },
    setup(prop) {
        const state = reactive({
            activeCollapse: '',
            label: '',
        })
       
        onMounted(() => {
        })
        
        return {
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.box {
    padding: 10px 16px;
    background-color: #EAF2FF;
    width: max-content;
    border-radius: 6px;
    font-size: 15px;
    color: #384D6B;
    cursor: pointer;
}
</style>
