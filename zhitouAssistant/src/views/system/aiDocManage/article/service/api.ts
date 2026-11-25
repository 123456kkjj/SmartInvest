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
export function articleClassificationEdit(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/classification/${data.subClassificationId}`,
    method: 'put',
    data,
  })
}
export function articleClassificationDelete(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/classification/${id}`,
    method: 'delete',
  })
}
export function articlePageQuery(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/pageQuery`,
    method: 'post',
    data,
  })
}
export function articleAdd(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article`,
    method: 'post',
    data,
  })
}
export function articleClassificationTree(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/classification/tree`,
    method: 'get',
    data,
  })
}
export function articleEdit(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/${data.id}`,
    method: 'put',
    data,
  })
}
export function articleDelete(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/${id}`,
    method: 'delete',
  })
}
export function articleDetail(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/article/${id}`,
    method: 'get',
  })
}
