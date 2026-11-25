<template>
  <!-- 复选框 -->
  <div>
    <el-checkbox v-model="checkAll" v-if="showCheckAll" :indeterminate="checkAllInde" @change="(val) => checkAllChange(val, { item: {}, options: getOptions })">全选</el-checkbox>
    <el-checkbox-group
      v-model="checkList"
      @change="val => checkboxGroupChange(val, { item: {}, options: getOptions })">
      <el-checkbox
        :label="getValue(itemSub.value)"
        v-for="(itemSub, indexSub) in getOptions"
        :key="indexSub"
        :disabled="itemSub.disabled"
        :style="itemStyle"
      >
        <div class="g-flex">
          <template v-if="showAvatar">
            <img :class="avatarClass" :src="itemSub.avatar" alt="" v-if="itemSub.avatar">
            <!-- <img :class="avatarClass" src="~@/assets/img/layout/head.png" v-else /> -->
          </template>
          <span>{{ itemSub.label }}</span>
        </div>
      </el-checkbox>
    </el-checkbox-group>
  </div>
</template>
<script lang="ts">
import { defineComponent, PropType, reactive, watch, ref, onMounted, toRefs, useSlots } from "vue";
import { ElForm, ElMessage } from "element-plus"
import store from '@/store';
import { FormItem } from './data'
import {dictfilter} from '@/utils/index'
import { computed } from "@vue/reactivity";
export default defineComponent({
    name: '',
    props: {
      disabled: {
        type: Boolean,
        default: false
      },
      valueIsInt: {
        type: Boolean,
        default: false
      },
      showCheckAll: {
        type: Boolean,
        default: true
      },
      dict: {
        type: String,
        default: '',
      },
      showAvatar: {
        type: Boolean,
        default: false,
      },
      avatarClass: {
        type: String,
        default: ''
      },
      options: {
        type: Array,
      },
      data: {
        type: Array,
        default: () => []
      },
      itemStyle: {
        type: String,
        default: ''
      },
    },
    setup(prop, { emit }) {
       
        const state = reactive({
          checkAllInde: false,
          checkAll: false,
          checkList: [],
        })

        watch(() => state.checkList, (val) => {
          const diff = JSON.stringify(prop.data) !== JSON.stringify(val)
          if (diff) {
            emit('update:data', val)
          }
          updateCheckAllStatus()
        }, {deep: true})
        watch(() => prop.data, (val) => {
          const diff = JSON.stringify(state.checkList) !== JSON.stringify(val)
          if (diff) {
            state.checkList = JSON.parse(JSON.stringify(prop.data))
          }
        }, {deep: true})

        const dicStore = computed<any>(() => {
            return store.state.dict
        })
        const getOptions = computed(() => {
          return prop.options || dicStore.value?.[prop.dict]
        })
        // 更新全选状态
        const updateCheckAllStatus = () => {
          const checkedCount = state.checkList?.length
          const optionCount = getOptions.value?.length
          state.checkAll = checkedCount === optionCount
          state.checkAllInde = checkedCount > 0 && checkedCount < optionCount
        }
        const getValue = (val) => {
          if (prop.valueIsInt) {
            return parseInt(val)
          }
          return val
        }

        const checkAllChange = (val, { item, options }) => {
          const allValue = options.map(item => item.value)
          state.checkList = val ? allValue : []
          state.checkAllInde = val.length > 0 && val.length < options.length
        }
        const checkboxGroupChange = (val, { item, options }) => {
          console.log(val, item, options)
          const checkedCount = val.length
          state.checkAll = checkedCount === options.length
          state.checkAllInde = checkedCount > 0 && checkedCount < options.length
        }

        onMounted(() => {
          state.checkList = JSON.parse(JSON.stringify(prop.data))
        })
      
        return {
            dictfilter,
            checkAllChange,
            checkboxGroupChange,
            ...toRefs(state),
            dicStore,
            getValue,
            getOptions,
        };
    },
})
</script>
<style lang="scss" scoped >
</style>