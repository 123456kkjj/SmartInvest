<template>
    <div class="file-box g-flex" @click="handleComponent">
        <img class="file-icon" :src="getFileIcon(file?.name)" alt="">
        <div class="file-info">
            <div class="file-name" :title="file?.name">{{ file?.name }}  <span v-if="file?.size">{{ fileSizeFormatter(file?.size) }}</span></div>
            <!-- <div class="file-desc g-m-t-8" v-if="file.status === 'success'">{{ getFileExtension(file?.name, false) }} <span v-if="file?.size">{{ fileSizeFormatter(file?.size) }}</span></div> -->
            <!-- <div class="file-desc g-m-t-8" v-else-if="file.status === 'uploading'">解析中...</div> -->
            <div class="file-desc g-m-t-8" v-if="file.status === 'uploading'">
                <el-progress class="progress" :percentage="page.progress" :show-text="false" :duration="20" striped striped-flow :stroke-width="6" color="#409eff" />
            </div>
            <div class="file-desc error g-m-t-8" v-else-if="file.status === 'fail'">解析失败</div>
        </div>

        <el-icon class="del" size="16" color="#db3529" @click.stop="$emit('delete', file)" v-if="showDel"><CircleCloseFilled /></el-icon>

        <div class="shadow" v-if="file.status === 'success'">{{ shadowText }}</div>
    </div>
</template>
<script lang="ts">
import { toPage, getFileIcon, getFileExtension, fileSizeFormatter, simulateProgress } from '@/utils';
import { defineComponent, reactive, toRefs, watch, onMounted, computed } from 'vue'
import modal from "@/utils/modal";
export default defineComponent({
    props: {
        file: {
            type: Object,
        },
        showDel: {
            type: Boolean,
            default: false,
        },
        handleFileClickCallback: {
            type: Function
        },
        shadowText: {
            type: String,
            default: '下载'
        },
    },
    setup(prop, { emit }) {
        const state = reactive({
            page: {
                progress: 0,
            }
        })

        watch(() => prop.file.status, () => {
            const isUploading = prop.file.status === 'uploading'
            updateProgress()
        })

        const viewPDF = () => {
            const url = window.location.origin + prop.file.targetUrl
            modal({
                url: url,
                isRawFile: false,
                component: () =>import("@/components/previewDialog/previewPDF.vue"),
            });
        }
        const viewPic = () => {
            const url = window.location.origin + prop.file.targetUrl
            modal({
                url: url,
                isRawFile: false,
                component: () => import("@/components/previewDialog/previewImage.vue"),
            });
        }
        const handleComponent = () => {
            // 未完成解析的，禁止点击
            if (prop.file.status !== 'success') {
                return
            }

            // 有自定义点击事件的，执行
            if (prop.handleFileClickCallback) {
                prop.handleFileClickCallback(prop.file)
                return
            }

            // 无自定义事件，则默认执行下载
            if (!prop.file.targetUrl) {
                return
            }

            const extend = '.' + getFileExtension(prop.file?.name)
            const isPDF = ['.pdf'].includes(extend)
            const isPicture = ['.png', 'jpg', 'jpeg', '.gif'].includes(extend)
            if (isPDF) {
                viewPDF()
            }
            else if (isPicture) {
                viewPic()
            }
            else {
                const url = window.location.origin + prop.file.targetUrl
                toPage(url)
            }
        }
        const updateProgress = () => {
            simulateProgress(30 * 1000, (progress) => {
                state.page.progress = progress
            })
        }
        const downloadFile = (url) => {
            const fullLink = location.origin + url
            toPage(fullLink)
        }
        onMounted(() => {
        })
        return {
            ...toRefs(state),
            downloadFile,
            getFileIcon,
            handleComponent,
            getFileExtension,
            fileSizeFormatter,
            updateProgress,
        }
    },
})
</script>
<style lang="scss" scoped>

.file-box {
    position: relative;
    margin-right: 6px;
    margin-bottom: 6px;
    // width: max-content;
    width: 220px;
    box-sizing: border-box;
    padding: 10px 12px;
    background-color: rgba(78, 89, 105, 0.06);
    border-radius: 4px;
    cursor: pointer;
    &:hover {
        .shadow {
            opacity: 1;
        }
    }
}
.file-icon {
    margin-right: 8px;
    width: 24px !important;
    height: 24px !important;
    border-radius: unset !important;
}
.file-name {
    max-width: 170px;
    font-weight: 600;
    font-size: 15px;
    color: #444054;
    line-height: 16px;
    word-break: break-all;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
    span {
        margin-left: 10px;
        color: #A6A8BE;
    }
}
.file-desc {
    font-size: 13px;
    color: #999999;
    line-height: 12px;
    &.error {
        color: #FF3F3F;
    }
}
.del {
    position: absolute;
    top: -6px;
    right: -6px;
    z-index: 2;
}
.progress {
    height: 12px;
    line-height: 12px;
}
.shadow {
    opacity: 0;
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    transition: all 0.3s ease-in-out;
    background: rgba(0, 0, 0, 0.6);
    border-radius: 4px;
    color: #FFF;
    z-index: 1;
}
</style>
