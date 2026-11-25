<template>
  <el-table :data="formData">
    <el-table-column 
      v-for="(item, index) in pageData.columns" 
      :key="index"
      :prop="item.prop" 
      :label="item.label"
      :width="item.width"
    >
      <template #default="scope">
        <component 
          :is="item.type" 
          v-model="scope.row[item.prop]"
          v-bind="item.attrs || {}"
        >
          <template v-if="item.type === 'el-select'">
            <el-option v-for="opt in item.options || []" :key="opt.value" :label="opt.label" :value="opt.value"/>
          </template>
          <template v-else-if="item.type === 'el-text'">
            {{ scope.row[item.prop] }}
          </template>
        </component>
      </template>
    </el-table-column>
    
  </el-table>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, ref, onMounted, computed, watch } from "vue";
import pageData from '../service/paraPageService'
import { deepCopy } from '@/utils';

export default defineComponent({
  name: "",
  props: {
    data: {
      type: Array,
    }
  },
  components: {
  },
  setup(prop, { emit }) {
    const state = reactive<any>({
      formData: [],
    })

    watch(() => state.formData, () => {
      emit('update:data', state.formData)
    }, { deep: true })

    watch(() => prop.data, () => {
      const diff = JSON.stringify(prop.data) !== JSON.stringify(state.formData);
      if (diff) {
        state.formData = prop.data;
      }
    }, {deep: true})

    const initData = () => {
      state.formData = deepCopy(prop.data)
    }
    onMounted(() => {
      initData()
    })
    return {
      ...toRefs(state),
      pageData,
    };
  },
});
</script>
<style lang="scss" scoped>
</style>
