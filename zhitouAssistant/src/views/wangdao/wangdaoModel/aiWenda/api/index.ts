import request from "@/utils/request";

//历史记录
export function historyPageQuery(data?: any) {
  return request({
    url: "chat/record/pageQuery ",
    method: "post",
    data,
  });
}
//删除历史记录
export function deleteRecordId(id: number) {
  return request({
    url: `chat/record/id/${id} `,
    method: "delete",
  });
}
//查看历史对话项
export function historyDetailChatNo(chatNo?: string) {
  return request({
    url: `/chat/record/historyDetail/${chatNo}`,
    method: "get",
  });
}
