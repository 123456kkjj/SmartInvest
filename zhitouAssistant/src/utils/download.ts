import modal from '@/utils/modal'

const SILENT_KEY = 'g_download_silent'

export function isSilentDownload(): boolean {
    return localStorage.getItem(SILENT_KEY) === '1'
}

export function setSilentDownload(silent: boolean) {
    localStorage.setItem(SILENT_KEY, silent ? '1' : '0')
}

export interface DownloadDialogOptions {
    /** 弹窗标题，默认「新建下载任务」 */
    title?: string
    /** 文件地址，仅作展示 */
    url?: string
    /** 默认文件名（含扩展名） */
    fileName: string
    /** 下载逻辑，入参为用户确认后的文件名；返回 Blob 时由弹窗组件统一保存 */
    download: (fileName: string) => void | Promise<any> | Blob
    /** 「下载并打开」逻辑，不传则回退为 download */
    openAfter?: (fileName: string) => void | Promise<any> | Blob
    /** 开启静默下载时仍强制弹窗 */
    forceDialog?: boolean
}

/**
 * 公用下载导出弹窗：项目内所有下载或导出统一通过此方法触发。
 * 用户已开启静默下载时，不弹窗直接按默认文件名下载。
 */
export function openDownloadDialog(options: DownloadDialogOptions) {
    if (!options.forceDialog && isSilentDownload()) {
        return Promise.resolve(options.download(options.fileName))
    }
    modal({
        title: options.title || '新建下载任务',
        url: options.url,
        fileName: options.fileName,
        download: options.download,
        openAfter: options.openAfter,
        component: () => import('@/components/gDownloadDialog/index.vue'),
    })
}

/**
 * axios blob 响应直接弹下载框：从 content-disposition 解析文件名，
 * 用户确认后用其文件名保存（Blob 交给组件统一处理，支持「浏览」选择保存目录）。
 */
export function openDownloadDialogForResponse(response, fallbackName = 'download') {
    const disposition = response.headers && response.headers['content-disposition']
    const fileName = disposition
        ? window.decodeURI(disposition.split('=')[1].replace(new RegExp('"', 'g'), ''))
        : fallbackName
    openDownloadDialog({
        fileName,
        download: () => response.data,
    })
}
