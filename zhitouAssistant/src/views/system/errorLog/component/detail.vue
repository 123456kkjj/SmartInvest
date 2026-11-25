<template>
    <el-dialog :model-value="visible" title="日志信息"
     :before-close="handleClose" :draggable="true" :close-on-click-modal="false" 
     width="1000px">
        <div class="title">基本信息</div>
        <div class="base-info">
            <template v-for="(item, index) in pageData.tableData.TableHead" :key="index">
                <div class="box" v-if="!item.skip">
                    <div class="info">{{ item.label }}:&nbsp;{{ data[item.prop] }}</div>
                </div>
            </template>
        </div>
        <div class="apply-info">
            <div class="info">
                请求URL:&nbsp;{{ data.requestUri }}
            </div>
            <div class="info">
                请求参数 | 错误信息:&nbsp;<br />
                <pre>
                    <template v-for="(item, index) in errinfo" :key="index">
                        {{index}}: {{item}}
                    </template>
                </pre>
            </div>
        </div>
        <div class="btn-area rowFlex">
            <el-button @click="handleClose">关闭</el-button>
        </div>
    </el-dialog>
</template>
<script lang="ts">
import pageData from "../service/pageService"
import { defineComponent, onMounted, reactive, toRefs } from "vue"
    export default defineComponent({
        name: "user",
        props: {
            close:{
                type:Function
            },
            data: {
                type: Object
            }
        },
        setup(prop, { emit }) {
            const state = reactive({
                visible:true,
                errinfo: JSON.parse(prop.data.requestParams) || {}
            })
            const handleClose = ()=>{
                prop.close()
            }
            return {
                pageData,
                handleClose,
                ...toRefs(state)
            }

        }
    })
</script>
<style lang="scss" scoped >
:deep(.el-textarea__inner){
    height: 100px;
}
.btn-area{
    width: 100%;
    margin-top: 10px;
    justify-content: center;
}
.dangerBtn{
    background-color: #f56c6c;
    color: white;
}
.title{
    font-size: 16px;
    color: black;
    margin-top: 20px;
}
.title:first-child{
    margin-top: 0;
}
.red{
    color: red;
}
.info{
    margin-bottom: 10px;
}
.base-info{
    display: flex;
    flex-flow: row wrap;
}
.box{
    flex: 33.3%;
    flex-flow: row wrap;
}
.black{
    color: black;
    margin-bottom: 10px;
}
</style>