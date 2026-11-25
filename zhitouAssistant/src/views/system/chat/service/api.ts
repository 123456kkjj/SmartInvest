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
      url: '/chat/model/pageQuery',
      method: 'post',
      data: params,
    })
}
/** 编辑 */
export function postEdit(params?:any): Promise<any> {
  return request({
    url: `/chat/model/${params.id}`,
    method: 'PUT',
    data: params,
  })
}

/** 新增 */
export function postAdd(params?:any): Promise<any> {
  return request({
    url: `/chat/model/`,
    method: 'POST',
    data: params,
  })
}

/** 查询角色*/
export function roles(): Promise<any> {
  return request({
    url: `/manage/sys/role`,
    method: 'get',
  })
}

/** 新增 */
export function deleteSimple(id, params?:any): Promise<any> {
  return request({
    url: `/chat/model/${id}`,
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

/** 更新用户角色*/
export function updateRoles(params?:any): Promise<any> {
  return request({
    url: `/system/users/${params.id}/roles?roleIds=${params.roleIds}`,
    method: 'put',
  })
}

/* 获取推荐问题 */
export function getFaq(id?:any): Promise<any> {
  return request({
    url: `/chat/model/faq/${id}`,
    method: 'GET',
  })
}

/* 保存推荐问题 */
export function updateFaq(params?:any): Promise<any> {
  return request({
    url: `/chat/model/faq/${params.id}`,
    method: 'POST',
    data: params.data
  })
}

/* 获取知识库上传模板 */
export function getUploadTemplate(): Promise<any> {
  return request({
    url: `/chat/library/importTemplate`,
    method: 'get',
    responseType: 'blob',
  })
}

/* 导入数据 */
export function uploadDatabase(data, modelId): Promise<any> {
  return request({
    url: `/chat/library/${modelId}/dataImport`,
    method: 'post',
    data,
  })
}


/* 获取默认知识库 */
export function getDefaultDatabase(id): Promise<any> {
  return request({
    url: `/chat/model/defaultLibrary/${id}`,
    method: 'get',
  })
}

/* 更新默认知识库 */
export function updateDefaultDatabase(params): Promise<any> {
  return request({
    url: `/chat/model/defaultLibrary/${params.modelId}`,
    method: 'put',
    data: params.libraries
  })
}