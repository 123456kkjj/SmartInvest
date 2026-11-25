<template>
    <div class="box">
        <div class="content">
            <div class="g-m-b-20">
                
                <div class="rowFlexBetween">
                    <div></div>
                    <div class="g-flex">
                        <el-button type="success" size="small" @click="toPage('/aiDoc/fileContrast/detail')">新建对比</el-button>
                    </div>
                </div>

                {{ page.fileList }}
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, nextTick, onBeforeMount, computed } from "vue"
import pageData from "./service/pageService"
import store from '@/store'
import modal from "@/utils/modal"
import { ElMessageBox, ElMessage } from "element-plus"
import { ElMessageSuccess, ElMessageCancel } from "@/utils/index"
import { useRouter } from 'vue-router'
import { toPage } from '@/utils/index'

export default defineComponent({
    components: {
    },
    setup() {
        const router = useRouter()
        const state = reactive({
            page: {
                fileList: [],
            }
        })
        
        const getList = () => {

        }
        const assetsChoose = () => {
            modal({
                chooseType: 'single',
                component: () =>import("@/views/aiDoc/outline/components/assetsChoose/index.vue"),
                submit: (selections) => {
                    const files = selections.map(item => {
                        return {
                            id: item.id,
                            name: item.fileName,
                            status: 'success',
                            targetUrl: item.url,
                            size: item.materialSize,
                            data: item,
                            fileSource: 'assets', // 文件来源：素材库
                        }
                    })
                    state.page.fileList = files
                }
            })
        }
        const articleChoose = () => {
            modal({
                chooseType: 'single',
                component: () =>import("@/views/aiDoc/outline/components/articleChoose/index.vue"),
                submit: (selections) => {
                    const files = selections.map(item => {
                        return {
                            id: item.id,
                            name: item.fileName,
                            status: 'success',
                            targetUrl: item.url,
                            size: item.materialSize,
                            data: item,
                            fileSource: 'assets', // 文件来源：素材库
                        }
                    })
                    state.page.fileList = files
                }
            })
        }
        onBeforeMount(() => {
        })
        onMounted(() => {
            articleChoose()
        })
        return {
            ...toRefs(state),
            pageData,
            getList,
            toPage,
        }
    }
})
</script>
<style lang="scss" scoped>
.box {
    display: flex;
    flex-direction: column;
    height: 100%;
    padding: 20px;
    overflow: hidden;
    box-sizing: border-box;
}
</style>
