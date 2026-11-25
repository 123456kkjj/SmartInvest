import request from '@/utils/request'
/** 传入参数类型 , 必须要有注释 */
export interface ParamsType {
    pageNo: number,
    pageSize?: number,
    name?: string,
    username?: string
  }
/** 用户列表 */
export function roleList(data?:ParamsType){
    return request({
      url: '/manage/sys/role/pageQuery',
      method: 'post',
      data,
    })
}
export function addRole(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role`,
    method: 'post',
    data: params
  })
}
export function editRole(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/${params.id}`,
    method: 'put',
    data: params
  })
}
export function assignRoleMenu(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/menuList`,
    method: 'POST',
    data: params,
  })
}
export function roleMenu(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/menuTree/${id}`,
    method: 'get',
    params,
  })
}
export function roleDetail(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/${id}`,
    method: 'get',
    params,
  })
}
export function roleDel(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/${id}`,
    method: 'delete',
    params,
  })
}
export function updateStatus(id, status, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/updateStatus/${id}/${status}`,
    method: 'put',
    params,
  })
}
// 模型列表
export function botListAll(params?:any): Promise<any> {
  return request({
    url: `/chat/bot/listAll`,
    method: 'get',
    params,
  })
}
// 助手列表
export function modelListAll(params?:any): Promise<any> {
  return request({
    url: `/chat/model/listAll`,
    method: 'get',
    params,
  })
}
export function wdConfigList(params?:any): Promise<any> {
  return request({
    url: `/app/wd/config/simpleList`,
    method: 'get',
    params,
  })
}
export function roleAppAuth(roleId, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/appAuth/${roleId}`,
    method: 'get',
    params,
  })
}
export function roleSaveAppAuth(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/role/saveAppAuth`,
    method: 'post',
    data,
  })
}
