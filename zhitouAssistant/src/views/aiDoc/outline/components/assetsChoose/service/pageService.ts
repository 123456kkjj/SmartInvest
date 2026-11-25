import { reactive } from 'vue'

const pageData = reactive({
    searchForm: [
        { label: '文件名称', prop: 'fileName', placeholder: '请输入', type: 'input' },
    ],
    tableData: {
        list: [],
        total: 0,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '文件名称', prop: 'fileName' },
            { label: '标签', prop: 'labelName', width: 140, },
            { label: '状态', prop: 'materialStatus', width: 100, dict: 'material_status', isInt: true, },
            { label: '大小', prop: 'materialSize', width: 100, },
            { label: '创建人', prop: 'username', width: 140, },
            { label: '创建时间', prop: 'createTime', width: 180, },
        ],
    },
})
export default pageData