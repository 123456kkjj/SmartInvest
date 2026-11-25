<template>
    <page>
        <div class="rowFlex left-cont">
            <div class="columnFlex elColTreeCls"> 
                <div class="title">组织管理</div>
                <div class="filter-area">
                    <el-input placeholder="组织搜索" v-model="filterText" clearable></el-input>
                    <el-scrollbar style="height: 400px">
                        <el-tree :data="treeData"
                            ref="orgsTree" 
                            default-expand-all 
                            :props="defaultProps"
                            highlight-current 
                            node-key="orgCode"
                            :filter-node-method="filterNode"
                            @node-click="getNodeData">
                        </el-tree>
                    </el-scrollbar>
                </div>
            </div>
            <div class="tree-right-cont">
                <div class="button-area">
                        <el-button type="primary" v-has="'org:add'" @click="handleComponent('add')">新建</el-button>
                        <el-button type="primary" :disabled="!pageData.formData.id" v-has="'org:edit'" @click="handleComponent('edit')">修改</el-button>
                        <el-button :disabled="!pageData.formData.id" v-has="'org:delete'" @click="handleComponent('del')">删除</el-button>
                </div>
                <g-simple-form :form="pageData.form" v-model:data="pageData.formData"
                    :rules-ref="pageData.rulesRef" :isView="isView" :submit="submit" @onCancel="onCancel"></g-simple-form>
            </div>
        </div>
    </page>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, ref, toRefs, watch } from 'vue'
import {detail, addOrgs, editOrgs, deleteSimpleOrg} from './service/api'
import { getOgrs} from '@/api/com'
import pageData from './service/pageService'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { ElMessageBox, ElTree } from "element-plus"
import {dictfilter,handleClearData} from '@/utils/index'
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
                label: 'orgName',
            },
        })
        const orgsTree = ref<InstanceType<typeof ElTree>>()
        const getList = () => {
            getOgrs({orgType:1}).then((res) => {
                state.treeData = res.data
                store.commit('dict/updateDict', { name: 'orgTree',value: state.treeData})
            })
        }
        const handleComponent = (type) => {
            state.type = type;
            if(type != 'del'){
                state.isView = !state.isView
            }
            if (type == 'add') {
                handleClearData(pageData.formData,['orgType','orderNum'])
            }
            if(type == 'del'){
                if(!pageData.formData.id) return                          
                ElMessageBox.confirm("确定删除此行政区域吗?", "提示").then(() => {
                    deleteSimpleOrg((pageData.formData as any).id).then(() => {
                        handleClearData(pageData.formData,[])
                        getList()
                        ElMessageSuccess()
                    })
                }).catch(() => {
                    ElMessageCancel()
                })
            }

        }
        const getNodeData = (data?:any) => {
            detail(data.id).then((res) => {
                pageData.formData = res.data      
            }).catch(() => {
                
            })
        }
        const submit = (formData) => {
            let reqObj = formData.id ? editOrgs : addOrgs
            reqObj(formData).then(()=>{
                handleClearData(pageData.formData,[])
                ElMessageSuccess()
                getList()
            })

        }
        const onCancel = () => {
            if(state.type == 'add'){                
                handleClearData(pageData.formData,['orgType','orderNum'])
            }
            state.isView = true
        }
        const filterNode = (value: string, data: any) => {
            if (!value) return true
            return data.orgName.includes(value)
        }
        onMounted(() => {  
            store.dispatch("dict/getDict", ["org_type"]);            
            getList()
        })
        watch(() => state.filterText, (val) => {            
            orgsTree.value.filter(val)
        })
        return {
            store,
            pageData,
            orgsTree,
            getList,
            submit,
            onCancel,
            getNodeData,
            dictfilter,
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