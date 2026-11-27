<template>
    <div class="review-page">
        <!-- 顶部横幅 -->
        <div class="banner">
            <div class="banner-copy">
                <div class="banner-eyebrow">XINGE&nbsp;·&nbsp;BID&nbsp;REVIEW</div>
                <div class="banner-title">标书审查</div>
                <div class="banner-desc">让信鸽替你把关，从资质、报价、技术到格式，逐项核验，使命必达。</div>
                <div class="review-route">
                    <span class="route-node done">收标</span>
                    <span class="route-track"></span>
                    <span class="route-node done">识标</span>
                    <span class="route-track"></span>
                    <span class="route-node active">审标</span>
                    <span class="route-track"></span>
                    <span class="route-node">送标</span>
                </div>
            </div>
        </div>
        <div class="content">
            <!-- 左侧：招标文件 / 投标文件上传 -->
            <div class="upload-group">
                <div class="upload-card" v-for="card in page.cards" :key="card.key">
                    <div class="card-title" :class="card.key">
                        <img class="title-icon" :src="card.titleIcon" alt="" />
                        <span>{{ card.label }}</span>
                    </div>
                    <div class="upload-area" :class="card.key">
                        <g-btn-upload class="upload-btn" :showFileList="false" :auto-upload="false" :multiple="true"
                            :sizeLimitMB="100" acceptType=".pdf, .doc, .docx, .ppt, .pptx, .xls, .xlsx, .png, .jpg, .jpeg, .bmp, .webp, .gif, .txt, .md"
                            @fileChange="(file) => fileChange(card.key, file)">
                            <template #main>
                                <div class="upload-main">
                                    <img class="folder-icon" :src="card.folderIcon" alt="" />
                                    <div class="upload-text" :class="card.key">点击上传或拖拽文件到此处</div>
                                </div>
                            </template>
                        </g-btn-upload>
                    </div>
                    <!-- 已选文件列表 -->
                    <div class="file-list" v-if="page[card.listKey].length">
                        <div class="file-item" v-for="(file, fi) in page[card.listKey]" :key="file.uid">
                            <el-icon class="file-icon"><Document /></el-icon>
                            <span class="file-name" :title="file.name">{{ file.name }}</span>
                            <span class="file-size">{{ formatSize(file.size) }}</span>
                            <el-icon class="file-del" @click="removeFile(card.listKey, fi)"><Close /></el-icon>
                        </div>
                    </div>
                    <div class="card-desc">
                        <div>将{{ card.label }}拖拽到此处或点击上传</div>
                        <div>支持PDF、Word、Excel、PPT、图片、txt格式</div>
                        <div>单个文件不能超过100MB，支持上传多个文件</div>
                    </div>
                    <div class="card-art" v-if="!page[card.listKey].length">
                        <img src="@/assets/img/brand/bid-upload-art.svg" alt="" />
                    </div>
                    <img class="card-wave" :src="card.wave" alt="" />
                </div>
            </div>
            <!-- 右侧：质检维度 -->
            <div class="dim-panel">
                <div class="panel-title">
                    <img class="title-icon" src="@/assets/img/aiDoc/tender/review_icon_shield.png" alt="" />
                    <span>质检维度</span>
                    <!-- <div class="dim-actions">
                        <span class="dim-action" @click="selectAllDims">全选</span>
                        <span class="dim-action" @click="clearAllDims">全不选</span>
                    </div>  -->
                </div>
                <div class="dim-grid">
                    <div class="dim-card" v-for="dim in page.dimOptions"
                        :key="dim.title" >
                        <img class="dim-icon" :src="dim.icon" alt="" />
                        <div class="dim-info">
                            <div class="dim-title">{{ dim.title }}</div>
                            <div class="dim-desc">{{ dim.desc }}</div>
                        </div>
                        <!-- <el-icon class="dim-check" v-if="isDimSelected(dim)"><CircleCheck /></el-icon> -->
                    </div>
                </div>
                <div class="panel-art">
                    <img src="@/assets/img/brand/bid-review-art.svg" alt="" />
                </div>
                <div class="panel-foot">全维度审查&nbsp;·&nbsp;使命必达</div>
            </div>
        </div>
        <div class="footer">
            <el-button class="next-btn" type="primary" :loading="page.parsing" @click="nextStep">
                <span>下一步</span>
                <svg class="next-bird" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="M16 7h.01" stroke="#FFD23F" stroke-width="2.4"/>
                    <path d="M3.4 18H12a8 8 0 0 0 8-8V7a4 4 0 0 0-7.28-2.3L2 20"/>
                    <path d="m20 7 2 .5-2 .5"/>
                    <path d="M10 18v3M14 17.75V21"/>
                    <path d="M7 18a6 6 0 0 0 3.84-10.61"/>
                </svg>
            </el-button>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import modal, { destroyAllModals } from '@/utils/modal'
