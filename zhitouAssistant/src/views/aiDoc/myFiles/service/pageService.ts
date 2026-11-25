/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-07-08 13:22:47
 * @FilePath: \zhitouAssistant\src\views\aiDoc\myFiles\service\pageService.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import { reactive } from 'vue'

const pageData = reactive({
    searchForm: [
        { label: '标书名称', prop: 'title', placeholder: '请输入', type: 'input' },
    ],
    form: [
        { label: '标书名称', prop: 'title', placeholder: '请输入', type: 'input', width: '100%' },
    ],
    rulesRef: {
        title: [{ required: true, message: '必填' }],
    },
    query: {
        pageNo: 1,
        pageSize: 10,
        title: '',
    },
    tableData: {
        list: [],
        total: 0,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '标书名称', prop: 'title' },
            { label: '字符数', prop: 'words', width: 140, },
            { label: '创建时间', prop: 'createTime', width: 200, },
        ],
    },
})
export default pageData