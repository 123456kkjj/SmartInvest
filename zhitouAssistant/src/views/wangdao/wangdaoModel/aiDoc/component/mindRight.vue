<template>
    <div class="map columnFlex">
        <div class="button-area rowFlex" v-if="editable">
                <div class="btn-left rowFlex">
                    <img src="@/assets/img/aiDoc/backdrop.png" alt="">
                    <img src="@/assets/img/aiDoc/forword.png">
                    <div class="slider-box rowFlex">
                        <el-icon @click="() => { scale = scale - 0.01; setScale(scale)}"><Minus /></el-icon>
                        <div class="slider">
                            <el-slider v-model="scale" size="small" :min="0" :max="3" :step="0.01" @input="setScale" :format-tooltip="(val) => { return `${(val*100).toFixed(0)}%`}"/>
                        </div>
                        <el-icon @click="() => { scale = scale + 0.01; setScale(scale)}"><Plus /></el-icon>
                        <span>
                            {{ `${(scale*100).toFixed(0)}%` }}
                        </span>
                    </div>
                </div>
                <div class="tips-box" v-if="editable && showTip">
                    <div class="tips rowFlex">
                        <img src="" alt="">
                        已为您生成结构大纲，可手动调整
                    </div>
                </div>
                <div class="btn-right rowFlex">
                    <!-- <el-icon><InfoFilled /></el-icon> -->
                    <!-- 选中节点且不是根节点才能创建同级节点 -->
                    <div class="common-button rowFlex">
                        <el-button :disabled="!activeNodes.length || !activeNodes[0].layerIndex" @click="insertNode">enter</el-button>添加同级节点
                    </div>
                    <div class="common-button rowFlex">
                        <el-button :disabled="!activeNodes.length" @click="insertChildNode">tab</el-button>添加子节点
                    </div>
                    <div class="common-button rowFlex">
                        <el-button :disabled="!activeNodes.length" @click="deleteNode">delete</el-button>删除节点
                    </div>
                    <el-button class="confirm g-m-l-12" type="primary" @click="confirm" v-if="showConfirm">确认</el-button>
                </div>
        </div>
        <div id="mindmap"></div>
    </div>
</template>
<!-- 
    使用MindMap
    不要使用 lang="ts"和defineComponent
