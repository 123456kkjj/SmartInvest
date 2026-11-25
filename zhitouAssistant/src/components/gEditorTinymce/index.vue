<template>
  <div class="editor—tinymce-wrapper" :style="{ 'height': `${editorHeight}`}">
    <div class="top-right g-flex">
      <!-- <el-upload
        v-if="isImport"
        ref="upload"
        :show-file-list="false"
        :auto-upload="false"
        accept=".docx"
        :on-change="handleFileChange"
      >
        <template #trigger>
          <el-button type="default">导入docx</el-button>
        </template>
      </el-upload> -->
      <el-button v-if="isExport" class="g-m-l-10" type="primary" @click="handleDocExport">导出</el-button>
    </div>
    <!--  style="height: 100%;" -->
    <div class="tiny-editor-box" :class="['columnFlex g-flex-1 w-full overflow-hidden']">
        <div class="tiny-editor-banner" :class="['w-full']" id="tinyToolbar"></div>
        <!-- 编辑器：内容区域 -->
        <editor
          class="tiny-editor"
          ref="editorRef"
          :id="domId"
          api-key="your-tinymce-api-key"
          v-model="editorContent"
          :init="editorInit"
          @onInit="handleInit"
          @onChange="handleChange"
          @onBlur="handleBlur"
          :readonly="disabled"
        />
    </div>
    <div class="ai-desc">内容由AI生成，仅供参考</div>
  </div>
</template>

<script lang="ts" setup>
import { defineComponent, defineProps, defineEmits, reactive, ref, toRefs, watch, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { exportContentToWord } from './lib/utils'
// import getThemeConfig from '@/theme/index'
import { initConfig } from '@/assets/js/tinyEditorConfig'
import { ElMessage } from 'element-plus'
// import mammoth from 'mammoth'
import Editor from '@tinymce/tinymce-vue'
import tinymce from 'tinymce/tinymce'
import 'tinymce/tinymce' // 核心
import 'tinymce/icons/default' // 图标
import 'tinymce/themes/silver' // 主题
import 'tinymce-i18n/langs7/zh_CN.js'
// import 'tinymce/plugins/paste'
// import 'tinymce/plugins/link'
// import 'tinymce/plugins/image'
// import 'tinymce/plugins/table'
import 'tinymce/skins/ui/oxide/skin.min.css'
import 'tinymce/skins/ui/oxide/content.min.css'
import 'tinymce/skins/content/default/content.min.css'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  },
  height: {
    type: [Number, String],
    default: '100%', // 不固定高度使用  100%、auto 700
  },
  // language: {
  //   type: String,
  //   default: 'zh_CN'
  // },
  disabled: {
    type: Boolean,
    default: false,
  },
  readonly: {
    type: Boolean,
    default: false,
  },
  // isImport: { // 导入
  //   type: Boolean,
  //   default: true,
  // },
  isExport: { // 导出
    type: Boolean,
    default: true,
  },
  docTitle: {
    type: String,
    default: '文章'
  },
  // uploadUrl: {
  //   type: String,
  //   default: ''
  // }
  init: {
    type: Object,
    default() {
      return {}
    }
  }
})
const emits = defineEmits(['update:modelValue', 'init', 'change', 'blur']);
/*
https://www.tiny.cloud/docs/tinymce/latest/vue-pm/
https://cloud.tencent.com/developer/article/2523504
https://blog.csdn.net/chuanjongkoujin/article/details/145161033
https://juejin.cn/post/7377335032354947126 【超详细】vue项目：Tinymce富文本使用教程以及踩坑总结+业务需要功能扩展
 */
const domId = ref('api-key-' + Date.now())
const editorRef = ref(null)
let editorInstance:any = undefined
const editorContent = ref('<p></p>') // '<p>Hello, world!</p>'
const editorHeight = computed(() => {
  return (typeof props.height == 'number') ? props.height + 'px' : props.height
})
const editorInit = ref({ ...initConfig, /* height: '100%', */ ...props.init })

const handleInit = (editor) => {
  console.log('===init editor===', editor)
  emits('init', editor)
}

const handleChange = (e) => {
  editorContent.value = e.target.getContent()
  emits('change', editorContent.value)
}

const handleBlur = () => {
  emits('blur', editorContent.value);
}

// const handleFileChange = (file) => {
//   console.log('===file===', file)
//   const isSize = file.size < 1024 * 1024 * 25
//   if (!isSize) {
//     ElMessage.error('上传文件不能超过25MB')
//     return false
//   }
//   const reader = new FileReader();
//   reader.readAsArrayBuffer(file.raw)
//   reader.onload = (e) => {
//     console.log('===e===', e)
//     mammoth.convertToHtml({ arrayBuffer: e.target.result }).then((result) => {
//       // tinymce.activeEditor.setContent(result.value);
//       editorContent.value = result.value
//     })
//   }
// }

const handleDocExport = () => { // 文档导出
  if (editorContent.value) {
    ElMessage.success('导出中，请稍等')
    exportContentToWord(editorContent.value, props.docTitle)
  } else {
    ElMessage.error('文档内容不能为空')
  }
  // exportTalkToWord(dom, { title, })
}

