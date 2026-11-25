const BarChart = (dataObj: any) => {
  const length = dataObj.data.length || 0;
  if (!length) return;

  const seriesArr: any = [];
  let barColor: string[] = [];

  if (length < 3) {
    // 一条和两条柱子的颜色
    barColor = [
      "rgba(48, 104, 243, 1)",
      "rgba(29, 216, 124, 1)",
      "rgba(255, 213, 99, 1)",
    ];
  } else {
    if (dataObj.isStack) {
      // 有堆叠三条柱子的颜色
      barColor = [
        "rgba(29, 216, 124, 1)",
        "rgba(241, 138, 50, 1)",
        "rgba(48, 104, 243, 1)",
      ];
    } else {
      // 没有堆叠三条柱子的颜色
      barColor = [
        "rgba(241, 138, 50, 1)",
        "rgba(118, 98, 214, 1)",
        "rgba(255, 221, 112, 1)",
      ];
    }
  }

  dataObj.data.forEach((item: any, index: number) => {
    seriesArr.push({
      data: item,
      name: dataObj?.legend?.[index],
      type: "bar",
      stack: dataObj.isStack ? "stack" : "",
      barWidth: 8,
      yAxisIndex: 0,
      itemStyle: {
        color: dataObj.barColor?.length
          ? dataObj?.barColor?.[index]
          : barColor[index],
      },
    });
  });

  if (dataObj.yAxis?.length) {
    dataObj.yAxis.forEach((item: any, index: number) => {
      seriesArr.push({
        data: item,
        symbol: "none",
        itemStyle: {
          borderWidth: 0,
          color: dataObj?.lineColor?.[index],
        },
        name: dataObj?.legend?.[dataObj?.data?.length + index],
        type: "line",
        yAxisIndex: 1,
      });
    });
  }

  const defaultConfig = {
    tooltip: {
      trigger: "axis",
      axisPointer: {
        type: "shadow",
      },
    },
    legend: {
      data: dataObj.legend,
    },
    grid: {
      top: "20%",
      left: "3%",
      right: "3%",
      bottom: "3%",
      containLabel: true,
    },

    xAxis: [
      {
        type: "category",
        axisLabel: {
          fontSize: 12,
          interval: 0,
          formatter: (value: string) => {
            /*
            if (dataObj.xAxisSlice) {
              return (
                value.slice(0, dataObj.xAxisSlice) +
                "\n" +
                value.slice(dataObj.xAxisSlice)
              );
            }
            */
            // return value;
              return (value.slice(0, 5) + "\n" + value.slice(5))
            },
        },
        axisTick: {
          show: false,
        },
        data: dataObj.xAxis,
        axisLine: {
          show: false,
        },
        splitLine: {
          show: false,
        },
        splitArea: {
          show: false,
        },
      },
    ],
    yAxis: [
      {
        type: "value",
        position: "left",
        /*  min: 0,
        splitNumber: 5,
        max: Math.max(...dataObj?.data[0]), */
        axisLabel: {
          formatter: "{value}",
        },
      },
      dataObj?.yAxis?.length
        ? {
            type: "value",
            // min: 0,
            interval: Math.ceil(Math.max(...dataObj?.yAxis[0]) / 5),
            max: Math.ceil(Math.max(...dataObj?.yAxis[0]) / 5) * 5 || 5,
            axisLabel: {
              formatter: "{value}%",
            },
            splitLine: {
              show: false,
            },
          }
        : {},
    ],
    series: seriesArr,
  };

  return defaultConfig;
};

export { BarChart };
