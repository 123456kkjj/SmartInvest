<template>
    <div class="box">
        <div>
          <gPageBrand title="模板库" desc="覆盖常用写作场景，提供丰富多样的标准化写作框架和格式指南。"></gPageBrand>
        </div>
        <div class="content">
            <div class="g-m-b-10 header">
                <titler text="模板库">
                  <template #title-other>
                    <span>(总量:{{ formatNumberSeparator(pageData.tableData.total) }}个)</span>
                  </template>
                  <template #title-right>
                    <div class="title-actions">
                    <el-button class="upload-btn" type="primary" @click="handleComponent('upload')">上传模板</el-button>
                    <!-- 搜索框 -->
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
                        <template #suffix>
                          <el-icon class="el-input__icon pointer" @click="searchHandle"><search /></el-icon>
                        </template>
                      </el-input>
                    </div>
                    </div>
                  </template>
                </titler>
                <!-- 列表 -->
                <g-table class="table" ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading" >
                    <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                        <el-table-column v-bind="item" v-if="item.prop === 'templateName'">
                            <template #default="scope">
                                <span class="name-cell">{{ scope.row[item.prop] }}</span>
                            </template>
                        </el-table-column>
                        <g-table-column :value="item" v-else />
                    </template>
                    <el-table-column fixed="right" align="left" label="操作"  width="160" header-align="left" label-class-name="handle-label"	>
                        <template #default="{ row }">
                            <el-link type="primary" :underline="false" class="g-m-l-12 op-link" @click="handleComponent('review', row)" :disabled="row.defaultKey">预览</el-link>
                            <el-link type="primary" :underline="false" class="g-m-l-12 op-link" @click="handleComponent('del', row)" :disabled="row.defaultKey">删除</el-link>
                        </template>
                    </el-table-column>
                </g-table>
                <div class="pager-wrap">
                   <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
                    :total="pageData.tableData.total" @getList="getList"> </pager>
                </div>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, onBeforeUnmount } from "vue"
