import cloneDeep from 'lodash/cloneDeep'
import tinymce from 'tinymce'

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

// 选中右键菜单（editor 传入优先，缺省回退 activeEditor——Edge 焦点/多实例场景下 activeEditor 可能为 null）
export const chooseMenu = ({title, editor: ed}) => {
    const { beforeText, selectedText, afterText } = getFullTextContext(ed)
    
    let type = ''
    switch (title) {
        case '润色': type = 'mod'; break;
        case '改写': type = 'rew'; break;
        case '续写': type = 'con'; break;
        case '校对': type = 'chk'; break;
        case '灵感': type = 'ins'; break;
        case '智能填写': type = 'smartFill'; break;
        case 'AI助手': type = 'aiChat'; break;
        case '复制': type = 'copy'; break;
    }

    return {
        type,
        textParams: { beforeText, selectedText, afterText },
    }
}


// 判断是否有选中文字
export const isChoose = () => {
    const editor = tinymce.activeEditor
    if (!editor || !editor.selection) return false
    const selected = editor.selection.getContent({ format: 'text' });
    return selected.trim().length > 0;
}

// 获取整个编辑器的上下文本内容（ed 传入优先，缺省回退 activeEditor）
function getFullTextContext(ed) {
    const editor = ed || tinymce.activeEditor;
    if (!editor) return { beforeText: '', selectedText: '', afterText: '' };
    const fullText = editor.getContent({ format: 'text' });
    // 选中文本优先走 iframe 文档的 DOM Selection——实例 selection API 在部分环境静默返回空（与快捷菜单弹窗同根因），实例 API 作兜底
    let domSelected = '';
    try { domSelected = editor.getDoc?.()?.getSelection?.()?.toString() || '' } catch (e) { domSelected = '' }
    let instSelected = '';
    try { instSelected = editor.selection?.getContent({ format: 'text' }) || '' } catch (e) { instSelected = '' }
    const selectedText = domSelected || instSelected;

    // 序列化差异导致全文中匹配不到（-1）时退化为无上下文，不阻断 selectedText 主值
    const idx = selectedText ? fullText.indexOf(selectedText) : -1;
    const beforeText = idx >= 0 ? fullText.substring(0, idx) : '';
    const afterText = idx >= 0 ? fullText.substring(idx + selectedText.length) : '';

    return {
        beforeText,
        selectedText,
        afterText
    };
}


// 获取选中文本，在内容区域中的x,y（iframe 视口内的可视坐标，调用方叠加 iframe 的页面偏移）
export const getSelectionBottomLeftPosition = () => {
    const editor = tinymce.activeEditor;
    if (!editor || !editor.selection) return { x: 0, y: 0 };
    const range = editor.selection.getRng();
    const rects = Array.from(range.getClientRects());

    if (!rects.length) return { x: 0, y: 0 };

    let minLeft = Infinity;
    let maxBottom = -Infinity;

    rects.forEach(rect => {
        if (rect.left < minLeft) minLeft = rect.left;
        if (rect.bottom > maxBottom) maxBottom = rect.bottom;
    });

    return {
        x: minLeft,
        y: maxBottom
    };
}

// 获取制定class元素的高度，使用：getElementHeight('.test')
export const getElementHeight = (classOrId) => {
    const el = document.querySelector(classOrId)
    return el.offsetHeight
}
// 获取制定class元素的宽度，使用：getElementWidth('.test')
export const getElementWidth = (classOrId) => {
    const el = document.querySelector(classOrId)
    return el.offsetWidth
}