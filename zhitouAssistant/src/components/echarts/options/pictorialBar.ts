/**
 * @Author: liaochaokang
 * @Date: 2024-03-28
 * @LastEditDate: 2024-04-01
 * 入参格式一
 * @param { Object } data 方法接收参数
 * @param { Object } data.dataList 必传。接口返回数据组
 * @param { Object } data.dataKey 必传。接口返回数据对应key名
 * @param { String } data.dataKey.legend 必传。接口返回数据图例字段对应key名
 * @param { String } data.dataKey.xAxis 必传。接口返回数据x轴数据对应key名
 * @param { String } data.dataKey.value 必传。接口返回数据y轴数据（数量）对应key名
 * @param { String[] } data.colorList 非必传。颜色数组，如果不传使用默认颜色是素组，蓝/绿/橙/黄/紫
 * @param { String } data.unit 非必传。通用主单位
 * @param { Object } data.yAxisIndexList 非必传。定义图例类型格式
 * 可传数组或对象格式，对象格式用key匹配数据，可以无序或少传
 * 数组格式必须顺序数量一一全匹配
 * @param { String } data.yAxisIndexList[key] 非必传。对应legend需要定义的图例组数据
 * @param { Number } data.yAxisIndexList[key].yAxisIndex 非必传。使用y轴数据轴，0代表左边，1代表右边
 * @param { String } data.yAxisIndexList[key].type 非必传。数据显示类型
 * ！！！（现只兼容line、bar（单个）、pictorialBar，注意！！只能存在一个pictorialBar）！！！
 * @param { String } data.yAxisIndexList[key].width 非必传。柱子宽度，type为bar和pictorialBar时生效
 * @param { Boolean } data.yAxisIndexList[key].multiply100  非必传。数据是否需要乘以100
 * @param { String } data.yAxisIndexList[key].unit  非必传。当前图例数据组的单位，使用后覆盖通用主单位
 * @param { Boolean } data.yAxisIndexList[key].lineShadow  非必传。是否显示线图阴影
 * @param { Boolean } data.yAxisIndexList[key].stack  非必传。图形是否需要堆叠。
 * @param { Number } data.xAxisSlice  非必传。切割x轴的个数换行
 * @param { Number } data.legendLineNum  非必传。legen显示的行的数量，用于计算图形离顶部距离。不传默认legend除以3
 * @param { Boolean } data.showTooltip  非必传。是否显示tooltip，默认为true
 * @param { String } data.style  非必传。默认无，传cardStyle切换卡片小样式
 * @param { Number } data.height  非必传。默认无，不是使用默认chart高度传进height，动态计算tooltip，单位rem
 * @param { Number } data.scrollLength  非必传。默认无，同外层滚动个数控制
 *
 *
 * 示例
 * {
 *  dataList: [{gongsi: '公司1', diqu: '天河', shuzhi: 100},{gongsi: '公司2', diqu: '海珠', shuzhi: 100}],
 *  dataKey: {
 *    legend: 'gongsi',
 *    xAxis: 'diqu',
 *    value: 'shuzhi'
 *  },
 *  colorList: ['rgba(114, 95, 215, 1)', 'rgba(255, 221, 112, 1)'],
 *  unit: '单位',
 *  yAxisIndexList: {
 *   '公司2': { yAxisIndex: 0, type: 'pictorialBar', width: 50 },
 *    '公司1': { yAxisIndex: 1, type: 'line', multiply100: true, unit: '单位2' },
 *  },
 *  lineShadow: true
 * }
 *
 * 入参格式二
 * @param { Object } data 方法接收参数
 * @param { String[] } data.legend 必传。图例数据组
 * @param { String[] } data.xAxis 必传。x轴数据组
 * @param { Object[] } data.yAxisDataList 必传。y轴数据组
 * @param { String } data.yAxis.name 必传。y轴数据组对应图例legend组key
 * @param { Number[] | String[] } data.yAxis.value 必传。当前图例legend组数据集合
 * ！！！（注意！！需要自己补0，长度必须与xAxis一致）！！！
 * 示例
 * {
 *   legend: ['公司1', '公司2'],
 *   xAxis: ['海珠', '番禺', '天河', '天河2'],
 *   yAxisDataList: [
 *     [100, 200, 200, 0],
 *     [300, 400, 500, 600],
 *   ],
 *    yAxisIndexList: [
 *      { yAxisIndex: 0, type: 'pictorialBar', width: 50 },
 *      { yAxisIndex: 1, type: 'line', multiply100: true, unit: '单位2' },
 *   ]
 * }
 *
 * 入参格式三 当前格式仅针对接口格式处理
 * @param { Object } data 方法接收参数
 * @param { Object } data.dataList 必传。接口返回数据组
 * @param { String[] } data.legend 必传。图例数据组
 * @param { Boolean } data.InterfaceFormat 非必传。声明当前格式为特殊接口返回数据组
 * @param { Object } data.yAxisIndexList 非必传。定义图例类型格式，里面属性同上
 * @param { Object } data.dataKey 必传。接口返回数据对应key名，数组对应key名排序必须与legend排序对应。
 * @param { String } data.dataKey.xAxis 必传。接口返回数据x轴数据对应key名
 * @param { String[] } data.dataKey.value 必传。接口返回数据y轴数据（数量）对应key名
 * 示例
 * {
 *    dataList: dataList, // 接口返回数据组
 *    dataKey: {
 *      value: ['total', 'growRate', 'targetGrow'],
 *       xAxis: 'dateInterval'
 *     },
 *    InterfaceFormat: true,
 *    legend: ['公司1', '公司2', '公司2'],
 *    yAxisIndexList: [
 *      { yAxisIndex: 0, type: 'pictorialBar', width: 50 },
 *      { yAxisIndex: 1, type: 'line', multiply100: true, unit: '单位2' },
 *   ]
 * }
 */
