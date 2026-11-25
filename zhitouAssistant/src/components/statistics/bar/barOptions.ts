/* eslint-disable @typescript-eslint/ban-ts-comment */
/*
柱状图
*/
import * as echarts from "echarts";
const option = {

    title: {
        textStyle: {
            color: '#666',
            fontWeight: '400',
            fontSize: 14,
        },
    },
    legend: {
        left: '10px',
        top: '5px',

    },
    tooltip: {
        trigger: 'axis',
        axisPointer: {
            type: 'cross',
            crossStyle: {
                color: '#999'
            }
        }
    },
    grid: { containLabel:true,top:'40px', left: '10px', right: '24px',bottom:'0px' },

    xAxis: {
        type: 'category',
        data: [],

        axisLabel: {
            // interval: 1,  //是否让所有标签全部显示
            // rotate: 10,  //让标签旋转一定的角度
            rotate:45,//倾斜度 -90 ⾄ 90 默认为0
            fontSize: 12,
            fontFamily: 'PingFangSC-Regular',
            // width:'20px',
            // overflow:'truncate', 
            // ellipsis:'...', 
        textStyle:{
            color:"rgba(0, 0, 0, 0.45)",
            fontSize:'12',
            
          },
        },
        axisPointer: {
            type: 'shadow'
          },
         
    },


    yAxis: {
        type: 'value',
        axisLine: {
            show: false,
          },
          splitLine:{
            show:true,
            lineStyle:{
              type:'dashed',
            }
          }
    },


    series: [

        {
            name: '',
            type: 'bar',
            barWidth: 32,
            itemStyle: {
                //@ts-ignore  
                normal: {
                    //右，下，左，上
                    color: new echarts.graphic.LinearGradient(0, 1, 0, 0, [{
                        offset: 0,
                        color: "#A2CAFF" // 0% 处的颜色
                    }, {
                        offset: 1,
                        color: "#6395FB" // 100% 处的颜色
                    }], false)
                }
            },
            tooltip: {
                //@ts-ignore  
                valueFormatter: (value?: any) => {
                    return value;
                }
            },
            data: []
        },
    ],

};
export default option 