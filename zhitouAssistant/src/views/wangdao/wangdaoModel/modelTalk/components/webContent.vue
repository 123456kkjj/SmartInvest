<template>
    <div class="box">
        <div class="header-box">
            <span class="tit">网页搜索</span>
            <img class="header-img" src="@/assets/img/wangdaomodel/web_content_header.png" alt="">
            <el-icon class="icon-14 del-icon" @click="$emit('toggleWebContent')"><CircleCloseFilled /></el-icon>
        </div>
        <div class="content">
            <div class="summary">共<span class="col-primary g-m-l-2 g-m-r-2">{{ data?.length || 0 }}</span>条</div>
            <ul class="list">

                <template v-for="(item, index) in data" :key="item">
                    <li class="list-item" @click="toPage(item.url)">
                        <div class="link-title">{{ index + 1}}.{{ item.name }}</div>
                        <div class="link-desc">{{ item.summary }}</div>
                        <!-- <div class="link-bottom rowFlexBetween">
                            <div>微信公众号</div>
                            <div>2025年4月4日</div>
                        </div> -->
                    </li>
                    <el-divider class="g-m-t-0 g-m-b-0" v-if="Number(index) !== (data.length - 1)" />
                </template>
            </ul>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs } from 'vue'
import { toPage } from '@/utils/index'

export default defineComponent({
    props: {
        data: {
            type: Object,
            default: () => {}
        },
    },
    components: {

    },
    setup(prop) {
        const state = reactive({
        })
       
        onMounted(() => {
        })
        
        return {
            ...toRefs(state),
            toPage,
        }
    },
})
</script>
<style lang="scss" scoped>
.box {
    display: flex;
    width: 280px;
    flex-direction: column;
    height: calc(100vh - 28px - 88px);
}
.header-box {
    position: absolute;
    width: 100%;
    object-fit: cover;
    z-index: 1;
    .header-img {
        width: 100%;
    }
    .tit {
        position: absolute;
        top: 26px;
        left: 10px;
        line-height: 18px;
        font-size: 15px;
        color: #FFF;
        font-weight: 400;
    }
    .del-icon {
        position: absolute;
        top: 20px;
        right: 4px;
        color: rgb(154, 158, 176);
        cursor: pointer;
    }
}
.content {
    margin-top: 50px;
    padding-top: 8px;
    display: flex;
    flex-direction: column;
    flex: 1;
    box-sizing: border-box;
    overflow: hidden;
    background-color: #FFF;
    border-radius: 8px;
    z-index: 2;
    .summary {
        padding: 0 12px;
        font-size: 13px;
        color: #3D3D3D;
        line-height: 12px;
    }
}
.list {
    margin-top: 10px;
    padding: 0 12px;
    overflow: hidden;
    overflow-y: auto;
    .list-item {
        margin: 10px 0 14px;
        &:hover {
            cursor: pointer;
            .link-title {
                color: #0068FB;
            }
        }
        &:first-of-type {
            margin-top: 0;
        }
    }
    .link-title {
        font-weight: 500;
        font-size: 15px;
        color: #333333;
        line-height: 18px;
        word-break: break-all;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
    }
    .link-desc {
        margin-top: 8px;
        font-size: 13px;
        color: rgba(56,77,107,0.8);
        line-height: 18px;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 3;
        -webkit-box-orient: vertical;
    }
    .link-bottom {
        margin-top: 8px;
        font-size: 13px;
        color: #384D6B;
    }
}
</style>
