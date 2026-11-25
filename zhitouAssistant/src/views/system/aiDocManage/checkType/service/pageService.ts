import { reactive } from 'vue'
const pageData = reactive({

    searchForm: [
        { label: '类型名称', prop: 'name', placeholder: '请输入', type: 'input' },
    ],
    form: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '类型名称', prop: 'name', placeholder: '请输入', type: 'input', },
        {
            label: '类型', prop: 'type', placeholder: '请输入', type: 'custom-checkbox', checkboxType: 'radio',
            options: [
                { label: '普通', value: 0, },
                { label: '敏感', value: 1, },
            ]
        },
        { label: '关键词', prop: 'keywords', placeholder: '请输入，不同关键词以英文逗号,隔开', type: 'textarea', rows: 6 },
    ],
    formData: {},
    /** 表单验证 */
    rulesRef: {
        name: [{ required: true, message: '请输入' }],
        type: [{ required: true, message: '请输入' }],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        name: undefined,
        type: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '类型名称', prop: 'name' },
            { label: '类型值', prop: 'type' },
            { label: '关键词', prop: 'keywords' },
            { label: '创建时间', prop: 'createTime', width: 160 },
        ],
    }

})
export default pageData