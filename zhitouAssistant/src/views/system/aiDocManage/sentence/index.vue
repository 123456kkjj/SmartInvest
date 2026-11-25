<template>
    <page>
        <list :showTitle="false">
            <div class="w-full rowFlexBetween g-m-t-20 g-m-b-20">
                <el-radio-group v-model="page.activeTab">
                    <el-radio-button class="" value="sentence">金句</el-radio-button>
                    <el-radio-button class="" value="category">分类</el-radio-button>
                </el-radio-group>

                <!-- <el-tabs v-model="page.activeTab" class="demo-tabs">
                    <el-tab-pane label="模版" name="template">模版</el-tab-pane>
                    <el-tab-pane label="分类" name="category">分类</el-tab-pane>
                </el-tabs> -->

                <template v-if="page.activeTab === 'sentence'">
                    <div>
                        <el-button type="primary" @click="addSentence">添加金句</el-button>

                        <!--  @fileChange="fileChange" @callback="uploadFileCB" -->
                        <el-button type="primary" @click="mutilImport">批量导入</el-button>
                    </div>
                </template>
                <el-button type="primary" @click="addCategory" v-else-if="page.activeTab === 'category'">添加分类</el-button>
            </div>
            <sentence ref="sentenceRef" v-if="page.activeTab === 'sentence'"></sentence>
            <category ref="categoryRef" v-else-if="page.activeTab === 'category'"></category>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs } from "vue"
import sentence from './sentence.vue'
import category from './category.vue'
import { useRouter } from 'vue-router'
import modal from '@/utils/modal'

export default defineComponent({
    name: "",
    components: {
        category,
        sentence,
    },
    setup() {
        const sentenceRef = ref()
        const categoryRef = ref()
        const router = useRouter()
        const state = reactive({
            page: {
                activeTab: 'sentence',
            }
        })
        
        const addCategory = () => {
            categoryRef.value.editCategory({})
        }
        const addSentence = () => {
            sentenceRef.value.sentenceEdit({})
        }
        const mutilImport = () => {
            modal({
                title: '批量导入',
                getList: sentenceRef.value.getList,
                component: () => import('./component/upload.vue'),
            })
        }

        onMounted(() => {
        })
        return {
            ...toRefs(state),
            addCategory,
            addSentence,
            categoryRef,
            sentenceRef,
            mutilImport,
        }
    }
})
</script>
<style lang="scss" scoped >
.mutil-upload {
    margin-left: 8px;
    display: inline-block;
    width: max-content !important;
}
</style>
