<template>
    <div class="container">
        <div class="desc-box">
            <div class="tit">
                <span>请选择您想要生成的</span>
                <span class="col-purple">{{store.getters.document_display_text?.[0].value}}类型</span>
            </div>
            <div class="desc g-m-t-30">精准赋能央企国企与党政机关的AI写作工具，确保行文规范、严谨、高效，提升公文合规性与行政效能。</div>
            <img class="scene-bg" :src="getThemeConfig.aiDoc.sceneBg" alt="">
        </div>

        <div class="content">
            <g-simple-form :form="pageData.form" :inline="true" label-width="160px" class="form"
                v-model:data="form" ref="formRef"
                :view="false" :loading="page.loading" labelPosition="top"
                :rules-ref="pageData.rulesRef" :submitBtn="false"
            />

            <div class="g-flex g-flex-row-center g-m-t-20 g-m-b-40">
                <el-button type="primary" @click="nextStep">下一步</el-button>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onBeforeMount, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import pageData from './service/step1PageService'
import { templateClassificationTree, templatePageQuery } from './service/api'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
        isChangeStep: {
            type: Boolean,
        },
    },
    setup(prop, { emit }) {
        const formRef = ref()
        const router = useRouter()
        const state = reactive({
            form: {
                category: undefined,
                scene: undefined,
                templateId: undefined,
            },
            page: {
                isInit: true,
                loading: false,
                tree: [], // 树形数据
            }
        })
        watch(() => state.form.category, () => {
            updateSceneList()
        })
        watch(() => state.form.scene, () => {
            if (!prop.isChangeStep) {
                state.form.templateId = undefined
            }

            updateTemplateList()
        })
        watch(() => state.form, () => {
            emit('update:data', state.form)
        }, { deep: true })

        const setCategoryList = (data) => {
            let list = data?.filter(item => item.children && item.children?.length > 0)?.map(item => {
                // const d = { label: item.name, value: item.id, icon: require('@/assets/img/aiDoc/scene_type.png'), }
                const d = { label: item.name, value: item.id, }
                return d
            })

            // 设置到表单选项里
            const index = pageData.form.findIndex(item => item.prop === 'category')
            if (index !== -1) {
                pageData.form[index].options = list
            }

            // 默认选中第一个
            if (!prop.isChangeStep) {
                state.form.category = list?.[0]?.value
            }
        }
        const updateSceneList = () => {
            const cindex = state.page.tree.findIndex(item => item.id === state.form.category)
            const sceneList = state.page.tree?.[cindex]?.children

            const list = sceneList?.map(item => {
                return { label: item.name, value: item.id }
            })

            const sindex = pageData.form.findIndex(item => item.prop === 'scene')
            if (sindex !== -1) {
                pageData.form[sindex].options = list
            }

            // 默认选中第一个
            if (!prop.isChangeStep) {
                state.form.scene = list?.[0]?.value
            }
        }
        const updateTemplateList = () => {
            const data = {
                pageNo: 1,
                pageSize: -1,
                classificationId: state.form.category,
                subClassificationId: state.form.scene,
            }
            templatePageQuery(data).then((res: any) => {
                const empty = [{ label: '空白文档', value: -1, elementIcon: `Files`, size: 30, color: '#2A5BF4', disabledZoomIn: true, }]

                const list = res?.records?.map(item => {
                    return { label: item.templateName, value: item.id, icon: item.previewPicUrl, data: item, }
                })

                const sindex = pageData.form.findIndex(item => item.prop === 'templateId')
                if (sindex !== -1) {
                    pageData.form[sindex].options = [...list]
                }
            }).finally(() => {
                emit('update:isChangeStep', false)
            })
        } 
        const getScene = () => {
            return new Promise((resolve, reject) => {
                state.page.loading = true
                templateClassificationTree().then(res => {
                    resolve(res)

                    nextTick(() => {
                        state.page.tree = res.data
                        setCategoryList(res.data)
                    })
                }).finally(() => {
                    state.page.loading = false
                    state.page.isInit = false
                })
            })
        }
        const nextStep = () => {
            formRef.value?.validate(valid => {
                if (valid) {
                    emit('nextStep')
                }
            })
        }
        const valid = (cb) => {
            formRef.value?.validate(valid => {
                if (valid) {
                    cb(valid)
                }
            })
        }
        const initData = () => {
            (state as any).form = prop.data
        }
        onBeforeMount(() => {
            store.dispatch('dict/getDict', ['document_display_text'])
        })
        onMounted(() => {
            getScene().then((res) => {
                initData()
            })
        })
        return {
            store,
            ...toRefs(state),
            pageData,
            nextStep,
            formRef,
            getThemeConfig,
            valid,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    width: 100%;
    max-width: 1200px;
    margin: 0 auto;
}
.desc-box {
    position: relative;
    padding: 54px 0 56px;
    .tit {
        font-weight: 500;
        font-size: 40px;
        color: #161630;
        line-height: 40px;
    }
    .scene-bg {
        position: absolute;
        top: 0;
        right: 0;
        height: 302px;
        z-index: 1;
    }
}
.desc {
    max-width: 580px;
    font-size: 15px;
    color: #78797B;
    line-height: 24px;
}
.content {
    position: relative;
    padding: 24px 40px;
    box-sizing: border-box;
    background: rgba(255,255,255,0.5);
    border-radius: 14px 14px 14px 14px;
    border: 2px solid #FFFFFF;
    backdrop-filter: blur(12px);
    z-index: 2;
}
.form {
    :deep .el-form-item__content {
        width: 100%;
    }
}
</style>
