<template>
  <docLayout leftTitle="目录" :nav="articleInfo.title" rightStyle="flex: unset;">
    <template #navRight>
        <el-button @click="back">返回</el-button>
        <el-button @click="summaryOutline">总结大纲</el-button>
        <!-- <el-button>存为周期报告</el-button> -->
        <el-button type="primary" @click="handleImport">导出</el-button>
    </template>
      <template #leftContent>
        <el-tree
          node-key="id"
          :data="data"
          draggable
          default-expand-all
          :expand-on-click-node="false"
          allow-drop
          allow-drag
          @node-drag-end="handleDragEnd"
        >
          <template #default="{ node }">
            <div class="tree-item-content rowFlex">
              <template v-if="!node.data.edit">
                <div class="left-content font-over">
                  <img src="@/assets/img/aiDoc/tree-child.png" v-if="node.data.children.length ==0 || !node.data.children"/>
                  <img v-if="node.data.children.length" src="@/assets/img/aiDoc/tree-first.png" />
                  <span :title="node.data.data.label" @dblclick="editNode(node.data)">
                    {{ node.data.data.label }}
                  </span>
                </div>
                <div class="right-content">
                  <img src="@/assets/img/aiDoc/edit.png" @click="editNode(node.data)" alt="编辑" title="编辑"/>
                  <img src="@/assets/img/aiDoc/ai-icon.png" v-if="node.level < 3" @click="appendChildNode(node)" alt="添加下级标题" title="添加下级标题"/>
                  <el-popconfirm title="确认删除吗？" width="160" :hide-after="0" v-if="node.level !== 1" @confirm="deleteNode(node)">
                    <template #reference>
                      <img src="@/assets/img/aiDoc/dustbin.png"  alt="删除" title="删除"/>
                    </template>
                  </el-popconfirm>
                </div>
              </template>
              <template v-else>
                <div class="left-content">
                  <el-input size="small" v-model="node.data.editTitle"></el-input>
                </div>
                <div class="right-content" style="display: flex;">
                  <img src="@/assets/img/aiDoc/save.png" @click="saveLabel(node.data)"  alt="保存" title="保存"/>
                  <img src="@/assets/img/aiDoc/delete.png" @click="cancleEdit(node)" alt="取消" title="取消"/>
                </div>
              </template>
            </div>
          </template>
        </el-tree>
      </template>
    <template #right>
      <docEditor ref="docEditorRef"></docEditor>
    </template>
  </docLayout>
  <summaryOutlineVue v-if="summaryVisible" v-model:visible="summaryVisible"></summaryOutlineVue>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs,ref, watch } from "vue";
