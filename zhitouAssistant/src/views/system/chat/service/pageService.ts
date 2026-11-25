import { reactive } from 'vue'
const changeSelect = () => {
    pageData.formAdd[1].type = 'hide'
}
const pageData = reactive({

    searchForm: [
        // { label: '流水号', prop: 'chatNo', placeholder: '请输入', type: 'input' },
        { label: '模型名称', prop: 'modelName', placeholder: '请输入', type: 'input' },
    ],
    formAdd: [
        { label: '模型名称', prop: 'modelName', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '模型类型', prop: 'modelType', placeholder: '请选择', type: 'select', width: '49%', dict: 'MODEL_TYPE' },
        { label: '模型编码',prop: 'modelCode', placeholder: '请输入', type: 'input',width: '98%'},
        { label: '是否默认', prop: 'defaultKey', placeholder: '请选择', type: 'radio', width: '49%', dict: 'BOOLEAN_TRUE_FALSE', changeSelect: changeSelect },
        { label: '访问方式', prop: 'useType', placeholder: '请选择', type: 'radio', width: '49%', dict: 'USE_TYPE' },
        { label: '关键词请求地址', prop: 'keywordUrl', placeholder: '请选择', type: 'input', width: '49%' },
        { label: '模型描述', prop: 'modelDesc', placeholder: '请选择', type: 'input', width: '49%' },
        { label: '模型跳转地址', prop: 'modelUrl', placeholder: '请选择', type: 'input', width: '49%' },
        { label: '问题接口地址', prop: 'questionUrl', placeholder: '请选择', type: 'input', width: '49%' },
        { label: '图数题接口地址', prop: 'questionDataUrl', placeholder: '请选择', type: 'input', width: '49%' },
    ],
    formAddCustom: [
        { label: '常见问题', prop: 'faqList', placeholder: '请输入', type: 'list' },
    ],
    formEdit: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '密码', prop: 'password', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '用户名称', prop: 'nickName', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '性别', prop: 'sex', placeholder: '请输入', type: 'radio', dict: 'SEX_TYPE', width: '49%' },
        { label: '手机号码', prop: 'phone', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '邮箱', prop: 'email', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '描述', prop: 'remark', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '用户等级', prop: 'hierarchy', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '头像', prop: 'avatar', type: 'hide', placeholder: '请输入', width: '98%' },
    ],
    formPassword: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input', width: '49%',disabled:true },
        { label: '姓名', prop: 'chineseName', placeholder: '请输入', type: 'input', width: '49%',disabled:true },
        { label: '新密码', prop: 'password', placeholder: '请输入', type: 'password', width: '49%' },
        { label: '确认密码', prop: 'password2', placeholder: '请输入', type: 'password', width: '49%' },
    ],
    formData:{
        id:undefined,
        modelName: undefined,
        modelType: undefined,
        modelCode: undefined,
        defaultKey: false,
        useType: undefined,
        keywordDomain: undefined,
        keywordUrl: undefined,
        modelDesc: undefined,
        modelUrl: undefined,
        questionUrl: undefined,
        fileList: [],
        startButton: false,
        evaluateType: 0,
        showKey: false,
        showWechat: false,
        streamType: 0,
        webIcon: '',
        wechatIcon: '',
        thinkFlag: 0,
        thinkHead: "",
        thinkTail: "",
    },
    /** 表单验证 */
    rulesRef: {
        modelName: [{ required: true, message: '必填' }],
        modelType: [{ required: true, message: '请选择' }],
        modelCode: [{ required: true, message: '必填' }],
        questionUrl: [{ required: true, message: '必填' }],
        keywordUrl: [{ required: true, message: '必填' }],
    },
    customizeRules: {
        faqList: [{ required: true, message: '必填' }],
    },
    rulesPw: {
        password: [{ required: true, message: '必填项不能为空(至少8位,包含数字字母大小写)', pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/ }],
        password2: [{ required: true, message: '必填项不能为空(至少8位,包含数字字母大小写)', pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/ }],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        chineseName: undefined,
        username: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '模型名称', prop: 'modelName' },
            { label: '模型类型', prop: 'modelType', dict: 'MODEL_TYPE' },
            { label: '模型描述', prop: 'modelDesc' },
            { label: '欢迎语', prop: 'welcome' },
            { label: '常见问题', prop: 'faqList' },
        ],
    },
    faqList: [],
})
export default pageData