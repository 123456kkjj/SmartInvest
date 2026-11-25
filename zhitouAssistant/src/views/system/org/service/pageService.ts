import { reactive } from "vue";
const pageData = reactive({
    formData: {
        orgType:undefined,
        orgName:undefined,
        parentCode:undefined,
        orgCode:undefined,
        orderNum:0,
        remark:undefined,
        parentName:undefined,
        id:undefined
    },
    form: [
        { label: '组织名称', prop: 'orgName', placeholder: '请输入', type: 'input' },
        { label: '上级代码', prop: 'parentCode', placeholder: '请输入', type: 'tree', dict: 'orgTree', parlabel: 'parentName',nodeKey:'orgCode',
        defaultProps: {
            children: 'children',
            label: 'orgName',
            value:'orgCode'
        }, 
         isTree: true },
        { label: '组织代码', prop: 'orgCode', placeholder: '请输入', type: 'input' },
        { label: '组织类型', prop: 'orgType', type: 'select', dict: 'org_type', width: '120px' ,valueType:'int'},
        { label: '排序', prop: 'orderNum', placeholder: '请输入', type: 'inputNumber' ,maxLength:3},
        { label: '描述', prop: 'remark', placeholder: '请输入', type: 'textarea' },
        { label: '', prop: 'id', type: 'hide', },
    ],
    rulesRef: {
        orgCode: [{ required: true, message: '请输入' }],
        orgName: [{ required: true, message: '请输入' }],
        orgType: [{ required: true, message: '请选择' }],
    },
})
export default pageData