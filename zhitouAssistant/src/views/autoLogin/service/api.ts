import request from '@/utils/request';
export function hubLogin(data?:any): Promise<any> {
    return request({
        url: `/hubLogin`,
        method: 'post',
        data,
    })
}