-->
<script>
import { onMounted, reactive, toRefs, ref, nextTick } from 'vue'
import MindMap from "simple-mind-map"
import Drag from 'simple-mind-map/src/plugins/Drag.js'
import { InfoFilled } from '@element-plus/icons-vue'
import { completionId } from './service/editor'
export default({
    props: {
        data: {
            type: Object,
            default: () => {
                return {
                    "data": {
                        "text": "根节点"
                    },
                    "children": []
                }
            }
        },
        editable: {
            type: Boolean,
            default: true,
        },
        showTip: {
            type: Boolean,
            default: true,
        },
        showConfirm: {
            type: Boolean,
            default: false,
        }
    },
    setup(prop, {emit}) {
        const state = reactive({
            mindmap: null,
            activeNodes: [],
            scale: 1
        })
        // 记录前进回退
        const isStart = ref(true)
        const isEnd = ref(true)
        const enLarge = () => {
            state.mindmap.view.enlarge()
        }
        const enSmall = () => {
            state.mindmap.view.narrow()
        }
        // 插入兄弟节点
        const insertNode = () => {
            state.mindmap.execCommand('INSERT_NODE')
        }
        // 插入子节点
        const insertChildNode = () => {
            state.mindmap.execCommand('INSERT_CHILD_NODE')
        }
        // 回退
        const back = () => {
            state.mindmap.execCommand('BACK')
        }
        // 前进
        const forward = () => {
            state.mindmap.execCommand('FORWARD')
        }
        // 删除节点
        const deleteNode = () => {
            state.mindmap.execCommand('REMOVE_NODE')
        }
        // 获取节点数据
        const getMapData = () => {
            return state.mindmap.getData(true)
        }
        // 设置缩放比例
        const setScale = (val) => {
            state.mindmap.view.setScale(val)
        }
        const initMap = () => {
            MindMap.usePlugin(Drag)
            state.mindmap = new MindMap({
                readonly: !prop.editable,
                el: document.getElementById('mindmap'),
                data: JSON.parse(JSON.stringify(prop.data)),
                theme: 'classic4',
                mousewheelAction: 'zoom',
                enableFreeDrag: true,
                //fit: true,
                initRootNodePosition: ['5%', '50%'],
                customHandleMousewheel: (e) => {
                    console.log('e', e);
                    //向上滚动，放大
                    if(e.wheelDelta > 0){
                        state.scale += 0.10
                        //向下滚动，缩小
                    }else{
                        state.scale -= 0.10
                    }
                    state.scale = state.scale < 0 ? 0 : state.scale
                    state.scale = state.scale > 3 ? 3 : state.scale
                    setScale(state.scale)
                }
            })
            state.mindmap.setThemeConfig({
                paddingX: 26,
                paddingY: 8,
                backgroundColor: 'transparent',
                lineDasharray: '5, 5',
                lineColor: '#0168FB',
                root: {
                    color: "#FFFFFF",
                    fillColor: "#0168FB",
                    borderRadius: 6,
                    fontSize: 14,
                    borderColor: '#0168FB',
                },
                second: {
                    color: "#4E5A6A",
                    fillColor: "#FFFFFF",
                    borderRadius: 6,
                    borderColor: '#0168FB',
                    fontSize: 14,
                },
                node: {
                    color: "#4E5A6A",
                    fillColor: "#FFFFFF",
                    borderRadius: 6,
                    borderColor: '#0796BE',
                    fontSize: 14,
                }
            })
            state.mindmap.on('node_active', (node, activeNodeList) => {
                console.log(node, activeNodeList)
                state.activeNodes = activeNodeList
            })
            // 前进回退事件
            state.mindmap.on('back_forward', (index, len) => {
                isStart.value = index <= 0
                isEnd.value = index >= len - 1
            })
            /* state.mindmap.on('node_tree_render_end', () => {
                state.mindmap.view.fit()
                console.log('state.mindmap.view', state.mindmap.view);
                state.scale = state.mindmap.view.scale
            }) */
        }
        const confirm = () => {
            // 更新本地tree
            const articleInfo = JSON.parse(localStorage.getItem('articleInfo') || "{}")
            const mapData = getMapData().root
            const tree = completionId([mapData], 'updateLabel')
            
            articleInfo.article.response = tree
            localStorage.setItem('articleInfo', JSON.stringify(articleInfo))

            emit('confirm')
        }
        onMounted(() => {
            nextTick(() => {
                initMap()
            })
        })
        return {
            back,
            forward,
            enSmall,
            enLarge,
            setScale,
            InfoFilled,
            insertNode,
            deleteNode,
            getMapData,
            insertChildNode,
            confirm,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.map{
    width: 100%;
    height: 100%;
}
#mindmap{
    min-height: 1px;
    min-width: 1px;
    width: 100%;
    flex: 1;
    //height: calc(100% - 66px);
}
.map{
    position: relative;
    background: url('@/assets/img/aiDoc/mindmap-bg.png') no-repeat;
    background-size: cover;
    background-position: center;
    box-shadow: 0px 4px 29px 0px rgba(184,192,200,0.44);
    border-radius: 16px 16px 16px 16px;
}
.button-area{
    position: relative;
    margin-left: 20px;
    height: 66px;
    width: calc(100% - 41px);
    //position: absolute;
    //z-index: 3;
    //background-color: pink;
    border-bottom:  1px solid #D8D8D8;
    justify-content: space-between;
}
.slider-box{
    .el-icon{
        font-size: 13px;
        font-weight: bold;
        color: #4E5A6A;
        margin-right: 15px;
        cursor: pointer;
    }
    .slider{
        width: 112px;
        margin-right: 16px;
    }
    span{
        font-size: 15px;
        line-height: 14px;
    }
    :deep(.el-slider__runway){
        height: 3px;
    }
    :deep(.el-slider__bar){
        height: 3px;
    }
    :deep(.el-slider__button){
        width: 10px;
        height: 10px;
        vertical-align: baseline;
    }
}
.tips-box{
    top: 81px;
    position: absolute;
    width: 100%;
    background: #FFF;
    .tips{
        width: 600px;
        margin: auto;
        height: 32px;
        opacity: 1;
        font-size: 15px;
        line-height: 20px;
        color: #185FC5;
        justify-content: center;
        border-radius: 0px 0px 0px 0px;
        background: linear-gradient(90deg, rgba(1,104,251,0) 6%, rgba(1,104,251,0.12) 52%, rgba(1,104,251,0) 99%);
        img{
            width: 7px;
            height: 8px;
            margin-right: 5px;
        }
    }
}
.btn-left{
    img{
        width: 12px;
        height: 12px;
        margin-left: 11px;
    }
    img:last-of-type{
        margin-right: 22px;
    }
}
.btn-right{
    .common-button{
        margin-left: 28px;
        line-height: 20px;
        font-size: 15px;
        .el-button.is-disabled{
            color: #4E5A6A;
            line-height: 20px;
            font-size: 15px;
            background: #F5F5F5;
            border-radius: 4px 4px 4px 4px;
            border: 1px solid #D1D1D1; 
            opacity: 1;
            margin-right: 6px;
        }
        .el-button{
            color: #0168FB;
            line-height: 20px;
            font-size: 15px;
            background: rgba(1,104,251,0.08);
            border-radius: 4px 4px 4px 4px;
            border: 1px solid #0168FB;
            opacity: 1;
            margin-right: 6px;
        }
    }
    .common-button:last-of-type{
        margin-right: 12px;
    }
    .confirm {
        border-radius: 4px;
    }
}
</style>