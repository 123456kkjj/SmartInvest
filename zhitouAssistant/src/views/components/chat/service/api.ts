import request from '@/utils/request'

export function aiStop(writeId?: any){
  return request({
    url: `write/ai/stop/${writeId}`,
    method: 'post',
  })
}
