/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-08-01 09:36:08
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-08 13:57:10
 * @FilePath: \zhitouAssistant\src\views\aiDoc\template\service\pageService.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */

import { reactive } from 'vue'
import modal from '@/utils/modal'
import { getTemplateContent, templateEditContent, getTemplateContentByFileId, templateEditContentByFileId } from './api'
import { ElMessage } from 'element-plus'
const handleFileClickCallback = async (file) => {
    const detailApi = file.templateId ? getTemplateContent : getTemplateContentByFileId
    const saveApi = file.templateId ? templateEditContent : templateEditContentByFileId
    const res = await detailApi(file.templateId || file.id)
    if (res.code !== 200) {
        ElMessage.warning(res.msg)
        return
    }
    console.log('===file===', file)
    console.log('===res.data===', res.data)
    modal({
        title: `编辑：${res.data?.fileInfo?.originalName}`,
        data: res.data?.templateContent,
        fileInfo: res.data?.fileInfo,
        className: 'my-drawer-template',
        // component: () =>import("@/views/components/editor/dialogEdit.vue"),
        // component: () =>import("../component/dialogEdit.vue"),
        component: () =>import("../component/add.vue"),
        submit: async ({ data, handleClose }) => {
            //const content = file.templateId ? data.content : {templateContent : data.content}
            const res2 = await saveApi(file.templateId || file.id, { templateContent : data})
            if (res2.code === 200) {
                ElMessage.success('保存成功')
                handleClose()
            }
            else {
                ElMessage.warning(res2.msg)
            }
        }
    })
}
const pageData = reactive({
    query: {
      pageNo: 1,
      pageSize: 10,
      keyword: undefined,
      classificationId: undefined,
      subClassificationId: undefined,
    },
    tableData: {
         list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '名称', prop: 'templateName' },
            // { label: '一级分类', prop: 'classificationName' },
            // { label: '二级分类', prop: 'subClassificationName' },
            // { label: '模板数量', prop: 'subClassificationName' },
            { label: '创建时间', prop: 'createTime', width: 180, isDateTime: true },
        ],
    },
    // 上传文件参数
    form: [
        // handleFileClickCallback: handleFileClickCallback 先去掉编辑
        { label: '名称', prop: 'templateName', placeholder: '请输入', type: 'input', width: '100%' },
        // { label: '分类', prop: 'subClassificationId', placeholder: '请选择', type: 'cascader', width: '100%', props: { emitPath: false },
        //     options: []
        // },
        //  { label: '分类', prop: 'subClassificationId', placeholder: '请选择', type: 'cascader', width: '100%', props: { multiple: true, emitPath: false },
        //     options: []
        // },
        { label: '上传文件', prop: 'fileList', placeholder: '请上传', type: 'analysisUpload', width: '100%', action: '/manage/sys/template/saveByFile', accept: '.doc, .docx, .pdf, .txt, .png, .jpg, .jpeg, .gif, .bmp, .webp', showFileList: false, showFileCard: true, limit: 3, shadowText: '编辑',  },
        { label: '缩略图', prop: 'previewPicUrl', placeholder: '请上传', type: 'avatarUpload', width: '100%', showWordLimit: true },
    ],
    /** 表单验证 */
    rulesRef: {
        templateName: [{ required: true, message: '必填' }],
        // subClassificationId: [{ required: true, message: '必填' }],
        fileList: [{ required: true, message: '必填' }],
        previewPicUrl: [{ required: false, message: '必填' }],
    },
})
export default pageData