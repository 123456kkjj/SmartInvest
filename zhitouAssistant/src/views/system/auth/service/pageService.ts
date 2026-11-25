import { reactive } from 'vue'
const pageData = reactive({
    searchForm: [
        { label: '账号', prop: 'account', placeholder: '请输入', type: 'input' },
        { label: '姓名', prop: 'username', placeholder: '请输入', type: 'input' },
        { label: '审核状态', prop: 'auditStatus', placeholder: '请输入', type: 'select', dict: 'audit_status' },
    ],
    query: {
        pageNo: 1,
        pageSize: 10,
        account: undefined,
        username: undefined,
        auditStatus: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '账号', prop: 'account', width: 120 },
            { label: '姓名', prop: 'username', width: 90 },
            { label: '企业', prop: 'company' },
            { label: '职位', prop: 'job' },
            { label: '联系方式', prop: 'phone', width: 120 },
            { label: '审核状态', prop: 'auditStatus', width: 95, dict: 'audit_status' },
            { label: '申请理由', prop: 'applyReason' },
            { label: '不通过理由', prop: 'remark' },
            /* 原字段为applyAssistant 内容为'${id},${id}'的字符串 */
            { label: '申请助手', prop: 'applyAssistantText' },
        ],
    },

})
export default pageData