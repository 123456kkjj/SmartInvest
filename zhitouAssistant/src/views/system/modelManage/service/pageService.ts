import { reactive } from 'vue'

const pageData = reactive({
    searchForm: [
        { label: '模型名称', prop: 'modelName', placeholder: '请输入', type: 'input' },
    ],
    formAdd: [
        { label: '模型名称', prop: 'modelName', placeholder: '请输入', type: 'input', width: '50%' },
        { label: '模型编码',prop: 'modelCode', placeholder: '请输入', type: 'input',width: '50%'},
        { label: '模型类型', prop: 'modelType', placeholder: '请选择', type: 'select', width: '50%', dict: 'MODEL_TYPE', valueType: 'int' },
        { label: '推流方式', prop: 'streamType', placeholder: '请输入', type: 'select', width: '50%', dict: 'stream_type', valueType: 'int' },
        { label: '问题请求地址', prop: 'questionUrl', placeholder: '请输入', type: 'input', width: '100%' },
        { label: '是否开启文本风险检测', prop: 'textCheckFlag', placeholder: '请选择', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        { label: '是否默认', prop: 'defaultKey', placeholder: '请选择', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        
        { type: 'divider', width: '100%' },

        { label: '是否开启联想标识', prop: 'thinkFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: '联想开始符', prop: 'thinkHead', placeholder: '请输入', type: 'input', width: '40%' },
        { label: '联想结束符', prop: 'thinkTail', placeholder: '请输入', type: 'input', width: '40%' },

        { label: '是否支持联网搜索', prop: 'webSearchFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: '联网搜索地址', prop: 'webSearchUrl', placeholder: '请输入', type: 'input', width: '80%' },
        { label: '是否支持深度思考', prop: 'deepThinkFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: '深度思考地址', prop: 'deepThinkUrl', placeholder: '请输入', type: 'input', width: '80%' },
        { label: '是否支持文件解析', prop: 'fileTransferFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: '文件解析地址', prop: 'fileTransferUrl', placeholder: '请输入', type: 'input', width: '80%' },
        { label: '是否启用Prompt服务', prop: 'promptGenerateFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: 'Prompt服务地址', prop: 'promptGenerateUrl', placeholder: '请输入', type: 'input', width: '80%' },
        
        { label: '是否检查tokenize', prop: 'tokenizeCheckFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false	},
        { label: 'tokenize上限', prop: 'tokenizeCheckLimit', placeholder: '请输入', type: 'inputNumber', width: '34%'	},
        { label: 'tokenize校验地址', prop: 'tokenizeCheckUrl', placeholder: '请输入', type: 'input', width: '46%'	},

        { type: 'divider', width: '100%' },

        { label: '是否展示在页面', prop: 'showKey', placeholder: '请输入', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        { label: '排序', prop: 'orderNum', placeholder: '请输入', type: 'inputNumber', width: '50%' },
        { label: '欢迎语', prop: 'welcome', placeholder: '请输入', type: 'textarea', width: '50%' },
        { label: '模型描述', prop: 'modelDesc', placeholder: '请选择', type: 'textarea', width: '50%' },
        { label: '模型图片', prop: 'showIcon', placeholder: '请输入', type: 'avatarUpload', width: '100%' },

        
    ],
    formData:{
        modelName: undefined,
        modelCode: undefined,
        modelType: undefined,
        defaultKey: false,
        questionUrl: undefined,
        modelDesc: undefined,
        welcome: undefined,
        showIcon: undefined,
        showKey: false,
        streamType: undefined,
        webSearchFlag: false,
        webSearchUrl: undefined,
        deepThinkFlag: false,
        deepThinkUrl: undefined,
        fileTransferFlag: false,
        fileTransferUrl: undefined,
        promptGenerateFlag: false,
        promptGenerateUrl: undefined,
        textCheckFlag: false,
        tokenizeCheckFlag: undefined,
        tokenizeCheckLimit: undefined,
        tokenizeCheckUrl: undefined,
    },
    /** 表单验证 */
    rulesRef: {
        modelName: [{ required: true, message: '必填' }],
        modelType: [{ required: true, message: '请选择' }],
        modelCode: [{ required: true, message: '必填' }],
        questionUrl: [{ required: true, message: '必填' }],
        // defaultKey: [{ required: true, message: '请选择' }],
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
        ],
    },
})
export default pageData