<!--柱状图-->
<template>
      <div style="width:100%; height:100%;pointer-events: auto;position:relative" contenteditable="false">
        <div ref="myChart" style="width:100%; height:100%;pointer-events: auto;">
        </div>
        <div class="close-erchart" v-if="showClose" @click.stop="handleClose" title="删除">x</div>
    </div>
</template>
 
<script lang="ts">
import { defineComponent, watch, ref, onMounted, shallowRef, nextTick } from "vue";
import * as echarts from "echarts";
import option from './barOptions'
const unwarp = (obj) => obj && (obj.__v_raw || obj.valueOf() || obj);
export default defineComponent({
    name: "bar",
    components: {
    },
    props: {
        data: {
            type: Object as any,
            default: () => {
                return {}
            }
        },
    },
    setup(prop, { emit }) {
        const myChart = shallowRef();
        const myCharts = shallowRef();
        watch(
            () => prop.data,
            (newVal) => {
                setData()
            },
            { deep: true }

        );
        // 绘制图表
        const setData = () => {
            setTimeout(() => {
                option.series[0].data = prop.data.y
                option.series[0].name = '统计'
                option.series[0].barWidth = prop.data.barWidth
                option.xAxis.data = prop.data.x
                myCharts.value.setOption(option);
                unwarp(myCharts.value).setOption(option);
            }, 500)
        }
        onMounted(() => {
            myCharts.value = echarts.init(myChart.value!);
            setData()
            window.addEventListener('resize', () => {
                myCharts.value.resize();
            })
            nextTick(() => {
                myCharts.value.resize();
            })
        });
        return {
            myChart,
            setData
        };
    }
});
</script>
<style lang="scss" scoped>
.close-erchart{
  position: absolute;
  right: 0;
  top: 0;
  width: 20px;
  height: 20px;
  border:1px solid #666;
  border-radius: 50%;
  line-height: 12px;
  text-align: center;
  cursor: pointer;
  color: #666;
  font-size: 20px;
  z-index: 1;
}
</style>