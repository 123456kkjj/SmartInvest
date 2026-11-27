import request from '@/utils/request'
import { convertFileToPdf } from './pdfConvert'

// MinerU 官方云解析（经后端代理，Token 只存后端环境变量 MINERU_TOKEN）
const MINERU_BASE = '/manage/sys/mineru'
// 轮询间隔与总超时（大文件解析耗时较长）
const POLL_INTERVAL = 2000
const POLL_TIMEOUT = 20 * 60 * 1000
// 纯文本直接读取，无需走 MinerU
const TEXT_EXT = /\.(txt|md)$/i
// 云 API 的 pipeline/vlm 不支持 HTML，HTML 先经 Gotenberg 转 PDF
const HTML_EXT = /\.(html|htm)$/i

// 提交异步解析任务，返回 task_id
export function submitMineruTask(files: File[]): Promise<string> {
  const file = files && files[0]
  if (!file) {
    return Promise.reject(new Error('未选择解析文件'))
  }
  const formData = new FormData()
  formData.append('file', file, file.name)
  return request({
    url: `${MINERU_BASE}/tasks`,
    method: 'post',
    data: formData,
  }).then((res: any) => {
    const taskId = res?.task_id
    if (!taskId) {
      throw new Error('解析任务提交失败，未返回 task_id')
    }
    return taskId
  })
}

// 查询任务状态
export function getMineruTaskStatus(taskId: string): Promise<any> {
  return request({
    url: `${MINERU_BASE}/tasks/${encodeURIComponent(taskId)}`,
    method: 'get',
  })
}

// 获取任务结果
export function getMineruTaskResult(taskId: string): Promise<any> {
  return request({
    url: `${MINERU_BASE}/tasks/${encodeURIComponent(taskId)}/result`,
    method: 'get',
  })
}

// 递归收集结果 JSON 中的 markdown 文本字段，兼容包装层不同的返回结构
const MD_KEYS = ['md_content', 'markdown', 'md']
function collectMarkdown(node: any, bucket: string[]) {
  if (!node) return
  if (typeof node === 'string') return
  if (Array.isArray(node)) {
    node.forEach((item) => collectMarkdown(item, bucket))
    return
  }
  if (typeof node === 'object') {
    MD_KEYS.forEach((key) => {
      if (typeof node[key] === 'string' && node[key].trim()) {
        bucket.push(node[key])
      }
    })
    Object.keys(node).forEach((key) => {
      if (MD_KEYS.indexOf(key) === -1) {
        collectMarkdown(node[key], bucket)
      }
    })
  }
}

// 从任务结果中提取 markdown 文本
export function extractMarkdown(data: any): string {
  if (typeof data === 'string') return data
  const bucket: string[] = []
  collectMarkdown(data?.results ?? data?.data ?? data, bucket)
  return bucket.join('\n\n')
}

// 从任务结果中提取 content_list 结构化块（递归查找，兼容包装层不同的返回结构）；
// 块形如 { type: 'title'|'text'|'table'|'image', text, text_level, page_idx, table_body }
export function extractContentList(data: any): any[] {
  const found = findContentList(data?.results ?? data?.data ?? data)
  return Array.isArray(found) ? found : []
}
function findContentList(node: any): any[] | null {
  if (!node || typeof node !== 'object') return null
  if (Array.isArray(node)) {
    // 块数组特征：元素是对象且带 type 字段
    if (node.length && node.every((item) => item && typeof item === 'object' && 'type' in item)) return node
    for (const item of node) {
      const r = findContentList(item)
      if (r) return r
    }
    return null
  }
  if (Array.isArray(node.content_list)) return node.content_list
  for (const key of Object.keys(node)) {
    const r = findContentList(node[key])
    if (r) return r
  }
  return null
}

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms))

// 轮询任务状态直至完成
async function waitMineruTask(taskId: string): Promise<void> {
  const start = Date.now()
  for (;;) {
    if (Date.now() - start > POLL_TIMEOUT) {
      throw new Error('文件解析超时，请重试')
    }
    const status = await getMineruTaskStatus(taskId)
    if (status?.status === 'completed') {
      return
    }
    if (status?.status === 'failed') {
      throw new Error(status?.error || '文件解析失败')
    }
    await sleep(POLL_INTERVAL)
  }
}

// 解析单个文件，返回 markdown 文本 + content_list 结构化块
// 支持 PDF / Word / PPT / Excel / 图片；纯文本本地读取；HTML 先转 PDF 再解析
export async function parseFileWithMineruFull(file: File): Promise<{ markdown: string, contentList: any[] }> {
  console.log('[mineru] 开始解析:', file.name)
  if (TEXT_EXT.test(file.name)) {
    const markdown = await file.text()
    if (!markdown || !markdown.trim()) {
      throw new Error('未解析到文件内容，请重试')
    }
    console.log('[mineru] 纯文本本地读取完成:', file.name, '全文长度:', markdown.length)
    return { markdown, contentList: [] }
  }
  let uploadFile = file
  if (HTML_EXT.test(file.name)) {
    uploadFile = await convertFileToPdf(file)
  }
  const taskId = await submitMineruTask([uploadFile])
  console.log('[mineru] 解析任务已提交:', taskId)
  await waitMineruTask(taskId)
  const result = await getMineruTaskResult(taskId)
  const markdown = extractMarkdown(result)
  if (!markdown || !markdown.trim()) {
    throw new Error('未解析到文件内容，请重试')
  }
  const contentList = extractContentList(result)
  // 解析结果调试日志（step1 另有 window.__mineruParse 全局引用）
  console.log('[mineru] 解析完成:', file.name, '全文长度:', markdown.length, '结构化块数:', contentList.length)
  console.log('[mineru] 解析全文----', markdown)
  console.log('[mineru] 结构化块----', contentList)
  return { markdown, contentList }
}

// 解析单个文件，返回 markdown 文本
export async function parseFileWithMineru(file: File): Promise<string> {
  const { markdown } = await parseFileWithMineruFull(file)
  return markdown
}
