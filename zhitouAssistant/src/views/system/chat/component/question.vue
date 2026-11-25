<template>
    <el-dialog :model-value="visible" title="推荐问题" :before-close="handleClose" :draggable="true" :close-on-click-modal="false" width="1000px">
        <span class="w-full g-flex g-m-b-8" v-for="(item2, index2) in pageData.faqList" :key="index2">
            <el-input placeholder="请输入" v-model="pageData.faqList[index2].faq" />
            <template v-if="isKonw">
                <div class="faq-title">知识库：</div>
                <el-select v-model="pageData.faqList[index2].libraries1" collapse-tags collapse-tags-tooltip
                    multiple placeholder="请选择" style="width: 240px">
                    <el-option v-for="(item, index) in store.getters.law_file.slice(1)" :key="index" :label="item.name" :value="item.value"/>
                </el-select>
            </template>
            <el-icon class="g-m-l-8 g-font-xl" @click="pageData.faqList.push({faq: '', libraries: '', libraries1: ''})"><CirclePlusFilled /></el-icon>
            <el-icon class="g-m-l-8 g-font-xl" @click="pageData.faqList.splice(index2, 1)" v-if="pageData.faqList.length > 1"><RemoveFilled /></el-icon>
        </span>
        <el-icon class="g-m-l-8 g-font-xl" @click="pageData.faqList = [{faq: '', libraries: '', libraries1: ''}]" v-if="!pageData.faqList || pageData.faqList.length ===0"><CirclePlusFilled /></el-icon>
        
        <div class="g-text-center" style="width: 100%;">
            <el-button type="primary" @click="submit" :loading="btnLoading">
              保存
            </el-button>
            <el-button @click="close">
              取消
            </el-button>
        </div>
    </el-dialog> 
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs } from 'vue'
import pageData from "../service/pageService"
import store from '@/store'
import { getFaq, updateFaq } from "../service/api"
import { ElMessage } from 'element-plus'
import { ElMessageSuccess } from '@/utils'
export default defineComponent({
    props: {
        type: {
            type: String
        },
        close:{
            type:Function
        },
        id: {
            type: Number,
        },
        getList:{
            type:Function
        },
        modelType: {
            type: Number,
        }
    },
    setup(prop) {
        const state = reactive({
            visible:true,
            btnLoading: false,
        })
        const vaild = () => {
            let flag = true
            const len = pageData.faqList.length
            for(let i = 0; i< len;i++){
                const item = pageData.faqList[i]
                if(prop.modelType == 5){
                    if(!item.libraries1.length || !item.faq){
                        flag = false
                        break
                    }
                }else{
                    if(!item.faq){
                        flag = false
                        break
                    }
                }
            }
            return flag
        }
        const handleClose = (done: () => void)=>{
            pageData.faqList = []
            prop.close()
        }
        const submit = () => {
            if(!vaild()){
                ElMessage.warning('请将列表全部填写完整')
            }else{
                if(prop.modelType == 5){
                    pageData.faqList.forEach((item) => {
                        item.libraries = item.libraries1.join(',')
                    })
                }
                state.btnLoading = true
                updateFaq({id: prop.id, data: pageData.faqList}).then(() => {
                    ElMessageSuccess();
                    prop.getList()
                    handleClose(() => {});
                }).finally(() => {
                    state.btnLoading = false
                })
            }
        }
        const getFaqList = () => {
            getFaq(prop.id).then((res) => {
                pageData.faqList = res.data
                pageData.faqList.forEach((item) => {
                    item.libraries1 = item.libraries.split(',')
                })
            })
        }
        const isKonw = computed(() => {
            if(prop.modelType == 5){
                return true
            }else{
                return false
            }
        })
        onMounted(() => {
            getFaqList()
            if(isKonw.value){
                store.dispatch('dict/getLawHelperDict', prop.id)
            }
        })
        return {
            store,
            submit,
            isKonw,
            pageData,
            handleClose,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.faq-title{
    width: 80px;
    margin-left: 10px;
}
</style>

