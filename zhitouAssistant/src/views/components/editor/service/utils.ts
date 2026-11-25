
import htmlDocx from "html-docx-js/dist/html-docx"
import customStyles from './docx'
import FileSaver from 'file-saver'
import editorCss from '!!raw-loader!@wangeditor/editor/dist/css/style.css'

const styles = `
    ${editorCss}
    ${customStyles}
`

export const exportTalkToWord = (domRef, { title = '文章' }) => {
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

    // 4. 获取 HTML 内容
    const printCont = printDiv.innerHTML;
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
    document.body.removeChild(printDiv);
}
