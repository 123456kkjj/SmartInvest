// 文本归一化 + 模糊匹配：解决文档换行/空格/全角异形标点差异导致的匹配失败
// 第2步"点击值定位原文高亮"与第3步"原文锚点虚线联动"共用

// 全角/异形标点 → 半角，智能体返回值的标点可能与原文不一致
export const PUNCT_MAP: Record<string, string> = {
    '（': '(', '）': ')', '，': ',', '。': '.', '：': ':', '；': ';',
    '？': '?', '！': '!', '“': '"', '”': '"', '‘': "'", '’': "'",
    '【': '[', '】': ']', '《': '<', '》': '>', '－': '-', '—': '-', '–': '-',
    '￥': '¥', '、': ',', '…': '.', '×': '*', '·': '.', '．': '.',
}
// 单个字符归一化：空白剔除、全角标点转半角、字母转小写；返回 '' 表示剔除
export const normChar = (ch: string) => {
    if (/\s/.test(ch)) return ''
    return (PUNCT_MAP[ch] || ch).toLowerCase()
}
// 关键词/文档统一归一化后再比较，避免文档换行/空格/标点差异导致匹配失败
export const normalizeStr = (str = '') => {
    let res = ''
    for (const ch of str) res += normChar(ch)
    return res
}
// 模糊匹配相似度阈值（bigram Dice 系数）
export const FUZZY_THRESHOLD = 0.75
// 模糊查找：关键词二元组在文档中出现位置投票出候选窗口，再按 Dice 相似度取最优
// 返回 [起始下标, 匹配长度, 相似度得分]，未达阈值返回 [-1, 0, 0]
export const fuzzyMatch = (norm: string, keyword: string): [number, number, number] => {
    // 关键词太短模糊匹配误差大，只做精确匹配
    if (keyword.length < 4 || norm.length < 4) return [-1, 0, 0]
    // 文档二元组 → 出现位置列表
    const docBigrams = new Map<string, number[]>()
    for (let i = 0; i < norm.length - 1; i++) {
        const bg = norm.slice(i, i + 2)
        const list = docBigrams.get(bg)
        if (list) list.push(i)
        else docBigrams.set(bg, [i])
    }
    // 候选起点投票：文档二元组位置 - 该二元组在关键词中的位置
    const votes = new Map<number, number>()
    for (let q = 0; q < keyword.length - 1; q++) {
        const list = docBigrams.get(keyword.slice(q, q + 2))
        if (!list) continue
        list.forEach(p => {
            const start = p - q
            if (start >= 0) votes.set(start, (votes.get(start) || 0) + 1)
        })
    }
    if (!votes.size) return [-1, 0, 0]
    // 关键词二元组频次表
    const keywordBigrams = new Map<string, number>()
    for (let q = 0; q < keyword.length - 1; q++) {
        const bg = keyword.slice(q, q + 2)
        keywordBigrams.set(bg, (keywordBigrams.get(bg) || 0) + 1)
    }
    // 取票数靠前的候选窗口算 Dice 相似度，窗口长度允许 ±2 容忍个别增删字
    const candidates = [...votes.entries()].sort((a, b) => b[1] - a[1]).slice(0, 20)
    let bestStart = -1
    let bestLen = 0
    let bestScore = 0
    candidates.forEach(([start]) => {
        for (let len = keyword.length - 2; len <= keyword.length + 2; len++) {
            const end = Math.min(start + len, norm.length)
            const winCount = end - start - 1 // 窗口内二元组数量
            if (winCount < 1) continue
            const winBigrams = new Map<string, number>()
            for (let i = start; i < end - 1; i++) {
                const bg = norm.slice(i, i + 2)
                winBigrams.set(bg, (winBigrams.get(bg) || 0) + 1)
            }
            let overlap = 0
            keywordBigrams.forEach((count, bg) => {
                overlap += Math.min(count, winBigrams.get(bg) || 0)
            })
            const score = (2 * overlap) / (keyword.length - 1 + winCount)
            if (score > bestScore) {
                bestScore = score
                bestStart = start
                bestLen = end - start
            }
        }
    })
    return bestScore >= FUZZY_THRESHOLD ? [bestStart, bestLen, bestScore] : [-1, 0, 0]
}
// 精确优先、模糊兜底：返回 [起始下标, 匹配长度, 相似度得分]（精确命中得分记 1）
export const findMatch = (norm: string, keyword: string): [number, number, number] => {
    const hitIndex = norm.indexOf(keyword)
    if (hitIndex !== -1) return [hitIndex, keyword.length, 1]
    return fuzzyMatch(norm, keyword)
}
// 命中位置紧跟点线引导+页码（如 "售后服务......12"），视为目录条目而非正文
export const isTocContext = (norm: string, start: number, len: number) => {
    const tail = norm.slice(start + len, start + len + 12)
    return /^\.{2,}\d{1,4}(?!\d)/.test(tail)
}
// 在多个候选文本（pdf 各页/word 各段落/txt 各段落）中定位关键词：
// 精确命中优先（跳过目录条目，取第一个正文命中；全是目录命中则取首个）；
// 无精确命中时按模糊相似度取最优候选，避免靠前模糊命中盖过靠后精确命中。返回 null 表示未命中
export const pickBestMatch = (normList: string[], keyword: string): { index: number; start: number; len: number } | null => {
    if (!keyword) return null
    let tocHit: { index: number; start: number; len: number } | null = null
    for (let i = 0; i < normList.length; i++) {
        const start = normList[i].indexOf(keyword)
        if (start === -1) continue
        if (isTocContext(normList[i], start, keyword.length)) {
            if (!tocHit) tocHit = { index: i, start, len: keyword.length }
            continue
        }
        return { index: i, start, len: keyword.length }
    }
    if (tocHit) return tocHit
    let best: { index: number; start: number; len: number; score: number } | null = null
    normList.forEach((norm, index) => {
        const [start, len, score] = fuzzyMatch(norm, keyword)
        if (start === -1) return
        if (!best || score > best.score) best = { index, start, len, score }
    })
    return best
}
// 构建归一化后的字符串及每个字符对应的原串下标
export const buildNormalized = (str = '') => {
    const map: number[] = []
    let norm = ''
    for (let i = 0; i < str.length; i++) {
        const ch = normChar(str[i])
        if (!ch) continue
        norm += ch
        map.push(i)
    }
    return { norm, map }
}
