<template>
  <page>
    <list>
      <template #list-search>
        <searcher :columns="pageData.searchForm" v-model:form="pageData.query" @getList="getList('search')" />
      </template>
      <template #list-action>
        <el-button type="primary" @click="handleComponent('add', { useType: 1, isDefault: false })">新建</el-button>
      </template>
      <g-table ref="table" :data="pageData.tableData.list" :loading="pageData.tableData.loading">
        <el-table-column label="序号" type="index" align="center" header-align="center" width="60" />
        <g-table-column v-for="(item, index) in pageData.tableData.TableHead" :key="index" :value="item" />
        <el-table-column fixed="right" align="left" label="操作" width="160" header-align="left"
          label-class-name="handle-label">
          <template #default="{ row }">
            <el-link type="primary" :underline="false" @click="handleComponent('edit', row)">编辑</el-link>
            <el-link type="primary" class="g-m-l-6" :underline="false" @click="handleComponent('recommend', row)">推荐问题</el-link>
            <el-link type="primary" class="g-m-l-6" :underline="false" @click="handleComponent('del', row)" :disabled="row.isDefault">删除</el-link>
          </template>
        </el-table-column>

      </g-table>
      <template #list-footer>
        <pager v-model:current-page="pageData.query.pageNo" v-model:page-size="pageData.query.pageSize"
          :total="pageData.tableData.total" @getList="getList"> </pager>
      </template>
    </list>
  </page>
</template>
<script lang="ts">
import { reactive, ref, toRefs, onMounted, onBeforeMount } from 'vue'
import pageData from "./service/pageService"
import editPageData from "./service/editPageService"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel, deepCopy } from "@/utils/index"
import modal from "@/utils/modal"
import { wdConfigPageQuery, configDelete } from './service/api'
import store from '@/store'
export default {
  setup(prop, { emit }) {
    const getList = (type?: any, row?: any) => {
      pageData.tableData.loading = true
      wdConfigPageQuery(pageData.query).then((res?: any) => {
        pageData.tableData.list = res.records
        pageData.tableData.total = res.total
      }).finally(() => {
        pageData.tableData.loading = false
      })
    }
    const handleComponent = (type, row) => {
      if (type == 'del') {
        ElMessageBox.confirm("确定删除此数据吗?", "提示").then(() => {
          configDelete(row.id).then((res:any) => {
            getList()
            ElMessageSuccess()
          })
        })
      } else if (type === 'recommend') {
        const data = deepCopy(row)

        modal({
          title: '推荐问题',
          data: data,
          getList: getList,
          component: () => import('./component/recommend.vue'),
        })
      } else if (type === 'edit') {
        const data = deepCopy(row)
        
        modal({
          title: '应用编辑',
          data: data,
          getList: getList,
          component: () => import('./component/edit.vue'),
        })
      } else if (type === 'add') {
        modal({
          title: '应用新增',
          data: {},
          getList: getList,
          component: () => import('./component/edit.vue'),
        })
      }
    }
    onBeforeMount(() => {
      store.dispatch('dict/getDict', ['wangdao_recommend_type'])
    })
    onMounted(() => {
      getList()
    })
    return {
      pageData,
      getList,
      handleComponent,
      close,
    }
  }
}
</script>
<style scoped lang="scss"></style>