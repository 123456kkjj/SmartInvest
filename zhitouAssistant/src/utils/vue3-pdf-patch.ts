/**
 * vue3-pdf 兼容补丁
 * 原 vue3-pdf 内部使用 worker-loader@2 + webpack4，在 Vue CLI 5 / webpack 5 下会报错：
 * MainTemplate.hooks.hotBootstrap has been removed
 * 这里用 pdfjs-dist-sig 直接实现同样的组件与 createLoadingTask API，绕过 worker-loader。
 */
import { defineComponent, ref, watch, onMounted, onUnmounted, h } from 'vue'

// eslint-disable-next-line @typescript-eslint/no-var-requires
const pdfjsLib = require('pdfjs-dist-sig/es5/build/pdf.js')
// 通过 raw-loader 把 worker 脚本读成字符串，再用 Blob URL 作为 workerSrc，避免 worker-loader
// eslint-disable-next-line @typescript-eslint/no-var-requires
const workerSource = require('!!raw-loader!pdfjs-dist-sig/es5/build/pdf.worker.js').default

if (!pdfjsLib.GlobalWorkerOptions.workerSrc) {
  const blob = new Blob([workerSource], { type: 'application/javascript' })
  pdfjsLib.GlobalWorkerOptions.workerSrc = URL.createObjectURL(blob)
}

const docCache = new Map<string, { task: any; consumers: Set<symbol> }>()

function getSharedDocument(src: string) {
  if (!docCache.has(src)) {
    docCache.set(src, {
      task: pdfjsLib.getDocument(src),
      consumers: new Set<symbol>(),
    })
  }
  const entry = docCache.get(src)!
  const token = Symbol(src)
  entry.consumers.add(token)
  return {
    promise: entry.task.promise,
    release: () => {
      entry.consumers.delete(token)
      if (entry.consumers.size === 0) {
        try {
          entry.task.destroy()
        } catch (e) {
          // ignore
        }
        docCache.delete(src)
      }
    },
  }
}

export function createLoadingTask(src: string, options?: { onProgress?: (progress: { loaded: number; total: number }) => void }) {
  let entry = docCache.get(src)
  if (!entry) {
    entry = {
      task: pdfjsLib.getDocument(src),
      consumers: new Set<symbol>(),
    }
    docCache.set(src, entry)
  }
  if (options && options.onProgress) {
    entry.task.onProgress = options.onProgress
  }
  return entry.task
}

const PdfPage = defineComponent({
  name: 'PdfPage',
  props: {
    src: {
      type: String,
      required: true,
    },
    page: {
      type: Number,
      default: 1,
    },
  },
  setup(props) {
    const canvasRef = ref<HTMLCanvasElement>()
    let releaseDoc: (() => void) | null = null
    let destroyed = false

    const renderPage = async () => {
      if (!canvasRef.value || !props.src) return
      if (releaseDoc) {
        releaseDoc()
        releaseDoc = null
      }

      const doc = getSharedDocument(props.src)
      releaseDoc = doc.release

      try {
        const pdf = await doc.promise
        if (destroyed) return
        const page = await pdf.getPage(props.page || 1)
        const viewport = page.getViewport({ scale: 1.5 })
        const canvas = canvasRef.value
        const ctx = canvas.getContext('2d')
        if (!ctx) return
        canvas.width = viewport.width
        canvas.height = viewport.height
        await page.render({ canvasContext: ctx, viewport }).promise
      } catch (e) {
        console.error('PDF 渲染失败：', e)
      }
    }

    // 挂载后再渲染：immediate watch 在 setup 阶段执行时 canvas ref 尚未挂载，会直接 return 导致永不渲染
    onMounted(renderPage)
    watch(() => [props.src, props.page], renderPage)

    onUnmounted(() => {
      destroyed = true
      if (releaseDoc) {
        releaseDoc()
        releaseDoc = null
      }
    })

    return () => h('canvas', { ref: canvasRef })
  },
})

;(PdfPage as any).createLoadingTask = createLoadingTask

export default PdfPage
