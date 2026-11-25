import request from '@/utils/request';
export function fileTransferStart(data: any){
    return request({
        url:'/manage/sys/file-parser/start',
        // url:'/manage/sys/files',
        method:'POST',
        data: data
    })
}
export function fileTransferStop(data: any){
    return request({
        url:'/chat/qa/fileTransferStop',
        method:'POST',
        data: data
    })
}
