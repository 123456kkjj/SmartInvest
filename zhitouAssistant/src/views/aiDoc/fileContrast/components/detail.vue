<template>
  <div class="g-flex detail-container">
    <div class="left g-flex-1">
      <fileContent :highlightId="page.highlightId" :fileName="source[page.activeIndex].fileName" :contentList="source[page.activeIndex].contentList"></fileContent>
    </div>
    <div class="right g-flex-1">
      <fileContent :highlightId="page.highlightId" :fileName="target[page.activeIndex].fileName" :contentList="target[page.activeIndex].contentList"></fileContent>
    </div>

    <resultContent :data="resultList"></resultContent>
  </div>
</template>

<script lang="ts">
import { reactive, defineComponent, computed, toRefs, onMounted } from 'vue'
import fileContent from './fileContent.vue'
import resultContent from './resultContent.vue'

export default defineComponent({
  name: '',
  components: {
    fileContent,
    resultContent,
  },
  props: {
  },
  setup(props, { emit }) {
    const state = reactive({
      page: {
        activeIndex: 0, // 使用的文件下标
        highlightId: '-0x31cd72f3e5359a0f', // 高亮的id
      },
      source: [
        {
          fileName: '',
          originContent: '',
          contentList: [
          ],
        }
      ],
      target: [
        {
          fileName: '',
          originContent: '',
          contentList: [
          ],
        }
      ],
      resultList: [],

    })

    const getAjax = () => {
      const res = {
        "code": 200,
        "msg": "操作成功",
        "data": {
          "sourceContent": "广州政府办公室文件\n\n发文机关代字〔20250703〕10 号\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/85994cbb-f0bc-404f-a788-13d3d85537d5.png)\n\n关于公共租赁住房租金标准问题的会议纪要\n\n会议同意我区公共租赁住房项目的月租金标准：万科假日公馆为10元/平方米，誉山国际花园为7元/平方米，永宁花园和永和花园为6.5元/平方米，从2019年6月1日开始执行，试行2年。公共租赁住房租金补助具体参照《××市区公共租赁住房租金补助实施办法》执行。\n\n出席：张三、李四、王二麻子、赵六、曾生、李生、成生、孙悟空。\n\n请假：猪八戒。\n\n列席：唐生、沙和尚。\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/85994cbb-f0bc-404f-a788-13d3d85537d5.png)抄送：机关一、机关二、机关三、机关四、机关五、机关六、机关七\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/1bd476cb-4cb0-479d-8da4-c2c4cca79f58.png)\n\n印发机关：广州市住建部2025年07月03日印发![image](http://100.100.33.62:30900/wdzszt-docparse-test/85994cbb-f0bc-404f-a788-13d3d85537d5.png)",
          "sourceFileName": "纪要1.docx",
          "targetContent": "广州政府办公室文件\n\n发文机关代字〔20250703〕10 号\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/8a731b59-36a9-49f3-9a21-55482e75d644.png)\n\n关于公共租赁住房租金标准问题的会议纪要\n\n会议同意我区公共租赁住房项目的月租金标准：保利假日公馆为10元/平方米，金碧花园为7元/平方米，崇和花园和辰光花园为6.5元/平方米，从2019年6月1日开始执行，试行2年。公共租赁住房租金补助具体参照《××市区公共租赁住房租金补助实施办法》执行。\n\n出席：张三、李四、王二麻子、赵六、曾生、李生、成生、孙悟空。\n\n请假：猪八戒。\n\n列席：唐生、沙和尚。\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/8a731b59-36a9-49f3-9a21-55482e75d644.png)抄送：机关一、机关二、机关三、机关四、机关五、机关六、机关七\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/43a2c45c-ae24-48cd-90ac-bee3dab7b120.png)\n\n印发机关：广州市住建部2025年07月03日印发![image](http://100.100.33.62:30900/wdzszt-docparse-test/8a731b59-36a9-49f3-9a21-55482e75d644.png)",
          "targetFileName": "纪要.docx",
          "sourceText": [
            {
              "text": "广州政府办公室文件\n\n发文机关代字〔20250703〕10 号\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/8",
              "category": 0,
              "id": "-0x31cd72f3e5359a0f"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x496403c2f040e6d1"
            },
            {
              "text": "59",
              "category": 0,
              "id": "0x2a3f131845ce5ba5"
            },
            {
              "text": "94cbb-f0bc-404f-a788-13d3d85537d5",
              "category": -1,
              "id": "-0x86f7f6b56282f39"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x216043d6f5780061"
            },
            {
              "text": ".png)\n\n关于公共租赁住房租金标准问题的会议纪要\n\n会议同意我区公共租赁住房项目的月租金标准：",
              "category": 0,
              "id": "-0x22a61405238a673"
            },
            {
              "text": "万科",
              "category": -1,
              "id": "0x3ed0c3ae7d15ee7"
            },
            {
              "text": "",
              "category": 1,
              "id": "-0x35dda031983a6267"
            },
            {
              "text": "假日公馆为10元/平方米，",
              "category": 0,
              "id": "-0x4c08fee7e8fcca60"
            },
            {
              "text": "誉山国际",
              "category": -1,
              "id": "0x235217ba8ff5ed4d"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x6cbb8f5cc2766eeb"
            },
            {
              "text": "花园为7元/平方米，",
              "category": 0,
              "id": "-0x18abce599790bc3b"
            },
            {
              "text": "永宁花园和永和",
              "category": -1,
              "id": "-0x25499634dc1f03ff"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x6a058e7d2673daac"
            },
            {
              "text": "花园为6.5元/平方米，从2019年6月1日开始执行，试行2年。公共租赁住房租金补助具体参照《××市区公共租赁住房租金补助实施办法》执行。\n\n出席：张三、李四、王二麻子、赵六、曾生、李生、成生、孙悟空。\n\n请假：猪八戒。\n\n列席：唐生、沙和尚。\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/8",
              "category": 0,
              "id": "-0x749a65a197713f74"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x496403c2f040e6d1"
            },
            {
              "text": "59",
              "category": 0,
              "id": "0x2a3f131845ce5ba5"
            },
            {
              "text": "94cbb-f0bc-404f-a788-13d3d85537d5",
              "category": -1,
              "id": "-0x86f7f6b56282f39"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x216043d6f5780061"
            },
            {
              "text": ".png)抄送：机关一、机关二、机关三、机关四、机关五、机关六、机关七\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/",
              "category": 0,
              "id": "0x7e4d4c9e4553b85"
            },
            {
              "text": "1bd476cb-4cb0-479d-8da4-c2c4cca79f58",
              "category": -1,
              "id": "0x7e24c58f30169774"
            },
            {
              "text": "",
              "category": 1,
              "id": "-0x3b736ef23cee82fd"
            },
            {
              "text": ".png)\n\n印发机关：广州市住建部2025年07月03日印发![image](http://100.100.33.62:30900/wdzszt-docparse-test/8",
              "category": 0,
              "id": "-0x1589d450e1183d9d"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x496403c2f040e6d1"
            },
            {
              "text": "59",
              "category": 0,
              "id": "0x2a3f131845ce5ba5"
            },
            {
              "text": "94cbb-f0bc-404f-a788-13d3d85537d5",
              "category": -1,
              "id": "-0x86f7f6b56282f39"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x216043d6f5780061"
            },
            {
              "text": ".png)",
              "category": 0,
              "id": "-0x7fe6b355c0a893b2"
            }
          ],
          "targetText": [
            {
              "text": "广州政府办公室文件\n\n发文机关代字〔20250703〕10 号\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/8a731b59-36a9-49f3-9a21-55482e75d644.png)",
              "category": 0,
              "id": "-0x31cd72f3e5359a0f"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x496403c2f040e6d1"
            },
            {
              "text": "",
              "category": 0,
              "id": "0x2a3f131845ce5ba5"
            },
            {
              "text": "",
              "category": -1,
              "id": "-0x86f7f6b56282f39"
            },
            {
              "text": "",
              "category": 1,
              "id": "0x216043d6f5780061"
            },
            {
              "text": "\n\n关于公共租赁住房租金标准问题的会议纪要\n\n会议同意我区公共租赁住房项目的月租金标准：",
              "category": 0,
              "id": "-0x22a61405238a673"
            },
            {
              "text": "",
              "category": -1,
              "id": "0x3ed0c3ae7d15ee7"
            },
            {
              "text": "保利",
              "category": 1,
              "id": "-0x35dda031983a6267"
            },
            {
              "text": "假日公馆为10元/平方米，",
              "category": 0,
              "id": "-0x4c08fee7e8fcca60"
            },
            {
              "text": "",
              "category": -1,
              "id": "0x235217ba8ff5ed4d"
            },
            {
              "text": "金碧",
              "category": 1,
              "id": "0x6cbb8f5cc2766eeb"
            },
            {
              "text": "花园为7元/平方米，",
              "category": 0,
              "id": "-0x18abce599790bc3b"
            },
            {
              "text": "",
              "category": -1,
              "id": "-0x25499634dc1f03ff"
            },
            {
              "text": "崇和花园和辰光",
              "category": 1,
              "id": "0x6a058e7d2673daac"
            },
            {
              "text": "花园为6.5元/平方米，从2019年6月1日开始执行，试行2年。公共租赁住房租金补助具体参照《××市区公共租赁住房租金补助实施办法》执行。\n\n出席：张三、李四、王二麻子、赵六、曾生、李生、成生、孙悟空。\n\n请假：猪八戒。\n\n列席：唐生、沙和尚。\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/8",
              "category": 0,
              "id": "-0x749a65a197713f74"
            },
            {
              "text": "a731b",
              "category": 1,
              "id": "0x496403c2f040e6d1"
            },
            {
              "text": "59",
              "category": 0,
              "id": "0x2a3f131845ce5ba5"
            },
            {
              "text": "",
              "category": -1,
              "id": "-0x86f7f6b56282f39"
            },
            {
              "text": "-36a9-49f3-9a21-55482e75d644",
              "category": 1,
              "id": "0x216043d6f5780061"
            },
            {
              "text": ".png)抄送：机关一、机关二、机关三、机关四、机关五、机关六、机关七\n\n![image](http://100.100.33.62:30900/wdzszt-docparse-test/",
              "category": 0,
              "id": "0x7e4d4c9e4553b85"
            },
            {
              "text": "",
              "category": -1,
              "id": "0x7e24c58f30169774"
            },
            {
              "text": "43a2c45c-ae24-48cd-90ac-bee3dab7b120",
              "category": 1,
              "id": "-0x3b736ef23cee82fd"
            },
            {
              "text": ".png)\n\n印发机关：广州市住建部2025年07月03日印发![image](http://100.100.33.62:30900/wdzszt-docparse-test/8",
              "category": 0,
              "id": "-0x1589d450e1183d9d"
            },
            {
              "text": "a731b",
              "category": 1,
              "id": "0x496403c2f040e6d1"
            },
            {
              "text": "59",
              "category": 0,
              "id": "0x2a3f131845ce5ba5"
            },
            {
              "text": "",
              "category": -1,
              "id": "-0x86f7f6b56282f39"
            },
            {
              "text": "-36a9-49f3-9a21-55482e75d644",
              "category": 1,
              "id": "0x216043d6f5780061"
            },
            {
              "text": ".png)",
              "category": 0,
              "id": "-0x7fe6b355c0a893b2"
            }
          ]
        }
      }

      // 来源文件
      state.source[state.page.activeIndex].fileName = res.data?.sourceFileName
      state.source[state.page.activeIndex].originContent = res.data?.sourceContent
      state.source[state.page.activeIndex].contentList = resultBlock(res.data?.sourceText)

      // 目标文件
      state.target[state.page.activeIndex].fileName = res.data?.targetFileName
      state.target[state.page.activeIndex].originContent = res.data?.targetContent
      state.target[state.page.activeIndex].contentList = resultBlock(res.data?.targetText)

      // 右侧结果数据
      const del = res.data?.sourceText?.filter(item => item.category === -1)
      const add = res.data?.targetText?.filter(item => item.category === 1)
      state.resultList = [...del, ...add]
    }

    // 把数据中的\n\n，切分成更细分的数据，便于渲染段落
    const resultBlock = (data) => {
      let list = []

      data.map(item => {
        const tArr = item.text?.split('\n\n')
        tArr?.map((t, index) => {
          const isNeedBreak = index < (tArr.length - 1)

          const d = {
            ...item,
            text: isNeedBreak ? t + '\n\n' : t,
          }

          // 空文本不渲染
          if (!d.text) {
            return
          }

          list.push(d)
        })
      })
      return list
    }
    
    onMounted(() => {
      getAjax()
    })

    return {
      ...toRefs(state),
    }
  }
})
</script>
<style lang="scss" scoped>
.detail-container {
  height: 100%;
  overflow: hidden;
}
.left, .right {
  height: 100%;
  overflow: hidden;
}
</style>
