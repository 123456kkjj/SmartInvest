<template>
  <div
    class="echarts-wrapper"
    :style="{ width: width, height: height }"
    :class="{ overflow: defaultOverflow }"
  >
    <div
      v-show="!nodata"
      ref="chartDom"
      style="width: 100%; height: 100%"
    ></div>
    <div class="nodata fx-c" :class="{ smallCard: smallCard }" v-show="nodata">
      <div class="nodata-img"></div>
      <div class="text">暂无数据</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import {
  onMounted,
  ref,
  watch,
  computed,
  defineProps,
  withDefaults,
  defineEmits,
  onBeforeUnmount
} from "vue";
import type { ECOption } from "@/components/echarts/utils/echarts";
import echarts from "@/components/echarts/utils/echarts";

interface Props {
  width?: string;
  height?: string;
  options: any;
  chartType?: string;
  // 默认 overflow: hidden;
  defaultOverflow?: boolean;
  // 默认轮播的时间为3秒
  defaultTimer?: number;
  smallCard?: boolean;
}

const props = withDefaults(defineProps<Props>(), {
  width: "638px",
  height: "100%",
  options: () => ({}),
  defaultOverflow: true,
  defaultTimer: 3,
  smallCard: false, //是否是小卡片
});

const emit = defineEmits(["afterRender"]);

const nodata = ref(false);
let myEcharts: echarts.ECharts;
const chartDom = ref<HTMLDivElement>();
let _resizeHandler = ref();
let timer: number = null as unknown as number;
let autoIndex = 0;
let zoomStartValue = 0;
// 一屏展示的数目，9为一屏展示10个，每次获取每一屏展示的个数
let zoomEndValue = 0;
// xAxis的总的长度，比如说有12条柱子，就设置为12
let xAxisLength = 0;

let normalRichStyle: any = {};

const addResize = () =>
  (_resizeHandler.value = window.addEventListener("resize", handlerResize));
const removeResize = () => {
  if (_resizeHandler.value)
  window.removeEventListener("resize", _resizeHandler.value);
};
const handlerResize = () => {
  myEcharts.resize();
};

const parseNumber = (value: string): number => {
  const parsedValue = parseFloat(value);
  return isNaN(parsedValue) ? 0 : parsedValue;
};

watch(
  () => props.options,
  (newValue: ECOption) => {
    if (
      !Object.keys(newValue).length ||
      (newValue.series instanceof Array && newValue.series.length < 1)
    ) {
      nodata.value = true;
    } else {
      nodata.value = false;
    }
    myEcharts.clear();
    myEcharts.setOption(newValue, true);
    if (props?.chartType === "pieChart") {
      addEvent();
    }
    const height: number = parseNumber(props.height!) * 100;
    const width: number = parseNumber(props.width!) * 100;
    myEcharts.resize({ width: width, height: height });
  },
  { deep: true }
);

const initChart = (): void => {
  myEcharts = echarts.init(chartDom.value as HTMLDivElement);
  myEcharts?.setOption(props.options, true);
  // 渲染完成抛出事件，可以供外部使用
  emit("afterRender", myEcharts);
};

// 初始化事件
const initEvent = () => {
  myEcharts.on("click", () => {
    timer && clearInterval(timer);
  });

/*   myEcharts.on("globalout", () => {
    startRotation();
  }); */
};

const addEvent = () => {
  // 监听图例点击事件
  myEcharts.on("legendselectchanged", function (event: any) {
    let selectedindex: number[] = [];
    normalRichStyle = JSON.parse(
      JSON.stringify(props.options.legend?.textStyle?.rich || "")
    );
    Object.values(event.selected).forEach((value, index) => {
      if (value === false) {
        selectedindex.push(index);
        normalRichStyle["iconStyle" + index]["color"] = "gray";
        normalRichStyle["style" + index]["color"] = "gray";
        normalRichStyle["upIconFont" + index]["color"] = "gray";
        normalRichStyle["downIconFont" + index]["color"] = "gray";
        normalRichStyle["upIcon" + index]["color"] = "gray";
        normalRichStyle["downIcon" + index]["color"] = "gray";
      }
    });
    myEcharts.setOption({
      legend: {
        textStyle: {
          rich: {
            ...normalRichStyle,
          },
        },
      },
    });
  });
};

