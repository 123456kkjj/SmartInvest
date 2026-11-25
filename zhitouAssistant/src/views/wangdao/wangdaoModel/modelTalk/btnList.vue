<template>
    <ul class="list">
        <slot name="button"></slot>
    </ul>
</template>
<style lang="scss" scoped>
.list {
    margin-top: 14px;
    display: inline-flex;
    font-size: 13px;
    color: #384D6B;
    vertical-align: top;
    border-radius: 12px;
    display: flex;
    align-items: center;
    :deep(img){
        width: 12px !important;
        height: 12px !important;
        background: #FFF;
    }
}
</style>