<template>
    <div class="shadow" v-show="visible"></div>
    <div class="preview-box" :style="{ height: tinyEditorHeight + 'px' }" v-show="visible">
        <div class="aiDoc-editor-check—preview">
            <div class="preview-content" ref="contentRef" v-html="content"></div>
            <div class="preview-footer">
                <el-button :color="getThemeConfig.primaryColor" @click="onSubmit">校对完成</el-button>
            </div>
        </div>
    </div>
</template>
<script lang="ts" setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue';
import EventBus from '@/utils/eventBus';
import dom from '@/utils/dom';
import { debounce } from '@/utils';
import getThemeConfig from '@/theme/index';

const contentRef = ref()
const visible = ref(false)
const content = ref('')
let tinyEditorHeight = ref<number>(0)
let nodes = []

// 显示
EventBus.on('editor/check/preview', (data: any) => {
    visible.value = data.visible
    if (!visible.value) {
        return
    }
    content.value = data.content

    nextTick(() => {
        if (contentRef.value) {
            nodes = contentRef.value.getElementsByClassName('check-base-line')
        }

        debounceUpdateEditorHeight()
    })
})

// 点击高亮
EventBus.on('editor/preview/focus', (data: any) => {
    if (!data.check_id) {
        return
    }
    for (let i = 0; i < nodes.length; i++) {
        if (nodes[i].id === data.check_id) {
            if (data.active) {
                dom.addClass(nodes[i], 'highlight')
                contentRef.value.scrollTop = nodes[i].offsetTop - 100
            } else {
                dom.removeClass(nodes[i], 'highlight')
            }
        } else {
            dom.removeClass(nodes[i], 'highlight')
        }
    }
})

// 接受
EventBus.on('editor/preview/accept', (data: any) => {
    console.log(data);
    if (!data.check_id) {
        return
    }
    for (let i = 0; i < nodes.length; i++) {
        if (nodes[i].id === data.check_id) {
            if (data.checked) {
                nodes[i].innerText = data.update_text
                dom.addClass(nodes[i], 'checked')
                contentRef.value.scrollTop = nodes[i].offsetTop - 100
            } else {
                nodes[i].innerText = data.origin_text
                dom.removeClass(nodes[i], 'checked')
            }
            break
        }
    }
})

// 接受全部
EventBus.on('editor/preview/acceptAll', (list: any) => {
    const idMap = {}
    list.map(item => {
        idMap[item.check_id] = item.update_text
    })
    for (let i = 0; i < nodes.length; i++) {
        if (idMap[nodes[i].id]) {
            nodes[i].innerText = idMap[nodes[i].id]
            dom.addClass(nodes[i], 'checked')
        }
    }
})

const debounceUpdateEditorHeight = debounce(() => {
    updateEditorHeight()
}, 100)
const updateEditorHeight = () => {
    let h = 0
    const tinyEditorBody = document.querySelector('.mce-content-body')
    if (tinyEditorBody) {
        h = (tinyEditorBody as any).offsetHeight
    }

    tinyEditorHeight.value = h
}

// 保存
function onSubmit() {
    // nodes 是实时 HTMLCollection，边遍历边替换会漏掉节点，先取快照
    Array.from(nodes).forEach((node: any) => {
        const textNode = document.createTextNode(node.innerText)
        node.parentNode.replaceChild(textNode, node)
    })
    const result = contentRef.value.innerHTML
    console.log(result);
    EventBus.emit('editor/check/save', result)
    visible.value = false
    nextTick(() => {
        content.value = ''
    })
}

onMounted(() => {
    window.addEventListener('resize', debounceUpdateEditorHeight)
})

onUnmounted(() => {
    window.removeEventListener('resize', debounceUpdateEditorHeight)
})

</script>
<style lang="scss">
.preview-box {
    width: 100%;
    height: 100%;
    position: absolute;
    left: 0;
    bottom: 0;
    background-color: #fff;
    z-index: 21;
    display: flex;
    align-items: center;
    justify-content: center;
}
.aiDoc-editor-check—preview {
    max-width: 880px;
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    margin: 2px auto;
    padding: 20px 30px 15px;
    display: flex;
    flex-direction: column;

    .preview-footer {
        padding-top: 15px;
        text-align: right;

        .el-button {
            height: 32px;
            border-radius: 4px 4px 4px 4px;
        }
    }

    .preview-content {
        flex: 1;
        overflow: auto;
        font-size: 16px;
        color: #333;
        line-height: 2;
        text-indent: 2em;
    }

    .check-base-line {
        color: #000;
        border-bottom: 2px solid #000;
        padding-bottom: 3px;
    }

    .highlight {
        background-color: #E6A23C;
        color: #fff;
    }

    .checked {
        background-color: #67C23A;
        color: #fff;
    }
}
.shadow {
    position: absolute;
    width: 100%;
    height: 100%;
    left: 0;
    bottom: 0;
    background: rgba(0, 0, 0, 0.1);
    cursor: not-allowed;
    z-index: 20;
}
</style>