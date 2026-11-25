/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-08 14:28:43
 * @FilePath: \zhitouAssistant\src\views\aiDoc\template\service\api.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import request from '@/utils/request'


// 获取模板库分类列表
export function templateClassTypeTree(){
  return request({
    url: `/write/template/classification/tree`,
    method: 'get',
  })
}

// 分页查询模板库
export function templatePageQuery(data?: any){
  return request({
    // url: '/write/template/pageQuery',
    url: '/manage/sys/template/pageQuery',
    method: 'post',
    data,
  })
}
// 查询模板详情
export function templateDetail(id) {
  return request({
    url: `/write/template/${id}`,
    method: 'get',
  })
}
// 删除模板
export function templateDelete(id?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/${id}`,
    method: 'delete',
  })
}
//上传模板文件
export function templateAdd(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template`,
    method: 'post',
    data,
  })
}
export function templateEdit(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/${id}`,
    method: 'put',
    data,
  })
}

export function templateEditContent(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/${id}/content`,
    method: 'put',
    data,
  })
}
export function templateClassificationTree(data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/classification/tree`,
    method: 'get',
    data,
  })
}
export function getTemplateContent(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/detail/${id}`,
    method: 'get',
    params,
  })
}
export function getTemplateContentByFileId(id, params?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/file/${id}`,
    method: 'get',
    params,
  })
}
export function templateEditContentByFileId(id, data?:any): Promise<any> {
  return request({
    url: `/manage/sys/template/file/${id}`,
    method: 'put',
    data,
  })
}
