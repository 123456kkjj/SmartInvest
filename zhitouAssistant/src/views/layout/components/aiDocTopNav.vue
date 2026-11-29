<template>
    <div class="ai-doc-top-nav">
        <!-- 恢复原 aiDocHeader 的反向返回箭头：明确退出 AI 写作时清空当前草稿 -->
        <span v-if="canShowBack" class="back-circle" title="返回" @click="goBack">
            <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                <path d="m14 6-6 6 6 6" stroke="currentColor" stroke-width="1.7"
                    stroke-linecap="round" stroke-linejoin="round" />
            </svg>
        </span>
        <div class="brand" @click="go('/aiDoc/generateOutline')">
            <img class="mark" src="@/assets/img/brand/xinge-mark.svg" alt="信鸽智投" />
            <div class="brand-text">
                <span class="cn">信鸽智投</span>
                <span class="slogan">信鸽标书，使命必达</span>
            </div>
        </div>
        <div class="nav-items">
            <template v-for="item in items" :key="item.name">
                <el-dropdown
                    v-if="item.children"
                    trigger="click"
                    popper-class="ai-doc-nav-dropdown"
                    @command="go"
                >
                    <div class="nav-item" :class="{ active: isActive(item) }">
                        {{ item.name }}<span class="caret">▾</span>
                    </div>
                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item
                                v-for="child in item.children"
                                :key="child.path"
                                :command="child.path"
                                :class="{ 'is-current': route.path.startsWith(child.path) }"
                            >{{ child.name }}</el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
                <div
                    v-else
                    class="nav-item"
                    :class="{ active: isActive(item) }"
                    @click="go(item.path)"
                >{{ item.name }}</div>
            </template>
        </div>
        <div class="license-entry" :class="licenseClass" @click="go('/activate')">
            <el-icon><Key /></el-icon>
            <span>{{ licenseText }}</span>
        </div>
    </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { getLicenseStatus, loadLicenseStatus } from '@/utils/env'
import { clearBidDraftOnExit } from '@/views/aiDoc/outline/components/service/draftStore'

const route = useRoute()
const router = useRouter()

// 只在 AI 写作相关页显示，避免在列表/模板等页面误导
const canShowBack = computed(() => /^\/aiDoc\/(generateOutline|docEditor)/.test(route.path))

// 与旧版 aiDocHeader 一致：优先退回安全的上一页；上一页仍是 AI 写作页、登录页或没有历史时，
// 统一回到“招标文件”，避免 go(-1) 回到编辑器/向导后看起来没退出去。
const isAiWritingPath = (path) => /^\/aiDoc\/(generateOutline|docEditor)/.test(String(path || ''))
const unsafeBackPaths = ['/', '/login', '/autoLogin', '/404', '/docEditorDebug']
const exitTo = (fallback = '/aiDoc/myFiles') => {
    const historyState = router.options.history.state || {}
    if (!historyState.back || isAiWritingPath(historyState.back) || unsafeBackPaths.includes(historyState.back)) {
        router.push(fallback)
        return
    }
    router.back()
    setTimeout(() => {
        if (isAiWritingPath(router.currentRoute.value.fullPath)) {
            router.push(fallback)
        }
    }, 500)
}

// IndexedDB 在个别浏览器/残留连接下可能迟迟不返回；退出动作不能被它卡死。
// 最多等 600ms，超时先返回，清理继续在后台执行。
const clearDraftBestEffort = () => Promise.race([
    clearBidDraftOnExit().catch(() => { /* 清理失败不阻塞退出 */ }),
    new Promise(resolve => setTimeout(resolve, 600)),
])

const confirmExit = () => {
    ElMessageBox.confirm('退出后将丢失当前AI写作进度，确定退出AI写作吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
    }).then(async () => {
        // 明确退出才清空，避免重新上传时还带着旧文件/旧解析结果
        await clearDraftBestEffort()
        exitTo()
    }).catch(() => {})
}

const goBack = () => {
    confirmExit()
}

const license = computed(() => getLicenseStatus())
const licenseText = computed(() => {
    const s = license.value
    if (!s) return '授权'
    if (s.state === 'TRIAL') return `试用剩余 ${s.trialDaysLeft ?? 0} 天`
    if (s.state === 'ACTIVATED') {
        if (!s.expireAt) return '已激活 · 永久'
        const days = Math.max(0, Math.ceil((s.expireAt * 1000 - Date.now()) / 86400000))
        return `已激活 · 剩余 ${days} 天`
    }
    if (s.state === 'DISABLED') return '开发模式'
    return '未激活'
})
const licenseClass = computed(() => {
    const st = license.value?.state
    if (st === 'TRIAL') return 'trial'
    if (st === 'ACTIVATED') return 'active'
    if (st === 'DISABLED') return 'disabled'
    return 'expired'
})

onMounted(() => {
    if (!license.value) loadLicenseStatus()
})

