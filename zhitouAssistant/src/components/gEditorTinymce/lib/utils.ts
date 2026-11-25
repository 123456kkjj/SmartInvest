
import htmlDocx from "html-docx-js/dist/html-docx"
import styles from "./docx"
import FileSaver from 'file-saver'
import { restoreBlankUnderlines } from '@/assets/js/tinyEditorConfig'

export const exportContentToWord = (editorContent:string, title = '文章') => {
  // 下划线占位条还原为下划线空格串（html-docx-js 不识别 border-bottom）
  const restored = restoreBlankUnderlines(editorContent)
  const content = `<!DOCTYPE html><html>
      <head>
          <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
          <style>
              ${styles}
          </style>
      </head>
      <body>
          <div>${restored}</div>
      </body>
      </html>`
  // 转换并下载
  const converted = htmlDocx.asBlob(content);
  FileSaver.saveAs(converted, `${title}.docx`);
}
