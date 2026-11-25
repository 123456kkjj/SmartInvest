import request from '@/utils/request'
export function articleClassification(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/classification/pageQuery`,
    method: 'post',
    data,
  })
}
export function articleClassificationAdd(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/classification`,
    method: 'post',
    data,
  })
}





export function templateQuery(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification/pageQuery`,
    method: 'post',
    data,
  })
}
export function templateClassificationAdd(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification`,
    method: 'post',
    data,
  })
}
export function templateClassificationEdit(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification/${data.subClassificationId}`,
    method: 'put',
    data,
  })
}
export function templateClassificationDelete(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification/${id}`,
    method: 'delete',
  })
}
export function templatePageQuery(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/pageQuery`,
    method: 'post',
    data,
  })
}
export function templateDelete(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/${id}`,
    method: 'delete',
  })
}
export function templateClassificationTree(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification/tree`,
    method: 'get',
    data,
  })
}
export function templateDetail(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/detail/${id}`,
    method: 'get',
  })
}
export function templateAdd(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template`,
    method: 'post',
    data,
  })
}
export function templateEdit(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/${id}`,
    method: 'put',
    data,
  })
}

export function templateEditContent(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/${id}/content`,
    method: 'put',
    data,
  })
}
export function getTemplateContent(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/detail/${id}`,
    method: 'get',
    params,
  })
}
export function sysTemplateCategoryDel(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification`,
    method: 'delete',
    data,
  })
}
export function sysTemplateDel(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template`,
    method: 'delete',
    data,
  })
}

