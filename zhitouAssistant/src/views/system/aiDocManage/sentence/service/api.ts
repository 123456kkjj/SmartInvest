import request from '@/utils/request'

export function sentenceClassification(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/classification/pageQuery`,
    method: 'post',
    data,
  })
}
export function sentenceClassificationAdd(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/classification`,
    method: 'post',
    data,
  })
}
export function sentenceClassificationEdit(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/classification/${data.subClassificationId}`,
    method: 'put',
    data,
  })
}
export function sentenceClassificationDel(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/classification/${id}`,
    method: 'delete',
    params,
  })
}
export function sentencePageQuery(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/pageQuery`,
    method: 'post',
    data,
  })
}
export function sentenceDelete(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/${id}`,
    method: 'delete',
    data,
  })
}
export function sentenceEdit(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/${data.id}`,
    method: 'put',
    data,
  })
}
export function sentenceAdd(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence`,
    method: 'post',
    data,
  })
}
export function sentenceClassificationTree(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/sentence/classification/tree`,
    method: 'get',
    data,
  })
}
export function downTemplate(){
  return request({
      url: `/manage/sys/sentence/downTemplate`,
      method: 'GET',
      responseType: 'blob',
  })
}
