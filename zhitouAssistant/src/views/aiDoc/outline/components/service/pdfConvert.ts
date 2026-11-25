import request from '@/utils/request'

// 文件转 PDF（POST /api/manage/sys/pdf/convert，multipart/form-data，返回 PDF 流）
// AI写作/标书审查在文件解析前统一调用：非 PDF 文件先转换为 PDF，再交给 MinerU 解析
export function convertFileToPdf(file: File): Promise<File> {
  // 已是 PDF 无需转换
  if (/\.pdf$/i.test(file?.name || '')) return Promise.resolve(file)
  const formData = new FormData()
  formData.append('file', file, file.name)
  return request({
    url: '/manage/sys/pdf/convert',
    method: 'post',
    data: formData,
    responseType: 'blob',
  }).then(async (res: any) => {
    // 流式响应经拦截器原样返回（application/pdf 在 exceptTypes 中）
    const blob: Blob = res?.data instanceof Blob ? res.data : res
    if (!(blob instanceof Blob) || !blob.size) {
      throw new Error('文件转 PDF 失败，请重试')
    }
    // 嗅探文件头：后端 200 返回 JSON/HTML 错误体时拦截器会放行，避免错误体被当成 PDF 流转
    // （不强制 %PDF- 开头，个别转换器会在文件头前输出少量字节）
    const head = (await blob.slice(0, 64).text()).trimStart()
    if (head.startsWith('{') || head.startsWith('<')) {
      console.error('[pdf-convert] 转换接口返回非 PDF 内容:', head.slice(0, 500))
      throw new Error('文件转 PDF 失败，请重试')
    }
    const pdfName = (file.name || 'file').replace(/\.[^.]+$/, '') + '.pdf'
    return new File([blob], pdfName, { type: 'application/pdf' })
  })
}
