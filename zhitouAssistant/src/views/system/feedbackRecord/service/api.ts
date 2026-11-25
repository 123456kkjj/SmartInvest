import request from '@/utils/request'
// 获取意见反馈数据
export function page(params){
    return request({
        url:'/usage/feedback/pageQuery',
        method:'post',
        data:params
    })
}
// 修改处理结果
export function handleResult(id){
    return request({
        url:`/usage/feedback/${id}`,
        method:'put'
    })
}
// 删除意见反馈
export function delFeedback(id){
    return request({
        url:`/usage/feedback/${id}`,
        method:'delete'
    })
}
