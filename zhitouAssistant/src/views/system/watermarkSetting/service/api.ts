import request from "@/utils/request";

export function setWatermark(params: any): Promise<any> {
    return request({
      url: '/manage/sys/watermark/setting',
      method: 'post',
      data: params
    });
}
export function getWatermark(): Promise<any> {
    return request({
      url: '/manage/sys/watermark/getSetting',
      method: 'get',
    });
}  