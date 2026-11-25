<template>
    <div class="mind-map-layout columnFlex">
        <div class="aiDoc-header rowFlex">
            <!-- {{ nav }} -->
            <div class="header-left rowFlex">
                <img src="@/assets/img/aiDoc/mindmap-logo.png" />
                <span>
                    {{ nav }}
                </span>
            </div>
            <div class="header-right rowFlex">
                <slot name="navRight"></slot>
             </div>
        </div>
        <div class="mind-map-content g-flex g-flex-row-center">
            <div class="left-content">
                <div class="content-box">
                    <div class="theme rowFlex">
                        <img src="@/assets/img/aiDoc/theme-logo.png" style="margin-left:18px;width:38px"/>
                        <div class="columnFlex" >
                            <div class="title">
                            {{ leftTitle }}
                            </div>
                            <div class="title-bottom"></div>
                        </div>
                    </div>
                    <slot name="leftContent"></slot>
                    <img src="@/assets/img/aiDoc/theme-bg.png" class="bottom-img"/>
                </div>
            </div>
            <div class="right-content" :style="rightStyle">
                <slot name="right"></slot>
            </div>
        </div>
    </div>
</template>
<script lang="ts">
import { defineComponent, onMounted } from 'vue'

export default defineComponent({
    name: 'docLayout',
    props: {
        leftTitle: String,
        nav: String,
        rightStyle: String,
    },
    setup(props) {
        onMounted(() =>{
            console.log('leftTitle',props.leftTitle)
        })
        return{

        }

    }
})
</script>
<style lang="scss" scoped>
.mind-map-layout{
    width: 100%;
    height: 100%;
    justify-content: flex-start;
}
.aiDoc-header{
     position: relative;
    z-index: 2;
    background-color: #fff;
    height: 67px;
    width: 100%;
    box-shadow: 0px 4px 23px 0px rgba(163,171,183,0.29);
    justify-content: space-between;
    .header-left{
    font-weight: 500;
    height: 100%;
    color: #1D212A;
    line-height: 23px;
    font-size: 21px;
        img{
            margin-left: 11px;
            margin-right: 10px;
            width: 36px;
            height: 37px;
        }
    }
    .header-right{
        height: 100%;
        margin-right: 54px;
    }
}
.mind-map-content{
    flex: 1;
    width: 100%;
    min-width: 1px;
    min-height: 1px;
    transition: all 0.3s ease-in-out;
    .left-content{
        position: relative;
        padding: 20px 0;
        height: 100%;
        width: 350px;
        display: flex;
        box-sizing: border-box;
        .content-box {
            position: relative;
            flex: 1;
            background:#fff;
        }
        .bottom-img{
            height: 300px;
            width: 300px;
            position: absolute;
            left: 0;
            bottom: 0;

        }
        .theme{
            margin-top: 30px;
            width: 144px;
            height: 40px;
            background: linear-gradient(180deg, #DEECFF 0%, rgba(222,236,255,0) 100%);
           font-size: 18px;
            font-family: PingFang SC, PingFang SC;
            font-weight: 500;
            color: #153887;
            line-height: 18px;
            border-top-right-radius:30px ;
            img{
                width: 38px;
                height: 38px;
                margin-left: 18px;
            }
            .title{
                text-align: center;
                width:50px;
                line-height: 18px;
                margin-bottom: 2px;
            }
            .title-bottom{
                background: linear-gradient(180deg, #DBE6FF 0%, #86AAFF 35%, #3A62E8 96%);
                border-top-left-radius:6px;
                border-top-right-radius:6px;
                width: 50px;
                height: 6px;
            }
        }
    }
    .right-content{
        height: 100%;
        flex: 1;
        min-width: 1px;
        min-height: 1px;
    }
}
</style>
