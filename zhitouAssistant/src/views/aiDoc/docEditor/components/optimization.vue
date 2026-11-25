<template>
    <div class="container columnFlex">
        <!-- 顶部页签：内容加工 / 素材库 / 图片库 -->
        <div class="main-tabs" @mousedown.prevent>
            <div class="main-tab" v-for="tab in page.mainTabs" :key="tab.value"
                :class="[page.activeMainTab === tab.value && 'active']"
                @click="page.activeMainTab = tab.value">
                <el-icon class="tab-icon"><component :is="tab.icon" /></el-icon>
                <span>{{ tab.label }}</span>
            </div>
        </div>

        <template v-if="page.activeMainTab === 'modify'">
            <!-- 润色/改写/续写/校对 图标按钮 -->
            <div class="tool-btns" @mousedown.prevent>
                <div class="tool-btn" :class="[page.activeTab === 'mod' && 'active']" @click="page.activeTab = 'mod'">
                    <span class="tool-art">
                        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                            <path d="M20.24 12.24a6 6 0 0 0-8.49-8.49L5 10.5V19h8.5z"/>
                            <path d="M16 8 2 22"/>
                            <path d="M17.5 15H9"/>
                        </svg>
                    </span>
                    <span class="tool-name">润色</span>
                    <span class="tool-en">POLISH</span>
                </div>
                <div class="tool-btn" :class="[page.activeTab === 'rew' && 'active']" @click="page.activeTab = 'rew'">
                    <span class="tool-art">
                        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                            <path d="M17 2l4 4-4 4"/>
                            <path d="M3 11V9a4 4 0 0 1 4-4h14"/>
                            <path d="M7 22l-4-4 4-4"/>
                            <path d="M21 13v2a4 4 0 0 1-4 4H3"/>
                        </svg>
                    </span>
                    <span class="tool-name">改写</span>
                    <span class="tool-en">REWRITE</span>
                </div>
                <div class="tool-btn" :class="[page.activeTab === 'con' && 'active']" @click="page.activeTab = 'con'">
                    <span class="tool-art">
                        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                            <path d="M12 20h9"/>
                            <path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>
                            <path d="M15 5l3 3"/>
                        </svg>
                    </span>
                    <span class="tool-name">续写</span>
                    <span class="tool-en">CONTINUE</span>
                </div>
                <div class="tool-btn" :class="[page.activeTab === 'chk' && 'active']" @click="page.activeTab = 'chk'">
                    <span class="tool-art">
                        <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
                            <path d="M12 3 5 6v5.5c0 4.4 3 7.9 7 9.5 4-1.6 7-5.1 7-9.5V6z"/>
                            <path d="m8.8 12 2.2 2.2 4.3-4.4"/>
                        </svg>
                    </span>
                    <span class="tool-name">校对</span>
                    <span class="tool-en">PROOF</span>
                </div>
            </div>

            <div class="modify-box w-full h-full g-m-t-12 g-m-b-12 g-flex-1 overflow-hidden overflow-y-auto" @mousedown.prevent v-if="!page.showPrintList" >
                <polishArticle v-model:data="form" @submit="submit" v-if="page.activeTab === 'mod'"></polishArticle>
                <rewrite v-model:data="form" @submit="submit" v-else-if="page.activeTab === 'rew'"></rewrite>
                <continueWriting v-model:data="form" @submit="submit" v-else-if="page.activeTab === 'con'"></continueWriting>
                <check v-model:data="form" :article="article" @replaceText="params => $emit('replaceText', params)" @submit="submit" v-else-if="page.activeTab === 'chk'"></check>
              
                <inspiration v-model:data="form" @submit="submit" v-if="page.activeTab === 'ins'"></inspiration>
            </div>

            <printList :data="form" :scene="page.activeTab" @cancel="togglePrintList" @replaceText="text => $emit('replaceText', { text })" @insertText="text => $emit('insertText', text)" @mousedown.prevent v-else></printList>
        </template>

        <!-- 素材库 -->
        <materialPanel v-else-if="page.activeMainTab === 'material'" @insertContent="(content, type) => $emit('insertContent', content, type)"></materialPanel>
        <!-- 图片库 -->
        <materialPanel v-else-if="page.activeMainTab === 'image'" imageOnly @insertContent="(content, type) => $emit('insertContent', content, type)"></materialPanel>

        <div class="w-full h-full g-flex-1 overflow-hidden chat-container" v-else-if="page.activeMainTab === 'chat'">
            <chat class="w-full " :docId="page.docId"></chat>
        </div>
    </div>
