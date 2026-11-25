<!--
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-08-12 16:31:45
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-09-01 15:33:23
 * @FilePath: \zhitouAssistant\src\views\aiDoc\docEditor\components\catalogue.vue
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
-->
<template>
  <div class="content">
    <el-tabs
    v-model="activeName"
    type="card"
    class="demo-tabs"
    @tab-click="handleClick"
  >
    <el-tab-pane label="商务标" name="0">
       <div id="treecon">
         <el-tree
            class="businessTree"
            ref="businessTree"
            style="max-width: 350px"
            :data="form.businessCatalog"
            :props="pageData.defaultProps"
            node-key="id"
            @node-click="handleBusinessNodeClick"
            :current-node-key="currentBusinessKey" 
            :highlight-current="true"
            :default-expand-all="true"
            :expand-on-click-node="false"
          />
      </div>
    </el-tab-pane>
    <el-tab-pane label="技术标" name="1">
      <div id="treecon">
         <el-tree
            class="technologyTree"
            ref="technologyTree"
            style="max-width: 350px"
            :data="form.technologyCatalog"
            :props="pageData.defaultProps"
            node-key="id"
            @node-click="handleNodeClick"
            :current-node-key="currentTechnologyKey"
            :highlight-current="true"
            :default-expand-all="true"
            :expand-on-click-node="false"
          >
          <template #default="{ node, data }">
            <div class="custom-tree-node">
              <span class="custom-node-title" >
                {{ node.label }}
                </span>
              <div class="custom-node-option">
                <el-button
                  type="primary"
                  style="margin-left: 4px"
                  link
                  @click="generate(node, data)"
                >
                  生成
                </el-button>
                  <el-dropdown trigger="click" class="custom-dropdown">
                    <span class="el-dropdown-link">
                      ...
                    </span>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item>  
                           <el-button type="primary" style="margin-left: 4px" link @click="append(data)">
                            新增
                            </el-button></el-dropdown-item>
                        <el-dropdown-item>  
                           <el-button
                            style="margin-left: 4px"
                            type="primary"
                            link
                            @click="remove(node, data)"
                          >
                            删除
                          </el-button> </el-dropdown-item>
                        <el-dropdown-item>
                           <el-button type="primary" style="margin-left: 4px" link @click="reName(data)">
                              重命名
                            </el-button></el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                  </el-dropdown>
              </div>
            </div>
          </template>
          </el-tree>
      </div>
    </el-tab-pane>

  </el-tabs>
  </div>
