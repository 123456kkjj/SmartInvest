
import { nextTick, onUnmounted } from 'vue'

export default function (eleId) {
    let element
    let autoScroll = true
    const duration = 400; // 滑动的时间（毫秒）
    let startTime = null;
    let startPosition = null
    let distance = 0
    let lastScrollTop = 0;

    function scroll() {
        nextTick(() => {
            if (!element) {
                element = document.getElementById(eleId)
                for (let i = 0; i < element.childNodes.length; i++) {
                    if (element.childNodes[i].contentEditable === 'true') {
                        element = element.childNodes[i]
                        break
                    }
                }
                if (!element) {
                    return
                }
                element.addEventListener('scroll', onScroll)
            }
            startTime = null;
            startPosition = element.scrollTop;
            distance = element.scrollHeight - startPosition;
            lastScrollTop = element.scrollTop
            requestAnimationFrame(animation)
        })
    }

    function animation(currentTime) {
        if (startTime === null) startTime = currentTime;
        const timeElapsed = currentTime - startTime;
        const progress = Math.min(timeElapsed / duration, 1); // 进度百分比
        const easing = progress < 0.5 ? 2 * progress * progress : -1 + (4 - 2 * progress) * progress; // 缓动函数
        element.scrollTop = startPosition + distance * easing;
        if (timeElapsed < duration && autoScroll) {
            requestAnimationFrame(animation);
        }
    }

    function onScroll() {
        const currentScrollTop = element.scrollTop;
        if (currentScrollTop < lastScrollTop) {
            // 向上
            autoScroll = false
        } else {
            // 向下
            if (!autoScroll) {
                const isAtBottom = Math.abs(element.scrollHeight - currentScrollTop - element.clientHeight) < 5;
                if (isAtBottom) {
                    autoScroll = true
                }
            }
        }
        lastScrollTop = currentScrollTop;
    }

    onUnmounted(() => {
        element?.removeEventListener('scroll', onScroll)
    })

    function reset() {
        autoScroll = true
    }

    return {
        reset,
        scroll,
    }
}