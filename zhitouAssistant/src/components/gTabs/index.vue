<template>
    <ul class="">
        <li class="item" :class="[(form.activeTab === item.value) && 'active']" v-for="item in options" :key="String(item)" @click="form.activeTab = item.value">
            <div class="label">{{ item.label }}</div>
            <img class="active-img" :class="[(form.activeTab === item.value) && 'active']" src="@/assets/img/component/tab_active.png" alt="">
        </li>
    </ul>
</template>
<script lang="ts">
import { computed, defineComponent, nextTick, onMounted, reactive, ref, toRefs, watch } from 'vue'
import { useRouter } from 'vue-router'
import store from '@/store'

export default defineComponent({
    props: {
        options: {
            type: Array,
            default: () => []
        },
        data: {
            type: Number || String,
        }
    },
    components: {
    },
    setup(prop, { emit }) {
        const state = reactive({
            page: {
            },
            form: {
                activeTab: prop.data,
            },
        })
        watch(() => prop.data, () => {
            const diff = prop.data !== state.form.activeTab
            if (diff) {
                state.form.activeTab = prop.data
            }
        }, { deep: true })
        watch(() => state.form.activeTab, () => {
            emit('update:data', state.form.activeTab)
        })

        onMounted(() => {
        })
        return {
            ...toRefs(state),
        }
    },
})
</script>
<style lang="scss" scoped>
.item {
    position: relative;
    display: inline-block;
    margin-left: 24px;
    height: 24px;
    color: #8A8C8E;
    transition: all 0.2s ease-in-out;
    cursor: pointer;
    &:first-of-type {
        margin-left: 0;
    }
    &.active {
        font-weight: 700;
        color: #161630;
    }
}
.label {
    font-size: 16px;
    line-height: 16px;
    z-index: 2;
}
.active-img {
    position: absolute;
    width: 48px;
    height: 10px;
    bottom: 2px;
    left: 50%;
    transform: translateX(-50%);
    z-index: 1;
    opacity: 0;
    transition: all 0.2s ease-in-out;
    &.active {
        opacity: 1;
    }
}
</style>