import { useRouter } from 'vue-router'
import docLayout from "./component/docLayout.vue";
import docEditor from "./component/docEditor.vue";
import type Node from "element-plus/es/components/tree/src/model/node";
import type { DragEvents } from "element-plus/es/components/tree/src/model/useDragNode";
import type {
  AllowDropType,
  NodeDropType,
} from "element-plus/es/components/tree/src/tree.type";
import summaryOutlineVue from "./component/summaryOutline.vue";
import FileSaver from 'file-saver'
import htmlDocx from "html-docx-js/dist/html-docx"
import styles from "./component/service/docx"
import { completionId } from './component/service/editor'
import { docWrite, saveDoc } from './service/api'
import { sseService, setErrorMessage } from '@/utils/sse';
import { ElMessage } from "element-plus";
import { openDownloadDialog } from '@/utils/download'
  export default defineComponent({
    components: {
      docEditor,
      docLayout,
      summaryOutlineVue,
    },
    setup() {
      const docEditorRef = ref()
      const router = useRouter()
      const state = reactive({
        data: [],
        sse: undefined,
        summaryVisible: false,
        articleInfo:ref<any>({}),
        modelId: undefined,
      });
      watch(() => state.summaryVisible, (newVal) => {
        if (!newVal) {
          initData()
          docEditorRef.value.rebuildRich()
          saveDoc()
        }
      })
      const editNode = (nodedata) => {
        nodedata.edit = true;
        nodedata.editTitle = nodedata.data.label      
      }
      //
      const handleImport = (file) => {
        const html = document.getElementById("editor-container").cloneNode(true);
        document.getElementById("print").innerHTML = ''
        document.getElementById("print").appendChild(html)
        document.getElementById("print").querySelectorAll("em").forEach(item => {
          item.remove()
        })
        const printCont = document.getElementById("print").innerHTML
         console.log(document.getElementById("print").innerHTML)
        let content = `<!DOCTYPE html><html>
                    <head>
                        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
                        <style>
                           ${styles}
                        </style>
                    </head>
                    <body>
                      <div>${printCont}</div>
                    </body>
                    </html>`;
              let converted = htmlDocx.asBlob(content);
              openDownloadDialog({
                fileName: `${state.articleInfo.title}.docx`,
                download: (fileName) => FileSaver.saveAs(converted, fileName),
              })
              document.getElementById("print").innerHTML = ''
      }
      const question = (node) => {
      }
      const summaryOutline = () => {
        state.summaryVisible = true
      }
      const deleteNode = (node) => {
        const id = node.data.data.id;
        let brotherList = node.parent.data.children;
        let index = 0;
        let length = brotherList.length;
        for (let i = 0; i < length; i++) {
          if (brotherList[i].data.id == id) {
            index = i;
            break;
          }
        }
        brotherList.splice(index, 1)

        updateTree()
      }
      const saveLabel = (nodedata) => {
        nodedata.data.label = nodedata.editTitle
        nodedata.data.text = nodedata.editTitle
        delete nodedata.edit
        delete nodedata.editTitle
        updateTree()
      };
      const appendBrotherNode = (node) => {
        console.log(node)
        const id = node.data.data.id;
        let brotherList = node.parent.data.children;
        let index = 0;
        let length = brotherList.length;
        for (let i = 0; i < length; i++) {
          if (brotherList[i].data.id == id) {
            index = i;
            break;
          }
        }
        brotherList.splice(index + 1, 0, {
          data: {
            content: [],
            text: "（请编辑）",
            label: "（请编辑）",
          },
          children: [],
        });
        state.data = completionId(state.data, 'updateLabel')
        updateTree()
      };
      const appendChildNode = (node) => {
        const d = {
          id: node.data.data.id,
          type: 'otl',
          text: '',
          add_on: '',
          node: node
        }
        AIWrite(d)
      }
      const judgeOtlNameInsert = (node) => {
        const otlName = sessionStorage.getItem('otlName')
        if (otlName) {
          node.data["children"].push({
            data: {
              content: [],
              text: otlName,
              label: otlName,
            },
            children: [],
          });
          sessionStorage.setItem('otlName', '')
          state.data = completionId(state.data, 'updateLabel')
          updateTree()
        } else {
          setTimeout(() => {
            judgeOtlNameInsert(node)
          }, 300)
        }
      }

      const AIWrite = ({ id, type, text, add_on = '', node }) => {
          const data = JSON.parse(localStorage.getItem('articleInfo'))
          const article = data.article.response
          const chatNo = data.article.chatNo
          const clientId = sessionStorage.getItem('clientId')
          const nodeData = node
          const d = {
              clientId: clientId,
              modelId: state.modelId,
              chatNo,
              id,
              text,
              type,
              article,
              add_on,
          }

          let param = {
            url: '/api/chat/doc/write',
            method: 'post',
            body: d
          }
          state.sse = new sseService(param, (evt) => {
            let data = JSON.parse(evt.data)
            if(data.code == 0){
              judgeOtlNameInsert(nodeData)
            }
            docEditorRef.value.processData(evt)
          }, openCallback, closeCallback)
          state.sse.send()
      }
      const openCallback = (response) => {
        if(response.status != 200){
          //接口报错 清除提示语
          ElMessage.info('网络繁忙，请稍后重试')
        }
      }
      const closeCallback = () => {}
      const cancleEdit = (node) => {
        delete node.data.edit
      };
     
      const handleDragEnd = () => {
        updateTree()
      }

      // 更新tree的数据，并通知刷新右侧编辑器
      const updateTree = () => {
        const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
        articleInfo.article.response = state.data
        localStorage.setItem('articleInfo', JSON.stringify(articleInfo))

        docEditorRef.value.rebuildRich()

        saveDoc()
      }
      const back = () => {
        router.back()
      }

      const initData = () => {
        state.articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
        state.data = []
        state.data.push(state.articleInfo.article.response[0])


        const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
        state.modelId = Number(chatQuery.modelData.id)
      }

      onMounted(() => {
        initData()
      })
      return {
        question,
        handleImport,
        editNode,
        saveLabel,
        cancleEdit,
        deleteNode,
        summaryOutline,
        appendChildNode,
        appendBrotherNode,
        handleDragEnd,
        docEditorRef,
        back,
        ...toRefs(state),
      };
    },
  });
  </script>
  <style lang="scss" scoped>
  .el-tree {
    width: 280px;
    margin: auto;
    margin-top: 18px;
  }
  .tree-item-content {
    width: calc(100% - 24px);
    height: 32px;
    justify-content: space-between;
    .left-content {
      flex: 1;
    }
    span {
      color: #1d212a;
      font-size: 15px;
    }
    img {
      width: 11px;
      height: 11px;
      margin-right: 8px;
      cursor: pointer;
    }
    .right-content {
      opacity: 0;
      transition: all 0.2s ease-in-out;
      img:first-of-type {
        margin-left: 8px;
      }
    }
  }
  .tree-item-content:hover {
    .right-content {
      display: flex;
      opacity: 1;
    }
  }
  .tree-item-content:hover {
    span {
      color: #0168fb;
    }
    background: rgba(1, 104, 251, 0.08);
  }
  
  </style>
  