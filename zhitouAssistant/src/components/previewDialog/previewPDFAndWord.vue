<template>
    <el-dialog v-model="dialogVisible" title="预览" width="60%" center :before-close="onClose" class="modelTalk" @open="dialogOpenHandler" id="dialogBox" v-if="dialogMount">
        <div ref="modelTalkRef"  id="modelTalk" style="width:100%;height:100%;">
            <!-- <iframe v-if="/.pdf/.test(source)" :src="source" frameborder="0" width="100%" height="600px" ></iframe> -->
            <pdf v-for="item in numPages" :key="item" v-if="/.pdf/.test(source)" :src="source" :page="item" style="width:100%"></pdf>
            <!-- <div class="hiddenDownLoad" v-if="/.pdf/.test(source)" ></div> -->
            <div ref="childRef" class="childRef" v-else></div>
        </div>
        <div class="mask" :class="!loadingShow && 'hide'" v-if="mountMask">
            <el-progress
                class="progress"
                :percentage="getProgress"
                :stroke-width="15"
                striped
                striped-flow
                :duration="10"
                text-inside
                v-if="loadingShow"
            />
        </div>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, nextTick, toRefs, computed, onBeforeMount } from 'vue'
import pdf from 'vue3-pdf'
import axios from 'axios';
import { renderAsync } from "docx-preview";
import { useStore } from "vuex";
import { addWaterMark } from '@/utils/watermark'
import { getWatermark } from '@/views/system/watermarkSetting/service/api'
export default defineComponent({
    props: {
        url: {
            type: String,
            default: '',
        },
        close:{
            type:Function
        }
    },
    components: {
        pdf
    },
    setup(prop) {
        const store = useStore();
        const state = reactive({
            numPages:0,
            source: '',
            dialogMount: false,
            dialogVisible: false,
            modelTalkRef: null,
            loadingShow: false,
            mountMask: false,
            progress: {
                loaded: 0,
                total: 0,
            },
        })
        const getNumPages = (url) => {
            state.loadingShow = true
            state.mountMask = true
            let loadingTask = pdf.createLoadingTask(url, {
                onProgress: (progress) => {
                    state.progress = { ...progress }
                    // 关闭进度条
                    if (progress.loaded >= progress.total) {
                        // 隐藏进度条
                        setTimeout(() => {
                            state.loadingShow = false
                        }, 1000)
                        // 隐藏进度条灰色背景
                        setTimeout(() => {
                            state.mountMask = false
                        }, 1300)
                    }
                }
            })
            loadingTask.promise.then(pdf => {
                state.numPages= pdf.numPages
                console.log(99,state.numPages);
            }).catch(err => {
                console.error('pdf 加载失败', err);
            })
        }
        const checkPdf = (fileurl) => {
            if(!fileurl){
                return
            }
            if(!/.pdf/.test(fileurl)){
                //选择要渲染的元素
                let childRef: any = document.getElementsByClassName('childRef')
                const config: any = {responseType:'blob'}
                const typeArr = fileurl.split('.')
                const type = 'file.'+typeArr[typeArr.length-1]
                axios.get(fileurl,config).then((res)=>{
                    let file = new File([res.data],type)
                    renderAsync(
                        file, // Blob | ArrayBuffer | Uint8Array, 可以是 JSZip.loadAsync 支持的任何类型
                        childRef[0], // HTMLElement 渲染文档内容的元素,
                    ).then(res => {
                        console.log("res---->", res)
                    })
                }) 
            } else {
                state.source = fileurl
                getNumPages(state.source)
            }
            state.dialogVisible = true

        }
        const onClose = () => {
            state.source = ''
            state.dialogVisible = false
            setTimeout(() => {
                state.dialogMount = false
            }, 300)
        }
        const dialogOpenHandler = () => {
            addWaterMark(store.state.user.watermark, state.modelTalkRef)
            nextTick(()=>{
                // document.getElementById('dialogBox').oncontextmenu = () => false
            })
        }
        // 获取pdf加载进度
        const getProgress = computed(() => {
            const loaded = state.progress.loaded
            const total = state.progress.total
            let percent = 0
            if (total > 0) {
                if (loaded <= total) {
                    percent = Math.floor((loaded / total) * 100)
                } else {
                    percent = 100
                }
            }
            return percent
        })

        onBeforeMount(() => {
            state.dialogMount = true
        })
        onMounted(() => {
            checkPdf(prop.url)

            getWatermark().then((res) => {
                store.commit('user/saveWatermark', res.data)
            })
        })
        return {
            onClose,
            dialogOpenHandler,
            getProgress,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.modelTalk.el-dialog {
    .el-dialog__body {
        position: relative;
    }
}
.mask {
    position: absolute;
    background: rgba(0, 0, 0, 0.3);
    width: 100%;
    height: 100%;
    top: 0;
    left: 0;
    z-index: 10;
    transition: all 0.2s ease-in-out;
    &.hide {
        background: unset;
    }
}
.progress {
    position: absolute;
    width: calc(100% - 50px);
    box-sizing: border-box;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
}
</style>
