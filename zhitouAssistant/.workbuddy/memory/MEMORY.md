# 项目长期笔记（zhitouAssistant）

## AI写作四步向导（src/views/aiDoc/outline/）
- 步骤组件：step1（上传/解析招标文件）→ stepExtract（第2步 关键信息抽取）→ stepOutline（第3步 大纲生成）→ docEditor/index.vue（第4步 标书智写）。
- 大纲树节点结构：`{ children, data: { id, label, text, content[] } }`，章=1级，小节最深4级；chapters 是 form.outline[0].children 的引用，操作即同步。
- 章标题约定：label 带"第X章"前缀时 getChapterTitle 原样展示，否则按位置自动补前缀；任何结构变更（增删/移动/设为子章节）后必须调 renumberChapters() 重排章号与小节编号。renumberChapters 重排时**保留原编号风格**（原阿拉伯→阿拉伯 i+1，原中文→toChineseNum(i+1)，支持 1-99 不降级），勿再用 `chapterNums[i] || i+1`（数组只到 10，会混排）。
- sectionNode.vue 递归渲染小节，编辑事件（addChild/removeChild/updateNode）逐层冒泡到 stepOutline。

## 第4步"从原文档抽取"（docEditor/index.vue extractSectionFromOriginal）
- 四条路径按优先级：**⓪投标文件模板抽取**（extractFromBidTemplate，bidTemplateId 存在时最优先，走 styledSectionExtract.ts 的 extractSectionFromStyledDoc——**独立的标题匹配/切片逻辑，易遗漏**）①docx 带样式（IndexedDB 原文 + docx-preview，边界由 parseBlocks 决定）②MinerU content_list 结构化块（findSectionBlockRange）③markdown 全文兜底（patternRank/sliceSection）。排查定位问题先看控制台日志确认走了哪条（`[bid-template]`/`[extract]`/`[styled-extract]` 前缀）。
- 章节编号体系要兼容：第X章/部分、中文序号（一、）、阿拉伯条目（4、）、多级（1.1）、字母+数字（A4、）；正则统一维护在 patternRank / looksLikeChapterHead / plainTitle / stripTitleNo / normLineKey。
- 标题匹配三档：精确（plainTitle）→ 目录同名（getChapterPlainTitles + looksLikeCatalogTitle，只取一级章）→ 宽松（normTitleLoose + isTitleLike：去括号标点、互相包含或字符覆盖率≥0.7），覆盖目录与原文"同名不同写法"。**isTitleLike 覆盖率分母必须用较长串**（短串高占比只是"局部共享词组"：如"公司授权书格式"vs"法定代表人证明或公司授权书"按短串 5/7=0.71 误判同名，按长串 5/11=0.45 正确排除）；块路径 findSectionTitleMatches 有目录条目过滤（点线+页码），防目录页+正文双套章节文档命中目录区。
- 边界判定防误判规则：>30字符、标点结尾、冒号结尾（表单标签）的行不算标题；同名重复标题（居中装饰标题）跳过——**用包含判定**（`stripped === target || target.includes(stripped)`，居中大标题常是节标题简略版如节"法定代表人证明格式"内居中标题"法定代表人证明"，完全相等会漏判导致正文整体截断；且装饰标题可能带标题样式被判为 h 标签命中 rank 边界）；**含冒号（不止结尾）的无编号标题块/markdown 标题行不算边界**——MinerU 常把加粗称呼行/表单行（如"致：XX公司"）误判为标题，编号标题（"第X章：标题"）走 looksLikeChapterHead/patternRank 分支不受影响；markdown 兜底 fallback 要求 bodyLen>10，避免返回"只有标题"的空章节。
- 带样式切片统一走 **DOM Range**（两标题块间全部 DOM 内容，含嵌套表格单元格/浮动文本框内的段落——顶层块 slice 只收顶层 p/table 会漏抽此类内容），失败回退块 slice；目录条目过滤（点线+页码）+ 空区间跳下一候选（按切片后去标题的实际文本判定，**非块数差**——嵌套内容场景块号相邻但 Range 有内容）。诊断日志：`[bid-template] 模板标题候选`（块号+文本+匹配度）/`模板章节切片`（区间文本长度+开头摘要）。
- 格式还原：智能体填充返回会丢失模板内联排版样式 → 写入前 `restoreTemplateStyles` **按类别统计恢复**（模板正文 p 字号/字体众数→内容正文 p；模板居中块字号众数→内容居中 p；模板各 h 层级样式→内容 h 块；恢复后清块内子孙 font-size 防小字号覆盖继承；勿用逐块文本配对——智能体改写填空后配对脆弱，实测恢复率仅 17/33）；cleanGeneratedHtml 的正文 12pt 统一已改为**无内联字号才兜底**（勿改回强制覆盖，会抹平恢复的格式）。replaceSectionContent 的重复标题去重已扩展到非 h 块（模板抽取内容的标题是带样式的 p，docx-preview 不生成 h）。

