<template>
    <div class="container-box">
        <div class="container">
            <g-analysis-files class="g-m-l-10 g-p-t-8" :action="page.analysisUrl" :closeAction="page.closeAction" :baseFormData="{}" dynamicKey="taskId" showFileCard accept=".doc, .docx, .pdf, .txt" v-model:isUploading="page.isUploadingFile" v-model:data="page.fileList"  v-if="page.fileList?.length > 0"></g-analysis-files>
            <el-input class="input-textarea" type="textarea" resize="none" :rows="5" :placeholder="placeholder" v-model="form.text" v-bind="$attrs" @keyup="handleKeyup"></el-input>
    
            <div class="submitBtn rowFlexBetween g-flex-row-right">
                <div class="g-flex">
                    <el-tooltip effect="dark" content="最多50个，每个100M，支持上传文档、图片" placement="top" v-if="getShowExpandBtn.includes('fileUpload')">
                        <g-btn-upload class="g-m-r-8" :showFileList="false" :auto-upload="false" :limit="50" :sizeLimitMB="100" multiple acceptType=".doc, .docx, .pdf, .xls, .xlsx, .txt, .md, .jpg, .jpeg, .png" @fileChange="fileUploadChange">
                            <template #main>
                                <el-button class="upload-btn" circle>
                                    <img class="icon-14" src="@/assets/img/chat/paperclip.svg" alt="">
                                </el-button>
                            </template>
                        </g-btn-upload>
                    </el-tooltip>
    
                    <el-tooltip effect="dark" content="存在解析失败文件，请删除后提问" placement="top" :disabled="!isExistFailFile">
                        <el-button class="g-m-r-12 send-btn" type="primary" :disabled="!isSubmitBtn" @click="submitBtnClick">
                            <img class="icon-16" src="@/assets/img/wangdaomodel/stop.svg" alt="" v-if="isChating">
                            <img class="icon-16" src="@/assets/img/wangdaomodel/send.png" alt="" v-else>
                        </el-button>
                    </el-tooltip>
                </div>
            </div>
        </div>
        <div class="ai-desc">内容由AI生成，仅供参考</div>

    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, computed, onBeforeMount } from "vue"
import modal from "@/utils/modal"
import { useRouter } from 'vue-router'
import { getBrandLogoNoText } from '@/utils/env'
import store from '@/store'
import { getDictValue } from '@/utils'

export default defineComponent({
    props: {
        placeholder: {
            type: String,
            default: '请输入你的问题，例如：总结该篇文章主旨'
        },
        chatLoading: {
            type: Boolean,
            default: false
        },
        isChating: {
            type: Boolean,
            default: false
        }
    },
    setup(prop, { emit }) {
        const router = useRouter()
        const state = reactive({
            form: {
                text: '',
            },
            page: {
                fileList: [],
                isUploadingFile: false,
                analysisUrl: '/manage/sys/file-parser/start',
                closeAction: '/manage/sys/file-parser/stop',
            }
        })
        // 存在解析失败的文件
        const isExistFailFile = computed(() => {
            return state.page.fileList?.some((item) => ['fail'].includes(item.status))
        })
        // 是否展示扩展按钮
        const getShowExpandBtn = computed(() => {
            let btns = []
            let uploadFile = getDictValue('aiDoc_chat_config', 'uploadFile')
           
            if (uploadFile == 1) {
                btns.push('fileUpload')
            }

            return btns
        })
        // 是否可以发送
        const isSubmitBtn = computed(() => {
            if (state.page.isUploadingFile || isExistFailFile.value || prop.chatLoading) {
                return false
            }
            else {
                return true
            }
        })
        const isSendable = computed(() => {
            const isEmptyVal = state.form.text?.trim() == '' || state.form.text?.replace(/\s/g, '')?.trim() == ''
            if (prop.isChating || (isEmptyVal && (state.page.fileList?.length === 0))) {
                return false
            }
            return true
        })

        const fileUploadChange = (file, fileList) => {
            state.page.fileList.push(file)
        }
        // 监听键盘按下
        const handleKeyup = (e) => {
            // 按下Enter时，不同时按下shift，才触发发送
            const onlyEnter = e.key === 'Enter' && !e.shiftKey
            if (onlyEnter) {
                handleSubmit()
            }
        }
        const submitBtnClick = () => {
            if (prop.isChating) {
                emit('stopChat')
            }
            else {
                handleSubmit()
            }
        }
        const handleSubmit = () => {
            // 按钮禁用时，不执行
            if (!isSubmitBtn.value) {
                return
            }

            // 无内容时，不执行
            if (!isSendable.value) {
                return
            }

            // 发送
            emit('submit', {
                text: state.form.text,
                fileList: state.page.fileList,
            })

            // 清空数据
            nextTick(() => {
                state.form.text = ''
                state.page.fileList = []
            })
        }
        
        onMounted(() => {
        })
        return {
            ...toRefs(state),
            getBrandLogoNoText,
            getShowExpandBtn,
            fileUploadChange,
            isExistFailFile,
            isSubmitBtn,
            handleSubmit,
            handleKeyup,
            submitBtnClick,
        }
    }
})
</script>
<style lang="scss" scoped>
.container-box {
    padding: 20px 20px 4px;
    box-sizing: border-box;
}
.container {
    position: relative;
    padding-bottom: 8px;
    background: #FFF;
    box-sizing: border-box;
    overflow: hidden;
    border-radius: 10px;
    border: 1px solid #E1E5EA;
    box-shadow: 0px 4px 10px 0px rgba(216,221,229,0.56);
}
.input-textarea {
    // margin-bottom: 8px;
    // height: 100px;
    :deep .el-textarea__inner {
        // height: 88px;
        box-sizing: border-box;
        box-shadow: unset;
    }
}
.ai-desc {
    padding-top: 4px;
    text-align: center;
    font-size: 13px;
    color: #A8ABB2;
    line-height: 18px;
}
</style>
