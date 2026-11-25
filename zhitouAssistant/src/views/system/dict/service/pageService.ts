import { reactive } from 'vue'
const pageData = reactive({

    searchForm: [
        { label: '字典编码', prop: 'dictCode', placeholder: '请输入', type: 'input' },
        { label: '字典名称', prop: 'dictName', placeholder: '请输入', type: 'input' },
        { label: '字典项名称', prop: 'itemName', placeholder: '请输入', type: 'input' },
        { label: '字典项值', prop: 'itemValue', placeholder: '请输入', type: 'input', maxLength: 10000 },
    ],
    form: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '字典编码', prop: 'dictCode', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '字典名称', prop: 'dictName', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '字典项名称', prop: 'itemName', placeholder: '请输入', type: 'input', width: '49%' },
        { label: '字典项值', prop: 'itemValue', placeholder: '请输入', type: 'input',  width: '49%', maxLength: 10000, },
        { label: '顺序号', prop: 'orderNum', placeholder: '请输入', type: 'inputNumber', width: '49%' },
        { label: '颜色', prop: 'color', type: 'color-picker', width: '49%' },
        { label: '备注', prop: 'remark', placeholder: '请输入', type: 'textarea',  width: '98%' },
    ],
    formData:{},
    /** 表单验证 */
    rulesRef: {
        dictCode: [{ required: true, message: '请输入' }],
        dictName: [{ required: true, message: '请输入' }],
        name: [{ required: true, message: '请输入' }],
        itemName: [{ required: true, message: '请输入' }],
        itemValue: [{ required: true, message: '请输入' }],
        orderNum: [{ required: true, message: '请输入' }],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        dictCode: undefined,
        dictName: undefined,
        itemValue: undefined,
        itemName: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '字典编码', prop: 'dictCode' },
            { label: '字典名称', prop: 'dictName' },
            { label: '字典项名称', prop: 'itemName' },
            { label: '字典项值', prop: 'itemValue' },
            { label: '顺序号', prop: 'orderNum', width: 100, },
            { label: '颜色', prop: 'color' },
            { label: '备注', prop: 'remark' },
        ],
    }

})
export default pageData