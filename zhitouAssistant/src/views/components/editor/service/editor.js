import cloneDeep from 'lodash/cloneDeep'
import { Editor, Node } from 'slate'

let lastCursorDom

// 当问数功能开启时，鼠标点击是否落在问数容器外
const isOpenBoxAndClickOutBox = (e) => {
    return false
}
// 右键点击，展示菜单
export const getMenuConfig = (e) => {
    // 当问数功能开启时，鼠标点击是否落在问数容器外，落在外部则不响应
    const isClickOutBox = isOpenBoxAndClickOutBox(e)
    if (isClickOutBox) {
        e.preventDefault()
        e.stopPropagation() // 阻止事件冒泡
        return {
            show: false,
            x: 0,
            y: 0,
        }
    }

    const isInAskQuestion = e.target.closest('[id="askQuestion"]')
    if (isInAskQuestion) {
        return
    }
    e.preventDefault()

    return {
        show: true,
        x: e.pageX,
        y: e.pageY
    }
}

// 记录最后点击的Dom
export const logLastCursorDom = (e) => {
    // 点击落在文本、元素中时，则认为落在editor范围内
    const isInRightMenu = e.target.closest('#rightMenu')
    const isInEditor = e.target.closest('[data-slate-node="element"]')
    if (!isInEditor || isInRightMenu) {
        return
    }
 
    if (isInEditor) {
        lastCursorDom = isInEditor
    }
}

// 选中右键菜单
export const chooseMenu = ({title, editor}) => {
    if (!editor.selection) {
        return false
    }
    const { beforeText, selectedText, afterText } = getFullTextContext(editor)
    console.log({beforeText, selectedText, afterText})
    
    let type = ''
    switch (title) {
        case '润色': type = 'mod'; break;
        case '改写': type = 'rew'; break;
        case '续写': type = 'con'; break;
        case '校对': type = 'chk'; break;
        case '灵感': type = 'ins'; break;
        case 'AI助手': type = 'aiChat'; break;
        case '复制': type = 'copy'; break;
    }

    return {
        type,
        textParams: { beforeText, selectedText, afterText },
    }
}

// 文本高亮
const addHighlight = (targetDom, selectedText, editor) => {
    if (!targetDom) {
        return
    }

    editor.addMark('bgColor', 'rgb(179, 215, 254)')
}

// 移除文本高亮
export const removeHighlight = (editor, selected) => {
    selectText(editor, selected)
    try {
        editor.removeMark('bgColor')
    } catch (e) { console.log() }
}

// 选中指定区域
export const selectText = (editor, selection) => {
    const s = cloneDeep(selection) // 避免 Proxy
    try {
        editor.select(s)
    } catch (e) { console.log() }
}

// 判断是否有选中文字
export const isChoose = (editor) => {
    if (!editor.selection) {
        return false
    }
    
    console.log(editor.selection.anchor)
    let isChoose = false
    try {
        const anchor = JSON.stringify(editor?.selection?.anchor)
        const focus = JSON.stringify(editor?.selection?.focus)
        isChoose = anchor !== focus
    }
    catch (e) { console.log() }

    return isChoose
}

// 获取整个编辑器的上下文本内容
function getFullTextContext(editor) {
    const { selection } = editor;
    if (!selection || !editor.selection.anchor || !editor.selection.focus) {
        return {
            beforeText: '',
            selectedText: '',
            afterText: ''
        };
    }

    const [start, end] = Editor.edges(editor, selection);
    const selectedText = Editor.string(editor, selection);

    const beforeRange = {
        anchor: { path: [0, 0], offset: 0 },
        focus: start
    };

    const afterRange = {
        anchor: end,
        focus: Editor.end(editor, [])
    };

    const beforeText = Editor.string(editor, beforeRange);
    const afterText = Editor.string(editor, afterRange);

    return {
        beforeText,
        selectedText,
        afterText
    };
}
