<template>
    <el-dialog
    :model-value="visible"
    :title="type == 'edit' ? '编辑' : type == 'detail' ? '详情':'新增'"
    :before-close="handleClose"
    :draggable="true"
    :close-on-click-modal="false"
    width="800px"
  >
  <g-simple-form :form="pageData.form" :inline="true" width="45%" label-width="120px"
        :data="pageData.formData" @onCancel="handleClose" :rules-ref="pageData.rulesRef"
        :submit="submit" :isView="type == 'detail'"/>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onBeforeMount, } from "vue";
import pageData from "../service/pageService";
import { handleClearData } from '@/utils/index'
import { add, edit } from "../service/api"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
export default defineComponent({
    props: {
        type: {
            type: String,
        },
        id: {
            type: String,
        },
        getList: {
            type: Function
        },
        close: {
            type: Function,
        },
    },
    setup(prop) {
        const state = reactive({
            visible: true,
            refresh: undefined,
        });
        const handleClose = () =>{
            prop.close()
        }
        const submit = (formData) => {
            let api = prop.type == 'edit'? edit:add
            api(formData).then(() => {
                prop.getList();
                ElMessageSuccess();
                handleClose()
            })
        }
        onBeforeMount(() => {
        })
        return {
            submit,
            pageData,
            handleClose,
            ...toRefs(state),
        };
    },
    
})
</script>
<style lang="scss" scoped>

</style>
