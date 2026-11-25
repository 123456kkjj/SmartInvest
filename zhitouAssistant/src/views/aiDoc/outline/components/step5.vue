<template>
    <div class="container">
        <div class="desc-box">
            <div class="tit">生成标书文档</div>
            <img class="folder-bg" :src="getThemeConfig.aiDoc.sceneFolder5" alt="">
        </div>

        <!-- <div class="upload-box g-flex-center-center">
            <g-btn-upload class="max-content g-m-r-8" :showFileList="false" :auto-upload="false" :sizeLimitMB="100" acceptType=".doc, .docx, .pdf, .txt" v-model:data="page.fileList" @fileChange="fileUploadChange">
                <template #main>
                    <div class="columnFlex g-flex-col-center">
                        <div class="icon-box g-flex-center-center">
                            <img class="icon-56" src="@/assets/img/aiDoc/folder_icon.png" alt="">
                        </div>
                        <div class="desc">
                            <div>将招标文件拖拽到此处 或 点击上传</div>
                            <div>支持Word、Pdf、Txt ，单个文件不能超过15MB</div>
                        </div>
                    </div>
                </template>
            </g-btn-upload>
            <div class="columnFlex g-flex-col-center g-m-l-140" @click="assetsChoose">
                <div class="icon-box g-flex-center-center">
                    <img class="icon-56" src="@/assets/img/aiDoc/retrieval_icon.png" alt="">
                </div>
                <div class="desc">从素材库中选择</div>
            </div>
        </div> -->
        <!-- <div class="g-m-t-12">
            <g-analysis-files class="g-m-l-10 g-p-t-8" :action="page.analysisUrl" :closeAction="page.closeAction" :baseFormData="{}" dynamicKey="taskId" showFileCard accept=".doc, .docx, .pdf, .txt" v-model:isUploading="page.isUploadingFile" v-model:data="page.fileList"></g-analysis-files>
        </div> -->

        <div class="content">
            <div class="g-flex g-flex-row-center g-m-t-60 g-m-b-40">
                <el-button @click="$emit('prevStep')">上一步</el-button>
                
                <el-tooltip effect="dark" content="存在正在上传或解析失败文件，请等待或删除后操作" placement="top" :disabled="isSendable">
                    <el-button type="primary" :disabled="!isSendable" @click="nextStep" :loading="page.loading">下一步</el-button>
                </el-tooltip>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import pageData from './service/step3PageService'
import { writeArticle } from './service/api'
import { ElMessageBox } from 'element-plus'
import modal from '@/utils/modal'
import getThemeConfig from '@/theme/index'
import { deepCopy } from '@/utils'
import { ElMessage} from "element-plus"
export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        step1Form: {
            type: Object,
            default: () => {}
        },
        fileList: {
            type: Array,
            default: () => []
        },
    },
    components: {
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            form: {
                reference: undefined,
                materials: undefined,
            },
            page: {
                loading: false,

                isUploadingFile: false,
                limitNum: 1,
                analysisUrl: '/manage/sys/file-parser/start',
                closeAction: '/manage/sys/file-parser/stop',
                fileList: [],
            }
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
            emit('update:fileList', state.page.fileList)
        }, { deep: true })
        watch(() => state.page.fileList, () => {
            updateFormFiles()
        }, { deep: true })

        const isSendable = computed(() => {
            const isExistFail = state.page.fileList?.some(item => item.status === 'fail') // 存在解析失败的文件
            const isUploading = state.page.isUploadingFile
            if (isExistFail || isUploading) {
                return false
            }
            else {
                return true
            }
        })
        const nextStep = () => {
            // if(state.page.fileList.length >0){
                emit('nextStep')
            // }else{
            //      ElMessage.error('请先上传文件')
            // }
        }
        const initData = () => {
            (state as any).form = JSON.parse(JSON.stringify(prop.data))
            state.page.fileList = deepCopy(prop.fileList)

            emit('update:isChangeStep', false)
        }
        const updateFormFiles = () => {
            // 文件来源于素材库
            const isAssetsFile = state.page.fileList?.filter(item => item.status === 'success')?.[0]?.fileSource === 'assets'
            // 文件ids
            const successFileIds = state.page.fileList?.filter(item => item.status === 'success')?.map(item => item.id)

            state.form.reference = undefined
            state.form.materials = undefined
            
            if (isAssetsFile) {
                state.form.materials = successFileIds
            }
            else {
                state.form.reference = successFileIds
            }
        }
        const fileUploadChange = (file, fileList) => {
            // 个数限制
            // if ((state.page.limitNum >= 0) && (state.page.fileList?.length >= state.page.limitNum)) {
            //     ElMessageBox.confirm(`最多只能上传${state.page.limitNum}个文件`)
            //     return
            // }
            // state.page.fileList.push(file)

            // 只限定1个
            state.page.fileList = [file]
        }
        const assetsChoose = () => {
            modal({
                chooseType: 'single',
                component: () =>import("./assetsChoose/index.vue"),
                submit: (selections) => {
                    const files = selections.map(item => {
                        return {
                            id: item.id,
                            name: item.fileName,
                            status: 'success',
                            targetUrl: item.url,
                            size: item.materialSize,
                            data: item,
                            fileSource: 'assets', // 文件来源：素材库
                        }
                    })
                    state.page.fileList = files
                }
            })
        }
        onMounted(() => {
            initData()
        })
        return {
            ...toRefs(state),
            pageData,
            nextStep,
            formRef,
            fileUploadChange,
            isSendable,
            assetsChoose,
            getThemeConfig,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    width: 100%;
    max-width: 1200px;
    margin: 80px auto 0;
}
.desc-box {
    position: relative;
    width: calc(100% - 32px);
    left: 16px;
    background: var(--aiDoc-step5-bg) no-repeat;
    background-size: 100% auto;
    z-index: 1;
    .tit {
        padding: 54px 0 114px 64px;
        font-weight: 700;
        font-size: 32px;
        color: #FFFFFF;
        line-height: 46px;
    }
}
.folder-bg {
    position: absolute;
    top: -8px;
    right: 74px;
    width: 294px;
}
.upload-box {
    position: relative;
    margin-top: -40px;
    width: 100%;
    height: 276px;
    background: var(--aiDoc-step5-fileUpload);
    background-size: 100% 100%;
    z-index: 2;
}
.icon-box {
    width: 88px;
    height: 88px;
    background: #FFF;
    border-radius: 24px;
}
.max-content {
    width: max-content !important;
}
.desc {
    margin-top: 24px;
    height: 40px;
    text-align: center;
    font-size: 16px;
    line-height: 20px;
    color: #3D3D3D;
}
</style>
