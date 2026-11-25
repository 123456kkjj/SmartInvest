const SmallLineChart = (data: any) => {
    const option = {
        grid: {
            top: 30,
            left: 0,
            right: 0,
            bottom: 6,
            containLabel: true
        },
        xAxis: [
            {
                type: 'category',
                axisLine: {
                    show: false
                },
                splitLine: {
                    show: false
                },
                axisLabel: {
                    show: false
                },
                axisTick: {
                    show: false
                },
                boundaryGap: false,
                data: data.xdata
            }
        ],
        yAxis: [
            {
                type: 'value',
                min: 0,
                splitNumber: 3,
                splitLine: {
                    show: true,
                    lineStyle: {
                        type: 'solid',
                        color: '#F2F2F2',
                        width: 1
                    }
                },
                axisLine: {
                    show: false
                },
                axisTick: {
                    show: false
                },
                axisLabel: {
                    formatter: '{value}%'
                }
            }
        ],
        series: [
            {
                name: '',
                type: 'line',
                //光滑曲线
                smooth: true,
                //去掉顶点原点
                symbol: 'none',
                //线条颜色
                lineStyle: {
                    color: '#FF9D4A'
                },
                areaStyle: {
                    color: {
                        type: 'linear',
                        x: 0,
                        y: 0,
                        x2: 0,
                        y2: 1,
                        colorStops: [
                            {
                                offset: 0,
                                color: 'rgba(241, 138, 50, 1)'
                            },
                            {
                                offset: 1,
                                color: 'rgba(241, 138, 50, 0)'
                            }
                        ],
                        globalCoord: false // 缺省为 false
                    }
                },
                data: data.ydata
            }
        ]
    };
    return option;
};
export { SmallLineChart };
