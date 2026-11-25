<template>
    <div class="g-pager-container">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange" :currentPage=currentPage
            :page-sizes="pageSizes" :page-size="pageSize" :layout="layout" :total="total" background></el-pagination>
    </div>
</template>
<script lang="ts">
import {
    defineComponent
} from "vue"
export default defineComponent({
    props: {
        currentPage: {
            type: Number,
            default: 1
        },
        pageSize: {
            type: Number,
            default: 20
        },
        total: {
            type: Number,
            default: 0
        },
        pageSizes: {
            type: Array as any,
            default: () => {
                return [5, 10, 20, 30, 50]
            }
        },
        layout: {
            type: String,
            default: 'total, sizes, prev, pager, next, jumper'
        }
    },

    setup(prop, { emit }) {
        const handleSizeChange = (val?: number) => {
            emit("update:pageSize", val)
            emit("update:currentPage", 1)
            emit("getList")
        }
        const handleCurrentChange = (val: number) => {
            emit("update:currentPage", val)
            emit("getList")
        }
        return {
            handleSizeChange,
            handleCurrentChange
        }
    }
})
</script>
<style lang="scss">
.g-pager-container {
    .el-pagination {
        margin-top: 16px;
    }

    // 共几条
    .el-pagination__total {
        height: 22px;
        font-size: 15px;
        font-family: PingFang SC-Regular, PingFang SC;
        font-weight: 400;
        color: #1D2129;
        line-height: 22px;
        margin-right: 8px;
    }

    // 多少页一条
    .el-input__wrapper {
        // background: #F2F3F5;
        border-radius: 2px 2px 2px 2px;
    }

    // 输入框内部
    .el-input__inner {
        font-size: 15px;
        font-family: PingFang SC-Regular, PingFang SC;
        font-weight: 400;
        color: #1D2129;
    }

    // 数字
    .el-pagination.is-background .el-pager li {
        background-color: white;
        font-size: 15px;
        font-family: Nunito Sans-SemiBold, Nunito Sans;
        color: #4E5969;

        &.is-active {
            background: #E8F3FF;
            border-radius: 2px 2px 2px 2px;
            font-size: 15px;
            font-family: Nunito Sans-SemiBold, Nunito Sans;
            font-weight: 600;
            color: #165DFF;
        }

    }

    // 往左、往右icon
    .el-pagination.is-background .btn-next,
    .el-pagination.is-background .btn-prev {
        background-color: white;
    }

}
</style>