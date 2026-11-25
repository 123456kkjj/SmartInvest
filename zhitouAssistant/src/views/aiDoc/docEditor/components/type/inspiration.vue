<template>
    <div class="w-full h-full columnFlex overflow-hidden overflow-y-auto">
        <g-simple-form :form="getForm" :inline="true" label-width="160px" class="form g-flex-1 overflow-hidden overflow-y-auto"
            v-model:data="form" ref="formRef"
            :view="false" :loading="page.loading" labelPosition="top"
            :rules-ref="pageData.rulesRef" :submitBtn="false" v-if="!page.isInit"
        />

        <div class="footer">
            <el-divider class="g-m-b-16" />
            <el-button :color="getThemeConfig.primaryColor" :loading="page.loading" @click="generate">开始生成</el-button>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import { ElMessage } from 'element-plus'
import pageData from '../service/inspirationPageService'
import { sentenceClassificationTree } from '../service/api'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
    },
    components: {
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            page: {
                loading: false,
                isInit: true,
                level1Data: [],
                level2Data: [],
            },
            form: {
                text: undefined,
                leaderScene: undefined,
                subClassificationIds: [],
            },
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
        }, { deep: true })
        watch(() => prop.data, () => {
            const diff = JSON.stringify(prop.data) !== JSON.stringify(state.form)
            if (diff) {
                (state as any).form = prop.data
            }
        }, { immediate: true })

        const getForm = computed(() => {
            // 判断选中的子级中的父层级，名称是否包含xx
            const ids = state.form.subClassificationIds
            const l1Ids = state.page.level2Data.filter(item => ids?.includes(item.id))?.map(item => item?.parentId)
            const l1Names = state.page.level1Data.filter(item => l1Ids?.includes(item.id))?.map(item => item?.name)
            const isExist = l1Names?.includes("领导金句")

            if (isExist) {
                return pageData.leaderForm
            }
            else {
                return pageData.form
            }
        })

        const generate = () => {
            formRef.value.validate((valid) => {
                if (valid) {
                    submit()
                }
            })
        }
        const submit = () => {
            const data = {
                text: state.form.text,
                leaderScene: state.form.leaderScene,
                subClassificationIds: state.form.subClassificationIds,
            }
            state.form = data

            nextTick(() => {
                emit('submit', data)
            })
        }
        const getClassification = () => {
            sentenceClassificationTree().then(res => {
                // 整理数据
                const data = res.data?.filter(item => item.children && item.children?.length > 0)?.map(item => {
                    const children = item.children?.map(item2 => {

                        // 二级数据
                        const d = {
                            ...item2,
                            label: item2.name,
                            value: item2.id,
                        }
                        state.page.level2Data.push(d)
                        return d
                    })

                    // 一级数据
                    const d = {
                        ...item,
                        label: item.name,
                        value: item.id,
                        children,
                    }
                    state.page.level1Data.push(d)
                    return d
                })

                // 赋值
                const lv1Index = pageData.form.findIndex(item => item.prop === 'subClassificationIds');
                pageData.form[lv1Index].options = data;

                const lv2Index = pageData.leaderForm.findIndex(item => item.prop === 'subClassificationIds');
                pageData.leaderForm[lv2Index].options = data;
            }).finally(() => {
                state.page.isInit = false
            })
        }

        onMounted(() => {
            getClassification()
        })
        return {
            ...toRefs(state),
            pageData,
            submit,
            generate,
            formRef,
            getThemeConfig,
            getForm,
        }
    },
})
</script>
<style lang="scss" scoped>
.footer {
    width: 100%;
    text-align: right;
}
</style>
