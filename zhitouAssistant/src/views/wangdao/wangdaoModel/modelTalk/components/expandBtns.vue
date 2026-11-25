<template>
    <div class="g-flex">
        <el-select class="select g-m-r-6" size="small" :disabled="getDisabledStatus('model')" v-model="form.model" v-if="showExpandBtn?.includes('model')">
            <el-option v-for="item in page.modelOptions" :key="item.value" :value="item.value" :label="item.label"></el-option>
        </el-select>
        <el-check-tag class="g-flex inline-flex g-m-r-6" effect="dark" type="primary" :disabled="getDisabledStatus('deepThinking')" v-model:checked="form.deepThinking" v-if="showExpandBtn?.includes('deepThinking')">
            <img v-if="getDisabledStatus('deepThinking')" class="icon-14 g-m-r-2" src="@/assets/img/chat/deepseek-icon_disabled.png" alt="">
            <img v-else class="icon-14 g-m-r-2" src="@/assets/img/wangdaomodel/deepseek-icon.png" />
            <span>深度思考</span>
        </el-check-tag>
        <el-check-tag class="g-flex inline-flex g-m-r-6" effect="dark" type="primary" :disabled="getDisabledStatus('onlineSearch')" v-model:checked="form.onlineSearch" v-if="showExpandBtn?.includes('onlineSearch')">
            <img v-if="getDisabledStatus('onlineSearch')" class="icon-12 g-m-r-2" src="@/assets/img/chat/internet_disabled.png" alt="">
            <img v-else class="icon-12 g-m-r-2" src="@/assets/img/chat/internet.svg" alt="">
            <span>联网搜索</span>
        </el-check-tag>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, toRefs, watch, onMounted, computed } from 'vue'
import { botListAll } from '../../service/api'
export default defineComponent({
    props: {
        showExpandBtn: {
            type: Array,
            default: () => []
        },
        disabledKeys: {
            type: Array,
            default: () => []
        },
    },
    setup(prop, { emit }) {
        const state = reactive({
            form: {
                model: undefined,
                deepThinking: true,
                onlineSearch: false,
            },
            page: {
                modelOptions: [],
            }
        });

        watch(() => state.form.deepThinking, () => {
            emit('update:deepThinking', state.form.deepThinking)
        })
        watch(() => state.form.onlineSearch, () => {
            emit('update:onlineSearch', state.form.onlineSearch)
        })
        watch(() => state.form.model, () => {
            emit('update:model', state.form.model)
        })

        const getDisabledStatus = computed(() => {
            return (key) => {
                return prop.disabledKeys.includes(key)
            }
        })

        const getModelOptions = async () => {
            botListAll().then((res) => {
                state.page.modelOptions = res.data.map((item: any) => {
                    return {
                        ...item,
                        label: item.modelName,
                        value: item.id,
                    }
                })
                state.form.model = state.page.modelOptions?.[0]?.value
            })
        }
        const initUpdate = () => {
            if (prop.showExpandBtn?.includes('deepThinking')) {
                emit('update:deepThinking', state.form.deepThinking)
            }
            if (prop.showExpandBtn?.includes('onlineSearch')) {
                emit('update:onlineSearch', state.form.onlineSearch)
            }
        }
        onMounted(() => {
            getModelOptions()
            initUpdate()
        })
        return {
            ...toRefs(state),
            getDisabledStatus,
        }
    },
})
</script>
<style lang="scss" scoped>
.el-check-tag {
    font-size: 13px;
    color: #384D6B;
    font-weight: 400;
    background-color: #fff;
    border-radius: 4px 4px 4px 4px;
    padding: 6px 4px;
    border: 1px solid rgba(56,77,107,0.18);
}
.is-disabled{
    .el-icon{
        color: #C2CAD3;
    }
    color: rgba(56,77,107,0.18);
    background-color: #f5f7fa !important;
}
.select {
    display: inline-block;
    width: 120px;
    height: 28px;
    :deep .el-select__wrapper {
        height: 28px;
    }
    :deep .el-input__wrapper {
        height: 28px;
        line-height: 28px;
        box-sizing: border-box;
    }
}
</style>
