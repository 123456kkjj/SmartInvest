<template>
    <div class="searchBox_container">
        <el-form :model="initForm" ref="formRef" label-width="auto" :inline="true" :class="[spaceBetween && 'space-between']">
            <div class="search-left">
                <el-form-item v-for="(column, index) in columns" :key="index" :label="column.label">
                    <!-- slot -->
                    <template v-if="column.slot">
                        <slot :name="column.slot"></slot>
                    </template>
                    <!-- 数字输入框 -->
                    <el-input v-else-if="column.type == 'number'" type="number" clearable @keyup.enter="getData"
                        v-model="initForm[column.prop]"> </el-input>
                    <!-- 日期选择器 -->
                    <el-date-picker v-else-if="column.type == 'date-picker'" type="daterange" value-format="YYYY-MM-DD"
                        v-model="initForm[column.prop]" range-separator="至" start-placeholder="开始日期"
                        unlink-panels
                        end-placeholder="结束日期" class="form-basic-width100">
                    </el-date-picker>
                    <!-- 日期时间选择器 -->
                    <el-date-picker v-else-if="column.type == 'date-time-range'" type="datetimerange"
                        v-model="initForm[column.prop]" range-separator="至" start-placeholder="开始时间" end-placeholder="结束时间"
                        unlink-panels value-format="YYYY-MM-DD HH:mm:ss" :default-time="column.defaultTime"
                         class="form-basic-width100">
                    </el-date-picker>
                    <!-- 选择框 -->
                    <el-select v-else-if="column.type == 'select'" clearable placeholder="请选择" filterable
                        v-model="initForm[column.prop]">
                        <template v-if="column.dict && !column.valueType">
                            <el-option v-for="item in data.dict[column.dict]" :key="item.value" :label="item.label"
                                :value="item.value">
                                <span>{{ item.label }}</span>
                            </el-option>
                        </template>
                        <template v-else-if="column.dict && column.valueType == 'int'">
                            <el-option v-for="item in data.dict[column.dict]" :key="item.value" :label="item.label"
                                :value="Number(item.value)">
                                <span>{{ item.label }}</span>
                            </el-option>
                        </template>
                        <template v-else>
                            <el-option v-for="item in column.data" :key="item.value" :label="item.label"
                                :value="item.value">
                                <span>{{ item.label }}</span>
                            </el-option>
                        </template>
                    </el-select>
                    <!-- 文本 -->
                    <span v-else-if="column.type == 'text'">{{ column.text }}</span>
                    <!-- 勾选框 -->
                    <el-checkbox v-else-if="column.type == 'checkbox'" v-model="initForm[column.prop]">{{column.text}}</el-checkbox>
                     <!-- 组织树 -->
                    <el-tree-select v-model="initForm[column.prop]" v-else-if="column.type == 'tree'"
                        :node-key="column.nodeKey || column.id"
                        :props="column.defaultProps || { children: 'children', label: 'label' }" placeholder="请选择"
                        :data="data.dict[column.dict]"  filterable clearable default-expand-all
                        check-strictly />
                    <!-- 默认文本输入框 -->
                    <el-input v-else clearable placeholder="请输入" @keyup.enter="getData" v-model.trim="initForm[column.prop]" :maxlength="column.maxLength?column.maxLength:100">
                    </el-input>
                </el-form-item>
            </div>
            <div class="search-right">
                <el-form-item style="margin-left:0px">
                    <slot name="right-content"></slot>
                    <el-button type="primary" @click="getData" :loading="loading">
                        搜索
                    </el-button>
                    <el-button @click="reset">
                        重置
                    </el-button>
                </el-form-item>
            </div>
        </el-form>
    </div>
</template>
<script lang="ts">
import {
    defineComponent, onMounted, ref, reactive, PropType
} from "vue"
import store from '@/store'
import { FormItem } from "./data"
import { deepCopy } from '@/utils/index'
export default defineComponent({
    props: {
        columns: Array as any,
        form: {
        /** 表格数据 */ type: Object as PropType<FormItem[]>,
        },
        getList: Function,
        loading: {
            type: Boolean,
            default: false
        },
        spaceBetween: {
            type: Boolean,
            default: true,
        }
    },
    setup(prop, { emit }) {
        const data = reactive({
            size: 'small',
            dict: store.state.dict
        })
        const initForm = ref<any>({})
        onMounted(() => {
            initForm.value = deepCopy(prop.form)
        })
        const reset = () => {
            // for (const key in initForm.value) {
            //     if (key != 'pageNum' && key != 'pageSize' && key != 'orderBy') {
            //         initForm.value[key] = undefined
            //     }
            // }
            prop.columns.forEach((item, index) => {
                for (const key in initForm.value) {
                    if (key === item.prop && !item.unClear) {
                        initForm.value[key] = undefined
                    }
                }
            })
            getData()
        }
        const getData = () => {
            emit('update:form', initForm.value)
            emit('getList')
        }
        return {
            data,
            initForm,
            reset,
            getData,
        }
    }
})
</script>
<style lang="scss" scoped>
.searchBox_container {
    text-align: left;
    margin-left: 8px;

    :deep .el-form {
        display: flex;
        &.space-between {
            justify-content: space-between;
        }
    }

    .el-input {
        width: 194px;
        height: 32px;
        font-size: 15px;
        font-family: PingFang SC-Medium, PingFang SC;
        font-weight: 500;
        border-radius: 2px 2px 2px 2px !important;

    }

    .el-input__wrapper {
        color: rgba(0, 0, 0, 0.4500);
        padding: 6px 6px 6px 16px;
    }

    .el-form-item {
        margin-right: 16px;
        margin-bottom: 20px !important;
    }
    .search-left{
        // width: calc(100% - 140px);
    }
    .search-right {
        margin-right: 0 !important;
        min-width: 136px;
        flex-wrap: nowrap;
        .el-form-item__label-wrap {
            margin-left: 0px !important;
        }
        .el-form-item__content {
            justify-content: flex-end;
        }
        .el-form-item {
            margin-right: 0;
        }
    }

    .el-form-item__label {
        font-size: 15px;
        font-family: PingFang SC-Regular, PingFang SC;
        font-weight: 400;
        color: rgba(0, 0, 0, 0.8500);
        line-height: 32px;
    }



    .select-trigger .el-input__inner {
        width: 131px;
    }


}
.form {
    width:100%;
    // justify-content: space-between;
}
</style>