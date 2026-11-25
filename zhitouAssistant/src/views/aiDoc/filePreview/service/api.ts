import request from '@/utils/request'

export function writeMaterialDetail(id?: any){
  return request({
    url: `/writeMaterial/${id}`,
    method: 'get',
  })
}