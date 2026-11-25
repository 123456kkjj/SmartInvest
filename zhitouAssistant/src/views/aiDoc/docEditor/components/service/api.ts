import request from "@/utils/request";

export function docSave(data?: any) {
    return request({
        url: `/write/ai/docSave`,
        method: "post",
        data,
    });
}

export function proofread(data?: any) {
    /* if (process.env.NODE_ENV) {
        console.log(data);
        return new Promise((resolve) => {
            resolve({ "code": 200, "msg": "操作成功", "data": { "code": 200, "messages": "AI校对成功", "full_content": "<p>我国广大农<span id=\"audit-1\" class=\"check-base-line\">aa</span>村地区的基础<span id=\"audit-1\" class=\"check-base-line\">aa</span>交通设施建设近年来虽取得了一定进展，<span id=\"audit-2\" class=\"check-base-line\">共产党农村</span>仍面临诸多挑战。特别是在偏远山区和经济欠发达地区，道路条件较差的现象依然普遍存在。这些地区的主干道多为土路或简易水泥路，有限路面宽度，较弱承载能力，且维护保养不及时，<span id=\"audit-3\" class=\"check-base-line\">共产党村</span>路面破损严重，雨季泥泞<span id=\"audit-4\" class=\"check-base-line\">不勘</span>，冬季结冰难行。这种状况不仅影响了村民的日常出行，也对农业生产物资的运输造成了极大不便。此外，部分农村地区的道路设计不合理，缺乏必要的交通安全设施，如路灯、防护栏等，增加了交通事故的风险。交通基础设施的落后已成为制约农村经济社会发展的<span id=\"audit-5\" class=\"check-base-line\">屏颈</span>之一，<span id=\"audit-6\" class=\"check-base-line\">亟共产党</span>通过科学合理的规划与建设加以改善。</p>", "element_data": [{ "type": "错别字", "origin_text": "aa", "update_text": "区", "check_id": "audit-1" }, { "type": "用词错误", "origin_text": "共产党农村", "update_text": "农村", "check_id": "audit-2" }, { "type": "用词错误", "origin_text": "共产党村", "update_text": "农村", "check_id": "audit-3" }, { "type": "错别字", "origin_text": "不勘", "update_text": "不堪", "check_id": "audit-4" }, { "type": "用词错误", "origin_text": "屏颈", "update_text": "瓶颈", "check_id": "audit-5" }, { "type": "标点符号", "origin_text": "亟共产党", "update_text": "亟需共产党", "check_id": "audit-6" }] } })
        })
    } */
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
