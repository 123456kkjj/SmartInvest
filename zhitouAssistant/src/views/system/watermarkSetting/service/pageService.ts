import { reactive } from "vue";

const pageData = reactive({
    chooseType: 2,
    formData: {
        type: 1,
        text: '',
        fontSize: 0,
        color: '',
        opacity: 1
    },
    rules: {
        type: { required: true, message: '请选择类型'},
        text: { required: true, message: '请输入内容'},
        fontSize: { required: true, message: '请输入字号'},
        color: { required: true, message: '请输入颜色', },
        opacity: { type: 'number', required: true, message: '请正确范围的透明度[0,1]',min: 0, max: 1},
    }
})
export default pageData