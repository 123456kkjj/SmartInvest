<template>
    <div class="mask">
        <div class="summary-outline">
            <div class="summary-header rowFlex">
                <div class="left-content rowFlex">
                    <img src="@/assets/img/aiDoc/summary-icon.png" alt="">
                    总结大纲
                </div>
                <el-icon @click="handleClose"><Close /></el-icon>
            </div>
            <mindRight :data="data" :showTip="false" showConfirm @confirm="handleClose"></mindRight>

        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, onBeforeMount, reactive, toRefs } from 'vue'
import mindRight from './mindRight.vue'
export default defineComponent({
    props: {
        closeCallback: {
            type: Function,
            default: () => {}
        },
        visible: {
            type: Boolean
        }
    },
    components: {
        mindRight
    },
    setup(prop, {emit}) {
        const state = reactive({
            visible:true,
            data: {}
        })
        const handleClose = () => {
            emit('update:visible', false)
            prop.closeCallback()
        }
        onBeforeMount(() => {
            const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
            state.data = articleInfo.article.response[0]
        })
        return {
            handleClose,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.mask{
    top: 0;
    z-index: 2;
    position: fixed;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
}
.summary-header{
    height: 78px;
    align-items: flex-start;
    justify-content: space-between;
    .el-icon{
        margin-top: 20px;
        font-size: 20px;
        margin-right: 20px;
        cursor: pointer;
    }
}
.left-content{
    font-size: 16px;
    font-weight: 500;
    color: #3D3D3D;
    line-height: 16px;
    margin-top: 40px;
    img{
        height: 22px;
        width: 22px;
        margin-left: 36px;
        margin-right: 4px;
    }
}
.summary-outline{
    position: relative;
    margin: auto;
    top: 50%;
    transform: translateY(-50%);
    width: 1156px;
    // height: 610px;
    height: 910px;
    background: #FFFFFF;
    border-radius: 16px 16px 16px 16px;
}
.map{
    box-shadow: none;
}
</style>
