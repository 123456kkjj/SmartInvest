import { ElMessage } from 'element-plus'
const emptyMark = 'empty' // 写在id后面的，正文是否为空的标记

// 平铺数组：把多维度数组，递归转成一维数组
let oneLevelTitle = []
const tileData = (source, level = 0) => {
    if (level === 0) {
        oneLevelTitle = []
    }
    source.forEach(s => {
        oneLevelTitle.push({ ...s.data, level })
        if (s.children && s.children.length > 0) {
            tileData(s.children, level + 1)
        }
    })

    return oneLevelTitle
}

// 把平铺的数组，转成富文本
const toRichText = (tileData) => {
    let text = ''
    tileData.forEach((item)=>{
        // 如果无正文，显示三行空白占位
        // let emptyDom = ''
        const isNotFirstLevel = item.level !== 0
        const isContentEmpty = !item.content || item.content.length === 0

        if (isContentEmpty && isNotFirstLevel) {
            // emptyDom = `<span></span>`
            item.content = [{ id: '', content: '' }]
        }
        
        text += `<h${item.level + 1}>
                <em>${item.id}</em>
                <span>${item.label}<span>
                </h${item.level + 1}>`

        item.content.forEach(contentItem => {
            text += `<p>
                    <em>${item.id}</em>
                    <span>${contentItem?.content || ''}<span>
                </p>`
        })
    })
    return text
}

// 获取选中的dom
const getChooseDom = (editor) => {
    const posi = editor.selection
    if (!posi) {
        return null
    }
    const editorDom = document.getElementById('editor-container').querySelector('[data-slate-editor]')
    const target = editorDom.children[posi.anchor.path[0]]
    return target
}

// 获取富文本选中的Id
const getChooseId = (editor) => {
    const posi = editor.selection
    const editorDom = document.getElementById('editor-container').querySelector('[data-slate-editor]')
    const targetEl = editorDom.children[posi.anchor.path[0]]
    const targetId = getMarkId(targetEl)
    return targetId
}

// 获取dom下记录的Id
const getMarkId = (el) => {
    let targetId = el?.children?.[0]?.querySelector('em')?.children?.[0]?.innerHTML
    // 若当前段落无id标识，则往前依次找h6、h5、h4、h3、h2、h1，找到最近的标题下存在的id标识
    if (!targetId) {
        let prev = el.previousSibling
        const titleTags = ['H6', 'H5', 'H4', 'H3', 'H2', 'H1']

        while (prev) {
            if (titleTags.includes(prev.tagName)) {
                targetId = prev?.querySelector('em')?.children?.[0]?.innerHTML
                if (targetId) break
            }
            prev = prev.previousSibling
        }
    }
    return targetId
}

// 获取富文本选中的文本
const getChooseText = (editor) => {
    let str = ''
    editor.getFragment().forEach(item => {
        item.children.forEach(child => {
            const isId = child.italic
            if (!isId) {
                str += child.text
            }
        })
    })
    return str
}

// 判断是否有选中文字
const isChoose = (editor) => {
    if (!editor.selection) {
        return false
    }
    
    const anchor = JSON.stringify(editor.selection.anchor)
    const focus = JSON.stringify(editor.selection.focus)
    const isChoose = anchor !== focus
    return isChoose
}

const newDom = (newDivId) => {
    const newEle = document.createElement('div')
    newEle.setAttribute("id", newDivId)
    newEle.setAttribute("style","width: 100%;")
    return newEle
}

// 插入dom节点到target后面
const mountDom = (newEle, target) => {
    // 插入新的div
    if (!target) {
        ElMessage('请选中文本')
        return
    }
    const targetNext = target.nextSibling
    const targetParent = target.parentElement

    targetParent.insertBefore(newEle, targetNext)
}

// 把算法数据，转换成饼状图需要的格式
const dataTransToPieData = (originData) => {
    const data = []
    const dataName = []
    originData.x.forEach((xItem, index) => {
        const num = Math.floor(originData.y[index] * 10000) / 100
        const name = `${num}%-${xItem}`

        dataName.push(name)
        data.push({ name, value: num })
    })
    return { data, dataName }
}

// 获取最近的标题的id
const getPrevDom = (dom, line = 0) => {
    if (!dom) {
        return
    }
    
    const titleTag = ['h1', 'h2', 'h3', 'h4', 'h5', 'h6']
    const tag = dom.tagName.toLowerCase()
    if (titleTag.includes(tag)) {
        return {
            id: getMarkId(dom),
            line: line - 1
        }
    } else {
        return getPrevDom(dom.previousSibling, line + 1)
    }
}

const updateTDeep = (tree, targetId, params) => {
    tree.forEach(item => {
        const isTarget = item.data.id === targetId
        if (isTarget) {

            // 增加
            if (params.type === 'add') {
                // 以/n分割字符串，以段落保存
                let text = params.text
                try {
                    text = decodeURIComponent(params.text)
                } catch (e) {
                    console.error(e)
                }
                const tArr = text.split('\n')
                tArr.forEach(t => {
                    const d = { id: targetId, content: t }
                    item.data.content.push(d)
                })
            }
            // 替换
            else if (params.type === 'replace') {
                item.data.content.map((d, index) => {
                    const isMatch = d.content.includes(params.oldText)
                    if (isMatch) {
    
                        // 以/n分割字符串，以段落保存
                        let text = params.text
                        try {
                            text = decodeURIComponent(params.text)
                        } catch (e) {
                            console.error(e)
                        }
                        const tArr = text.split('\n')
                        tArr.forEach((t, tIndex) => {
                            
                            // 第一段替换
                            if (tIndex === 0) {
                                d.content = d.content.replace(params.oldText, t)
                            } else {
                                // 第二段，开始换行
                                const d = { id: targetId, content: t }
                                item.data.content.splice(index + tIndex, 0, d)
                            }
    
                        })
                    }
                    return d
                })
            }
            // 替换行
            else if (params.type === 'replaceLine') {
                // 若无内容，则添加一个对象
                let section = item.data.content[params.index]
                const isExist = Boolean(section)
                if (!isExist) {
                    item.data.content[params.index] = { id: targetId, content: '' }
                }
                
                item.data.content[params.index].content = params.text
            }
        } else if (item.children && item.children.length > 0) {
            updateTDeep(item.children, targetId, params)
        }
    })
    return tree
}

// 更新树的内容
const updateT = (targetId, params) => {
    const tree = JSON.parse(localStorage.getItem('articleInfo'))
    const t = updateTDeep(tree.article.response, targetId, params)
    tree.article.response = t

    localStorage.setItem('articleInfo', JSON.stringify(tree))
}

// 补全空缺的节点id
const completionId = (tree, type = 'updateText') => {
    tree.forEach(item => {
        // 无id时，增加一个随机id
        if (!item.data.id) {
            item.data.id = `fontcompletion-${new Date().getTime()}-${Math.floor(Math.random()*10000000)}-${Math.floor(Math.random()*10000000)}-${Math.floor(Math.random()*10000000)}`
            item.data.label = item.data.text
            item.data.content = []
        }
        if (type === 'updateLabel') {
            item.data.label = item.data.text
        }
        if (type === 'updateText') {
            item.data.text = item.data.label
        }
        if (item.children && item.children.length > 0) {
            return completionId(item.children, type)
        }
    })
    return tree
}

export {
    tileData,
    toRichText,
    getChooseDom,
    getChooseId,
    isChoose,
    getMarkId,
    getChooseText,
    newDom,
    mountDom,
    dataTransToPieData,
    getPrevDom,
    updateT,
    completionId,
}