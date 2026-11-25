<template>
    <div class="map columnFlex">
        <div class="header rowFlex" v-if="editable">
            <div class="btn-left rowFlex">
                <img src="@/assets/img/aiDoc/backdrop.png" alt="">
                <img src="@/assets/img/aiDoc/forword.png">
                <div class="slider-box rowFlex">
                    <el-icon @click="() => { scale = scale - 0.01; setScale(scale)}"><Minus /></el-icon>
                    <div class="slider">
                        <el-slider v-model="scale" size="small" :min="0.7" :max="1" :step="0.01" @input="setScale" :format-tooltip="(val) => { return `${(val*100).toFixed(0)}%`}"/>
                    </div>
                    <el-icon @click="() => { scale = scale + 0.01; setScale(scale)}"><Plus /></el-icon>
                    <span>
                        {{ `${(scale*100).toFixed(0)}%` }}
                    </span>
                </div>
                <el-button class="g-m-l-12" type="primary" plain @click="beautifyLayout">一键优化排版</el-button>
            </div>
            <!-- <div class="tips-box" v-if="editable && showTip">
                <div class="tips rowFlex">
                    <img src="" alt="">
                    已为您生成结构大纲，可手动调整
                </div>
            </div> -->
            <div class="btn-right rowFlex">
                 <div class="rowFlex">
                    <el-button plain @click="regenerateOutline">重新生成</el-button>
                </div>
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

        <div class="g-flex w-full g-flex-1 overflow-hidden">
            <!-- 摘要信息 -->
            <info :data="abstractInfo" v-if="showAbstract"></info>
            <!-- 大纲 -->
            <div id="mindmap"></div>
        </div>
    </div>
</template>
<!-- 
    使用MindMap
    不要使用 lang="ts"和defineComponent
-->
<script>
import { onMounted, reactive, toRefs, ref, nextTick,watch } from 'vue'
import MindMap from "simple-mind-map"
import Drag from 'simple-mind-map/src/plugins/Drag.js'
import { InfoFilled } from '@element-plus/icons-vue'
import { completionId } from '@/views/aiDoc/docEditor/service/editor.js'
import info from './info.vue'
import { deepCopy } from '@/utils'

