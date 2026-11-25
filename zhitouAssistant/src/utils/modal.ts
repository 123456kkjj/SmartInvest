import { createVNode, render } from 'vue'

let appContext
const modalContainers = new Set() // 用于管理所有动态创建的容器

// 初始化上下文（必须在 Vue 应用初始化时调用）
export function install(app) {
    appContext = app._context
}

// modal 函数
export default function modal(props) {
    const container = document.createElement('div') // 创建容器
    modalContainers.add(container) // 将容器添加到全局注册表

    // 定义关闭函数，支持 timeout 参数
    const close = (timeout = 0) => {
        if (timeout > 0) {
            setTimeout(() => {
                destroy()
            }, timeout)
        } else {
            destroy()
        }
    }

    // 销毁逻辑
    const destroy = () => {
        render(null, container) // 销毁虚拟 DOM
        if (container.parentNode) {
            document.body.removeChild(container) // 从 DOM 中移除容器
        }
        modalContainers.delete(container) // 从全局注册表移除容器
    }

    // 加载传入的组件
    props.component().then((component) => {
        const vnode = createVNode(component.default, {
            ...props, // 传入其他属性
            close,    // 传入关闭函数
        })

        vnode.appContext = appContext // 绑定 Vue 应用上下文
        render(vnode, container) // 渲染组件到容器
        document.body.appendChild(container) // 将容器添加到 body 中
    })
}

// 全局销毁所有 modal
export function destroyAllModals() {
    modalContainers.forEach((container: any) => {
        render(null, container) // 销毁虚拟 DOM
        if (container.parentNode) {
            document.body.removeChild(container) // 从 DOM 中移除容器
        }
        modalContainers.delete(container) // 从注册表移除
    })
}