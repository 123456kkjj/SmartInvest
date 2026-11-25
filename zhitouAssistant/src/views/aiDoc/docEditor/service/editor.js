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
// 树节点  多为数组转为一维数组
let treeArr = []
const treeDataToOne = (source) => {
    // console.log('source',source);
    if (source[0].root === true) {
        treeArr = []
    }
    source.forEach(s => {
        treeArr.push(s.label)
        if (s.children && s.children.length > 0) {
            treeDataToOne(s.children)
        }
    })
    return treeArr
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
//将string 转换为树结构
//提取markdown 数据
const extractMarkdownOutline=(input)=> {
    // 方法1: 直接处理字符串（推荐）
    if (typeof input === 'string') {
        // 尝试匹配 Markdown 代码块
        const markdownMatch = input.match(/```(?:markdown)?\s*([\s\S]*?)\s*```/);
        
        if (markdownMatch) {
            return markdownMatch[1].trim();
        }
        
        // 如果没匹配到代码块，尝试直接提取内容
        const fallbackMatch = input.match(/# 标书框架[\s\S]*/);
        return fallbackMatch ? fallbackMatch[0].trim() : '';
    }
    
    // 方法2: 如果输入是对象（已解析的JSON）
    if (typeof input === 'object' && input.outline) {
        return extractMarkdownOutline(input.outline);
    }
    
    return '';
}
// 匹配test
const toTreeData= (data) => {
    const inputData = data;
    const lines = inputData.split('\n').filter(line => line.trim() !== '');
    
    // 处理带#的根节点数据
    const rootData = lines.find(line => line.trim().startsWith('#')) || '';
    const rootLabel = rootData.replace(/^#+\s*/, '').trim();
    
    const root = { 
        children: [],
        data: {
            content: [],
            id: generateUUID(),
            label: rootLabel,
            text: rootLabel
        },
        istree: true
    };
    
    const levelStack = [root];
    
    lines.forEach(line => {
        if (line.trim().startsWith('#')) return; // 跳过根节点行
        
        const trimmedLine = line.trim();
        if (!trimmedLine) return;
        
        const indentCount = line.search(/\S|$/);
        let level = Math.floor(indentCount / 2) + 1;
        level = Math.max(1, level);
        
        // 解析标题和内容
        let label = trimmedLine;
        let text = trimmedLine;
        
        // 生成节点
        const node = {
            children: [],
            data: {
                content: [],
                id: generateUUID(),
                label: label,
                text: text
            }
        };
        
        // 调整层级栈
        while (levelStack.length > level) {
            levelStack.pop();
        }
        
        // 挂载到父节点
        const parent = levelStack[levelStack.length - 1];
        parent.children.push(node);
        
        // 更新层级栈
        levelStack.push(node);
    });
    
    // 返回与dataa一致的数组形式
    return [{
        children: root.children,
        data: root.data,
        istree: true
    }];
};
//匹配test2
const toTreeData1 = (data) => {
    const inputData = data;
    const lines = inputData.split('\n').filter(line => line.trim() !== '');
    
    // 处理带#的根节点数据
    const rootData = lines.find(line => line.trim().startsWith('#')) || '';
    const rootLabel = rootData.replace(/^#+\s*/, '').trim();
    
    const root = { 
        children: [],
        data: {
            content: [],
            id: generateUUID(),
            label: rootLabel,
            text: rootLabel
        },
        istree: true
    };
    
    const levelStack = [root];
    
    lines.forEach(line => {
        if (line.trim().startsWith('#')) return; // 跳过根节点行
        
        const trimmedLine = line.trim();
        if (!trimmedLine) return;
        
        // 解析编号层级（修复部分）
        let level = 1;
        const chineseNumMatch = trimmedLine.match(/^([一二三四五六七八九十]+)、/);
        if (chineseNumMatch) {
            level = 1; // 中文数字编号为一级（如：一、）
        } else {
            const arabicNumMatch = trimmedLine.match(/^(\d+\.)+\d+、/);
            if (arabicNumMatch) {
                // 阿拉伯数字编号根据点的数量确定层级（如：1.1、为二级，4.1.1、为三级）
                level = arabicNumMatch[0].split('.').length;
            } else {
                // 处理其他可能的编号格式（如：(1)、①等）
                const otherNumMatch = trimmedLine.match(/^[(①②③④⑤⑥⑦⑧⑨⑩]+/);//(/^[\(\[①②③④⑤⑥⑦⑧⑨⑩]+/);
                if (otherNumMatch) {
                    // 假设这类编号为三级
                    level = 3;
                }
            }
        }
        
        // 解析标题和内容
        let label = trimmedLine;
        let text = trimmedLine;
        
        // 生成节点
        const node = {
            children: [],
            data: {
                content: [],
                id: generateUUID(),
                label: label,
                text: text
            }
        };
        
        // 调整层级栈
        while (levelStack.length > level) {
            levelStack.pop();
        }
        
        // 挂载到父节点
        const parent = levelStack[levelStack.length - 1];
        parent.children.push(node);
        
        // 更新层级栈
        levelStack.push(node);
    });
    
    // 返回与dataa一致的数组形式
    return [{
        children: root.children,
        data: root.data,
        istree: true
    }];
};
//匹配test3
const toTreeData2 = (data) => {
    const inputData = data;
    const lines = inputData.split('\n').filter(line => line.trim() !== '');
    
    // 找到根节点行（#开头的行）
    const rootLine = lines.find(line => line.trim().startsWith('#'));
    if (!rootLine) {
        return []; // 没有根节点，返回空数组
    }
    
    const rootLabel = rootLine.replace(/^#+\s*/, '').trim();
    const root = {
        children: [],
        data: {
            content: [],
            id: generateUUID(),
            label: rootLabel,
            text: rootLabel
        },
        istree: true
    };
    
    const levelStack = [root];
    
    // 处理除根节点外的其他行
    lines.slice(1).forEach(line => {
        const trimmedLine = line.trim();
        if (!trimmedLine) return;
        
        // 解析Markdown标题层级
        const headingMatch = trimmedLine.match(/^(#{1,6})\s+(.*)/);
        if (headingMatch) {
            const level = headingMatch[1].length; // #的数量即层级
            const label = headingMatch[2].trim();
            
            // 层级1是根节点，子节点从层级2开始（adjustedLevel = level - 1）
            const adjustedLevel = level - 1;
            
            // 生成节点
            const node = {
                children: [],
                data: {
                    content: [],
                    id: generateUUID(),
                    label: label,
                    text: label
                }
            };
            
            // 调整层级栈
            while (levelStack.length > adjustedLevel) {
                levelStack.pop();
            }
            
            // 挂载到父节点
            const parent = levelStack[levelStack.length - 1];
            parent.children.push(node);
            
            // 更新层级栈
            levelStack.push(node);
        }
    });
    
    return [root];
};
const toTreeData22 = (data) => {
    const inputData = data;
    const lines = inputData.split('\n').filter(line => line.trim() !== '');
    
    // 存储所有根节点
    const roots = [];
    const levelStack = [];
    
    lines.forEach(line => {
        const trimmedLine = line.trim();
        if (!trimmedLine) return;
        
        // 解析Markdown标题层级
        const headingMatch = trimmedLine.match(/^(#{1,6})\s+(.*)/);
        if (headingMatch) {
            const level = headingMatch[1].length; // #的数量即层级
            const label = headingMatch[2].trim();
            
            // 生成节点
            const node = {
                children: [],
                data: {
                    content: [],
                    id: generateUUID(),
                    label: label,
                    text: label
                },
                // 只有顶级节点(level=1)才标记istree
                istree: level === 1
            };
            
            // 调整层级栈 - 只保留比当前层级小的节点
            while (levelStack.length > 0 && levelStack[levelStack.length - 1].level >= level) {
                levelStack.pop();
            }
            
            // 挂载节点
            if (levelStack.length > 0) {
                // 有父节点
                const parent = levelStack[levelStack.length - 1].node;
                parent.children.push(node);
            } else {
                // 无父节点，作为根节点
                roots.push(node);
            }
            
            // 将当前节点入栈（存储层级和节点）
            levelStack.push({ level, node });
        }
    });
    
    return roots.length > 0 ? roots : [];
};
//匹配test3和test4
const toTreeData3 = (data) => {
    const inputData = data;
    const lines = inputData.split('\n').filter(line => line.trim() !== '');
    
    // 找到根节点行（#开头的行）
    const rootLine = lines.find(line => line.trim().startsWith('#'));
    if (!rootLine) {
        return []; // 没有根节点，返回空数组
    }
    
    const rootLabel = rootLine.replace(/^#+\s*/, '').trim();
    const root = {
        children: [],
        data: {
            content: [],
            id: generateUUID(),
            label: rootLabel,
            text: rootLabel
        },
        istree: true
    };
    
    const levelStack = [root];
    
    // 处理除根节点外的其他行
    lines.slice(1).forEach(line => {
        const trimmedLine = line.trim();
        if (!trimmedLine) return;
        
        // 解析Markdown标题层级
        const headingMatch = trimmedLine.match(/^(#{1,6})\s+(.*)/);
        if (headingMatch) {
            const level = headingMatch[1].length; // #的数量即层级
            const label = headingMatch[2].trim();
            addNode(level, label);
            return;
        }
        
        // 解析列表项（无序列表和有序列表）
        const listMatch = line.match(/^(\s*)(?:-|\d+\.)\s+(.*)/);
        if (listMatch) {
            const indentation = listMatch[1].length;
            const label = listMatch[2].trim();
            // 根据缩进计算层级（每2个空格为1级）
            const indentationLevel = Math.floor(indentation / 2);
            const currentLevel = levelStack.length - 1;
            const level = currentLevel + 1 + indentationLevel;
            addNode(level, label);
            return;
        }
    });
    
    // 添加节点的辅助函数
    function addNode(level, label) {
        // 层级不能超过栈深度+1
        if (level > levelStack.length) {
            level = levelStack.length;
        }
        
        // 调整层级栈
        while (levelStack.length > level) {
            levelStack.pop();
        }
        
        // 生成节点
        const node = {
            children: [],
            data: {
                content: [],
                id: generateUUID(),
                label: label,
                text: label
            }
        };
        
        // 添加到父节点
        const parent = levelStack[levelStack.length - 1];
        parent.children.push(node);
        
        // 更新层级栈
        levelStack.push(node);
    }
    
    return [root];
};
// 匹配 etree格式结构
const toElTreeData = (data) => {
    const inputData = data;
    const lines = inputData.split('\n').filter(line => line.trim() !== '');
    
    // 找到根节点行（#开头的行）
    const rootLine = lines.find(line => line.trim().startsWith('#'));
    if (!rootLine) {
        return []; // 没有根节点，返回空数组
    }
    
    const rootLabel = rootLine.replace(/^#+\s*/, '').trim();
    const root = {
        children: [],
        // data: {
        //     content: [],
            id: generateUUID(),
            label: rootLabel,
        //     text: rootLabel
        // },
        // istree: true
    };
    
    const levelStack = [root];
    
    // 处理除根节点外的其他行
    lines.slice(1).forEach(line => {
        const trimmedLine = line.trim();
        if (!trimmedLine) return;
        
        // 解析Markdown标题层级
        const headingMatch = trimmedLine.match(/^(#{1,6})\s+(.*)/);
        if (headingMatch) {
            const level = headingMatch[1].length; // #的数量即层级
            const label = headingMatch[2].trim();
            addNode(level, label);
            return;
        }
        
        // 解析列表项（无序列表和有序列表）
        const listMatch = line.match(/^(\s*)(?:-|\d+\.)\s+(.*)/);
        if (listMatch) {
            const indentation = listMatch[1].length;
            const label = listMatch[2].trim();
            // 根据缩进计算层级（每2个空格为1级）
            const indentationLevel = Math.floor(indentation / 2);
            const currentLevel = levelStack.length - 1;
            const level = currentLevel + 1 + indentationLevel;
            addNode(level, label);
            return;
        }
    });
    
    // 添加节点的辅助函数
    function addNode(level, label) {
        // 层级不能超过栈深度+1
        if (level > levelStack.length) {
            level = levelStack.length;
        }
        
        // 调整层级栈
        while (levelStack.length > level) {
            levelStack.pop();
        }
        
        // 生成节点
        const node = {
            children: [],
            // data: {
            //     content: [],
                id: generateUUID(),
                label: label,
            //     text: label
            // }
        };
        
        // 添加到父节点
        const parent = levelStack[levelStack.length - 1];
        parent.children.push(node);
        
        // 更新层级栈
        levelStack.push(node);
    }
    
    return [root];
};
function generateUUID() {
    return `fontcompletion-${new Date().getTime()}-${Math.floor(Math.random()*10000000)}-${Math.floor(Math.random()*10000000)}-${Math.floor(Math.random()*10000000)}`;
}
// 将一维数组转为makedown 形式
function treeDataToMarkdown (data) {
    let markdown = ''
    data.forEach(item => {
        const headingLevel = Math.min(item.level + 1, 6)
        const hashes = '#'.repeat(headingLevel)
        markdown += `${hashes} ${item.text}`
    });
    return markdown;
}
function treeDataToString (data) {
    let markdown = ''
    data.forEach(item => {
        // 直接添加文本内容，每条后添加一个换行符
        markdown += `${item.text}`+`\n`
    });
    return markdown;
}
 const transBreakToPara = (text) => {
            // console.log('transBreakToPara', text); //标题span如何区分有数字的
             // 返回内容中的字面 \n（反斜杠+n 两个字符）统一转为真实换行，避免被当作文字展示
             const paragraphs = String(text || '').replace(/\\n/g, '\n').split(/\n+/);
             const html = paragraphs.map(p => {
                if (!p.trim()) return '';
                
                // 检查Markdown风格的标题（允许 # 后无空格）
                const mdMatch = p.match(/^(#{1,6})\s*(.+)$/);
                if (mdMatch) {
                    const level = Math.min(mdMatch[1].length, 6);
                    return `<h${level}>${mdMatch[2]}</h${level}>`;
                }
                
                // 检查数字编号标题
                const numMatch = p.match(/^(\d+(\.\d+)*)\s+(.+)$/);
                if (numMatch) {
                    const level = Math.min(numMatch[1].split('.').length, 6);
                    return `<h${level}>${p}</h${level}>`;
                }
                
                // 检查一级标题（只有数字后跟点的情况）
                const firstLevelMatch = p.match(/^(\d+)\.\s+(.+)$/);
                if (firstLevelMatch) {
                    return `<h1>${p}</h1>`;
                }
                
                // 普通段落
                return `<p>${p}</p>`;
            }).join('');
            
            return html;
    }
//将商务标目录整合成h等级标签
const processHtmlData = (node, level = 1)=>{
    let result = '';
    if (Array.isArray(node)) {
        // 如果是数组，遍历处理每个元素
        for (const item of node) {
            result += processHtmlData(item, level);
        }
    } else {
        // 处理当前节点的label
        result += `<h${level}>${node.label}</h${level}>`;
        // 如果有children，递归处理
        if (node.children && node.children.length > 0) {
            result += processHtmlData(node.children, level + 1);
        }
    }
    return result;
}
// 大纲数据-转化为tree数据
const transformTreeData=(data)=> {
    if (!data || !data.length) return [];
    
    return data.map(item => {
        const newNode = {
            id: item.data?.id || item.id,
            label: item.data?.label || item.label,
            children: []
        };
        if (item.children && item.children.length) {
            newNode.children = transformTreeData(item.children);
        }
        return newNode;
    });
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
    toTreeData,
    toTreeData1,
    toTreeData2,
    toTreeData3,
    treeDataToMarkdown,
    treeDataToString,
    extractMarkdownOutline,
    toTreeData22,
    toElTreeData,
    generateUUID,
    treeDataToOne,
    transBreakToPara,
    processHtmlData,
    transformTreeData
}