import request from '@/utils/request'

export function getModelConfigList(): Promise<any> {
  return request({ url: '/agent/model-config/list', method: 'get' })
}

export function getModelConfigDetail(id: number): Promise<any> {
  return request({ url: `/agent/model-config/${id}`, method: 'get' })
}

export function addModelConfig(data: any): Promise<any> {
  return request({ url: '/agent/model-config', method: 'post', data })
}

export function editModelConfig(id: number, data: any): Promise<any> {
  return request({ url: `/agent/model-config/${id}`, method: 'put', data })
}

export function removeModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/model-config/${id}`, method: 'delete' })
}

export function enableModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/model-config/${id}/enable`, method: 'put' })
}

export function disableModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/model-config/${id}/disable`, method: 'put' })
}

export function testModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/model-config/${id}/test`, method: 'post' })
}
