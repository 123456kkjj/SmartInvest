<template>
    <el-drawer :title="fileData.title" :size="700" v-model="visible" :before-close="handleClose">
        <div v-loading="loading">
            <template v-for="(item, index) in searchTexts" :key="index">
                <div class="content">
                    <div class="tag">
                        <img src="@/assets/img/chat/file_tag.png" alt="引用文章" width="10" height="10" />
                        #{{ index + 1 }}
                    </div>

                    <template v-if="item?.splitContent?.length>0">
                        <template v-for="(item2, index2) in item.splitContent" :key="index2">
                            <span :class="item2.isSplit ? 'highlight' : ''" v-html="item2.str"></span>
                        </template>
                    </template>
                    <template v-else>
                        <div class="md" v-html="item.content"></div>
                    </template>
                </div>
            </template>
        </div>
    </el-drawer>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs } from 'vue'
import { useRouter } from 'vue-router'

interface SearchTextItem {
    segmentId: string;
    content: string;
    docId: string;
    textHighlightlingList?: any[];
    splitContent?: SplitContentItem[];
}

interface SplitContentItem {
    str: string;
    isSplit: boolean;
}

interface FileDataItem {
    segmentId: string;
    content: string;
    documentId: string;
    duplicateSpansList?: any[];
}

export default defineComponent({
    props: {
        close: {
            type: Function
        },
        fileData: {
            type: Array as () => FileDataItem[],
            required: true
        },
        answerText: {
            type: String
        },
    },
    setup(prop) {
        const state = reactive({
            visible: true,
            textHighlightlingList: [] as any[],
            loading: false,
            searchTexts: [] as SearchTextItem[],
        })

        const router = useRouter()

        const handleClose = () => {
            state.visible = false
            prop.close(300)
        }

        const splitTextBySpans = (str: string, spans?: any[]): SplitContentItem[] => {
            if (!spans?.length) return [];
            let result: SplitContentItem[] = [];
            let lastEnd = 0;
            spans?.forEach(span => {
                const [start, end] = span;

                if (start > lastEnd) {
                    result.push({
                        str: str.substring(lastEnd, start),
                        isSplit: false
                    });
                }

                result.push({
                    str: str.substring(start, end),
                    isSplit: true
                });

                lastEnd = end;
            });

            if (lastEnd < str.length) {
                result.push({
                    str: str.substring(lastEnd),
                    isSplit: false
                });
            }
            return result;
        }

        //获取需要截断的文本
        const sliceText = () => {
            state.searchTexts.forEach((item) => {
                item.splitContent = [...splitTextBySpans(item.content, item.textHighlightlingList)]
            })
        }
        
        const initData = () => {
            state.searchTexts = prop.fileData.map((item: FileDataItem) => ({
                segmentId: item.segmentId,
                content: item.content,
                docId: item.documentId,
                textHighlightlingList: item.duplicateSpansList,
                splitContent: []
            }))
            sliceText()
        }

        onMounted(() => {
            initData()
        })

        return {
            handleClose,
            ...toRefs(state),
        }
    },
})
</script>
<style lang="scss" scoped>
.rowFlex{
  justify-content: space-between;
}
.tag{
  width: calc(100% - 20px);
  border-bottom: 1px solid #EAECEE;
  padding-bottom: 4px;
  font-size: 15px;
  color: #0068FB;
  margin-bottom: 4px;
}
.content{
  width: 100%;
  margin: 10px 0;
  padding: 10px;
  box-sizing: border-box;
  font-size: 13px;
  color: #626875;
  line-height: 22px;
  box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
  border-radius: 8px 8px 8px 8px;
  border: 1px solid #DEE1E6;
}
.highlight{
  background: rgba(42,91,244,0.15);
}
</style>
