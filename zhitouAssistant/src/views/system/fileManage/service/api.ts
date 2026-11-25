import request from '@/utils/request'
/** 传入参数类型 , 必须要有注释 */
export interface ParamsType {
    pageNo: number,
    pageSize?: number,
    name?: string,
    username?: string
  }
/** 列表 */
export function filesGetByIdList(params?:any){
    return request({
      url: '/manage/sys/files/pageQuery',
      method: 'post',
      data: params,
    })
}
/** 删除 */
export function deleteSimple(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/files/${id}`,
    method: 'DELETE',
  })
}