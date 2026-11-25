<script setup lang="ts">
import { ComponentInternalInstance, defineEmits, defineProps, getCurrentInstance, ref } from 'vue'

const { appContext: {app: { config: { globalProperties } } } } = getCurrentInstance() as ComponentInternalInstance

interface Props {
  modelValue: string,
  disabled: boolean,
}
const props = defineProps<Props>()
const iconList = [
  { value: 'menu-aiDoc', url: require('@/assets/img/systemIcon/aiDoc.png')},
  { value: 'menu-myFile', url: require('@/assets/img/systemIcon/myFile.png')},
  { value: 'menu-article', url: require('@/assets/img/systemIcon/article.png')},
  { value: 'menu-assets', url: require('@/assets/img/systemIcon/assets.png')},
  { value: 'menu-compare', url: require('@/assets/img/systemIcon/compare.png')},
  { value: 'menu-sentence', url: require('@/assets/img/systemIcon/sentence.png')},
  { value: 'menu-template', url: require('@/assets/img/systemIcon/template.png')},
]

const emits = defineEmits(['update:modelValue'])
</script>

<template>
  <el-popover trigger="focus" :width="256">
    <template #reference>
      <el-button :icon="modelValue" :link="disabled ? true : false" :disabled="disabled" :class="modelValue?.includes('menu-') ? 'isMenu' : ''">
        <img class="show-icon" v-if="modelValue?.includes('menu-')" :src="require(`@/assets/img/systemIcon/${modelValue.split('menu-')[1]}.png`)"/>
        {{ modelValue || '请选择' }}</el-button>
    </template>
    <div class="el-icon-picker">
      <component v-for="icon in globalProperties.$icons" :key="icon"
        :class="[icon, 'icon', { 'icon-active': icon == modelValue }]"
        :is="icon"
        @click="emits('update:modelValue', icon)">
      </component>
      <div class="gap"></div>
      <img class="system-icon" :src="item.url" v-for="(item, index) in iconList" :key="index" 
        @click="emits('update:modelValue', item.value)">
    </div>
  </el-popover>
  <el-icon class="g-m-l-8 pointer" @click="emits('update:modelValue', '')" v-if="modelValue && !disabled"><CircleClose /></el-icon>
</template>

<style lang="scss" scoped>
.el-icon-picker {
  height: 256px;
  overflow-y: scroll;
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
}

.icon {
  display: inline-block;
  width: 24px;
  height: 24px;
  color: var(--el-text-color-regular);
  font-size: 20px;
  border-radius: 4px;
  cursor: pointer;
  text-align: center;
  line-height: 45px;
  margin: 5px;
}

.icon:hover {
  color: var(--el-color-primary);
}

.icon-active {
  color: var(--el-color-primary);
}
.gap{
  margin: 5px 0;
  width: 100%;
  border-top: 3px black solid;
}
.system-icon{
  cursor: pointer;
  width: 24px;
  height: 24px;
  margin: 5px;
}
.show-icon{
  height: 14px;
  width: 14px;
  margin-right: 5px;
}
</style>
