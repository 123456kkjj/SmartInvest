import { reactive } from 'vue'
const pageData = reactive({
    searchForm: [
        { label: '账号', prop: 'username', placeholder: '请输入', type: 'input' },
        { label: '姓名', prop: 'name', placeholder: '请输入', type: 'input' },
    ],
    form1: [
        { label: '', prop: 'id', type: 'hide', },
        { label: '上级菜单', prop: 'parentId', placeholder: '请输入', type: 'tree', dict: 'menuTreeDataRoot', valueType: 'int', isTree: true , parlabel: 'parentName',
            defaultProps: {
                children: 'children',
                label: 'name',
                value:'id'
            },
        },
        { label: '菜单名称', prop: 'name', placeholder: '请输入', type: 'input'},
        { label: '菜单类型', prop: 'type', placeholder: '请输入', type: 'select', dict: 'system_menu_type', valueType: 'int'  },
        { label: '图标', prop: 'icon', placeholder: '请输入', type: 'iconSelect', maxLength: 30, modelShow: true, },
        { label: '路由地址', prop: 'url', placeholder: '请输入', type: 'input', },

        { label: '排序', prop: 'sort', placeholder: '请输入', type: 'inputNumber', min: '-1000', step: 1, precision: 0, },
        { label: '状态', prop: 'status', placeholder: '请输入', type: 'radio', dict: 'common_status', valueType: 'int' },
        { label: '是否显示', prop: 'visible', placeholder: '请选择', type: 'radio', dict:'system_boolean', valueType: 'int' },
    ],
    form2: [
        { label: '', prop: 'id', type: 'hide', },
        { label: '上级菜单', prop: 'parentId', placeholder: '请输入', type: 'tree', dict: 'menuTreeDataRoot', valueType: 'int', isTree: true , parlabel: 'parentName', 
            defaultProps: {
                children: 'children',
                label: 'name',
                value:'id'
            },
        },
        { label: '菜单名称', prop: 'name', placeholder: '请输入', type: 'input'},
        { label: '菜单类型', prop: 'type', placeholder: '请输入', type: 'select', dict: 'system_menu_type', valueType: 'int'  },
        { label: '图标', prop: 'icon', placeholder: '请输入', type: 'iconSelect', maxLength: 30, modelShow: true, },
        { label: '路由地址', prop: 'url', placeholder: '请输入', type: 'input', },

        // { label: '组件路径', prop: 'component', placeholder: '请输入', type: 'input', },
        // { label: '组件名称', prop: 'componentName', placeholder: '请输入', type: 'input', },
        { label: '权限标识', prop: 'permission', placeholder: '请输入', type: 'input', },

        { label: '排序', prop: 'sort', placeholder: '请输入', type: 'inputNumber', min: '-1000', step: 1, precision: 0, },
        { label: '状态', prop: 'status', placeholder: '请输入', type: 'radio', dict: 'common_status', valueType: 'int' },
        { label: '是否显示', prop: 'visible', placeholder: '请选择', type: 'radio', dict:'system_boolean', valueType: 'int' },
    ],
    form3: [
        { label: '', prop: 'id', type: 'hide', },
        { label: '上级菜单', prop: 'parentId', placeholder: '请输入', type: 'tree', dict: 'menuTreeDataRoot', valueType: 'int', isTree: true , parlabel: 'parentName',
            defaultProps: {
                children: 'children',
                label: 'name',
                value:'id'
            },
        },
        { label: '菜单名称', prop: 'name', placeholder: '请输入', type: 'input'},
        { label: '菜单类型', prop: 'type', placeholder: '请输入', type: 'select', dict: 'system_menu_type', valueType: 'int'  },
        { label: '权限标识', prop: 'permission', placeholder: '请输入', type: 'input', },

        { label: '排序', prop: 'sort', placeholder: '请输入', type: 'inputNumber', min: '-1000', step: 1, precision: 0, },
        { label: '状态', prop: 'status', placeholder: '请输入', type: 'radio', dict: 'common_status', valueType: 'int' },
    ],
    formData: {},
    /** 表单验证 */
    rulesRef1: {
        parentId: [{ required: true, message: '请选择上级菜单' }],
        name: [{ required: true, message: '请输入菜单名称' }],
        type: [{ required: true, message: '请输入菜单类型' }],
        url: [{ required: true, message: '请输入路由地址' }],
        sort: [{ required: true, message: '请输入排序' }],
        status: [{ required: true, message: '请选择状态' }],
    },
    rulesRef2: {
        parentId: [{ required: true, message: '请选择上级菜单' }],
        name: [{ required: true, message: '请输入菜单名称' }],
        type: [{ required: true, message: '请输入菜单类型' }],
        url: [{ required: true, message: '请输入路由地址' }],
        sort: [{ required: true, message: '请输入排序' }],
        status: [{ required: true, message: '请选择状态' }],
    },
    rulesRef3: {
        parentId: [{ required: true, message: '请选择上级菜单' }],
        name: [{ required: true, message: '请输入菜单名称' }],
        type: [{ required: true, message: '请输入菜单类型' }],
        sort: [{ required: true, message: '请输入排序' }],
        status: [{ required: true, message: '请选择状态' }],
    },
    query: {
        page: 1,
        limit: 20,
        name: '',
        username: '',
        orderBy: 'crtTime_DESC',
    },
    queryBtn: {
        pageNum: 1,
        pageSize: 20,
        menuName: '',
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '名称', prop: 'menuName' },
            { label: '编码', prop: 'perms' },
            { label: '请求地址', prop: 'path' },
            { label: '描述', prop: 'remark' },
        ],
    },
    formBtnData: {},
    formBtn: [
        { label: '', prop: 'id', type: 'hide', },
        { label: '名称', prop: 'menuName', placeholder: '请输入', type: 'input',maxLength:20 },
        { label: '编码', prop: 'perms', placeholder: '请输入', type: 'input',maxLength:50 },
        { label: '请求地址', prop: 'path', placeholder: '请输入', type: 'input',maxLength:255 },
        { label: '描述', prop: 'remark', placeholder: '请输入', type: 'input', },
    ],
    /** 表单验证 */
    rulesBtnRef: {
        menuName: [{ required: true, message: '请输入' }],
        perms: [{ required: true, message: '请输入' }],
    },

})
export default pageData