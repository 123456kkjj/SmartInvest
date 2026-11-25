<template>
    <page>
        <div class="rowFlex left-cont">
            <!--左侧菜单树资源-->
            <div class="columnFlex elColTreeCls">
                <div class="title">菜单资源</div>
                <div class="filter-container">
                    <el-input  placeholder="菜单资源搜索" v-model="filterText" clearable></el-input>
                    <el-scrollbar class="g-m-t-16" style="height: 100%;">
                        <el-tree class="filter-tree" :data="store.getters.menuTreeData" node-key="id" highlight-current
                        :props="defaultProps" :filter-node-method="filterNode" ref="menuTree"
                        @node-click="getNodeData">
                    </el-tree>
                </el-scrollbar>
            </div>
        </div>
        <div class="tree-right-cont">
            <!--菜单操作-->
            <div class="g-m-b-16">
                <el-button type="primary" v-has="'system:menu:create'" @click="handleComponent('add')">新增</el-button>
                <el-button type="primary" :disabled="!pageData.formData.id" v-has="'system:menu:update'" @click="handleComponent('edit')">编辑</el-button>
                <el-button type="warning" :disabled="!pageData.formData.id" v-has="'system:menu:delete'" @click="handleComponent('del')">删除</el-button>
            </div>
                <g-simple-form v-model:form="getForm" :inline="true" width="100%" label-width="120px" v-if="type"
                    v-model:data="pageData.formData" v-model:isView="isView" :rules-ref="getFormRule" :submit="submit"
                    @onCancel="onCancel" />
            </div>
        </div>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, computed, watch, onBeforeMount  } from "vue"
import { postEdit, detail, postAdd, deleteSimple} from "./service/api"
import pageData from "./service/pageService"
import store from '@/store'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { ElMessageBox } from "element-plus"
export default defineComponent({
    name: "user",
    setup() {
        const menuTree = ref()
        const state = reactive({
            filterText: '',
            isView: true,
            itemData: null, // 查看中的数据
            treeData: [],
            treeDataOrigin: store.getters.menuTileDataRoot,
            type: '',
            defaultProps: {
                children: 'children',
                label: 'name'
            },
        })
        const filterNode = (value: string, data: { [key: string]: any }) => {
            if (!value) return true
            return data.name.includes(value)
        }
        const getForm = computed(() => {
            const type = (pageData.formData as any).type || 1
            if (type === 1) {
                return pageData.form1
            } else if (type === 2) {
                return pageData.form2
            } else if (type === 3) {
                return pageData.form3
            }
            return pageData.form1
        })
        const getFormRule = computed(() => {
            const type = (pageData.formData as any).type || 1
            if (type === 1) {
                return pageData.rulesRef1
            } else if (type === 2) {
                return pageData.rulesRef2
            } else if (type === 3) {
                return pageData.rulesRef3
            }
            return pageData.form1
        })
        // 菜单点击事件触发
        const getNodeData = (data?: any) => {
            state.type = 'view'
            state.isView = true

            detail({id:data.id}).then((res) => {
                const parentName = getTreeValue(res.data.parentId)
                pageData.formData = { ...res.data, parentName, visible: res.data.visible ? 1 : 0 }
            })
        }
        const getTreeValue = (id, key = 'parentId', getKey = 'name') => {
            const tRoot = store.getters.menuTileDataRoot
            const keyArr = tRoot.map(item => item.id)
            const index = keyArr.indexOf(id)
            if (index < 0) {
                return '未知'
            }
            const value = tRoot[index][getKey]
            return value
        }
        const getList = () => {
            store.dispatch("dict/getMenus");
        }


        const handleComponent = (type) => {
            state.type = type
            if (type != 'del') {
                state.isView = !state.isView
            }
            if(type == 'edit' && (pageData.formData as any).pid == 0){
                (pageData.formData as any).pid = undefined
            }
            if (type == 'add') {
                pageData.formData = {}
                state.isView = false
            }
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此菜单吗?", "提示").then(() => {
                    const data = { id: (pageData.formData as any).id }
                    deleteSimple({id:data.id}).then((res) => {
                        getList()
                        ElMessageSuccess()
                    })

                }).catch(() => {
                    ElMessageCancel()
                });
            }
        }
        const handleAdd = () => {
            pageData.formData = {}
        }
        const submit = (formData) => {
            let reqObj = formData.id ? postEdit : postAdd
            if (!formData.icon) {
                formData.icon = ''
            }
            reqObj(formData).then((res) => {
                ElMessageSuccess()
                getList()
                const data = { id: formData.id || res.data }
                getNodeData(data)
            })
        }
        const onCancel = () => {
            if (state.type == 'add') {
                pageData.formData = {}                  
            }
            state.isView = true
        }

        watch(() => state.filterText, (val) => {
            menuTree.value!.filter(val)
        })

        onBeforeMount(() => {
            store.dispatch("dict/getDict", ['common_status', 'system_boolean', 'system_menu_type']);
        })
        onMounted(() => {
            getList()
        })

        return {
            pageData,
            getList,
            handleComponent,
            close,
            filterNode,
            getNodeData,
            handleAdd,
            submit,
            onCancel,
            ...toRefs(state),
            getForm,
            getFormRule,
            menuTree,
            store,
        }
    }
})
</script>
<style lang="scss" scoped>

.elColTreeCls {
    overflow: scroll;
    overflow-x: hidden;
}
.elColTreeCls .el-tree {
    border: none;
}
.el-button:focus{
    color: black;
}
</style>