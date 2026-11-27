/**
 * 标书解析草稿持久化（IndexedDB / localforage）
 * 目的：上传与 MinerU 解析结果不再只存在内存，刷新/误关后可恢复文件与解析结果，避免重复上传与重复解析。
 */
import localforage from 'localforage'

const metaStore = localforage.createInstance({ name: 'xingeAiDoc', storeName: 'bid_draft' })
const blobStore = localforage.createInstance({ name: 'xingeAiDoc', storeName: 'bid_files' })

const META_KEY = 'meta'
// 向导整体状态（当前步骤 + 各步骤表单结果），与文件/解析全文分开存放
const WIZARD_KEY = 'wizard'

export interface BidDraftFile {
  uid: string
  name: string
  size?: number
  status?: string
  id?: any
  targetUrl?: string
  data?: any
  fileSource?: string
}

export interface BidDraftMeta {
  updatedAt: number
  files: BidDraftFile[]
  parseText?: string
  parseBlocks?: any[]
}

// 文件对象转可序列化元数据（raw 单独存 blob）
export const toDraftFile = (file: any): BidDraftFile => ({
  uid: String(file?.uid ?? file?.name ?? ''),
  name: file?.name || '',
  size: file?.size,
  status: file?.status,
  id: file?.id,
  targetUrl: file?.targetUrl,
  data: file?.data,
  fileSource: file?.fileSource,
})

// 转纯 JSON 数据：Vue reactive 代理对象无法被 IndexedDB 结构化克隆，直接存会抛 DataCloneError
const toPlain = <T>(value: T): T => {
  try {
    return JSON.parse(JSON.stringify(value))
  } catch (e) {
    return value
  }
}

export const saveDraftMeta = (meta: BidDraftMeta) => metaStore.setItem(META_KEY, toPlain(meta))

export const loadDraftMeta = () => metaStore.getItem<BidDraftMeta>(META_KEY)

export const saveDraftBlob = (uid: string, raw: any) => {
  if (!uid || !(raw instanceof Blob)) return Promise.resolve(null)
  return blobStore.setItem(uid, raw)
}

export const loadDraftBlob = (uid: string) => blobStore.getItem<Blob>(uid)

export const removeDraftBlob = (uid: string) => (uid ? blobStore.removeItem(uid) : Promise.resolve())

export const clearBidDraft = async () => {
  await metaStore.removeItem(META_KEY)
  await blobStore.clear()
}

export interface BidWizardState {
  activeStep: string
  /** 各步骤表单结果（不含 parseText/parseBlocks，这两项在 BidDraftMeta 中） */
  form: Record<string, any>
  updatedAt?: number
}

export const saveWizardState = (state: BidWizardState) =>
  metaStore.setItem(WIZARD_KEY, toPlain({ ...state, updatedAt: Date.now() }))

export const loadWizardState = () => metaStore.getItem<BidWizardState>(WIZARD_KEY)

export const clearWizardState = () => metaStore.removeItem(WIZARD_KEY)

// 退出登录/切换账号时清空全部本地标书草稿（文件、解析全文、向导进度）
export const clearAllBidDraft = async () => {
  try {
    await clearBidDraft()
  } catch (e) {
    // 忽略：退出登录不应因本地存储异常中断
  }
  try {
    await clearWizardState()
  } catch (e) {
    // 忽略：退出登录不应因本地存储异常中断
  }
}

// 离开“招标文件解析/写作向导”时清理本地草稿与会话缓存（视为放弃本次任务）；
// 刷新页面不会触发路由钩子，仍可恢复上次进度
export const clearBidDraftOnExit = async () => {
  try {
    sessionStorage.removeItem('aiDocForm')
    sessionStorage.removeItem('aiDocFile')
  } catch (e) {
    // 忽略
  }
  await clearAllBidDraft()
}
