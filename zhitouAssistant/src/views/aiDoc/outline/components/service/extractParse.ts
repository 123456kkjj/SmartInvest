// 关键信息抽取结果解析：智能体返回（JSON / 固定文本格式）→ 按 tab 分组的展示结构
// 第2步关键信息抽取与第3步大纲生成左侧"关键信息抽取"共用
// 分组结构：{ title, icon, rows: [{ label, value, highlight }] }

// 空值占位横杆
const EMPTY_TEXT = '—'

// JSON 值格式化：空值横杆、布尔转是/否、嵌套对象转 JSON 字符串
const fmtVal = (v) => {
    if (v === undefined || v === null || v === '') return EMPTY_TEXT
    if (typeof v === 'boolean') return v ? '是' : '否'
    if (typeof v === 'object') return JSON.stringify(v)
    return String(v)
}
const objToRows = (obj) => Object.entries(obj || {}).map(([k, v]) => ({ label: k, value: fmtVal(v), highlight: false }))
// 数组项 → 一个分组：标题优先取常见主字段，其次取第一个字段值
const itemToSection = (item, i, tabLabel) => {
    const titleKey = ['评分因素', '资格类别', '标的名称', '条款号', '条款类型'].find(k => item[k])
    const title = titleKey ? String(item[titleKey]) : fmtVal(Object.values(item)[0])
    return { title: title === EMPTY_TEXT ? `${tabLabel}${i + 1}` : title, icon: 'Document', rows: objToRows(item) }
}
// 将 JSON 中某个 tab 的值（对象/对象数组/嵌套结构）标准化为分组列表
const normalizeTab = (val, tabLabel) => {
    if (Array.isArray(val)) {
        return val.map((item, i) => (item && typeof item === 'object')
            ? itemToSection(item, i, tabLabel)
            : { title: `${tabLabel}${i + 1}`, icon: 'Document', rows: [{ label: '内容', value: fmtVal(item), highlight: false }] })
    }
    if (val && typeof val === 'object') {
        const simpleRows: any = []
        const sections: any = []
        Object.entries(val).forEach(([k, v]) => {
            if (Array.isArray(v)) {
                v.forEach((item, i) => sections.push(item && typeof item === 'object'
                    ? itemToSection(item, i, k)
                    : { title: `${k}${i + 1}`, icon: 'Document', rows: [{ label: '内容', value: fmtVal(item), highlight: false }] }))
            } else if (v && typeof v === 'object') {
                sections.push({ title: k, icon: 'Document', rows: objToRows(v) })
            } else {
                simpleRows.push({ label: k, value: fmtVal(v), highlight: false })
            }
        })
        if (simpleRows.length) sections.unshift({ title: tabLabel, icon: 'Document', rows: simpleRows })
        return sections
    }
    return []
}
// 将抽取文本（"# 基础信息" 或 "基础信息：" 分组标题 + "- 标签：值" 列表项）解析为各 tab 分组结构
// 未匹配到任何分组标题时返回 null
const parseExtractText = (answer): Record<string, any[]> | null => {
    // 顶级分组标题 → tab 映射（顺序即优先级）
    const tabHeads = [
        { tab: 'base', keys: ['基础信息'], groupBase: true },
        { tab: 'qualification', keys: ['资格审查'] },
        { tab: 'purchase', keys: ['采购需求'] },
        { tab: 'score', keys: ['评分标准', '评标办法'] },
        { tab: 'reject', keys: ['废标', '无效投标'] },
        { tab: 'base', keys: ['其他重要事项', '其他'], title: '其他重要事项' },
    ]
    const matchHead = (name) => tabHeads.find(h => h.keys.some(k => name.includes(k)))
    // 去掉 markdown 加粗等标记（**xxx**）
    const cleanMd = (s) => String(s || '').replace(/\*\*/g, '').trim()
    const result: any = { base: [], qualification: [], purchase: [], score: [], reject: [] }
    let curSection: any = null
    let lastRow: any = null
    let hit = false
    String(answer).split(/\r?\n/).forEach(raw => {
        const line = raw.trim()
        if (!line) return
        // 顶级分组标题：兼容 markdown 风格 "# 基础信息" 和 "资格审查：" 两种格式
        let headName = ''
        const mdHead = line.match(/^#{1,6}\s*(.+?)\s*[：:]?$/)
        if (mdHead) {
            headName = mdHead[1].trim()
        } else {
            const colonHead = line.match(/^([^\s：:]{2,20})[：:]$/)
            if (colonHead) headName = colonHead[1].trim()
        }
        const head = headName && matchHead(headName)
        if (head) {
            hit = true
            curSection = { title: cleanMd(head.title || headName), icon: 'Document', rows: [], groupBase: !!head.groupBase }
            result[head.tab].push(curSection)
            lastRow = null
            return
        }
        if (!curSection) return
        const itemMatch = line.match(/^[-•*]\s*(.+)$/)
        const content = cleanMd(itemMatch ? itemMatch[1] : line)
        const idx = content.search(/[：:]/)
        if (itemMatch && idx > -1) {
            // "- 标签：值" 新行
            lastRow = {
                label: content.slice(0, idx).trim(),
                value: content.slice(idx + 1).trim() || EMPTY_TEXT,
                highlight: false,
            }
            curSection.rows.push(lastRow)
        } else if (lastRow) {
            // 无冒号的列表子项或普通行：续接到上一行
            lastRow.value = (lastRow.value === EMPTY_TEXT ? '' : lastRow.value + '\n') + content
        } else {
            lastRow = { label: content, value: EMPTY_TEXT, highlight: false }
            curSection.rows.push(lastRow)
        }
    })
    if (!hit) return null
    // 基础信息：按 项目信息/甲方信息/代理机构信息 分组，空分组补横杆占位行
    const baseSections: any = []
    result.base.forEach((sec: any) => {
        if (!sec.groupBase) {
            baseSections.push(sec)
            return
        }
        const groups = [
            { title: '项目信息', icon: 'Document', rows: [] as any[] },
            { title: '甲方信息', icon: 'User', rows: [] as any[] },
            { title: '代理机构信息', icon: 'OfficeBuilding', rows: [] as any[] },
        ]
        // 地址/联系人/电话等联系类行跟随前面出现的 招标人/代理机构 行归属
        let curGroup = 0
        sec.rows.forEach((row: any) => {
            if (/代理/.test(row.label)) {
                groups[2].rows.push(row)
                curGroup = 2
            } else if (/招标人|采购人|甲方/.test(row.label)) {
                groups[1].rows.push(row)
                curGroup = 1
            } else if (/^(地址|联系人|电话|电子邮件|邮箱)$/.test(row.label)) {
                groups[curGroup].rows.push(row)
            } else {
                groups[0].rows.push(row)
                curGroup = 0
            }
        })
        groups.forEach(g => {
            if (!g.rows.length) g.rows.push({ label: '内容', value: EMPTY_TEXT, highlight: false })
        })
        baseSections.push(...groups)
    })
    result.base = baseSections
    return result
}

// 解析关键信息提取结果为 tab → 分组列表 的映射
// 优先 JSON（按 tab 分组），其次固定文本格式，兜底把原文放入基础信息
// answer 为空返回 null
export const parseExtractToTabs = (answer): Record<string, any[]> | null => {
    if (!answer) return null
    let data = null
    if (typeof answer === 'object') {
        // 输出变量本身已是 JSON 对象
        data = answer
    } else {
        try {
            const text = String(answer).replace(/```(?:json)?/gi, '').trim()
            data = JSON.parse(text)
        } catch (e) {
            data = null
        }
    }
    const tabKeys = {
        base: ['base', '基础信息'],
        qualification: ['qualification', '资格审查'],
        purchase: ['purchase', '采购需求'],
        score: ['score', '评分标准'],
        reject: ['reject', '废标项', '偏离项'],
    }
    if (data && typeof data === 'object' && !Array.isArray(data)) {
        let hit = false
        const parsed: any = {}
        Object.keys(tabKeys).forEach(tab => {
            const names = tabKeys[tab]
            const val = data[names.find(k => data[k] !== undefined)]
            const sections = normalizeTab(val, names[1] || tab)
            if (sections.length) {
                hit = true
                parsed[tab] = sections
            }
        })
        if (hit) return parsed
    }
    // 其次按固定文本格式解析（"基础信息：\n- 项目名称：xxx" 形式）
    const textParsed = parseExtractText(answer)
    if (textParsed) return textParsed
    // 兜底：原文展示在基础信息
    return {
        base: [{
            title: '抽取结果',
            icon: 'Document',
            rows: [{ label: '内容', value: typeof answer === 'string' ? answer : JSON.stringify(answer), highlight: false }],
        }],
    }
}
