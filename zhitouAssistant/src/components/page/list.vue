<template>
    <div class="g-list-container">
        <div class="list-header" v-if="$slots['list-search'] || $slots['list-action']">
            <div class="list-title" v-if="showTitle">
                <span >{{ title }}</span>
            </div>
            <div class="list-search" v-if="$slots['list-search']">
                <slot name="list-search"></slot>
            </div>
            <div style="width: 100%;background: rgb(246, 248, 250);height:20px"></div>
            <div class="list-action">
                <span class="title" v-if="showTitle">{{ title }}</span>
                <div class="">
                    <slot name="list-action"></slot>
                </div>
            </div>
        </div>
        <div class="list-toolbar">
            <div class="toolbar-left">
                <slot name="list-tl"></slot>
            </div>
            <div class="toolbar-right">
                <slot name="list-tr"></slot>
            </div>
        </div>
        <div class="list-body">
            <slot></slot>
        </div>
        <div class="list-footer">
            <slot name="list-footer"></slot>
        </div>
    </div>
</template>
<script lang="ts">
import store from '@/store'

import { defineComponent, computed, ref, watch, onMounted, reactive } from "vue";
export default defineComponent({
    name: "HeaderIndex",
    components: {},
    props: {
        name: {
            type: String,
        },
        showTitle: {
            type: Boolean,
            default: true
        }
    },
    setup(props) {
        //    获取标签页数据
        const title = computed<any>(() => {
            return props.name ? props.name : store.getters.menusActive.menuName
        })
        return {
            title
        }
    }
})
</script>
<style lang="scss">
.g-list-container {
    display: flex;
    flex-direction: column;
    height: 100%;
    margin: 0px 20px 0 20px;
    background-color: #fff;
    .list-header {
        display:flex;
        flex-direction:column;
        justify-content:space-between;
        //background-color: #fff;
    }

    .list-title {
        text-align: left;
        //padding-bottom: 20px;

        /* span {
            height: 22px;
            font-size:16px;
            font-family: PingFang SC-Medium, PingFang SC;
            font-weight: 600;
            color: rgba(0, 0, 0, 0.85);
        } */
    }

    .list-search {
        padding: 20px 20px 0 20px;
        background-color: #fff;
        .el-form-item {
            margin-bottom: 10px;
        }
    }

    .list-action {
        display: flex;
        //justify-content: flex-end;
        justify-content: space-between;
        //border-top: 1px solid #E5E6EB;
        padding: 20px 0px;
        width: 100%;
        padding-left: 20px;
        padding-right: 20px;
        box-sizing: border-box;
        background-color: #fff;
        .title {
            height: 22px;
            font-size:16px;
            font-family: PingFang SC-Medium, PingFang SC;
            font-weight: 600;
            line-height: 29px;
            color: rgba(0, 0, 0, 0.85);
        }
    }

    .list-body {
        overflow: auto;
        background: #fff;
        padding: 0 20px 0 20px;
    }

    .list-toolbar {
        display: flex;
        justify-content: space-between;

        .el-button {
            margin-bottom: 10px;
        }

        .toolbar-left {
            text-align: left;

            .el-button+.el-button {
                margin-left: 0;
                margin-right: 10px;
            }
        }

        .toolbar-right {
            text-align: right;

            .el-button+.el-button {
                margin-right: 0;
                margin-left: 10px;
            }
        }
    }

    .list-footer {
        //margin-bottom: 40px;
        padding-bottom: 20px;
        padding-right: 20px;
        background-color: #fff;
        display: flex;
        justify-content: flex-end;
        font-size: 15px;
        font-family: PingFang SC-Regular, PingFang SC;
        font-weight: 400;
        color: #1D2129;
        margin-top: auto;

    }
}

.el-dialog .g-list-container {
    padding: 0;
}
</style>