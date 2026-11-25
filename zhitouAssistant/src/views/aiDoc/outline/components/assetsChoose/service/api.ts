import request from '@/utils/request'

export function writeMaterialGetList(data?: any){
  return request({
    url: '/writeMaterial/getList',
    method: 'post',
    data,
  })
}
