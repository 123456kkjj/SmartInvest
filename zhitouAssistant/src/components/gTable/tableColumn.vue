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
                    <span>{{dictfilter(value.dict,row[value.prop])}}</span>
                    <span v-if="value.showDictValue">（{{ row[value.prop] }}）</span>
                </template>
            </span>
            <el-tooltip effect="dark" placement="top" v-else-if="value.type === 'buttonView'">
                <template #content>
                    <div class="content">{{ row[value.prop] }}</div>
                </template>
                <el-button @click="viewDetail(row[value.prop])">查看详情</el-button>
            </el-tooltip>
            <span v-else-if="value.isDateTime">{{ datetime(row[value.prop]) || '--' }}</span>
            <span v-else>{{row[value.prop]}}</span>
            
        </template>
    </el-table-column>

    <!-- 查看详情 -->
    <el-dialog v-model="page.detailDialog" title="查看详情" width="1000" append-to-body>
        <div class="detail-content">{{ page.detailInfo }}</div>
        <template #footer>
            <div class="dialog-footer">
                <el-button @click="copyHandler(page.detailInfo)">复制</el-button>
                <el-button @click="page.detailDialog = false">取消</el-button>
                <el-button type="primary" @click="page.detailDialog = false">确认</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script lang="ts">
    import {
        defineComponent,
        onMounted,
        getCurrentInstance,
        ref,
        reactive,
        computed,
        toRefs
    } from "vue";
    import store from '@/store'
    import {dictfilter, dictColorfilter, copyHandler } from '@/utils/index'
import moment from 'moment'
export default defineComponent({
    props: {
        value: Object as any,
    },
    setup(prop){
        const state = reactive({
            page: {
                detailDialog: false,
                detailInfo: '',
            }
        })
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

        const datetime = computed<any>(() => (timestamp) => {
            if (timestamp) {
                return moment(timestamp).format('YYYY-MM-DD HH:mm:ss')
            }
        })
        const viewDetail = (text) => {
            state.page.detailInfo = text
            state.page.detailDialog = true
        }
        return {
            ...toRefs(state),
            store,
            filterMethod,
            filters,
            minWidth,
            addClass,
            dictfilter,
            dictColorfilter,
            viewDetail,
            copyHandler,
            datetime,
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
.content {
    word-break: break-all;
}
</style>