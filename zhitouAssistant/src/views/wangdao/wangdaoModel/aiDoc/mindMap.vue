<template>
    <docLayout leftTitle="主题"  nav="结构大纲">
        <template #navRight>
            <el-button @click="back">返回</el-button>
            <el-button type="primary" @click="reportCallback">开始写报告</el-button>
        </template>
        <template #leftContent>
            <div>
                <div class="left-content-title">{{ title }}</div>
                <div class="left-content">摘要：{{ summary || '无' }}</div>
            </div>
        </template>
        <template #right>
            <div class="mindmap-content">
                <mindRight ref="mindmap" :data="outlineTree"></mindRight>
            </div>
        </template>
    </docLayout>
</template>
<script lang="ts">
import { defineComponent, onBeforeMount, reactive, ref, toRefs } from 'vue'
import mindRight from './component/mindRight.vue'
import docLayout from './component/docLayout.vue';
import { useRouter } from 'vue-router'
import { completionId } from './component/service/editor'
import { saveDoc } from './service/api'

export default defineComponent({
    components: {mindRight, docLayout,},
    setup() {
        const mindmap = ref()
        const state = reactive({
            title: undefined,
            summary: undefined,
            outlineTree: {}
        })
        const router = useRouter()
        const reportCallback = () => {
            // 更新本地tree
            const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
            const mapData = mindmap.value.getMapData().root
            const tree = completionId([mapData], 'updateLabel')
            
            articleInfo.article.response = tree
            localStorage.setItem('articleInfo', JSON.stringify(articleInfo))

            saveDoc().then(() => {
                router.push({path:'/aiReport'})
            })
        }
        const back = () => {
            router.back()
        }
        
        onBeforeMount(() => {
            // 获取本地存储的文章信息
            const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
            const tree = completionId(articleInfo.article.response, 'updateText')
            state.title = articleInfo.title
            state.summary = articleInfo.summary
            state.outlineTree = tree[0]
        })
        return {
            mindmap,
            back,
            ...toRefs(state),
            reportCallback
        }
    },
})
</script>
<style lang="scss" scoped>
.left-content-title{
    font-size: 16px;
    font-family: PingFang SC, PingFang SC;
    font-weight: 500;
    color: #1D212A;
    line-height: 32px;
    margin: 10px;
}
.mindmap-content{
    box-sizing: border-box;
    margin: 20px;
    width: calc(100% - 40px);
    height: calc(100% - 40px);
    min-width: 850px;
}
.left-content{
    box-sizing: border-box;
    width: 320px;
    height: 435px;
    margin-left: 10px;
    background: linear-gradient(180deg, #E8F2FF 0%, rgba(240,244,255,0) 100%);
    border-radius: 20px 20px 20px 20px;
    color: #4E5A6A;
    line-height: 24px;
    padding: 16px;
}
</style>