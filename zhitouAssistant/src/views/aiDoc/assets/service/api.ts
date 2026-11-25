import request from '@/utils/request'

export function writeMaterialGetList(data?: any){
  return request({
    url: '/writeMaterial/getList',
    method: 'post',
    data,
  })
}
export function writeMaterialCreateFolder(data?: any){
  return request({
    url: '/writeMaterial/createFolder',
    method: 'post',
    data,
  })
}
export function uplpoadFiles(data?: any){
  return request({
    url: '/writeMaterial/upload',
    method: 'post',
    data,
  })
}
export function uploadFileAndFolder(data?: any){
  return request({
    url: '/writeMaterial/uploadFileAndFolder',
    method: 'post',
    data,
  })
}
export function getExistFile(data?: any){
  return request({
    url: '/writeMaterial/existFile',
    method: 'post',
    data,
  })
}
export function getExistFolder(data?: any){
  return request({
    url: '/writeMaterial/existFolder',
    method: 'post',
    data,
  })
}
export function writeMaterialDel(data?: any){
  return request({
    url: '/writeMaterial/del',
    method: 'delete',
    data,
  })
}
export function writeLebelList(params?: any){
  return request({
    url: '/writeLebel/list',
    method: 'get',
    params,
  })
}
export function writeLebelGetLebels(materialId, params?: any){
  return request({
    url: `/writeLebel/getLebels/${materialId}`,
    method: 'post',
    params,
  })
}
export function updateWriteLabel(data?: any){
  return request({
    url: `/writeMaterial/updateWriteLabel`,
    method: 'post',
    data,
  })
}
