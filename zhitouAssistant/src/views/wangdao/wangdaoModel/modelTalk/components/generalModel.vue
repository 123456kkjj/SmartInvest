<template>
    {{chatItem.message}}
</template>
<script lang="ts">
import { defineComponent } from 'vue'
export default defineComponent({
    props: {
        chatItem: {
            type: Object
        },
        callback: {
            type: Function
        }
    },
    setup() {
        const submit = (val,control="true", type="question") => {

        }
        return {
            submit,
        }
    },
})
</script>
<style lang="scss" scoped>
</style>