import { templateClassTypeTree, templatePageQuery, templateDetail,templateDelete } from "./service/api"
import pageData from "./service/pageService"
import { ElForm, ElMessage, ElLoading, ElMessageBox } from 'element-plus'
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { deepCopy, copyText, formatNumberSeparator } from "@/utils/index"
import { useRoute, useRouter } from 'vue-router'
// import { templateDetail } from "../service/api";
import dayjs from "dayjs";
import modal from "@/utils/modal"
export default defineComponent({
    components: {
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
            // console.log('===分类数据==res', res)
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
          pageData.tableData.list = []
          templatePageQuery(pageData.query).then((res?:any) => {
            // console.log('===templatePageQuery===', res)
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
        const previewTemplate = async (row) => {
            const data = await getTemplateDetail(row.templateId)
            modal({
                title: row.templateName,
                data: data,
                component: () => import('@/components/gRichTextView/index.vue'),
            })
        }
        const getTemplateDetail = async (id) => {
            return await templateDetail(id).then((res: any) => {
              console.log('res',res);
                if (res.code === 200) {
                    return res?.data?.templateContent
                }

                return ''
            })
        }
        const handleOperate = async (type, row) => {
          console.log('handleOperate---type, row', type, row);
          // console.log(route, router)
          if (type == 'detail') {
            // loading = ElLoading.service({
            //   lock: true,
            //   text: '信息读取中，请耐心等待...',
            //   background: 'rgba(0, 0, 0, 0.5)',
            // })
            const res = await templateDetail(row.templateId)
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
        const handleComponent = (type, row) => {
            if (type == 'del') {
                ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
                 // row.id
                    templateDelete(row.templateId).then((res) => {
                        if (res.code === 200) {
                            getList()
                            ElMessageSuccess()
                        } else {
                            ElMessage({
                                type: "error",
                                message: res.msg,
                            });
                        }
                    })
                })
                .catch(() => {
                    ElMessageCancel()
                });
            }else if(type == 'upload') {
              modal({
                title: '新增',
                // data: {
                //     parentId: state.page.navs[state.page.navs.length - 1].value,
                // },
                getList: getList,
                component: () => import('./component/add.vue'),
            })
            }else if(type == 'review') {
              // previewTemplate(row)
  
             modal({
                title: '预览',
                templateId:row.templateId,
                component: () => import('./component/review.vue'),
            })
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
            handleComponent,
            getTemplateDetail,
            previewTemplate
        }
    }
})
</script>
<style lang="scss" scoped>
:deep(.page-brand) {
  height: 160px;
  border-radius: 12px;
  border: none;
  padding: 40px 48px 10px;
  background-image: url('~@/assets/images/template.jpg') !important;
  background-size: cover;
  background-position: right center;
  .tit {
    font-size: 26px;
    font-weight: 600;
    color: #13296D;
  }
  .desc {
    color: #686680;
  }
}
:deep(.page-top-title) {
  .title-cont {
    font-size: 18px;
    line-height: 18px;
    font-weight: 600;
    color: #161630;

    &::after {
      width: 5px;
      background: #0256FF;
    }
  }
}
:deep(.el-table) {
  .el-table__header-wrapper th.el-table__cell {
    background: #F3F3F5;
    color: #161630;
    font-size: 15px;
    font-weight: 600;
  }

  .el-table__body-wrapper td.el-table__cell {
    color: #535456;
    font-size: 15px;
  }

  .el-table__body tr:hover > td.el-table__cell {
    background: #E9F1FC;
  }
}
.op-link {
  font-size: 15px;
  color: #0256FF;
}
.box {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 20px 20px 20px 17px;
    overflow: hidden;
    box-sizing: border-box;
    font-size: 15px;
}
.content {
    margin-top: 16px;
    margin-bottom: 16px;
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    box-sizing: border-box;
}
.header {
    flex: 1;
    min-height: 0;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    padding: 20px;
    border-radius: 8px;
    background: #FFF;
}
// 表格占满剩余高度（el-table 自身滚动），分页器固定垫底，避免视口不足时表格尾部/分页被裁
.table {
    flex: 1;
    min-height: 0;
}
.pager-wrap {
    display: flex;
    justify-content: center;
    padding-top: 20px;
    flex-shrink: 0;
}
.search-tab-box {
  .box-item {
    display: flex;
    color: #535456;
    line-height: 22px;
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
    flex: 1;
    overflow: hidden;
}
.list-item {
    margin-bottom: 20px;
    padding: 20px 30px 0;
    box-sizing: border-box;
    background: linear-gradient( 180deg, rgba(225,230,240,0.84) 0%, rgba(242,244,247,0.69) 97%);
    box-shadow: 0px 4px 16px 0px rgba(210,214,228,0.3);
    border: 1px solid #FFFFFF;
    border-radius: 8px 8px 8px 8px;
    .item-pic {
      text-align: center;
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
/* ===== 信鸽智投 · 商务素材 ===== */
:deep(.page-brand) {
  height: 168px;
  border-radius: 18px;
  border: 1px solid #D8EEE7;
  background-image:
    radial-gradient(520px 240px at 10% 0%, rgba(75, 227, 191, .2), transparent 70%),
    radial-gradient(420px 220px at 100% 100%, rgba(255, 197, 61, .16), transparent 70%),
    url('@/assets/img/brand/banner-pigeon.svg'),
    linear-gradient(120deg, #FFFFFF 0%, #F3FFFB 55%, #FFF9EE 100%) !important;
  background-size: auto, auto, auto 100%, cover !important;
  background-position: center, center, right -30px center, center !important;
  background-repeat: no-repeat !important;
  box-shadow: 0 24px 44px -38px rgba(7, 86, 66, .45);
  .tit { color: #0B2A24; font-size: 26px; letter-spacing: .02em; }
  .desc { color: #5A7B73; }
}
:deep(.page-top-title) .title-cont {
  color: #0B2A24;
  &::after {
    border-radius: 3px;
    background: linear-gradient(180deg, #00795C, #00A97F 55%, #C9A227);
  }
}
.header {
  background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
  border: 1px solid #D8EEE7;
  border-radius: 18px;
  box-shadow: 0 24px 44px -40px rgba(7, 86, 66, .45);
}
.search-tab-box .box-item {
  color: #5A7B73;
  .tab-name { color: #5A7B73; }
  .tab-item {
    &.on {
      color: #00795C;
      &::after { background: linear-gradient(90deg, #00795C, #00A97F 55%, #C9A227); }
    }
    &:hover { color: #00795C; }
  }
}
.list-item {
  background: linear-gradient(180deg, #F2FDF9 0%, #FFFFFF 100%);
  border: 1px solid #E9F7F2;
  border-radius: 18px;
  box-shadow: 0 18px 34px -34px rgba(7, 86, 66, .4);
  &:hover {
    background: linear-gradient(180deg, #E8FBF4 0%, #FFFFFF 100%);
    border-color: #00A97F;
    box-shadow: 0 22px 38px -30px rgba(0, 121, 92, .45);
    .item-title { color: #00795C; }
  }
}
:deep(.el-table) {
  .el-table__header-wrapper th.el-table__cell {
    background: #F2FDF9;
    color: #0B2A24;
  }
  .el-table__body-wrapper td.el-table__cell { color: #43635B; }
  .el-table__body tr:hover > td.el-table__cell { background: #ECFDF7; }
}
.op-link { color: #00795C; }

.header .upload-btn {
  margin-right: 12px;
}

.title-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.header .upload-btn {
  margin-right: 0;
}
</style>
