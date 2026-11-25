<template>
    <el-table class="gTable" ref="table" :data="data" :height="autoHeight ? undefined : '500px'" :maxHeight="maxHeight"
        fit v-loading="loading" @sort-change="sortChange" @filter-change="filterChange"
        @selection-change="selectionChange" @toggleRowSelection="toggleRowSelection" @setCurrentRow="setCurrentRow">
        <slot></slot>
    </el-table>
</template>
<script lang="ts">
import {
    defineComponent,
    PropType,
    ref,
    reactive,
    onMounted,
    getCurrentInstance,

} from "vue";
import { deepCopy } from '@/utils/index'
import { ElTable } from 'element-plus'
import { nextTick } from "process";

export default defineComponent({
    props: {
        data: Array,
        loading: Boolean,
        query: Object as any,
        getList: Function,
        maxHeight: [String, Number],
        autoHeight: {
            type: Boolean,
            default: false
        },
    },
    setup(prop, { emit }) {
        let dataSort = reactive({
            orderBy: '',
            defaultSort: {},
        })
        const table = ref<InstanceType<typeof ElTable>>()

        onMounted(() => {
            if (!prop.query) return
            dataSort.orderBy = prop.query.orderBy || 'crtTime_descending'
            let orderBy = typeof prop.query.orderBy === 'string' ? prop.query.orderBy : prop.query.orderBy[0]
            orderBy = orderBy.split('_')
            dataSort.defaultSort = {
                prop: orderBy[0],
                order: orderBy[1]
            }
        })
        // 表格排序
        const sortChange = (sort) => {
            if (sort.order) {
                dataSort.orderBy = sort.prop + '_' + sort.order
            }
            emit('update:query', dataSort)
            emit('getList')
        }
        // 表格筛选
        const filterChange = (filter) => {
            const searchData = deepCopy(prop.query)
            for (const key in filter) {
                searchData[key] = filter[key][0]
                emit('update:query', searchData)
            }
            emit('getList')
        }
        // 批量选择
        const selectionChange = (val) => {
            emit('update:selected', val)
        }
        // 用于多选表格，切换某一行的选中状态
        const toggleRowSelection = (row, selected?) => {
            nextTick(() => {
                table.value.toggleRowSelection(row, selected)
            })
        }
        // 用于单选表格，设定某一行为选中行，
        const setCurrentRow=(row)=>{
            nextTick(()=>{              
                table.value.setCurrentRow(row)
            })
        }
        const clearSelection=()=>{
            nextTick(()=>{              
                table.value.clearSelection()
            })
        }
        return {
            dataSort,
            table,
            sortChange,
            filterChange,
            selectionChange,
            toggleRowSelection,
            setCurrentRow,
            clearSelection,
        }
    }
})
</script>
<style lang="scss">
</style>