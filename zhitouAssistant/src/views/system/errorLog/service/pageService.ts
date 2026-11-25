import { reactive } from 'vue'
const pageData = reactive({
    searchForm: [
        { label: 'IP', prop: 'ip', placeholder: '请输入', type: 'input' },
        { label: 'URL', prop: 'requestUri', placeholder: '请输入', type: 'input' },
        { label: '操作用户', prop: 'username'},
        { label: '操作描述', prop: 'operation', },
        { label: '时间范围', prop: 'dateTime', placeholder: '请选择', type: 'date-time-range' },
        { label: '请求方式', prop: 'requestMethod', placeholder: '请选择', type: 'select', dict: 'request_method' },
    ],
    query: {
        pageNo: 1,
        pageSize: 10,
        ip: undefined,
        operation: undefined,
        requestUri: undefined,
        requestMethod: undefined,
        username: undefined,
        dateTime: undefined,
        startTime: undefined,
        endTime: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: 'ip', prop: 'ip', width: '120' },
            { label: '操作描述', prop: 'operation', width: '140' },
            { label: '请求方式', prop: 'requestMethod', width: '80' },
            { label: '(请求参数 | 错误信息)', prop: 'requestParams', skip: true },
            { label: '请求URL', prop: 'requestUri', skip: true },
            { label: '操作用户', prop: 'username', width: '100' },
            { label: '请求时长', prop: 'requestTime', width: '80'},
            { label: '创建时间', prop: 'updateTime', width: '180' },
        ],
    }

})
export default pageData