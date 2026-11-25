import { reactive } from 'vue'
const pageData = reactive({

    searchForm: [
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input' },
        { label: '用户名称', prop: 'nickName', placeholder: '请输入', type: 'input' },
        { label: '手机号码', prop: 'phone', placeholder: '请输入', type: 'input' },
        { label: '工号', prop: 'workNum', placeholder: '请输入', type: 'input' },
        { label: '部门', prop: 'dept', placeholder: '请输入', type: 'input' },
        { label: '用户来源', prop: 'dataSource', placeholder: '请选择', type: 'select', dict: 'data_source' },
    ],
    formAdd: [
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '密码', prop: 'password', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '用户名称', prop: 'nickName', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '手机号码', prop: 'phone', placeholder: '请输入', type: 'input', width: '49%', maxLength: 11 },
        { label: '部门', prop: 'dept', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '职位', prop: 'job', placeholder: '请输入', type: 'input', width: '49%'},
        { label: '工号', prop: 'workNum', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '办公地点(市级)', prop: 'officePlace', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '邮箱', prop: 'email', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '描述', prop: 'remark', placeholder: '请输入', type: 'input', width: '49%' },
    ],
    formEdit: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input', width: '49%' },
        /* { label: '密码', prop: 'password', placeholder: '请输入', type: 'input', width: '49%' }, */
        { label: '用户名称', prop: 'nickName', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '部门', prop: 'dept', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '职位', prop: 'job', placeholder: '请输入', type: 'input', width: '49%'},
        { label: '工号', prop: 'workNum', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '办公地点(市级)', prop: 'officePlace', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '手机号码', prop: 'phone', placeholder: '请输入', type: 'input', width: '49%', maxLength: 11 },
        { label: '邮箱', prop: 'email', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '描述', prop: 'remark', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '用户等级', prop: 'hierarchy', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '头像', prop: 'avatar', type: 'hide', placeholder: '请输入', width: '98%' },
    ],
    formPassword: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input', width: '49%',disabled:true },
        { label: '用户名称', prop: 'nickName', placeholder: '请输入', type: 'input', width: '49%',disabled:true },
        { label: '当前密码', prop: 'currentPwd', placeholder: '请输入', type: 'password', width: '49%',disabled:true },
        { label: '重置密码', prop: 'password', placeholder: '请输入', type: 'password', width: '49%' },
    ],
    formData:{},
    /** 表单验证 */
    rulesRef: {
        username: [{ required: true, message: '必填' }],
        password: [{ required: true, message: '必填项不能为空(至少8位,包含数字字母大小写)', pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/ }],
        nickName: [{ required: true, message: '必填' }],
        sex: [{ required: true, message: '请选择' }],
        email: [{ required: true, message: '必填' }],
        phone: [{ required: true, message: '必填且输入正确的手机号', pattern: /^1[345789]\d{9}$/ }],
    },
    rulesPw: {
        password: [{ required: true, message: '必填项不能为空(至少8位,包含数字字母大小写)', pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/ }],
        password2: [{ required: true, message: '必填项不能为空(至少8位,包含数字字母大小写)', pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/ }],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        nickName: undefined,
        username: undefined,
        workNum: undefined,
        dept: undefined,
        phone: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '账号', prop: 'username' },
            { label: '用户名称', prop: 'nickName' },
            { label: '邮箱', prop: 'email' },
            { label: '手机号码', prop: 'phone' },
            { label: '部门', prop: 'dept' },
            { label: '职位', prop: 'job'},
            { label: '工号', prop: 'workNum' },
            { label: '用户来源', prop: 'dataSource', dict: 'data_source', width: 80 },
            { label: '办公地点(市级)', prop: 'officePlace' },
            { label: '创建时间', prop: 'createTime' },
            { label: '备注', prop: 'remark' },
        ],
    }

})
export default pageData