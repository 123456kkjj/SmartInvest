<template>
  <div class="container">
    <div class="g-flex" v-if="page.navs.length > 0">
      <!-- <el-button class="g-m-r-8 g-m-b-2" type="primary" icon="Back" size="small" circle @click="goBack"></el-button> -->
      <span class="file-path-title g-m-b-2">文件路径：</span>
      <el-breadcrumb class="breadcrumb" separator="/" v-if="page.navs && page.navs.length">
          <el-breadcrumb-item v-for="(item, i) in page.navs" :key="i" @click="handleBread(item, i)">
              <span :class="['crumbSpan', i === (page.navs.length - 1) && 'end']" :title="item.label">{{ item.label }}</span>
          </el-breadcrumb-item>
      </el-breadcrumb>
    </div>
    <div class="filePreview">
      <div class="name" :title="file.title">{{ file.title }}</div>
      <g-md-render class="markdown" :data="file.content" v-if="file.content"></g-md-render>
      <el-empty v-else description="暂无数据" />
    </div>
  </div>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs, ref, nextTick, watch } from 'vue'
import { writeMaterialDetail } from './service/api'
import { useRoute, useRouter } from 'vue-router'
export default defineComponent({
  name: 'filePreview',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const state = reactive({
      page: {
        navs: [],
      },
      file: {
        content: '',
        title: '',
      }
    })
    const getDocData = () => {
      const assetId = route.query.assetId
      // 资源
      if (assetId) {
        assetDetail()
      }
    }
    const assetDetail = () => {
      writeMaterialDetail(route.query.assetId).then((res: any) => {
        state.file.content = res.data.materialContent
        state.file.title = res.data.fileName
      })
    }
    const handleBread = (item, index) => {
      state.page.navs.length = index + 1
      const dataCenterBreadcrumb = JSON.stringify({
        navs: state.page.navs,
      })
      sessionStorage.setItem('dataCenterBreadcrumb', dataCenterBreadcrumb)
      router.push({
        path: '/aiDoc/assets'
      })
    }
    const goBack = () => {
      const navs = state.page.navs
      const item = navs[navs.length - 1]
      const index = navs.length - 1
      handleBread(item, index)
    }
    const initNav = () => {
      const filePreviewBreadcrumb = JSON.parse(sessionStorage.getItem('filePreviewBreadcrumb') || '[]')
      state.page.navs = filePreviewBreadcrumb
    }
      
    onMounted(() => {
      getDocData()
      initNav()
    })
    return {
      ...toRefs(state),
      handleBread,
      goBack,
    }
  }
})
</script>
<style lang="scss" scoped>
.container {
  padding: 20px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  height: calc(100% - 72px);
}
.filePreview {
  display: flex;
  flex-direction: column;
  width: 860px;
  margin: 0 auto;
  height: calc(100%);
  background: #fff;
  border-radius: 12px;
  padding: 20px 20px 20px 30px;
  .name {
    width: 100%;
    max-height: 56px;
    margin-bottom: 20px;
    line-height: 28px;  
    font-weight: 600;
    font-size: 26px;
    color: #384D6B;
    overflow: hidden;
    text-overflow: ellipsis;
    word-break: break-all;
    display: -webkit-box;
    -webkit-box-orient: vertical;
    -webkit-line-clamp: 2;
  }
  .markdown {
    padding-right: 8px;
    // height: calc(100% - 76px);
    overflow-y: auto;
    flex: 1;
  }
}
:deep .markdown p img {
  width: 70%;
  margin-left: 10%;
  margin-right: 20%;
  border-radius: 10px;
  border: 20px solid transparent;
}
.breadcrumb {
  :deep .el-breadcrumb__inner {
    cursor: pointer !important;
  }
}
.crumbSpan {
  overflow: hidden;
  text-overflow: ellipsis;
  display: inline-block;
  max-width: 400px;
  line-height: 2;
}
.file-path-title {
  // margin-right: 12px;
  color: #606266;
  font-size: 15px;
}
</style>
