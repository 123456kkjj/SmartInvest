// 标书审查数据共享：解析后的标书全文可能超过 sessionStorage 的 5MB 限额，
// 因此优先保存在内存中，sessionStorage 仅作为页面刷新后的兜底缓存
let cache: any = null

export const setBidReviewForm = (form: any) => {
    cache = form
    // 重新解析文件即发起新一次审查，旧的审查结果缓存作废
    clearBidReviewResult()
    try {
        sessionStorage.setItem('bidReviewForm', JSON.stringify(form))
    } catch (error) {
        console.warn('解析结果超出 sessionStorage 限额，仅保留在内存中（刷新页面后需重新解析）', error)
    }
}

export const getBidReviewForm = () => {
    if (cache) return cache
    try {
        const raw = sessionStorage.getItem('bidReviewForm')
        return raw ? JSON.parse(raw) : null
    } catch (error) {
        console.warn('读取标书审查缓存失败', error)
        return null
    }
}

// 审查结果缓存：结果页刷新/开发热更新时直接复用，避免重复调用审查智能体
let resultCache: any = null

export const setBidReviewResult = (result: any) => {
    resultCache = result
    try {
        sessionStorage.setItem('bidReviewResult', JSON.stringify(result))
    } catch (error) {
        console.warn('审查结果超出 sessionStorage 限额，仅保留在内存中（刷新页面后需重新审查）', error)
    }
}

export const getBidReviewResult = () => {
    if (resultCache) return resultCache
    try {
        const raw = sessionStorage.getItem('bidReviewResult')
        return raw ? JSON.parse(raw) : null
    } catch (error) {
        console.warn('读取审查结果缓存失败', error)
        return null
    }
}

export const clearBidReviewResult = () => {
    resultCache = null
    sessionStorage.removeItem('bidReviewResult')
}
