import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '主题', prop: 'title', placeholder: '请输入', type: 'input', width: '100%', iskeyup: true, },
        { label: '关键词', prop: 'keywords', placeholder: '请输入', type: 'inputArr', width: '100%', suffixBtn: true, suffixBtnTitle: 'AI生成', onSuffixBtnClick: () => {} },
    ],

    /** 表单验证 */
    rulesRef: {
        title: [{ required: true, message: '必填' }],
    },
})
export default pageData