## 第4步 GI 智能问答（docEditor/components/giChatPanel.vue）
- 走 Dify `/v1/chat-messages`（DifyAnswerApiKey，智投聊天助手应用 8cc22820@10.62.32.69），conversation_id 维持多轮；回答流过滤思考内容（stripThinking，raw 累积派生）。
- 每次提问携带最新标书正文：宿主 `getTenderContentForChat()`（htmlToPageText(getCurrentArticle())，TinyMCE 实时内容优先，上限 50000 字符）经 prop `get-tender-content` 注入面板，`buildTenderInputs()` 放入 `inputs.tender_content`。**上送策略为"变化才上送"**：面板维护 `lastTenderContent` 基准，变化/首次传全文并更新基准，同会话未变化传空（用户确认，不用标记文本），会话未建立兜底重传全文。Dify inputs 无跨轮记忆，未变化轮要拿全文需 Dify 配会话变量（Chatflow）按空值沿用。

## 快捷操作弹窗（选中文本触发，editor.vue）
- **两个页面共用一份组件**：AI写作第4步（outline/index.vue:32 import docEditor/index.vue）与我的文档（myFiles → router.push('/aiDoc/docEditor')）都指向 `docEditor/components/editor.vue`——修复只需改这一个文件。editor copy.vue 是死备份、views/components/editor/index.vue 无人引用、wangdao 模块是 wangEditor 老版本，均不在用。
- 触发链路：template `@mouseup` → onMouseup → showRightMenu → showTextMenu(e?)（无参走 else 分支直接 rightMenuShow=true）→ 选区定位（iframe 视口坐标 + `#tinyEditor_ifr` getBoundingClientRect 偏移叠加，勿写死侧边栏/头部宽度）。
- **Edge 兼容关键**：TinyMCE 编辑器事件层 MouseUp 在 Edge 部分版本不派发/时机不稳定，@mouseup 链路会断；不能只依赖 tinymce-vue 白名单事件（bindHandlers 白名单机制）。修复模式：onEditorInit → bindSelectionFallbackListeners（幂等：doc 相同 return，换绑前解绑旧 doc，keep-alive 重新 init 再走 @init 换绑），在 TinyMCE iframe 文档上直接绑定**原生**事件——`mouseup`（setTimeout(0) 下一帧判定，只弹不收）+ `selectionchange`（150ms 去抖）+ TinyMCE `NodeChange`（quickbars 同源机制，Blink 下可靠，与 selectionchange 共用去抖），共用 suppressSelMenuAt 抑制窗口（程序性恢复选区 500ms 内不弹）；onUnmounted 统一 unbindSelectionFallbackListeners()（含 boundEditorInst.off('NodeChange')）；onMounted 有 300ms 轮询补绑定兜底（@init 丢失也能绑定，editorDoc 非空即停、15s 上限）。
- **最终根因与方案（勿依赖 TinyMCE 实例 selection API）**：用户环境实测四路事件全部派发、但实例 `selection.getContent()` 静默返回空——实例层与文档层脱节。选区判定与定位一律走 **iframe 文档的 DOM Selection**：getEditorDomSelection()（editorDoc.getSelection()，事件即从该文档派发所以选区必属于它）→ isChooseOwn（sel.toString().trim()）/getOwnSelectionBottomLeft（range.getClientRects()，try/catch 兜底 {x:0,y:0} 不阻断弹窗）。activeEditor/实例指错类问题整体绕行（activeEditor 依赖焦点派发，Edge 下可为 null）。菜单动作 chooseMenu 传本组件实例（service 端 null 守卫）。遗留：replaceSelectedContent/iText/recordCursorBookmark 仍用 activeEditor（有 null 守卫）。
- **调试开关**：`localStorage.setItem('rmDebug','1')` 刷新后输出 `[快捷菜单]` 触发链路日志（含 DOM选中字数 vs 实例选中字数对比），`removeItem` 关闭；生产默认无噪。
- **菜单动作取数同样绕行实例 API**：service/editor.js `getFullTextContext` 的 selectedText 走 DOM Selection 优先（实例兜底，indexOf 有 -1 保护）；editor.vue `onChooseMenu` 前先调 `syncInstanceSelectionFromDom()`（`inst.selection.setRng(DOM Range)`）反向同步实例层——同步后选中HTML/书签/回填等实例 API 全部恢复（治本），DOM 取数为兜底。遗留：replaceSelectedContent/iText/recordCursorBookmark 仍用 activeEditor（有 null 守卫，但入口已同步选区）。
- **tinymce 不挂 window 全局**（webpack 打包，vue.config.js 无 externals）：控制台诊断须用 DOM API；`tinymce.editors` 运行时存在但官方 TS 类型未声明，用 `(tinymce as any)` 访问。editor id 链路已源码验证：tinymce-vue `elementId = props.id` → TinyMCE 以元素 id 作 editor id → iframe id = `id+'_ifr'`，故 tinymce.get('tinyEditor') 与 '#tinyEditor_ifr' 有效。
- **改 lang="ts" 的 vue 文件后必须过 tsc 类型检查**（ESLint 不查类型，CI 的 fork-ts-checker 直接阻塞构建，已踩两次：unknown[] 需 as DOMRect[]、editors 需 as any）。隔离验证法：`.workbuddy/tmp/` 放测试 ts + tsconfig（strict + lib es2020,dom + types:[] + moduleResolution node），`npx tsc -p` 编译，可真实 import 项目依赖的包类型。

