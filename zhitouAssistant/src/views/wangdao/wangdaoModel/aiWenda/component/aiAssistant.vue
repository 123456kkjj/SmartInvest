<template>
  <div v-if="chatItem">

    <!-- 写死问企业 -->
    <div v-if="showEnterprise">
      <div class="repsone-content">
        <p>为您找到 2 个相关企业:</p>
        <div class="enterprise-box">
          <div class="enterprise-item">
            <div class="logo"></div>
            <div class="content">
              <div class="title">
                <span class="name">东风汽车有限公司东风日产乘用车公司</span>
                <span class="view" @click="viewDes('东风汽车有限公司东风日产乘用车公司')">查看详情</span>
              </div>
              <div class="label">
                <span>规上</span>
                <span>A级纳税人</span>
              </div>
              <div class="text">
                <div class="text-line">
                  <span>法定代表人：YAMAGUCHI TAKESHI（山口武）</span>
                  <span>注册资本：--</span>
                </div>
                <div class="text-line">
                  <span>统一社会信用代码：91440101749934315Y</span>
                  <span>地址：广州市花都区风神大道8号</span>
                </div>
              </div>
            </div>
          </div>
          <div class="enterprise-item">
            <div class="logo"></div>
            <div class="content">
              <div class="title">
                <span class="name">广州风神汽车有限公司</span>
                <span class="view" @click="viewDes('广州风神汽车有限公司')">查看详情</span>
              </div>
              <div class="label">
                <span>规上</span>
                <span>A级纳税人</span>
              </div>
              <div class="text">
                <div class="text-line">
                  <span>法定代表人：杨耀辉</span>
                  <span>注册资本：230325.0291万元人民币</span>
                </div>
                <div class="text-line">
                  <span>统一社会信用代码：914401017329876641</span>
                  <span>地址：广州市花都区新华镇风神大道8号</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>


    <!-- 是否含有message 欢迎语 -->
    <div
      v-if="chatItem.msg"
      :id="chatItem.msg.includes('正在为您生成对话') ? 'waiting' : ''"
    >
      {{ chatItem.msg }}
    </div>
  </div>

  <div
    v-if="
      chatItem &&
      (chatItem.task_type === 'data' || chatItem.task_type === 'policy') &&
      JSON.stringify(chatItem.select_questions) == '[]'
    "
    class="columnFlex"
  >
    <!-- 是否含有响应内容 -->
    <div class="repsone-content">
      <div v-if="chatItem.response && chatItem.historyItem">
        <div v-for="(item2, index2) in chatItem.response" :key="index2">
          <div v-html="markdown.render(item2.content)"></div>
        </div>
      </div>
      <div v-if="chatItem.response && !chatItem.historyItem">
        <div v-html="markdown.render(displayText)"></div>
      </div>
      <div class="tabs" v-show="(chatItem.diagram &&
          JSON.stringify(chatItem.diagram) !== '{}' &&
          chatItem.diagram.type !== '' && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText))) ||
          chatItem.md_table && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start">
        <div
          class="chart-tab tab-item"
          :class="checkTab === 0 ? 'active' :''"
          v-if="chatItem.diagram &&
          JSON.stringify(chatItem.diagram) !== '{}' &&
          chatItem.diagram.type !== '' && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start"
          @click="changeTabs(0)"
        >
          <span></span>
        </div>
        <div
          class="table-tab tab-item"
          :class="checkTab === 1 ? 'active' :''"
          v-if="chatItem.md_table && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText))"
          @click="changeTabs(1)"
        >
          <span></span>
        </div>
      </div>
      <!-- 图表 -->
      <div v-if="checkTab === 0 && !start">
        <div
          v-if="
            chatItem.diagram &&
            JSON.stringify(chatItem.diagram) !== '{}' &&
            chatItem.diagram.type !== '' && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText))
          "
        >
          <div class="giBarItem">
            <giBar :chartData="chatItem.diagram" :type="chatItem.diagram.type" />
          </div>
        </div>
      </div>
      <!-- markdown形式的表格 -->
      <div v-if="checkTab === 1 && !start">
        <div v-if="chatItem.md_table && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText))">
          <div v-html="markdown.render(chatItem.md_table)"></div>
        </div>
      </div>
      <!-- -->
      <!-- 是否含有摘要 -->
      <div v-if="chatItem.summary && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start">
        <span style="font-weight: 700">AI摘要：</span>{{ chatItem.summary }}
      </div>

      <!-- 是否含有引用 -->

      <div
        class="data-desc-item"
        v-if="chatItem.quote && chatItem.quote != false && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start"
      >
        <div class="data-desc">
          <p class="black">相关链接（{{ chatItem.quote.length }}）：</p>
          <div v-for="(item, index) in chatItem.quote" :key="index" class="blue link-box">
            <span class="line-title">《{{ item.title }}》</span>
            <div class="btn-box">
              <el-link
                class="link-btn"
                type="primary"
                @click="checkPdf(item.file_url.trim())"
                :underline="false"
              >知识全文</el-link>
              <span class="link-btn" @click="viewReferences(item.file_content_list)">查看引用</span>
            </div>
            <!-- <el-collapse class="file-content-box">
              <el-collapse-item v-for="(contentListItem, index) in item.file_content_list" :key="index">
                <template #title>
                  <div class="content-order">引用段落{{ index + 1 }}：&nbsp;&nbsp;</div>
                  <span class="open">展开</span>
                  <span class="close">收起</span>
                </template>
                <div class="file-content">
                  <span v-for="(contentItem, contentIndex) in splitContent(contentListItem.file_content, contentListItem.index || '')" :key="contentIndex" :class="contentItem.red ? 'red' : ''">{{ contentItem.text }}</span>
                </div>
              </el-collapse-item>
            </el-collapse> -->
          </div>
        </div>
      </div>

      <!-- <div
        class="data-desc-item"
        v-if="chatItem.quote && chatItem.quote != false && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText))"
      >
        <div class="data-desc">
          <p class="black">相关链接（{{ chatItem.quote.length }}）：</p>
          <el-collapse>
            <el-collapse-item v-for="(item, index) in chatItem.quote" :key="index">
              <template #title>
                <el-link
                  type="primary"
                  @click="checkPdf(item.file_url.trim())"
                  :underline="false"
                >
                  <div class="blue">{{ item.title }}——GI知识库</div>
                </el-link>
                <span class="open">展开</span>
                <span class="close">收起</span>
              </template>
              <div class="file-content">
                <span v-for="(contentItem, contentIndex) in splitContent(item.file_content, item.index || '')" :key="contentIndex" :class="contentItem.red ? 'red' : ''">{{ contentItem.text }}</span>
              </div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div> -->
    </div>
    <!-- 欢迎语 大家都在问 推荐问题三种无需评价 -->
    <template
      v-if="
        chatItem.select_questions &&
        JSON.stringify(chatItem.select_questions) != '[]' && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start
      "
    >
      <span class="tip" style="padding-left: 6px">大家都在问</span>
      <div class="rowFlex tip-buttons" style="width: 100%; flex-flow: row wrap">
        <el-button
          v-for="(item1, index) in chatItem.select_questions"
          :key="'1' + index"
          size="small"
          @click="submit(item1, true, 'button_id')"
          >{{ item1 }}</el-button
        >
      </div>
    </template>

    <template
      v-else-if="
        chatItem.data_source && JSON.stringify(chatItem.data_source) != '{}' && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start
      "
    >
      <div class="data-desc-item">
        <div class="data-desc">
          <p class="blue">数据说明：</p>
          <p class="black">数源单位—{{ chatItem.data_source.department }}</p>
          <p class="black">统计周期—{{ chatItem.data_source.date_interval }}</p>
          <p class="black">供数渠道—{{ chatItem.data_source.supply }}</p>
          <p class="black">更新时间—{{ chatItem.data_source.update_time }}</p>
        </div>
        <p class="provide" v-if="chatItem.task_type === 'data'">
          以上内容均由
          <span class="blue">GI指标数据库</span>
          支持生成
        </p>
      </div>
    </template>
  </div>

  <div
    v-else-if="
      chatItem &&
      (chatItem.task_type === 'data' || chatItem.task_type === 'policy') &&
      chatItem.select_questions &&
      JSON.stringify(chatItem.select_questions) !== '[]' && ((chatItem.historyItem && !finishShowText) || (!chatItem.historyItem && finishShowText)) && !start
    "
    class="columnFlex"
  >
    <span class="tip" style="padding-left: 6px">当前这个问题没有检索到相关数据，为您推荐以下内容：</span>
    <div class="rowFlex tip-buttons" style="width: 100%; flex-flow: row wrap">
      <el-button
        v-for="(item1, index) in chatItem.select_questions"
        :key="'1' + index"
        size="small"
        @click="submit(item1, true, 'button_id')"
        >{{ item1 }}</el-button
      >
    </div> 
  </div>
  <el-dialog
    class="view-references"
    v-model="visible"
    title="查看引用">
    <div v-for="(contentListItem, index) in viewReferencesTextList" :key="index">
      <div class="title">引用[{{ index + 1 }}]：</div>
      <div class="file-content">
        <span v-for="(contentItem, contentIndex) in splitContent(contentListItem.file_content, contentListItem.index || '')" :key="contentIndex" :class="contentItem.red ? 'red' : ''">{{ contentItem.text }}</span>
      </div>
    </div>
  </el-dialog>   
  <el-dialog
    class="view-enterprise"
    v-model="visibleEnterprise"
    top="5%"
    width="80%"
    :title="viewDesName">
    <iframe v-if="visibleEnterprise" width="100%" height="600px" :src="'http://117.72.102.37:9088/szg_economic_brain/#/?name=' + viewDesName" frameborder="0"></iframe>
  </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, watch } from "vue";

