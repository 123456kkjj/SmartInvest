<template>
    <page>
        <list :showTitle="false">
            <div class="w-full rowFlexBetween g-m-t-20 g-m-b-20">
                <el-radio-group v-model="page.activeTab">
                    <el-radio-button class="" value="articleList">范文</el-radio-button>
                    <el-radio-button class="" value="category">分类</el-radio-button>
                </el-radio-group>

                <template v-if="page.activeTab === 'articleList'">
                    <div>
                        <el-button type="primary" @click="addtemplateList">添加范文</el-button>
                    </div>
                </template>
                <el-button type="primary" @click="addCategory" v-else-if="page.activeTab === 'category'">添加分类</el-button>
            </div>
            <articleList ref="articleListRef" v-if="page.activeTab === 'articleList'"></articleList>
            <category ref="categoryRef" v-else-if="page.activeTab === 'category'"></category>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs } from "vue"
import articleList from './articleList.vue'
import category from './category.vue'
import { useRouter } from 'vue-router'
import modal from '@/utils/modal'

export default defineComponent({
    name: "",
    components: {
        category,
        articleList,
    },
    setup() {
        const articleListRef = ref()
        const categoryRef = ref()
        const router = useRouter()
        const state = reactive({
            page: {
                activeTab: 'articleList',
            }
        })
        
        const addCategory = () => {
            categoryRef.value.editCategory({})
        }
        const addtemplateList = () => {
            router.push({
                path: '/system/aiDocManage/articleEdit',
            })
        }

        onMounted(() => {
        })
        return {
            ...toRefs(state),
            addCategory,
            addtemplateList,
            categoryRef,
            articleListRef,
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
