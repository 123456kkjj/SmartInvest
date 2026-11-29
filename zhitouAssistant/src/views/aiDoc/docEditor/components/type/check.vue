<template>
    <div class="doc-word-check">
        <div class="form" v-show="!isResult">
            <!-- <el-radio-group class="form-tabs" v-model="checkWay">
                <el-radio-button :value="2"><img src="@/assets/img/aiDoc/check-all.png">全文校对</el-radio-button>
                <el-radio-button :value="1"><img src="@/assets/img/aiDoc/check-select.png">选定文段校对</el-radio-button>
            </el-radio-group> -->
            <el-form ref="formRef" :model="formData" :rules="formRules">
                <el-form-item label="校对内容" prop="text" v-if="checkWay === 1">
                    <el-input type="textarea" :rows="6" v-model="formData.text" />
                </el-form-item>
                <el-form-item label="校对项" prop="type_list">
                    <el-checkbox-group v-model="formData.type_list">
                        <el-checkbox-button v-for="(item, index) in typeList" :key="index" :label="item.name" :value="index" />
                    </el-checkbox-group>
                </el-form-item>
            </el-form>
        </div>
        <div class="result" v-show="isResult">
            <el-radio-group class="result-tabs" v-model="resultTabs">
                <el-radio-button :value="1">校对建议</el-radio-button>
                <el-radio-button :value="2">修订记录</el-radio-button>
            </el-radio-group>
            <template v-if="resultTabs === 1">
                <el-empty v-if="!result.typeList.length" description="暂无校对建议" />
                <template v-else>
                <div class="buttons">
                    <el-select class="result-type" v-model="checkedType" @change="switchType">
                        <el-option v-for="(item, index) in result.typeList" :key="item.value" :label="item.name + '(' + item.list.length + ')'" :value="index" />
                    </el-select>
                    <div class="operate2" v-show="result.typeList[0].list.length">
                        <el-popconfirm title="确认全部采纳？" @confirm="onAcceptAll">
                            <template #reference>
                                <div class="accept">
                                    <span>全部采纳</span>
                                </div>
                            </template>
                        </el-popconfirm>
                        <el-popconfirm title="确认全部忽略？" @confirm="onIgnoreAll">
                            <template #reference>
                                <div class="ignore">
                                    <span>全部忽略</span>
                                </div>
                            </template>
                        </el-popconfirm>
                    </div>
                </div>
                <div class="check-list">
                    <div class="check-item" v-for="(item, index) in result.list" :key="index" :class="{ 'checked': item.checked, active: item.active }" @click="checkClick(item)">
                        <div class="name">
                            <gIcon type="WarningFilled" />{{ item.type }}
                        </div>
                        <div class="operate" @click.stop>
                            <div class="accept" @click="onAccept(item, index)">
                                <gIcon type="Select" /><span v-show="item.checked">采纳</span>
                            </div>
                            <div class="ignore" @click="onIgnore(item, index)">
                                <gIcon type="SemiSelect" /><span v-show="item.checked">忽略</span>
                            </div>
                        </div>
                        <div class="content">
                            <div class="original">{{ item.origin_text }}</div>
                            <div class="arrow"></div>
                            <div class="recommend">{{ item.update_text }}</div>
                        </div>
                    </div>
                </div>
            </template>
            </template>
            <template v-else>
                <el-empty v-if="!revisions.length" description="暂无修订记录" />
                <div class="check-list" v-else>
                    <div class="check-item checked" v-for="(item, index) in revisions" :key="index">
                        <div class="name">
                            <gIcon type="Select" />{{ item.type }}
                            <span class="rev-time">{{ item.time }}</span>
                        </div>
                        <div class="content">
                            <div class="original">{{ item.origin_text }}</div>
                            <div class="arrow"></div>
                            <div class="recommend">{{ item.update_text }}</div>
                        </div>
                    </div>
                </div>
            </template>
        </div>
        <div class="submit">
            <el-divider class="g-m-b-16" />
            <el-button :color="getThemeConfig.primaryColor" :loading="loading" @click="onSubmit">{{ checkButton }}</el-button>
        </div>
    </div>
</template>
<script lang="ts" setup>
import { ref, reactive, watch, unref, defineProps, defineEmits } from 'vue'
import { page } from "@/views/system/aiDocManage/checkType/service/api"
import { chatMessages } from '@/agent/messages'
import { DifyCheckApiKey } from '@/agent/apiKeys'
import { userID } from '@/utils/header'
import { ElMessage, ElMessageBox } from "element-plus";
import EventBus from '@/utils/eventBus';
import getThemeConfig from '@/theme/index';
import tinymce from 'tinymce'

const props = defineProps({
    data: {
        type: Object,
        default: () => { }
    },
    article: String,
})

