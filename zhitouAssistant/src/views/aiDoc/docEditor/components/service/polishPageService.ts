import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '润色内容', prop: 'text', placeholder: '请输入需要润色的内容', type: 'textarea', width: '100%', rows: 6, maxlength: 2000, 'show-word-limit': true },
        { label: '优化方向（多选）', prop: 'requirements', placeholder: '请输入', type: 'custom-checkbox', width: '100%', size: 'mini', activeBold: true, showCustomInput: false, customInputPlaceholder: '自定义输入',
            options: [
                { label: '通顺表达', value: '通顺表达', },
                { label: '增强感情', value: '增强感情', },
                { label: '增强说服力', value: '增强说服力', },
                { label: '提升文采', value: '提升文采', },
                { label: '增加细节', value: '增加细节', },
                { label: '增加权威', value: '增加权威', },
            ]
        },
        { label: '语言风格（多选）', prop: 'style', placeholder: '请输入', type: 'custom-checkbox', width: '100%', size: 'mini', activeBold: true, showCustomInput: false, customInputPlaceholder: '自定义输入',
            options: [
                { label: '正式', value: '正式', },
                { label: '通俗', value: '通俗', },
                { label: '幽默', value: '幽默', },
                { label: '专业', value: '专业', },
                { label: '亲切', value: '亲切', },
                { label: '活泼', value: '活泼', },
            ]
        },
        { label: '长度要求（单选）', prop: 'length', placeholder: '请输入', type: 'custom-checkbox', width: '100%', size: 'mini', activeBold: true, checkboxType: 'radio', 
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