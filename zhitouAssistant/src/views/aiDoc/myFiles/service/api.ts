import request from '@/utils/request'

export function docPageQuery(data?: any){
  return request({
    url: '/write/doc/pageQuery',
    method: 'post',
    data,
  })
}
export function docSave(data?: any){
  return request({
    url: '/write/ai/docSave',
    method: 'post',
    data,
  })
}
export function docDetail(id){
  return request({
    url: `/write/doc/${id}`,
    method: 'get',
  })
}
export function docDelete(id){
  return request({
    url: `/write/doc/${id}`,
    method: 'delete',
  })
}
export function batchDelete(data){
  return request({
    url: `/write/doc/batchDelete`,
    method: 'delete',
    data,
  })
}
