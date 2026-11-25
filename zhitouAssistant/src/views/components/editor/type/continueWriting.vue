<template>
    <div class="w-full h-full columnFlex g-flex-1 overflow-hidden overflow-y-auto">
        <g-simple-form :form="pageData.form" :inline="true" label-width="160px" class="form g-flex-1 overflow-hidden overflow-y-auto"
            v-model:data="form" ref="formRef"
            :view="false" :loading="page.loading" labelPosition="top"
            :rules-ref="pageData.rulesRef" :submitBtn="false"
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
import pageData from '../service/continueWritingPageService'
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
            },
            form: {
                add_on: {},
                requirements: [],
                style: [],
                length: '',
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

        const generate = () => {
            formRef.value.validate((valid) => {
                if (valid) {
                    submit()
                }
            })
        }
        const submit = () => {
            const data = {
                ...state.form,
                add_on: {
                    requirements: state.form.requirements,
                    style: state.form.style,
                    length: state.form.length,
                },
            }
            console.log(data)
            state.form = data

            nextTick(() => {
                emit('submit', data)
            })
        }

        onMounted(() => {
        })
        return {
            ...toRefs(state),
            pageData,
            submit,
            generate,
            formRef,
            getThemeConfig,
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
