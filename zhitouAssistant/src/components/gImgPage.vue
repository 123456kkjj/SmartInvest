<template>
    <div style="background: #fff;padding:20px 10px;width: calc(100% - 20px);">
            <el-button type="primary" style="margin: 0 0 20px 10px;" @click="handleDelete" v-if="data.list.length>0">批量删除</el-button>
            <div class="imgTable" :style="'height:'+ height +'px'" id="imgTable">
                <div class="imgTableItem" v-for="(item, index) in data.list" :key="index" @click="indexed = index" id="index">
                    <div class="indexName">{{ index + 1 }}</div>
                    <el-checkbox v-model="item.checked" class="select-class"></el-checkbox>
                    <div class="bottomName" @click="photoViewer.view(index)">查看大图</div>
                    <img :src="item.thumbnailUrl" :data-original="item.previewUrl"/>
                </div>
            </div>
        <div style="width: 100%;justify-content: flex-end;" class="rowFlex">
            <el-pagination background @size-change="handleSizeChange" :current-page="data.current"
                :page-size="data.limit" :total="data.total" :page-sizes="[5,10, 20, 30, 50, 100, 200]"
                layout="total, sizes, prev, pager, next, jumper" @current-change="currentChange">
            </el-pagination>
        </div>
    </div>
</template>
<script lang="ts">
    import { defineComponent, onMounted,reactive, toRefs,nextTick, watch} from "vue"
    import Viewer from 'viewerjs';
    import 'viewerjs/dist/viewer.css'
    import {ElNotificationError} from "@/utils/index"
    export default defineComponent({
        name: "gImgPage",
        props: {
            imgData:{
                type:Object
            },
            getImgData:{
                type:Function
            },
            callbackDelete:{
                type:Function
            },
            concatArr:{
                type:Function
            },
        },
        setup(props, { emit }) {
            const state = reactive({
                height: undefined,
                data:props.imgData,
                photoViewer :undefined,
                indexed:0,
                ids:[]
            });
            watch(()=>state.data.list,(val)=>{
                if(val){
                    viewRawImg()
                }
            },{
                deep:true
            })
            const handleSizeChange = (val)=>{
                state.data.limit =val
                emit('update:imgData',state.data)
                emit('getImgData')
            }
            const currentChange = (val)=>{
                state.data.current =val
                handleUniqueArr()
                emit('update:imgData',state.data)
                emit('getImgData')
            }
            const viewRawImg = () => {
                nextTick(() => {
                    let box = document.querySelector('#imgTable');
                    state.photoViewer  = new Viewer(box as any, {
                        navbar: true,
                        title: true,
                        zIndex: 9999,
                        url:'data-original',
                        toolbar: {
                            zoomIn: 1,
                            zoomOut: 1,
                            oneToOne: 1,// 图片比例100%
                            reset: 1, // 重置图片大小
                            prev: 1, // 查看上一张图片
                            play: {
                                show: 1,
                                size: 'large',
                            },// 播放图片
                            next: 1, // 查看下一张图片
                            rotateLeft: 1, // 向左旋转图片
                            rotateRight: 1, // 向右旋转图片
                            flipHorizontal: 1, // 图片左右翻转
                            flipVertical: 1, // 图片上下翻转
                        },
                        show: function (val) {                           
                        },
                        view:function (val) {                         
                        },
                    });
                    state.photoViewer.update()
                })
            }
            //点击分页选中的数组合并
            const handleUniqueArr = () =>{
                const arr = []
                state.data.list.forEach((item,index)=>{
                    if(item.checked){
                        arr.push(item.id)
                    }
                })
                if(arr.length == 0){
                    ElNotificationError('请先选中图片')
                    return
                }
                state.ids =[...state.ids,...arr]
            }
            const handleDelete = ()=>{               
                handleUniqueArr()
                if(state.ids.length>0){
                    emit('callbackDelete',state.ids)
                }
            }
            onMounted(()=>{
                const pageBodyHeight = document.getElementsByClassName('page-body')[0].clientHeight
                state.height = pageBodyHeight-260
            })
            return {
                viewRawImg,
                handleDelete,
                handleUniqueArr,
                handleSizeChange,
                currentChange,
                ...toRefs(state)
            }

        }
    })
</script>
<style lang="scss"  scoped>
.imgTable{
    flex-wrap: wrap;
    align-items: flex-start;
    justify-content: flex-start;
    display: flex;
    flex-wrap: wrap;
    overflow-y: scroll;
}
.el-checkbox{
    height: 16px;
}
.imgTableItem{
    position: relative;
    width: 184px;
    height: 128px;
    margin: 0 8px 16px;
    img{
        width: 184px;
        height: 128px; 
    }
    .indexName{
        width: 22px;
        position: absolute;
        left: 0px;
        top: 0px;
        background: rgba(0, 0, 0, 0.5);
        text-align: center;
        color: #fff;
    }
    .select-class{
        width: 16px;
        position: absolute;
        right: 0px;
        top: 0px;
    }
    .bottomName{
        width: 100%;
        height: 30px;
        line-height: 30px;
        position: absolute;
        left: 0px;
        bottom: 0px;
        background: rgba(0, 0, 0, 0.5);
        text-align: center;
        color: #fff;
        cursor: pointer;

    }
}
</style>