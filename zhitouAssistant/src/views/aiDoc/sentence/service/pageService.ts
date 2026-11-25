import { reactive } from 'vue'

const pageData = reactive({
    query: {
      pageNo: 1,
      pageSize: 20,
      keyword: undefined,
      classificationId: undefined,
      subClassificationId: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        loading: false,
    },
})
export default pageData