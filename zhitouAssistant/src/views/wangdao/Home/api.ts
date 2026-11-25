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
     url: `/auth/captcha?key=`+key,
     method: 'get',
     responseType: 'blob'
    })
}
