import request from '@/utils/request'
/** 列表 */
export function page(params?:any){
    return request({
      url: '/manage/sys/operationLog/pageQuery',
      method: 'post',
      data: params,
    })
}