import request from '@/utils/request'

export function getEmbeddingModelConfigList(): Promise<any> {
  return request({ url: '/agent/embedding-model-config/list', method: 'get' })
}

export function getEmbeddingModelConfigDetail(id: number): Promise<any> {
  return request({ url: `/agent/embedding-model-config/${id}`, method: 'get' })
}

export function addEmbeddingModelConfig(data: any): Promise<any> {
  return request({ url: '/agent/embedding-model-config', method: 'post', data })
}

export function editEmbeddingModelConfig(id: number, data: any): Promise<any> {
  return request({ url: `/agent/embedding-model-config/${id}`, method: 'put', data })
}

export function removeEmbeddingModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/embedding-model-config/${id}`, method: 'delete' })
}

export function enableEmbeddingModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/embedding-model-config/${id}/enable`, method: 'put' })
}

export function disableEmbeddingModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/embedding-model-config/${id}/disable`, method: 'put' })
}

export function testEmbeddingModelConfig(id: number): Promise<any> {
  return request({ url: `/agent/embedding-model-config/${id}/test`, method: 'post' })
}
