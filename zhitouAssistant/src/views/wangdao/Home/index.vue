<template>
  <div class="wangdaomodel-box">
    <div class="wangdaomodel-section">
        <!--登录-->
        <div class="logo rowFlex">
            <div class="g-m-t-8">
                <template v-if="!isNoBrandEnv">
                    <img class="logo-position" :src="getBrandLogoUrl" v-if="getBrandLogoUrl" />
                    <span class="tit logo-position" v-else>{{ getBrandName }}</span>
                </template>
            </div>
            <div v-if="username">
                <el-dropdown class="g-m-r-16">
                    <div>
                        <img class="header-head" src="~@/assets/img/wangdaomodel/user-icon.png" />
                        <span class="header-name">{{ username }}</span>
                    </div>

                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item @click="logOut">
                                退出
                            </el-dropdown-item>
                            <el-dropdown-item @click="changePassword">
                                密码修改
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
            <div style="padding-right:20px" @click="goGeneralModel" v-else>登录</div>
        </div>
        <div class="content">
            <div class="content-title">
                <h1>您好，</h1>
                <h1 v-if="isNoBrandEnv">我是DeepSeek大模型</h1>
                <h1 v-else>我是广电运通望道大模型</h1>
                <p>我的使命是为您答疑解惑，懂你所言，答你所问</p>
                <el-button @click="goGeneralModel" type="primary" size="large" :loading="page.loading">立即体验</el-button>
            </div>
        </div>

        <!-- 循环播放视频 -->
        <div class="animation-box video-bg">
            <video class="video" ref="videoRef" src="@/assets/video/home.webm" autoplay muted loop></video>
        </div>
        <!-- 消解视频与背景色边界的色差，贴图渐变过渡 -->
        <div class="animation-box video-shadow">
            <img class="video" src="@/assets/img/wangdaomodel/video_shadow.png" alt="">
        </div>

    </div>
    <div class="wangdaomodel-item">
        <div class="content-intro" v-if="!isNoBrandEnv">
            <div class="intro-title">望道大模型介绍</div>
            <div class="intro-des">
                运通望道大模型是广电运通自主研发的百亿级行业大模型，除具备文本分析、逻辑推理、代码编写、创意文字生成能力外，<br />
                还具备更强的金融科技和城市智能行业知识能力，模型总计具备4大项核心能力和60余项专业技能。
            </div>
        </div>
        <contentItem :currentNavData="{name:'通用能力',subTitle:'4类通用AI能力'}">
            <div class="general-box">
                <el-row :gutter="25" class="w-full">
                    <el-col class="col-item" :span="6" v-for="(item,index) in generalAbilityData" :key="index">
                        <div class="item-top">
                            <span>{{item.title}}</span>
                            <img class="icon" :src="item.img" alt="">
                        </div>
                        <ul class="content">
                            <li v-for="(item2,index2) in item.dataList" :key="index2">
                                <i class="point"></i>
                                <span>{{item2}}</span>
                            </li>
                        </ul>
                    </el-col>
                </el-row>
            </div>
        </contentItem>
    </div>
    <div class="white-bg">
        <contentItem :currentNavData="{name:'特色技能',subTitle:'60余种行业特色技能'}">
            <div class="specialskill-box">
                <el-row :gutter="25" class="w-full g-m-t-30">
                    <el-col :span="8" class="special-item" v-for="(item,index) in specialSkillData" :key="index">
                        <div class="special-item-box">
                            <img class="icon" :src="item.pic" alt="">
                            <div>
                                <div class="title">{{item.title}}</div>
                                <div class="desc">{{ item.desc }}</div>
                            </div>
                            <img class="bg" :src="item.bg" alt="">
                        </div>
                    </el-col>
                </el-row>
            </div>
        </contentItem>
        <contentItem class="vertical" :currentNavData="{name:'垂直领域赋能',subTitle:'赋能千行百业'}">
           <el-tabs v-model="activeName" :stretch="true" class="tabs g-m-t-40">
                <el-tab-pane v-for="(item,index) in verticalFieldData" :key="index" :label="item.label" :name="item.name">
                </el-tab-pane>
            </el-tabs>
            <div class="w-full vertical-content">
                <div class="vertical-item" v-for="(item,index) in verticalFieldData" :key="index" v-show="item.name === activeName">
                    <div class="left">
                        <div class="title">{{item.title}}</div>
                        <div class="desc">{{item.desc}}</div>
                    </div>
                    <div class="right">
                        <img :src="item.img" alt="">
                    </div>
                </div>
            </div>
        </contentItem>
        <footer class="footer" v-if="!isNoBrandEnv">
            © 2003-{{ new Date().getFullYear() }} 广电运通    备案号：粤ICP备11011386号-4 粤公网安备 44011202000377
        </footer>
    </div>
  </div>
