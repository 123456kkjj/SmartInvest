<template>
    <page>
        <div class="rowFlex left-cont">
            <div class="columnFlex elColTreeCls"> 
                <div class="title">部门管理</div>
                <div class="filter-area">
                    <el-input placeholder="部门搜索" v-model="filterText" clearable></el-input>
                    <el-scrollbar style="height: auto">
                        <el-tree :data="treeData"
                            ref="deptTree" 
                            :props="defaultProps"
                            default-expand-all 
                            highlight-current 
                            node-key="id"
                            :filter-node-method="filterNode"
                            @node-click="getNodeData">
                            <template #default="{ node }">
                                <span :title="node.label">{{node.label}}</span>
                            </template>
                        </el-tree>
                    </el-scrollbar>
                </div>
            </div>
            <div class="tree-right-cont" style="overflow: auto">
                <div class="button-area">
                        <el-button type="primary" v-has="'dept:add'" @click="handleComponent('add')">新建</el-button>
                        <el-button type="primary" :disabled="!pageData.formData.id" v-has="'dept:edit'" @click="handleComponent('edit')">修改</el-button>
                        <el-button type="danger" :disabled="!pageData.formData.id" v-has="'dept:delete'" @click="handleComponent('del')">删除</el-button>
                </div>
                <g-simple-form :form="pageData.form" v-model:data="pageData.formData"
                    :rules-ref="pageData.rulesRef" :isView="isView" :submit="submit" @onCancel="onCancel"></g-simple-form>
            </div>
        </div>
    </page>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, ref, toRefs, watch } from 'vue'
import {page, detail, addDept, modifyDept, deleteSimpleDept} from './service/api'
import pageData from './service/pageService'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { ElMessageBox, ElTree } from "element-plus"
import store from '@/store'
export default defineComponent({
    setup(){
        const state = reactive({
            filterText: '',
            type: '',
            isView: true,
            treeData: [],
            defaultProps: {
                children: 'children',
                label: 'deptName',
            },
        })
        const deptTree = ref<InstanceType<typeof ElTree>>()
        let currentDeptId = ref<any>(-1)
        const getList = () => {
            page(state.filterText).then((res) => {
                state.treeData = res.data
                // store.commit('dict/SET_DEPTTREE', state.treeData)
                store.commit('dict/updateDict', { name: 'deptTree',value: state.treeData})
            })
        }
        const handleComponent = (type) => {
            state.type = type;
            if(type != 'del'){
                state.isView = false
            }
            if(type == 'add'){
                pageData.formData = {}
            }
            console.log("pageData.formData",pageData.formData)
            if(type == 'del'){                             
                ElMessageBox.confirm("确定删除此部门吗?", "提示").then(() => {
                    deleteSimpleDept((pageData.formData as any).id).then(() => {
                        pageData.formData = {}
                        getList()
                        ElMessageSuccess()
                    })
                }).catch(() => {
                    ElMessageCancel()
                })
            }

        }
        const getNodeData = (data?:any) => {
            if(state.type == 'add'){
                return
            }
            currentDeptId = data.id
            detail(data.id).then((res) => {
                pageData.formData = res.data             
            }).catch(() => {
                
                })
        }
        const submit = (formData) => {
            let reqObj = formData.id ? modifyDept : addDept
            reqObj(formData).then(()=>{
                state.type = undefined
                pageData.formData = {}
                state.isView = true
                ElMessageSuccess()
                getList()
            })

        }
        const onCancel = () => {
            if(state.type == 'add'){                
                pageData.formData = {}
            }else if(state.type == 'edit'){
                getNodeData(pageData.formData)
            }
            state.isView = true
            state.type = undefined
        }
        const filterNode = (value: string, data: any) => {
            if (!value) return true
            return data.deptName.includes(value)
        }
        onMounted(() => {            
            getList()
        })
        watch(() => state.filterText, (val) => {            
            deptTree.value.filter(val)
        })
        return {
            pageData,
            deptTree,
            currentDeptId,
            getList,
            submit,
            onCancel,
            getNodeData,
            addDept,
            modifyDept,
            filterNode,
            handleComponent,
            ...toRefs(state),
        }
    }
})
</script>
<style lang="scss" scoped>
    .right-area{
        margin-left: 20px;
        padding: 20px;
        background-color: #fff;
        height: 100%;
    }
    .button-area{
        padding-bottom: 20px;
    }
    .el-button:focus{
        color: black;
    }
    
</style>