import { ElMessage } from "element-plus";
import "codemirror/theme/dracula.css"; // 引入控制主题，没有的话主题不起效果
import "codemirror/theme/cobalt.css"; // 引入控制主题，没有的话主题不起效果
import "codemirror/mode/sql/sql.js";
import giBar from "../echarts/giBar.vue";
import MarkdownIt from "markdown-it";
const markdown = new MarkdownIt();

export default defineComponent({
  components: {
    giBar,
  },
  props: {
    chatItem: {
      type: Object,
    },
    submitCallback: {
      type: Function,
    },
    callback: {
      type: Function,
    },
    feedbackCallback: {
      type: Function,
    },
    sendAble: {
      type: Boolean,
      default: false,
    },
    evaluateType: {
      type: Number,
      default: 0,
    }
  },
  emits: [
    'startType'
  ],
  setup(props, { emit } ) {
    const state = reactive({
      feedbackResult: props.chatItem.feedbackResult == false ? false : null,
      sql: "",
      cmOptions: {
        mode: "text/x-sql",
        tabSize: 2,
        theme: "cobalt", // 使用黑色主题
        lineNumbers: false, // 不显示行号
        readOnly: "nocursor", // 不可编辑
        lineWrapping: true, //是否自动换行
      },
      open: false,
      visible: false,
      viewReferencesTextList: [],
      checkTab: 0,
      showEnterprise: false,
      visibleEnterprise: false,
      viewDesName: '',
      start: false
    });
    const checkPdf = (fileurl) => {
      // 如果是doc，需要改成docx
      const url = fileurl.replace(/docx?$/g, "docx");
      props.callback(url);
    };
    const submit = (val, control = true, type = "question") => {
      if (!props.sendAble) {
        props.submitCallback(val, control, type);
      } else {
        ElMessage.warning("正在返回答案中");
      }
    };

    const changeTabs = (index) => {
      state.checkTab = index
    }

    const fullText = ref('')
    const displayText = ref('')
    const displayTextIndex = ref(0);
    const interval = ref(null)
    const finishShowText = ref(false)
    const timekey = ref(null)
    const typeLetter = () => {
      interval.value = setInterval(() => {
        if (displayTextIndex.value < fullText.value.length) {
          displayText.value += fullText.value[displayTextIndex.value]
          displayTextIndex.value++
        } else {
          clearInterval(interval.value)
          // 结束清空数据
          if (props.chatItem.isEnd === 1) {
            // displayText.value = ''
            displayTextIndex.value = 0
            interval.value = null
            state.start = false
            emit('startType', false)
            finishShowText.value = true
          }
        }
      }, 40)
    };

    const splitContent = (content, itemIndex) => {
      if (itemIndex && itemIndex.length > 0 && (itemIndex[0] !== 0 && itemIndex[1] !== 0)) {
        let arr = []
        itemIndex.forEach((indexItem, index) => {
          if (index === 0) {
            arr.push({
              text: content.substring(0, indexItem[0])
            })
          }
          arr.push({
            text: content.substring(indexItem[0], indexItem[1]),
            red: true
          })
          if (index === itemIndex.length - 1) {
            arr.push({
              text: content.substring(indexItem[1], content.length)
            })
          } else {
            arr.push({
              text: content.substring(indexItem[1], itemIndex[index + 1][0])
            })
          }
        })
        return arr
      } else {
        return [{
          text: content
        }]
      }
    }
    
    const viewReferences = (fileList) => {
      state.viewReferencesTextList = fileList
      state.visible = true
    }

    const viewDes = (name) => {
      // state.visibleEnterprise = true
      state.viewDesName = name
      const url = 'http://117.72.102.37:9088/szg_economic_brain/#/?name=' + name;
      window.open(url, '启信宝', 'toolbar=yes,scrollbars=yes,resizable=yes,width=1536,height=864,left=192,top=108');
    }
    
    watch(
      () => props.chatItem.isEnd,
      (newVal) => {
        // 重新生成进入清空数据
        if (!newVal || newVal === 0) {
          if (interval.value) {
            clearInterval(interval.value)
          }
          displayText.value = ''
          displayTextIndex.value = 0
          interval.value = null
          state.start = false
          finishShowText.value = true
        }
      }
    );

    watch(
      () => props.chatItem,
      (newVal) => {

        // 写死问企业
        if (newVal.questionType === 'enterprise') {
          state.showEnterprise = true
        }

        // 判断tab选中
        if (newVal.diagram &&
          JSON.stringify(newVal.diagram) === '{}' && newVal.md_table) {
            state.checkTab = 1
        }
        if (newVal.stopOutput) {
          clearInterval(interval.value)
          return
        }
        // if (newVal.isEnd && newVal.isEnd === 1 && displayTextIndex.value < fullText.value.length) {
        //   if (interval.value) {
        //     clearInterval(interval.value)
        //     typeLetter()
        //   }
        // }
        // 处理数据
        if (newVal.response) {
          fullText.value = ''
          for (var i = 0; i < newVal.response.length; i++) {
            fullText.value += newVal.response[i].content
          }
          if (interval.value) {
            clearInterval(interval.value)
            typeLetter()
          } else {
            if (state.start  === true) {
              return
            }
            // 等待更多数据返回，加快文字滚动出现
            state.start = true
            emit('startType', true)
            typeLetter()
          }
        }
      },{
        deep: true
      }
    );

    return {
      submit,
      checkPdf,
      ...toRefs(state),
      markdown,
      displayText,
      finishShowText,
      splitContent,
      viewReferences,
      changeTabs,
      viewDes
    };
  },
});
</script>
<style lang="scss" scoped>
.advise-button {
  width: 100%;
  text-align: right;
  border-radius: 2px 2px 2px 2px;
  border: none;
  justify-content: flex-end;
  font-size: 15px;
  line-height: 22px;
  color: rgba(0, 0, 0, 0.85);
}

