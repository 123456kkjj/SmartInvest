<template>
    <div class="box">
        <div>
            <gPageBrand title="商务素材" desc="覆盖常用写作场景，提供丰富多样的标准化写作框架和格式指南。" brandName="template" bgColor="#d4e6ff"></gPageBrand>
        </div>
        <div class="content">
            <div class="g-m-b-10 header">
                <titler text="商务素材">
                  <template #title-other>
                    <span>（总量：{{ formatNumberSeparator(pageData.tableData.total) }} 个）</span>
                  </template>
                </titler>
                <div class="g-flex">
                    <div class="search-box">
                      <el-input
                        v-model="keyword"
                        class="search-text"
                        placeholder="请输入"
                        clearable
                        @keydown.enter="searchHandle"
                        @clear="searchHandle"
                        style="width: 320px;"
                      >
                        <template #prefix>
                          <el-icon class="el-input__icon"><search /></el-icon>
                        </template>  
                      </el-input>
                    </div>
                </div>
                <div class="search-tab-box g-m-t-22">
                  <div class="box-item">
                    <div class="tab-name">一级分类</div>
                    <div class="tab-list">
                      <div
                        v-for="(item, index) in classTypeList1"
                        :key="index"
                        class="tab-item"
                        :class="{on: item.isCheck}"
                        @click="handleTabClick(item, index, 'level1')"
                      >
                        {{ item.name }}
                      </div>
                      <!-- <div class="tab-item">全部</div>
                      <div class="tab-item">词汇</div>
                      <div class="tab-item">结构</div> -->
                    </div>
                  </div>

                  <div class="box-item g-m-t-15" v-if="classTypeList2.length > 0">
                    <div class="tab-name">二级分类</div>
                    <div class="tab-list">
                      <div
                        v-for="(item, index) in classTypeList2"
                        :key="index"
                        class="tab-item"
                        :class="{on: item.isCheck}"
                        @click="handleTabClick(item, index, 'level2')"
                      >
                        {{ item.name }}
                      </div>
                      <!-- <div class="tab-item">全部</div>
                      <div class="tab-item">排比</div>
                      <div class="tab-item">用典</div> -->
                    </div>
                  </div>
                </div>
            </div>
            <div class="list-data" v-loading="pageData.tableData.loading">
              <template v-if="pageData.tableData.list.length > 0">
                <scroller class="g-p-t-10 g-p-r-0" ref="scrollerRef" v-model:pageNo="pageData.query.pageNo" :total="pageData.tableData.total" :length="pageData.tableData.list.length" @refresh="getList">
                  <!-- g-flex-card card-item -->
                  <!-- g-flex-card  list-item -->
                  <el-row :gutter="20" style="width: 100%;">
                    <el-col :xs="12" :sm="8" :md="6" :lg="4" :xl="4" v-for="(item, index) in pageData.tableData.list" :key="index">
                      <div class="list-item pointer" @click="handleOperate('detail', item)">
                          <!-- <div class="item-pic">
                            <img :src="item.previewPicUrl" />
                          </div> -->
                          <div class="item-pic">
                            <imgAutoShow v-if="item.previewPicUrl" :url="item.previewPicUrl" />
                          </div>
                          <div class="item-title text-ellipsis" :title="item.templateName">{{ item.templateName }}</div>
                          <div class="shadow"></div>
                      </div>

                    </el-col>
                  </el-row>
                </scroller>
              </template>
              <div v-else class="no-data w-full h-full g-flex g-flex-row-center">
                <el-empty description="暂无数据" />
              </div>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, onBeforeUnmount } from "vue"
