import { formatNumber } from '@/components/echarts/utils/index';

// 横向柱状图（单个）
/* 示例data:{
    unit: '次',
    xData: [
        '名称1',
        '名称2',
        '名称3',
        '名称4',
        '名称5',
        '名称1',
        '名称2',
        '名称3',
        '名称4',
        '名称5'
    ],
    yData: [52, 42, 32, 22, 12, 52, 42, 32, 22, 12]
} */
const horizontalSingleBarChart = (data: any) => {
    const option = {
        tooltip: {
            show: false,
            trigger: 'axis',
            backgroundColor: 'rgba(21, 154, 255, 0.32)',
            textStyle: {
                color: '#fff'
            },
            borderColor: '#159AFF',
            axisPointer: {
                lineStyle: {
                    color: 'transparent'
                }
            }
        },
        dataZoom: [
            {
                // 设置滚动条的隐藏或显示
                show: data.xData.length > 5 ? true : false,
                // 设置类型
                type: 'slider',
                // 设置背景颜色
                backgroundColor: '#EAEFFD',
                // 设置选中范围的填充颜色
                fillerColor: '#3068F3',
                // 设置边框颜色
                borderColor: 'transparent',
                // 是否显示detail，即拖拽时候显示详细数值信息
                showDetail: false,
                // 数据窗口范围的起始数值
                startValue: 0,
                // 数据窗口范围的结束数值（一页显示多少条数据）
                endValue: 4,
                // 控制哪个轴，如果是number表示控制一个轴，
                // 如果是Array表示控制多个轴。此处控制第二根轴
                yAxisIndex: [0, 1],
                // empty：当前数据窗口外的数据，被设置为空。
                // 即不会影响其他轴的数据范围
                filterMode: 'empty',
                // 滚动条高度
                width: 10,
                // 滚动条显示位置
                height: '100%',
                // 距离右边
                right: 0,
                // 控制手柄的尺寸
                handleSize: 0,
                // 是否锁定选择区域（或叫做数据窗口）的大小
                zoomLoxk: true,
                // 组件离容器上侧的距离
                // 如果top的值为'top', 'middle', 'bottom'，组件会根据相应的位置自动对齐
                top: 'top'
            },
            {
                // 没有下面这块的话，只能拖动滚动条，
                // 鼠标滚轮在区域内不能控制外部滚动条
                type: 'inside',
                // 控制哪个轴，如果是number表示控制一个轴，
                // 如果是Array表示控制多个轴。此处控制第二根轴
                yAxisIndex: [0, 1],
                // 滚轮是否触发缩放
                zoomOnMouseWheel: false,
                // 鼠标移动能否触发平移
                moveOnMouseMove: true,
                // 鼠标滚轮能否触发平移
                moveOnMouseWheel: true
            }
        ],
        grid: {
            bottom: '0%',
            left: '0%',
            top: '0%',
            right: '3%',
            containLabel: true
        },
        xAxis: {
            type: 'value',
            axisLabel: {
                show: false
            },
            axisLine: {
                show: false
            },
            axisTick: {
                show: false
            },
            splitLine: {
                show: false
            }
        },
        yAxis: [
            {
                type: 'category',
                data: data.xData,
                inverse: true,
                axisLabel: {
                    inside: true,
                    verticalAlign: 'bottom',
                    lineHeight: 33,
                    margin: 2, //刻度标签与轴线之间的距离
                    formatter: function (name: any) {
                        return `{a|${name}}`;
                    },
                    rich: {
                        a: {
                            fontSize: 24,
                            color: '#666666',
                            padding: [0, 0, 10, 0]
                        }
                    }
                },
                axisLine: {
                    show: false
                },
                axisTick: {
                    show: false
                },
                splitLine: {
                    show: false
                }
            },
            {
                type: 'category',
                data: data.yData,
                inverse: true,
                axisLabel: {
                    inside: true,
                    verticalAlign: 'bottom',
                    lineHeight: 34,
                    margin: 2,
                    formatter: function (value: any) {
                        return `{a|${value}}{b|${data.unit}}`;
                    },
                    rich: {
                        a: {
                            fontFamily: 'Bebas',
                            fontSize: 36,
                            color: '#356CF4',
                            padding: [0, 8, 10, 0]
                        },
                        b: {
                            fontSize: 22,
                            color: '#666666',
                            padding: [0, 0, 10, 0]
                        }
                    }
                },
                axisLine: {
                    show: false
                },
                axisTick: {
                    show: false
                },
                splitLine: {
                    show: false
                }
            }
        ],
        series: [
            {
                data: data.yData,
                type: 'bar',
                barWidth: 15,
                showBackground: true,
                backgroundStyle: {
                    color: '#F2F3F5'
                },
                itemStyle: {
                    color: '#3068F3'
                }
            }
        ]
    };
    return option;
};

