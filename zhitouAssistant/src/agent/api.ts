/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-09-01 16:01:38
 * @FilePath: \zhitouAssistant\src\views\aiDoc\outline\components\service\api.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
import request from '@/utils/request';
import { axiosWithHeaders } from '@/utils/header'
import { DifyWriteApiKey } from './apiKeys'
export function templateClassificationTree(params?: any){
    return request({
        url:'/write/template/classification/tree',
        method:'get',
        params,
    })
}
export function summary(data?: any){
    return request({
        url:'/write/ai/summary',
        method:'post',
        data,
    })
}
export function outline(data?: any){
    return request({
        url:'/write/ai/outline',
        method:'post',
        data,
    })
}
export function writeArticle(data?: any){
    return request({
        url:'/write/ai/article',
        method:'post',
        data,
    })
}
export function templatePageQuery(data?: any){
    return request({
        url:'/write/template/pageQuery',
        method:'post',
        data,
    })
}
export function templateDetail(id, params?: any){
    return request({
        url: `/write/template/${id}`,
        method:'get',
        params,
    })
}
/***-----获取智能体模块的接口开始-----***/
// 获取模型基本配置信息
export function wdConfigDefault(params?: any) {
  return request({
    url: `/app/wd/config/default`,
    method: "get",
    params,
  });
}
//会话详情
export function wudaoChatDetail(data?: any) {
  return request({
    url: `/app/wd/chat/chatDetail`,
    method: "post",
    data,
  });
}
// 停止会话
export function wudaoChatStop(data?: any) {
  return request({
    url: `/app/wd/chat/stopConversation`,
    method: "post",
    data,
  });
}
//删除会话
export function wudaoDeleteChat(data?: any) {
  return request({
    url: `/app/wd/chat/deleteConversation`,
    method: "post",
    data,
  });
}
// 获取智能体模型分页查询
export function configPageQuery(data?: any) {
  return request({
    url: `/app/wd/config/pageQuery`,
    method: "post",
    data,
  });
}
/***-----获取智能体模块的接口结束-----***/

/***-----智能体应用元信息：已去 Dify 化，不再请求 /v1/info，本地返回应用名-----***/
// 应用名用于对话链路的 user 标识与页面展示，集中在此配置，避免散落硬编码
const AGENT_APP_NAMES: Record<string, string> = {
  outline: '大纲生成',
  bid: '标书解析',
  keyExtract: '关键信息提取',
  write: '标书智写',
  polish: 'AI润色',
  check: 'AI校对',
  require: '要求提取',
  step: '大纲分段',
  tow: '大纲与要求',
  content: '标书内容生成',
}
// 保留页面原模型数据结构，未由本地元信息提供的字段使用空值
const agentInfo = (appName: string) =>
  Promise.resolve({ data: { id: '', welcome: '', name: AGENT_APP_NAMES[appName], description: '' } })

//获取大纲应用基本信息（大纲生成应用）
export function outlineAgentInfo(_data?: any) {
  return agentInfo('outline')
}
//招标文件解析应用基本信息
export function bidAgentInfo(_data?: any) {
  return agentInfo('bid')
}
//关键信息提取应用基本信息
export function keyAgentInfo(_data?: any) {
  return agentInfo('keyExtract')
}
//标书智写应用基本信息
export function writeAgentInfo(_data?: any) {
  return agentInfo('write')
}
//AI润色应用基本信息
export function polishAgentInfo(_data?: any) {
  return agentInfo('polish')
}
//AI校对应用基本信息
export function checkAgentInfo(_data?: any) {
  return agentInfo('check')
}
//上传文件到指定 Dify 应用（文件 id 与应用的 apiKey 对应）
export function uploadDifyFile(file: any, apiKey: string) {
  const formData = new FormData();
  formData.append('file', file);
  return axiosWithHeaders({
    headers:{Authorization:apiKey,'Content-Type': 'multipart/form-data'},
    url: `/v1/files/upload`,
    method: "post",
    data: formData,
  });
}
//要求
export function requireAgentInfo(_data?: any) {
  return agentInfo('require')
}
//获取分布工作流基本信息
export function stepAgentInfo(_data?: any) {
  return agentInfo('step')
}
//要求和大纲工作流
export function towAgentInfo(_data?: any) {
  return agentInfo('tow')
}
//标书内容工作流
export function contentAgentInfo(_data?: any) {
  return agentInfo('content')
}
//执行工作流
export function runWorkflow(data?: any) {
  return axiosWithHeaders({
    url: `v1/workflows/run`,
    method: "post",
    data,
  });
}
//dify-停止会话
export function toStop(data?: any) {
  console.log('dify-停止会话');
  
  return axiosWithHeaders({
    headers:{Authorization:DifyWriteApiKey,'Content-Type': 'application/json'},
    url: `/v1/chat-messages/${data.taskId}/stop`,
    method: "post",
    data: data || {} // 确保请求体存在，即使为空对象
  });
}
//获取会话历史消息
export function getHistoryMes(data?: any) {
  return axiosWithHeaders({
    headers:{Authorization:DifyWriteApiKey},
    url: `v1/messages?user=${data.user}&conversation_id=${data.conversation_id}`,
    method: "get",
    data,
  });
}
//获取会话列表
export function getHistoryList(data?: any) {
  return axiosWithHeaders({
    headers:{Authorization:DifyWriteApiKey},
    url: `v1/conversations?user=${data.user}&limit=${data.limit}`,
    method: "get",
    data,
  });
}
//获取对话变量
export function getVariables(data?: any) {
  return axiosWithHeaders({
    headers:{Authorization:DifyWriteApiKey},
    url: `v1/conversations/${data.conversation_id}/variables?user=${data.user}`,
    method: "get",
    data,
  });
}
/***-----获取智能体模块的dify接口结束-----***/
// 招标文件-投标文件模板抽取：上传招标文件，返回抽取出的投标文件模板（MinIO 文件信息）
// 返回 data: { fileId: 文件id(MinIO), fileName: 文件名(按源文件重命名.docx), fileUrl: 文件URL, fullUrl: 文件完整地址 }
export function extractBidTemplate(file: File | Blob) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('startKeyword', '')
  formData.append('endKeyword', '')
  return request({
    url: '/write/doc/extractBidTemplate',
    method: 'post',
    data: formData,
  })
}