import { templateClassTypeTree, templatePageQuery, templateDetail } from "./service/api"
import pageData from "./service/pageService"
// import store from '@/store'
// import modal from "@/utils/modal"
import { ElForm, ElMessage, ElLoading, ElMessageBox } from 'element-plus'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { deepCopy, copyText, formatNumberSeparator } from "@/utils/index"
import { useRoute, useRouter } from 'vue-router'
import dayjs from "dayjs";
import imgAutoShow from "./component/imgAutoShow.vue"
export default defineComponent({
    components: {
      imgAutoShow,
    },
    setup() {
        const route = useRoute()
        const router = useRouter()
        const state = reactive({
            keyword: undefined,
            classificationId: undefined,
            subClassificationId: undefined,
            classTypeList1: [],
            classTypeList2: [],
        })
        const scrollerRef = ref(null)
        let loading:any = null

        const getClassification = () => {
          templateClassTypeTree().then(res => {
            console.log('===分类数据==res', res)
            if (res.data) {
              res.data.splice(0, 0, {
                id: -1, parentId: null, name: '全部', children: null, isCheck: true
              })
              res.data.forEach(item => {
                if (item.id != -1) {
                      item.isCheck = false
                    }
                if (item.children) {
                  item.children.splice(0, 0, {
                    id: -1, parentId: item.id, name: '全部', children: null, isCheck: true
                  })
                  item.children.forEach(p => {
                    if (p.id != -1) {
                      p.isCheck = false
                    }
                  })
                }
              })
            }
            state.classTypeList1 = res.data || []
          })
        }

        const handleTabClick = (row, index, classType = 'level1') => {
          if (row.isCheck == true) {
            return
          }

          if (classType == 'level1') {
            state.classTypeList1.forEach((p, i) => {
              if (index == i) {
                p.isCheck = true
              } else {
                p.isCheck = false
              }
            })
            if (row.id != -1) {
              state.classificationId = row.id
              state.classTypeList2 = row.children ? deepCopy(row.children) : []
            } else {
              state.classificationId = undefined
              state.classTypeList2 = []
            }
            state.subClassificationId = undefined
          }
          if (classType == 'level2') {
            state.classTypeList2.forEach((p, i) => {
              if (index == i) {
                p.isCheck = true
              } else {
                p.isCheck = false
              }
            })
            if (row.id != -1) {
              state.subClassificationId = row.id
            } else {
              state.subClassificationId = undefined
            }
          }
          pageData.query.classificationId = state.classificationId
          pageData.query.subClassificationId = state.subClassificationId
          pageData.query.pageNo = 1
          pageData.tableData.list = []
          if (scrollerRef.value) { // 重置滚动距离
            scrollerRef.value.resetScroll()
          }
          getList()
        }

        const searchHandle = () => {
          pageData.query.keyword = state.keyword || undefined
          pageData.query.pageNo = 1
          pageData.tableData.list = []
          getList()
        }

        const getList = () => {
          pageData.tableData.loading = true
          templatePageQuery(pageData.query).then((res?:any) => {
            console.log('===templatePageQuery===', res)
            // pageData.tableData.list = [{id: 111, previewPicUrl: 'https://img14.360buyimg.com/pop/jfs/t1/206931/36/50297/95464/6778e63fF1a8493b0/8bddd08333d04a08.jpg', templateName: '亚历山大大帝'}]
              if (res.records) {
                res.records.forEach((item) => {
                  pageData.tableData.list.push(item)
                })
                // pageData.tableData.list = res.records
                pageData.tableData.total = res.total
              }
              pageData.tableData.loading = false
          }).catch(() => {
            pageData.tableData.loading = false
          })
        }
        
        const handleOperate = async (type, row) => {
          // console.log(route, router)
          if (type == 'detail') {
            // loading = ElLoading.service({
            //   lock: true,
            //   text: '信息读取中，请耐心等待...',
            //   background: 'rgba(0, 0, 0, 0.5)',
            // })
            const res = await templateDetail(row.id)
            // loading.close()
            // alert(JSON.stringify(res))
            // alert('跳转至ai写作编辑页')
            if (res && res.data) {
              console.log(res.data)
              // sessionStorage.setItem('prevPageDetail', JSON.stringify(res.data))
              const data = {
                title: res.data?.fileInfo?.baseName,
                content: (res.data.templateContent && res.data.templateContent != '[object Object]') ? res.data.templateContent : '',
              }
              sessionStorage.setItem('prevPageDocContent', JSON.stringify(data) )
              router.push({
                path: '/aiDoc/docEditor',
                query: {
                  // from: route.path,
                  from: 'template'
                }
              })
            }
          }
        }
        
        onMounted(() => {
          getClassification()
          getList()
        })
        onBeforeUnmount(() => {
          for (const key in pageData.query) {
            if (key != 'pageNo' && key != 'pageSize') {
              pageData.query[key] = undefined
            }
          }
          pageData.query.pageNo = 1
          pageData.tableData.list = []
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            handleOperate,
            searchHandle,
            handleTabClick,
            dayjs,
            formatNumberSeparator,
        }
    }
})
</script>
<style lang="scss" scoped>
:deep(.page-brand) {
  // background-size: 100% 100%;
  height: 180px;
  .tit {
    color: #003E81;
  }
  .desc {
    color: #003E81;
  }
}
.box {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 20px;
    overflow: hidden;
    box-sizing: border-box;
    font-size: 15px;
}
.content {
    margin-top: 16px;
    flex: 1;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    box-sizing: border-box;
}
.header {
    padding: 12px 20px 15px;
    border-radius: 8px;
    background: #FFF;
}
.search-tab-box {
  .box-item {
    display: flex;
    color: #535456;
    line-height: 22px;
    // margin-bottom: 15px;
    // min-height: 40px;
    .tab-name {
      font-weight: 500;
      margin-right: 24px;
      color: #535456;
    }
    .tab-list {
      flex: 1;
      flex-wrap: wrap;
      display: flex;
      padding-left: 60px;
      position: relative;
    }
    .tab-item {
      margin-right: 32px;
      margin-bottom: 10px;
      // height: 24px;
      // margin-bottom: 17px;
      cursor: pointer;
      position: relative;
      &.on {
        color: #0256FF;
        &::after {
          content: '';
          position: absolute;
          left: 0;
          bottom: -1px;
          width: 100%;
          height: 3px;
          background-color: #0256FF;
          border-radius: 114px;
          z-index: 1;
        }
      }
      &:first-child {
        position: absolute;
        left: 0;
        top: 0;
      }
      &:hover {
        color: #0256FF;
      }
    }
  }
}
.my-collect {
    font-size: 15px;
    color: #161630;
    line-height: 14px;
}
.list-data {
    // padding-top: 10px;
    // overflow-y: auto;
    flex: 1;
    overflow: hidden;
    // padding-right: 10px;
}
.list-item {
    // margin-right: 20px;
    margin-bottom: 20px;
    padding: 20px 30px 0;
    box-sizing: border-box;
    // min-width: 222px;
    // min-height: 222px;
    background: linear-gradient( 180deg, rgba(225,230,240,0.84) 0%, rgba(242,244,247,0.69) 97%);
    box-shadow: 0px 4px 16px 0px rgba(210,214,228,0.3);
    border: 1px solid #FFFFFF;
    border-radius: 8px 8px 8px 8px;
    .item-pic {
      text-align: center;
      // min-height: 160px;
      img {
        width: 100%;
        height: 100%;
      }
    }
    
    .item-title {
      position: relative;
      margin-top: 8px;
      font-size: 15px;
      color: #535456;
      line-height: 14px;
      height: 14px;
      text-align: center;
      // background: url('@/assets/img/wangdaomodel/title-shadow0.png') no-repeat;
      // // background-size: auto 20px;
    }
    .shadow {
      height: 28px;
      width: 72px;
      margin: auto;
      margin-top: -8px;
      background: url('@/assets/img/wangdaomodel/title-shadow0.png') no-repeat;
    }
    &:hover {
      background: linear-gradient( 180deg, #BCD8FF 0%, rgba(236,244,255,0.6) 100%);
      box-shadow: 0px 4px 16px 0px rgba(210,214,228,0.3);
      border-color: #2A5BF4;
      // border: 1px solid;
      // border-image: linear-gradient(180deg, rgba(42.000001296401024, 91.00000217556953, 244.0000006556511, 1), rgba(132.01327621936798, 161.84669137001038, 255, 1)) 1 1;
      // border-radius: 8px 8px 8px 8px;
      .item-title {
        color: #2A5BF4;
      }
      .shadow {
        background-image: url('@/assets/img/wangdaomodel/title-shadow1.png');
      }
    }
}

.no-data {
  border-radius: 8px;
  background-color: #fff;
}
</style>
