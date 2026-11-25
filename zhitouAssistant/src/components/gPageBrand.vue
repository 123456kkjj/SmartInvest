<template>
    <div class="page-brand" :style="`background-image: url(${bg}); background-color: ${bgColor};`">
        <div class="tit">{{ title }}</div>
        <div class="desc">{{ desc }}</div>
    </div>
</template>

<script lang="ts">
import { defineComponent, computed, ref, watch,onBeforeMount, reactive, toRefs, onMounted } from "vue";
import { compile } from 'path-to-regexp'
import {useRoute,useRouter} from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'
export default defineComponent({
    name: "",
    components: {
    },
    props: {
        brandName: {
            type: String,
        },
        title: {
            type: String,
            default: '标题',
        },
        desc: {
            type: String,
            default: '介绍内容',
        },
        bgColor: {
            type: String
        }
    },
    setup(prop, { emit }) {
        const state = reactive({
            bg: prop.brandName ? require(`@/assets/img/page/brand/${prop.brandName}.png`) : '',
        })

        onMounted(() =>{
        })
        return {
            ...toRefs(state),
        }

    }
})
</script>


<style lang="scss" scoped>
.page-brand {
    width: 100%;
    min-height: 152px;
    padding: 42px 62px 10px;
    box-sizing: border-box;
    border-radius: 8px;
    border: 2px solid #FFF;
    background-color: #e4ecff;
    background-size: auto 100%;
    background-repeat: no-repeat;
    background-position: right;
}
.tit {
    height: 30px;
    font-weight: 500;
    font-size: 28px;
    color: #13296D;
    line-height: 30px;
}
.desc {
    margin-top: 18px;
    width: 60%;
    min-width: 400px;
    font-size: 15px;
    color: #686680;
    line-height: 24px;
    word-break: break-all;
}
</style>