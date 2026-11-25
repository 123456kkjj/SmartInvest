import { reactive } from 'vue'

const pageData = reactive({
    searchForm: [
        { label: '文件名', prop: 'fileName', placeholder: '请输入', type: 'input' },
    ],
    newFolderRulesRef: {
        folderName: [{ required: true, message: '必填' }],
    },
    query: {
        pageNo: 1,
        pageSize: 10,
        fileName: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '文件名称', prop: 'nodeName' },
            { label: '状态', prop: 'indexStatus', width: 160, },
            { label: '大小', prop: 'nodeSize', width: 120, },
            { label: '创建人', prop: 'username', width: 140, },
            { label: '创建时间', prop: 'createTime', width: 180, },
        ],
    },
})
export default pageData
