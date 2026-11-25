import request from '@/utils/request'

/** 列表 */
export function page(params?:any){
    return request({
      url: '/write/proofread/pageQuery',
      method: 'post',
      data: params,
    })
}
/** 编辑 */
export function postEdit(params?:any): Promise<any> {
  return request({
    url: `/write/proofread/${params.id}`,
    method: 'PUT',
    data: params,
  })
}

/** 新增 */
export function postAdd(params?:any): Promise<any> {
  return request({
    url: '/write/proofread',
    method: 'post',
    data: params,
  })
}

/** 删除 */
export function deleteSimple(id?:any): Promise<any> {
  return request({
    url: `/write/proofread/${id}`,
    method: 'DELETE',
  })
}