</template>
<script lang="ts">
import { computed, defineComponent, onMounted, reactive, toRefs, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import store from '@/store'
import polishArticle from './type/polishArticle.vue'
import continueWriting from './type/continueWriting.vue'
import rewrite from './type/rewrite.vue'
import check from './type/check.vue'
import inspiration from './type/inspiration.vue'
import printList from './components/printList.vue'
import materialPanel from './materialPanel.vue'
import chat from '@/views/components/chat/index.vue'
import getThemeConfig from '@/theme/index'

export default defineComponent({
    props: {
        type: {
            type: String,
        },
        textParams: {
            type: Object,
            default: () => {}
        },
        article: {
            type: String,
        },
    },
    emits: ['replaceText', 'insertText', 'insertContent'],
    components: {
        polishArticle,
        continueWriting,
        rewrite,
        check,
        inspiration,
        printList,
        materialPanel,
        chat,
    },
    setup(prop, { emit }) {
        const route = useRoute()
        const state = reactive({
            page: {
                loading: false,
                activeTab: 'mod',
                showPrintList: false,
                tabs: [
                    { label: '润色', value: 'mod', icon: getThemeConfig.value.aiDoc.chatBarIcon.mod, activeIcon: getThemeConfig.value.aiDoc.chatBarIcon.modActive },
                    { label: '改写', value: 'rew', icon: getThemeConfig.value.aiDoc.chatBarIcon.rew, activeIcon: getThemeConfig.value.aiDoc.chatBarIcon.rewActive },
                    { label: '续写', value: 'con', icon: getThemeConfig.value.aiDoc.chatBarIcon.con, activeIcon: getThemeConfig.value.aiDoc.chatBarIcon.conActive },
                    { label: '校对', value: 'chk', icon: getThemeConfig.value.aiDoc.chatBarIcon.chk, activeIcon: getThemeConfig.value.aiDoc.chatBarIcon.chkActive },
                    // <!-- 灵感去掉 --> { label: '灵感', value: 'ins', icon: getThemeConfig.value.aiDoc.chatBarIcon.ins, activeIcon: getThemeConfig.value.aiDoc.chatBarIcon.insActive },
                ],

                activeMainTab: 'modify',
                mainTabs: [
                    { label: '内容加工', value: 'modify', icon: 'MagicStick' },
                    { label: '素材库', value: 'material', icon: 'Folder' },
                    { label: '图片库', value: 'image', icon: 'Picture' },
                ],

                docId: route.query.docId,
            },
            form: {
                type: '',
                text: '',
                pre_text: '',
                next_text: '',
            },
        })
        watch(() => prop.type, () => {
            if (prop.type) {
                if (prop.type === 'aiChat') {
                    state.page.activeMainTab = 'chat'
                }
                else {
                    state.page.activeMainTab = 'modify'
                    state.page.activeTab = prop.type
                }
            }
            hideResultList()
        })
        watch(() => prop.textParams, () => {
            updateForm()
            hideResultList()
        })
        watch(() => state.page.activeTab, () => {
            state.form.type = state.page.activeTab
            hideResultList()
        })

        const hideResultList = () => {
            state.page.showPrintList = false
        }
        const updateForm = () => {
            state.form = {
                ...state.form,
                type: prop.type,
                text: prop.textParams?.selectedText,
                pre_text: prop.textParams?.beforeText,
                next_text: prop.textParams?.afterText,
            }
        }
        const submit = () => {
            state.page.showPrintList = true
        }
        const togglePrintList = () => {
            state.page.showPrintList = false
        }

        onMounted(() => {
        })
        return {
            ...toRefs(state),
            submit,
            togglePrintList,
            getThemeConfig,
        }
    },
})
</script>
<style lang="scss" scoped>
.container {
    height: 100%;
    box-sizing: border-box;
    background: #FFFFFF;
    border: 1px solid #E0E6F9;
    border-radius: 8px;
    overflow: hidden;
    justify-content: flex-start;
    align-items: stretch;
}
// 顶部页签：浅蓝底色，三个页签占满一排
.main-tabs {
    display: flex;
    flex-shrink: 0;
    padding: 0 16px;
    background: #F2F6FE;
    border-bottom: 1px solid #EBEDF3;
    .main-tab {
        position: relative;
        flex: 1;
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 6px;
        padding: 14px 4px 12px;
        font-size: 15px;
        color: #1D2129;
        cursor: pointer;
        transition: color 0.3s ease;
        .tab-icon {
            width: 16px;
            height: 16px;
        }
        &::after {
            content: '';
            position: absolute;
            left: 50%;
            bottom: -1px;
            transform: translateX(-50%);
            width: 0;
            height: 2px;
            background: #2B6CF6;
            transition: width 0.3s ease;
        }
        &.active {
            color: #2B6CF6;
            font-weight: 600;
            &::after {
                width: 100%;
            }
        }
    }
}
// 润色/改写/续写/校对 图标按钮
.tool-btns {
    display: flex;
    gap: 12px;
    padding: 16px 16px 0;
    .tool-btn {
        flex: 1;
        cursor: pointer;
        border-radius: 14px;
        overflow: hidden;
        opacity: 0.75;
        transition: opacity 0.3s ease, transform 0.3s ease, box-shadow 0.3s ease;
        img {
            width: 100%;
            display: block;
        }
        &:hover {
            opacity: 1;
        }
        &.active {
            opacity: 1;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(43, 108, 246, 0.25);
        }
    }
}
.modify-box {
    position: relative;
    padding: 0 16px;
    box-sizing: border-box;
}
.chat-container {
    border-top: 2px solid #FFFFFF;
    border-radius: 8px;

    background-image: url('@/assets/img/chat/chat_bg.png');
    background-repeat: no-repeat;
    background-size: cover;

    backdrop-filter: blur(10px);
    background-color: rgba(255, 255, 255, 0.1);
    border-radius: 10px;
    z-index: 10;
}
/* ===== 信鸽智投 · 内容加工 ===== */
.container {
    border-color: #D8EEE7;
    border-radius: 18px;
    box-shadow: 0 28px 50px -40px rgba(7, 86, 66, .45);
}
.main-tabs {
    background: #F2FDF9;
    border-bottom-color: #E9F7F2;
    .main-tab {
        color: #3D5F56;
        &::after {
            background: linear-gradient(90deg, #00795C, #00A97F 55%, #19C6C6);
        }
        &.active {
            color: #00795C;
        }
    }
}
.tool-btn.active {
    box-shadow: 0 10px 20px -12px rgba(0, 121, 92, .4);
}
.chat-container {
    background-image: none;
    background-color: rgba(255, 255, 255, .5);
    border-top-color: #FFFFFF;
}
/* ===== 信鸽智投 · 内容加工 ===== */
.main-tabs {
    .tab-icon {
        font-size: 16px;
        color: #8AA9A0;
        margin-right: 6px;
    }
    .main-tab.active .tab-icon {
        color: #00795C;
    }
}
.tool-btns {
    display: grid;
    grid-template-columns: repeat(4, minmax(0, 1fr));
    gap: 8px;
    padding: 14px 16px 0;
}
.tool-btn {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 12px 4px 10px;
    border: 1px solid #D8EEE7;
    border-radius: 14px;
    background: linear-gradient(180deg, #FFFFFF 0%, #F7FDFB 100%);
    box-shadow: 0 10px 20px -22px rgba(7, 86, 66, .45);
    opacity: 1;
    overflow: hidden;
    transition: transform .2s ease, box-shadow .2s ease, border-color .2s ease;
    img { display: none; }
    &::after {
        content: "";
        position: absolute;
        right: -10px;
        top: -12px;
        width: 30px;
        height: 30px;
        border-radius: 50%;
        background: rgba(201, 162, 39, .08);
        pointer-events: none;
    }
    .tool-art {
        position: relative;
        z-index: 1;
        width: 34px;
        height: 34px;
        border-radius: 50%;
        display: grid;
        place-items: center;
        margin-bottom: 6px;
        background: linear-gradient(135deg, #00795C 0%, #00A97F 55%, #19C6C6 100%);
        box-shadow: 0 8px 14px -10px rgba(0, 121, 92, .6);
        svg {
            width: 17px;
            height: 17px;
            stroke: #FFFFFF;
            fill: none;
            stroke-width: 1.6;
            stroke-linecap: round;
            stroke-linejoin: round;
        }
    }
    .tool-name {
        position: relative;
        z-index: 1;
        font-size: 14px;
        font-weight: 600;
        letter-spacing: .04em;
        color: #123A32;
        line-height: 1.2;
    }
    .tool-en {
        position: relative;
        z-index: 1;
        margin-top: 3px;
        font-size: 7px;
        letter-spacing: .1em;
        color: #A0BDB4;
        line-height: 1;
        white-space: nowrap;
    }
    &:hover {
        transform: translateY(-2px);
        border-color: #B9ECDC;
        box-shadow: 0 16px 26px -20px rgba(0, 121, 92, .45);
    }
    &.active {
        border-color: transparent;
        background: linear-gradient(160deg, #00795C 0%, #00A97F 52%, #19C6C6 100%);
        box-shadow: 0 18px 30px -18px rgba(0, 121, 92, .6), inset 0 0 0 1px rgba(232, 195, 106, .25);
        .tool-art {
            background: rgba(255, 255, 255, .16);
            box-shadow: inset 0 0 0 1px rgba(255, 255, 255, .35);
        }
        .tool-name { color: #FFFFFF; }
        .tool-en { color: rgba(255, 255, 255, .7); }
        &::after { background: rgba(255, 255, 255, .14); }
    }
}
</style>
