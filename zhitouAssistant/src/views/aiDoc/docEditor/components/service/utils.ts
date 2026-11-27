/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-05 16:28:55
 * @FilePath: \zhitouAssistant\src\views\aiDoc\docEditor\components\service\utils.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */

import htmlDocx from "html-docx-js/dist/html-docx"
import customStyles from './docx'
import FileSaver from 'file-saver'
import axios from 'axios'
import customTinymceStyle from '!!raw-loader!@/assets/css/tinymce.scss'
import editorCss from '!!raw-loader!@wangeditor/editor/dist/css/style.css'
import { restoreBlankUnderlines } from '@/assets/js/tinyEditorConfig'
import { getToken } from '@/utils/auth'

const styles = `
    ${editorCss}
    ${customTinymceStyle}
    ${customStyles}
`

// html-docx-js 只嵌入 dataURI 图片（转成 MHT 部件），服务器 URL 的 <img> 导出时会整体丢失。
// 导出前把远程/相对路径图片下载并内联为 base64（图片库插入正文的图片即此场景）。
// minio 地址带 /api 前缀，网关校验登录态需带 token（与素材原文件下载一致）
const EXPORT_IMG_MAX_WIDTH = 620 // 无尺寸图片按版心宽度封顶，Word 不识别 CSS max-width
const inlineRemoteImages = async (container: HTMLElement) => {
    const imgs = Array.from(container.querySelectorAll('img')).filter(img => {
        const src = img.getAttribute('src') || ''
        return src && !src.startsWith('data:')
    })
    if (!imgs.length) return
    const headers: Record<string, string> = {}
    const token = getToken()
    if (token) {
        headers['X-Token'] = token
        headers['Authorization'] = token
    }
    await Promise.all(imgs.map(async (img) => {
        const src = img.getAttribute('src') || ''
        try {
            const abs = /^https?:\/\//i.test(src) ? src : new URL(src, window.location.href).href
            const resp = await axios.get(abs, { responseType: 'blob', headers })
            const blob = resp.data as Blob
            // blob 响应下错误体也是 Blob：按内容嗅探，避免把 JSON 错误页当成图片
            const headText = (await blob.slice(0, 16).text()).trimStart()
            if (headText.startsWith('{') || headText.startsWith('<')) throw new Error('非图片内容')
            const dataUrl = await new Promise<string>((resolve, reject) => {
                const reader = new FileReader()
                reader.onload = () => resolve(String(reader.result || ''))
                reader.onerror = () => reject(reader.error)
                reader.readAsDataURL(blob)
            })
            img.setAttribute('src', dataUrl)
            // 无显式尺寸时按原始尺寸补齐（超版心封顶），保证 Word 中尺寸正常
            if (!img.getAttribute('width')) {
                await new Promise<void>((resolve) => {
                    const probe = new Image()
                    probe.onload = () => {
                        let w = probe.naturalWidth
                        let h = probe.naturalHeight
                        if (w > EXPORT_IMG_MAX_WIDTH) {
                            h = Math.round(h * EXPORT_IMG_MAX_WIDTH / w)
                            w = EXPORT_IMG_MAX_WIDTH
                        }
                        if (w && h) {
                            img.setAttribute('width', String(w))
                            img.setAttribute('height', String(h))
                        }
                        resolve()
                    }
                    probe.onerror = () => resolve()
                    probe.src = dataUrl
                })
            }
        } catch (e) {
            console.warn('[export] 图片内联失败，导出将缺失该图:', src.slice(0, 100), e)
        }
    }))
}

export const exportTalkToWord = async (domRef, { title = '文章' }) => {
    // 1. 创建临时容器
    const printDiv = document.createElement('div');
    printDiv.id = 'print';
    printDiv.style.display = 'none'; // 不显示在页面中
    document.body.appendChild(printDiv);

    // 2. 复制内容
    const html = domRef.cloneNode(true);
    printDiv.appendChild(html);

    // 3. 清除 em 标签
    // printDiv.querySelectorAll("em").forEach(item => item.remove());

    // 3.5 远程图片内联为 base64（html-docx-js 不下载远程图，不内联会丢失）
    await inlineRemoteImages(printDiv);

    // 4. 获取 HTML 内容（下划线占位条还原为下划线空格串，html-docx-js 不识别 border-bottom）
    const printCont = restoreBlankUnderlines(printDiv.innerHTML);
    const content = `<!DOCTYPE html><html>
        <head>
            <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
            <style>
                ${styles}
            </style>
        </head>
        <body>
            <div>${printCont}</div>
        </body>
        </html>`;
    
    // 5. 转换并下载
    const converted = htmlDocx.asBlob(content);
    FileSaver.saveAs(converted, `${title}.docx`);

    // 6. 移除临时 div
    // document.body.removeChild(printDiv);
}
export const exportHTMLTextToWord = async (htmlText, { title = '文章', css = '' }: { title?: string, css?: string } = {}) => {
    // 1. 创建临时容器
    const printDiv = document.createElement('div');
    printDiv.id = 'print';
    printDiv.style.display = 'none'; // 不显示在页面中
    document.body.appendChild(printDiv);

    // 2. 复制内容（下划线占位条还原为下划线空格串，html-docx-js 不识别 border-bottom）
    if (htmlText) {
        printDiv.innerHTML = restoreBlankUnderlines(htmlText)
    }

    // 3. 清除 em 标签
    // printDiv.querySelectorAll("em").forEach(item => item.remove());

    // 3.5 远程图片内联为 base64（html-docx-js 不下载远程图，不内联会丢失）
    await inlineRemoteImages(printDiv);

    // 4. 获取 HTML 内容（css 为调用方追加的样式，写在通用样式之后，便于覆盖）
    const printCont = printDiv.innerHTML;
    const content = `<!DOCTYPE html><html>
        <head>
            <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
            <style>
                ${styles}
                ${css}
            </style>
        </head>
        <body>
            <div>${printCont}</div>
        </body>
        </html>`;
    
    // 5. 转换并下载
    const converted = htmlDocx.asBlob(content);
    FileSaver.saveAs(converted, `${title}.docx`);

    // 6. 移除临时 div
    // document.body.removeChild(printDiv);
}
