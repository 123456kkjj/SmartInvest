<template>
    <div>
        <template v-for="(item, index) in data.slice(0, length)" :key="index">
            <el-button type="primary" v-if="item.permission" text :title="item.text" :loading="item.loading" @click="handleButton(index, row)" :disabled="!item.disable" v-has="item.permission">{{item.text}}</el-button>
            <el-button type="primary"  v-else text :title="item.text" :loading="item.loading" @click="handleButton(index, row)" :disabled="!item.disable">{{item.text}}</el-button>
        </template>
        <el-dropdown v-if="data.length>3" trigger="click">           
            <el-icon style="color: rgba(0, 0, 0, 0.4500);"><MoreFilled /></el-icon>
            <template #dropdown>
                <el-dropdown-menu>
                    <template v-for="(item, index) in data.slice(length)" :key="index+length">
                        <template v-if="item.permission">
                            <el-dropdown-item>
                                <el-button class="fullButton" type="primary" text :title="item.text" :loading="item.loading" @click="handleButton(index+length, row)" :disabled="!item.disable" v-has="item.permission">{{item.text}}</el-button>
                            </el-dropdown-item>
                        </template>
                        <template v-else>
                            <el-dropdown-item>
                                <el-button class="fullButton" type="primary" text :title="item.text" :loading="item.loading" @click="handleButton(index+length, row)" :disabled="!item.disable">{{item.text}}</el-button>
                            </el-dropdown-item>
                        </template>
                    </template> 
                </el-dropdown-menu>
            </template>
        </el-dropdown>
    </div>
</template>
<script lang="ts">
import { defineComponent, onBeforeMount, onMounted, reactive, toRefs, watch } from "vue"
import { MoreFilled } from '@element-plus/icons-vue'
export default defineComponent({
    props: {
        rawData: {
            type: Array,
            default: () => { return [] }
        },
        length: {
            type: Number,
            default: 3,
        },
        row: {
            type: Object,
            default: () => { return {} }
        },
        rowIndex: {
            type: Number,
            default: 0
        },
        data:{
            type: Array,
            default: () => { return [] }
        }
    },
    components: {
        MoreFilled,
    },
    setup(prop, { emit }) {
        watch(() => prop.row, (newVal) => {
            initDisable()
        })
        const state = reactive({
            data: JSON.parse(JSON.stringify(prop.rawData)),

        })
        const handleButton = (index, row) => {
            //index: 第几个按钮
            //rowIndex：表格中第几行
            //state.data[index].type：点击的按钮的类别
            emit('handleButton', state.data[index].type, index, prop.rowIndex, row)
        }
        const initDisable = () => {
            state.data.forEach((item, index) => {
                item['disable'] = eval(item['expression'])
            })
        }
        onBeforeMount(() => {
            initDisable()
        })
        return {
            handleButton,
            ...toRefs(state)
        }
    }
})
</script>
<style lang="scss" scoped>
.el-dropdown{
    vertical-align: middle;
    padding-left: 10px;
    padding-right: 10px;
}
.el-table__row td:last-child .cell{
    text-align: right;
}
.fullButton{
    width: 100%;
    padding: 20px 16px;
    line-height: 0;
}
::v-deep(.el-dropdown-menu__item){
    padding: 0 !important;
}
</style>