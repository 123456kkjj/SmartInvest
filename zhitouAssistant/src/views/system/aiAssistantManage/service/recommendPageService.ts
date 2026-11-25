import { reactive } from 'vue'

const pageData = reactive({
    formBase: [
        { label: '启用推荐问题', prop: 'recommendQuestionFlag', placeholder: '请输入', type: 'switch', width: '100%', activeValue: true, inactiveValue: false  },
    ],
    formConfig: [
        { label: '配置方式', prop: 'recommendQuestionType', placeholder: '请输入', type: 'radio', dict: 'wangdao_recommend_type', valueType: 'int', width: '100%' },
    ],
    formManual: [
        { label: '问题', prop: 'recommendQuestionList', placeholder: '请选择', type: 'inputArr',  width: '100%' },
    ],
    formService: [
        { label: '服务地址', prop: 'recommendQuestionUrl', placeholder: '请输入', type: 'input', width: '100%' },
    ],
    /** 表单验证 */
    rulesRef: {
        recommendQuestionList: [{ required: true, message: '必填' }],
        recommendQuestionUrl: [{ required: true, message: '必填' }],
    },
})
export default pageData