    <!-- 全局弹框gSelectionTable——多选已选待选-->
<template>
    <el-dialog v-model="visible" :title="title" :before-close="handleClose" :draggable="true" :close-on-click-modal="false"
        width="70%">
            <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList" />
                <div class="title">待选数据集</div>
                <g-table :data="pageData.tableData.list" :loading="pageData.tableData.loading" :autoHeight="true"
                    ref="chooseTableRef" @selection-change="handleSelectionChange"
                    :row-key="(row) => { return row.datasetNo }">
                    <el-table-column type="selection" width="60" reserve-selection />
                    <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item">
                    </g-table-column>
                </g-table>
                <pager v-model:current-page="pageData.query.pageNum" v-model:page-size="pageData.query.pageSize"
                    :total="pageData.tableData.total" @getList="getList">
                </pager>

                <div class="title" style="margin-top:20px">已选数据</div>
                <g-table :data="chooseList" :autoHeight="true" :row-key="(row) => { return row.id }">
                    <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item">
                    </g-table-column>
                    <el-table-column fixed="right" align="center" label="操作" width="60" label-class-name="handle-label">
                        <template #default="{ row }">
                            <el-button type="primary" text title="移除" @click="deleteChoose(row)">移除</el-button>
                        </template>
                    </el-table-column>
                </g-table>
            <span class="dialog-footer rowFlex">
                <el-button @click="close()">
                    取消
                </el-button>
                <el-button type="primary" @click="submitChoose">
                    保存
                </el-button>
            </span>


    </el-dialog>

</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, ref } from "vue"
import { ElMessage } from 'element-plus'
import { ElMessageSuccess } from "@/utils/index"
import { nextTick } from "process";

export default defineComponent({
    name: "gSelectionTable",
    components: {
    },
    props: {
        // 关闭函数
        close: {
            type: Function,
        },
        // 头部标题
        title: {
            type: String,
        },
        // 表格数据
        PageData: {
            type: Object as any,
        },
        // 分页查询函数
        getList: {
            type: Function,
        },
        // 返回选择的值
        callback: {
            type: Function,
        },
        // 回填选中的值
        setChooseList: {
            type: Array,
        },

    },
    setup(props, { emit }) {
        const state = reactive({
            visible: true,
            choose: '',
            chooseList: [],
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
        const chooseTableRef = ref(null)

        // 多选项改变时
        const handleSelectionChange = (val) => {
            state.chooseList = val

        }
        const handleClose = ()=>{
            props.close()
        }
        // 移除选中项
        const deleteChoose = (row) => {
            nextTick(() => {
                chooseTableRef.value.toggleRowSelection(row, false)
            })
        }
        // 提交保存
        const submitChoose = () => {
            if (state.chooseList.length === 0) {
                ElMessage.error('还没有选定任何数据！')
                return
            }
            props.callback(state.chooseList)
            ElMessageSuccess()
            props.close()
            
        }
        // 重新进入弹框，回填多选表格数据
        const setRowSelection = () => {
            let chooseList = props.setChooseList
            if (chooseList && chooseList.length != 0) {
                chooseList.forEach((item, index) => {
                    nextTick(() => {
                        chooseTableRef.value.toggleRowSelection(item, true)
                    })
                });
            }
        }
        onMounted(() => {
            state.pageData = props.PageData
            setRowSelection()
        })
        return {
            chooseTableRef,
            submitChoose,
            handleSelectionChange,
            setRowSelection,
            deleteChoose,
            handleClose,
            ...toRefs(state)
        };
    },
})
</script>
<style lang="scss" scoped>
:deep .el-radio .el-radio__label {
    display: none;
}
 .title{
    font-size: 16px;
    color: rgba(0, 0, 0, 0.85);
}
.dialog-footer{
    justify-content: center;
    margin-top: 10px;
}
</style>