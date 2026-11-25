<template>
    <div class="search">
        <el-input
            v-model="input"
            class="w-50 m-2"
            placeholder="请输入项目名称"
            :suffix-icon="Search"
            @input="query"
        />
        <div class="content">
            <div v-for="(item,index) in list" :key="index" class="project-item" :style="selectVal == item.value?'color:#0068FB':''" @click="clickProject(item)" :title="item.label">{{item.label}}</div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, onMounted, reactive, toRefs,ref, watch} from 'vue'
import { Search } from '@element-plus/icons-vue'
export default defineComponent({
    props: {
        data: {
            type: Array as any,
        },
        callback: {
            type: Function,
        },
    },
    setup(props, {emit}) {
        const state = reactive({
            input: '', 
            selectVal:0,
            list:ref<any>([])
        })
        const clickProject = (item) => {
            state.selectVal = item.value
            emit('callback', item)            
        }
        const query = (data) => {
            state.list = []
            //去掉所有空格
            data = data.replace(/\s*/g,"")
            if(!data){
                state.list = props.data
            }else{
                props.data.forEach((item) => {
                    if(item.label.includes(data)){
                        state.list.push(item)
                    }
                })
            }
        }
        watch(() =>props.data,(val) =>{
            if(val && val.length>0){                
                state.list = JSON.parse(JSON.stringify(val))
                state.selectVal = val[0].value
                emit('callback', val[0]) 
            }
        })
        return {
            Search,
            query,
            clickProject,
            ...toRefs(state)
        }
    },
})
</script>
<style lang="scss" scoped>
.search{
    //position: relative;
    height: 100%;
    margin-right: 20px;
    padding-right: 20px;
    overflow: auto;
    .el-input{
        position: sticky;
        height: 30px;
        top: 0;
    }
    .content{
        
        .project-item{
            overflow:hidden;
            font-size: 16px;
            font-weight: 500;
            line-height: 19px;
            color: rgba(78,89,105,0.8);
            margin-top: 16px;
            cursor: pointer;
            white-space: nowrap;
            text-overflow: ellipsis;
        }
        .project-item:hover{
            color: #0068FB;
        }
    }
}
</style>