const isResult = ref(false)
const loading = ref(false)
const formRef = ref()
const checkWay = ref(2)
const formData = ref({
    text: '',
    type_list: [],
})
const checkButton = ref('开始校对')
const resultTabs = ref(1)

// 类型列表
const typeList = ref<any>([])
page({ pageNo: 1, pageSize: 100 }).then((res: any) => {
    typeList.value = res.records
})

const formRules = reactive({
    text: [{ required: true, message: "必填", }],
    type_list: [{ required: true, message: "必选", }],
});
const result = reactive({
    typeList: [],
    currentType: 0,
    list: [],
})
// 本次校对提交的正文（预览兜底按原文包裹高亮时使用，保证与送审内容一致）
const checkedText = ref('')
// 修订记录：采纳的校对条目留痕
const revisions = ref<any[]>([])
const recordRevision = (item: any) => {
    revisions.value.unshift({
        type: item.type,
        origin_text: item.origin_text,
        update_text: item.update_text,
        time: new Date().toLocaleString(),
    })
}

// 选择项数量
const checkedType = ref(0)

watch(() => props.data, (val) => {
    if (val.text) {
        /* formData.value.text = val.text
        checkWay.value = 1
        checkButton.value = '开始校对'
        isResult.value = false */
    }
}, { deep: true, immediate: true })

function switchType(index: number) {
    result.currentType = index
    result.list = result.typeList[index].list
    result.list.forEach(item => {
        item.active = false
    })
}

const emits = defineEmits(['replaceText'])

// 采纳后立即把修正写回编辑器正文：
// 原实现只改校对预览层，必须再点"校对完成"才会整体回写，用户采纳后看似没生效；
// 这里直接替换当前编辑器内容，预览层仍由 editor/preview/* 事件同步高亮。
function applyToEditor(origin: string, update: string) {
    const editor = (tinymce as any)?.get?.('tinyEditor') || (tinymce as any)?.activeEditor
    if (!editor || !origin || !update) return
    const html = editor.getContent()
    if (!html.includes(origin)) return
    editor.setContent(html.replace(origin, update))
}

function onAccept(item, index) {
    item.checked = !item.checked
    if (item.checked) {
        recordRevision(item)
        applyToEditor(item.origin_text, item.update_text)
    }
    EventBus.emit('editor/preview/accept', item)
    onIgnore(item, index)
}

function onAcceptAll() {
    result.typeList.map(item => {
        item.list.map(child => {
            child.checked = true
        })
    })
    const allList = result.typeList[0]?.list || []
    allList.forEach(item => {
        recordRevision(item)
        applyToEditor(item.origin_text, item.update_text)
    })
    EventBus.emit('editor/preview/acceptAll', allList)
    onIgnoreAll()
}

function onIgnore(item, index) {
    result.typeList[result.currentType].list.splice(index, 1)
    if (result.currentType === 0) {
        result.typeList.forEach((item2, index2) => {
            if (index2 > 0) {
                const subList = item2.list
                for (let i = 0; i < item2.list.length; i++) {
                    if (subList[i].type === item.type && subList[i].check_id === item.check_id) {
                        subList.splice(i, 1)
                        break
                    }
                }
            }
        })
    } else {
        const subList = result.typeList[0].list
        for (let i = 0; i < subList.length; i++) {
            if (subList[i].type === item.type && subList[i].check_id === item.check_id) {
                subList.splice(i, 1)
                break
            }
        }
    }
}

function onIgnoreAll() {
    result.list = []
    result.typeList.forEach(item => {
        item.list = []
    })
}

function checkClick(item) {
    result.list.forEach(item2 => {
        if (item2.check_id === item.check_id) {
            item2.active = !item2.active
        } else {
            item2.active = false
        }
    })
    EventBus.emit('editor/preview/focus', item)
}

EventBus.on('editor/check/save', () => {
    isResult.value = false
    checkButton.value = '开始校对'
})

