<template>
    <div class="file-box g-flex" @click="handleComponent">
        <img class="file-icon" :src="getFileIcon(file?.name)" alt="">
        <div class="file-info">
            <div class="file-name" :title="file?.name">{{ file?.name }}</div>
            <div class="file-desc g-m-t-8" v-if="file.status === 'success'">{{ getFileExtension(file?.name, false) }} {{ fileSizeFormatter(file?.size) }}</div>
            <div class="file-desc g-m-t-8" v-else-if="file.status === 'uploading'">解析中...</div>
            <div class="file-desc error g-m-t-8" v-else-if="file.status === 'fail'">解析失败</div>
        </div>

        <el-icon class="del" size="16" color="#db3529" @click.stop="$emit('delete', file)" v-if="showDel"><CircleCloseFilled /></el-icon>
    </div>
</template>
<script lang="ts">
import { toPage, getFileIcon, getFileExtension, fileSizeFormatter } from '@/utils';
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
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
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
    color: #000000;
    line-height: 16px;
    word-break: break-all;
    overflow: hidden;
    text-overflow: ellipsis;
    display: -webkit-box;
    -webkit-line-clamp: 1;
    -webkit-box-orient: vertical;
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
}
</style>
