<template>
  <div class="flow-step-title rowFlex" :class="{ 'has-sub': hasSub, vertical: direction === 'vertical' }">
    <template v-for="(item, index) in steps" :key="index">
      <div class="flow-step-item" :class="[index <= page.maxStep && 'pointer']" @click="changeStep(index)">
        <div class="rowFlex">
          <img class="g-m-r-6" v-if="index < currentIndex" src="@/assets/img/basic/success.png" alt="" />
          <span class="flow-step-number g-m-r-6" :class="[index == currentIndex && 'active']" v-else>{{ index + 1 }}</span
          >
          <span class="label" :class="[index == currentIndex && 'active']">{{ item?.label }}<small v-if="item?.sub">{{ item.sub }}</small></span>
        </div>
      </div>
      <div class="flow-step-line" v-if="index != steps.length - 1"></div>
    </template>
  </div>
</template>
<script lang="ts">
import { defineComponent, onMounted, getCurrentInstance, ref, reactive, computed, watch, toRefs } from 'vue'
import store from '@/store'
import { dictfilter, dictColorfilter } from '@/utils/index'
import moment from 'moment'
export default defineComponent({
  props: {
    steps: {
      type: Array,
      default: () => []
    },
    activeValue: {
      type: Number || String,
    },
    // horizontal（默认）| vertical（写作流程四步骤竖排）
    direction: {
      type: String,
      default: 'horizontal'
    }
  },
  setup(prop, { emit }) {
    const state = reactive({
      page: {
        maxStep: -1, // 最大的步骤下标
      }
    })
    const currentIndex = computed(() => {
      return prop.steps.findIndex((item: any) => item.value == prop.activeValue)
    })
    const hasSub = computed(() => prop.steps.some((item: any) => !!item.sub))

    watch(() => currentIndex.value, () => {
      if (state.page.maxStep < Number(currentIndex.value)) {
        state.page.maxStep = Number(currentIndex.value)
      }
    }, { immediate: true })

    const changeStep = (index) => {
      const canChange = index <= state.page.maxStep
      if (canChange) {
        const stepValue = (prop as any).steps[index].value
        emit('changeStep', stepValue)
      }
    }

    onMounted(() => {})
    return {
      ...toRefs(state),
      store,
      dictfilter,
      currentIndex,
      hasSub,
      changeStep,
    }
  }
})
</script>
<style lang="scss" scoped>
.flow-step-title {
  width: 100%;
  margin: 0 auto;
  // background: #ffffff;
  align-content: center;
  font-size: 15px;
  color: #161630;
  img {
    width: 24px;
    height: 24px;
  }
  .flow-step-line {
    margin: 0 20px;
    min-width: 20px;
    flex: 1;
    height: 1px;
    background: rgba(0, 0, 0, 0.15);
  }
  .flow-step-number {
    width: 22px;
    height: 22px;
    min-width: 22px;
    min-height: 22px;
    border-radius: 50%;
    font-size: 15px;
    text-align: center;
    line-height: 22px;
    // cursor: pointer;
    color: #FFF;
    border: 2px solid #a9abb1;
    background: #a9abb1;
    &.active {
      color: #FFFFFF;
      background: var(--primary-color);
      border: 2px solid var(--primary-color);
    }
  }
  .el-icon svg {
    height: 0.75em;
    width: 0.75em;
  }
  .active-text {
    font-weight: bold;
    color: #4d5c6f;
  }
}
.flow-step-item {
  width: max-content;
}
/* ===== 信鸽智投 · 航程步骤条 ===== */
.flow-step-title {
  color: #0B2A24;
  .flow-step-line {
    height: 1px;
    background-image: linear-gradient(90deg, #C8EFDF 0 6px, transparent 6px 12px);
    background-size: 12px 1px;
    background-color: transparent;
    position: relative;
    &::after {
      content: "";
      position: absolute;
      right: 0;
      top: -2px;
      width: 5px;
      height: 5px;
      border-top: 1px solid #A9E6D5;
      border-right: 1px solid #A9E6D5;
      transform: rotate(45deg);
    }
  }
  .flow-step-number {
    background: #FFFFFF;
    border: 1px solid #D8EEE7;
    color: #8AA9A0;
    font-size: 14px;
    box-shadow: 0 4px 10px -8px rgba(7, 86, 66, .3);
    &.active {
      background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%);
      border-color: transparent;
      color: #FFFFFF;
      box-shadow: 0 0 0 5px rgba(0, 169, 127, .14), 0 0 0 6px rgba(201, 162, 39, .18), 0 8px 18px -8px rgba(0, 121, 92, .55);
    }
  }
  .label {
    color: #8AA9A0;
    font-size: 15px;
    display: inline-flex;
    flex-direction: column;
    line-height: 1.15;
    small {
      display: block;
      margin-top: 4px;
      font-family: "Songti SC", "STSong", "Source Han Serif SC", "Noto Serif SC", "SimSun", serif;
      font-size: 10px;
      font-weight: 400;
      letter-spacing: .22em;
      color: #A0BDB4;
      line-height: 1;
    }
    &.active {
      color: #0B2A24;
      font-weight: 700;
      small {
        color: #C08A1E;
      }
    }
  }
  &.has-sub .flow-step-number.active {
    position: relative;
    &::before {
      content: "";
      position: absolute;
      left: 50%;
      top: -17px;
      width: 20px;
      height: 14px;
      transform: translateX(-50%);
      background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath d='M2.5 15.5c4.5.2 7.7-1.6 10.2-5.1l2.8-4 2.6 1.1-1.6 3.4 3.5.8-4.4 3.7c-2.6 2.2-5.7 3.3-9.2 3.3H2.5v-3.2Z' fill='%23C9A227'/%3E%3C/svg%3E") no-repeat center / contain;
      filter: drop-shadow(0 4px 6px rgba(201, 162, 39, .3));
    }
  }
}

/* vertical step nav */
.flow-step-title.vertical {
  flex-direction: column;
  align-items: flex-start;
  width: 100%;
}
.flow-step-title.vertical .flow-step-item {
  width: 100%;
  padding: 8px 12px;
  border-radius: 10px;
  box-sizing: border-box;
}
.flow-step-title.vertical .flow-step-item.pointer:hover {
  background: #F3FBF7;
}
.flow-step-title.vertical .flow-step-line {
  width: 1px;
  min-width: 1px;
  height: 20px;
  flex: none;
  margin: 0 0 0 23px;
  background-image: linear-gradient(180deg, #C8EFDF 0 6px, transparent 6px 12px);
  background-size: 1px 12px;
  background-color: transparent;
}
.flow-step-title.vertical .flow-step-line::after {
  display: none;
}
</style>