import { parseFileWithMineru } from '../outline/components/service/mineru'
import { setBidReviewForm } from './reviewStore'

export default defineComponent({
    name: 'bidReview',
    setup() {
        const router = useRouter()
        const state = reactive({
            form: {
                tender_file: '', // 招标文件解析结果，下一步审查智能体使用
                bid_file: '', // 投标文件解析结果，下一步审查智能体使用
                dimensions: "资质文件检查,报价合规检查,技术方案检查,格式规范检查,商务条款检查,废标条款检查", // 选中的质检维度，下一步审查智能体使用
            },
            page: {
                parsing: false, // 文件解析中
                // 两个上传卡片配置
                cards: [
                    {
                        key: 'tender',
                        label: '招标文件',
                        listKey: 'tenderFiles',
                        titleIcon: require('@/assets/img/aiDoc/tender/review_icon_tender.png'),
                        folderIcon: require('@/assets/img/brand/folder-pigeon.svg'),
                        wave: require('@/assets/img/aiDoc/tender/review_wave_blue.png'),
                    },
                    {
                        key: 'bid',
                        label: '投标文件',
                        listKey: 'bidFiles',
                        titleIcon: require('@/assets/img/aiDoc/tender/review_icon_bid.png'),
                        folderIcon: require('@/assets/img/brand/folder-pigeon.svg'),
                        wave: require('@/assets/img/aiDoc/tender/review_wave_purple.png'),
                    },
                ],
                tenderFiles: [] as any[], // 招标文件列表
                bidFiles: [] as any[], // 投标文件列表
                // 质检维度卡片
                dimOptions: [
                    { title: '资质文件检查', desc: '审查投标单位资质文件完整性、有效性', icon: require('@/assets/img/aiDoc/tender/review_dim_zizhi.png') },
                    { title: '报价合规检查', desc: '检查报价合理性、一致性与合规性', icon: require('@/assets/img/aiDoc/tender/review_dim_baojia.png') },
                    { title: '技术方案检查', desc: '与技术响应度评估技术方案可行性', icon: require('@/assets/img/aiDoc/tender/review_dim_jishu.png') },
                    { title: '格式规范检查', desc: '是否符合要求检查文档格式、排版', icon: require('@/assets/img/aiDoc/tender/review_dim_geshi.png') },
                    { title: '商务条款检查', desc: '条件等内容 审查商务条款、付款', icon: require('@/assets/img/aiDoc/tender/review_dim_shangwu.png') },
                    { title: '废标条款检查', desc: '识别废标条款风险避免投标失误', icon: require('@/assets/img/aiDoc/tender/review_dim_feibiao.png') },
                ],
            },
        })
        const fileChange = (key, file) => {
            const listKey = key === 'tender' ? 'tenderFiles' : 'bidFiles'
            state.page[listKey].push(file)
        }
        const removeFile = (listKey, index) => {
            state.page[listKey].splice(index, 1)
        }
        const formatSize = (size) => {
            if (!size && size !== 0) return ''
            if (size >= 1024 * 1024) return (size / 1024 / 1024).toFixed(1) + 'MB'
            return (size / 1024).toFixed(1) + 'KB'
        }
        // 维度是否已选中
        // const isDimSelected = (dim) => {
        //     return state.form.dimensions.some(item => item.title === dim.title)
        // }
        // // 点击卡片切换选中状态
        // const toggleDim = (dim) => {
        //     const index = state.form.dimensions.findIndex(item => item.title === dim.title)
        //     if (index > -1) {
        //         state.form.dimensions.splice(index, 1)
        //     } else {
        //         state.form.dimensions.push({ title: dim.title, desc: dim.desc })
        //     }
        // }
        // const selectAllDims = () => {
        //     state.form.dimensions = state.page.dimOptions.map(item => ({ title: item.title, desc: item.desc }))
        // }
        // const clearAllDims = () => {
        //     state.form.dimensions = []
        // }
        // 使用 MinerU 解析单个文件（异步任务 + 轮询），返回 markdown 文本
        // 依次解析一组文件
        const uploadAndParse = async (files, label) => {
            const results = []
            for (const file of files) {
                try {
                    const text = await parseFileWithMineru(file.raw || file)
                    results.push(`【${file.name}】\n${text}`)
                } catch (error: any) {
                    throw new Error(`${label}《${file.name}》解析失败：${error?.message || '请重试'}`)
                }
            }
            return results.join('\n\n')
        }
        const nextStep = async () => {
            if (!state.page.tenderFiles.length) {
                ElMessage.error('请先上传招标文件')
                return
            }
            if (!state.page.bidFiles.length) {
                ElMessage.error('请先上传投标文件')
                return
            }
            // if (!state.form.dimensions.length) {
            //     ElMessage.error('质检维度不能为空，请选择质检维度')
            //     return
            // }
            state.page.parsing = true
            modal({
                title: '提示',
                time: 10000,
                tips: '文件解析中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })
            try {
                state.form.tender_file = await uploadAndParse(state.page.tenderFiles, '招标文件')
                state.form.bid_file = await uploadAndParse(state.page.bidFiles, '投标文件')
                // 保存解析结果与质检维度，供下一步审查智能体使用（内存优先，避免 sessionStorage 限额）
                setBidReviewForm({
                    tender_file: state.form.tender_file,
                    bid_file: state.form.bid_file,
                    dimensions: state.form.dimensions,
                })
                ElMessage.success('文件解析完成')
                // 解析完成后进入下一步：跳转质检结果页，由结果页调用标书审查智能体
                router.push('/aiDoc/bidReview/result')
            } catch (error: any) {
                console.error('文件解析失败', error)
                ElMessage.warning(error?.message || '文件解析失败，请重试')
            } finally {
                state.page.parsing = false
                destroyAllModals()
            }
        }
        onMounted(() => {
            // 默认全选质检维度
            // selectAllDims()
        })
        return {
            ...toRefs(state),
            fileChange,
            removeFile,
            formatSize,
            // isDimSelected,
            // toggleDim,
            // selectAllDims,
            // clearAllDims,
            nextStep,
        }
    },
})
</script>
<style lang="scss" scoped>
.review-page {
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    padding: 16px 12px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
}
// 顶部横幅（含标题文案的整图）
.banner {
    width: 100%;
    aspect-ratio: 2420 / 422;
    min-height: 120px;
    border-radius: 12px;
    background: url('@/assets/img/aiDoc/tender/review_banner_bg.png') no-repeat center center;
    background-size: 100% 100%;
}
.content {
    display: flex;
    gap: 16px;
    margin-top: 16px;
    flex: 1;
    min-height: 0;
}
// 左侧上传区
.upload-group {
    flex: 1;
    display: flex;
    gap: 16px;
    min-width: 0;
}
.upload-card {
    position: relative;
    flex: 1;
    min-width: 0;
    background: #FFFFFF;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #EFF0F3;
    padding: 16px 20px 20px;
    box-sizing: border-box;
    overflow: hidden;
    display: flex;
    flex-direction: column;
    .card-title {
        display: inline-flex;
        align-items: center;
        align-self: flex-start;
        padding: 6px 16px;
        border-radius: 8px;
        font-size: 16px;
        font-weight: 600;
        &.tender {
            background: #EAF1FE;
            color: #2B6CF6;
        }
        &.bid {
            background: #F2EDFA;
            color: #7B5DC7;
        }
        .title-icon {
            width: 20px;
            height: 20px;
            margin-right: 6px;
        }
    }
    // 虚线上传区
    .upload-area {
        margin-top: 16px;
        border: 1.5px dashed #B9CFF5;
        border-radius: 10px;
        min-height: 180px;
        display: flex;
        align-items: center;
        justify-content: center;
        transition: border-color 0.3s ease;
        &.tender {
            background: #F6FAFF;
            &:hover {
                border-color: #2B6CF6;
            }
        }
        &.bid {
            background: #FBF8FF;
            border-color: #D9CBF2;
            &:hover {
                border-color: #7B5DC7;
            }
        }
    }
    .upload-btn {
        width: 100%;
        :deep(.el-upload) {
            width: 100%;
            display: flex;
            justify-content: center;
            cursor: pointer;
        }
    }
    .upload-main {
        display: flex;
        flex-direction: column;
        align-items: center;
        padding: 28px 0;
        .folder-icon {
            width: 58px;
            height: 46px;
        }
        .upload-text {
            margin-top: 12px;
            font-size: 15px;
            &.tender {
                color: #2B6CF6;
            }
            &.bid {
                color: #7B5DC7;
            }
        }
    }
    // 已选文件
    .file-list {
        margin-top: 12px;
    }
    .file-item {
        display: flex;
        align-items: center;
        padding: 8px 12px;
        margin-bottom: 8px;
        background: #F5F7FB;
        border: 1px solid #E5EAF3;
        border-radius: 8px;
        .file-icon {
            color: #2B6CF6;
            margin-right: 8px;
            font-size: 16px;
        }
        .file-name {
            flex: 1;
            min-width: 0;
            font-size: 14px;
            color: #1D2129;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
        }
        .file-size {
            margin-left: 8px;
            font-size: 13px;
            color: #86909C;
        }
        .file-del {
            margin-left: 8px;
            font-size: 15px;
            color: #C4C9D4;
            cursor: pointer;
            &:hover {
                color: #E6495F;
            }
        }
    }
    .card-desc {
        position: relative;
        z-index: 1;
        margin-top: auto;
        padding-top: 12px;
        font-size: 13px;
        color: #86909C;
        line-height: 22px;
        text-align: center;
    }
    // 底部波浪装饰
    .card-wave {
        position: absolute;
        left: 0;
        bottom: 0;
        width: 100%;
        pointer-events: none;
    }
}
// 右侧：质检维度
.dim-panel {
    flex: 0 0 43%;
    background: #FFFFFF;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #EFF0F3;
    padding: 16px 20px;
    box-sizing: border-box;
    .panel-title {
        display: flex;
        align-items: center;
        font-size: 16px;
        font-weight: 600;
        color: #1D2129;
        .title-icon {
            width: 22px;
            height: 22px;
            margin-right: 8px;
        }
        .dim-actions {
            margin-left: auto;
            display: flex;
            align-items: center;
            .dim-action {
                font-size: 14px;
                font-weight: 400;
                color: #2B6CF6;
                cursor: pointer;
                & + .dim-action {
                    margin-left: 12px;
                    padding-left: 12px;
                    border-left: 1px solid #E5EAF3;
                }
                &:hover {
                    opacity: 0.8;
                }
            }
        }
    }
    .dim-grid {
        margin-top: 16px;
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: 14px;
    }
    .dim-card {
        position: relative;
        display: flex;
        align-items: flex-start;
        padding: 14px;
        height: 78px;
        background: #F8FAFF;
        border: 1px solid #EFF0F3;
        border-radius: 10px;
        transition: box-shadow 0.3s ease, border-color 0.3s ease;
        &.active {
            border-color: #2B6CF6;
            background: #F0F5FF;
        }
        .dim-check {
            position: absolute;
            top: 8px;
            right: 8px;
            font-size: 16px;
            color: #2B6CF6;
        }
        .dim-icon {
            width: 42px;
            height: 42px;
            min-width: 42px;
            border-radius: 10px;
            margin-right: 12px;
        }
        .dim-title {
            font-size: 15px;
            font-weight: 600;
            color: #1D2129;
            line-height: 22px;
        }
        .dim-desc {
            margin-top: 4px;
            font-size: 13px;
            color: #86909C;
            line-height: 18px;
        }
    }
}
.footer {
    display: flex;
    justify-content: center;
    margin: 24px 0 8px;
    .next-btn {
        width: 140px;
        height: 40px;
        border-radius: 8px;
        font-size: 15px;
        background: linear-gradient(90deg, #2B6CF6 0%, #4A90FF 100%);
        border: none;
        &:hover, &:focus {
            background: linear-gradient(90deg, #1E5AE0 0%, #3D83F5 100%);
        }
        .next-icon {
            margin-left: 4px;
        }
    }
}
/* ===== 信鸽智投 · 标书审查 ===== */
.review-page {
    padding: 16px 18px;
}
.banner {
    position: relative;
    width: 100%;
    height: 260px;
    aspect-ratio: auto;
    min-height: 260px;
    border-radius: 18px;
    border: 1px solid #D8EEE7;
    background:
        radial-gradient(520px 260px at 8% 0%, rgba(75, 227, 191, .2), transparent 70%),
        radial-gradient(420px 240px at 100% 100%, rgba(255, 197, 61, .16), transparent 70%),
        url('@/assets/img/brand/banner-pigeon-shield.svg') no-repeat right -20px center / auto 100%,
        linear-gradient(120deg, #FFFFFF 0%, #F3FFFB 55%, #FFF9EE 100%);
    background-size: auto, auto, auto 100%, cover;
    box-shadow: 0 24px 44px -38px rgba(7, 86, 66, .45);
    overflow: hidden;
    .banner-copy {
        position: relative;
        z-index: 2;
        height: 100%;
        padding: 30px 48px;
        max-width: 58%;
        box-sizing: border-box;
        display: flex;
        flex-direction: column;
        justify-content: center;
    }    .banner-eyebrow {
        display: flex;
        align-items: center;
        gap: 10px;
        font-size: 9px;
        letter-spacing: .26em;
        color: #00795C;
        &::before {
            content: "";
            width: 28px;
            height: 2px;
            border-radius: 2px;
            background: linear-gradient(90deg, #00795C, #00A97F, #C9A227);
        }
    }
    .banner-title {
        margin-top: 12px;
        font-size: 34px;
        font-weight: 800;
        letter-spacing: .02em;
        color: #0B2A24;
    }
    .banner-desc {
        margin-top: 10px;
        font-size: 14px;
        line-height: 1.9;
        color: #5A7B73;
    }
    .review-route {
        margin-top: 24px;
        display: flex;
        align-items: center;
        gap: 8px;
        max-width: 560px;
    }
    .route-node {
        flex-shrink: 0;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        height: 28px;
        padding: 0 13px;
        border-radius: 100px;
        border: 1px solid #D8EEE7;
        background: rgba(255, 255, 255, .68);
        font-size: 10px;
        letter-spacing: .12em;
        color: #8AA9A0;
        &.done {
            background: #D9F8EE;
            border-color: #B9ECDC;
            color: #00795C;
        }
        &.active {
            position: relative;
            background: linear-gradient(120deg, #00795C, #00A97F 52%, #19C6C6);
            border-color: transparent;
            color: #FFFFFF;
            box-shadow: 0 0 0 4px rgba(0, 169, 127, .12), 0 10px 18px -12px rgba(0, 121, 92, .55);
            &::before {
                content: "";
                position: absolute;
                left: 50%;
                top: -15px;
                width: 16px;
                height: 12px;
                transform: translateX(-50%);
                background: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24'%3E%3Cpath d='M2.5 15.5c4.5.2 7.7-1.6 10.2-5.1l2.8-4 2.6 1.1-1.6 3.4 3.5.8-4.4 3.7c-2.6 2.2-5.7 3.3-9.2 3.3H2.5v-3.2Z' fill='%23C9A227'/%3E%3C/svg%3E") no-repeat center / contain;
            }
        }
    }
    .route-track {
        flex: 1;
        height: 1px;
        min-width: 16px;
        background-image: linear-gradient(90deg, #C8EFDF 0 5px, transparent 5px 10px);
        background-size: 10px 1px;
    }
}
.upload-card,
.dim-panel {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border-color: #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 24px 44px -40px rgba(7, 86, 66, .45);
}
.upload-card {
    .card-title {
        &.tender {
            background: #ECFDF7;
            color: #00795C;
        }
        &.bid {
            background: #FFF9E9;
            color: #A67C00;
        }
    }
    .upload-area {
        border-color: #B9ECDC;
        border-radius: 14px;
        &.tender {
            background: #F4FFFB;
            &:hover { border-color: #00A97F; }
        }
        &.bid {
            background: #FFFCF2;
            border-color: #E8D9A8;
            &:hover { border-color: #C9A227; }
        }
    }
    .upload-main {
        .folder-icon {
            width: 62px;
            height: 58px;
        }
        .upload-text {
            &.tender { color: #00795C; }
            &.bid { color: #A67C00; }
        }
    }
    .file-item {
        background: #F4FFFB;
        border-color: #D8EEE7;
        border-radius: 10px;
        .file-icon { color: #00A97F; }
        .file-name { color: #123A32; }
        .file-size { color: #8AA9A0; }
    }
    .card-desc { color: #8AA9A0; }
    .card-wave { display: none; }
    .card-art {
        position: absolute;
        left: 50%;
        bottom: 68px;
        width: 330px;
        transform: translateX(-50%);
        opacity: .82;
        pointer-events: none;
        z-index: 0;
        img { width: 100%; display: block; }
    }
    .card-desc {
        position: relative;
        z-index: 2;
        background: linear-gradient(180deg, transparent 0%, rgba(255, 255, 255, .92) 38%);
        padding-top: 24px;
    }
}
.dim-panel {
    position: relative;
    overflow: hidden;
    .dim-grid {
        position: relative;
        z-index: 2;
    }
    .panel-art {
        position: absolute;
        left: 50%;
        bottom: 10px;
        width: 310px;
        transform: translateX(-50%);
        opacity: .82;
        pointer-events: none;
        z-index: 0;
        img { width: 100%; display: block; }
    }
    .panel-foot {
        position: absolute;
        left: 22px;
        bottom: 20px;
        z-index: 2;
        font-size: 9px;
        letter-spacing: .18em;
        color: #A0BDB4;
    }
}
.dim-panel {
    .panel-title {
        color: #0B2A24;
        .title-icon {
            width: 20px;
            height: 20px;
            filter: saturate(0.9);
        }
    }
    .dim-card {
        background: #F6FEFB;
        border-color: #E9F7F2;
        border-radius: 12px;
        &:hover {
            border-color: #B9ECDC;
            box-shadow: 0 12px 24px -22px rgba(7, 86, 66, .4);
        }
        &.active {
            border-color: #00A97F;
            background: #ECFDF7;
        }
        .dim-title { color: #123A32; }
        .dim-desc { color: #5A7B73; }
        .dim-icon { border-radius: 12px; }
    }
}
.footer {
    margin: 20px 0 4px;
    .next-btn {
        width: 150px;
        height: 46px;
        border-radius: 14px;
        font-size: 15px;
        letter-spacing: .06em;
        background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%) !important;
        border: none;
        box-shadow: inset 0 1px 0 rgba(255, 255, 255, .45), inset 0 0 0 1px rgba(232, 195, 106, .22), 0 16px 28px -16px rgba(0, 121, 92, .6);
        &:hover, &:focus {
            background: linear-gradient(120deg, #008E6B 0%, #00B98C 48%, #2ED9C0 100%) !important;
        }
        .next-bird {
            width: 18px;
            height: 18px;
            stroke: #FFFFFF;
            fill: none;
            stroke-width: 1.5;
            stroke-linecap: round;
            stroke-linejoin: round;
            margin-left: 4px;
        }
    }
}
</style>
