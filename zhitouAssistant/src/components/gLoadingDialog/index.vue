<template>
    <el-dialog
        :model-value="visible"
        :title="title"
        width="600px"
        center
        :close-on-click-modal="false"
        :before-close="onClose"
    >
        <div class="progress-box" :class="[page.percentage.isShow && 'active']">
            <el-progress class="progress" :percentage="page.percentage.progress" :stroke-width="15" striped striped-flow :show-text="false" :duration="20" />
            <div class="">{{ tips }}</div>
        </div>
    </el-dialog>

</template>
<script lang="ts">
import { simulateProgress } from '@/utils'
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs } from 'vue'

export default defineComponent({
    props: {
        close: {
            type: Function,
        },
        title: {
            type: String,
        },
        tips: {
            type: String,
        },
        time: {
            type: Number,
        },
    },
    components: {
        
    },
    setup(prop, { emit }) {
        const state = reactive({
            visible: true,
            page: {
                percentage: {
                    progress: 0,
                    isShow: false,
                }
            }
        })

        const onClose = () => {
            state.visible = false
            prop.close(300)
        }
        const showProgress = () => {
            state.page.percentage.isShow = true
            simulateProgress(prop.time, (progress) => {
                if (state.page.percentage.isShow) {
                    state.page.percentage.progress = progress
                }
            })
        }
        const successProgress = () => {
            state.page.percentage.progress = 100

            setTimeout(() => {
                state.page.percentage.isShow = false
            }, 1000)
            
            setTimeout(() => {
                state.page.percentage.progress = 0
            }, 2000)
        }
        const hideProgress = () => {
            state.page.percentage.isShow = false

            setTimeout(() => {
                state.page.percentage.progress = 0
            }, 1000)
        }

        onMounted(() => {
            showProgress()
        })
        return {
            ...toRefs(state),
            onClose,
        }
    },
})
</script>
<style lang="scss" scoped>
.progress-box {
    // position: fixed;
    // top: 0;
    // left: 0;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-direction: column;
    width: 100%;
    height: 100%;
    // background: rgba(0, 0, 0, 0.5);
    line-height: 40px;
    // color: #FFF;
    opacity: 0;
    transition: all 0.3s ease-in-out;
    z-index: -1;

    &.active {
        opacity: 1;
        z-index: 10;
    }
}

.progress {
    width: 80%;
}
</style>
