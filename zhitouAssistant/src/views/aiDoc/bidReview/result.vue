 <template>
    <div class="review-result-page">
        <!-- 页面标题 + 生成审查报告 -->
        <div class="page-header-content">
            <div class="page-header">
                <div class="page-title">质检结果</div>
                <div class="report-btn" @click="generateReport">
                    <img class="report-icon" src="@/assets/img/aiDoc/tender/review_score_doc2.png" alt="" />
                    <span>生成审查报告</span>
                    <img class="report-arrow" src="@/assets/img/aiDoc/tender/review_arrow_down.png" alt="" />
                </div>
            </div>
            <!-- 顶部统计卡片 -->
            <div class="stat-group">
                <div class="stat-card" v-for="card in statCards" :key="card.key">
                    <div class="stat-info">
                        <div class="stat-label">
                            <img class="stat-dot" src="@/assets/img/aiDoc/tender/stat_dot.png" alt="" />
                            <span>{{ card.label }}</span>
                        </div>
                        <div class="stat-value">{{ card.value }}</div>
                    </div>
                    <img class="stat-img" :src="card.img" alt="" />
                </div>
            </div>
        </div>
        <!-- 下方：审查结果分类 + 检查项明细 --> 
        <div class="content">
            <!-- 左侧：审查结果分类 -->
            <div class="category-panel">
                <div class="panel-title">审查结果</div>
                <div class="category-list">
                    <div class="category-item" :class="{ active: page.activeCategory === item.key }"
                        v-for="item in categoryList" :key="item.key" @click="selectCategory(item.key)">
                        <img class="category-icon" :src="item.icon" alt="" />
                        <div class="category-info">
                            <div class="category-name">{{ item.label }}</div>
                            <div class="category-desc" v-if="item.desc">{{ item.desc }}</div>
                        </div>
                        <span class="category-count" v-if="item.key !== 'score'">{{ item.count }}</span>
                        <img class="category-arrow" v-else src="@/assets/img/aiDoc/tender/dl-icon-arrow-down-s.png" alt="" />
                    </div>
                </div>
            </div>
            <!-- 右侧：价格录入 / 得分预估结果 / 检查项明细 -->
            <div class="detail-panel">
                <!-- 价格评分设置 + 厂商预估报价录入（屏幕宽时水平排布，窄时垂直堆叠） -->
                <template v-if="page.scoreView === 'range'">
                    <div class="price-layout">
                        <!-- ① 价格评分设置 -->
                        <div class="price-card">
                            <div class="panel-title price-title"><span class="price-step">①</span>价格评分设置</div>
                            <div class="price-label">我司报价</div>
                            <el-input class="price-input" v-model="page.myPrice" placeholder="请输入我司报价（元）" />
                        </div>
                        <!-- ② 厂商预估报价录入 -->
                        <div class="price-card">
                            <div class="panel-title price-title"><span class="price-step">②</span>厂商预估报价录入</div>
                            <div class="vendor-head">
                                <span class="vendor-index">#</span>
                                <span class="vendor-name">厂商名称</span>
                                <span class="vendor-price">预估报价（元）</span>
                                <span class="vendor-op"></span>
                            </div>
                            <div class="vendor-row" v-for="(vendor, index) in page.vendors" :key="index">
                                <span class="vendor-index">{{ index + 1 }}</span>
                                <el-input class="vendor-name" v-model="vendor.name" placeholder="如 厂商A" />
                                <el-input class="vendor-price" v-model="vendor.price" placeholder="0" />
                                <span class="vendor-op" :class="{ disabled: page.vendors.length <= 1 }"
                                    @click="removeVendor(index)">×</span>
                            </div>
                            <div class="vendor-add" @click="addVendor">+ 新增厂商</div>
                        </div>
                    </div>
                    <div class="estimate-btn" @click="estimateScore">
                        <img class="estimate-icon" src="@/assets/img/aiDoc/tender/review_score_doc.png" alt="" />
                        <span>预估得分</span>
                        <span class="estimate-arrow">→</span>
                    </div>
                </template>
                <!-- 得分预估结果 -->
                <template v-else-if="page.scoreView === 'result'">
                    <!-- 单项预测详情：主要展示评估说明 reason，返回回到得分页面 -->
                    <template v-if="page.scoreDetail">
                        <div class="panel-title detail-title">
                            {{ page.scoreDetail.label }}详情
                            <span class="detail-back" @click="backToScore">‹ 返回</span>
                        </div>
                        <div class="score-detail">
                            <!-- 头部与说明合为一张卡片，背景色与评估说明对齐 -->
                            <div class="detail-card">
                                <div class="detail-head"
                                    :style="{ background: `linear-gradient(120deg, ${page.scoreDetail.color}14, #FFFFFF 72%)` }">
                                    <div class="detail-score" :style="{ color: page.scoreDetail.color }">
                                        {{ page.scoreDetail.score }}<span class="detail-total">/ {{ page.scoreDetail.total }}分</span>
                                    </div>
                                    <div class="detail-rate" :style="{ color: page.scoreDetail.color }">得分率&nbsp;{{ page.scoreDetail.rate }}</div>
                                </div>
                                <!-- 评估说明 -->
                                <div class="detail-body">
                                    <div class="detail-reason-label">评估说明</div>
                                    <div class="detail-reason">{{ page.scoreDetail.reason || '暂无说明' }}</div>
                                </div>
                            </div>
                        </div>
                    </template>
                    <template v-else>
                    <div class="panel-title">
                        审查结果
                        <span class="panel-subtitle">基于综合评分法&nbsp;模型更新于刚刚</span>
                    </div>
                    <div class="score-band">
                        <div class="score-left">
                            <!-- 得分底下的白色模糊背景 -->
                            <div class="score-blur"></div>
                            <div class="score-total">{{ scoreInfo.total }}<span class="score-unit">分</span></div>
                            <!-- <div class="score-badge" v-if="scoreInfo.diff !== null">
                                <img class="badge-icon" src="@/assets/img/aiDoc/tender/review_score_up.png" alt="" />
                                <span>高于行业基准{{ scoreInfo.diff }}分</span>
                            </div> -->
                        </div>
                        <span class="score-divider"></span>
                        <div class="score-ring">
                            <svg viewBox="0 0 120 120">
                                <defs>
                                    <linearGradient id="scoreRingGrad" x1="1" y1="0" x2="0" y2="1">
                                        <stop offset="0%" stop-color="#8A5CF6" />
                                        <stop offset="55%" stop-color="#2B6CF6" />
                                        <stop offset="100%" stop-color="#1FC0FF" />
                                    </linearGradient>
                                    <!-- 进度环立体：内阴影（顶部凹陷）+ 外投影（整体浮起） -->
                                    <filter id="ringValueFilter" x="-25%" y="-25%" width="150%" height="150%">
                                        <feDropShadow dx="0" dy="3" stdDeviation="3" flood-color="#2B6CF6" flood-opacity="0.35" result="raised" />
                                        <feOffset in="SourceAlpha" dx="0" dy="2" />
                                        <feGaussianBlur stdDeviation="1.5" result="blur" />
                                        <feComposite operator="out" in="SourceAlpha" in2="blur" result="inverse" />
                                        <feFlood flood-color="#0E3B9E" flood-opacity="0.35" result="color" />
                                        <feComposite operator="in" in="color" in2="inverse" result="inner" />
                                        <feMerge>
                                            <feMergeNode in="raised" />
                                            <feMergeNode in="inner" />
                                        </feMerge>
                                    </filter>
                                    <!-- 轨道环立体：内阴影（凹陷感） -->
                                    <filter id="ringTrackFilter" x="-25%" y="-25%" width="150%" height="150%">
                                        <feOffset in="SourceAlpha" dx="0" dy="1.5" />
                                        <feGaussianBlur stdDeviation="1.5" result="blur" />
                                        <feComposite operator="out" in="SourceAlpha" in2="blur" result="inverse" />
                                        <feFlood flood-color="#9FB6DA" flood-opacity="0.6" result="color" />
                                        <feComposite operator="in" in="color" in2="inverse" result="inner" />
                                        <feMerge>
                                            <feMergeNode in="SourceGraphic" />
                                            <feMergeNode in="inner" />
                                        </feMerge>
                                    </filter>
                                </defs>
                                <circle class="ring-track" cx="60" cy="60" r="52" filter="url(#ringTrackFilter)" />
                                <circle class="ring-value" cx="60" cy="60" r="52" :stroke-dasharray="scoreRingDash"
                                    filter="url(#ringValueFilter)" v-show="scoreInfo.percent > 0" />
                            </svg>
                            <div class="ring-text">{{ scoreInfo.percent }}<span class="ring-unit">%</span></div>
                        </div>
                        <span class="score-divider"></span>
                        <div class="advice-wrap">
                            <div class="advice-btn">
                                <img class="advice-icon" src="@/assets/img/aiDoc/tender/review_score_plane.png" alt="" />
                                <span>{{ scoreInfo.advice }}</span>
                                <span class="advice-arrow" v-if="scoreInfo.adviceArrow">→</span>
                            </div>
                            <!-- 重新评估：回到价格录入，修改报价后重新预估得分 -->
                            <div class="reestimate-btn" @click="reEstimate">重新评估</div>
                        </div>
                    </div>
                    <div class="pred-cards">
                        <div class="pred-card" v-for="card in scoreInfo.cards" :key="card.label"
                            :style="{ backgroundImage: `url(${card.bg})` }">
                            <div class="pred-head">
                                <img class="pred-icon" :src="card.icon" alt="" />
                                <span>{{ card.label }}</span>
                                <span class="pred-detail" @click.stop="viewScoreDetail(card)">查看详情</span>
                            </div>
                            <div class="pred-score" :style="{ color: card.color }">{{ card.score }}<span class="pred-total">/{{ card.total }}分</span></div>
                            <div class="pred-rate" :style="{ color: card.color }">得分率{{ card.rate }}</div>
                            <div class="pred-bar" :style="{ background: card.trackBg }">
                                <div class="pred-bar-inner" :style="{ width: card.ratePercent + '%', background: card.barBg }"></div>
                            </div>
                        </div>
                    </div>
                    </template>
                </template>
                <!-- 检查项明细 -->
                <template v-else>
                    <div class="panel-title">{{ activeCategoryLabel }}</div>
                    <div class="item-list" v-if="activeItems.length">
                        <div class="review-item" v-for="(item, index) in activeItems" :key="index">
                            <div class="item-header" @click="toggleItem(index)">
                                <span class="item-name">{{ item.check_name }}</span>
                                <span class="item-dimension" v-if="item.dimension">维度{{ item.dimension }}</span>
                                <img class="item-arrow" :class="{ expanded: page.expanded[index] }"
                                    src="@/assets/img/aiDoc/tender/review_arrow_down.png" alt="" />
                            </div>
                            <div class="item-body" v-show="page.expanded[index]">
                                <div class="field">
                                    <div class="field-label">检查结果</div>
                                    <div class="field-value">{{ item.result }}</div>
                                </div>
                                <div class="field">
                                    <div class="field-label">招标要求</div>
                                    <div class="field-value">{{ item.tender_requirement || '无' }}</div>
                                </div>
                                <div class="field">
                                    <div class="field-label">招标响应</div>
                                    <div class="field-value">{{ item.bid_response || '未找到对应响应内容' }}</div>
                                </div>
                                <div class="field" v-if="item.analysis">
                                    <div class="field-label">分析说明</div>
                                    <div class="field-value">{{ item.analysis }}</div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <el-empty v-else description="暂无该分类的检查项" :image-size="90" />
                </template>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import modal, { destroyAllModals } from '@/utils/modal'
import { DifyReviewApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'
import { chatMessages } from '@/agent/messages'
import { getBidReviewForm, getBidReviewResult, setBidReviewResult } from './reviewStore'
import { openDownloadDialog } from '@/utils/download'
import { exportHTMLTextToWord } from '../docEditor/components/service/utils'

export default defineComponent({
    name: 'bidReviewResult',
    setup() {
        const router = useRouter()
        const state = reactive({
            reviewing: false, // 审查中
            reviewResult: null as any, // 审查智能体返回的 review_result 解析对象
            scoringResult: null as any, // 审查智能体返回的 scoring_result
            page: {
                activeCategory: '符合项', // 当前选中的审查结果分类
                expanded: {} as Record<number, boolean>, // 检查项展开状态
                scoreView: '', // 右侧面板视图：'' 检查项明细 / range 价格录入 / result 得分预估结果
                scoreDetail: null, // 当前查看的得分预测详情卡片（查看详情进入，返回置空）
                myPrice: '', // 我司报价（my_price）
                // 其他厂商预估报价：默认厂商A-D依次自增，名称允许用户修改（不上传智能体，仅价格以逗号拼接入 other_price）
                vendors: [
                    { name: '厂商A', price: '' },
                    { name: '厂商B', price: '' },
                    { name: '厂商C', price: '' },
                    { name: '厂商D', price: '' },
                ] as { name: string, price: string }[],
                estimating: false, // 得分预估中
            },
        })
        // 顶部统计卡片配置
        const statCards = computed(() => {
            const overview = state.reviewResult?.overview || {}
            const categories = state.reviewResult?.categories || {}
            const total = overview.total_items ?? 0
            const pass = overview.pass_count ?? categories['符合项'] ?? 0
            const highRisk = overview.high_risk_count ?? categories['高风险'] ?? 0
            const risk = overview.risk_count ?? categories['有风险'] ?? 0
            const defect = categories['缺陷'] ?? Math.max(total - pass - highRisk - risk, 0)
            return [
                { key: 'total', label: '总审查项', value: total, color: '#2B6CF6', img: require('@/assets/img/aiDoc/tender/review_stat_total.png') },
                { key: 'pass', label: '符合项', value: pass, color: '#1CB97B', img: require('@/assets/img/aiDoc/tender/review_stat_pass.png') },
                { key: 'highRisk', label: '高风险', value: highRisk, color: '#E6495F', img: require('@/assets/img/aiDoc/tender/review_stat_high.png') },
                { key: 'risk', label: '有风险', value: risk, color: '#F08C1E', img: require('@/assets/img/aiDoc/tender/review_stat_risk.png') },
                { key: 'defect', label: '缺陷', value: defect, color: '#7B5DC7', img: require('@/assets/img/aiDoc/tender/review_stat_defect.png') },
            ]
        })
        // 左侧审查结果分类
        const categoryList = computed(() => {
            const categories = state.reviewResult?.categories || {}
            return [
                { key: '符合项', label: '符合项', desc: '符合招标文件要求', icon: require('@/assets/img/aiDoc/tender/review_cat_pass.png'), count: categories['符合项'] ?? 0 },
                { key: '高风险', label: '高风险', desc: '存在较高或重大否决投标风险', icon: require('@/assets/img/aiDoc/tender/review_cat_high.png'), count: categories['高风险'] ?? 0 },
                { key: '有风险', label: '有风险', desc: '存在部分风险', icon: require('@/assets/img/aiDoc/tender/review_cat_risk.png'), count: categories['有风险'] ?? 0 },
                { key: '缺陷', label: '缺陷', desc: '格式/错别字/语病等细节问题，可能干扰阅读，间接影响主观打分', icon: require('@/assets/img/aiDoc/tender/review_cat_defect.png'), count: categories['缺陷'] ?? 0 },
                { key: 'score', label: '得分预估', desc: '', icon: require('@/assets/img/aiDoc/tender/review_cat_score.png'), count: 0 },
            ]
        })
        // 全部检查项（跨维度拍平）
        const allItems = computed(() => {
            const dimensions = state.reviewResult?.dimensions || []
            const items: any[] = []
            dimensions.forEach((dim: any) => {
                (dim.items || []).forEach((item: any) => {
                    items.push({ ...item, dimension: item.dimension ?? dim.dimension })
                })
            })
            return items
        })
        // 当前分类下的检查项
        const activeItems = computed(() => {
            return allItems.value.filter(item => item.result === state.page.activeCategory)
        })
        const activeCategoryLabel = computed(() => {
            return state.page.activeCategory === 'score' ? '得分预估' : state.page.activeCategory
        })
        const selectCategory = (key) => {
            state.page.activeCategory = key
            if (key === 'score') {
                // 已有预估结果则直接展示，否则进入价格录入
                state.page.scoreView = state.scoringResult ? 'result' : 'range'
                return
            }
            state.page.scoreView = ''
            state.page.expanded = { 0: true }
        }
        const toggleItem = (index) => {
            state.page.expanded[index] = !state.page.expanded[index]
        }
        // 报告文本转义：智能体返回内容可能含 <>&，直接拼 HTML 会破坏文档结构；换行转 <br>
        const escapeHtml = (val) => String(val ?? '')
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
        const textToHtml = (val) => escapeHtml(val).replace(/\n/g, '<br>')
        // 汇总当前质检所有数据，生成审查报告 HTML
        const buildReportHtml = () => {
            const cellHead = 'style="border:1px solid #86909C;padding:6px 12px;background:#F0F5FF;"'
            const cell = 'style="border:1px solid #86909C;padding:6px 12px;"'
            const cellCenter = 'style="border:1px solid #86909C;padding:6px 12px;text-align:center;"'
            // 正文段落统一 2em 首行缩进（标题不缩进）
            const pIndent = 'style="text-indent:2em;"'
            let html = `<h1 style="text-align:center;">标书审查报告</h1>`
            html += `<p style="text-align:right;">生成时间：${new Date().toLocaleString()}</p>`
            // 一、审查概览（复用顶部统计卡片数据）
            html += `<h2>一、审查概览</h2>`
            html += `<table style="border-collapse:collapse;"><tr>${statCards.value.map(c => `<th ${cellHead}>${c.label}</th>`).join('')}</tr>`
            html += `<tr>${statCards.value.map(c => `<td ${cellCenter}>${c.value}</td>`).join('')}</tr></table>`
            // 二、得分预估（有预估结果时才输出）
            const hasScore = state.scoringResult && typeof state.scoringResult === 'object'
            if (hasScore) {
                const info = scoreInfo.value
                html += `<h2>二、得分预估</h2>`
                html += `<p ${pIndent}>预测总分：<b>${info.total}</b> 分（得分率 ${info.percent}%），${textToHtml(info.advice)}${info.diff !== null ? `，高于行业基准 ${info.diff} 分` : ''}</p>`
                if (info.cards.length) {
                    html += `<table style="border-collapse:collapse;"><tr><th ${cellHead}>评分项</th><th ${cellHead}>预测得分</th><th ${cellHead}>得分率</th></tr>`
                    info.cards.forEach((c) => {
                        html += `<tr><td ${cell}>${c.label}</td><td ${cell}>${c.score}/${c.total} 分</td><td ${cell}>${c.rate}</td></tr>`
                    })
                    html += `</table>`
                }
            }
            // 三、检查项明细（按 高风险/有风险/缺陷/符合项 分组，风险项靠前）
            html += `<h2>${hasScore ? '三' : '二'}、检查项明细</h2>`
            const groups = ['高风险', '有风险', '缺陷', '符合项']
            groups.forEach((key) => {
                const items = allItems.value.filter(item => item.result === key)
                if (!items.length) return
                html += `<h3>${key}（${items.length}项）</h3>`
                items.forEach((item, i) => {
                    html += `<p><b>${i + 1}. ${textToHtml(item.check_name)}</b>${item.dimension ? `（维度${textToHtml(item.dimension)}）` : ''}</p>`
                    html += `<p ${pIndent}>检查结果：${textToHtml(item.result)}</p>`
                    html += `<p ${pIndent}>招标要求：${textToHtml(item.tender_requirement || '无')}</p>`
                    html += `<p ${pIndent}>招标响应：${textToHtml(item.bid_response || '未找到对应响应内容')}</p>`
                    if (item.analysis) html += `<p ${pIndent}>分析说明：${textToHtml(item.analysis)}</p>`
                })
            })
            return html
        }
        // 生成审查报告：统一走项目下载导出弹窗，导出 Word
        const generateReport = () => {
            if (!state.reviewResult) {
                ElMessage.warning('暂无质检数据，请等待审查完成')
                return
            }
            const html = buildReportHtml()
            openDownloadDialog({
                fileName: '标书审查报告.docx',
                download: (fileName) => exportHTMLTextToWord(html, { title: fileName.replace(/\.docx$/i, '') }),
            })
        }
        // 调用标书审查智能体（工作流），inputs 按调用场景传入（审查传 dimensions，得分预估传 my_price / other_price）
        const runReviewWorkflow = (inputs) => {
            return new Promise<any>((resolve, reject) => {
                // 防止流异常不结束时一直停留在审查中
                const timer = setTimeout(() => reject(new Error('标书审查超时，请重试')), 5 * 60 * 1000)
                chatMessages({
                    onStart: () => {},
                    onPending: () => {},
                    onEnd: (res) => {
                        clearTimeout(timer)
                        if (res.data) {
                            if (res.data.status === 'succeeded') { // 执行状态:running / succeeded / failed / stopped
                                console.log('标书审查返回 outputs:', res.data.outputs)
                                resolve(res.data.outputs || {})
                            } else if (res.data.status === 'failed') {
                                reject(new Error(res.data.error || '标书审查失败'))
                            } else if (res.data.status === 'stopped') {
                                reject(new Error('标书审查已被手动停止'))
                            } else {
                                reject(new Error(`标书审查状态异常: ${res.data.status}`))
                            }
                        } else {
                            reject(new Error('标书审查失败，请重试'))
                        }
                    },
                    onError: (error: any) => {
                        clearTimeout(timer)
                        // SSE 请求失败时 error 为 { status, body }，透出服务端错误便于排查
                        const msg = error?.body ? `请求失败(${error.status})：${String(error.body).slice(0, 200)}` : ''
                        reject(error instanceof Error ? error : new Error(msg || '网络繁忙，请稍后重试'))
                    },
                    onClose: () => {},
                    config: {
                        header: DifyReviewApiKey,
                        url: 'v1/workflows/run',
                        method: 'post',
                        body: {
                            inputs: { ...inputs },
                            response_mode: 'streaming',
                            user: userID,
                        },
                    },
                })
            })
        }
        // scoring_result / review_result 为 JSON 字符串（可能带 ```json 代码围栏），解析失败时保留原文
        const parseScoring = (raw) => {
            if (!raw) return null
            if (typeof raw === 'object') return raw
            try {
                // 去掉 markdown 代码围栏，截取首个 { 到末个 } 之间的 JSON 主体
                let text = String(raw).replace(/```(?:json)?/gi, '').trim()
                const start = text.indexOf('{')
                const end = text.lastIndexOf('}')
                if (start > -1 && end > start) text = text.slice(start, end + 1)
                return JSON.parse(text)
            } catch {
                return raw
            }
        }
        const pickNum = (...vals) => {
            for (const val of vals) {
                const n = parseFloat(val)
                if (!Number.isNaN(n)) return n
            }
            return null
        }
        // 新增厂商：名称按 厂商A/B/C... 依次自增（取当前最大字母的下一个），允许用户再修改
        const addVendor = () => {
            const letters = state.page.vendors
                .map(v => (v.name || '').match(/^厂商([A-Z])$/)?.[1])
                .filter(Boolean)
                .map(l => l.charCodeAt(0))
            const next = letters.length ? Math.max(...letters) + 1 : 65 + state.page.vendors.length
            state.page.vendors.push({ name: `厂商${String.fromCharCode(Math.min(next, 90))}`, price: '' })
        }
        // 删除厂商（至少保留一行）
        const removeVendor = (index) => {
            if (state.page.vendors.length <= 1) return
            state.page.vendors.splice(index, 1)
        }
        // 得分预估结果结构化（对应智能体返回: { total_full, total_predicted, score_groups: [{ group, full, predicted, rate }] }）
        const scoreInfo = computed(() => {
            const empty = { total: '-', diff: null, percent: 0, advice: '建议投标', adviceArrow: true, cards: [] as any[] }
            const raw = state.scoringResult
            if (!raw || typeof raw === 'string') return empty
            // 兼容结果包一层 data 的情况
            const s = raw.data && typeof raw.data === 'object' ? { ...raw, ...raw.data } : raw
            const total = pickNum(s.total_predicted, s.total_score, s.totalScore, s.score)
            const totalFull = pickNum(s.total_full, s.totalFull, s.full_score)
            const diff = pickNum(s.benchmark_diff, s.above_benchmark, s.higher_than_benchmark, s.diff)
            // 圆环百分比：优先取返回的比率字段，否则按 预测总分/满分 计算
            const percent = pickNum(s.win_rate, s.recommend_rate, s.percent, s.pass_rate)
                ?? (total !== null && totalFull ? Math.round(total / totalFull * 100) : 0)
            // 得分过低（得分率 < 60%）：按钮文案固定为"不建议投标"，且不显示尾部箭头
            const tooLow = percent < 60
            const advice = tooLow ? '不建议投标' : (s.advice || s.suggestion || '建议投标')
            // 组列表兼容多种字段名（score_groups/groups/predictions...），且元素需像得分分组；
            // 都找不到时深扫描对象内数组（元素含 predicted/full/score 即视为分组）
            const looksLikeGroups = (arr: any) => Array.isArray(arr) && arr.length
                && arr.some((g: any) => g && typeof g === 'object' && (g.predicted !== undefined || g.full !== undefined || g.score !== undefined))
            let groups = [s.score_groups, s.scoreGroups, s.groups, s.predictions, s.score_items, s.scores].find(looksLikeGroups) || []
            if (!groups.length) {
                const scan = (obj: any, depth: number): any[] => {
                    if (!obj || typeof obj !== 'object' || depth > 3) return []
                    for (const v of Object.values(obj)) {
                        if (Array.isArray(v) && looksLikeGroups(v)) return v
                        const found = scan(v, depth + 1)
                        if (found.length) return found
                    }
                    return []
                }
                groups = scan(s, 0)
            }
            console.log('[score] 得分预估分组', groups)
            // 组字段兼容 group / item（智能体返回结构不一），比较时去掉"预测""得分/分"后缀
            const normGroupKey = (k: any) => String(k || '').replace(/[\s预测]/g, '').replace(/得分?$/g, '')
            const groupKeyOf = (g: any) => g?.group || g?.item || ''
            const findGroup = (label) => groups.find((g) => normGroupKey(groupKeyOf(g)) === normGroupKey(label))
                || groups.find((g) => {
                    const k = normGroupKey(groupKeyOf(g))
                    const t = normGroupKey(label)
                    return k && t && (k.includes(t) || t.includes(k))
                })
            const buildCard = (cfg) => {
                const node = findGroup(cfg.label) || cfg.node
                const score = pickNum(node?.predicted, node?.score, s[`${cfg.prefix}_score`], s[`${cfg.prefix}Score`])
                const cardTotal = pickNum(node?.full, node?.total, node?.full_score, s[`${cfg.prefix}_total`]) ?? 30
                const rate = pickNum(node?.rate, node?.score_rate, s[`${cfg.prefix}_rate`])
                    ?? (score !== null && cardTotal ? +(score / cardTotal * 100).toFixed(1) : 0)
                // rate 返回为 "95.0%" 字符串时直接展示
                const rateText = typeof node?.rate === 'string' && node.rate.includes('%') ? node.rate : `${rate}%`
                // 评估说明：reason 字段（兼容 reasons/analysis/说明 等别名、数组/字符串，及顶层 price_reason 等扁平字段）
                const rawReason = node?.reason ?? node?.reasons ?? node?.analysis ?? node?.explain
                    ?? node?.description ?? node?.detail ?? node?.['原因'] ?? node?.['说明']
                    ?? s[`${cfg.prefix}_reason`] ?? s[`${cfg.prefix}_reasons`] ?? ''
                let reason = Array.isArray(rawReason)
                    ? rawReason.map(r => (typeof r === 'string' ? r : (r?.reason || r?.content || r?.description || JSON.stringify(r)))).filter(Boolean).join('\n')
                    : String(rawReason || '')
                // 子项明细：reason 挂在 details/items 数组里（每项一个子评分+原因），逐条汇总为"子项（得分/满分）：原因"
                if (!reason) {
                    const details = Array.isArray(node?.details) ? node.details
                        : (Array.isArray(node?.items) ? node.items : (Array.isArray(node?.children) ? node.children : []))
                    if (details.length) {
                        reason = details.map((d: any) => {
                            const title = d?.item || d?.name || d?.label || ''
                            const r = d?.reason ?? d?.analysis ?? d?.['原因'] ?? d?.['说明'] ?? ''
                            const sub = pickNum(d?.predicted, d?.score)
                            const subFull = pickNum(d?.full, d?.total)
                            const head = title
                                ? (sub !== null && subFull ? `${title}（${sub}/${subFull}分）` : title)
                                : ''
                            return [head, String(r || '')].filter(Boolean).join('：')
                        }).filter(Boolean).join('\n')
                    }
                }
                // 兜底：分组里没有任何已知原因字段时，扫描其余字符串字段，取最长的作为说明
                if (!reason && node && typeof node === 'object') {
                    const skipKeys = new Set(['group', 'item', 'name', 'label', 'full', 'predicted', 'score', 'total',
                        'rate', 'score_rate', 'full_score', 'percent', 'unit'])
                    reason = Object.entries(node as Record<string, any>)
                        .filter(([k, v]) => !skipKeys.has(k) && typeof v === 'string' && v.trim())
                        .map(([, v]) => (v as string).trim())
                        .sort((a, b) => b.length - a.length)[0] || ''
                }
                return { label: cfg.label, icon: cfg.icon, bg: cfg.bg, color: cfg.color, barBg: cfg.barBg, trackBg: cfg.trackBg, score: score ?? '-', total: cardTotal, rate: rateText, ratePercent: Math.min(rate, 100), reason }
            }
            const cards = [
                { label: '价格分预测', icon: require('@/assets/img/aiDoc/tender/review_pred_price.png'), bg: require('@/assets/img/aiDoc/tender/review_pred_bg_blue.png'), color: '#12469A', barBg: 'linear-gradient(90deg, #2B6CF6, #6EA8FF)', trackBg: '#DCE9FD', node: s.price, prefix: 'price' },
                { label: '技术分预测', icon: require('@/assets/img/aiDoc/tender/review_pred_tech.png'), bg: require('@/assets/img/aiDoc/tender/review_pred_bg_purple.png'), color: '#30318D', barBg: 'linear-gradient(90deg, #7B5DC7, #B394E8)', trackBg: '#E8E0F7', node: s.tech || s.technical, prefix: 'tech' },
                { label: '商务分预测', icon: require('@/assets/img/aiDoc/tender/review_pred_business.png'), bg: require('@/assets/img/aiDoc/tender/review_pred_bg_teal.png'), color: '#056653', barBg: 'linear-gradient(90deg, #1CB97B, #4FDFA9)', trackBg: '#D7F3E6', node: s.business || s.commercial, prefix: 'business' },
            ].map(buildCard)
            return { total: total ?? '-', diff, percent, advice, adviceArrow: !tooLow, cards }
        })
        // 圆环周长 2πr（r=52），按百分比截取弧长
        const RING_LEN = 2 * Math.PI * 52
        const scoreRingDash = computed(() => {
            const percent = Math.min(Math.max(scoreInfo.value.percent, 0), 100)
            return `${(percent / 100) * RING_LEN} ${RING_LEN}`
        })
        // 点击"预估得分"：dimensions 传空，价格传我司报价 my_price 与其他厂商报价 other_price（逗号隔开），调用标书审查智能体
        const estimateScore = async () => {
            if (state.page.estimating) return
            const form = getBidReviewForm()
            if (!form) {
                ElMessage.warning('未找到解析结果，请返回重新上传解析')
                router.replace('/aiDoc/bidReview')
                return
            }
            const myPrice = String(state.page.myPrice || '').trim()
            if (!myPrice) {
                ElMessage.warning('请输入我司报价')
                return
            }
            // 其他厂商报价：取已填写的价格，逗号隔开（厂商名称不上传智能体）
            const otherPrice = state.page.vendors
                .map(v => String(v.price || '').trim())
                .filter(Boolean)
                .join(',')
            if (!otherPrice) {
                ElMessage.warning('请至少填写一家厂商的预估报价')
                return
            }
            state.page.estimating = true
            modal({
                title: '提示',
                time: 10000,
                tips: '得分预估中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })
            try {
                const outputs = await runReviewWorkflow({
                    tender_file: form.tender_file,
                    bid_file: form.bid_file,
                    dimensions: '',
                    my_price: myPrice,
                    other_price: otherPrice,
                })
                state.scoringResult = parseScoring(outputs.scoring_result)
                if (!state.scoringResult) {
                    ElMessage.warning('未获取到得分预估结果，请重试')
                    return
                }
                // 得分预估结果同步进缓存，刷新/热更新后保留
                setBidReviewResult({ reviewResult: state.reviewResult, scoringResult: state.scoringResult })
                state.page.scoreView = 'result'
            } catch (error: any) {
                console.error('得分预估失败', error)
                ElMessage.warning(error?.message || '得分预估失败，请重试')
            } finally {
                state.page.estimating = false
                destroyAllModals()
            }
        }
        // 重新评估：回到价格录入，可修改报价后再次预估得分
        const reEstimate = () => {
            if (state.page.estimating) return
            state.page.scoreView = 'range'
        }
        // 得分预测详情：点击"查看详情"进入单项说明（reason），返回回到得分页面
        const viewScoreDetail = (card) => {
            state.page.scoreDetail = card
        }
        const backToScore = () => {
            state.page.scoreDetail = null
        }
        // 默认选中第一个有检查项的分类，并展开第一条
        const applyDefaultCategory = () => {
            const categories = state.reviewResult?.categories || {}
            const first = ['符合项', '高风险', '有风险', '缺陷'].find(key => (categories[key] ?? 0) > 0)
            state.page.activeCategory = first || '符合项'
            state.page.expanded = { 0: true }
        }
        const init = async () => {
            const form = getBidReviewForm()
            if (!form) {
                ElMessage.warning('未找到解析结果，请先上传文件并解析')
                router.replace('/aiDoc/bidReview')
                return
            }
            if (!form.dimensions || !form.dimensions.length) {
                ElMessage.warning('质检维度不能为空，请返回重新选择')
                router.replace('/aiDoc/bidReview')
                return
            }
            // 已有审查结果缓存（页面刷新/开发热更新）时直接复用，不重复调用审查智能体
            const cached = getBidReviewResult()
            if (cached?.reviewResult) {
                state.reviewResult = cached.reviewResult
                state.scoringResult = cached.scoringResult
                applyDefaultCategory()
                return
            }
            state.reviewing = true
            modal({
                title: '提示',
                time: 10000,
                tips: '标书审查中，请稍后...',
                component: () => import('@/components/gLoadingDialog/index.vue'),
            })
            try {
                const outputs = await runReviewWorkflow({
                    tender_file: form.tender_file,
                    bid_file: form.bid_file,
                    dimensions: JSON.stringify(form.dimensions),
                    basis_price: '',
                })
                state.reviewResult = outputs.review_result ? parseScoring(outputs.review_result) : null
                state.scoringResult = parseScoring(outputs.scoring_result)
                if (!state.reviewResult) {
                    ElMessage.warning('审查结果为空，请重试')
                    return
                }
                // 缓存审查结果，页面刷新/开发热更新时复用，避免重复审查
                setBidReviewResult({ reviewResult: state.reviewResult, scoringResult: state.scoringResult })
                // 默认选中第一个有检查项的分类，并展开第一条
                applyDefaultCategory()
            } catch (error: any) {
                console.error('标书审查失败', error)
                ElMessage.warning(error?.message || '标书审查失败，请重试')
            } finally {
                state.reviewing = false
                destroyAllModals()
            }
        }
        onMounted(() => {
            init()
        })
        return {
            ...toRefs(state),
            statCards,
            categoryList,
            activeItems,
            activeCategoryLabel,
            scoreInfo,
            scoreRingDash,
            selectCategory,
            toggleItem,
            generateReport,
            estimateScore,
            reEstimate,
            viewScoreDetail,
            backToScore,
            addVendor,
            removeVendor,
        }
    },
})
</script>
<style lang="scss" scoped>
.review-result-page {
    width: 100%;
    height: 100%;
    box-sizing: border-box;
    padding: 16px 12px;
    overflow-y: auto;
    display: flex;
    flex-direction: column;
    background: #F1F5FB;
}
.page-header-content {
    background: linear-gradient( 180deg, #E5F0FF 0%, rgba(255,255,255,0) 100%);
    border: 1px solid #FFFFFF;
    border-radius: 8px;
    padding: 20px 20px 20px 20px;
}
// 页面标题 + 生成审查报告
.page-header {
    display: flex;
    align-items: center;
    .page-title {
        position: relative;
        padding-left: 12px;
        font-size: 18px;
        font-weight: 500;
        color: #161630;
        &::before {
            content: '';
            position: absolute;
            left: 0;
            top: 50%;
            transform: translateY(-50%);
            width: 4px;
            height: 18px;
            background: #2B6CF6;
        }
    }
    .report-btn {
        margin-left: auto;
        display: flex;
        align-items: center;
        padding: 0 15px 0 27px;
        width: 166px;
        height: 52px;
        border-radius: 24px;
        background: linear-gradient( 270deg, #40DEFD 0%, #7C52FE 100%);
        background-size: 100% 100%;
        font-size: 16px;
        color: #FFFFFF;
        cursor: pointer;
        transition: opacity 0.3s ease;
        &:hover {
            opacity: 0.85;
        }
        .report-icon {
            width: 18px;
            height: 18px;
            margin-right: 14px;
        }
        .report-arrow {
            margin-left: 16px;
            width: 22px;
            height: 22px;
        }
    }
}
// 顶部统计卡片
.stat-group {
    display: flex;
    gap: 16px;
    margin-top: 16px;
}
.stat-card {
    position: relative;
    flex: 1;
    min-width: 0;
    display: flex;
    align-items: flex-start;
    background: #FFFFFF;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #EFF0F3;
    padding: 18px 20px;
    box-sizing: border-box;
    overflow: hidden;
    min-height: 200px;
    .stat-info {
        position: relative;
        z-index: 1;
        .stat-label {
            display: flex;
            align-items: center;
            font-size: 14px;
            color: #4E5969;
            .stat-dot {
                width: 16px;
                height: 16;
                margin-right: 4px;
            }
        }
        .stat-value {
            margin-top: 27px;
            font-size: 36px;
            font-weight: bold;
            color: #1677FF;
            line-height: 1;
        }
    }
    // 插画铺满卡片右下区域，作为卡片背景
    .stat-img {
        position: absolute;
        right: 0;
        bottom: 0;
        height: 100%;
        width: auto;
        pointer-events: none;
    }
}
// 下方内容区
.content {
    display: flex;
    gap: 16px;
    margin-top: 16px;
    flex: 1;
    min-height: 0;
    align-items: flex-start;
}
.panel-title {
    position: relative;
    padding-left: 12px;
    font-size: 16px;
    font-weight: 600;
    color: #1D2129;
    &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%);
        width: 4px;
        height: 16px;
        border-radius: 2px;
        background: #2B6CF6;
    }
}
// 左侧：审查结果分类
.category-panel {
    flex: 0 0 32%;
    background: #F6FAFF;
    
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #fff;
    padding: 16px 20px;
    box-sizing: border-box;
    .category-list {
        margin-top: 16px;
    }
    .category-item {
        position: relative;
        display: flex;
        align-items: center;
        padding: 14px;
        border-radius: 10px;
        border: 1px solid transparent;
        cursor: pointer;
        transition: background 0.3s ease, border-color 0.3s ease;
        & + .category-item {
            margin-top: 10px;
        }
        &:hover {
            background: #F8FAFF;
        }
        &.active {
            background: #E9F0FE;
            border-radius: 0px 6px 6px 0px;
            // 选中态左侧蓝色竖条
            &::before {
                content: '';
                position: absolute;
                left: 0;
                top: 0px;
                bottom: 0px;
                width: 4px;
                box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
                border-radius: 4px 0px 0px 4px;
                border: 1px solid #FFFFFF;
                background: #2B6CF6;
            }
        }
        .category-icon {
            width: 40px;
            height: 40px;
            margin-right: 12px;
        }
        .category-info {
            flex: 1;
            min-width: 0;
        }
        .category-name {
            font-size: 15px;
            font-weight: 600;
            color: #1D2129;
        }
        .category-desc {
            margin-top: 4px;
            font-size: 13px;
            color: #86909C;
            line-height: 18px;
        }
        .category-count {
            margin-left: 12px;
            font-size: 16px;
            font-weight: 400;
            color: #262449;
            width: 24px;
            height: 24px;
            border-radius: 50%;
            text-align: center;
            background: #FFFFFF;
        }
        .category-arrow {
            width: 18px;
            height: 18px;
            padding: 3px;
            border-radius: 50%;
            text-align: center;
            background: #FFFFFF;
            margin-left: 12px;
        }
    }
}
// 右侧：检查项明细
.detail-panel {
    flex: 1;
    min-width: 0;
    min-height: 469px;
    background: #F6FAFF;
    box-shadow: 0px 2px 6px 0px rgba(225,229,237,0.48);
    border-radius: 12px;
    border: 1px solid #fff;
    padding: 16px 20px;
    box-sizing: border-box;
    .item-list {
        margin-top: 16px;
    }
    .review-item {
        border: 1px solid #E5EAF3;
        border-radius: 10px;
        & + .review-item {
            margin-top: 12px;
        }
        .item-header {
            display: flex;
            align-items: center;
            padding: 12px 16px;
            cursor: pointer;
            .item-name {
                flex: 1;
                min-width: 0;
                font-size: 15px;
                font-weight: 600;
                color: #1D2129;
            }
            .item-dimension {
                margin-left: 12px;
                padding: 2px 8px;
                border-radius: 4px;
                background: #EAF1FE;
                font-size: 13px;
                color: #2B6CF6;
            }
            .item-arrow {
                width: 22px;
                height: 22px;
                margin-left: 12px;
                transition: transform 0.3s ease;
                &.expanded {
                    transform: rotate(180deg);
                }
            }
        }
        .item-body {
            padding: 0 16px 16px;
        }
        .field {
            & + .field {
                margin-top: 12px;
            }
            .field-label {
                display: inline-flex;
                align-items: center;
                padding: 3px 10px;
                border-radius: 4px;
                background: #F0F5FF;
                font-size: 13px;
                color: #2B6CF6;
            }
            .field-value {
                margin-top: 6px;
                font-size: 14px;
                color: #4E5969;
                line-height: 22px;
                white-space: pre-wrap;
                word-break: break-all;
            }
        }
    }
}
// 面板副标题
.panel-subtitle {
    margin-left: 10px;
    font-size: 13px;
    font-weight: 400;
    color: #86909C;
}
// 价格评分设置 + 厂商预估报价录入：宽屏水平排布，窄屏（flex 换行）垂直堆叠
.price-layout {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    margin-top: 16px;
}
.price-card {
    flex: 1 1 340px; // 容器宽度不足两列时自动换行为垂直布局
    min-width: 0;
    background: #FFF;
    border: 1px solid #EBEDF3;
    border-radius: 12px;
    padding: 20px;
    box-sizing: border-box;
    .price-title {
        font-size: 15px;
    }
    .price-step {
        margin-right: 4px;
        font-weight: 600;
    }
    .price-label {
        margin: 16px 0 8px;
        font-size: 14px;
        color: #1D2129;
    }
    .price-input {
        max-width: 280px;
    }
}
.vendor-head,
.vendor-row {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 6px 0;
}
.vendor-head {
    margin-top: 12px;
    font-size: 14px;
    font-weight: 600;
    color: #4E5969;
    border-bottom: 1px solid #F2F3F5;
}
.vendor-row {
    border-bottom: 1px solid #F7F8FA;
}
.vendor-index {
    flex: 0 0 20px;
    font-size: 14px;
    color: #86909C;
    text-align: center;
}
.vendor-name {
    flex: 1 1 0;
    min-width: 0;
}
.vendor-price {
    flex: 1 1 0;
    min-width: 0;
}
.vendor-head .vendor-price,
.vendor-head .vendor-name {
    text-align: left;
}
.vendor-op {
    flex: 0 0 20px;
    font-size: 16px;
    color: #C9CDD4;
    text-align: center;
    cursor: pointer;
    &:hover {
        color: #E6495F;
    }
    &.disabled {
        cursor: not-allowed;
        &:hover {
            color: #C9CDD4;
        }
    }
}
.vendor-add {
    margin-top: 12px;
    padding: 8px 0;
    border: 1px dashed #C9CDD4;
    border-radius: 6px;
    font-size: 14px;
    color: #2B6CF6;
    text-align: center;
    cursor: pointer;
    transition: border-color 0.2s ease, background 0.2s ease;
    &:hover {
        border-color: #2B6CF6;
        background: #F5F8FF;
    }
}
// 预估得分按钮
.estimate-btn {
    margin: 56px auto 12px;
    width: 187px;
    height: 54px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: url('@/assets/img/aiDoc/tender/review_score_btn_bg.png') no-repeat 50% 41.3%;
    background-size: 116% 145%;
    border-radius: 25px;
    color: #FFFFFF;
    font-size: 16px;
    cursor: pointer;
    transition: opacity 0.3s ease;
    &:hover {
        opacity: 0.85;
    }
    .estimate-icon {
        width: 20px;
        height: 20px;
        margin-right: 8px;
    }
    .estimate-arrow {
        margin-left: 8px;
        font-size: 16px;
    }
}
// 得分预估结果
.score-band {
    margin-top: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 64px;
    background: #E6F2FE;
    border-radius: 12px;
    padding: 30px 48px;
    .score-left {
        position: relative;
        // 得分底下的白色模糊背景
        .score-blur {
            position: absolute;
            left: 50%;
            top: 50%;
            transform: translate(-50%, -50%);
            width: 166px;
            height: 71px;
            background: #F1F5F9;
            filter: blur(10px);
        }
        .score-total {
            position: relative;
            z-index: 1;
        }
    }
    // 三个元素之间的竖线分隔
    .score-divider {
        width: 1px;
        height: 76px;
        background: #E7E6E6;
        border-radius: 1px;
    }
    .score-total {
        font-size: 70px;
        font-weight: bold;
        line-height: 1;
        background: linear-gradient(90deg, #45BDFD 0%, #6A79FF 30%);
        letter-spacing: -3%;
        -webkit-background-clip: text;
        background-clip: text;
        -webkit-text-fill-color: transparent;
        white-space: nowrap; // 面板较窄时得分与"分"不折行
        .score-unit {
            margin-left: 6px;
            font-size: 20px;
            font-weight: 400;
            -webkit-text-fill-color: #2B6CF6;
        }
    }
    .score-badge {
        margin-top: 14px;
        display: inline-flex;
        align-items: center;
        padding: 6px 14px;
        border-radius: 16px;
        background: #DDF5E9;
        font-size: 14px;
        color: #1CB97B;
        .badge-icon {
            width: 16px;
            height: 16px;
            margin-right: 6px;
        }
    }
    .score-ring {
        position: relative;
        width: 136px;
        height: 136px;
        svg {
            width: 100%;
            height: 100%;
        }
        .ring-track {
            fill: none;
            stroke: #E2ECFA;
            stroke-width: 13;
        }
        .ring-value {
            fill: none;
            stroke: url(#scoreRingGrad);
            stroke-width: 13;
            stroke-linecap: round;
            transform: rotate(-90deg);
            transform-origin: center;
        }
        .ring-text {
            position: absolute;
            inset: 0;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 30px;
            font-weight: 700;
            color: #1D2B4F;
            .ring-unit {
                margin-left: 2px;
                font-size: 15px;
                font-weight: 400;
            }
        }
    }
    .advice-wrap {
        display: flex;
        flex-direction: column;
        align-items: center;
    }
    .advice-btn {
        display: flex;
        align-items: center;
        padding: 0 26px;
        height: 50px;
        width: 135px;
        border-radius: 25px;
        background: url('@/assets/img/aiDoc/tender/review_score_btn_bg.png') no-repeat 50% 41.3%;
        background-size: 116% 145%;
        box-shadow: 0 6px 16px rgba(43, 108, 246, 0.28);
        color: #FFFFFF;
        font-size: 16px;
        .advice-icon {
            width: 20px;
            height: 20px;
            margin-right: 8px;
        }
        .advice-arrow {
            margin-left: 8px;
            font-size: 16px;
        }
    }
    // 重新评估文案按钮
    .reestimate-btn {
        margin-top: 10px;
        font-size: 15px;
        color: #2B6CF6;
        cursor: pointer;
        &:hover {
            text-decoration: underline;
        }
    }
}
// 三项预测卡片
.pred-cards {
    margin-top: 24px;
    display: flex;
    gap: 16px;
    .pred-card {
        flex: 1;
        min-width: 0;
        background-repeat: no-repeat;
        background-position: center center;
        // background-size: 100% 100%;
        border-radius: 12px;
        padding: 22px 24px 24px;
        box-sizing: border-box;
        .pred-head {
            display: flex;
            align-items: center;
            font-size: 15px;
            font-weight: 600;
            color: #0C357C;
            padding: 5px 16px 0 16px;
            .pred-icon {
                width: 38px;
                height: 38px;
                margin-right: 12px;
            }
        }
        .pred-score {
            margin-top: 16px;
            font-size: 36px;
            font-weight: bold;
            margin-left: 23px;
            line-height: 1;
            .pred-total {
                margin-left: 4px;
                font-size: 15px;
                font-weight: 400;
                color: #86909C;
            }
        }
        .pred-rate {
            margin-top: 10px;
            font-size: 16px;
            margin-left: 23px;
        }
        .pred-bar {
            margin: 14px 17px;
            height: 8px;
            border-radius: 4px;
            overflow: hidden;
            .pred-bar-inner {
                height: 100%;
                border-radius: 4px;
            }
        }
        .pred-detail {
            margin-left: auto;
            font-size: 14px;
            font-weight: 400;
            color: #2B6CF6;
            cursor: pointer;
            flex-shrink: 0;
            &:hover {
                text-decoration: underline;
            }
        }
    }
}
// 单项预测详情：标题 + 右侧返回，分数区与评估说明合为一张卡片
.detail-title {
    display: flex;
    align-items: center;
    .detail-back {
        margin-left: auto;
        font-size: 14px;
        font-weight: 400;
        color: #2B6CF6;
        cursor: pointer;
        &:hover {
            text-decoration: underline;
        }
    }
}
.score-detail {
    margin-top: 24px;
    .detail-card {
        background: #FFF;
        border-radius: 12px;
        box-shadow: 0 1px 6px rgba(23, 43, 99, 0.06);
        overflow: hidden;
    }
    .detail-head {
        display: flex;
        align-items: flex-end;
        justify-content: space-between;
        padding: 28px 32px 22px;
        box-sizing: border-box;
            .detail-score {
                font-size: 44px;
                font-weight: bold;
                line-height: 1;
                .detail-total {
                    margin-left: 6px;
                    font-size: 15px;
                    font-weight: 400;
                    color: #86909C;
                }
            }
            .detail-rate {
                font-size: 15px;
                font-weight: 600;
                padding: 5px 14px;
                border-radius: 999px;
                background: rgba(255, 255, 255, 0.75);
            }
        }
        .detail-body {
            padding: 22px 28px 26px;
            .detail-reason-label {
                display: inline-flex;
                align-items: center;
                font-size: 15px;
                font-weight: 600;
                color: #1D2129;
                &::before {
                    content: '';
                    width: 3px;
                    height: 14px;
                    margin-right: 8px;
                    border-radius: 2px;
                    background: linear-gradient(180deg, #2B6CF6, #6EA8FF);
                }
            }
            .detail-reason {
                margin-top: 12px;
                font-size: 15px;
                color: #4E5969;
                line-height: 24px;
                white-space: pre-wrap;
                word-break: break-word;
            }
        }
    }
/* ===== 信鸽智投 · 审查结果 ===== */
.review-result-page {
    background: transparent;
    padding: 16px 18px;
}
.page-header-content {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border: 1px solid #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 24px 44px -40px rgba(7, 86, 66, .45);
}
.page-header {
    .page-title {
        color: #0B2A24;
        &::before {
            border-radius: 3px;
            background: linear-gradient(180deg, #00795C, #00A97F 55%, #C9A227);
        }
    }
    .report-btn {
        border-radius: 14px;
        background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%);
        box-shadow: inset 0 1px 0 rgba(255, 255, 255, .4), 0 16px 28px -18px rgba(0, 121, 92, .6);
    }
}
.stat-card {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border: 1px solid #D8EEE7;
    border-radius: 16px;
    box-shadow: 0 18px 34px -34px rgba(7, 86, 66, .4);
}
.vendor-add {
    border-color: #B9ECDC;
    color: #00795C;
    border-radius: 10px;
    &:hover {
        border-color: #00A97F;
        background: #ECFDF7;
    }
}
.estimate-btn,
.advice-btn {
    background: linear-gradient(120deg, #00795C 0%, #00A97F 48%, #19C6C6 100%);
    background-size: 100% 100%;
    border-radius: 14px;
    box-shadow: inset 0 1px 0 rgba(255, 255, 255, .4), 0 16px 28px -18px rgba(0, 121, 92, .6);
}
.score-band {
    background: linear-gradient(120deg, #F0FFF9 0%, #FFFFFF 55%, #FFF9EE 100%);
    border: 1px solid #D8EEE7;
    border-radius: 18px;
}
.score-total {
    background: linear-gradient(100deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
    -webkit-background-clip: text;
    background-clip: text;
    .score-unit { -webkit-text-fill-color: #00795C; }
}
.score-badge {
    background: #D9F8EE;
    color: #00795C;
}
.score-ring .ring-track { stroke: #E9F7F2; }
.score-ring .ring-text { color: #0B2A24; }
.score-ring .ring-text .ring-unit { color: #5A7B73; }
.reestimate-btn { color: #00795C; }
.pred-card,
.pred-item {
    border-color: #D8EEE7;
    border-radius: 16px;
}
</style>
