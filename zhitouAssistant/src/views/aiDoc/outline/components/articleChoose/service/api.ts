import request from '@/utils/request'

export function articlePageQuery(data?: any){
  return request({
    url: '/write/article/pageQuery',
    method: 'post',
    data,
  })
}
