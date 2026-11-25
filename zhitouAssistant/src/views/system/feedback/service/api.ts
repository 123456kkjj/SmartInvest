import request from '@/utils/request'
/** 传入参数类型 , 必须要有注释 */
export interface ParamsType {
    pageNo: number,
    pageSize?: number,
    name?: string,
    username?: string
  }
/** 列表 */
export function page(params?:ParamsType){
    return request({
      url: '/chat/record/pageQuery',
      method: 'post',
      data: params,
    })
}
/** 列表 */
export function exportFile(params){
  return request({
    url: '/chat/record/export',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}
