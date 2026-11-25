import { reactive } from 'vue'
const pageData = reactive({

    searchForm: [
        { label: '角色名称', prop: 'name', placeholder: '请输入', type: 'input' },
        { label: '角色编码', prop: 'code', placeholder: '请输入', type: 'input' },
        // { label: '角色类型', prop: 'roleType', placeholder: '请选择', type: 'select', dict: 'data_source' },
        // { label: '角色状态', prop: 'status', placeholder: '请选择', type: 'select', dict: 'role_status' },
    ],
    formEdit: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '角色名称', prop: 'name', placeholder: '请输入', type: 'input', width: '98%' },
        // { label: '角色类型', prop: 'roleType', placeholder: '请输入', type: 'select', dict: 'data_source', width: '98%'},
        { label: '角色编码', prop: 'code', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '显示顺序', prop: 'roleOrder', placeholder: '请输入', type: 'inputNumber', width: '98%' },
        { label: '备注', prop: 'remark', placeholder: '请输入', type: 'input', width: '98%' },
    ],
    formEditAdmin: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '角色名称', prop: 'name', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '角色编码', prop: 'code', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '显示顺序', prop: 'roleOrder', placeholder: '请输入', type: 'inputNumber', width: '98%' },
        { label: '是否同步至所有用户', prop: 'defaultFlag', placeholder: '请选择', type: 'switch', width: '98%' },
        { label: '备注', prop: 'remark', placeholder: '请输入', type: 'input', width: '98%' },
    ],
    formData:{},
    /** 表单验证 */
    rulesRef: {
        name: [{ required: true, message: '必填' }],
        roleType: [{ required: true, message: '必填'}],
        code: [{ required: true, message: '必填'}],
        roleOrder: [{ required: true, message: '必填'}],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        name: '',
        username: '',
        orderBy: 'crtTime_DESC',
    },
    queryBtn: {
        pageNum: 1,
        pageSize: 20,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '角色名称', prop: 'name' },
            { label: '角色编码', prop: 'code'},
            { label: '角色类型', prop: 'roleType', dict: 'role_type'},
            // { label: '角色类型', prop: 'roleType' },
            // { label: '角色状态', prop: 'status', dict: 'role_status' },
            { label: '显示顺序', prop: 'roleOrder' },
            { label: '更新时间', prop: 'updateTime' },
            { label: '备注', prop: 'remark' },
        ],
    },
    formBtnData: {},
    formBtn: [
        { label: '', prop: 'id', type: 'hide', },
        { label: '名称', prop: 'menuName', placeholder: '请输入', type: 'input', },
        { label: '编码', prop: 'perms', placeholder: '请输入', type: 'input', },
        { label: '请求地址', prop: 'path', placeholder: '请输入', type: 'input', },
        { label: '请求类型', prop: 'icon', placeholder: '请选择', type: 'select' },
        { label: '描述', prop: 'remark', placeholder: '请输入', type: 'input', },
    ],
    /** 表单验证 */
    rulesBtnRef: {
        menuName: [{ required: true, message: '请输入' }],
        perms: [{ required: true, message: '请输入' }],
    },
    modelForm: [
        { label: '', prop: 'roleId', type: 'hide', width: '100%' },
        { label: '助手', prop: 'assistantIds', placeholder: '请选择', type: 'checkbox', options: [], width: '98%' },
        { label: '模型', prop: 'botIds', placeholder: '请选择', type: 'checkbox', options: [], width: '98%' },
        { label: '悟道应用', prop: 'wdIds', placeholder: '请选择', type: 'checkbox', options: [], width: '98%' },
    ],
})
export default pageData