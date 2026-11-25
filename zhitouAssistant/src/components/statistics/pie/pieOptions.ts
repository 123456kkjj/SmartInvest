/* eslint-disable @typescript-eslint/ban-ts-comment */
/*
饼图
*/
import * as echarts from 'echarts'
const option = {
  title: {
    textStyle: {
        color: '#666',
        fontWeight: '400',
        fontSize: 14,
    },
  },
  tooltip: {
    trigger: 'item',
    formatter: "{a} <br/>{b}: {c} ({d}%)",
  },
  legend: {
    left: '20px',
    top: '10px',
    data:[],
  },
  series: [
    {
      name: '',
      type: 'pie',
      radius: ['50%', '30%'],
      center: ['50%', '60%'],
      data: [],
      itemStyle: {
        normal: {
          color: function (params) {
            const colorList = [
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
              {
                c1: '#A2CAFF',
                c2: '#6395FB'
              },
              {
                c1: '#ACE192',  //实践
                c2: '#6DBE45'
              },
              {
                c1: '#FFC76E',//操作
                c2: '#FFA74E'
              },
              {
                c1: '#AA88F8',//操作
                c2: '#ACB1FF'
              },  
            ]
            return new echarts.graphic.LinearGradient(1, 0, 0, 0, [{ //颜色渐变函数 前四个参数分别表示四个位置依次为左、下、右、上

              offset: 0,
              color: colorList[params.dataIndex].c1
            }, {
              offset: 1,
              color: colorList[params.dataIndex].c2
            }])
          },
            label:{
              show:true,
              textStyle:{color:'#3c4858',fontSize:"12"},
              formatter:function(val){   //让series 中的文字进行换行
                  return val.name.split("-").join("\n");}
          },//饼图图形上的文本标签，可用于说明图形的一些数据信息，比如值，名称等。可以与itemStyle属性同级，具体看文档
          labelLine:{
              show:true,
              length:70,
              lineStyle:{color:'#3c4858'}
          },//线条颜色
          emphasis: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)',//鼠标放在区域边框颜色
            textColor:'#000'
        }//鼠标放在各个区域的样式
        }
      }
    }
  ]
};
export default option