import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '分类', prop: 'subClassificationId', placeholder: '请输入', type: 'cascader', width: '100%', props: { emitPath: false },
            options: []
        },
        { label: '标题', prop: 'writeTitle', placeholder: '请输入', type: 'textarea', width: '100%', maxlength: 100, rows: 3, showWordLimit: true },
        // { label: '正文', prop: 'writeContent', placeholder: '请输入', type: 'richText', width: '100%', showWordLimit: true },
        { label: '正文', prop: 'writeContent', placeholder: '请输入', type: 'editorTinymce', width: '100%', docTitle: '文章', /* isExport: true  */},
    ],
    /** 表单验证 */
    rulesRef: {
        subClassificationId: [{ required: true, message: '必填' }],
        writeTitle: [{ required: true, message: '必填' }],
        writeContent: [{ required: true, message: '必填' }],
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
            { label: '标题', prop: 'writeTitle' },
            { label: '创建时间', prop: 'createTime', width: 180, isDateTime: true },
        ],
    },
})
export default pageData