<template>
    <el-dialog v-model="visible" title="播放视频" :before-close="handleClose" :draggable="true" :close-on-click-modal="false">
        <!-- {{ previewUrl }} -->
        <video :src="previewUrl" controls="true" autoplay></video>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs } from 'vue'

export default defineComponent({
    props: {
        previewUrl: {
            type: String
        },
        close: {
            type: Function,
        },
    },
    setup(prop) {
        const state = reactive({
            visible: true,
        })
        const handleClose = () => {
            prop.close()
        }
        return {
            handleClose,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
video{
    width: 100%;
    height: 100%;
}
</style>
