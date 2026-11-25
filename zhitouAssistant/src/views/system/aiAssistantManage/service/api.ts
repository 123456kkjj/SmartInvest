import request from "@/utils/request";

// 添加配置信息
export function wudaoConfigAdd(data?: any) {
  return request({
    url: "/wudao/config/add",
    method: "post",
    data,
  });
}
// 编辑配置信息
export function wudaoConfigEdit(data?: any) {
  return request({
    url: "/wudao/config/edit",
    method: "post",
    data,
  });
}
// 推荐问配置
export function configRecommendQuestion(data?: any) {
  return request({
    url: "/wudao/config/configRecommendQuestion",
    method: "post",
    data,
  });
}
// 分页获取配置信息列表
export function wudaoConfigGetByPage(data?: any) {
  return request({
    url: "/wudao/config/getByPage",
    method: "post",
    data,
  });
}
// 删除配置信息



export function wdConfigPageQuery(data?: any) {
  return request({
    url: "/app/wd/config/pageQuery",
    method: "post",
    data,
  });
}
export function wdConfigAdd(data?: any) {
  return request({
    url: "/app/wd/config",
    method: "post",
    data,
  });
}
export function wdConfigEdit(data?: any) {
  return request({
    url: `/app/wd/config/${data.id}`,
    method: "put",
    data,
  });
}
export function wdConfigDetail(id?: any) {
  return request({
    url: `/app/wd/config/${id}/detail`,
    method: "get",
  });
}
export function getRecommendQuestionConfig(configId?: any) {
  return request({
    url: `/app/wd/config/getRecommendQuestionConfig/${configId}`,
    method: "get",
  });
}
export function saveRecommendQuestionConfig(data?: any) {
  return request({
    url: `/app/wd/config/saveRecommendQuestionConfig`,
    method: "post",
    data,
  });
}
export function configDelete(id?: any) {
  return request({
    url: `/app/wd/config/${id}/remove`,
    method: "delete",
  });
}

