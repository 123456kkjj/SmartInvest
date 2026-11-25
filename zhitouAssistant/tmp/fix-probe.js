const fs = require('fs')
let html = fs.readFileSync('dist/__docx_probe.html', 'utf8')
const anchor = "            if (value === 'inherit') return"
const add = anchor + `
            if (prop === 'display' && value === 'list-item') return
            if (/^(list-style|counter-)/.test(prop)) return`
if (!html.includes(anchor)) { console.log('未找到锚点'); process.exit(1) }
html = html.replace(anchor, add)
// 输出完整段落（不截断）
html = html.replace("p.outerHTML.slice(0, 300)", "p.outerHTML")
fs.writeFileSync('dist/__docx_probe.html', html)
console.log('探针已更新')
