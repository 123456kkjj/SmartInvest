import request from '@/utils/request'
/** 传入参数类型 , 必须要有注释 */
export interface ParamsType {
    pageNo: number,
    pageSize?: number,
    name?: string,
    username?: string
  }
/** 列表 */
export function page(params?:any){
    return request({
      url: '/manage/sys/config/page',
      method: 'post',
      data: params,
    })
}
/** 编辑 */
export function postEdit(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/config/${params.id}`,
    method: 'PUT',
    data: params,
  })
}

/** 新增 */
export function postAdd(params?:any): Promise<any> {
  return request({
    url: '/manage/sys/config',
    method: 'post',
    data: params,
  })
}

/** 删除 */
export function deleteSimple(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/config/${id}`,
    method: 'DELETE',
  })
}