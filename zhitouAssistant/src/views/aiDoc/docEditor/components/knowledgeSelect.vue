<template>
    <el-dialog v-model="visible" title="选择知识库" width="520px" class="lib-dialog" :close-on-click-modal="false" append-to-body>
        <div class="modal-card">
            <div class="ks-tip">仅显示已完成索引的知识库文件；生成时将按所选内容检索引用，不选择则直接生成</div>
            <div class="ks-tree">
                <el-tree v-if="visible" ref="treeRef" lazy show-checkbox node-key="id" :props="treeProps" :load="loadNode"
                    :default-expand-all="false">
                    <template #default="{ data }">
                        <span class="ks-node">
                            <img class="ks-icon" src="@/assets/img/file/folder.png" alt="" v-if="data.nodeType === 1" />
                            <img class="ks-icon" :src="getFileIcon(data.nodeName)" alt="" v-else />
                            <span class="ks-name" :title="data.nodeName">{{ data.nodeName }}</span>
                        </span>
                    </template>
                </el-tree>
            </div>
            <!-- 单段字数：预设区间下拉，支持手动输入「小数字-大数字」；不选则不限制 -->
            <div class="ks-length">
                <span class="ks-length-label">单段字数</span>
                <el-select v-model="lengthRange" filterable allow-create clearable placeholder="选择或输入，如 1000-5000"
                    class="ks-length-select">
                    <el-option v-for="opt in lengthOptions" :key="opt" :label="opt" :value="opt" />
                </el-select>
            </div>
        </div>
        <template #footer>
            <div class="modal-footer">
                <el-button @click="onExtract">从原文档抽取</el-button>
                <el-button @click="onDirect">直接生成</el-button>
                <el-button type="primary" @click="onConfirm">按知识库生成</el-button>
            </div>
        </template>
    </el-dialog>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, toRefs } from 'vue'
import { ElMessage } from 'element-plus'
import { knowledgeGetList } from '../../knowledge/service/api'
import { getFileIcon } from '@/utils/index'

export default defineComponent({
    name: 'knowledgeSelect',
    emits: ['generate', 'extract'],
    setup(prop, { emit }) {
        const treeRef = ref()
        const state = reactive({
            visible: false,
            node: null as any, // 当前要生成的目录节点
            lengthRange: '', // 单段字数区间（预设或手动输入），空为不限制
            treeProps: {
                label: 'nodeName',
                isLeaf: (data: any) => data.nodeType !== 1,
            },
        })
        const lengthOptions = ['0-500', '500-1000', '1000-1500', '1500-2000']
        // 单段字数归一化：合法返回「小-大」字符串，不选返回 ''，非法返回 null（并提示）
        const normalizeLength = (): string | null => {
            const v = String(state.lengthRange || '').trim()
            if (!v) return ''
            const m = v.match(/^(\d+)\s*-\s*(\d+)$/)
            if (!m || Number(m[1]) >= Number(m[2])) {
                ElMessage.warning('单段字数格式应为「小数字-大数字」，如 1000-1500')
                return null
            }
            return `${Number(m[1])}-${Number(m[2])}`
        }
        // 与知识库列表一致：parentId=-1 为根目录，文件夹（nodeType=1）下懒加载其子文件
        const loadNode = (node, resolve) => {
            const parentId = node.level === 0 ? -1 : node.data.id
            knowledgeGetList({ parentId, fileName: null }).then((res: any) => {
                const list = res.data || []
                console.log('[knowledge] 知识库节点加载:', parentId, '数量:', list.length, list)
                const folder = list.filter(item => item.nodeType === 1)
                // 只有已完成本地/远端索引的文件才允许被生成流程引用
                const file = list.filter(item => item.nodeType === 2 && item.indexStatus === 2)
                resolve([...folder, ...file])
            }).catch((e) => {
                console.warn('[knowledge] 知识库节点加载失败:', parentId, e)
                ElMessage.warning('知识库加载失败，请稍后重试')
                resolve([])
            })
        }
        const open = (node) => {
            state.node = node
            state.visible = true
        }
        // 直接生成：不选知识库
        const onDirect = () => {
            const length = normalizeLength()
            if (length === null) return
            state.visible = false
            emit('generate', state.node, [], length)
        }
        // 按知识库生成：取勾选节点（文件夹或文件）的id
        const onConfirm = () => {
            const length = normalizeLength()
            if (length === null) return
            const checked = treeRef.value?.getCheckedKeys() || []
            if (!checked.length) {
                ElMessage.warning('请至少选择一个已完成索引的知识库文件或文件夹')
                return
            }
            state.visible = false
            emit('generate', state.node, checked, length)
        }
        // 从原文档抽取：进入商务素材选择弹窗
        const onExtract = () => {
            state.visible = false
            emit('extract', state.node)
        }
        return {
            ...toRefs(state),
            treeRef,
            loadNode,
            open,
            onDirect,
            onConfirm,
            onExtract,
            lengthOptions,
            getFileIcon,
        }
    },
})
</script>
<style lang="scss" scoped>
.ks-tip {
    margin-bottom: 12px;
    font-size: 14px;
    color: #4E5969;
    line-height: 20px;
}
.ks-tree {
    max-height: 360px;
    overflow-y: auto;
    border: 1px solid #EBEDF3;
    border-radius: 8px;
    padding: 8px;
    box-sizing: border-box;
}
.ks-length {
    display: flex;
    align-items: center;
    margin-top: 12px;
    .ks-length-label {
        flex-shrink: 0;
        font-size: 14px;
        color: #1D2129;
        margin-right: 12px;
    }
    .ks-length-select {
        flex: 1;
    }
}
.ks-node {
    display: flex;
    align-items: center;
    min-width: 0;
    .ks-icon {
        width: 14px;
        height: 14px;
        margin-right: 6px;
        flex-shrink: 0;
    }
    .ks-name {
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 14px;
        color: #1D2129;
    }
}
</style>
<!-- 弹窗 teleport 到 body，外壳样式需用全局选择器（与新增图库 lib-dialog 一致） -->
<style lang="scss">
.el-dialog.lib-dialog {
    border-radius: 12px;
    overflow: hidden;
    background:
        linear-gradient(180deg, rgba(255, 255, 255, .55), rgba(255, 255, 255, .72)),
        url('~@/assets/img/brand/xinge-pigeon.svg') no-repeat right -10px bottom -14px / 170px auto,
        linear-gradient(180deg, #F1FBF7 0%, #FBFEFC 100%);

    .el-dialog__header {
        padding: 16px 20px 12px;
        margin-right: 0;
    }

    .el-dialog__title {
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
    }

    .el-dialog__body {
        padding: 0 16px 16px;
    }

    .el-dialog__footer {
        padding: 4px 16px 20px;
    }

    // 底部常规按钮背景透明
    .el-button--default {
        background: transparent;
    }

    // 白色表单面板与居中按钮
    .modal-card {
        background: #FFF;
        border-radius: 8px;
        padding: 24px 20px 16px;
    }
    .modal-footer {
        display: flex;
        justify-content: center;
    }
}
</style>
