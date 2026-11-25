<template>
    <el-form :inline="true" ref="formRef" label-width="auto">
        <template v-for="(item,index) in form" :key="index">
            <el-form-item :label="item.label" style="width:45%" v-if="item.type != 'hide'">
                <span v-if="item.dict" :title="dictfilter(item.dict,formData[item.prop])">{{dictfilter(item.dict,formData[item.prop])}}</span>
                <span v-else :title="formData[item.prop]">{{formData[item.prop]}} </span>
            </el-form-item>
        </template>
    </el-form>
</template>
<script lang="ts">
    import { defineComponent} from "vue"
    import {dictfilter} from '@/utils/index'
    export default defineComponent({
        name: "formText",
        props: {
            formData:{
                type:Object as any
            },
            form:{
                type:Array as any
            },
        },
        setup(props, { emit }) {
            return {
                dictfilter
            }

        }
    })
</script>
<style lang="scss"  scoped>
span{
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
}
</style>