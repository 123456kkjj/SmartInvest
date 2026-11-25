import request from '@/utils/request';

/* 组织详情 */
export function detail(params?:any): Promise<any> {
    return request({
        url: `/system/orgs/${params}`,
        method: 'get'
    })
}

export function addOrgs(params?: any): Promise<any> {
    return request({
        url: 'system/orgs',
        data: params,
        method: 'post'
    })
}

export function editOrgs(params?: any): Promise<any> {
    return request({
        url: `/system/orgs/${params.id}`,
        data: params,
        method:'put'
    })
}

export function deleteSimpleOrg(params?:any): Promise<any> {
    return request({
        url: `/system/orgs/${params}`,
        method: 'delete'
    })
}

