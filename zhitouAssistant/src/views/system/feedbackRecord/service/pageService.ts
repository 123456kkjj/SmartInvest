import { reactive } from "vue";
const pageData = reactive({
    searchForm: [
        { label: '联系方式', prop: 'contactWay', placeholder: '请输入', type: 'input' },
    ],
    query:{
        contactWay: "",
        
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
            { label: '用户', prop: 'createUser', },
            { label: '反馈内容', prop: 'dataContent', },
            { label: '联系方式', prop: 'contactWay', },
            { label: '提交时间', prop: 'createTime', },
            { label: '反馈来源', prop: 'dataSource',dict: 'data_source' },
            { label: '反馈类型', prop: 'dataType', dict: 'feedback_type' },
            { label: '处理结果', prop: 'handleResult', dict: 'handle_result', },
            
        ],
    }
})
export default pageData