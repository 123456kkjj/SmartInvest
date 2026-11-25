import request from '@/utils/request'
/* 查询申请列表 */
export function applyPage(params?:any): Promise<any> {
    return request({
      url: `/manage/sys/apply/page`,
      method: 'POST',
      data: params
    })
  }

export function auditUser(params?:any): Promise<any> {
    return request({
        url: `/manage/sys/apply/audit`,
        method: 'POST',
        data: params
    })
}
export function batchAudit(params?:any): Promise<any> {
    return request({
        url: `/manage/sys/apply/batchAudit`,
        method: 'POST',
        data: params
    })
}

/* 删除申请记录 */
export function deleteAuditUser(params?:any): Promise<any> {
  return request({
      url: `/manage/sys/apply/${params}`,
      method: 'DELETE',
  })
}