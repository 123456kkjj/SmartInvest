<template>
        <el-radio-group v-if="type==='radio'" v-model="value2" :disabled="disabled" @change="handleChange">
            <el-radio v-for="(item,index) in dictList" :label="item.value" :key="index">{{item.label}}</el-radio>
        </el-radio-group>
        <el-checkbox-group v-else-if="type==='checkbox'" v-model="value2" :disabled="disabled" @change="handleChange">
            <el-checkbox v-for="(item,index) in dictList" :label="item.value" :key="index">{{item.label}}</el-checkbox>
        </el-checkbox-group>
        <el-select v-else v-model="value2" :filterable="filterable" :multiple="multiple" :clearable="clearable" :placeholder="placeholder" 
            :disabled="disabled" @change="handleChange">
            <el-option v-for="(item,index) in dictList" :key="index" :label="item.label" :value="item.value"></el-option>
        </el-select>
</template>
<script lang="ts">
import {
  defineComponent,onMounted,watch,ref
} from "vue"
import store from '@/store'
export default defineComponent({
    props: {
        value: [String, Number, Array],
        dict: String,
        type: {
            type: String,
            default: 'select',
        },
        valueType: String,
        disabled: {
            type: Boolean,
            default: false,
        },
        clearable: {
            type: Boolean,
            default: true,
        },
        filterable: {
            type: Boolean,
            default: true,
        },
        placeholder: {
            type: String,
            default: '请选择'
        },
        multiple:{
            type: Boolean,
            default: false,
        }
    },
    setup(prop,{emit}){
        const value2 = ref<any>('')
        const dictList = ref<any>([])
        const handleChange = (val?:any)=>{
            emit('change', val)
        }
        const getValue =() => {
            // Number('')为0，isNaN(null)为false
            if(prop.valueType != 'string'){
                value2.value = prop.value != '' && prop.value != null ? Number(prop.value) : prop.value
            }else{
                value2.value = prop.value
            }
        }
        const setDictList = () => {
            // 字典值和value如果非isNaN，强制转换为数字
            store.dispatch('dict/getDict', [prop.dict]).then(res => {               
                dictList.value = []
                res[0].map(item => {
                    if (!isNaN(item.value)){
                        item.value = Number(item.value)
                        dictList.value.push(item)
                    }else{
                        dictList.value.push(item)
                    } 
                })
            })
            if (prop.value !== undefined) {
                getValue()
            }
        }
        watch(()=>prop.value,
            (val)=>{
                getValue()
            }
        )
        watch(()=>value2.value,
            (val)=>{
                emit('update:value', val)
            }
        )
        onMounted(() => {
            setTimeout(() =>{
                setDictList()
            },300)
        })
        return {
            handleChange,
            value2,
            dictList
        }
    }
    
})
</script>