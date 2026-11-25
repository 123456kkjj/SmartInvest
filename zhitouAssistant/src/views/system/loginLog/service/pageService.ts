import { reactive } from "vue";

const pageData = reactive({
    searchForm: [
        { label: 'ip地址', prop: 'ip', placeholder: '请输入', type: 'input' },
        { label: '用户名', prop: 'username', placeholder: '请输入', type: 'input' },
        { label: '登录状态', prop: 'status', placeholder: '请选择', type: 'select', dict:'login_status' },
        { label: '登录方式', prop: 'way', placeholder: '请选择', type: 'select', dict:'data_source' },
        { label: '备注', prop: 'remark', placeholder: '请输入', type: 'input' },
    ],
    query:{
        ip: "",
        pageNo: 1,
        pageSize: 10,
        remark: "",
        status: undefined,
        username: "",
        way: undefined
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '用户名', prop: 'username' },
            { label: 'ip地址', prop: 'ip' },
            { label: '登录时间', prop: 'loginTime' },
            { label: '登录状态', prop: 'status', dict: 'login_status' },
            { label: '登录方式', prop: 'way', dict: 'data_source' },
            { label: '备注', prop: 'remark' },
        ],
    }
})
export default pageData