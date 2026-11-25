import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '原文内容', prop: 'text', placeholder: '请输入需要续写的内容', type: 'textarea', width: '100%', rows: 6, },
        // { label: '续写要求', prop: 'requirements', placeholder: '请输入续写要求，如：您希望续写的方向与重点', type: 'textarea', width: '100%', rows: 6 },
    ],

    /** 表单验证 */
    rulesRef: {
        text: [{ required: true, message: '必填' }],
    },
})
export default pageData