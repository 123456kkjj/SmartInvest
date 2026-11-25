<!--折线柱状组合图-->
<template>
    <div ref="myChart" style="width:100%; height:260px;pointer-events: auto;"></div>
</template>
 
<script lang="ts">
/* eslint-disable @typescript-eslint/ban-ts-comment */
    //@ts-ignore 
import { defineComponent ,watch,ref,onMounted,shallowRef} from "vue";
import * as echarts from "echarts";
import option from './areaLineOptions'
const unwarp = (obj) => obj && (obj.__v_raw || obj.valueOf() || obj);
export default defineComponent({
    name: "areaLine",
    components: {
    },
    props:{
        data:{
            type: Object as any,
            default:() => {
                return {}
            }      
        },
    },
    setup(prop,{emit}) {
        console.log('data',prop.data);
        
        const myChart = shallowRef(); 
        const myCharts =shallowRef();
        watch(
            () => prop.data.xData,
            (newVal) => {
                setData()
            }
        );
            // 绘制图表
            const setData = () => {
            setTimeout(() => {
                

                // (option as any).series[0].itemStyle.normal.color = prop.data.color
                //@ts-ignore 
                option.series[0].data = prop.data.yData
                //@ts-ignore 
                option.xAxis[0].data = prop.data.xData   
                myCharts.value.setOption(option);
                unwarp(myCharts.value).setOption(option);
            },500)
        }
        onMounted(() => {
            myCharts.value = echarts.init(myChart.value!);
            setData()
            window.addEventListener('resize', () => {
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

</style>