<template>
    <el-table-column v-if="!value.isHide" :prop="value.prop" :min-width="minWidth" :width="value.width" :align="value.align" :column-key="value.columnKey"
     :filters="filters" :filter-multiple="value.multiple || false" :filter-method="value.filters ? filterMethod : null" 
     :label="value.label"
     :sortable="value.sortable ? 'custom' : false" :show-overflow-tooltip="true">
        <template #default="{ row }">           
            <span v-if="value.dict" :class="addClass(row)">
                <template v-if="store.getters[value.dict] && store.getters[value.dict][0]?.color">
                    <div class="rowFlex">
                        <div class="status-circle" :style="{backgroundColor: dictColorfilter(value.dict,row[value.prop])}"></div>
                        <!-- {{ store.getters[value.dict] }} -->
                        {{dictfilter(value.dict,row[value.prop])}}
                    </div>
                </template>
                <template v-else>
                    {{dictfilter(value.dict,row[value.prop])}}
                </template>
            </span>
            <span v-else>{{row[value.prop]}}</span>
        </template>
        
    </el-table-column>
</template>
<script lang="ts">
    import {
        defineComponent,
        onMounted,
        getCurrentInstance,
        ref,
        reactive,
        computed
    } from "vue";
    import store from '@/store'
    import {dictfilter, dictColorfilter} from '@/utils/index'
export default defineComponent({
    props: {
        value: Object as any,
    },
    setup(prop){
        const filters = computed<any>(() =>{
            if (typeof prop.value.filters == 'string') {
                return store.state.dict[prop.value.filters]
            } else {
                return prop.value.filters
            }
        })
        const minWidth = computed<any>(() =>{
            return prop.value.minWidth || 120
        })
        const addClass = (row) => {
            const className = prop.value.className || ''
            if (prop.value.status) {
                return className + ' color-' + prop.value.status[row[prop.value.prop]]
            } else {
                return className + ''
            }
        }
        const filterMethod = ()=>{
            return true
        }
        return {
            store,
            filterMethod,
            filters,
            minWidth,
            addClass,
            dictfilter,
            dictColorfilter,
        }
    }
})
</script>
<style scoped>
.color-green,
.color-orange,
.color-red,
.color-blue,
.color-cyan {
    font-weight: bold;
    color: #67C23A;
}

.color-orange {
    color: #E6A23C;
}

.color-red {
    color: #F56C6C;
}

.color-blue {
    color: #409EFF;
}

.color-cyan {
    color: #00CC99;
}
</style>