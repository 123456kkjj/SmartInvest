<template>
    <div class="doc-word-check">
        <div class="form" v-show="!isResult">
            <el-radio-group class="form-tabs" v-model="formData.way">
                <el-radio-button :value="2"><img src="@/assets/img/aiDoc/check-all.png">全文校对</el-radio-button>
                <el-radio-button :value="1"><img src="@/assets/img/aiDoc/check-select.png">选定文段校对</el-radio-button>
            </el-radio-group>
            <el-form ref="formRef" :model="formData" :rules="formRules">
                <el-form-item label="校对内容" prop="text" v-if="formData.way === 1">
                    <el-input type="textarea" :rows="6" v-model="formData.text" />
                </el-form-item>
                <el-form-item label="校对项" prop="type_list">
                    <el-checkbox-group v-model="formData.type_list">
                        <el-checkbox-button v-for="(item, index) in typeList" :key="index" :label="item.name" :value="item.type" />
                    </el-checkbox-group>
                </el-form-item>
            </el-form>
        </div>
        <div class="result" v-show="isResult">
            <el-radio-group class="result-tabs" v-model="resultTabs">
                <el-radio-button :value="1">校对建议</el-radio-button>
                <el-radio-button :value="2">修订记录</el-radio-button>
            </el-radio-group>
            <div class="buttons">
                <el-select class="result-type" v-model="checkedType" @change="switchType">
                    <el-option v-for="(item, index) in result.typeList" :key="item.value" :label="item.name" :value="index" />
                </el-select>
                <div class="operate2" v-if="result.typeList.length">
                    <div class="accept" :class="{ active: checkedCount === result.list.length }" @click="onAcceptAll">
                        <span>全部采纳</span>
                    </div>
                    <div class="ignore" :class="{ active: checkedCount === 0 }" @click="onIgnoreAll">
                        <span>全部忽略</span>
                    </div>
                </div>
            </div>
            <div class="check-list">
                <div class="check-item" v-for="(item, index) in result.list" :key="index" :class="{ 'checked': item.checked }">
                    <div class="name">
                        <gIcon type="WarningFilled" />{{ item.type }}({{ item.origin_text_index.length }})
                    </div>
                    <div class="operate">
                        <div class="accept" @click="onAccept(item)">
                            <gIcon type="Select" /><span v-show="item.checked">采纳</span>
                        </div>
                        <div class="ignore" @click="onIgnore(item)">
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
        </div>
        <div class="submit">
            <el-button color="#624AFF" :loading="loading" @click="onSubmit">{{ checkButton }}</el-button>
        </div>
    </div>
