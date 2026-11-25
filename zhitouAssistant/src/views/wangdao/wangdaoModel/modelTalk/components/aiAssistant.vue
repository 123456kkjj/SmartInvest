<template>
    <div v-if="!chatItem">{{ chatItem }}</div>
    <div v-if="chatItem && chatItem.task_type !== 'web'" class="columnFlex">
        <!-- 是否含有message 欢迎语 -->
        <div class="welcome" v-if="chatItem.message" :id="chatItem.message.includes('正在为您生成对话') ? 'waiting' : ''">
            {{chatItem.message}}
        </div>
        
        <!-- 是否含有响应内容 -->
        <div class="w-full" :class="feedbackResult == false?'mask':''">
          <div class="w-full" v-if="chatItem.response">
              <div class="w-full" v-for="(item2, index2) in chatItem.response" :key="index2">
                <codemirror :value="item2.content" :options="cmOptions" v-if="item2.type == 'code'" class="codemirror"></codemirror>
                <g-md-render class="md-info" :data="item2.content"></g-md-render>
              </div>
          </div>
          <!-- 是否含有摘要 -->
          <div v-if="chatItem.summary">
              <span style="font-weight:700;">AI摘要：</span>{{chatItem.summary}}
          </div>
          <!-- 是否含有引用 -->
          <div v-if="chatItem.quote && chatItem.quote != false" style="border-top:1px solid #ccc;margin-top:16px;padding-top: 8px;">
              <div v-for="(item,index) in chatItem.quote" :key="index" class="g-m-b-8" style="align-items: center;">
                  <div style="margin-bottom: 5px;" v-if="item.text">AI摘要：{{ item.text }} </div>
                  <div class="g-flex">
                    <el-icon class="icon-14 col-primary"><Document /></el-icon>
                    <el-link class="g-p-l-4" type="primary" @click="checkPdf(item.file_url.trim())" :underline="false">{{item.title}}</el-link>
                  </div>
              </div>
          </div>
        </div>
        <!-- 欢迎语 大家都在问 推荐问题三种无需评价 -->
        <div class="advise-button" v-if="!chatItem.message && JSON.stringify(chatItem.nodes) == '{}' && JSON.stringify(chatItem.recommend_questions) == '[]'">
          <feedbackBlock :chatItem="chatItem" :evaluateType="evaluateType" v-model:feedbackResult="feedbackResult"></feedbackBlock>
        </div>

        <template v-if="chatItem.nodes && JSON.stringify(chatItem.nodes) != '{}'">
            <span class="tip" style="padding-left: 6px;">大家都在问</span>
            <div class="rowFlex tip-buttons" style="width: 100%; flex-flow:row wrap">
                <el-button v-for="(item1, index) in chatItem.nodes" :key="'1'+index" size="small"  @click="submit(item1, true, 'button_id')">{{ item1 }}</el-button>
            </div>
        </template>
        <template v-else-if="chatItem.recommend_questions && JSON.stringify(chatItem.recommend_questions) != '[]'">
            <span style="padding-left: 4px;" class="tip">请问您是不是查找以下问题？</span>
            <span class="question" v-for="(item1, index) in chatItem.recommend_questions" :key="'1'+index" style="line-height: 25px" @click="submit(item1,)">{{ item1 }}</span>
        </template>
    </div>
    
  <!-- task_type 为 web -->
  <div v-if="chatItem && chatItem.task_type == 'web'">
    <!-- 是否含有message -->
    <div v-if="chatItem.message">
      {{ chatItem.message }}
    </div>
    <!-- 是否含有响应内容 -->
    <div
      v-if="chatItem.response"
      style="backgroundcolor: #f2f2f2; padding: 10px"
    >
      <p v-for="(item2, index2) in chatItem.response" :key="index2">
        {{ item2.content || "没有找到" }}
      </p>
    </div>
    <!-- 是否含有摘要 -->
    <div v-if="chatItem.summary">
      <span style="font-weight: 700">AI摘要：</span>{{ chatItem.summary }}
    </div>
    <!-- 是否含有引用 -->
    <div v-if="chatItem.quote" style="margin-top: 15px">
      <div v-for="(item, index) in chatItem.quote" :key="index">
        <p>
          <a
            style="color: #2790d1; cursor: pointer"
            :href="
              item.text.slice(item.text.indexOf('\n')).replace('\n源网址：', '')
            "
            target="_blank"
            :title="item.title"
            >{{ item.title }}</a
          >
        </p>
        <!-- <p v-html="item.text.replace('\n源网址：','<br />')"></p> -->
        <p>{{ item.text.slice(0, item.text.indexOf("\n")) }}</p>
        <p class="address">
          <a :href="item.text.slice(item.text.indexOf('\n')).replace('\n源网址：', '')" target="_blank">
          {{item.text.slice(item.text.indexOf("\n")).replace("\n源网址：", "")}}
          </a>
        </p>
      </div>
    </div>
  </div>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs } from "vue";

