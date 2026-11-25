<template>
    <div class="box-card">
        <div class="box-card-header">
            <div class="slot-name">
                <slot name="headName">
                    <span>{{ headName }}</span>
                </slot>
            </div>

        </div>
        <div class="box-card-content">
            <slot name="content"></slot>
        </div>
        <div class="box-card-footer">
            <slot name="footer"></slot>
        </div>
    </div>

</template>
<script lang="ts">
import { defineComponent, reactive, ref, onMounted, toRefs, } from "vue"
export default defineComponent({
    name: 'gCard',
    props: {
        headName: String,
    },
    setup() {

    }
})

</script>
<style lang="scss" >
.box-card {
    background: #FFFFFF;
    border-radius: 4px 4px 4px 4px;
    opacity: 1;
    padding: 20px;
    margin: 0px 20px 10px 20px;

    .box-card-header {
        height: 22px;
        font-size: 16px;
        font-family: PingFang SC-Medium, PingFang SC;
        font-weight: 500;
        color: rgba(0, 0, 0, 0.8500);
        margin-bottom: 16px;
    }

    .box-card-content {
        margin-left: 8px;
        margin-right: 8px;
        font-size: 15px;
        font-family: PingFang SC-Regular, PingFang SC;
        font-weight: 400;
        color: #1D2129;
    }

    .box-card-footer {}

}
</style>