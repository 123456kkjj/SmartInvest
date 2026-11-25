/* eslint-disable @typescript-eslint/ban-ts-comment */
/*
面积折线图
*/
const stackedAreaLineOptions =  {
  title: {
    textStyle: {
      color: '#666',
      fontWeight: '400',
      fontSize: 14,
    },
  },
  legend: {
    data: [],
    left: 0,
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
  // tooltip: {
  //   confine: true,
  // },

  grid: {
    top: '10%',
    left: '0%',
    right: '4%',
    bottom: '0%',
    containLabel: true,
  },
  xAxis: [
    {
      type: 'category',
      axisLabel:{
        interval:0,
        rotate:45,//倾斜度 -90 ⾄ 90 默认为0
         //@ts-ignore  
        textStyle:{
          color:"rgba(0, 0, 0, 0.45)",
          fontSize:'12',
        }
      },
      data: [],
      axisPointer: {
        type: 'shadow'
      }
    }
  ],
  yAxis: {
    type: 'value',
    show: true,
    axisLine: {
      show: false,
    },
  },
  series: [
    {
      //name: '22',
      data: [],
      showAllSymbol: true,
      type: 'line',
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 1,
          x2: 0,
          y2: 0,
          colorStops: [{
            offset: 0, color: '#E5EFFE', // 0% 处的颜色
          }, {
            offset: 1, color: '#E5EFFE', // 100% 处的颜色
          }],
          global: false, // 缺省为 false
        },
      },
      lineStyle: {
        color: '#0068FB',
        width: 2,
      },
      itemStyle: { // 线段转折点的样式
        color: '#0068FB',
      },
      symbol: 'emptyCircle',
      symbolSize: 3,
    },
  ],
};
export default stackedAreaLineOptions