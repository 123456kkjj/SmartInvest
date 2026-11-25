import { align, fontFamilies, fontSize, lineHeights } from '@/assets/js/tinyEditorBaseConfig'
import { reactive } from 'vue'

const pageData = reactive({
    columns: [
        { 
            prop: 'type', 
            label: '类型', 
            type: 'el-text',
        },
        { 
            prop: 'font_family', 
            label: '字体', 
            type: 'el-select',
            attrs: { placeholder: '请选择' },
            options: fontFamilies,
        },
        { 
            prop: 'font_size', 
            label: '字号', 
            type: 'el-select',
            attrs: { placeholder: '请选择' },
            options: fontSize,
        },
        { 
            prop: 'alignment', 
            label: '对齐', 
            type: 'el-select',
            attrs: { placeholder: '请选择' },
            options: align,
        },
        { 
            prop: 'paragraph_spacing', 
            label: '段距', 
            type: 'el-select',
            attrs: { placeholder: '请选择', clearable: true, },
            options: [
                { label: '段前距 12磅', value: 'before-12pt'},
                { label: '段前距 16磅', value: 'before-16pt'},
                { label: '段前距 20磅', value: 'before-20pt'},
                { label: '段前距 24磅', value: 'before-24pt'},
                { label: '段前距 28磅', value: 'before-28pt'},

                { label: '段后距 12磅', value: 'after-12pt'},
                { label: '段后距 16磅', value: 'after-16pt'},
                { label: '段后距 20磅', value: 'after-20pt'},
                { label: '段后距 24磅', value: 'after-24pt'},
                { label: '段后距 28磅', value: 'after-28pt'},
                
                { label: '段前后距 12磅', value: '12pt' },
                { label: '段前后距 16磅', value: '16pt' },
                { label: '段前后距 20磅', value: '20pt' },
                { label: '段前后距 24磅', value: '24pt' },
                { label: '段前后距 28磅', value: '28pt' },

            ],
        },
        { 
            prop: 'line_spacing', 
            label: '行距', 
            type: 'el-select',
            attrs: { placeholder: '请选择' },
            options: lineHeights,
        },
        { 
            prop: 'indentation', 
            label: '缩进2个字符', 
            type: 'el-switch',
            attrs: { placeholder: '请选择' },
            width: 100,
        },
        { 
            prop: 'bold', 
            label: '粗体', 
            type: 'el-switch',
            attrs: { placeholder: '请选择' },
            width: 80,
        },
        { 
            prop: 'color', 
            label: '字体颜色', 
            type: 'el-color-picker',
            attrs: { placeholder: '请选择' },
            width: 80,
        },
    ]
})
export default pageData