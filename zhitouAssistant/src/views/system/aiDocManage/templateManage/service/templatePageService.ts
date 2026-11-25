import modal from '@/utils/modal'
import { reactive } from 'vue'
import { getTemplateContent, templateEditContent } from './api'
import { ElMessage } from 'element-plus'


const saveTemplate = async (id, data) => {
    const d = {
        templateContent: data
    }
    return await templateEditContent(id, d).then(res => {
        return res
    })
}

const pageData = reactive({
    searchForm: [
        { label: "分类", prop: "subClassificationId", placeholder: "请选择", type: "cascader", props: { multiple: false, emitPath: false }, options: [] },
        { label: "模板名称", prop: "keyword", placeholder: "请输入", type: "input", },
    ],
    form: [
        { label: '模板名称', prop: 'templateName', placeholder: '请输入', type: 'input', width: '100%' },
        { label: '分类', prop: 'subClassificationId', placeholder: '请选择', type: 'cascader', width: '100%', props: { multiple: true, emitPath: false },
            options: []
        },
        { label: '上传模版', prop: 'fileList', placeholder: '请上传', type: 'analysisUpload', width: '100%', action: '/manage/sys/template/saveByFile', accept: '.doc, .docx, .pdf, .txt, .png, .jpg, .jpeg, .gif, .bmp, .webp', showFileList: false, showFileCard: true, limit: 1, shadowText: '编辑', handleFileClickCallback: undefined },
    ],
    /** 表单验证 */
    rulesRef: {
        templateName: [{ required: true, message: '必填' }],
        subClassificationId: [{ required: true, message: '必填' }],
        fileList: [{ required: true, message: '必填' }],
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '模板名称', prop: 'templateName', width: 400 },
            { label: '分类', prop: 'subClassificationName' },
            { label: '创建时间', prop: 'createTime', width: 180, isDateTime: true },
        ],
    },
})
export default pageData