.el-button + .el-button {
  margin-left: 6px;
}
.tip {
  padding-bottom: 3px;
  font-weight: bold;
  color: rgba(0, 0, 0, 0.85);
  font-family: PingFangSC-Medium;
}
.tip-buttons {
  .el-button {
    height: 26px;
    color: #0068fb;
    background-color: #fff;
    border-radius: 2px;
    border: 1px solid #0068fb;
    margin-bottom: 6px;
    padding: 2px 8px;
  }
  .el-button:first-child {
    margin-left: 6px;
  }
  .el-button:hover {
    background: #ecf4ff;
  }
}
.question {
  width: 100%;
  font-size: 15px;
  padding-left: 4px;
  color: #0068fb;
  cursor: pointer;
  line-height: 30px;
}
.question:hover {
  background: #efefef;
}
.data-desc-item {
  width: 100%;
}
.data-desc,
.relate-link {
  box-sizing: border-box;
  margin-top: 9px;
  margin-bottom: 11px;
  padding: 8px 13px 4px;
  background: #f1f5fb;
  border-radius: 8px;
  p {
    font-family: PingFangSC-Regular;
    font-size: 15px;
    letter-spacing: 0;
    line-height: 22px;
    font-weight: 400;
    text-align: left;
    padding-bottom: 4px;
  }
  .blue {
    color: #2e79f8;
  }
  .black {
    color: #303133;
  }
}
.provide {
  font-family: PingFangSC-Regular;
  font-size: 13px;
  color: rgba(0, 0, 0, 0.4);
  letter-spacing: 0;
  line-height: 18px;
  font-weight: 400;
  border-top: 1px solid #eeeeee;
  padding-top: 8px;
  .blue {
    font-size: 13px;
    color: #2e79f8;
  }
}
.giBarItem,
.repsone-content {
  width: 100%;
}
.line-title {
  justify-content: start !important;
  width: calc(100% - 200px);
  display: block;
  font-size: 16px;
  font-weight: normal;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  text-align: left;
  text-decoration: underline;
}
.close, .open{
  display: none;
  margin: 0 4px 0 auto;
  color: #303133;
  font-size: 15px;
  font-weight: normal;
}
.file-content{
  text-align: justify;
  .red{
    color: #F56C6C;
  }
}
.content-order{
  width: 90px;
}
.content-title{
  color: rgba(0, 0, 0, 0.4);
  width: calc(100% - 160px);
  overflow: hidden;
  white-space: nowrap;
  text-align: left;
  font-size: 15px;
}
.repsone-content {
  :deep(.el-collapse) {
    border: none;
    .el-collapse-item__header{
      border: none;
      background: transparent;
      height: 30px;
      line-height: 30px;
      margin-bottom: 4px;
      position: relative;
      z-index: 9;
    }
    .el-collapse-item{
      height: 30px;
      .open{
        display: block;
      }
      &.is-active{
        height: auto;
        .close{
          display: block;
        }
        .open{
          display: none;
        }
      }
      .el-collapse-item__wrap{
        border: none;
        background: #f1f5fb;
        margin-top: -34px;
        height: 30px;
        min-height: 30px !important;
        display: block !important;
        overflow: hidden;
        width: calc(100% - 70px);
      }
      &.is-active{
        .el-collapse-item__wrap{
          height: auto !important;
        }
      }
    }
    .el-collapse-item__arrow {
      margin: 0 8px 0 0;
      color: #303133;
      font-size: 16px;
    }
    .el-collapse-item__content{
      font: revert;
      color: rgba(0, 0, 0, 0.4);
      font-size: 15px;
      text-indent: 90px;
      width: 100%;
      height: 100%;
      overflow: hidden;
    }
    .el-collapse-item__arrow{
      transform: rotate(90deg);
      &.is-active{
        transform: rotate(-90deg);
      }
    }
  }
  :deep(table) {
    border-collapse: collapse;
    width: 100%;
    margin-bottom: 10px;
    th {
      background: #eee;
    }
    th,
    td {
      border: 1px solid #ccc;
      padding: 5px 10px;
      text-align: left;
    }
  }
  .link-box{
    display: flex;
    justify-content: space-between;
    align-items: center;
    .btn-box{
      display: flex;
      align-items: center;
      justify-content: flex-end;
      font-family: PingFangSC, PingFang SC;
      font-size: 15px;
      color: #066CF8;
      cursor: pointer;
      .link-btn{
        margin-left: 16px;
      }
    }
  }
}
.view-references{
  font-family: PingFangSC, PingFang SC;
  font-size: 15px;
  color: rgba(0,0,0,0.65);
  .file-content {
    text-align: justify;
    text-indent: 28px;
  }
}
.tabs{
  height: 32px;
  background: rgba(241, 243, 246, .8);
  border-radius: 16px;
  position: relative;
  display: flex;
  margin:  16px 0 8px 0;
  width: max-content;
  .tab-item{
    width: 46px;
    height: 32px;
    border-radius: 16px;
    display: flex;
    justify-content: center;
    align-items: center;
    cursor: pointer;
    span{
      width: 18px;
      height: 18px;
      background-size: 100% 100%;
    }
    &.active{
      background: rgba(6, 108, 248, .1);
    }
  }
  .chart-tab{
    span{
      background-image: url("../images/line-default.png");
    }
    &.active{
      span{
        background-image: url("../images/line-act.png");
      }
    }
  }
  .table-tab{
    span{
      background-image: url("../images/table-default.png");
    }
    &.active{
      span{
        background-image: url("../images/table-act.png");
      }
    }
  }
}
.enterprise-box{
  .enterprise-item{
    background: rgba(6, 108, 248, .06);
    border-radius: 2px;
    display: flex;
    justify-content: flex-start;
    padding: 16px;
    width: 100%;
    box-sizing: border-box;
    margin-top: 16px;
    .content{
      width: 100%;
    }
    .logo{
      width: 30px;
      height: 30px;
      margin-right: 8px;
      background-image: url("../images/dongfeng.png");
      background-size: 100% 100%;
    }
    .title{
      margin-bottom: 8px;
      .name{
        font-family: PingFangSC, PingFang SC;
        font-weight: 500;
        font-size: 16px;
        color: #1D2129;
      }
      .view{
        cursor: pointer;
        font-family: PingFangSC, PingFang SC;
        font-size: 16px;
        color: #0068FB;
        margin-left: 16px;
      }
    }
    .label{
      margin-bottom: 8px;
      span{
        background: #E6F7FF;
        border-radius: 2px;
        border: 1px solid #91D5FF;
        font-size: 13px;
        color: #1890FF;
        padding: 4px 8px;
        margin-bottom: 8px;
        margin-right: 8px;
      }
    }
    .text{
      font-family: PingFangSC, PingFang SC;
      font-size: 15px;
      color: #4E5969;
      .text-line{
        display: flex;
        span{
          width: 45%;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }
    }
  }
}
:deep .el-link:hover {
    text-decoration: none;
    color: inherit;
}
:deep .repsone-content{
  h1, h2, h3, h4, h5, h6, p, blockquote, pre,
  a, abbr, acronym, address, big, cite, code,
  del, dfn, em, img, ins, kbd, q, s, samp,
  small, strike, strong, sub, sup, tt, var,
  b, u, i{
    font: revert;
  }
  ol {
    list-style: revert;
  }
  dl, dt, dd, ol, ul, li{
    padding: revert;
    margin: revert;
  }
  p {
    text-align: justify;
  }
}
</style>