## 侧边菜单折叠（isMenuCollapse 全局机制）
- **布局层统一接管**：aiDocLayout.vue `watch(route.path, immediate)` 按 MENU_COLLAPSE_PAGES（['/aiDoc/docEditor']）设置收起/展开——**勿在页面级 onMounted/onBeforeUnmount 写菜单状态**：卸载钩子顺序竞态（旧页 unmount 的"恢复展开"会覆盖新页的收起设置），是"进入页面菜单没收起"类间歇异常的根源。向导内部 setMenuByStep（第4步收起）是唯一页面级写入例外，属向导容器自治。**我的文档列表页（/aiDoc/myFiles）用户明确不要折叠**（进入保持展开，无开关），勿再为列表页加折叠。
- 页面侧只提供开关：左下角 menu-toggle（Expand/Fold 图标 main.ts 全量注册）调 `store.commit('others/updateDict', {name:'isMenuCollapse'})`；侧栏收起表现 = sidebar-iscollapse 类（width:0 整体隐藏）+ el-menu :collapse。布局无 keep-alive（router-view key=route.name），页面每次进入重 mount。
- 环境：vue-cli build 清理 dist 会触发宿主 safe-delete 防护（SAFE_DELETE_BULK_CONFIRM_REQUIRED，rimraf 批量删≥50 文件），构建须 dangerouslyDisableSandbox 非沙箱重跑。

