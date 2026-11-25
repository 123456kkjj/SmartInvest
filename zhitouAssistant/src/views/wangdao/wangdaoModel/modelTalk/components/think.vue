<template>
    <el-collapse v-model="activeName" class="ds-collapse">
        <el-collapse-item :title="label" name="open" >
            <template #title>
                <img class="ds-icon" :class=" thinkStatus == 'thinking'&&'spin-element'" src="@/assets/img/wangdaomodel/deepseek-icon.png" />
                <div class="ds-title">{{ label }} <span v-if="thinkTime">({{ thinkTime }}s)</span> </div>
            </template>
            <g-md-render :data="message" class="think-info"></g-md-render>
        </el-collapse-item>
    </el-collapse>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, toRefs, watch } from 'vue'
export default defineComponent({
    props: {
        thinkStatus: {
            type: String
        },
        thinkTime: {
            type: Number,
        },
        message: {
            type: String
        },
        isWaitingAnswer: {
            type: Boolean,
        }
    },
    components: { },
    setup(prop) {
        const state = reactive({
            active: false,
            activeName: 'open'
        })
        const toggle = () => {
            state.active = !state.active
        }
        watch(() => prop.thinkStatus, () => {
            console.log('thinkStatus', prop.thinkStatus)
            endStatusCollapse()
        })
        const label = computed(() => {
            if(prop.thinkStatus == 'thinking'){
                return "深度思考中..."
            }else if(prop.thinkStatus == 'thinked'){
                return "深度思考完成"
            }else{
                return ""
            }
        })

        // 结束思考时，自动折叠
        const endStatusCollapse = () => {
            const isEnd = prop.thinkStatus == 'thinked'
            console.log('isEnd', isEnd)
            if (isEnd) {
                nextTick(() => {
                    state.activeName = ''
                    console.log('关闭')
                })
            }
        }

        onMounted(() => {
            // 暂不更新，客户那边的thinkStatus状态不正确，一开始就是thinked了
            // 在回答中时，才判断是否需要自动收起思考
            // if (prop.isWaitingAnswer) {
            //     endStatusCollapse()
            // }
        })
        return {
            label,
            toggle,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.ds-icon{
    height: 16px;
    display: block;
}
.ds-title{
    margin: 0 8px;
}
:deep(.el-collapse-item__wrap){
    margin-top: 10px;
    margin-bottom: 10px;
    border: none;
}
:deep(.el-collapse-item__content){
    background: #F3F6F9;
    padding: 0;
    white-space: normal;
    margin-bottom: 0;
}
.think-info{
    padding: 12px 16px;
}
:deep(.el-collapse-item__header){
    border: none;
    width: fit-content;
    padding-left: 16px;
    height: 42px;
    margin-bottom: 10px;
    border-radius: 8px;
    background: #EAF2FF;
}
@keyframes spin {  
  from {  
    transform: rotate(0deg);  
  }  
  to {  
    transform: rotate(360deg);  
  }  
}  
  
.spin-element {  
  animation: spin 2s linear infinite;  
}
</style>
