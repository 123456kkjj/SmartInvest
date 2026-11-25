<template>
  <BaseChart :options="barOption" height="250px" width="100%" />
  <!-- <BaseChart
    :options="barOption"
    :height="`${height}px`"
    :width="`${width}px`"
  /> -->
</template>

<script setup lang="ts">
import { BarChart } from "@/components/echarts/options/barChart";
import { ref, watch, defineProps, withDefaults } from "vue";

interface Props {
  width?: string;
  height?: string;
  type: string;
  chartData: any;
}

const props = withDefaults(defineProps<Props>(), {
  width: "100%",
  height: "380px",
  type: "bar",
  chartData: () => {
    return {};
  },
});

const barOption = ref({});

watch(
  () => props.chartData,
  (val) => {
    if (props.type === "bar") {
      // 单条柱状图
      barOption.value = BarChart({
        data: [val.data.y.map((item) => item[0])],
        xAxis: val.data.x,
        legend: val.legend,
      });
    } else if (props.type === "line") {
      // 一条柱状图和一条线
      barOption.value = BarChart({
        data: [val.data.y.map((item) => item[0])],
        xAxis: val.data.x,
        yAxis: [val.data.y.map((item) => item[1])],
        legend: val.legend,
      });
    }
  },
  {
    immediate: true,
  }
);
</script>

<style lang="scss" scoped></style>
