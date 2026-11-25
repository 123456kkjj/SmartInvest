import { reactive } from 'vue'
const pageData = reactive({

    searchForm: [
        { label: '参数编码', prop: 'paramCode', placeholder: '请输入', type: 'input' },
        { label: '参数值', prop: 'paramValue', placeholder: '请输入', type: 'input' },
        { label: '参数类型', prop: 'paramType', placeholder: '请输入', type: 'select', dict: 'system_dict_param_type', },
        // { label: '状态', prop: 'status', placeholder: '请输入', type: 'select', dict: 'system_dict_status', },
    ],
    form: [
        { label: '', prop: 'id', type: 'hide', width: '100%' },
        { label: '参数编码', prop: 'paramCode', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '参数值', prop: 'paramValue', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '参数类型', prop: 'paramType', placeholder: '请选择', type: 'select', width: '98%', valueType: 'int', dict: 'system_dict_param_type', },
        // { label: '状态', prop: 'status', placeholder: '请选择', type: 'switch', width: '98%', activeValue: 0, inactiveValue: 1 },
        // { label: '版本', prop: 'version', placeholder: '请输入', type: 'input', width: '98%' },
        { label: '备注', prop: 'remark', placeholder: '请输入', type: 'input', width: '98%' },
    ],
    formData:{},
    /** 表单验证 */
    rulesRef: {
        paramCode: [{ required: true, message: '请输入' }],
        paramValue: [{ required: true, message: '请输入' }],
        paramType: [{ required: true, message: '请输入' }],
    },
    query: {
        pageNo: 1,
        pageSize: 20,
        paramCode: undefined,
        paramValue: undefined,
        paramType: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '参数编码', prop: 'paramCode' },
            { label: '参数值', prop: 'paramValue' },
            { label: '参数类型', prop: 'paramType', width: 120, dict: 'system_dict_param_type' },
            // { label: '状态', prop: 'status', width: 120, dict: 'system_dict_status' },
            // { label: '版本', prop: 'version', width: 120, },
            { label: '备注', prop: 'remark', width: 240, },
        ],
    }

})
export default pageData