<template>
  <div class="gFolders">
    <input type="file" ref="fileInput" v-if="chooseType === 'file'" :accept="accept" @change="handleFolderSelect" v-show="false" />
    <input type="file" ref="fileInput" v-else-if="chooseType === 'folder'" webkitdirectory directory @change="handleFolderSelect" v-show="false" />
    <el-button type="primary" :size="buttonSize" @click="triggerChange" :loading="loading">
      <el-icon><Plus /></el-icon>
      <span class="g-m-l-4">{{ title }}</span>
    </el-button>
  </div>
</template>

<script lang="ts">
import { reactive, defineComponent, computed, toRefs, onMounted } from 'vue'
import { uplpoadFiles, uploadFileAndFolder, getExistFolder, getExistFile } from '../service/api'
import { ElMessage, ElMessageBox } from 'element-plus'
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
  },
  setup(props, { emit }) {
    const state = reactive({
      loading: false,
      fileInput: undefined,
      selectedFolders: reactive([]),
      text:null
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
      let resData = null
      let folderName = null
      let fileName = null
      let index = 0
      for (const folder of state.selectedFolders) {
        formData.append(`files[${index}]`, folder)
        index++
        if (folder.webkitRelativePath && props.chooseType === 'folder') {
          folderName = folder.webkitRelativePath.split('/')[0]
        }else if(folder.name && props.chooseType === 'file')
        {
          fileName = [folder.name]
        }
      }
      formData.append('folderName', folderName)
      formData.append('folderId', props.folderId)
      formData.append('fileName',fileName)
      if(props.chooseType === 'folder') resData = await uniqueFolders(props.folderId, folderName)
      if(props.chooseType === 'file') resData = await uniqueFile(props.folderId, fileName)
      if (resData.exist) {
        let used = resData.used
        if(props.chooseType === 'folder'){
          state.text = used
          ? `（${folderName}）文件夹已被(${resData.taskNames.toString()})使用，无法上传同名文件夹，请重命名文件夹或删除任务`
          : `存在同名文件夹（${folderName}），继续上传将覆盖原文件夹内容，是否上传?`
        }else{
          state.text = used
          ? `（${fileName}）文件已被(${resData.taskNames.toString()})使用，无法上传同名文件，请重命名文件或删除任务`
          : `存在同名文件（${fileName}），继续上传将覆盖原文件内容，是否上传?`
        }
        
        const typeIcon = used ? 'error' : 'warning'

        ElMessageBox.confirm(state.text, '提示', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: typeIcon
        })
          .then(() => {

            used ? '' : uploadFile(formData)
          })
          .catch(() => {
            ElMessageCancel()
          })
      } else {
        uploadFile(formData)
      }
    }
    //上传文件
    const uploadFile = (formData) => {
      state.loading = true
      const api = props.chooseType === 'file' ? uplpoadFiles : uploadFileAndFolder
      api(formData)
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
    //文件夹唯一性验证
    const uniqueFolders = (parentId, folderName) => {
      let params = {
        parentId: parentId,
        folderName: folderName
      }
      return new Promise((resolve, reject) => {
        getExistFolder(params)
          .then((res: any) => {
            resolve(res.data)
          })
          .catch((e) => {
            reject(e)
          })
      })
    }
    //文件唯一性验证
    const uniqueFile = (parentId, fileName) => {
      let params = {
        parentId: parentId,
        fileName: fileName
      }
      return new Promise((resolve, reject) => {
        getExistFile(params)
          .then((res: any) => {
            resolve(res.data)
          })
          .catch((e) => {
            reject(e)
          })
      })
    }
    return {
      ...toRefs(state),
      handleFolderSelect,
      uploadFolders,
      triggerChange,
      uniqueFolders,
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