onMounted(() => {
  nodata.value = Object.keys(props.options).length ? false : true;
  initChart();

  addResize();

  if (props?.chartType === "pieChart") return;

  initEvent();
});

const presetZoomEndValue = computed(() => {
  const length = xAxisLength - 1;
  if (length > zoomEndValue) {
    return zoomEndValue;
  } else {
    return length - 1 < 0 ? 0 : length - 1;
  }
});

const startRotation = () => {
  timer && clearInterval(timer);
  const dZoom = myEcharts?.getOption().dataZoom as any;
  const xAxisData = myEcharts?.getOption().xAxis as any;
  // 固定每一屏示的个数
  const perPageEndValue = dZoom[0]?.endValue || 0;
  const needScroll = dZoom[0]?.show || false;
  zoomEndValue = dZoom[0]?.endValue || 0;
  // X轴的总数量
  xAxisLength = xAxisData?.[0]?.data?.length || 0;
  timer = setInterval(() => {
    if (needScroll) {
      const maxIndex = xAxisLength - 1;
      if (presetZoomEndValue.value < maxIndex) {
        if (autoIndex > zoomEndValue) {
          zoomStartValue = autoIndex;
          zoomEndValue =
            zoomStartValue + perPageEndValue < maxIndex
              ? zoomStartValue + perPageEndValue
              : maxIndex;
        } else if (autoIndex === 0) {
          zoomStartValue = 0;
          zoomEndValue = presetZoomEndValue.value;
        }
        myEcharts.dispatchAction({
          type: "dataZoom",
          startValue: zoomStartValue,
          endValue: zoomEndValue,
        });
      }
    }

    myEcharts.dispatchAction({
      type: "showTip",
      seriesIndex: 0,
      dataIndex: autoIndex,
    });

    if (autoIndex < xAxisLength - 1) {
      autoIndex++;
    } else {
      autoIndex = 0;
    }
  }, 1000 * props.defaultTimer);
};

onBeforeUnmount(() => {
  timer && clearInterval(timer);
  removeResize();
  myEcharts && myEcharts.dispose();
});
</script>

<style lang="scss" scoped>
.echarts-wrapper {
  width: 100%;
  height: 100%;
}
/* :deep(.tooltipsArea) {
  width: 638px;
  display: flex;
  flex-wrap: wrap;
  font-size: 24px;
}
:deep(.tooltipsItem) {
  width: 33.3%;
  margin-bottom: 10px;
}
:deep(.tooltipsCenterItem) {
  width: 50%;
  margin-bottom: 10px;
}
:deep(.tooltipsLine-top) {
  display: flex;
  align-items: center;
} */
:deep(.number-font) {
  color: #356cf4;
  padding-left: 22px;
  font-size: 28px;
}
.nodata {
  width: 100%;
  height: 100%;
  background: rgba(48, 104, 243, 0.05);
  border-radius: 8px;
  justify-content: center;
  align-items: center;
  .nodata-img {
    width: 297px;
    height: 258px;
    background-image: url("@/assets/images/echarts/nodata-big.png");
    background-size: 100% 100%;
  }
  .text {
    padding-top: 36px;
    font-size: 32px;
    font-weight: 400;
    color: #666666;
    line-height: 50px;
  }
  &.smallCard {
    .nodata-img {
      width: 110px;
      height: 110px;
      background-image: url("@/assets/images/echarts/nodata.png");
    }
    .text {
      padding-top: 6px;
      font-size: 24px;
    }
  }
}
.overflow {
  overflow: hidden;
}
</style>
