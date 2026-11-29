<template>
  <div class="gFolders">
    <input type="file" ref="fileInput" v-if="chooseType === 'file'" :accept="accept" @change="handleFolderSelect" v-show="false" />
    <input type="file" ref="fileInput" v-else-if="chooseType === 'folder'" webkitdirectory directory @change="handleFolderSelect" v-show="false" />
    <el-button :type="btnType" :size="buttonSize" :disabled="disabled" @click="triggerChange" :loading="loading">
      <el-icon><Plus /></el-icon>
      <span class="g-m-l-4">{{ title }}</span>
    </el-button>
  </div>
</template>

<script lang="ts">
import { reactive, defineComponent, computed, toRefs, onMounted } from 'vue'
import { knowledgeUpload } from '../service/api'
import { ElMessage } from 'element-plus'
import { ElMessageSuccess, ElMessageCancel } from '@/utils/index'
export default defineComponent({
  name: 'UploadFolder',
  props: {
    title: {
      type: String,
      default: '上传文件'
    },
    folderId: {
      type: String
    },
    chooseType: {
      type: String,
      default: 'file' // folder or file
    },
    accept: {
      type: String,
    },
    limitSizeMB: {
      type: Number,
      default: 500 // 默认限制大小为500MB
    },
    buttonSize: {
      type: String,
    },
    btnType: {
      type: String,
      default: 'primary'
    },
    disabled: {
      type: Boolean,
      default: false
    },
  },
  setup(props, { emit }) {
    const state = reactive({
      loading: false,
      fileInput: undefined,
      selectedFolders: reactive([]),
    })
    const triggerChange = () => {
      state.fileInput.click()
      state.fileInput.value = ""  // 手动清空 input 的值
    }
    const handleFolderSelect = (event) => {
      const files = []
      const targetFiles = event.target.files

      const extensions = props.accept?.split(',')?.map(e => e.trim().replace(/^\./, ''))
      const regex = new RegExp(`\\.(${extensions?.join('|')})$`, 'i')

      for (let i = 0; i < targetFiles.length; i++) {
        // 有限定类型
        if (extensions) {
          const isRegxFile = regex.test(targetFiles[i].name)
          if (isRegxFile) {
            files.push(targetFiles[i])
          }
        }
        else {
          files.push(targetFiles[i])
        }
      }
      if (files.length === 0) {
        ElMessage.warning(`请选择正确的文件类型，支持的扩展名：${props.accept}`)
        return
      }

      state.selectedFolders = files
      if (!(state.selectedFolders && state.selectedFolders.length)) return
      let size = 0
      for (const folder of state.selectedFolders) {
        size += folder.size || 0
      }
      // 如果总的文件大小超过xxx，不允许上传文件
      if (size > 1024 * 1024 * props.limitSizeMB) {
        ElMessage({
          message: `抱歉，上传的文件总大小不可超过${props.limitSizeMB}MB`,
          type: 'warning'
        })
        return
      }
      uploadFolders()
    }
    const uploadFolders = async () => {
      const formData = new FormData()
      formData.append('folderId', props.folderId)
      if (props.chooseType === 'folder') {
        const folderName = state.selectedFolders[0].webkitRelativePath?.split('/')[0]
        formData.append('folderName', folderName)
        for (const folder of state.selectedFolders) {
          formData.append('files', folder, folder.webkitRelativePath || folder.name)
        }
      }
      else {
        for (const folder of state.selectedFolders) {
          formData.append('files', folder, folder.name)
        }
      }
      uploadFile(formData)
    }
    //上传文件
    const uploadFile = (formData) => {
      state.loading = true
      knowledgeUpload(formData)
        .then((res: any) => {
          if (res.code === 200) {
            emit('uploadSucces', res)
          }
          else {
            ElMessage.error(res.msg)
          }
        })
        .catch((error) => {
          ElMessage.error('上传出错')
          state.loading = false
        })
        .finally(() => {
          state.loading = false
        })
    }
    return {
      ...toRefs(state),
      handleFolderSelect,
      uploadFolders,
      triggerChange,
      uploadFile
    }
  }
})
</script>
<style lang="scss" scoped>
.gFolders {
  display: inline-block;
}
</style>
