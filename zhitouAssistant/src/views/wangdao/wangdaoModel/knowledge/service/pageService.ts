import { reactive } from 'vue'
const pageData = reactive({
    searchForm: [
        { label: '文件名称', prop: 'fileName', placeholder: '请输入', type: 'input' },
        { label: '所属知识库', prop: 'dataFrom', placeholder: '请输入', type: 'select', dict: 'law_file' },
        { label: '发布单位', prop: 'publishOrg', placeholder: '请输入', type: 'select', dict: 'publish_org' },
        { label: '发布时间', prop: 'dateTime', placeholder: '请输入', type: 'date-picker'  },
    ],
    query: {
        fileName: undefined,
        dataFrom: undefined,
        publishOrg: undefined,
        dateTime: undefined,
        publishDateBegin: undefined,
        publishDateEnd: undefined,
        pageNo: 1,
        pageSize: 10
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '所属知识库', prop: 'dataFrom' },
            { label: '所属类别', prop: 'dataCategory'},
            { label: '文件名称', prop: 'fileName' },
            { label: '发布单位', prop: 'publishOrg' },
            { label: '发布时间', prop: 'publishDate' },
        ],
    }
})
export default pageData