import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '原文内容', prop: 'yuanwen', placeholder: '请输入原文内容', type: 'textarea', width: '100%', rows: 6, },
        { label: '灵感要求', prop: 'text', placeholder: '请输入', type: 'textarea', width: '100%', rows: 6 },
    ],

    /** 表单验证 */
    rulesRef: {
        yuanwen: [{ required: true, message: '必填' }],
    },
})
export default pageData