function onSubmit() {
    if (isResult.value) {
        isResult.value = false
        checkButton.value = '开始校对'
        EventBus.emit('editor/check/preview', { visible: false })
        return
    }
    formRef.value.validate((valid) => {
        if (!valid) return;
        const params = { ...formData.value, check_list: [] }
        // 全文校对：直接取编辑器中的最新内容，props.article 可能滞后于用户的手动修改
        const latestArticle = (tinymce as any)?.activeEditor?.getContent() || props.article || ''
        if (checkWay.value === 1 && !params.text) {
            return ElMessage.warning("校对内容不能为空")
        } else if (checkWay.value === 2 && !latestArticle) {
            return ElMessage.warning("校对内容不能为空")
        }
        if (checkWay.value === 2) {
            params.text = latestArticle
        }
        checkedText.value = params.text
        typeList.value.map((item, index) => {
            if (params.type_list.indexOf(index) > -1) {
                params.check_list.push({
                    // 后端存的是逗号分隔的 keywords 字符串，这里兼容转成数组
                    keyword_list: item.keyword_list || (item.keywords ? String(item.keywords).split(',') : []),
                    name: item.name,
                    type: item.type,
                })
            }
        })
        loading.value = true
        let answer = ''
        chatMessages({
            onStart: async () => {},
            onPending: async (data) => {
                if (data?.answer) answer += data.answer
            },
            onEnd: (res) => {
                loading.value = false
                console.log('校对返回----', res)
                const outputs = res?.data?.outputs
                // 工作流直接输出对象（element_data/full_content）；对话型输出 JSON 字符串
                const result = outputs?.element_data ? outputs : ((outputs?.answer ?? outputs?.text ?? outputs?.out) || answer)
                handleCheckResult(result)
            },
            onClose: () => {},
            onError: (err) => {
                loading.value = false
                console.error('校对失败----', err)
                ElMessage.warning(err?.body ? `校对失败：${err.body}` : "校对失败，请稍后再试")
            },
            config: {
                header: DifyCheckApiKey,
                url: 'v1/workflows/run',
                method: 'post',
                body: {
                    inputs: {
                        check_list: JSON.stringify(params.check_list), // 勾选的校对项（工作流内规则解析节点处理）
                        text: params.text, // 正文
                    },
                    user: userID,
                    response_mode: 'streaming',
                }
            }
        })
    })
}
// 解析校对结果：支持工作流直接输出的对象（含 element_data/full_content），或 JSON 字符串；无 full_content 时按 origin_text 客户端生成预览内容
function handleCheckResult(answer: any) {
    checkButton.value = '重新校对'
    isResult.value = true
    checkedType.value = 0
    result.typeList = []
    let data: any = null
    if (answer && typeof answer === 'object') {
        data = answer
    } else {
        try {
            data = JSON.parse(String(answer || '').replace(/```(?:json)?/gi, '').trim())
        } catch (e) {
            data = null
        }
    }
    const elementData = Array.isArray(data) ? data : data?.element_data
    if (!elementData || !elementData.length) {
        ElMessage.warning(data ? '未发现校对问题' : '校对失败，请稍后再试')
        return
    }
    const fullContent = (!Array.isArray(data) && data?.full_content) || buildCheckContent(elementData)
    const typeList = {
        all: {
            name: '全部类型',
            list: []
        }
    }
    elementData.forEach((item: any, idx: number) => {
        const item2 = { ...item, check_id: item.check_id || `check-${idx}`, checked: false, active: false }
        if (typeList[item.type]) {
            typeList[item.type].list.push(item2)
        } else {
            typeList[item.type] = {
                name: item.type,
                list: [item2]
            }
        }
        typeList.all.list.push(item2)
    })
    result.typeList = Object.values(typeList)
    EventBus.emit('editor/check/preview', { content: fullContent, visible: true })
    console.log(result.typeList);
    switchType(0)
}
// 按 origin_text 在校对原文中包裹 check-base-line 标记，生成预览内容
function buildCheckContent(list: any[]) {
    let content = checkedText.value || props.article || formData.value.text || ''
    list.forEach((item: any, idx: number) => {
        const id = item.check_id || `check-${idx}`
        const origin = item.origin_text || item.origin || ''
        if (origin && content.includes(origin)) {
            content = content.replace(origin, `<span class="check-base-line" id="${id}">${origin}</span>`)
        }
    })
    return content
}
</script>
<style lang="scss">
.doc-word-check {
    height: 100%;
    display: flex;
    flex-direction: column;

    .form,
    .result {
        flex: 1;
        overflow: auto;
        display: flex;
        flex-direction: column;
    }

    .submit {
        text-align: right;

        .el-button {
            height: 32px;
            border-radius: 4px 4px 4px 4px;
        }
    }

    .form-tabs {
        margin-bottom: 20px;
        display: flex;
        background: rgba(#EBEEF5, 0.5);
        border-radius: 4px 4px 4px 4px;
        padding: 8px;

        .el-radio-button {
            flex: 1;

            &.is-active {
                .el-radio-button__inner {
                    background: #fff;
                    color: #161630;
                    box-shadow: none;

                    img {
                        opacity: 1;
                    }
                }
            }
        }

        .el-radio-button__inner {
            display: flex;
            align-items: center;
            text-align: center;
            justify-content: center;
            background: none;
            border: 0;
            color: rgba(#161630, 0.4);
            padding: 9px 15px;

            img {
                margin-right: 6px;
                opacity: 0.4;
            }
        }
    }


    .result-tabs {
        display: flex;
        margin-bottom: 20px;
        position: relative;

        &::before {
            content: "";
            width: 100%;
            height: 40px;
            position: absolute;
            background-color: rgb(233, 246, 255);
            left: 0;
            bottom: 0;
            border-top-left-radius: 10px;
            border-top-right-radius: 10px;
        }

        .el-radio-button {
            flex: 1;

            &.is-active {
                .el-radio-button__inner {
                    background: #fff;
                    color: #161630;
                    box-shadow: none;
                    font-weight: 500;
                    border-top-left-radius: 10px;
                    border-top-right-radius: 10px;
                    line-height: 52px;
                }
            }
        }

        .el-radio-button__inner {
            display: block;
            text-align: center;
            background: none;
            border: 0;
            font-size: 18px;
            color: #3D3D3D;
            padding: 0;
            height: 52px;
            overflow: hidden;
            line-height: 63px;
        }
    }

    .el-form-item {
        display: block;

        .el-checkbox-button {
            margin-right: 12px;
            margin-bottom: 5px;

            &.is-checked {
                .el-checkbox-button__inner {
                    background: rgba(42, 91, 244, 0.15);
                    color: #2A5BF4;
                }
            }
        }

        .el-checkbox-button__inner {
            background: rgba(235, 238, 245, 0.5);
            border-radius: 4px;
            font-size: 15px;
            color: #161630;
            border: 0;
            padding: 9px 25px;
        }
    }

    .buttons {
        display: flex;
        align-items: center;
        justify-content: space-between;
    }

    .result-type {
        width: 120px;
    }

    .operate2 {
        display: flex;
        font-size: 15px;
        color: #2A5BF4;

        &>div {
            margin-left: 20px;
            cursor: pointer;
        }
    }

    .check-type {
        padding-top: 12px;

        .el-tag {
            font-size: 15px;
            height: 26px;
            margin-top: 8px;
            background: #EAEBF0;
            color: #535456;
            border: 0;
            border-radius: 26px;
            padding: 0 12px;
            cursor: pointer;

            &+.el-tag {
                margin-left: 8px;
            }

            &.active {

                background: rgba(98, 74, 255, 0.16);
                color: #624AFF;
            }

            .el-tag__close {
                background-color: #8e98c5;
                color: #fff;

                &:hover {
                    background-color: #f56c6c;
                }
            }
        }
    }

    .operate {
        display: flex;
        font-size: 15px;
        color: #333;

        &>div {
            display: flex;
            align-items: center;
            cursor: pointer;

            span {
                margin-left: 8px;
            }
        }

        .el-icon {
            width: 18px;
            height: 18px;
            box-sizing: border-box;
            border-radius: 3px;
            display: flex;
            align-items: center;
            justify-content: center;
        }

        .accept {
            margin-right: 20px;

            .el-icon {
                background-color: #161630;
                color: #fff;
            }

            &.active {
                .el-icon {
                    background-color: #FF5967;
                }
            }
        }

        .ignore {
            .el-icon {
                background-color: #fff;
                border: 1px solid #D9D9D9;
                color: #161630;
                font-size: 13px;
            }

            &.active {
                .el-icon {
                    border: 1px solid #FFCED3;
                    color: #FF5967;
                }
            }
        }
    }

    .check-list {
        margin-top: 18px;
        font-size: 15px;
        flex: 1;
        overflow: auto;

        .check-item {
            background: rgba(230, 237, 250, 0.5);
            border-radius: 8px 8px 8px 8px;
            border: 1px solid #E2E7F3;
            padding: 15px;
            position: relative;
            margin-bottom: 10px;
            cursor: pointer;


            &.checked,
            &.active {
                background: #FFF4F5;
                border: 1px solid #FFA6AD;

                .accept {
                    .el-icon {
                        background-color: #FF5967;
                    }
                }

                .ignore {
                    .el-icon {
                        border: 1px solid #FFCED3;
                        color: #FF5967;
                    }
                }
            }
        }

        .name {
            display: flex;
            align-items: center;
            color: #161630;
            font-weight: 500;

            .el-icon {
                margin-right: 6px;
                font-size: 20px;
                color: #19254f;
            }

            .rev-time {
                margin-left: 8px;
                font-size: 13px;
                font-weight: 400;
                color: #86909C;
            }
        }

        .operate {
            position: absolute;
            right: 15px;
            top: 15px;
        }

        .content {
            display: flex;
            align-items: center;
            font-weight: 400;
            line-height: 20px;
            margin-top: 16px;

            &>div {
                flex-shrink: 0;
            }

            .original {
                color: #FF5967;
                max-width: calc(50% - 23px);
            }

            .arrow {
                width: 14px;
                height: 14px;
                background: url(~@/assets/img/aiDoc/check-arrow.png) no-repeat;
                background-size: 100% 100%;
                margin: 0 16px;
            }

            .recommend {
                color: #535456;
                flex: 1;
            }
        }
    }
}
</style>
