import request from '@/utils/request';
// import qs from 'qs'
export function getOutline(data: any){
    return request({
        url:'/chat/doc/outline',
        method:'POST',
        data: data
    })
}

export function docWrite(data: any){
    return request({
        url:'/chat/doc/write',
        method:'POST',
        data: data
    })
}

export function docSave(data?:any){
    return request({
        url:`/chat/doc/save`,
        method:'post',
        data: data,
    })
}

export function docRecords(params?:any){
    return request({
        url:`/chat/doc/writeRecords`,
        method:'get',
        params,
    })
}

let lastTimeArticle = ''
export function saveDoc (chatId = undefined) {
    return new Promise((resolve, reject) => {

        // 如果当前文章内容没变，则不提交更新
        const info = JSON.parse(localStorage.getItem('articleInfo') || "{}")
        const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
        const modelId = Number(chatQuery.modelData.id)

        const nowArticle = JSON.stringify(info.article.response)
        if (lastTimeArticle === nowArticle) {
            resolve({})
            return
        } else {
            lastTimeArticle = nowArticle
        }

        const d = {
            chatId,
            chatNo: info.article.chatNo,
            content: nowArticle,
            modelId: modelId,
            summary: info.summary,
            title: info.title,
        }
        docSave(d).then(res => {
            resolve(res)
        })
    })
}