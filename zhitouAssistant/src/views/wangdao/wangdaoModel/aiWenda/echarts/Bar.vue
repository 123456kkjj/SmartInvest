<template>
  <div class="chart">
    <div class="item">
      <BaseChart :options="oneBarOption" height="250px" width="380px" />
    </div>
    <div class="item">
      <BaseChart :options="oneBaroneLineOption" height="250px" width="380px" />
    </div>
    <div class="item">
      <giBar :chartData="singleBarData" />
    </div>
    <div class="item">
      <giBar :chartData="oneLineBarData" />
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { BarChart } from "@/components/echarts/options/barChart";
import giBar from "./giBar.vue";

const singleBarData = {
  x: [
    "1月",
    "2月",
    "3月",
    "4月",
    "5月",
    "6月",
    "7月",
    "8月",
    "9月",
    "10月",
    "11月",
    "12月",
  ],
  y: [
    [
      410.35, 870.73, 1369.18, 1882.04, 1882.04, 1382.04, 1482.04, 4104.33,
      4630.24, 5207.52, 5749.78, 6317.35,
    ],
  ],
  legend: ["2023年"],
};
const oneLineBarData = {
  x: ["1月", "2月", "3月"],
  y: [
    [410.35, 100.35, 301.35],
    [6.9, 3.9, 2.3],
  ],
  legend: ["工业", "工业百分比"],
};
// 单条柱状图
const oneBarOption = ref({});
const dataObj1 = {
  data: [
    [
      410.35, 870.73, 1369.18, 1882.04, 1882.04, 1382.04, 1482.04, 4104.33,
      4630.24, 5207.52, 5749.78, 6317.35,
    ],
  ],
  legend: ["2023年"],
  xAxis: [
    "1月",
    "2月",
    "3月",
    "4月",
    "5月",
    "6月",
    "7月",
    "8月",
    "9月",
    "10月",
    "11月",
    "12月",
  ],
};
oneBarOption.value = BarChart(dataObj1);

// 一条柱状图和一条线
const oneBaroneLineOption = ref({});
const dataObj2 = {
  data: [[410.35, 100.35, 301.35]],
  legend: ["工业", "工业百分比"],
  xAxis: ["1月", "2月", "3月"],
  yAxis: [[6.9, 3.9, 2.3]],
};
oneBaroneLineOption.value = BarChart(dataObj2);
</script>

<style lang="scss" scoped>
.chart {
  width: 100%;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  .item {
    margin: 25px 0;
    border: 1px solid #ccc;
  }
}
</style>
