import { reactive } from 'vue'
const pageData = reactive({
  searchForm: [
    {
      label: "应用名称",
      prop: "appName",
      placeholder: "请输入",
      type: "input",
    },
  ],
  query: {
    pageNo: 1,
    pageSize: 20,
    name: undefined,
  },
  tableData: {
    list: [],
    total: 0,
    current: 1,
    limit: 10,
    loading: false,
    TableHead: [
      { label: "应用名称", prop: "appName" },
      { label: "应用描述", prop: "appDesc" },
      { label: "应用ID", prop: "appid", width: 100 },
      { label: "排序", prop: "orderNum", width: 100 },
      { label: "修改时间", prop: "updateTime", isDateTime: true, width: 180 },
    ],
  },
});
export default pageData