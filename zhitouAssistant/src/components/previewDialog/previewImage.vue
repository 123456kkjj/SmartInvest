<template>
    <el-dialog
        :model-value="visible"
        title="预览文件"
        class="dialogContent"
        :close-on-click-modal="false"
        :before-close="onClose">
        <img id="image" :src="url" />
    </el-dialog>    
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, watch } from 'vue'
export default defineComponent({
    props: {
        url: {
            type: String,
            default: '',
        },
        close:{
            type:Function
        },
        isRawFile: {
            type: Boolean,
            default: false
        },
    },
    setup(prop, context) {
        const state = reactive({
            visible: true,
            url: '',
        })
        const onClose = () => {
            prop.close()
        }
        onMounted(() =>{
            if(prop.isRawFile){
                const reader = new FileReader(); // 创建 FileReader 对象
                reader.onload = function (e) {
                    let image: any = document.getElementById('image')
                    image.src = e.target.result
                };
                reader.readAsDataURL((prop.url) as any); // 读取文件内容为 Data URL
            }else{
                state.url = prop.url
            }

        })
        return {
            onClose,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
#image{
    max-width: 100%;
}
</style>
