import request from '@/utils/request'
export function page(params){
    return request({
        url:'/manage/sys/loginLog/pageQuery',
        method:'post',
        data:params
    })
}