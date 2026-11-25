/*
 * @Author: baitianxin 495017135@qq.com
 * @Date: 2025-07-07 15:49:26
 * @LastEditors: baitianxin 495017135@qq.com
 * @LastEditTime: 2025-08-05 16:41:10
 * @FilePath: \zhitouAssistant\src\utils\smartScroll.ts
 * @Description: 这是默认设置,请设置`customMade`, 打开koroFileHeader查看配置 进行设置: https://github.com/OBKoro1/koro1FileHeader/wiki/%E9%85%8D%E7%BD%AE
 */
type SmartScrollOptions = {
    container: HTMLElement
}

export function createSmartScroll({ container }: SmartScrollOptions) {
    let isUserAtBottom = true
    let isProgrammaticScroll = false

    // 是否接近底部阈值，单位 px
    const bottomThreshold = 30

    function getIsUserAtBottom() {
        return isUserAtBottom
    }
    
    function setIsUserAtBottom(val: boolean) {
        isUserAtBottom = val
    }

    function checkIfUserAtBottom() {
        if (isProgrammaticScroll) {
            isProgrammaticScroll = false
            return true
        }
        const { scrollTop, scrollHeight, clientHeight } = container
        const distanceToBottom = scrollHeight - (scrollTop + clientHeight)
        isUserAtBottom = distanceToBottom <= bottomThreshold
        return isUserAtBottom
    }

    function onScroll(e: Event) {
        checkIfUserAtBottom()
    }

    function scrollToBottom() {
        if (isUserAtBottom) {
            isProgrammaticScroll = true
            container.scrollTop = container.scrollHeight
        }
    }

    function forceScrollToBottom() {
        isUserAtBottom = true
        isProgrammaticScroll = true
        container.scrollTop = container.scrollHeight
    }

    // 初始化监听
    container.addEventListener('scroll', onScroll)

    // 返回方法
    return {
        scrollToBottom,
        forceScrollToBottom,
        setIsUserAtBottom,
        getIsUserAtBottom,
        destroy() {
            container.removeEventListener('scroll', onScroll)
        },
    }
}