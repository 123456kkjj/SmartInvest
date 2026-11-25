<template>
    <div class="outline-bg columnFlex">
        <div class="rowFlexStart g-m-t-20 g-m-l-40">
            <template v-if="!isNoBrandEnv">
                <img class="logo" :src="getBrandLogoUrl" v-if="getBrandLogoUrl" />
                <span class="tit logo" v-else>{{ getBrandName }}</span>
            </template>
        </div>
        <div class="outline">
            <el-button class="back" :icon="Back" @click="back" plain circle  type="primary"/>
            <div class="outline-box-bg columnFlex">
                <img class="outline-bot" src="@/assets/img/aiDoc/outline-bot.png"/>
                <div class="outline-title">
                    请简要告诉我，您想要生成的<span class="blue-text">报告主题</span>及<span class="blue-text">摘要</span>
                </div>
                <div class="form">
                    <div class="form-item">*主题</div>
                    <el-input v-model="query.title" class="outline-input" placeholder="您可以在这里输入报告主题" @keyup.enter="outline"></el-input>
                    <div class="form-item" style="margin-top: 26px">摘要</div>
                    <el-input v-model="query.summary" class="outline-textarea" type="textarea" placeholder="您可以在这里输入报告摘要"></el-input>

                    <!-- <template v-if="isShowFileBtn">
                        <div class="form-item" style="margin-top: 24px">参考文档</div>
                        <el-upload v-model:file-list="fileList" :limit="3" :action="fileUrl">
                            <div class="outline-upload rowFlex"><img src="@/assets/img/aiDoc/outline-upload.png" />  上传参考文档，生成更精准</div>
                        </el-upload>
                    </template> -->
                </div>
                <el-button class="outline-button" :loading="loading" :disabled="loading" @click="outline">生成大纲</el-button>
            </div>

        </div>
    </div>    
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs } from 'vue'
import { getOutline } from './service/api'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back } from '@element-plus/icons-vue'
import { isNoBrandEnv, getBrandLogoUrl, getBrandName } from '@/utils/env'
import store from '@/store'
export default defineComponent({
    setup() {
        const router = useRouter()
        const state = reactive({
            fileList: [],
            loading: false,
            query: {
                modelId: undefined,
                summary: "",
                title: '', 
            }
        })
        const fileUrl = computed(() => {
            return process.env.VUE_APP_APIHOST + '/file/files'
        })
        const isShowFileBtn = computed(() => {
            return process.env.VUE_APP_MODE !== 'grcbank'
        })
        const outline = () => {
            if(!state.query.title){
                ElMessage.warning('请输入报告主题')
                return
            }
            if (state.loading) {
                ElMessage.warning('正在生成大纲')
                return
            }
            state.loading = true
            getOutline(state.query).then((res: any) => {
                console.log('res', res);
                localStorage.setItem('articleInfo', JSON.stringify({
                    title: state.query.title,
                    summary: state.query.summary,
                    article: res.data,
                }))
                router.push({path:'/mindmap'})
            }).finally(() => {
                state.loading = false
            })
        }
        const back = () => {
            router.push({path:'/modelindex'})
        }
        onMounted(() => {
            const chatQuery = JSON.parse(localStorage.getItem('chatQuery') || '{}')
            state.query.modelId = Number(chatQuery.modelData.id)
        })
        return {
            ...toRefs(state),
            outline,
            Back,
            back,
            fileUrl,
            isNoBrandEnv,
            isShowFileBtn,
            getBrandLogoUrl,
            getBrandName,
        }
    },
})
</script>
<style lang="scss" scoped>
.outline-bg{
    width: 100%;
    height: 100%;
    background: url("@/assets/img/aiDoc/bg.png") no-repeat;
    background-size: cover;
    background-position: center center;
    .outline{
        margin: auto;
        width: 1000px;
        height: 578px;
        backdrop-filter: blur(25px);
    }
    .outline-box-bg{
        background: url("@/assets/img/aiDoc/outline-box.png") no-repeat;
        background-size: cover;
        background-position: center center;
        width: 100%;
        height: 100%;
        position: relative;
        align-items: center;
        justify-content: flex-start;
    }
    .outline-bot{
        position: absolute;
        height: 109px;
        width: 109px;
        top: -54px;
    }
    .outline-title{
        margin-top: 79px;
        text-align: center;
        font-weight: 500;
        font-size: 24px;
        color: #4E5A6A;
        line-height: 24px;
    }
    .form{
        margin-top: 36px;
        width: 749px;
        .form-item{
            font-size: 20px;
            font-family: Source Han Sans, Source Han Sans;
            color: #36486B;
            line-height: 24px;
        }
    }
    .outline-button{
        cursor: pointer;
        position: absolute;
        bottom: 44px;
        width: 132px;
        height: 35px;
        color: #FFFFFF;
        font-size: 18px;
        align-items: center;
        line-height: 20px;
        background: #0168FB;
        border-radius: 4px 4px 4px 4px;
    }
    :deep(.el-input__wrapper){
        box-shadow: none;
    }
}
.outline-input{
    margin-top: 12px;
    height: 41px;
    :deep(.el-input__wrapper){
        border-radius: 6px 6px 6px 6px; 
        background: rgba(255,255,255,0.74);
    }
}
.outline-textarea{
    margin-top: 12px;
    :deep(.el-textarea__inner){
        height: 94px;
        border-radius: 6px 6px 6px 6px;
        background: rgba(255,255,255,0.74);
    }
    :deep(textarea){
        height: 100%;
        resize: none !important;
        box-shadow: 0 0 0 0px var(--el-input-hover-border-color) !important;
        padding-top: 19px;
        padding-left: 15px;
    }
    textarea:focus {
        outline: none;
    }
}
.outline-upload{
    margin-top: 14px;
    font-size: 18px;
    color: #0168FB;
    line-height: 24px;
    align-items: center;
    img{
        width: 18px;
        height: 17px;
        margin-right: 2px;
    }
}
.blue-text{
    color: #0168FB;
}
.logo {
    height: 30px;
}
.back {
    position: absolute;
    top: 16px;
    left: 16px;
    z-index: 1;
    font-size: 16px;
}
</style>
