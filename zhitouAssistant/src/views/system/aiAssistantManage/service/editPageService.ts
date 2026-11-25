import { reactive } from 'vue'

const pageData = reactive({
    formAdd: [
        { label: '基础信息', prop: '', type: 'rowTitle', width: '100%' },

        { label: '应用名称', prop: 'appName', placeholder: '请输入', type: 'input', width: '50%' },
        { label: '应用ID', prop: 'appid', placeholder: '请输入', type: 'input', width: '50%' },
        { label: '应用描述', prop: 'appDesc', placeholder: '请输入', type: 'textarea', width: '100%' },
        { label: 'AccessKey', prop: 'accessKey', placeholder: '请输入', type: 'input', width: '50%' },
        { label: 'SecretKey', prop: 'secretKey', placeholder: '请输入', type: 'input', width: '50%' },

        { type: 'divider', width: '100%' },

        { label: '服务配置', prop: '', type: 'rowTitle', width: '100%' },

        { label: '服务地址', prop: 'serverUrl', placeholder: '请输入', type: 'input', width: '100%' },
        { label: '是否支持文件解析', prop: 'uploadFileFlag', placeholder: '请选择', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        { label: '是否支持深度思考', prop: 'deepThinkFlag', placeholder: '请选择', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        { label: '是否支持问题联想', prop: 'questionAssociateFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: '问题联想地址', prop: 'questionAssociateUrl', placeholder: '请输入', type: 'input', width: '80%' },
        { label: '是否支持联网搜索', prop: 'webSearchFlag', placeholder: '请选择', type: 'switch', width: '20%', activeValue: true, inactiveValue: false },
        { label: '联网搜索地址', prop: 'webSearchUrl', placeholder: '请输入', type: 'input', width: '80%' },

        { type: 'divider', width: '100%' },

        { label: '页面信息', prop: '', type: 'rowTitle', width: '100%' },

        { label: '欢迎语', prop: 'welcome', placeholder: '请输入', type: 'textarea', width: '100%' },
        { label: '是否展示在页面', prop: 'showKey', placeholder: '请输入', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        { label: '排序', prop: 'orderNum', placeholder: '请输入', type: 'inputNumber', width: '50%' },
        { label: '默认应用', prop: 'defaultKey', placeholder: '请选择', type: 'switch', width: '50%', activeValue: true, inactiveValue: false },
        { label: '应用图标', prop: 'showIcon', placeholder: '请输入', type: 'avatarUpload', width: '50%' },

    ],
    formData:{
        appName: undefined,
        appDesc: undefined,
        appid: undefined,
        defaultKey: undefined,
        accessKey: undefined,
        secretKey: undefined,
        serverUrl: undefined,
        uploadFileFlag: undefined,
        deepThinkFlag: undefined,
        deepThinkUrl: undefined,
        questionAssociateFlag: undefined,
        questionAssociateUrl: undefined,
        webSearchFlag: undefined,
        webSearchUrl: undefined,
        showKey: undefined,
        orderNum: undefined,
        showIcon: undefined,
    },
    /** 表单验证 */
    rulesRef: {
        appName: [{ required: true, message: '必填' }],
        accessKey: [{ required: true, message: '必填' }],
        secretKey: [{ required: true, message: '必填' }],
        appid: [{ required: true, message: '必填' }],
        serverUrl: [{ required: true, message: '必填' }],
    },
})
export default pageData