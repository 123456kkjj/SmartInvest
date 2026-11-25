import { reactive } from 'vue'
const pageData = reactive({
    searchForm: [
        { label: '对话流水号', prop: 'chatNo', placeholder: '请输入', type: 'input' },
        { label: '提问问题', prop: 'question', placeholder: '请输入', type: 'input' },
        { label: '反馈结果', prop: 'feedbackResult', placeholder: '请选择', type: 'select', dict: 'FEEDBACK_TYPE' },
        { label: '用户昵称', prop: 'userNickName', placeholder: '请输入', type: 'input' },
        { label: '账号', prop: 'userLoginName', placeholder: '请输入', type: 'input' },
        { label: '手机号码', prop: 'userPhone', placeholder: '请输入', type: 'input' },
        { label: '时间范围', prop: 'dateTime', placeholder: '请选择', type: 'date-time-range' },
        { label: '模型', prop: 'modelName', type: 'input', dict: 'modelList'},
    ],
    query: {
        pageNo: 1,
        pageSize: 10,
        chatNo: undefined,
        dateTime: [],
        startTime: undefined,
        endTime: undefined,
        feedbackResult: undefined,
        userNickName: '',
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '对话流水号', prop: 'chatNo', width: '190' },
            { label: '用户昵称', prop: 'userNickName', width: '120' },
            { label: '账号', prop: 'userLoginName', width: '120' },
            { label: '手机号码', prop: 'userPhone', width: '120' },
            { label: '模型', prop: 'modelName', width: '150'},
            { label: '提问问题', prop: 'question' },
            { label: '回答', prop: 'answer', type: 'buttonView', width: 120 },
            { label: '反馈', prop: 'feedbackResult', dict: 'FEEDBACK_TYPE', width: '50' },
            { label: '回答次数', prop: 'answerCount', width: '80' },
            { label: '创建时间', prop: 'createTime', width: '180' },
        ],
    }

})
export default pageData