export default({
    name:'outline',
    props: {
        // 是否显示摘要信息
        showAbstract: {
            type: Boolean,
            default: false,
        },
        // 摘要信息
        abstractInfo: {
            type: Object,
            default: () => {
                return {
                    title: '',
                    summary: '',
                }
            }
        },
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
    components: {
        info,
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
        //添加节点更新编号
        const  generateNumber = (nodeData) => {
            // 提取编号（匹配类似3.1.1的数字组合）
            let newData = ''
            const numberMatch = nodeData.match(/(\d+(?:\.\d+)*)/);
            if (numberMatch) {
                const numberParts = numberMatch[1].split('.').map(Number);
                // 最后一段数字加1
                numberParts[numberParts.length - 1] += 1;
                const newNumber = numberParts.join('.');
                // 生成新数据（保留原标题部分）
                newData = nodeData.replace(numberMatch[1], newNumber);
                // console.log('新编号数据：', newData); // 输出3.1.2 需求分析与理解
            }else{
                newData = '节点标题'
            }
            return newData
        }
        // 更新同级节点所有的编号
        const updateSiblingNumbers = (siblings, insertIndex) => {
            // 遍历插入位置之后的所有节点
            for (let i = insertIndex + 1; i < siblings.length; i++) {
                const node = siblings[i];
                // 提取原编号（如从'3.1.2 需求'中提取'3.1.2'）
                const [originalNumber] = node.nodeData.data.text.match(/(\d+(?:\.\d+)*)/) || [''];
                if (!originalNumber) continue;
                // 拆分编号为数组（如['3','1','2']）
                const numberParts = originalNumber.split('.').map(Number);
                // 最后一段数字+1（如2→3）
                numberParts[numberParts.length - 1] += 1;
                const newNumber = numberParts.join('.');
                // console.log('newNumber',newNumber);
                const newText = node.nodeData.data.text.replace(originalNumber, newNumber);
                // 使用execCommand更新节点文本
                state.mindmap.execCommand('SET_NODE_TEXT', node, newText);
            }
           
        }
        // 插入兄弟节点
        const insertNode = () => {
            // state.mindmap.execCommand('INSERT_NODE')
            // return;
            if (!state.activeNodes.length) return;
            const activeNode = state.activeNodes[0];
            const nodeText = state.activeNodes[0].nodeData.data.text;
            console.log('----',activeNode);
            const newNumber = generateNumber(nodeText)
            // console.log('newNumber',newNumber,typeof(newNumber));
            // 获取父节点和当前节点在兄弟中的索引
            const parent = activeNode.parent || state.mindmap.renderer.root; // 根节点处理
            const siblings = parent.children;
            const currentIndex = siblings.findIndex(node => node.uid === activeNode.uid);
            // args:是否插入到当前节点后，当前节点，新节点数据
            state.mindmap.execCommand('INSERT_NODE', true, siblings[currentIndex], {
                text: newNumber
            });
            // 重新获取最新的兄弟列表（包含新插入的节点）
            const newSiblings = parent.children;
            updateSiblingNumbers(newSiblings, currentIndex);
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
        watch(() => prop.data, (newData) => {
            if (state.mindmap) {
                // 更新思维导图数据
                state.mindmap.setData(JSON.parse(JSON.stringify(newData)))
                // 重新适配视图
                // state.mindmap.view.fit()
            }
        }, { deep: true })
        const initMap = (treeData) => {
            if (state.mindmap) {
                state.mindmap.destroy(); // ✅ 销毁旧实例
                state.mindmap = null;
            }
            MindMap.usePlugin(Drag)
            state.mindmap = new MindMap({
                readonly: !prop.editable,
                el: document.getElementById('mindmap'),
                data: treeData,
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
                // console.log(node, activeNodeList)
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
        //重新生成大纲
        const regenerateOutline = ()=>{
            emit('regenerateOutline')
        }
        // 获取所有节点
        const getAllNodes = () => {
            const result = []
            const walk = (node) => {
                result.push(node)
                if (node.children && node.children.length > 0) {
                    node.children.forEach(walk)
                }
            }
            if (state.mindmap?.renderer?.root) {
                walk(state.mindmap.renderer.root)
            }
            return result
        }
        // 将节点位置写入 data.customTop/customLeft
        const assignNodePositionToData = () => {
            getAllNodes().forEach(node => {
                node.setData({
                    customTop: node.top,
                    customLeft: node.left
                })
            })
        }
        // 节点重新排序
        const resetNodeSort = (node) => {
            if (node.children && node.children.length > 0) {
                node.children.forEach(resetNodeSort)
                node.children.sort((a, b) => {
                    const topA = a.data?.customTop ?? Infinity
                    const topB = b.data?.customTop ?? Infinity
                    return topA - topB
                })
            }
            return node
        }
        // 删除节点位置信息
        const removeNodeLocation = (node) => {
            delete node.data?.uid
            delete node.data?.isActive
            delete node.data?.customLeft
            delete node.data?.customTop

            if (node.children && node.children.length > 0) {
                node.children.forEach(removeNodeLocation)
            }
            return node
        }
        // 获取数据
        const getTreeData = () => {
            const mapData = getMapData().root
            const tree = completionId([mapData], 'updateLabel')

            return tree
        }
        const beautifyLayout = () => {
            // 步骤 1：将节点位置写入 data.customTop/customLeft（为步骤3做准备）
            assignNodePositionToData()
            // 步骤 2：获取树形数据
            const tree = getTreeData()
            const newData = deepCopy(tree[0])
            // 步骤 3：重置节点排序
            resetNodeSort(newData)
            // 步骤 4：删除节点位置，以重新计算位置
            removeNodeLocation(newData)
            // 步骤 5：重新初始化 MindMap
            initMap(newData)
        }
        onMounted(() => {
            nextTick(() => {
                const data = JSON.parse(JSON.stringify(prop.data))
                console.log(data)
                initMap(data)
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
            regenerateOutline,
            generateNumber,
            updateSiblingNumbers,
            ...toRefs(state),
            beautifyLayout,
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
    height: 100%;
    flex: 1;
}
.map{
    position: relative;
    background: #F6F7FC;
}
.header{
    position: relative;
    height: 66px;
    width: 100%;
    padding: 0 60px 0 40px;
    box-sizing: border-box;
    justify-content: space-between;
    background: #F6F7FC;
    box-shadow: 0 16px 30px 0 rgba(0, 0, 0, 0.04);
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