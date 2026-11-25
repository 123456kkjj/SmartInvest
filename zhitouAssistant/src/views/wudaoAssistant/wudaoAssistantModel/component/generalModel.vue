<template>
    <div class="general-model-chat">
        <g-md-render class="md-info" :data="chatItem.message"></g-md-render>
        <template v-if="fileList?.length">
            <el-divider content-position="left">引用</el-divider>
            <div class="cited-article cursor-pointer" v-for="item in fileList" :key="item.datasetId"
                @click="openArticleWin(item)">
                <span>{{ item.documentName }}</span>
                <el-icon>
                    <MoreFilled />
                </el-icon>
            </div>
        </template>
    </div>

</template>

<script lang="ts">
import { defineComponent, ref, computed, watch } from 'vue'
import { MoreFilled } from '@element-plus/icons-vue'
import modal from '@/utils/modal';

export default defineComponent({
    components: {
        MoreFilled
    },
    props: {
        chatItem: {
            type: Object,
            default: () => ({})
        },
        articleInfoList: {
            type: Array,
            default: () => []
        },
        callback: {
            type: Function
        }
    },
    setup(props) {
        let fileList = ref<any[] | null>(null)

        const updateFileList = () => {
            const source = props.articleInfoList;
            // 类型检查
            if (!source || !Array.isArray(source) || source.length === 0) {
                fileList.value = [];
                return;
            }

            const seen = new Set();
            fileList.value = source.reduce<any[]>((acc: any[], item: any) => {
                const docId = item.document_id ?? item.documentId;
                if (!seen.has(docId)) {
                    seen.add(docId);
                    acc.push({
                        ...item,
                        documentId: docId,
                        documentName: item.document_name ?? item.documentName,
                        duplicateSpansList: item.duplicate_spans ?? item.duplicateSpansList
                    });
                }
                return acc;
            }, []);
        };

        const getFileDetail = (docId: string) => {
            if (!fileList.value) return;

            const data = fileList.value.filter((item: any) => item.documentId == docId)
            if (data?.length > 0) {
                modal({
                    component: () => import('@/views/wudaoAssistant/wudaoAssistantModel/component/citedArticleDrawer.vue'),
                    title: data[0].documentName,
                    fileData: data,
                })
            }
        }

        const openArticleWin = (item: any) => {
            getFileDetail(item.documentId)
        }

        watch(() => props.articleInfoList, () => {
            updateFileList()
        }, { immediate: true, deep: true });

        return {
            fileList,
            openArticleWin,
            updateFileList,
            getFileDetail
        }
    }
})
</script>
<style lang="scss" scoped>
.general-model-chat {
    .cited-article {
        display: flex;
        justify-content: space-between;
        color: #56acfd;
        font-size: 13px;
        padding: 5px 10px;
        border-radius: 15px;
        background-color: #f6f9ff;
        margin-bottom: 5px;
    }

    :deep(.md-info) {
        p:last-child {
            margin-bottom: 0 !important;
        }
    }
}
</style>