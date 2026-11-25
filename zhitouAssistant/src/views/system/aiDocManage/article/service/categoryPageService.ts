import { reactive } from 'vue'

const pageData = reactive({
    formAdd: [
        { label: '一级分类', prop: 'classificationName', placeholder: '请输入', type: 'input', width: '100%' },
        { label: '二级分类', prop: 'subClassificationName', placeholder: '请输入', type: 'input', width: '100%' },
    ],
    /** 表单验证 */
    rulesRef: {
        classificationName: [{ required: true, message: '必填' }],
        subClassificationName: [{ required: true, message: '必填' }],
    },
    query: {
        pageNo: 1,
        pageSize: 10,
        chineseName: undefined,
        username: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '一级分类', prop: 'classificationName' },
            { label: '二级分类', prop: 'subClassificationName' },
            { label: '创建时间', prop: 'createTime', width: 180, isDateTime: true },
        ],
    },
})
export default pageData