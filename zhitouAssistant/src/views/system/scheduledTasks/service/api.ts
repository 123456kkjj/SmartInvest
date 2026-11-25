import request from '@/utils/request'
/* 查询 */
export function page(params?:any): Promise<any> {
    return request({
      url: `/job/jobs/page`,
      method: 'post',
      data: params,
    })
}
/* 暂停 */
export function pause(params?:any): Promise<any> {
    return request({
      url: `/job/jobs/pause/${params}`,
      method: 'get',
    })
}
/* 删除 */
export function deleteTasks(params?:any): Promise<any> {
    return request({
      url: `/job/jobs/${params}`,
      method: 'delete',
    })
}
/* 添加 */
export function add(params?:any): Promise<any> {
    return request({
      url: `/job/jobs`,
      method: 'post',
      data: params,
    })
}
/* 编辑 */
export function edit(params?:any): Promise<any> {
  return request({
    url: `/job/jobs/${params.jobId}`,
    method: 'put',
    data: params,
  })
}
/* 恢复 */
export function resume(id?:any): Promise<any> {
  return request({
    url: `/job/jobs/resume/${id}`,
    method: 'get',
  })
}

/* 立即启动 */
export function run(id?:any): Promise<any> {
  return request({
    url: `/job/jobs/run/${id}`,
    method: 'get',
  })
}
/* 运行日志 */
export function log(params?:any): Promise<any> {
  return request({
    url: `/job/jobs/log/page`,
    method: 'post',
    data: params,
  })
}

/* 运行日志 */
export function deletelog(logId?:any): Promise<any> {
  return request({
    url: `/job/jobs/log/${logId}`,
    method: 'delete',
  })
}