// 一级导航：标书智写、标书审查、我的文档、素材库（模板库/图片素材/知识库）、模型设置
const items = [
    { name: '标书智写', path: '/aiDoc/generateOutline' },
    { name: '标书审查', path: '/aiDoc/bidReview' },
    { name: '招标文件', path: '/aiDoc/myFiles' },
    {
        name: '素材库',
        children: [
            { name: '模板库', path: '/aiDoc/template' },
            { name: '图片素材', path: '/aiDoc/pictures' },
            { name: '知识库', path: '/aiDoc/knowledge' },
        ],
    },
    { name: '模型设置', path: '/personal/modelConfig' },
]

const isActive = (item) => {
    if (item.children) {
        return item.children.some(child => route.path.startsWith(child.path))
    }
    if (item.path === '/aiDoc/generateOutline') {
        return route.path === '/aiDoc' || route.path.startsWith('/aiDoc/generateOutline')
            || route.path.startsWith('/aiDoc/docEditor') || route.path === '/aiDoc/docEditor'
    }
    return route.path.startsWith(item.path)
}

const go = async (path) => {
    // 从 AI 写作页点顶部“招标文件”同样视为明确退出：先清掉本次草稿再进列表
    if (path === '/aiDoc/myFiles' && /^\/aiDoc\/(generateOutline|docEditor)/.test(route.path)) {
        await clearDraftBestEffort()
    }
    router.push(path)
}
</script>

<style lang="scss" scoped>
.ai-doc-top-nav {
    height: 58px;
    flex-shrink: 0;
    display: flex;
    align-items: center;
    gap: 24px;
    padding: 0 24px;
    background: linear-gradient(180deg, #ffffff 0%, #f6fcf9 100%);
    border-bottom: 1px solid #E3F1EB;
    box-shadow: 0 2px 10px -6px rgba(7, 86, 66, .25);
    position: relative;
    z-index: 20;
}

.back-circle {
    width: 30px;
    height: 30px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #00795C;
    cursor: pointer;
    flex-shrink: 0;
    transition: color .2s, background .2s, transform .2s;
}
.back-circle:hover {
    color: #00795C;
    background: #ECFDF7;
    transform: translateX(-2px);
}
.back-circle svg { width: 18px; height: 18px; }

.brand {
    display: flex;
    align-items: center;
    gap: 10px;
    cursor: pointer;
    flex-shrink: 0;
}
.brand .mark { width: 34px; height: 34px; }
.brand .brand-text { display: flex; flex-direction: column; line-height: 1.15; }
.brand .cn { font-size: 16px; font-weight: 700; color: #0B2A24; letter-spacing: .04em; }
.brand .slogan { font-size: 11px; color: #6C8A82; letter-spacing: .06em; }

.nav-items {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-left: 12px;
}

.nav-item {
    height: 36px;
    padding: 0 16px;
    display: inline-flex;
    align-items: center;
    border-radius: 10px;
    font-size: 14px;
    color: #3F5F57;
    cursor: pointer;
    white-space: nowrap;
    transition: all .2s ease;
}
.nav-item:hover { color: #00795C; background: #F0FBF6; }
.nav-item.active {
    color: #FFFFFF;
    background: linear-gradient(120deg, #00795C, #00A97F 55%, #19C6C6);
    box-shadow: 0 8px 16px -10px rgba(0, 121, 92, .55);
}
.caret { margin-left: 6px; font-size: 15px; line-height: 1; opacity: .9; }

:deep(.el-dropdown) { line-height: normal; }
</style>

<style lang="scss">
/* ElDropdown 浮层挂到 body，不能写在 scoped 里 */
.ai-doc-nav-dropdown {
    padding: 6px !important;
    border-radius: 12px !important;
    border: 1px solid #E3F1EB !important;
    box-shadow: 0 14px 30px -18px rgba(7, 86, 66, .45) !important;

    .el-dropdown-menu {
        padding: 0;
        background: transparent;
    }

    .el-dropdown-menu__item {
        padding: 9px 14px;
        border-radius: 8px;
        font-size: 13px;
        color: #3F5F57;

        &:hover,
        &:focus {
            background: #F0FBF6;
            color: #00795C;
        }

        &.is-current {
            color: #00795C;
            background: #EAF8F2;
            font-weight: 600;
        }
    }
}

.license-entry {
  margin-left: auto;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  height: 34px;
  padding: 0 12px;
  border-radius: 999px;
  font-size: 13px;
  cursor: pointer;
  border: 1px solid #D8EEE7;
  background: #F7FDFB;
  color: #00795C;
  white-space: nowrap;
}
.license-entry.trial { color: #B7791F; border-color: #F1DFC0; background: #FFFAF0; }
.license-entry.expired { color: #C0392B; border-color: #F3D3CE; background: #FFF6F4; }
.license-entry.disabled { color: #8AA9A0; }
</style>
