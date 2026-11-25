<template>
    <el-dialog
        :model-value="visible"
        title="预览文件"
        class="dialogContent"
        :close-on-click-modal="false"
        width="1000"
        :before-close="onClose">
        <div class="box" ref="pdfBoxRef">
            <!-- <div class="shadow" :class="isShadowEventThrough && 'event-none'" oncontextmenu="return false;" @click.right="shadowHandler"></div> -->
            <iframe
                :src="url"
                type="application/x-google-chrome-pdf"
                width="100%"
                height="800px"
                class="iframe"
            />
        </div>
    </el-dialog>    
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, ref } from 'vue'
export default defineComponent({
    props: {
        url: {
            type: String,
            default: '',
        },
        close:{
            type:Function
        }
    },
    setup(prop, context) {
        let shadowEvent
        const pdfBoxRef = ref()
        const state = reactive({
            visible: true,
            url: '',
            isShadowEventThrough: false,
        })
        const onClose = () => {
            state.visible = false
            prop.close(300)
        }
        const shadowHandler = () => {
            console.log('click')
        }
        const closeShadowEventThrough = () => {
            shadowEvent = setTimeout(() => {
                console.log('close')
                state.isShadowEventThrough = false
            }, 600)
        }
        onMounted(() =>{
            state.url = prop.url + '?page=hsn#toolbar=0'
            // pdfBoxRef.value.addEventListener('wheel', () => {
            //     state.isShadowEventThrough = true
            //     clearTimeout(shadowEvent)
            //     closeShadowEventThrough()
            // })
        })
        return {
            onClose,
            ...toRefs(state),
            shadowHandler,
            pdfBoxRef,
        }
    },
})
</script>
<style lang="scss" scoped>
.box {
    position: relative;
    height: 600px;
}
.shadow {
    position: absolute;
    top: 0;
    left: 0;
    width: calc(100% - 20px);
    height: 100%;
    z-index: 1;
    opacity: 0;
}
.iframe {
    position: relative;
    width: 100%;
    height: 100%;
    z-index: 0;
}
.event-none {
    pointer-events: none;
}
</style>
