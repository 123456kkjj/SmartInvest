import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '原文内容', prop: 'text', placeholder: '请输入', type: 'textarea', width: '100%', rows: 6 },
        { label: '灵感金句类型', prop: 'subClassificationIds', placeholder: '请选择', type: 'cascader', width: '100%', options: [], props: { multiple: true, emitPath: false }, },
    ],
    leaderForm: [
        { label: '原文内容', prop: 'text', placeholder: '请输入', type: 'textarea', width: '100%', rows: 6 },
        { label: '灵感金句类型', prop: 'subClassificationIds', placeholder: '请选择', type: 'cascader', width: '100%', options: [], props: { multiple: true, emitPath: false }, },
        { label: '领导场景', prop: 'leaderScene', placeholder: '请选择', type: 'input', width: '100%' },
    ],

    /** 表单验证 */
    rulesRef: {
        text: [{ required: true, message: '必填' }],
    },
})
export default pageData