import { reactive } from 'vue'
const pageData = reactive({

    searchForm: [
        { label: '文件名', prop: 'fileName', placeholder: '请输入', type: 'input' },
    ],
    query: {
        pageNo: 1,
        pageSize: 20,
        paramCode: undefined,
        paramValue: undefined,
        paramType: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '文件名', prop: 'originalName' },
            { label: '文件类型', prop: 'contentType', },
            { label: '文件大小', prop: 'contentLength', },
            { label: '文件路径', prop: 'fileUrl' },
        ],
    }

})
export default pageData