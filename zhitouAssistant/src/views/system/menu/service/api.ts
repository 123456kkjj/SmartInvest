import request from '@/utils/request'
/** 传入参数类型 , 必须要有注释 */
export interface ParamsType {
    page: number,
    limit?: number,
    name?: string,
    username?: string
  }
/** 列表 */
export function page(params?:any){
    return request({
      url: '/system/menu/list' ,
      method: 'get',
      params
    })
}
/** 详情 */
export function detail(params?:any): Promise<any> {
  return request({
    url: `/system/menu/get`,
    method: 'get',
    params
  })
}
/** 编辑 */
export function postEdit(params?:any): Promise<any> {
  return request({
    url: `/system/menu/update`,
    method: 'put',
    data: params,
  })
}

/** 新增 */
export function postAdd(params?:any): Promise<any> {
  return request({
    url: `/system/menu/create`,
    method: 'post',
    data: params,
  })
}

/** 删除菜单 */
export function deleteSimple(params?:any): Promise<any> {
  return request({
    url: `/system/menu/delete`,
    method: 'delete',
    params,
  })
}