const initCount = ref<number>(0)
const transBreakToPara = (text) => {
  // const paragraphs = text.split(/\n+/)
  // console.log('===paragraphs===',paragraphs)
  // const html = paragraphs.map(p =>`<p>${p}</p>`).join('')
  // return html
  // return text.replace(/\n/g, '') // 直接去掉不友好，没有换行
  return text.replace(/\n/g, '<p style="display: none;">&nbsp;</p>') // p标签为空时，编辑器默认行为自动加上了br标签，所以设置为displan:none;
}
const applyIndent2charsToAllParagraphs = (editor) => {
  if (editor.getBody()) {
    editor.getBody().querySelectorAll('p').forEach(p => {
      if (p.style.display != 'none') {
        p.style.textIndent = '2em'
      }
    })
  }
}

// 监听外部值变化
watch(() => props.modelValue, (newVal) => {
  if (newVal && initCount.value === 0) { // 首次去掉/n
    // console.log('===transBreakToPara(newVal)===' + transBreakToPara(newVal))
    editorContent.value = transBreakToPara(newVal)
    initCount.value++
    // 自动加2字符首行缩进
    /* nextTick(() => {
      setTimeout(() => { // 需要些时间才能获取到编辑器里的bodyDom
        if (!editorInstance) {
          editorInstance = tinymce.activeEditor
        }
        console.log('===editorInstance===', editorInstance)
        if (editorInstance) {
          applyIndent2charsToAllParagraphs(editorInstance)
          // console.log('===editorInstance.getBody()===', editorInstance.getBody())
        }
      }, 400)
    }) */
  } else if (newVal !== editorContent.value) {
    // editorContent.value = transBreakToPara(newVal)
    // console.log('===initCount.value===' + initCount.value)
    editorContent.value = newVal
  }
}, {
  immediate: true
})

// 监听内部值变化并通知外部
watch(() => editorContent.value, (newVal) => {
  emits('update:modelValue', newVal)
})

onMounted(() => {
  nextTick(() => {
    // editorInstance = editorRef.value.getEditor()
    if (!editorInstance) {
      editorInstance = tinymce.activeEditor
    }
  })
})

// onBeforeUnmount(() => {
//   initCount.value = 0
// })

// let useConfig:any = {
//   selector: '#' + domId.value,
//   height: '100%', // props.height
//   language: props.language,
//   // readonly: props.readonly, // 设置编辑器为只读模式
//   suffix: '.min', // 指定加载
//   base_url: '/tinymce', // 告诉 TinyMCE 去这个路径找资源
//   menubar: false,
//   branding: false,
//   elementpath: false,
//   statusbar: false,
//   fontsize_formats: '12px 14px 16px 18px 20px 22px 24px 26px 28px 30px 32px 34px 36px 38px 40px 42px 44px 46px 48px 50px 52px 54px 56px 58px 60px',
//   toolbar_mode: 'wrap',
//   toolbar: [
//     'fontfamily fontsize blocks',
//     'bold italic underline strikethrough forecolor backcolor removeformat | undo redo | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent | hr charmap pagebreak',
//   ]
//   // plugins: 'advlist anchor autolink charmap code fullscreen help image insertdatetime link lists media preview searchreplace table visualblocks wordcount',
//   // toolbar_mode: 'default',
//   // toolbar1: 'undo redo',
//   // toolbar2: 'styles | bold italic underline strikethrough | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent'
//   // toolbar: 'undo redo | styles | bold italic underline strikethrough | alignleft aligncenter alignright alignjustify | bullist numlist outdent indent',
//   // toolbar: 'undo redo | formatselect | ' +
//   //   'bold italic backcolor | alignleft aligncenter ' +
//   //   'alignright alignjustify | bullist numlist outdent indent | ' +
//   //   'removeformat | link image | table media',
//   // content_style: 'body { font-family:Helvetica,Arial,sans-serif; font-size:15px }',
  
//   // 图片上传配置
//   // images_upload_url: props.uploadUrl,
//   // automatic_uploads: true,
//   // image_title: true,
  
//   // 图片选择回调
//   // file_picker_types: 'image',
//   // file_picker_callback: (cb, value, meta) => {
//   //   const input = document.createElement('input');
//   //   input.setAttribute('type', 'file');
//   //   input.setAttribute('accept', 'image/*');
    
//   //   input.addEventListener('change', (e) => {
//   //     const file = e.target.files[0];
      
//   //     if (!file) return;
      
//   //     const reader = new FileReader();
//   //     reader.onload = () => {
//   //       const id = 'blobid' + (new Date()).getTime();
//   //       const blobCache = tinymce.activeEditor.editorUpload.blobCache;
//   //       const base64 = reader.result.split(',')[1];
//   //       const blobInfo = blobCache.create(id, file, base64);
        
//   //       blobCache.add(blobInfo);
//   //       cb(blobInfo.blobUri(), { title: file.name });
//   //     };
      
//   //     reader.readAsDataURL(file);
//   //   });
    
//   //   input.click();
//   // }
// }
</script>

<style lang="scss">
.editor—tinymce-wrapper {
  position: relative;
  width: 100%;
  display: flex;
  flex-direction: column;
  // height: 100%;
  overflow: hidden;
  overflow-y: auto;
  textarea {
    display: none;
    opacity: 0;
  }
  .top-right {
    position: absolute;
    top: 6px;
    right: 0;
    // height: 38px;
    z-index: 10;
    padding-right: 15px;
  }
  .tiny-editor {
    flex: 1;
  }
  .ai-desc {
      padding-top: 4px;
      text-align: center;
      font-size: 13px;
      color: #A8ABB2;
      line-height: 18px;
  }
}
</style>