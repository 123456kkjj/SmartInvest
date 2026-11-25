import { reactive } from "vue";
interface Tree {
    id: number
    label: string
    children?: Tree[]
}
const pageData = reactive({
    formData: {
    },
    form: [
        { label: '部门名称', prop: 'deptName', placeholder: '请输入', type: 'input'},
        { label: '上级部门', prop: 'pid', placeholder: '请输入', type: 'tree', dict: 'deptTree',parlabel:'pdeptName',
        isTree:true,
        defaultProps: {
            children: 'children',
            label: 'deptName',
            value: 'id',
        }    
    },
    { label: '部门电话', prop: 'phone', placeholder: '请输入', type: 'input'},
    { label: '邮件', prop: 'email', placeholder: '请输入', type: 'input'},
    { label: '联系人', prop: 'contact', placeholder: '请输入', type: 'input'},
    { label: '负责人', prop: 'personInCharge', placeholder: '请输入', type: 'input'},
    { label: '排序', prop: 'orderNum', placeholder: '请输入', type: 'inputNumber',maxLength:3},
    { label: '描述', prop: 'remark', placeholder: '请输入', type: 'textarea'},
    { label: '', prop: 'id', type: 'hide', },
    ],
    rulesRef: {
        deptName: [{ required: true, message: '请输入' }],
        path: [{ required: true, message: '请输入' }],
        menuName: [{ required: true, message: '请输入' }],
        deptCode: [{ required: true, message: '请输入' }],
        component: [{ required: true, message: '请输入' }],
        orderNum: [{ required: true, message: '请输入' }]
    },
})
export default pageData