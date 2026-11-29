import request from '@/utils/request'

/** 获取字典 */
export function getDict(data?:any){
  return request({
    url: `label/mark/submitMark?taskId=`+data.taskId,
    method: 'post',
  })
}
// /*获取菜单 */
// export async function menus(token?:any){
//   return request({
//       url: '/system/menus' ,
//       method: 'get'
//   });
// }
/** 菜单列表 */
export function menuFull (params?:any){
  return request({
    url: '/system/menu/list' ,
    method: 'get'
  })
}
//获取用户信息
export  function userInfo(token?:any): Promise<any> {
  return request({
   url: `/manage/sys/user/current`,
   method: 'get',
  })
}

//获取用户权限
export  function userRoles(id?:any): Promise<any> {
  return request({
   url: `/system/users/${id}/menus`,
   method: 'get',
  })
}

/** 修改密码*/
export function editPwsFun(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/user/updatePassword`,
    method: 'put',
    params: data
  })
}

/** 所属部门 */
export function postDepart(){
  return request({
    url: `/system/dept`,
    method: 'get',
  })
}

/** 所属部门 */
export function getOgrs(data){
  if(data.orgType == 1){
    return request({
      url: `/system/orgs/tree?orgType=${data.orgType}`,
      method: 'get',
    })
  } else if(data.orgType == 2){
    return request({
      url: `/system/orgs/tree?platformCode=${data.platformCode}&orgType=${data.orgType}`,
      method: 'get',
    })
  }
}

/**查询当前用户所属项目  */
export function projects(){
  return request({
    url: `/studio/projects/currentUser`,
    method: 'post',
  })
}


/* 查询行政区划列表 */
export function orgsList(data){
  //组织类型 orgType 1-业务分组:本平台   2-平台分组：外部平台 平台代码:platformCode orgType为2时必填
  if(data.orgType == 1){
    return request({
      url: `/system/orgs/list/${data}`,
      method: 'get',
    })
  } else if(data.orgType == 2){
    return request({
      url: `/system/orgs/list?platformCode=${data.platformCode}&orgType=${data.orgType}`,
      method: 'get',
    })
  }
}

/* 查询所有行政区划列表 */
export function orgsAllList(){
  return request({
    url: `/system/orgs/list`,
    method: 'get',
  })
}


/*查询所有用户名称*/
export function userNames(){
  return request({
    url: `/manage/sys/user/listAll`,
    method: 'GET',
  })
}

/* 获取权限信息 */
export function getPermissionInfo(params?:any){
  return request({
      url:`/auth/get-permission-info`,
      method:'GET',
  })
}

/*获取算法名称列表 */
export function AlgNameList(id?: any): Promise<any> {
  return request({
    url: `/scene/applications/getAlgNameList`,
    method: 'get',
  })
}
/*分页查询设备列表 */
export function DeviceList(sourceType?: any): Promise<any> {
  return request({
    url: `/scene/applications/getDeviceList`,
    method: 'post',
    data: sourceType
  })
}
/*根据数据来源获取服务名称列表 */
export function ServiceNameList(params?: any): Promise<any> {
  return request({
    url: `/scene/applications/getServiceNameList`,
    method: 'post',
    data:params
  })
}

/* 下载文件byte[] */
export function downloadFileByte(id?: any): Promise<any> {
  return request({
    url: `/file/files/${id}/bytes`,
    method: 'GET',
    responseType: 'blob'
  })
}
/* 查询文件详情 */
export function fileDetail(id?: any): Promise<any> {
  return request({
    url: `/file/files/${id}`,
    method: 'GET',
  })
}

/* getUploadId 分片上传地址 */
export function partUpload(params?: any): Promise<any> {
  return request({
    url: `/file/files/part/uploadId`,
    method: 'post',
    data:params
  })
}

/*分片上传合并文件 */
export function merge(id?: any): Promise<any> {
  return request({
    url: `/file/files/part/merge/${id}`,
    method: 'post',
  })
}

export function chunk(url?:any,params?: any,token?:any): Promise<any> {
  return request({
    url: url,
    method: 'put',
    data:params,
    headers:{
       'Content-Type': "application/octet-stream",
       token: token
    }
  })
}
//获取全部任务
export function tasks(id?: any): Promise<any> {
  return request({
    url: `scene/applications/task/listAll`,
    method: 'get',
  })
}
//获取全部服务
export function services(id?: any): Promise<any> {
  return request({
    url: `scene/algorithms/service/listAll`,
    method: 'get',
  })
}
/* 获取全部平台列表 */
export function platforms(params?: any): Promise<any> {
  return request({
    url: `scene/platformConfigs/getList`,
    method: 'POST',
    data: params
  })
}

/** 查询所有设备分组树 */
export function getDevicesOrg(params?:any): Promise<any> {
  return request({
    url: `scene/devices/getTree?displayDevice=`+params,
    method: 'get'
  })
}

/** 获取播放地址 */
export function videoUrl(id?:any): Promise<any> {
  return request({
    url: `scene/devices/play/${id}`,
    method: 'get'
  })
}

/* 获取用户报警信息 */
export function getUserMonitor(params?:any): Promise<any> {
  return request({
    url: `system/users/monitor?limit=${params}`,
    method: 'get'
  })
}
/* 查询服务状态 */
export function checkDeployAlgo(params?:any): Promise<any> {
  return request({
    url: `scene/algorithms/service/${params}/check`,
    method: 'get'
  })
}
/* 获取所有模型列表 */
export function modelListAll(params?:any): Promise<any> {
  return request({
    url: `chat/model/listAll`,
    method: 'get'
  })
}

/* 获取法务风控助手字典 */
export function getLawDict(id?:any): Promise<any> {
  return request({
    url: `chat/library/${id}/dataDict`,
    method: 'GET'
  })
}

//抛出异常至后台
export function throwError(data: any, operation = 'PC异常') {
  const d = JSON.stringify(data)
  //开发模式不需要上传报错
  const isDevEnv = process.env.NODE_ENV === 'development'
  if(isDevEnv){
    return
  }
  const params = {
    // ip: '--',
    // requestMethod: '--',
    // requestUri: '--',
    operation: operation,
    requestParams: d,
    requestTime: 0,
    status: 0,
    username: localStorage.getItem('username'),
  }
  // 使用相对路径，避免个人版静态页面部署在 /api/ 下时被解析成根路径 /viewLog。
  // 错误上报本身失败时不能再抛未处理 Promise，否则会触发全局 onunhandledrejection 递归上报。
  return request({
    url: 'viewLog',
    method: 'POST',
    data: params
  }).catch(() => {})
}