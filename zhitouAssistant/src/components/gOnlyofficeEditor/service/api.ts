import request from "@/utils/request";

/**
 * OOXML 编辑器初始化配置（OnlyOffice DocEditor config）
 * 后端返回：{ document: { url, key, title, fileType }, editorConfig: { callbackUrl, user }, token }
 */
export function getOoxmlConfig(docId?: string | number) {
    return request({
        url: `/write/doc/${docId}/ooxmlConfig`,
        method: "get",
    });
}

/**
 * 触发文档服务器强制保存（forcesave）
 * 宿主页面无法直接触发 OnlyOffice 保存，需后端转发 Document Server Command Service 的 forcesave 命令
 */
export function forcesaveDoc(docId?: string | number) {
    return request({
        url: `/write/doc/${docId}/forcesave`,
        method: "post",
    });
}

/**
 * 章节级内容合并（整章生成/模板填充/章节重排走后端合并，前端拿新 document.key 后重载编辑器）
 * data: { section: string, content: 块结构数组, mode: 'replace' | 'insert' | 'remove' }
 */
export function mergeSection(docId: string | number, data?: any) {
    return request({
        url: `/write/doc/${docId}/mergeSection`,
        method: "post",
        data,
    });
}
