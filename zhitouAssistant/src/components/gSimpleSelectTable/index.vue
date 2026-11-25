<template>
    <el-dialog v-model="visible" :title="title ? title : '选择'" :before-close="handleClose" :draggable="true"
        :close-on-click-modal="false" width="70%">
           <!--tab切换头部-->
           <el-tabs v-model="tabType" type="card" class="demo-tabs" @tab-change="changeData" v-if="tabData && tabData.show" style="margin-bottom:20px">
                <el-tab-pane  :label="item.label" :name="item.key" v-for="(item,index) in tabData.tabList" :key="index">                
                </el-tab-pane>
            </el-tabs>
        <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
        <g-table :data="pageData.tableData.list" @row-click="showRow" ref="tableRef" highlight-current-row height='500px'
            :loading="pageData.tableData.loading" :autoHeight="true" :row-key="(row) => { return row.modelTransformId || row[selectedName] }">
            <el-table-column align="center" label="选择" width="60">
                <template #default="{ row }">
                    <el-radio v-model="choose" :label="row[selectedName]"><span></span></el-radio>
                </template>
            </el-table-column>
            <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item">
            </g-table-column>
        </g-table>
        <div class="g-selectTable-footer">
            <pager v-model:current-page="pageData.query.pageNum" v-model:page-size="pageData.query.pageSize"
                :total="pageData.tableData.total" @getList="getList"> </pager>
        </div>
        <div class="g-text-center" style="width: 100%;margin-top: 20px;">
            <el-button type="primary" @click="submitChoose">
                选定
            </el-button>
            <el-button @click="handleClose()">
                取消
            </el-button>
        </div>
    </el-dialog>

</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, ref, watch } from "vue"
import { ElMessage } from 'element-plus'
import { ElMessageSuccess } from "@/utils/index"
import { nextTick } from "process";

export default defineComponent({
    name: "gSimpleSelectTable",
    components: {
    },
    props: {
        title: {
            type: String
        },
        tableData: Object as any,
        close: {
            type: Function
        },
        callback: {
            type: Function
        },
        getList: {
            type: Function,
        },
        setChoose: {
            type: Object as any,
        },
        tabData:{
            type:Object as any
        },
        changeType: {
            type: Function,
        },
        //匹配的id名字
        selectedName: {
            type: String,
            default: 'id'
        }

    },
    setup(props, { emit }) {
        const state = reactive({
            visible: true,
            choose: ref<number>(),
            currentRow: {},
            tabType:undefined,
            pageData: {
                searchForm:{},
                tableData:{
                    list:[],
                    total:0,
                    loading:false,
                    TableHead:ref<object>({})
                },
                query:{
                    pageNum:1,
                    pageSize:10,
                },
                
            },
        });
        const tableRef = ref(null)

        const showRow = (row?: any) => {
            state.choose = row.modelTransformId || row[props.selectedName]
            state.currentRow = row
        }

        // 选定以后
        const submitChoose = () => {
            if (!state.choose) {
                ElMessage.error('还没有选定任何数据！')
                return
            }
            props.callback(state.currentRow)
            ElMessageSuccess()
            props.close()
            emit('changeType',1)
        }
        // 重新进入弹框，回填单选表格数据
        const setSelection = () => {
            if (props.setChoose.length != 0) {
                props.tableData.tableData.list.forEach((item, index) => {
                    if (item[props.selectedName] === props.setChoose.id) {
                        state.choose = item[props.selectedName],
                            state.currentRow = item,
                            nextTick(() => {
                                tableRef.value.setCurrentRow(item)
                            })
                    }
                })
            }
        }

        const changeData = (e) =>{
            props.changeType(e)
        }
        const handleClose = ()=>{
            props.close()
        }
        watch(
            () => state.pageData,
            () => {
                setSelection()
            },
            { deep: true }

        );


        onMounted(() => {
            state.pageData = props.tableData
            if(props.tabData){
                state.tabType = props.tabData.tabType
            }
            setSelection()
        })

        return {
            submitChoose,
            setSelection,
            showRow,
            tableRef,
            handleClose,
            changeData,
            ...toRefs(state),

        };
    },
})
</script>
<style lang="scss" scoped>
.g-selectTable-footer {

    background-color: #fff;
    display: flex;
    justify-content: flex-end;
    font-size: 15px;
    font-family: PingFang SC-Regular, PingFang SC;
    font-weight: 400;
    color: #1D2129;

}
</style>