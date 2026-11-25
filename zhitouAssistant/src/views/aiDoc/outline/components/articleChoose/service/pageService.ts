import { reactive } from 'vue'

const pageData = reactive({
    searchForm: [
        { label: '范文内容', prop: 'keyword', placeholder: '请输入', type: 'input' },
    ],
    tableData: {
        list: [],
        total: 0,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '范文标题', prop: 'writeTitle' },
            { label: '标签', prop: 'labelName', width: 200, },
        ],
    },
})
export default pageData