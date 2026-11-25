import { reactive } from 'vue'
const pageData = reactive({
    searchForm: [
        { label: '操作用户', prop: 'username'},
        { label: '时间范围', prop: 'dateTime', placeholder: '请选择', type: 'date-time-range' },
    ],
    query: {
        pageNo: 1,
        pageSize: 10,
        ip: undefined,
        operation: '讯飞语音合成调用记录',
        requestUri: undefined,
        requestMethod: undefined,
        username: undefined,
        dateTime: undefined,
        startTime: undefined,
        endTime: undefined,
    },
    tableData: {
        list: [],
        total: 0,
        current: 1,
        limit: 10,
        loading: false,
        TableHead: [ /** 表头 */
            { label: '讯飞账户appId', prop: 'appId', },
            { label: '调用次数', prop: 'times', },
            { label: '播音员', prop: 'voiceName', dict: 'xf_set_audio_name', showDictValue: true, },
            { label: '播放速度（1-100）', prop: 'speed', },
            { label: '下一音频提前间隔（ms）', prop: 'nextPlayTimeGap', },
            { label: '操作用户', prop: 'username', width: '100' },
            { label: '创建时间', prop: 'updateTime', width: '180' },
        ],
    }

})
export default pageData