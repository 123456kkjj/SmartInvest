import request from '@/utils/request';
/* 获取部门树 */
export function page(params?:any){
    return request({
        url: '/system/dept',
        method: 'get'
    })
}

/* 部门详情 */
export function detail(params?:any): Promise<any> {
    return request({
        url: `/system/dept/${params}`,
        method: 'get'
    })
}

export function addDept(params?: any): Promise<any> {
    return request({
        url: 'system/dept',
        data: params,
        method: 'post'
    })
}

export function modifyDept(params?: any): Promise<any> {
    return request({
        url: `/system/dept/${params.id}`,
        data: params,
        method:'put'
    })
}

export function deleteSimpleDept(params?:any): Promise<any> {
    return request({
        url: `/system/dept/${params}`,
        method: 'delete'
    })
}

