import request from '@/utils/request'

/** 图库分页查询 */
export function imageLibraryPageQuery(data?: any) {
    return request({
        url: '/write/image/library/pageQuery',
        method: 'post',
        data,
    })
}
/** 新建图库 */
export function imageLibraryCreate(data?: any) {
    return request({
        url: '/write/image/library/create',
        method: 'post',
        data,
    })
}
/** 编辑图库 */
export function imageLibraryUpdate(id: any, data?: any) {
    return request({
        url: `/write/image/library/update/${id}`,
        method: 'post',
        data,
    })
}
/** 删除图库（单个/批量） */
export function imageLibraryDel(data?: any) {
    return request({
        url: '/write/image/library/del',
        method: 'delete',
        data,
    })
}
/** 图库图片分页查询 */
export function imageLibraryImagePageQuery(data?: any) {
    return request({
        url: '/write/image/library/image/pageQuery',
        method: 'post',
        data,
    })
}
/** 上传图片（FormData：libraryId + files） */
export function imageLibraryImageUpload(data?: any) {
    return request({
        url: '/write/image/library/image/upload',
        method: 'post',
        data,
    })
}
/** 文档抽图（FormData：libraryId + file） */
export function imageLibraryImageExtract(data?: any) {
    return request({
        url: '/write/image/library/image/extract',
        method: 'post',
        data,
    })
}
/** 删除图片（单个/批量） */
export function imageLibraryImageDel(data?: any) {
    return request({
        url: '/write/image/library/image/del',
        method: 'delete',
        data,
    })
}
