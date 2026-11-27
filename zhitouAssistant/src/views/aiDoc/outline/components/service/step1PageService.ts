import modal from '@/utils/modal'
import { reactive } from 'vue'
import { templateDetail } from '@/agent/api'
import { ElMessageBox } from 'element-plus'

const zoomInCallback = async (row) => {
    // 这里可以添加放大图片的逻辑

    const data = await getTemplateDetail(row.value)
    if (!data) {
        ElMessageBox.alert('内容为空', '提示', {
            confirmButtonText: '确认',
            callback: (action) => {
            },
        })
        
        return
    }

    modal({
        title: row.label,
        data: data,
        component: () => import('@/components/gRichTextView/index.vue'),
    })
}
const getTemplateDetail = async (id) => {
    return await templateDetail(id).then((res: any) => {
        if (res.code === 200) {
            return res?.data?.templateContent
        }

        return ''
    })
}

const pageData = reactive({
    form: [
        { label: '分类', prop: 'category', placeholder: '请输入', type: 'custom-checkbox', width: '100%', gridNumber: 4, size: 'medium', borderShow: true, checkboxType: 'radio', 
            options: []
        },
        { label: '类型', prop: 'scene', placeholder: '请输入', type: 'custom-checkbox', width: '100%', borderShow: true, checkboxType: 'radio', 
            options: []
        },
        { label: '模板', prop: 'templateId', placeholder: '请输入', type: 'picture-checkbox', width: '100%', borderShow: true, checkboxType: 'radio', zoomInCallback: zoomInCallback,
            options: []
        },
    ],

    /** 表单验证 */
    rulesRef: {
        category: [{ required: true, message: '必填' }],
        scene: [{ required: true, message: '必填' }],
        // templateId: [{ required: true, message: '必填' }],
    },
})

export default pageData