import Codemirror from "codemirror-editor-vue3";
import { ElMessage } from "element-plus";
import 'codemirror/theme/dracula.css' // 引入控制主题，没有的话主题不起效果
import 'codemirror/theme/cobalt.css' // 引入控制主题，没有的话主题不起效果
// language
import "codemirror/mode/sql/sql.js"
import feedbackBlock from "./feedbackBlock.vue"
export default defineComponent({
  components: {
    Codemirror,
    feedbackBlock
  },
  props: {
    chatItem: {
      type: Object,
    },
      submitCallback: {
            type: Function
        },
        callback: {
            type: Function
        },
        feedbackCallback: {
            type:Function
        },
        sendAble: {
            type: Boolean,
            default: false,
        },
        evaluateType: {
            type: Number,
            default: 0,
        },
    },
    setup(props) {
        const state = reactive({
            feedbackResult : (props.chatItem.feedbackResult == false) ? false : null,
            sql: '',
            cmOptions: {
              mode: "text/x-sql",
              tabSize: 2,
              theme: 'cobalt', // 使用黑色主题
              lineNumbers: false, // 不显示行号
              readOnly: 'nocursor', // 不可编辑
              lineWrapping: true, //是否自动换行
            }
        })
        const checkPdf = (fileurl) => {
            // 如果是doc，需要改成docx
            const url = fileurl.replace(/docx?$/g, 'docx')
            props.callback(url)
        }
        const submit = (val,control=true, type="question") => {
            if(!props.sendAble){
                props.submitCallback(val, control, type)
            }else{
                ElMessage.warning('正在返回答案中')
            }
        }
        return {
            submit,
            checkPdf,
            ...toRefs(state)
        }
    }
})
</script>
<style lang="scss" scoped>
.mask {
    color: #ccc!important;
  }
.advise-button{
    width: 100%;
    text-align: right;
    border-radius: 2px 2px 2px 2px;
    border: none;
    justify-content: flex-end;
    font-size: 15px;
    line-height: 22px;
    color: rgba(0,0,0,0.85);
}


.el-button+.el-button{
    margin-left: 6px;
}
.tip{
    padding-bottom: 3px;font-weight: bold;color: rgba(0,0,0,0.85);font-family: PingFangSC-Medium;
}
.tip-buttons{
    .el-button{
        height: 26px;
        color: #0068FB;
        background-color: #fff;
        border-radius: 2px;
        border: 1px solid #0068FB;
        margin-bottom: 6px;
        padding: 2px 8px;
    }
    .el-button:first-child{
        margin-left: 6px;
    }
    .el-button:hover{
        background: #ECF4FF;
    }
}
.question{
    width: 100%;
    font-size: 15px;
    padding-left: 4px;
    color: #0068FB;
    cursor: pointer;
    line-height: 30px;
}
.question:hover{
    background: #EFEFEF;
}
.md-info{
  width: 100%;
  white-space: normal;
}
</style>