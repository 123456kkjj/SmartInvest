import request from "@/utils/request";

export function docSave(data?: any) {
    return request({
      url: `/write/ai/docSave`,
      method: "post",
      data,
    });
  }
  