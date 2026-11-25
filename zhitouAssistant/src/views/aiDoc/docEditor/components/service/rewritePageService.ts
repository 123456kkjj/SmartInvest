import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '原文内容', prop: 'text', placeholder: '请输入需要改写的内容', type: 'textarea', width: '100%', rows: 6, },
        // { label: '改写要求', prop: 'requirements', placeholder: '罗列改写要求，如：将xxx替换成xxx，重点强调xxx，新增xxx部分', type: 'textarea', width: '100%', rows: 6 },
        { label: '长度要求（单选）', prop: 'length', placeholder: '请输入', type: 'custom-checkbox', width: '100%', size: 'mini', checkboxType: 'radio', 
            options: [
                { label: '尽量保持', value: '尽量保持', },
                { label: '尽量精简', value: '尽量精简', },
                { label: '尽量扩写', value: '尽量扩写', },
            ]
        },
    ],

    /** 表单验证 */
    rulesRef: {
        text: [{ required: true, message: '必填' }],
    },
})
export default pageData