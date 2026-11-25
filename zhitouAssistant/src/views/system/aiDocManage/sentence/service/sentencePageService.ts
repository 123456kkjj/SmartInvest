import { reactive } from 'vue'

const pageData = reactive({
    form: [
        { label: '标签', prop: 'subClassificationIds', placeholder: '请输入', type: 'cascader', width: '100%', props: { multiple: true, emitPath: false },
            options: []
        },
        { label: '金句内容', prop: 'sentenceContent', placeholder: '请输入', type: 'textarea', width: '100%', maxlength: 100, rows: 3, showWordLimit: true },
    ],
    leaderForm: [
        { label: '标签', prop: 'subClassificationIds', placeholder: '请输入', type: 'cascader', width: '100%', props: { multiple: true, emitPath: false }, options: []},
        { label: '金句场景', prop: 'sentenceScene', placeholder: '请输入', type: 'input', width: '100%' },
        { label: '领导人', prop: 'leaderName', placeholder: '请输入', type: 'input', width: '100%' },
        { label: '金句内容', prop: 'sentenceContent', placeholder: '请输入', type: 'textarea', width: '100%', maxlength: 100, rows: 3, showWordLimit: true },
    ],
    /** 表单验证 */
    rulesRef: {
        subClassificationIds: [{ required: true, message: '必填' }],
        sentenceScene: [{ required: true, message: '必填' }],
        leaderName: [{ required: true, message: '必填' }],
        sentenceContent: [{ required: true, message: '必填' }],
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
            { label: '标签', prop: 'sentenceClassificationList' },
            { label: '金句', prop: 'sentenceContent' },
            { label: '创建时间', prop: 'createTime', width: 180, isDateTime: true },
        ],
    },
})
export default pageData