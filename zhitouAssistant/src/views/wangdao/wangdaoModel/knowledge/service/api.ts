import request from '@/utils/request'
/** 用户列表 */
export function page(params?: any){
    return request({
      url: '/chat/library/pageQuery',
      method: 'post',
      data: params,
    })
}
export function generateImportTemplate(){
    return request({
        url: `/chat/library/importTemplate`,
        method: 'GET',
        responseType: 'blob',
    })
}