<template>
  <div class="content-item" style="">
    <div class="title">
        {{currentNavData.name}}
        <p>{{currentNavData.subTitle}}</p>
    </div>
    <div class="con">
        <slot></slot>
    </div>
</div>
</template>

<script>
export default {
    props:{
        currentNavData:{
            type:Object
        },
        
    }
}
</script>

<style lang="scss" scoped>
.content-item{
    margin: 0 auto;
    padding: 60px 0;
    width: 100%;
    min-height: 280px;
    width:1200px;
    // padding-bottom: 20px;
    // max-height: 800px;
    // background-color: #f0f8ffc4;
    .title{
        text-align:center;
        margin-top: 10px;
        font-size: 40px;
        color: #1D2129;
        line-height: 56px;
        p {
            height: 22px;
            font-size: 16px;
            color: #666666;
            line-height: 22px;
        }
    }
    .con {
        width: 100%;
    }
}
</style>