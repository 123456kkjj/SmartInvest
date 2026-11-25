import request from "@/utils/request";

export function docSave(data?: any) {
    return request({
        url: `/write/ai/docSave`,
        method: "post",
        data,
    });
}

export function proofread(data?: any) {
    /* return new Promise((resolve) => {
        resolve({ "code": 200, "msg": "操作成功", "data": [{ "type": "错别字", "origin_text": "aa", "update_text": "交通", "origin_text_index": [[5, 7], [13, 15]] }, { "type": "用词错误", "origin_text": "bb", "update_text": "中国", "origin_text_index": [[34, 36]] }, { "type": "错别字", "origin_text": "不勘", "update_text": "不堪", "origin_text_index": [[138, 140]] }, { "type": "用词错误", "origin_text": "共产党", "update_text": "农村", "origin_text_index": [[36, 39], [124, 127], [264, 267]] }, { "type": "错别字", "origin_text": "屏颈", "update_text": "瓶颈", "origin_text_index": [[257, 259]] }] })
    }) */
    return request({
        url: '/write/ai/proofread',
        method: 'post',
        data,
    })
}
export function sentenceClassificationTree(params?: any) {
    return request({
        url: '/write/sentence/classification/tree',
        method: 'get',
        params,
    })
}
export function sentenceSuggesstion(data?: any) {
    return request({
        url: '/write/sentence/suggesstion',
        method: 'post',
        data,
    })
}
