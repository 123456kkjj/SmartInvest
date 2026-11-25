<template>
    <div class="g-page-container">
        <div class="page-header">
            <slot name="header"></slot>
        </div>
        <div class="page-body">
            <slot></slot>
        </div>
        <div class="page-footer">
            <slot name="footer"></slot>
        </div>
        <router-view></router-view>
    </div>
</template>
<style lang="scss">
.g-page-container {
    height: calc(100% - 17px);
    margin-top:17px;
    display: flex;
    flex-direction: column;

    .page-body {
       height: 100%;
    }
}
</style>