import { formatNumber, hexToRgba } from "@/components/echarts/utils/index";

const LineChart = (data: any) => {
  const serData: any = [];
  data.lineData.forEach((item: any) => {
    const areaStyle = {
      color: {
        type: "linear",
        x: 0,
        y: 0,
        x2: 0,
        y2: 1,
        colorStops: [
          {
            offset: 0,
            color: hexToRgba(item.color, 0.2),
          },
          {
            offset: 1,
            color: hexToRgba(item.color, 0),
          },
        ],
        globalCoord: false, // 缺省为 false
      },
    };
    serData.push({
      name: item.name,
      type: "line",
      symbol: "none",
      lineStyle: {
        color: item.color,
      },
      areaStyle: data.lineData.length < 3 ? areaStyle : null,
      itemStyle: {
        color: item.color,
      },
      data: item.data,
    });
  });
  console.log(serData);

  const option = {
    legend: {
      show: false,
    },
    tooltip: {
      trigger: "axis",
      alwaysShowContent: true,
      extraCssText: "box-shadow: none; padding: 0;",
      axisPointer: {
        type: "line",
        lineStyle: {
          color: "#356CF4",
          width: 2,
          type: "solid",
        },
        label: {
          show: true,
          backgroundColor: "#356CF4",
          borderWidth: 0,
          color: "#FFFFFF",
          fontSize: 22,
          margin: -245,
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
        params.forEach((item) => {
          const value = formatNumber(item.value);
          let marker = item.marker.replace(
            "width:10px;height:10px;",
            "width:0.12rem;height:0.12rem;"
          );
          marker = marker.replace("margin-right:4px;", "margin-right:0.04rem;");
          res += `<div class="tooltipsItem">
            <div class="tooltipsLine-top">
              ${marker}
              <span>${item.seriesName}</span>
            </div>
            <div class="tooltipsLine-bottom">
              <span class="number-font">${value}</span>
              <span style="font-size: 0.22rem">${data.unit}</span>
            </div>
          </div>`;
        });
        res = '<div class="tooltipsArea">' + res + "</div>";
        return res;
      },
    },
    grid: {
      top: "50%",
      left: "0%",
      right: "0%",
      bottom: "0%",
      containLabel: true,
    },
    xAxis: [
      {
        type: "category",
        axisLabel: {
          fontSize: 20,
          interval: 0,
        },
        axisTick: {
          show: false,
        },
        data: data.xData,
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
        min: 0,
        position: "left",
        axisLabel: {
          formatter: "{value}",
        },
      },
    ],
    series: serData,
    dataZoom: [
      {
        show: data.needScroll,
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
        endValue: data.scrollLength,
      },
    ],
  };
  return option;
};

export { LineChart };