## 富文本工具栏配置（字号/行距/字体）
- 编辑器在用配置是 `src/assets/js/tinyEditorConfig.ts` 的 initConfig——字号/行距是自定义菜单按钮（`addMenuButton('customfontsize'/'customlineheight')` 内的数组）。`tinyEditorBaseConfig.ts` 的 fontSize 等数组**不是**编辑器实际配置（仅被 system/aiDocManage/templateManage 引用），调编辑器字号勿改它。

## 编辑器性能（流式生成大文档防卡死）
- 核心瓶颈：SSE 分片 → watch prop.data → form.editor 赋值 → tinymce-vue 全量 setContent（O(n²)）。**必须节流**：editor.vue watch prop.data 用 250ms throttle（leading+trailing，timer 复用），saveDoc/exportFullArticle 前调 `flushPendingUpdate()` 闭合 trailing 时序差。
- 二轮优化（增量渲染）：新内容以 renderedHtml 为前缀（流式累积）时 tryAppendIncrementally 只把新增部分 `body.insertAdjacentHTML('beforeend', safePart)`（O(delta)），不再全量 setContent。安全边界 BLOCK_CLOSE_RE 只认容器级闭合（p/div/h[1-6]/blockquote/section/figure/table/ul/ol），**li/tr/td/th 不算**（外层未闭合时内层截断产生残缺结构）；切断的标签留 pendingDelta 下窗口补全。**非终态全量只渲染安全闭合部分**——直接全量渲染未闭合内容会被浏览器容错自动闭合，DOM 与字符串基准不等价，后续增量会产生内容重复/段落拆裂；无安全边界时渲染空。forceFull（flushPendingUpdate：保存/导出/流结束）渲染完整容错版对齐。DOM 插入异常 try/catch 降级全量。
- 图片懒加载：applyLazyLoadingToImages 给编辑区 img 注入 `loading="lazy"`（全量 setContent 后 + 增量插入的新增节点），视口外图片不解码不绘制——多图大文档打开/渲染提速；loading 属性是否随草稿持久化不影响功能（每次打开重新注入）。
- 三轮优化（渲染虚拟化）：ensureContentVisibilityCss 幂等注入一次 `<style>`（#mce-cv-style）到 TinyMCE iframe document——`content-visibility:auto; contain-intrinsic-size:auto 88px` 作用于容器级块（p/div/h1-6/ul/ol/table/figure/blockquote/section），视口外的块跳过布局/绘制/图片解码但 **DOM 完整保留**（选区/全选/undo/查找/目录跳转全兼容），滚动接近自动渲染；不支持该特性的浏览器忽略规则无副作用。**DOM 卸载式虚拟滚动在 TinyMCE 不可行**（连续 DOM 架构，卸载破坏跨视口选区/undo/查找，自研等于重写编辑器，Google Docs 级工程量）。图片主动换源回收（IntersectionObserver + data-src 占位）评估后暂不做：只省位图内存（base64 字符串仍占 HTML），且需与 TinyMCE 序列化隔离（保存前还原 src），收益低复杂度高；浏览器解码缓存 LRU 已自动回收滚出视口的位图。
- 滚动也是 reflow 源：smartScroll.forceScrollToBottom / scrollToBottom.scroll 读写 scrollHeight，分片级调用合并为 `scheduleScrollToBottom()`（单一 pending timer 50ms）。
- deepCopy 大字符串无意义（lodash cloneDeep 对原始值直接返回），勿在分片路径调用。
- Dify 应用编排页面（/app/<id>/develop）保存的 HTML 只含界面外壳 + 官方 API 文档（inputs 键值对与提示词编排变量对应），应用 DSL 本身是运行时加载，不在 HTML 里；文件超 18 万 tokens 不能直接 Read，需用 Python 提取。
