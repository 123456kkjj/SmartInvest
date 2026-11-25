<template>
    <el-dialog
        :model-value="visible"
        title="预览文件"
        :close-on-click-modal="false"
        :before-close="onClose">
         <v-md-preview :text="text"></v-md-preview>
    </el-dialog>    
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs } from 'vue'
export default defineComponent({
    props: {
        close:{
            type:Function
        },
        text: {
            type: String,
            default: ''
        }
    },
    setup(prop, context) {
        const state = reactive({
            visible: true,
            text: '# 测试',
        })
        const onClose = () => {
            prop.close()
        }
        onMounted(() => {
            state.text = prop.text
        })
        return {
            onClose,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="sass" scoped>

</style>
