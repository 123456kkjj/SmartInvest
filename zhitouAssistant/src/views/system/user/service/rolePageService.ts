import { reactive } from 'vue'
const pageData = reactive({
    formEdit: [
        { label: '', prop: 'userId', type: 'hide', width: '100%' },
        { label: '角色：', prop: 'roleIds', placeholder: '请选择', type: 'checkbox', options: [], valueIsInt: true, width: '100%', showCheckAll: false, },
    ],
    formData:{
        userId: undefined,
        roleIds: [],
    },
    /** 表单验证 */
    rulesRef: {
        nickName: [{ required: true, message: '必填' }],
    },

})
export default pageData