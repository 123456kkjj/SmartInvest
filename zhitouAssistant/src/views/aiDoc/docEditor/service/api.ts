
import request from "@/utils/request";
export function stopWrite(writeId?: any) {
  return request({
    url: `/write/ai/stop/${writeId}`,
    method: "post",
  });
}
export function getArticleDetail(docId?: any) {
  return request({
    url: `/write/doc/${docId}`,
    method: "get",
  });
}
// 按文件 id 获取投标文件模板（第1步 extractBidTemplate 抽取的 docx），返回文件流
export function getBidTemplateFile(fileId?: any) {
  return request({
    url: `/write/doc/bidTemplate/${fileId}`,
    method: "get",
    responseType: "blob",
  });
}
export function createEmptyArticle(data?: any) {
  return request({
    url: `/write/template/doc`,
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
//停止会话
export function stopConversation(data?: any) {
  return request({
    url: `/app/wd/chat/stopConversation`,
    method: "post",
    data,
  });
}

