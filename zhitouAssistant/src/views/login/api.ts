import request from '@/utils/request';
import qs from 'qs'
export  function accountLogin(data?: any): Promise<any> {
    return request({
        url: '/login',
        method: 'post',
        data
    });
}

export  function getUserInfo(token?:any): Promise<any> {
    return request({
     url: `/admin/user/front/info?token=`+token,
     method: 'get',
    })
}

export  function getCode(key?:any): Promise<any> {
    return request({
     url: `/captcha?key=`+key,
     method: 'get',
     responseType: 'blob'
    })
}

/* 平台登陆 */
export function copLogin(data?:any){
    return request({
        url:`/copLogin`,
        method:'POST',
        data: data
    })
}
export function appLogin(data?:any){
    return request({
        url:`/appLogin`,
        method:'POST',
        data: data
    })
}
export function oaLogin(data?:any){
    return request({
        url:`/oaLogin`,
        method:'POST',
        data: data
    })
}
export function sysConfigItems(params?:any){
    return request({
        url:`/sys-config/items`,
        method:'get',
        params,
    })
}
export function loginSlide(params?:any){
    return request({
        url:`/slide`,
        method:'get',
        params,
    })
}