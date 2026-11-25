import request from '@/utils/request'
/** 传入参数类型 , 必须要有注释 */
export interface ParamsType {
    pageNo: number,
    pageSize?: number,
    name?: string,
    username?: string
  }
/** 用户列表 */
export function page(params?:ParamsType){
    return request({
      url: '/manage/sys/user/pageQuery',
      method: 'post',
      data: params,
    })
}
/** 编辑 */
export function postEdit(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/${params.id}/updateSysUser`,
    method: 'put',
    data: params,
  })
}

/** 新增 */
export function postAdd(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/insertSysUser`,
    method: 'post',
    data: params,
  })
}

/** 新增 */
export function deleteSimple(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/deleteSysUser`,
    method: 'DELETE',
    data: params,
  })
}

/** 修改密码 */
export function editPw(params?:any): Promise<any> {
  return request({
    url: `/system/users/${params.id}/password?password=`+params.password,
    method: 'put',

  })
}

// 查看用户密码
export function getUserPassword(params){
  return request({
    url:`/manage/sys/user/${params.id}/viewPassword`,
    method:'get'
  })
}
// 重置用户密码
export function resetUserPassword(params){
  return request({
    url:`/manage/sys/user/${params.id}/resetPassword?password=`+params.password,
    method:'put'
  })
}

/** 查询用户角色*/
export function roles(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/${id}/roles`,
    method: 'get',

  })
}

/** 更新用户角色*/
export function updateRoles(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/${params.id}/roles?roleIds=${params.roleIds}`,
    method: 'put',
  })
}

/** 查询用户模型权限*/
export function getUserModels(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/${id}/models`,
    method: 'get',
  })
}

/** 更新用户模型权限*/
export function updateUsreModels(params?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/${params.userId}/models`,
    method: 'post',
    data: params
  })
}

/** 全部角色*/
export function roleList(params): Promise<any> {
  return request({
    url: `/manage/sys/role`,
    method: 'get',
    params,
  })
}
export function updateUserRole(data: any): Promise<any> {
  return request({
    url: `/manage/sys/user/roleList`,
    method: 'post',
    data,
  })
}
export function userRoleList(id, params?: any): Promise<any> {
  return request({
    url: `/manage/sys/user/roleList/${id}`,
    method: 'get',
    params,
  })
}
export function exportUsers(params){
  return request({
    url: '/manage/sys/user/exportData',
    method: 'post',
    data: params,
    responseType: 'blob'
  })
}