</template>
<script lang="ts">
import {
  computed,
  defineComponent,
  nextTick,
  onMounted,
  reactive,
  ref,
  toRefs,
  onBeforeUnmount,
  watch
} from "vue";
import { useRoute, useRouter } from "vue-router";
import store from "@/store";
import type { TabsPaneContext } from "element-plus";
import { ElMessage, ElMessageBox } from 'element-plus'
import pageData from './service/cataloguePageService';
import { debounce, deepCopy } from '@/utils/index';
import { generateUUID } from '../../docEditor/service/editor';
import modal from "@/utils/modal"
export default defineComponent({
  name: "catalogue",
   props: {
      data: {
          type: String,
      },
      businessCatalog: {
          type: Array,
      },
      technologyCatalog: {
          type: Array,
      },
      currentModelData: {
          type: Object,
      },
    },
  components: {},
  setup(prop, { emit }) {
    const route = useRoute();
    const editorRef = ref();
    const router = useRouter();
    const technologyTree = ref(null);
    const businessTree = ref(null);
    const currentKey = ref(null)
    const state = reactive({
      activeName: "0",
      form: {
          catalog: [],
          businessCatalog:[],
          technologyCatalog:[],
         

      },
      currentTechnologyKey: null,  // 技术标树当前节点
      currentBusinessKey: null  ,   // 商务标树当前节点
      isShowGenarate: false,
    });
    // 生成目录更新
    watch(() => prop.businessCatalog, () => {
      state.form.businessCatalog = Array.isArray(prop.businessCatalog) ? deepCopy(prop.businessCatalog) : []
    }, { immediate: true, deep: true })

    watch(() => prop.technologyCatalog, (oldVal,newVal) => {

      //console.log('更新',oldVal,newVal);
      state.form.technologyCatalog = Array.isArray(prop.technologyCatalog) ? deepCopy(prop.technologyCatalog) : []
    }, { immediate: true, deep: true })

    const updateData = () => {
      const data = deepCopy(prop.data)
      state.form.catalog = data
      // console.log('树数据---', state.form.catalog);
    }
    const handleClick = (tab: TabsPaneContext, event: Event) => {
      state.activeName = tab.index
    };
    //树节点点击-定位
    const handleNodeClick = (data) => {
      //  console.log('handleNodeClick--获取点击节点数据',data);
       state.currentTechnologyKey = data.id;  // 只更新状态
       emit('getAnchor',data)

    }
    const handleBusinessNodeClick = (data) => {
      //  console.log('handleBusinessNodeClick',data);
       state.currentBusinessKey = data.id;    // 只更新状态
       emit('getAnchor',data)
    }
    const append = (data) => {
      console.log('data-',data);
      // emit('append-node', data)
      const newChild = { id: generateUUID(), label: '默认标题', children: [] ,expanded :true}
      if (!data.children) {
        data.children = []
      }
      data.children.push(newChild)
      // 设置当前节点为展开状态
      data.expanded = true;
      state.form.technologyCatalog = [...state.form.technologyCatalog]
    }
    const reName = (data) => {
       ElMessageBox.prompt('标题', '标题', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      })
        .then(({ value }) => {
          // emit('rename-node', { node: data, newLabel: value })
          data.label = value
        })
        .catch(() => {
        })
    }
    const remove = (node, data) => {
      // emit('remove-node', { node, data })
      const parent = node.parent
      const children = parent?.data.children || parent?.data
      const index = children.findIndex((d) => d.id === data.id)
      children.splice(index, 1)
      state.form.technologyCatalog = [...state.form.technologyCatalog]
    }
    const generate = (node, data)=>{
      // console.log('generate--获取点击节点数据',node, data);
      // emit('generate',data)
      modal({
        title: '生成段落',
        nodeData:data,
        currentModelData: prop.currentModelData,
        component: () => import('./paragraph.vue'),
      })

    }
    //初始化
    const init = () => {
      console.log('sessionStorage.getItem(aiDocFile)',JSON.parse(sessionStorage.getItem('aiDocForm')));
      if(JSON.parse(sessionStorage.getItem('aiDocForm')).length>0){
        state.isShowGenarate = false
      }else{
        state.isShowGenarate = true
      }
    }
    onMounted(async () => {
       //await init()
    });
    return {
      ...toRefs(state),
      handleClick,
      pageData,
      handleNodeClick,
      handleBusinessNodeClick,
      init,
      append,
      remove,
      reName,
      generate,
      updateData,
      businessTree,
      technologyTree,
      currentKey,
    };
  },
});
</script>
<style lang="scss" scoped>
.content{
  margin:20px 0 20px 0;
  height: 100%; /* 添加具体高度值 */
  padding-top: 29px;
}
.demo-tabs{
  :deep(.el-tabs__content){
    overflow:visible;
  }
}
#treecon{
  position: fixed;
  max-height: 800px; /* 改为最大高度，内容不足时自动收缩，超出时滚动 */
  width: 300px;
  overflow: auto; /* 仅在需要时显示滚动条 */
  overflow: auto; /* 仅在需要时显示滚动条 */
    :deep(.el-tree) {
    .el-tree-node {
      .el-tree-node__content {
        &:hover,
        &.is-current {
          color: #2A5BF4;
        }
      }
    }
  }
}
:deep(.el-tabs--card > .el-tabs__header .el-tabs__item) {
  width: 145px;
}
.custom-tree-node {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 15px;
  padding-right: 8px;
}
.custom-node-title{
  white-space: nowrap; /* 不换行 */
  overflow: hidden; /* 隐藏超出的内容 */
  text-overflow: ellipsis; /* 用省略号表示被隐藏的部分 */
  max-width: 140px; /* 设置最大宽度以限制文本的显示长度 */
}
.custom-node-option{
  margin-left: 30px;
}
.custom-dropdown{
  color: #333;
}
#treecon :deep(.el-tree) {
  .el-tree-node.is-current > .el-tree-node__content {
    color: #2A5BF4 !important;
    background-color: #f0f7ff;
    font-weight: 500;
    // border-left: 3px solid #2A5BF4;
    transition: all 0.2s ease;
    span{
      color: #2A5BF4 !important;
    }
  }

  .el-tree-node__content:hover {
    color: #2A5BF4;
    background-color: #f0f7ff;
  }

  .el-tree-node:focus > .el-tree-node__content {
    background-color: transparent;
  }
  // .el-text{
  //   color: #2A5BF4;
  // }
}






</style>
