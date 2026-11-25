<template>
    <div class="digital-box animate__animated animate__fadeInRight">
        <div class="auto-play-box g-flex">
            <span class="g-m-r-6">自动播报</span>
            <el-switch class="toggle-auto-play" type="primary" :active-value="true" :inactive-value="false" v-model="isAutoPlay"></el-switch>
        </div>
        <div class="w-full g-relative">
            <video class="video digital animate__animated" src="@/assets/video/standing.webm" muted autoplay loop :class="digitalMode === 'standing' ? 'animate__fadeIn' : 'animate__fadeOut'" />
            <video class="video digital animate__animated" src="@/assets/video/talking.webm" muted autoplay loop :class="digitalMode === 'talking' ? 'animate__fadeIn' : 'animate__fadeOut'" />
            <img class="base" :style="baseStyle" src="@/assets/img/wangdaomodel/digital_base.png" alt="">
        </div>
    </div>
</template>

<script>
import { toRefs, reactive, watch, ref, onMounted, nextTick, computed, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'

export default {
    props: {
        mode: {
            type: String,
            default: 'standing', // standing, talking
        },
        isShowDigital: {
            type: Boolean,
            default: true
        },
        autoPlay: {
            type: Boolean,
        },
    },
    components: {},
    setup(prop, { emit }) {
        const router = useRouter()
        const route = useRoute()
        const state = reactive({
            digitalMode: prop.mode,
            isAutoPlay: prop.autoPlay,
            baseHeight: 800, // 参考高度
            baseStyle: '',
        })

        watch(() => prop.mode, () => {
            state.digitalMode = prop.mode
            nextTick(() => {
                playVideo()
            })
        })
        watch(() => state.isAutoPlay, () => {
            emit('update:autoPlay', state.isAutoPlay)
        })
        const getVideoDom = () => {
            const videos = Array.from(document.getElementsByClassName('digital'))
            const videoRef = videos.filter(dom => dom.className.includes('animate__fadeIn'))?.[0]
            return videoRef
        }
        const playVideo = () => {
            const videoRef = getVideoDom()

            if(videoRef){
                // 初始化第一帧
                if (state.digitalMode === 'talking') {
                    videoRef.currentTime = 3
                }
                else if (state.digitalMode ==='standing') {
                    videoRef.currentTime = 0
                }

                // 播放
                videoRef?.play()
                listenEnd()
            }
        }
        // 循环摆动身体
        const circlePlay = () => {
            const videoRef = getVideoDom()

            if (!videoRef) {
                return
            }
            if (state.digitalMode === 'standing') {
                if(videoRef.currentTime > 2){
                    videoRef.currentTime = 0
                }
            }
            else if (state.digitalMode === 'talking') {
                if(videoRef.currentTime > 6){
                    videoRef.currentTime = 3
                }
            }
        }
        // 监听动作结束
        const listenEnd = () => {
            const videoRef = getVideoDom()

            videoRef.addEventListener('timeupdate', () => {
                circlePlay()
            })
        }
        const initBaseSize = () => {
            let s = ''
            if (window.innerHeight > state.baseHeight) {
                s = `transform: translateX(-50%) scale(1);`
            }
            else {
                const scaleFactor = window.innerHeight / state.baseHeight;
                s = `transform: translateX(-50%) scale(${scaleFactor});`;
            }
            state.baseStyle = s
        }
        const resizeBase = () => {
            initBaseSize()
            window.addEventListener('resize', initBaseSize)
        }
        onMounted(() => {
            playVideo()
            resizeBase()
        })
        onBeforeUnmount(() => {
            window.removeEventListener('resize', initBaseSize);
        })

        return {
            ...toRefs(state),
        }
    },
}
</script>

<style lang="scss" scoped>
.digital-box {
    width: 340px;
    height: calc(100vh - 48px);
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    align-items: flex-end;
    // animation-duration: 1000ms !important;
}
.video {
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 400px;
    height: 800px;
    z-index: 1;
    margin-bottom: 30px;
    @media (max-height: 800px) {
        height: calc(100vh - 84px);
        margin-bottom: 70px;
    }
}
.base {
    position: absolute;
    bottom: 0;
    left: 50%;
    z-index: 1;
    max-height: 150px;
    object-fit: cover;
    z-index: 0;
}
.toggle-auto-play {
    pointer-events:painted;
}
.auto-play-box {
    margin-top: 16px;
    font-size: 15px;
    color: #384D6B;
}
</style>