// 横向柱状图（多个）
/* 示例data:{
    unit: '万吨',
    ydata: ['粮食', '猪肉', '蔬菜', '水果', '水产品', '禽肉', '禽蛋', '牛奶'],
    barData: [
        {
            name: '名称1',
            data: [7, 3, 9, 5, 3, 3, 9, 5],
            color: '#3068F3'
        },
        {
            name: '名称2',
            data: [4, 8, 6, 6, 5, 8, 6, 6],
            color: '#1DD87C'
        },
        {
            name: '名称3',
            data: [5, 2, 2, 3, 1, 2, 2, 3],
            color: '#F18A32'
        },
        {
            name: '名称4',
            data: [5, 5, 5, 3, 1, 5, 5, 3],
            color: '#FFDD70'
        }
    ]
} */
const horizontalMultiBarChart = (obj: any) => {
    const serData: any = [];
    obj.barData.forEach((item: any) => {
        serData.push({
            name: item.name,
            type: 'bar',
            stack: 'all',
            color: item.color,
            barWidth: 16,
            data: item.data,
            showBackground: false,
            backgroundStyle: {
                color: '#134579'
            }
        });
    });
    const option = {
        legend: {
            show: false
        },
        tooltip: {
            trigger: 'axis',
            alwaysShowContent: true,
            extraCssText: 'width:100%;box-shadow: none; padding: 0;',
            axisPointer: {
                type: 'shadow',
                shadowStyle: {
                    color: 'rgba(53, 108, 244, 0.1)',
                    width: 36
                },
                label: {
                    show: true,
                    backgroundColor: '#356CF4',
                    borderWidth: 0,
                    color: '#fff',
                    fontSize: 22,
                    margin:-650,
                    height: 24,
                    lineHeight: 30,
                    padding: [0, 8, 4],
                    borderRadius: 4
                }
            },
            background: 'transparent',
            position: [0, 0],
            formatter: (params: any[]) => {
                let res = '';
                params.forEach((item) => {
                    const value = formatNumber(item.value);
                    let marker = item.marker.replace(
                        'width:10px;height:10px;',
                        'width:0.12rem;height:0.12rem;'
                    );
                    marker = marker.replace(
                        'margin-right:4px;',
                        'margin-right:0.04rem;'
                    );
                    res += `<div class="tooltipsItem">
<div class="tooltipsLine-top">
  ${marker}
  <span>${item.seriesName}</span>
</div>
<div class="tooltipsLine-bottom">
  <span class="number-font">${value}</span>
  <span style="font-size: 0.22rem">${obj.unit}</span>
</div>
</div>`;
                });
                res =
                    '<div class="tooltipsArea" style="width:100%">' +
                    res +
                    '</div>';
                return res;
            }
        },
        //图标离容器的距离
        grid: {
            top: '25%',
            left: '0%',
            right: '5%',
            bottom: '0%',
            //是否包含坐标轴
            containLabel: true
        },
        //x坐标轴
        xAxis: [
            {
                type: 'value',
                data: obj.ydata,
                axisTick: {
                    show: false
                },
                splitLine: {
                    show: true,
                    lineStyle: {
                        color: 'rgba(222, 222, 222, 0.66)'
                    }
                },
                // boundaryGap: 0,
                axisLine: {
                    show: false,
                    lineStyle: {
                        // 属性lineStyle控制线条样式
                        color: 'rgba(222, 222, 222, 0.66)',
                        width: 1,
                        type: 'solid'
                    }
                },
                axisLabel: {
                    color: '#666666',
                    fontSize: 24
                }
            }
        ],
        //y坐标轴
        yAxis: [
            {
                type: 'category',
                name: '',
                data: obj.ydata,
                splitLine: {
                    show: false
                },
                inverse: true,
                axisTick: {
                    show: false
                },
                axisLine: {
                    show: true,
                    lineStyle: {
                        // 属性lineStyle控制线条样式
                        color: 'rgba(222, 222, 222, 0.66)',
                        width: 1,
                        type: 'solid'
                    }
                },
                axisLabel: {
                    color: '#666666',
                    fontSize: 22
                }
            }
        ],
        // 数据展示区域
        series: serData
    };
    return option;
};

export { horizontalSingleBarChart, horizontalMultiBarChart };
