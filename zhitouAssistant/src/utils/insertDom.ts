import {
    createVNode,
    render
} from 'vue'

let appContext

export function install(app) {
    appContext = app._context
}
export default function(props) {
    props.component().then(res => {
        delete props.component
        
        let container = document.createElement("div")
        props.close = () => {
            render(null, container);
            container = null
            console.log("container",container)
        }
        const vnode = createVNode(res.default, props)
        vnode.appContext = appContext
        render(vnode, container)

        const element = document.getElementById(props.eleId)
        element.appendChild(container.firstElementChild)
        // const parent = element.parentNode
        // if(parent.lastChild == element){
        //     parent.appendChild(container.firstElementChild)
        // }else{
        //     parent.insertBefore(container.firstElementChild, element.nextSibling)
        // }
        // delete props.eleId
    })

}