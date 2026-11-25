import request from '@/utils/request';

// 发送信息
export function wudaoSendMsg(data?: any) {
  return request({
    url: "/app/wd/chat/sendMsg",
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
// 会话列表
export function wudaoChatList(data?: any) {
  return request({
    url: `/app/wd/chat/conversationList`,
    method: "post",
    data,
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
//删除会话
export function wudaoDeleteChat(data?: any) {
  return request({
    url: `/app/wd/chat/deleteConversation`,
    method: "post",
    data,
  });
}
// 获取推荐问
export function wudaoGetRecommendQuestion(data?: any) {
  return request({
    url: `/app/wd/chat/getRecommendQuestion`,
    method: "post",
    data,
  });
}
// 添加评价
export function wudaoAddComment(data?: any) {
  return request({
    url: `/app/wd/chat/comment/add`,
    method: "post",
    data,
  });
}
export function wudaoGetDefaultConfig(data?: any) {
  return request({
    url: `/wudao/config/getDefaultConfig`,
    method: "post",
    data,
  });
}
export function wdConfigDefault(params?: any) {
  return request({
    url: `/app/wd/config/default`,
    method: "get",
    params,
  });
}
export function getModelList(){
  return request({
      url:'/chat/model/list',
      method:'get'
  })
}
export function getHistoryRecord(modelId?:any){
  return request({
      url:`/chat/record/historyList/${modelId}`,
      method:'get'
  })
}
export function getHistoryRecordForBot(params?: any){
  return request({
      url:`/chat/record/historyListForBot`,
      method:'get',
      params,
  })
}
export function getHistoryDetail(chatNo?:any){
  return request({
      url:`/chat/record/historyDetail/${chatNo}`,
      method:'get'
  })
}
export function botDetail(id?:any){
  return request({
      url:`/chat/bot/${id}/detail`,
      method:'get'
  })
}

export function questionChat(data?:any){
  return request({
      url:'/chat/record/question',
      method:'post',
      data
  })
}
/* 新版聊天接口（非推流类型） */
export function questionNewChat(data?:any){
  return request({
      url:'/chat/qa/http',
      method:'post',
      data
  })
}
//删除历史对话
export function deleteObj(id?:any){
  return request({
      url:`chat/record/chatNo/${id}`,
      method:'delete',
  })
}
//联想提问
export function associateWord(data?:any){
  return request({
      url:'/chat/record/keyword',
      method:'post',
      data
  })
}
/* 反馈点踩 */
export function feedbackDislike(data?:any){
  return request({
      url:`/chat/record/feedback/${data.id}/dislike`,
      method:'post',
      data
  })
}
/* 反馈点赞 */
export function feedbackLike(id?:any){
  return request({
      url:`/chat/record/feedback/${id}/like`,
      method:'post',
      data: id
  })
}
export function disConnectSSE(clientId?:any){
  return request({
      url:`/sse/disconnect/${clientId}`,
      method:'get',
  })
}
export function stopChat(dataId: any){
  return request({
      url:`/chat/qa/stop/${dataId}`,
      method:'post',
  })
}
export function botListAll(params?: any){
  return request({
      url:`/chat/bot/list`,
      method:'get',
      params,
  })
}
export function createChat(data?: any) {
  return request({
    url: "/wudao/createChat",
    method: "post",
    data,
  });
}



