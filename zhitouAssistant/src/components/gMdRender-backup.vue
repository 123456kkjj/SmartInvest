<template>
    <div class="md" v-if="content" v-html="markdown.render(content)" @click="handleClick"></div>
</template>
<script lang="ts">
import { defineComponent } from 'vue'
import MarkdownIt from "markdown-it"
import markdownTexmath from "markdown-it-texmath"
import hljs from "highlight.js";
import "highlight.js/styles/atom-one-dark.css"; // 代码高亮样式
import { copyHandler } from '@/utils';

const markdown = new MarkdownIt({
  highlight: function (str, lang) {
    return transferToDom(str, lang)
  },
}).use(markdownTexmath)

const transferToDom = (str, lang) => {
    return `<div class="code-box"><div class="code-header"><span>${lang || "Code"}</span><span class="copy-btn" data-copy="${decodeStr(str)}">复制</span></div><pre class="hljs"><code class="code">${transferToCode(str, lang)}</code></pre></div>`
}
const transferToCode = (str, lang) => {
    let targetStr = ''
    try {
        targetStr = hljs.highlight(str, { language: lang }).value
    } catch (__) {
        targetStr = markdown.utils.escapeHtml(str)   
    }
    return targetStr
}
const decodeStr = (str) => {
    return encodeURIComponent(str)
}

export default defineComponent({
    props: {
        content: {
            type: String
        },
    },
    setup() {
        const handleClick = (event) => {
            const copyBtn = event.target.closest(".copy-btn")
            if (copyBtn) {
                const code = decodeURIComponent(copyBtn.getAttribute("data-copy"))
                copyHandler(code)
                
                copyBtn.textContent = "✅ 已复制"
                setTimeout(() => (copyBtn.textContent = "复制"), 2000)
            }
        }
        return {
            markdown,
            handleClick,
        }
    },
})
</script>
<style lang="scss" scoped>
@import 'katex/dist/katex.min.css';
:deep .hljs {
  border-radius: 0 0 6px 6px;
  padding: 12px;
  overflow-x: auto;
}
:deep .code-box {
    margin: 12px 0;
}
:deep .code-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 12px;
    height: 30px;
    background-color: #50505a;
    border-top-left-radius: 6px;
    border-top-right-radius: 6px;
    color: #fff;
    font-size: 15px;
    font-weight: 500;
}
:deep .code {
    // padding: 12px;
}
:deep .copy-btn {
    cursor: pointer;
    transition: all 0.3s ease-in-out;
}
</style>
