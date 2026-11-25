<template>
    <page>
        <list>
            <div class="main-content">
                <div class="watermark">
                    <el-form :model="pageData.formData" :rules="pageData.rules" ref="formRef" label-width="auto">
                    <div class="watermark-header">
                        <el-form-item label="水印开启" prop="type">
                            <el-radio-group v-model="pageData.chooseType" class="ml-4">
                                <el-radio :label="0" size="small">不使用水印</el-radio>
                                <el-radio :label="2" size="small">文字水印</el-radio>
                                <el-radio :label="1" size="small">系统默认</el-radio>
                            </el-radio-group>
                        </el-form-item>
                    </div>
                    <div class="water-conntent" v-if="pageData.chooseType != 0"> 
                        <el-form-item placeholder="请输入" label="文字内容" prop="text">
                            <el-input v-model="pageData.formData.text" placeholder="请输入" :disabled="pageData.chooseType == 1"></el-input>
                        </el-form-item>
                        <el-form-item label="字号" prop="fontSize">
                            <el-input-number v-model="pageData.formData.fontSize" placeholder="请输入" controls-position="right" />
                        </el-form-item>
                        <el-form-item label="颜色" prop="color">
                            <el-color-picker v-model="pageData.formData.color"></el-color-picker>
                        </el-form-item>
                        <el-form-item label="透明度" prop="opacity">
                            <el-input-number v-model="pageData.formData.opacity" placeholder="请输入" :step="0.01" controls-position="right" />
                        </el-form-item>
                        <el-form-item>
                            <el-button type="primary" @click="submit">提交</el-button>
                        </el-form-item>
                    </div>
                    </el-form>
                </div>
            </div>
        </list>
    </page>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useStore } from "vuex";
import pageData from './service/pageService';
import { setWatermark, getWatermark } from './service/api'
import { StateType as UserStateType, CurrentUser } from "@/store/modules/user";
import { ElMessage } from 'element-plus'
export default defineComponent({
    setup() {
        const store = useStore<{user: UserStateType}>();
        watch(() => pageData.chooseType, (newVal) => {
            if(newVal == 1){
                resetConf()
            }else if(newVal == 2){
                getConf()
            }else if(newVal == 0){
                submit()
            }
        })
        const state = reactive({
        })
        const formRef = ref()
        const submit = () => {
            pageData.formData.type = pageData.chooseType
            formRef.value.validate((res) => {
                if(res){
                    setWatermark(pageData.formData).then((res) => {          
                        store.commit('user/saveWatermark', pageData.formData)
                        ElMessage.success('提交成功');
                    })
                }else{
                    ElMessage.error('提交失败');
                }
            })
        }
        const getConf = () => {
            getWatermark().then((res) => {
                pageData.formData = res.data
            })
        }
        const resetConf = () => {
            const workNum = store.getters?.currentUser?.workNum
            let name = store.getters?.currentUser?.nickName
            if (workNum) {
                name += '-' + store.getters?.currentUser?.workNum
            }

            pageData.formData.text = name
        }
        onMounted(() => {
            getConf()
            store.dispatch('user/getUserInfo')
        })
        return {
            submit,
            formRef,
            getConf,
            resetConf,
            pageData,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.main-content{
    box-sizing:border-box;
    padding: 50px;
    height: 93%;
    width: 100%;
    background: rgba(241,245,251,0.8);
    border-radius: 12px 12px 12px 12px;
    border: 1px solid #FFFFFF;
    .watermark{
        margin: auto;
        width: 800px;
        height: 400px;
    }
}
.main-content {
    background: linear-gradient(180deg, rgba(255, 255, 255, .98), rgba(250, 255, 253, .94));
    border: 1px solid #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 24px 44px -40px rgba(7, 86, 66, .45);
}
</style>
