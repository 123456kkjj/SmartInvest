import request from '@/utils/request'
/** 知识库列表 */
export function knowledgeGetList(params?: any) {
    return request({
        url: '/knowledge/getList',
        method: 'post',
        data: params,
    })
}
/** 新建文件夹 */
export function knowledgeCreateFolder(params?: any) {
    return request({
        url: '/knowledge/createFolder',
        method: 'post',
        data: params,
    })
}
/** 上传文件/文件夹 */
export function knowledgeUpload(params?: any) {
    return request({
        url: '/knowledge/upload',
        method: 'post',
        data: params,
    })
}
/** 删除（单个/批量） */
export function knowledgeDel(params?: any) {
    return request({
        url: '/knowledge/del',
        method: 'delete',
        data: params,
    })
}
/** 刷新解析状态 */
export function knowledgeRefreshStatus(params?: any) {
    return request({
        url: '/knowledge/refreshStatus',
        method: 'post',
        data: params,
    })
}
/** 个人版重建本地索引 */
export function knowledgeReindex() {
    return request({
        url: '/knowledge/reindex',
        method: 'post',
    })
}
/** 文件预览 */
export function knowledgePreview(id?: any) {
    return request({
        url: `/knowledge/preview/${id}`,
        method: 'get',
    })
}
/** 按选定文件检索 */
export function knowledgeRetrieve(params?: any) {
    return request({
        url: '/knowledge/retrieve',
        method: 'post',
        data: params,
    })
}
