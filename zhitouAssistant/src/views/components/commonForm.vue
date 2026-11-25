<template>
    <el-dialog v-model="visible" :before-close="handleClose" :draggable="true" :close-on-click-modal="false" v-bind="$attrs">
        <g-simple-form :form="form" :inline="true" :label-width="labelWidth"
            v-model:data="formData"
            :view="false"
            :rules-ref="formRules" :submit="pageSubmit" @onCancel="handleClose"
        />
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs } from 'vue'

export default defineComponent({
    props: {
        close: {
            type: Function,
        },
        form: {
            type: Array,
        },
        formRules: {
            type: Object,
        },
        data: {
            type: Object,
        },
        submit: {
            type: Function,
        },
        cancel: {
            type: Function,
        },
        labelWidth: {
            type: String,
            default: '150px',
        }
    },
    setup(prop) {
        const state = reactive({
            visible: true,
            formData: {},
        })
        const handleClose = () => {
            prop.cancel && prop.cancel()
            state.visible = false
            prop.close(300)
        }
        const init = () => {
            console.log(prop.data)
            state.formData = { ...prop.data }
        }
        const pageSubmit = async () => {
            console.log(state.formData)
            await prop.submit && prop.submit(state.formData)
            handleClose()
        }

        onMounted(() => {
            init()
        })
        return {
            ...toRefs(state),
            handleClose,
            pageSubmit,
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
