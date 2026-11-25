import request from '@/utils/request'

/** 用户列表 */
export function botPageQuery(data?: any){
    return request({
      url: '/chat/bot/pageQuery',
      method: 'post',
      data,
    })
}
/** 编辑 */
export function botEdit(params?:any): Promise<any> {
  return request({
    url: `/chat/bot/${params.id}`,
    method: 'PUT',
    data: params,
  })
}

/** 新增 */
export function botAdd(params?:any): Promise<any> {
  return request({
    url: `/chat/bot`,
    method: 'POST',
    data: params,
  })
}
export function botRemove(id, params?:any): Promise<any> {
  return request({
    url: `/chat/bot/${id}/remove`,
    method: 'DELETE',
    params,
  })
}