</template>

<script>
import contentItem from '@/views/wangdao/wangdaoModel/component/contentItem.vue'
import { getModelList } from '@/views/wangdao/wangdaoModel/service/api'
import { reactive, toRefs, computed, onBeforeMount, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'
import modal from "@/utils/modal"
import { getToken, removeLoginInfo } from '@/utils/auth' // get token from cookie
import { ElMessage } from "element-plus"
import { setDefaultModelInfo, setDefaultModelData } from '@/utils/auth'
import { toTalkConversion } from "@/utils/auth";
import { isNoBrandEnv, getBrandLogoUrl, getBrandName } from '@/utils/env'
export default {
    components:{
        contentItem
    },
    setup(){
        const router = useRouter()
        const state = reactive({
            generalAbilityData:[
                {
                    img:require('@/assets/img/wangdaomodel/ability_1.png'),
                    title:'场景文本分析',
                    dataList:[
                        '文章摘要',
                        '文本纠错',
                        '信息抽取',
                        '文本分类',
                        '文本分类',
                        '主题词生成'
                    ]
                },
                {
                    img:require('@/assets/img/wangdaomodel/ability_2.png'),
                    title:'领域知识问答',
                    dataList:[
                        '产品咨询',
                        '制度查询',
                        '意图识别',
                        '知识库查询',
                        '上下文理解',
                        '多轮对话'
                    ]
                },
                {
                    img:require('@/assets/img/wangdaomodel/ability_3.png'),
                    title:'政企数据分析',
                    dataList:[
                        '代码编写',
                        '实体抽取',
                        '代码执行',
                        '关系抽取',
                        '报表生成',
                        '趋势预测'
                    ]
                },
                {
                    img:require('@/assets/img/wangdaomodel/ability_4.png'),
                    title:'创意文本生成',
                    dataList:[
                        '文案生成',
                        '摘要生成',
                        '话题推荐',
                        '故事创作',
                        '标题生成',
                        '角色设定'
                    ]
                }
            ],
            specialSkillData:[
                {
                    title:'智能客服',
                    desc:'从海量文档中，总结提炼专业、精准的应答话术，提升应答效率和客户满意度。',
                    pic: require('@/assets/img/wangdaomodel/specialskill_icon_1.png'),
                    bg: require('@/assets/img/wangdaomodel/specialskill_bg_1.png'),
                    
                },
                {
                    title:'产品咨询',
                    desc:'基于产品知识库抽取产品简介、技术指标等内容形成类人话术，答复用户关切。',
                    pic: require('@/assets/img/wangdaomodel/specialskill_icon_2.png'),
                    bg: require('@/assets/img/wangdaomodel/specialskill_bg_2.png'),
                },
                {
                    title:'SQL语句生成',
                    desc:'为数据平台添加自然语言交互，实现NL2 SQL功能，方便非技术人员进行数据查询。',
                    pic: require('@/assets/img/wangdaomodel/specialskill_icon_3.png'),
                    bg: require('@/assets/img/wangdaomodel/specialskill_bg_3.png'),
                },
                {
                    title:'审计报告生成',
                    desc:'基于审计疑点，检索海量非结构化法律法规，应用模型生成能力完成报告编写。',
                    pic: require('@/assets/img/wangdaomodel/specialskill_icon_4.png'),
                    bg: require('@/assets/img/wangdaomodel/specialskill_bg_4.png'),
                },
                {
                    title:'会议纪要编写',
                    desc:'将会议录音的语音识别文本输入大模型，自动总结会议要点，形成会议纪要。',
                    pic: require('@/assets/img/wangdaomodel/specialskill_icon_5.png'),
                    bg: require('@/assets/img/wangdaomodel/specialskill_bg_5.png'),
                },
                {
                    title:'故障码表查询',
                    desc:'从口语化表达中提取设备型号、故障码、故障模块等信息，提供维修建议。',
                    pic: require('@/assets/img/wangdaomodel/specialskill_icon_6.png'),
                    bg: require('@/assets/img/wangdaomodel/specialskill_bg_6.png'),
                }
            ],
            verticalFieldData:[
                {
                    label:'企业数字化',
                    name:'first',
                    title:'企业数字化',
                    desc:'基于大模型的SQL编写、解析和优化能力，将自然语言转换为SQL语句，方便非技术人员进行数据查询和分析，减少对专业数据库知识的依赖，提高操作灵活性和易用性。',
                    img:require('@/assets/img/wangdaomodel/vertical5.jpg')
                },
                {
                    label:'智慧银行',
                    name:'second',
                    title:'智慧银行',
                    desc:'通过大模型的文档理解分析和生成能力，自动从大量银行业务办理规定中，总结提炼全面、专业、精准的应答话术，提升应答效率和客户满意度。',
                    img:require('@/assets/img/wangdaomodel/vertical6.jpg')
                },
                {
                    label:'智慧审计',
                    name:'third',
                    title:'智慧审计',
                    desc:'通过大模型的信息抽取能力，对大量审计数据提取关键信息、识别重要的审计指标和关联关系，自动识别异常模式、发现潜在的审计风险和违规操作，提供及时的风险预警。',
                    img:require('@/assets/img/wangdaomodel/vertical7.jpg')
                },
                {
                    label:'智慧国资',
                    name:'fourth',
                    title:'智慧国资',
                    desc:'通过大模型的语言理解与知识整理的能力，嵌入国资管理，政策咨询等业务流程，自动化学习政策法规，为咨询者提出的问题给出准确回复。',
                    img:require('@/assets/img/wangdaomodel/vertical8.jpg')
                },
                {
                    label:'智慧警务',
                    name:'fifth',
                    title:'智慧警务',
                    desc:'大模型具备复杂场景信息抽取能力与自动文本生成能力，从不同的数据源识别和抽取案件信息，并实现案件报告自动写作，支持决策制定和案件调查等工作的进行。',
                    img:require('@/assets/img/wangdaomodel/vertical1.jpg')
                },
                {
                    label:'智慧办公',
                    name:'sixth',
                    title:'智慧办公',
                    desc:'大模型具备多轮对话与文本处理能力，通过语言交互进行日程管理、会议安排、邮件筛选和回复等。提供高效、准确和个性化的办公支持，提升工作效率和质量。',
                    img:require('@/assets/img/wangdaomodel/vertical2.jpg')
                },
                {
                    label:'智慧运维',
                    name:'seventh',
                    title:'智慧运维',
                    desc:'通过大模型的文本分析与归纳总结能力，分析和理解机器设备的故障报告、日志信息以及其他相关数据，准确识别故障类型和根本原因，提高运维效率。',
                    img:require('@/assets/img/wangdaomodel/vertical3.jpg')
                },
                {
                    label:'城市大脑',
                    name:'eighth',
                    title:'城市大脑',
                    desc:'大模型具备文本分类、热点分析的能力，识别重复申报的热点事件。监控热线大数据，判断热点舆情地区，实现对突发热点事件的自动化响应。',
                    img:require('@/assets/img/wangdaomodel/vertical4.jpg')
                }
            ],
            activeName:'first',
            imgAble: true,
            page: {
                loading: false,
            }
        })

        const goGeneralModel = async () =>{
            state.page.loading = true
            if(getToken()){
                const extend = ['law', 'lawCopLogin', 'oa']
                const extendGI = ['huadu']
                const isExtend = extend.includes(process.env.VUE_APP_MODE)
                const isExtendGI = extendGI.includes(process.env.VUE_APP_MODE)
                
                // 特殊模式
                if (isExtend) {
                    const modelCode = localStorage.getItem('modelCode')

                    setDefaultModelInfo(modelCode, { isShowErrorTip: false }).then(() => {
                        router.push('/modelTalk')
                    }).catch(err => {
                        ElMessage.warning('请检查是否拥有对应权限')
                    })
                }
                // GI
                else if (isExtendGI) {
                    router.push('/ui-wenda')
                }
                // 其余情况
                else {
                    toTalkConversion()
                }
            }else{
                router.push('/login')
            }
            state.page.loading = false
        }
        const login = ()=>{
            let components = () => import('@/views/wangdao/Home/login.vue')
                modal({
                    component: components
            })
        }
        // 获取当前登录用户信息
        const username = computed(() => {
            const token = getToken()
            if (token) {
                return store.getters?.currentUser?.nickName
            }
            removeLoginInfo()
            return ''
        })
        const logOut = () => {
            removeLoginInfo(true)
            window.location.reload()
            store.state.user.rightHeaderNav=[] 
            ElMessage.success('退出成功')
        }
        const changePassword = () => {
            let components = () => import('@/views/layout/components/Password.vue')
            modal({
                component: components
            })
        }

        onBeforeMount(() => {
            
            store.dispatch('user/getUserInfo')
        })
        onMounted(() => {

        });
        return {
            router,
            login,
            ...toRefs(state),
            goGeneralModel,
            store,
            username,
            logOut,
            changePassword,
            isNoBrandEnv,
            getBrandLogoUrl,
            getBrandName,
        }
    }
    
}
</script>

<style lang="scss">
.el-tabs__nav-scroll{
  margin: 0 auto!important;
}

.wangdaomodel-box {
    width: 100%;
    background: #F3F6F9;
    .logo{
        position: relative;
        justify-content: space-between;
        height: 48px;
        font-size: 16px;
        color: rgba(0,0,0,0.85);
        font-size: 16px;
        line-height: 22px;
        z-index: 2;
        cursor: pointer;
        img {
            height: 30px;
        }
    }
    .wangdaomodel-section {
        position: relative;
        width: 100%;
        height: 500px;
        // background: url('@/assets/img/wangdaomodel/bg.png');
        // background-size: cover;
        .content {
            position: relative;
            width: 1198px;
            margin: 0 auto;
            margin-top: 30px;
            z-index: 2;
            .content-title {
                width: 100%;
                margin-top: 139px;
                //text-align: center;
                h1 {
                    margin: 0;
                    font-size: 36px;
                    color: #000000;
                    line-height: 50px;
                }
                p {
                    font-size: 16px;
                    line-height: 26px;
                    margin: 16px 0 40px 0px;
                }
                .el-button{
                    width: 128px;
                    height: 40px;
                    background: #0068FB;
                    border-radius: 2px;
                    color: #FFFFFF;
                    font-size: 15px;
                }
            }
        }
    }
    .content-intro {
        width: 1200px;
        background: url('@/assets/img/wangdaomodel/big_model_intro_bg.png') no-repeat;
        background-size: 100% 100%;
        padding: 23px 150px 31px;
        box-sizing: border-box;
        text-align: center;
        .intro-title {
            color: #1D2129;
            font-size: 16px;
            font-weight: bold;
            line-height: 22px;
            font-weight: 600;
        }
        .intro-des {
            margin-top: 16px;
            font-size: 15px;
            color: #4E5969;
        }
    }

    .wangdaomodel-item {
        position: relative;
        width: 1198px;
        margin: 0 auto;
        z-index: 1;
        .general-box {
            width: 100%;
            display: flex;
            margin-top: 62px;
            .col-item {
                cursor: pointer;
                &:hover {
                    .item-top {
                        color: #fff;
                        background: #0068FB;
                        transition: background-color 1s ease;
                    }
                }
            }
            .item-top {
                position: relative;
                padding: 19px 16px 20px 23px;
                background: rgba(0, 104, 251, 0.05);
                transition: all 0.3s ease-in-out;
                .icon {
                    position: absolute;
                    right: 16px;
                    bottom: 0;
                    width: 100px;
                    height: 100px;
                }
            }
            .content {
                margin: 0;
                list-style: none;
                padding: 16px 30px 2px;
                box-sizing: border-box;
                background: rgba(255,255,255,0.5);
                box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.06);
                border-radius: 2px;
                border: 1px solid #FFFFFF;
                backdrop-filter: blur(6px);
                li {
                    margin-bottom: 16px;
                    width: 48%;
                    display: inline-block;
                    line-height: 22px;
                    span {
                        vertical-align: middle;
                    }
                    .point {
                        vertical-align: middle;
                        display: inline-block;
                        width: 4px;
                        height: 4px;
                        margin-right: 8px;
                        border-radius: 4px;
                        background-color: #0068FB;
                    }
                }
            }
        }
    }
    .specialskill-box {
        width: 1198px;
        margin: 0 auto;
        display: flex;
        flex-wrap: wrap;
        .special-item {
            .special-item-box {
                border-radius: 2px;
                border: 1px solid #F3F6F9;
                backdrop-filter: blur(6px);
                padding: 24px;
                display: flex;
                align-items: center;
                margin-bottom: 24px;
                transition: all 0.4s ease-in-out;
                background: rgba(243, 246, 249, 0.30);
                box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.03);
                overflow: hidden;
                cursor: pointer;
                &:hover {
                    box-shadow: 0px 2px 10px 0px rgba(0,0,0,0.15);
                }
                .icon {
                    width: 48px;
                    height: 48px;
                    margin-right: 24px;
                }
                .title {
                    margin-bottom: 16px;
                    font-size: 18px;
                    font-weight: 600;
                    color: #1D2129;
                    line-height: 25px;
                }
                .desc {
                    font-size: 14px;
                    color: #4E5969;
                    line-height: 22px;
                }
                .bg {
                    position: absolute;
                    width: 240px;
                    height: 240px;
                    top: -30px;
                    right: -30px;
                }
            }
            // margin-right: 30px;
            // margin-bottom: 20px;
            // padding: 10px;
            // box-sizing: border-box;
            // width: calc((100% - 60px) / 3);
            // height: 170px;
            // background-color: #c2e7fb;
            // box-shadow: #ccc 5px 5px 5px;
            // &:nth-child(3n){
            //     margin-right: 0px;
            // }
            // .title {
            //     height: 60px;
            //     line-height: 60px;
            //     font-size: 18px;
            //     font-weight: 700;
            //     text-align: center;
            // }
            // .desc {
            //     text-align: left;
            //     line-height: 30px;
            // }
        }
    }
    .vertical-item {
        display: flex;
        width: 100%;
        height: 360px;
        margin-bottom: 50px;
        width: 1198px;
        margin: 0 auto;
        align-items: center;
        .left {
            width: 460px;
        }
        .right {
            flex: 1;
            text-align: right;
        }
        .left {
            // background:url('@/assets/img/wangdaomodel/vertical_bg.png');
            margin-right: 60px;
            background-size: cover;
            box-sizing: border-box;
            // padding-top: 30px;
            // padding-left: 45px;
            text-align: left;
            .title {
                margin-bottom: 16px;
                font-size: 18px;
                font-weight: 600;
                color: #1D2129;
                line-height: 25px;
            }
            .desc {
                font-size: 15px;
                font-family: PingFangSC-Regular, PingFang SC;
                font-weight: 400;
                color: #4E5969;
                line-height: 22px;
            }
        }
        img {
            height: 240px;
        }
    }

    .vertical {
        padding: 0;
        width: 100%;
        .tabs {
            width: 1198px;
            margin: 0 auto;
        }
        .vertical-content {
            height: 360px;
            background: rgb(243, 246, 249) repeat-x;
            background-image: url('../../../assets/img/wangdaomodel/vertial_bg.png');
            background-size: auto 100%;
        }
    }
    .white-bg {
        background: #FFF;
    }

}
.setting-entrance {
    font-size: 18px;
    z-index: 1;
}
::v-deep .el-tabs__header {
    margin-bottom: 0;
}
.footer {
    padding: 16px 0;
    text-align: center;
    font-size: 15px;
    color: #999999;
    line-height: 20px;
}
.header-head {
    width: 24px;
    height: 24px !important;
    margin-right: 8px;
    vertical-align: middle;
}
.header-name {
    font-size: 15px;
    font-weight: 500;
    color: #999999;
    cursor: pointer;
    line-height: 20px;
    vertical-align: middle;
}
.header-dropdown-icon {
    cursor: pointer;
    position: relative;
    top:2px
}
.animation-box {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100% !important;
  overflow: hidden;
  text-align: center;
  z-index: 1;
  .video {
    position: relative;
    left: 260px;
    height: 132%;
    object-fit: cover;
    transition: all ease-in-out 0.4s;
    opacity: 1;
    &.hide {
      opacity: 0;
    }
  }
}
.video-bg {
    background: #E4ECF6;
}
.video-shadow {
  mix-blend-mode: darken;
}
.tit {
    min-width: 180px;
	font-weight: 500;
}
.logo-position {
	height: 36px;
	box-sizing: border-box;
}
</style>