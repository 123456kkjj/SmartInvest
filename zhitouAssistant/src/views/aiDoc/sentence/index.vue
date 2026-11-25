<template>
    <div class="box">
        <div>
            <gPageBrand title="金句库" desc="汇聚政策文件、重要讲话、经典公文中凝练精准、富有高度的核心语句。" brandName="sentence" bgColor="#d4e6ff"></gPageBrand>
        </div>
        <div class="content">
            <div class="g-m-b-10 header">
                <titler text="金句素材">
                  <template #title-other>
                    <span>（总量：{{ formatNumberSeparator(pageData.tableData.total) }} 条）</span>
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
                    <div class="g-flex pointer g-m-l-32" @click="myFavorHandle">
                        <img v-if="isFavor" src="@/assets/img/wangdaomodel/icon-star3.png" style="width: 14px;" />
                        <img v-else src="@/assets/img/wangdaomodel/icon-star2.png" style="width: 14px;" />
                        <span class="g-m-l-6 my-collect">我的收藏</span>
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
                      <el-dropdown v-if="classTypeList1More.length > 0" trigger="click">
                        <div class="tab-item tab-more">更多…</div>
                        <template #dropdown>
                          <el-dropdown-menu>
                            <div class="dropdown-more-cont">
                              <div v-for="(more, i) in classTypeList1More" :key="i" class="show-more-item" :class="{on: more.isCheck}" @click="handleTabClick(more, i, 'level1More')">{{ more.name }}</div>
                            </div>
                          </el-dropdown-menu>
                        </template>
                      </el-dropdown>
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
                      <el-dropdown v-if="classTypeList2More.length > 0" trigger="click">
                        <div class="tab-item tab-more">更多…</div>
                        <template #dropdown>
                          <el-dropdown-menu>
                            <div class="dropdown-more-cont">
                              <div v-for="(more, i) in classTypeList2More" :key="i" class="show-more-item" :class="{on: more.isCheck}" @click="handleTabClick(more, i, 'level2More')">{{ more.name }}</div>
                            </div>
                          </el-dropdown-menu>
                        </template>
                      </el-dropdown>
                    </div>
                  </div>
                </div>
            </div>
            <div class="list-data" v-loading="pageData.tableData.loading">
              <template v-if="pageData.tableData.list.length > 0">
                <scroller class="g-p-t-10" ref="scrollerRef" v-model:pageNo="pageData.query.pageNo" :total="pageData.tableData.total" :length="pageData.tableData.list.length" @refresh="getList">
                  <div class="g-flex-card card-item" v-for="(item, index) in pageData.tableData.list" :key="index">
                      <el-tooltip
                        class="tooltip-box"
                        effect="dark"
                        :content="item.tipContent"
                        raw-content
                        placement="top-start"
                      >
                        <div class="text">{{ item.sentenceContent }}</div>
                      </el-tooltip>
                      <!-- <div class="text" v-html="item.sentenceContent || '--'"></div> -->
                      <div class="g-m-t-12" v-if="item.sentenceClassificationList">
                          <span class="tag" v-for="(name, nIndex) in item.sentenceClassificationList" :key="nIndex">{{ name }}</span>
                      </div>

                      <div class="operation g-flex" :class="{'g-flex-row-between': item.isFavor == 1, 'g-flex-row-right': item.isFavor == 0 }">
                        <div v-if="item.isFavor == 1 && item.favorTime">{{ dayjs(item.favorTime).format('YYYY-MM-DD') }}</div>
                        <div class="g-flex g-flex-row-right">
                          <div class="g-flex pointer" @click="handleOperate('collect', item)">
                              <img v-if="item.isFavor == 0" src="@/assets/img/wangdaomodel/icon-star0.png" style="width: 14px;" />
                              <img v-if="item.isFavor == 1" src="@/assets/img/wangdaomodel/icon-star1.png" style="width: 14px;" />
                              <span class="g-m-l-6">收藏</span>
                          </div>
                          <div class="g-flex pointer g-m-l-24" @click="handleOperate('copy', item)">
                              <el-icon color="#8A8C8E"><CopyDocument /></el-icon>
                              <span class="g-m-l-4">复制</span>
                          </div>
                        </div>
                      </div>
                  </div>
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
import { sentenceClassTypeTree, sentencePageQuery, sentenceMyFavorList, sentenceCollect, docDelete, docDetail, batchDelete } from "./service/api"
import pageData from "./service/pageService"
// import store from '@/store'
// import modal from "@/utils/modal"
import { ElForm, ElMessage, ElLoading, ElMessageBox } from 'element-plus'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { deepCopy, copyText, formatNumberSeparator } from "@/utils/index"
import { useRouter } from 'vue-router'
import dayjs from "dayjs";
export default defineComponent({
    setup() {
        const router = useRouter()
        const state = reactive({
            keyword: undefined,
            isFavor: false,
            classificationId: undefined,
            subClassificationId: undefined,
            classTypeList1: [],
            classTypeList1More: [],
            classTypeList2: [],
            classTypeList2More: [],
            moreMax: 20,
        })
        const scrollerRef = ref(null)

        const getClassification = () => {
          sentenceClassTypeTree().then(res => {
            console.log('===分类数据==res', res)
            if (res.data && res.data.length > 0) {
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
              if (res.data.length > state.moreMax) {
                state.classTypeList1 = res.data.splice(0, state.moreMax)
                state.classTypeList1More = res.data.splice(state.moreMax)
              } else {
                state.classTypeList1 = res.data
                state.classTypeList1More = []
              }
            } else {
              state.classTypeList1 = []
              state.classTypeList1More = []
            }
            // state.classTypeList1 = res.data || []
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
              const tempList2 =  row.children ? deepCopy(row.children) : []
              if (tempList2.length > state.moreMax) {
                state.classTypeList2 = tempList2.splice(0, state.moreMax)
                state.classTypeList2More = tempList2.splice(state.moreMax)
              } else {
                state.classTypeList2 = tempList2
                state.classTypeList2More = []
              }
              // state.classTypeList2 = row.children ? deepCopy(row.children) : []
            } else {
              state.classificationId = undefined
              state.classTypeList2 = []
              state.classTypeList2More = []
            }
            state.subClassificationId = undefined
          }
          if (classType == 'level1More') {
            state.classTypeList1.forEach((p, i) => {
              p.isCheck = false
            })
            state.classTypeList1More.forEach((p, i) => {
              if (index == i) {
                p.isCheck = true
              } else {
                p.isCheck = false
              }
            })
            state.classificationId = row.id
            const tempList2 =  row.children ? deepCopy(row.children) : []
            if (tempList2.length > state.moreMax) {
              state.classTypeList2 = tempList2.splice(0, state.moreMax)
              state.classTypeList2More = tempList2.splice(state.moreMax)
            } else {
              state.classTypeList2 = tempList2
              state.classTypeList2More = []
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
          
          if (classType == 'level2More') {
            state.classTypeList2.forEach((p, i) => {
              p.isCheck = false
            })
            state.classTypeList2More.forEach((p, i) => {
              if (index == i) {
                p.isCheck = true
              } else {
                p.isCheck = false
              }
            })
            state.subClassificationId = row.id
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

        const myFavorHandle = () => {
          state.isFavor = !state.isFavor
          pageData.query.pageNo = 1
          pageData.tableData.list = []
          getList()
        }

        const getList = () => {
          // console.log('...state.isFavor...' + state.isFavor)
          pageData.tableData.loading = true
          if (!state.isFavor) {
            sentencePageQuery(pageData.query).then((res?:any) => {
              console.log('===sentencePageQuery===', res)
              if (res.records) {
                res.records.forEach((item) => {
                  item.tipContent = `<div class="temp-tooltip-cont">${item.sentenceContent || '--'}</div>`
                  pageData.tableData.list.push(item)
                })
                // pageData.tableData.list = res.records
                pageData.tableData.total = res.total
              }
              pageData.tableData.loading = false
            }).catch(() => {
              pageData.tableData.loading = false
            })
          } else {
            sentenceMyFavorList(pageData.query).then((res?:any) => {
              console.log('===sentenceMyFavorList===', res)
              if (res.records) {
                res.records.forEach((item) => {
                  item.tipContent = `<div class="temp-tooltip-cont">${item.sentenceContent || '--'}</div>`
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
        }
        
        const handleOperate = async (type, row) => {
          if (type == 'collect') {
            await sentenceCollect(row.isFavor == 0 ? 'favor' : 'unFavor', row.id)
            // pageData.tableData.list = []
            // getList()
            if (row.isFavor == 0) {
              ElMessage.success('收藏成功')
            } else {
              ElMessage('已取消收藏')
            }
            row.isFavor = row.isFavor == 1 ? 0 : 1
            if (row.isFavor == 1) {
              row.favorTime = dayjs().format('YYYY-MM-DD')
            } else {
              row.favorTime = undefined
            }
          }
          if (type == 'copy') {
            copyText(row.sentenceContent)
          }
            // if (type == 'del') {
            //     ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
            //         docDelete(row.id).then((res) => {
            //             getList()
            //             ElMessageSuccess()
            //         })
            //     })
            //     .catch(() => {
            //     });
            // }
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
            myFavorHandle,
            handleTabClick,
            dayjs,
            formatNumberSeparator,
        }
    }
})
</script>
<style lang="scss">
.dropdown-more-cont {
  min-width: 100px;
  padding: 4px 12px;
  max-height: 190px;
  overflow-y: auto;
  color: #535456;
  
  .show-more-item {
      line-height: 26px;
      margin-bottom: 4px;
      cursor: pointer;
      position: relative;
      font-size: 15px;
      &.on {
        color: #0256FF;
      }
      &:hover {
        color: #0256FF;
        // opacity: 0.8;
      }
    }
}
</style>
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
      line-height: 22px;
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
    .tab-more {
      outline: none;
      &:first-child {
        position: relative;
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
.card-item {
    margin-right: 20px;
    margin-bottom: 20px;
    padding: 20px 20px 0;
    height: 196px;
    box-sizing: border-box;
    border: 1px solid transparent;
    border-bottom: 6px solid transparent;
    transition: all 0.2s ease-in-out;
    background: #FFF;
    border-radius: 8px;
    position: relative;
    &:hover {
      transform: translateY(-10px);
      border-color:  #2A5BF4;
      box-shadow: 0px 10px 10px 0px rgba(195, 216, 250, 1);
      background-image: url('@/assets/img/aiDoc/sentence_card_bg.png');
      background-position: 100% 0;
      background-size: 100%;
      background-repeat: no-repeat;
    }

    .text {
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 4;
      -webkit-box-orient: vertical;
      font-size: 15px;
      color: #535456;
      line-height: 20px;
      max-height: 80px;
    }
    .tag {
        display: inline-block;
        margin-right: 8px;
        padding: 4px 6px;
        box-sizing: border-box;
        line-height: 14px;
        color: #556AB6;
        background: #ECF0FF;
        border-radius: 4px;
        font-size: 13px;
    }
    .operation {
        position: absolute;
        bottom: 10px;
        left: 0;
        width: 100%;
        padding: 0 20px;
        box-sizing: border-box;
        font-size: 15px;
        color: #8A8C8E;
        line-height: 14px;
    }
}
.no-data {
  border-radius: 8px;
  background-color: #fff;
}
</style>