import echarts from "@/components/echarts/utils/echarts";
import { formatNumber } from "@/components/echarts/utils/index";

const handlePictorialBarOption = (data: any) => {
  data.negative = false; // 负数
  if (!data.colorList) {
    data.colorList = [
      "rgba(48, 104, 243, 1)",
      "rgba(29, 216, 124, 1)",
      "rgba(241, 138, 50, 1)",
      "rgba(255, 221, 112, 1)",
      "rgba(114, 95, 215, 1)",
    ];
  }
  if (data.showTooltip == undefined) {
    data.showTooltip = true;
  }
  if (!data.yAxisIndexList) {
    data.yAxisIndexList = {};
  }
  if (data.InterfaceFormat) {
    data.xAxis = [];
    data.yAxis = [];
    data?.dataKey?.value?.forEach((valueListItem: string) => {
      data.dataKey[valueListItem] = [];
    });
    data?.dataList?.forEach((item: any) => {
      data.xAxis.push(item[data.dataKey.xAxis]);
      data.dataKey.value.forEach((valueListItem: string) => {
        if (!data.dataKey[valueListItem]) {
          data.dataKey[valueListItem] = [];
        }
        if (Number(item[valueListItem]) < 0) {
          data.negative = true;
        }
        data.dataKey[valueListItem].push(item[valueListItem] || 0);
      });
    });
    data.dataKey.value.forEach((item: any, index: number) => {
      data.yAxis.push({
        name: data.legend[index],
        value: data.dataKey[item],
      });
    });
  } else {
    if (!data.legend) {
      data.legend = [];
      data.xAxis = [];
      data.yAxis = [];
      data.dataList.forEach((item: any) => {
        if (data.legend.indexOf(item[data.dataKey.legend]) === -1) {
          data.legend.push(item[data.dataKey.legend]);
          data.yAxis.push({
            name: item[data.dataKey.legend],
            value: [],
          });
        }
        if (data.xAxis.indexOf(item[data.dataKey.xAxis]) === -1) {
          data.xAxis.push(item[data.dataKey.xAxis]);
        }
      });
      data.yAxis.forEach((item: any) => {
        item.value = Array(data.xAxis.length).fill(0);
      });
      data.dataList.forEach((item: any) => {
        data.yAxis[data.legend.indexOf(item[data.dataKey.legend])].value[
          data.xAxis.indexOf(item[data.dataKey.xAxis])
        ] = item[data.dataKey.value];
      });
    } else {
      data.yAxis = [];
      data.legend.forEach((item: any, index: number) => {
        data.yAxisDataList[index].forEach((item: number | string) => {
          if (Number(item) < 0) {
            data.negative = true;
          }
        });
        data.yAxis.push({
          name: item,
          value: data.yAxisDataList[index],
        });
      });
    }
  }

  const series: any = [];
  if (data.yAxisIndexList instanceof Array) {
    data.yAxis.forEach((item: any, index: number) => {
      series.push({
        data: data.yAxisIndexList[index]?.multiply100
          ? item.value.map((num: number | string) => Number(num) * 100)
          : item.value,
        yAxisIndex: data.yAxisIndexList[index]?.yAxisIndex || 0,
        name: data.legend[index],
        // symbol: "path://M0,10 L10,10 C5.5,10 5.5,5 5,0 C4.5,5 4.5,10 0,10 z",
        symbol:
          data.yAxisIndexList[index]?.type === "pictorialBar" ||
          (index === 0 && Object.keys(data.yAxisIndexList).length === 0)
            ? "path://M72,218 C85.8862424,199.12827 95.3993902,158.07398 97,111 C98.6006098,158.07398 108.113758,199.12827 122,218 L72,218 Z"
            : "none",
        type:
          data.yAxisIndexList[index]?.type ||
          (index === 0 ? "pictorialBar" : "line"),
        stack: data.yAxisIndexList[index]?.stack ? "stack" : "",
        barWidth: 
          data.yAxisIndexList[index]?.width ||
            (data.yAxisIndexList[index]?.type === "pictorialBar" ? 50 : 16)
        ,
        barGap: "50%",
        itemStyle: {
          color: data.colorList[index],
        },
        areaStyle: {
          color:
            data.lineShadow && !data.negative
              ? new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  {
                    offset: 0,
                    color: data.colorList[index].slice(0, -2) + "0.1)",
                  },
                  {
                    offset: 1,
                    color: data.colorList[index].slice(0, -2) + "0)",
                  },
                ])
              : "none",
        },
      });
    });
  } else if (data.yAxisIndexList instanceof Object) {
    data.yAxis.forEach((item: any, index: number) => {
      series.push({
        data: data.yAxisIndexList[data.legend[index]]?.multiply100
          ? item.value.map((num: number | string) => Number(num) * 100)
          : item.value,
        yAxisIndex: data.yAxisIndexList[data.legend[index]]?.yAxisIndex || 0,
        name: data.legend[index],
        // symbol: "path://M0,10 L10,10 C5.5,10 5.5,5 5,0 C4.5,5 4.5,10 0,10 z",
        symbol:
          data.yAxisIndexList[data.legend[index]]?.type === "pictorialBar" ||
          (index === 0 && Object.keys(data.yAxisIndexList).length === 0)
            ? "path://M72,218 C85.8862424,199.12827 95.3993902,158.07398 97,111 C98.6006098,158.07398 108.113758,199.12827 122,218 L72,218 Z"
            : "none",
        type:
          data.yAxisIndexList[data.legend[index]]?.type ||
          (index === 0 ? "pictorialBar" : "line"),
        stack: data.yAxisIndexList[data.legend[index]]?.stack ? "stack" : "",
        barWidth: 
          data.yAxisIndexList[data.legend[index]]?.width ||
            (data.yAxisIndexList[data.legend[index]]?.type === "pictorialBar"
              ? 50
              : 16)
        ,
        barGap: "50%",
        itemStyle: {
          color: data.colorList[index],
        },
        areaStyle: {
          color:
            data.lineShadow && !data.negative
              ? new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  {
                    offset: 0,
                    color: data.colorList[index].slice(0, -2) + "0.1)",
                  },
                  {
                    offset: 1,
                    color: data.colorList[index].slice(0, -2) + "0)",
                  },
                ])
              : "none",
        },
      });
    });
  }
  const option = {
    grid: {
      top:
        data.style === "cardStyle"
          ? 50
          : data.legendLineNum
          ? 65 + 95 * data.legendLineNum
          : 65 + 95 * Math.ceil(data.legend.length / 3),
      left: 0,
      right: 0,
      bottom: data.style === "cardStyle" ? 0 : 32,
      containLabel: true,
    },
    legend: {
      show: data.style === "cardStyle" ? true : false,
      top: -8,
      right: 0,
      icon: "circle",
      itemGap: 10,
      itemWidth: 8,
      itemHeight:8,
      textStyle: {
        fontSize: 20,
        color: "#666",
      },
    },
    title: [
      {
        show: data.subtext == undefined ? false : true,
        padding: 0,
        itemGap: 0,
        top: 0,
        left: 0,
        subtext: data.subtext || "标题",
        subtextStyle: {
          fontSize: 24,
          color: "#666666",
        },
      },
    ],
    tooltip: {
      show: data.showTooltip,
      trigger: "axis",
      alwaysShowContent: true,
      extraCssText: "box-shadow: none; padding: 0; z-index: 2;",
      axisPointer: {
        type: "line",
        lineStyle: {
          type: "solid",
          width: 64,
          color: data.colorList[0].slice(0, -2) + "0.1)",
        },
        label: {
          show: true,
          backgroundColor: data.colorList[0],
          borderWidth: 0,
          color: "#fff",
          fontSize: 22,
          margin:
            data.height && data.xAxisSlice
              ? (-data.height) * 100 +
                100 +
                Math.ceil(data.legend.length / 3) * 90 +
                (data.scrollLength ? 20 : 0)
              : data.height
              ? -data.height * 100 +
                80 +
                Math.ceil(data.legend.length / 3) * 90 +
                (data.scrollLength ? 20 : 0)
              : data.xAxisSlice
              ? -290
              : -320,
          height: 24,
          lineHeight: 30,
          padding: [0, 8, 4],
          borderRadius: 4,
        },
      },
      background: "transparent",
      position: [0, 0],
      formatter: (params: any[]) => {
        let res = "";
        params.forEach((item, index) => {
          const value = formatNumber(item.value);
          let marker = item.marker.replace(
            "width:10px;height:10px;",
            "width:0.12rem;height:0.12rem;"
          );
          const className = data.isOneLineTwoData
            ? "tooltipsCenterItem"
            : "tooltipsItem";
          marker = marker.replace("margin-right:4px;", "margin-right:0.08rem;");
          res += `<div class="tooltipsItem ${className}">
            <div class="tooltipsLine-top">
              ${marker}
              <span>${item.seriesName}</span>
            </div>
            <div class="tooltipsLine-bottom">
              <span class="number-font" style="font-size: 0.28rem;color: ${
                data.colorList[0]
              };">${value}</span>
              <span style="font-size: 0.22rem;">${
                data.yAxisIndexList instanceof Array
                  ? data.yAxisIndexList[index]?.unit || data.unit || ""
                  : data.yAxisIndexList[data.legend[index]]?.unit ||
                    data.unit ||
                    ""
              }</span>
            </div>
          </div>`;
        });
        res = '<div class="tooltipsArea">' + res + "</div>";
        return res;
      },
    },
    xAxis: [
      {
        type: "category",
        axisLabel: {
          fontSize: 22,
          color: "#666666",
          interval: 0,
          formatter: (value: string) => {
            if (data.xAxisSlice) {
              return (
                value.slice(0, data.xAxisSlice) +
                "\n" +
                value.slice(data.xAxisSlice)
              );
            }
            return value;
          },
        },
        axisTick: {
          show: false,
        },
        axisLine: {
          show: false,
        },
        splitLine: {
          show: false,
        },
        splitArea: {
          show: false,
        },
        data: data.xAxis,
      },
    ],
    yAxis: [
      {
        type: "value",
        splitNumber: 4,
        position: "left",
        splitLine: {
          lineStyle: {
            color: "rgba(222, 222, 222, .66)",
          },
        },
        axisLabel: {
          fontSize: 24,
          color: "#666666",
          formatter: "{value}",
        },
      },
      {
        type: "value",
        splitNumber: 4,
        splitLine: {
          show: false,
        },
        axisLabel: {
          fontSize: 24,
          color: "#666666",
          formatter: "{value}%",
        },
      },
    ],
    series: series,
    dataZoom: [
      {
        show: data.scrollLength || false,
        type: "slider",
        height: 6,
        bottom: 0,
        handleSize: 0,
        showDetail: false,
        showDataShadow: false,
        borderColor: "transparent",
        backgroundColor: "#EAEFFD",
        fillerColor: "#3068F3",
        brushSelect: false,
        endValue: data.scrollLength ? data.scrollLength : "none",
      },
    ],
  };
  if (
    (data.InterfaceFormat && !data.dataList?.length) ||
    (!data.InterfaceFormat && data.yAxisDataList?.length === 0)
  ) {
    return {};
  } else {
    return Object.assign({}, option);
  }
};

export { handlePictorialBarOption };
