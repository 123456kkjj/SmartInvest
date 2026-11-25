import { reactive } from 'vue'

const pageData = reactive({
    searchForm: [
        { label: '文件名称', prop: 'title', placeholder: '请输入', type: 'input' },
    ],
    searchTypeForm: [
        { label: '一级分类', prop: 'style', placeholder: '请选择', type: 'line-checkbox', width: '100%', size: 'medium', checkboxType: 'radio',
            options: [
                { label: '全部', value: '全部', },
                { label: '正式', value: '正式', },
                { label: '通俗', value: '通俗', },
                { label: '幽默', value: '幽默', },
                { label: '专业', value: '专业', },
                { label: '亲切', value: '亲切', },
                { label: '活泼', value: '活泼', },
            ]
        },
        { label: '二级分类', prop: 'style', placeholder: '请选择', type: 'line-checkbox', width: '100%', size: 'medium', checkboxType: 'radio',
            options: [
                { label: '全部', value: '全部', },
                { label: '正式', value: '正式', },
                { label: '通俗', value: '通俗', },
                { label: '幽默', value: '幽默', },
                { label: '专业', value: '专业', },
                { label: '亲切', value: '亲切', },
                { label: '活泼', value: '活泼', },
            ]
        },
    ],
    form: [
        { label: '标签', prop: 'title', placeholder: '请输入', type: 'inputTag', width: '100%' },
    ],
    rulesRef: {
        title: [{ required: true, message: '必填' }],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        title: '',
    },
    tableData: {
        list: [],
        total: 0,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '文件名称', prop: 'title' },
            { label: '标签', prop: 'words', width: 140, },
            { label: '状态', prop: 'words', width: 140, },
            { label: '大小', prop: 'words', width: 140, },
            { label: '创建人', prop: 'words', width: 140, },
            { label: '创建时间', prop: 'createTime', width: 200, },
        ],
    },
})
export default pageData