/**
 * @param { Object } data 方法接收参数
 * @param { Object } data.dataList 必传。接口返回数据组
 * @param { Object } data.dataKey 必传。接口返回数据对应key名，不传默认使用name和value作为key
 * @param { String } data.dataKey.name 必传。接口返回数据图例字段对应key名
 * @param { String } data.dataKey.value 必传。接口返回数据数据（数量）对应key名
 * @param { Number } data.dataKey.comparison 必传。接口返回数据增减对比值（数量）对应key名
 * @param { String[] } data.colorList 非必传。颜色数组，如果不传使用默认颜色是素组，不传使用默认颜色组
 * @param { String } data.unit 非必传。通用主单位
 * @param { Boolean } data.showPercentage 非必传。是否显示百分比
 * @param { Boolean } data.breakLineStyle 非必传。是否使用换行样式，true默认显示百分比
 * 
 * 示例
 * {
 *   dataList: [
 *     { name: 'name1name1name1name1name1name1', value: 10, comparison: -10 },
 *     { name: 'name2', value: 10, comparison: -10 },
 *     { name: 'name3', value: 10 , comparison: -10},
 *     { name: 'name4', value: 10 , comparison: 10},
 *   ],
 *   unit: '亿元',
 *   breakLineStyle: true
 * }
 */
import echarts from "@/components/echarts/utils/echarts";

const handlePieChartOption = (data: any) => {
  if (!data.colorList) {
    data.colorList = [
      'rgba(48, 104, 243, 1)',
      'rgba(29, 216, 124, 1)',
      'rgba(241, 138, 50, 1)',
      'rgba(255, 221, 112, 1)',
      'rgba(114, 95, 215, 1)',
      'rgba(255, 64, 64, 1)',
      'rgba(48, 162, 243, 1)',
      'rgba(29, 216, 208, 1)',
      'rgba(168, 74, 255, 1)',
      'rgba(247, 84, 168, 1)',
    ];
  }
  if (!data.dataKey) {
    data.dataKey = {
      name: 'name',
      value: 'value',
      comparison: 'comparison'
    }
  }
  data.legend = []
  data.seriesData = []
  data.richColor = {}
  data.total = 0
  data.maxData = 0
  data.dataList.forEach((item: any, index: number) => {
    data.legend.push(item[data.dataKey.name]);
    data.seriesData.push({
      name: item[data.dataKey.name],
      value: Number(item[data.dataKey.value]),
      comparison: item[data.dataKey.comparison] || 0
    })
    data.total += Number(item[data.dataKey.value])
    if (Number(item[data.dataKey.value]) > data.maxData) {
      data.maxData = Number(item[data.dataKey.value])
    }
    data.richColor['style' + index] = {}
    data.richColor['style' + index]['fontSize'] = 28
    data.richColor['style' + index]['fontFamily'] = 'Bebas'
    data.richColor['style' + index]['color'] = data.colorList[index]
    if (!data.breakLineStyle) {
      data.richColor['style' + index]['width'] = 80
    }
    data.richColor['iconStyle' + index] = {}
    data.richColor['iconStyle' + index]['color'] = data.colorList[index]
    data.richColor['iconStyle' + index]['fontSize'] = 14
    data.richColor['iconStyle' + index]['padding'] = [0, 0, 16, 0]
    data.richColor['upIconFont' + index] = {}
    data.richColor['upIconFont' + index]['color'] = '#1DD87C'
    data.richColor['upIconFont' + index]['fontSize'] = 28
    data.richColor['upIconFont' + index]['fontFamily'] = 'Bebas'
    data.richColor['upIconFont' + index]['align'] = 'right'
    data.richColor['upIconFont' + index]['width'] = 140
    data.richColor['downIconFont' + index] = {}
    data.richColor['downIconFont' + index]['color'] = '#FF4040'
    data.richColor['downIconFont' + index]['fontSize'] = 28
    data.richColor['downIconFont' + index]['fontFamily'] = 'Bebas'
    data.richColor['downIconFont' + index]['align'] = 'right'
    data.richColor['downIconFont' + index]['width'] = 140
    data.richColor['upIcon' + index] = {}
    data.richColor['upIcon' + index]['color'] = '#1DD87C'
    data.richColor['upIcon' + index]['fontSize'] = 16
    data.richColor['upIcon' + index]['padding'] = [0, 0, 6, 46]
    data.richColor['downIcon' + index] = {}
    data.richColor['downIcon' + index]['color'] = '#FF4040'
    data.richColor['downIcon' + index]['fontSize'] = 16
    data.richColor['downIcon' + index]['padding'] = [0, 0, 6, 46]
  });
  const option = {
    color: data.colorList,
    grid: {
      top: '18%',
      left: 0,
      right: 0,
      bottom: 5,
    },
    tooltip: {
      show: false
    },
    legend: {
      type: 'scroll',
      height: 340,
      orient: 'vertical',
      icon: 'none',
      top: 'center',
      right: 0,
      itemWidth: 12,
      itemHeight: 12,
      itemGap: 24,
      textStyle: {
        rich: {
          name: {
            width: data.showPercentage ? 150 : 180,
            color: '#666',
            padding: data.breakLineStyle ? [0, 10, 16, 0] : [0,10, 8, 0],
            fontSize: 26,
          },
          unit: {
            color: '#666',
            padding: [0, 0, 8, 0],
            fontSize: 26,
          },
          ...data.richColor
        },
      },
      data: data.legend,
      formatter: (name: string, index: number) => {
        if (data.seriesData.length) {
          const item = data.seriesData.filter((item: any) => item.name === name)[0]
          const d = option.series[0].data;
          for (let i = 0; i < d.length; i++) {
            if (name == d[i].name) {
              let addPercentage = '';
              let space = '';
              for (let i = 0; i < (String(data.maxData).length - String(item.value).length); i++) {
                space += '     '
              }
              if (data.breakLineStyle) {
                let comparisonIcon = '▲'
                let className = 'upIcon' + i
                let fontClassName = 'upIconFont' + i
                if (item.comparison < 0) {
                  comparisonIcon = '▼'
                  className = 'downIcon' + i
                  fontClassName = 'downIconFont' + i
                }
                const comparison = '{' + fontClassName + '|' + comparisonIcon  + item.comparison + '%}'
                return '{iconStyle' + i + '|●} {name|' + echarts.format.truncateText(name, 270, '', '...', {}) + '}\n   {style' + i + '|' + item.value + space + '}' + '{unit|' + (data.unit || '') + '}' + comparison
              } else {
                if (data.showPercentage) {
                  addPercentage = '{style' + i + '|' + (item.value / data.total * 100).toFixed(0) + '%}'
                }
                return '{iconStyle' + i + '|●} {name|' + echarts.format.truncateText(name, data.showPercentage ? 12 : 170, '', '...', {}) + '}{style' + i + '|' + space + item.value + '} ' + '{unit|' + (data.unit || '') + '}' + addPercentage
              }
            }
          }
        }
      },
    },
    series: [
      {
        type: 'pie',
        center: ['20%', '50%'],
        radius: ['44%', '75%'],
        label: {
          show: false,
        },
        data: data.seriesData,
      },
    ],
  }
  return Object.assign({}, option);
};

export { handlePieChartOption };