</template>
<script lang="ts" setup>
import { ref, reactive, watch, computed, defineProps, defineEmits } from 'vue'
import { proofread } from '../service/api'
import { page } from "@/views/system/aiDocManage/checkType/service/api"
import { ElMessage, ElMessageBox } from "element-plus";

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
const formData = ref({
    text: '',
    way: 2,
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

// 选择项数量
const checkedType = ref(0)
const checkedCount = computed(() => {
    const checked = result.list.filter(item => item.checked)
    return checked.length
})

watch(() => props.data, (val) => {
    if (val.text) {
        formData.value.text = val.text
        formData.value.way = 1
        checkButton.value = '开始校对'
        isResult.value = false
    }
}, { deep: true, immediate: true })

function switchType(index: number) {
    result.currentType = index
    result.list = result.typeList[index].list
}

function removeType(index: number) {
    ElMessageBox.confirm("确定删除此类型结果吗?", "提示").then(() => {
        result.typeList.splice(index, 1)
        if (result.currentType === index) {
            result.list = []
            switchType(0)
        }
    })
}

const emits = defineEmits(['replaceText'])
function onTextUpdate() {
    emits('replaceText', formData.value.text)
}

function acceptReplace(item, index) {
    const arr = item.origin_text_index[index]
    const text = formData.value.text
    formData.value.text = text.substring(0, arr[0]) + item.update_text + text.substring(arr[1])
    if (item.origin_text.length !== item.update_text.length) {
        const diff = item.update_text.length - item.origin_text.length
        item.origin_text_index.forEach((arr2, index2) => {
            if (index2 > index) {
                arr2[0] += diff
                arr2[1] += diff
            }
        })

        item.update_text_index.forEach((arr2, index2) => {
            if (index2 > index) {
                if (index2 > 0) {
                    arr2[0] += diff
                }
                arr2[1] += diff
            }
        })
    }
    if (index < item.origin_text_index.length - 1) {
        acceptReplace(item, index + 1)
    }
}

function ignoreReplace(item, index) {
    const arr = item.update_text_index[index]
    const text = formData.value.text
    formData.value.text = text.substring(0, arr[0]) + item.origin_text + text.substring(arr[1])
    if (item.origin_text.length !== item.update_text.length) {
        const diff = item.origin_text.length - item.update_text.length
        item.update_text_index.forEach((arr2, index2) => {
            if (index2 > index) {
                arr2[0] += diff
                arr2[1] += diff
            }
        })
        item.origin_text_index.forEach((arr2, index2) => {
            if (index2 > index) {
                if (index2 > 0) {
                    arr2[0] += diff
                }
                arr2[1] += diff
            }
        })
    }
    if (index < item.update_text_index.length - 1) {
        ignoreReplace(item, index + 1)
    }
}

function onAccept(item, click = true) {
    item.checked = !item.checked
    if (item.origin_text_index.length) {
        if (item.checked) {
            acceptReplace(item, 0)
        } else {
            ignoreReplace(item, 0)
        }
    }
    if (click) {
        onTextUpdate()
    }
}

function onAcceptAll() {
    result.typeList.map(item => {
        item.list.map(child => {
            if (!child.checked) {
                onAccept(child, false)
            }
        })
    })
    onTextUpdate()
}

function onIgnore(item) {
    item.checked = true
    onAccept(item)
}

function onIgnoreAll() {
    result.typeList.map(item => {
        item.list.map(child => {
            if (child.checked) {
                onAccept(child, false)
            }
        })
    })
    onTextUpdate()
}

function onSubmit() {
    if (isResult.value) {
        isResult.value = false
        checkButton.value = '开始校对'
        return
    }
    formRef.value.validate((valid) => {
        if (!valid) return;
        const params = { ...formData.value, check_list: [] }
        if (params.way === 1 && !params.text) {
            return ElMessage.warning("校对内容不能为空")
        } else if (params.way === 2 && !props.article) {
            return ElMessage.warning("校对内容不能为空")
        }
        if (params.way === 2) {
            params.text = props.article
        }
        typeList.value.map(item => {
            if (params.type_list.indexOf(item.type) > -1) {
                params.check_list.push({
                    keyword_list: item.keyword_list,
                    name: item.name,
                    type: item.type,
                })
            }
        })
        loading.value = true
        proofread(params).then((res: any) => {
            if (res.code === 200) {
                checkButton.value = '重新校对'
                isResult.value = true
                checkedType.value = 0
                result.typeList = []
                if (!res.data || !res.data.length) {
                    checkedType.value = undefined
                    return ElMessage.warning("暂无校对建议")
                }
                const typeList = {
                    all: {
                        name: '全部类型',
                        count: 0,
                        list: []
                    }
                }
                res.data.map(item => {
                    const origin_text_index = item.origin_text_index || []
                    const update_text_index = origin_text_index.map(arr => {
                        return [arr[0], arr[0] + item.update_text.length]
                    })
                    const item2 = { ...item, checked: false, origin_text_index, update_text_index }
                    if (typeList[item.type]) {
                        typeList[item.type].count++
                        typeList[item.type].list.push(item2)
                    } else {
                        typeList[item.type] = {
                            name: item.type,
                            count: 1,
                            list: [item2]
                        }
                    }
                    typeList.all.count++
                    typeList.all.list.push(item2)
                })
                result.typeList = Object.values(typeList)
                switchType(0)
            }
        }).finally(() => {
            loading.value = false
        }).catch(() => {
            ElMessage.warning("校对失败，请稍后再试")
        })
    })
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
        border: 1px solid #EBEEF5;
        padding: 16px 0;
        text-align: right;

        .el-button {
            height: 32px;
            background: linear-gradient(213deg, #2A92F4 1%, #2A5BF4 100%);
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
            &+.el-checkbox-button {
                margin-left: 12px;
            }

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


            &.checked {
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
