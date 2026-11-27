<template>
    <el-dialog title="密码修改" :model-value="visible"  width="500px">
        <el-form ref="formRef" :rules="rules" :model="form" label-width="100px">
            <el-form-item label="旧密码" prop="oldPassword" style="width: 90%">
                <el-input type="password"  v-model="form.oldPassword" clearable show-password></el-input>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword" style="width: 90%">
                <el-input type="password" v-model="form.newPassword" clearable show-password></el-input>
            </el-form-item>
            <el-form-item label="确认新密码" prop="newPassword2" style="width: 90%">
                <el-input type="password" v-model="form.newPassword2" clearable show-password></el-input>
            </el-form-item>
        </el-form>
        <template #footer>
            <span class="dialog-footer">
              <el-button type="primary" @click="handleSave"  :loading="loading">确 定</el-button>
              <el-button @click="() => onClose()">取消</el-button>
            </span>
          </template>
    </el-dialog>
</template>
<script lang="ts">
import { editPwsFun } from '@/api/com'
import { ElMessage,ElForm} from 'element-plus';
import { defineComponent, computed,reactive,ref, toRefs} from "vue";
import type {FormRules} from 'element-plus'
import store from '@/store'
import router from '@/router/index'
import { removeLoginInfo } from '@/utils/auth'
export default defineComponent({
    name: "setPassword",
    props:{
        close: {
                type: Function
        },
    },
    setup(prop,{emit}) {
        const state = reactive({
            visible:true,
            form:{
                oldPassword: undefined,
                newPassword: undefined,
                newPassword2:undefined
            } 
        })
        const loading = ref<boolean>(false)
        const validatenewPassword2 = (rule?:any, value?:any, callback?:any) => {
            if (value !== state.form.newPassword) {
                callback(new Error('两次输入新密码不一致!'));
            }else if(value == state.form.oldPassword) {
                callback(new Error('新旧密码不能完全相同'));
            } else {
                callback();
            }
        };
        const rules = reactive<FormRules>({
            oldPassword: [
                {
                required: true,
                message: "必填项不能为空",
                trigger: "blur",
                },
            ],
            newPassword: [
                {
                required: true,
                    message: "必填项不能为空(至少8位,包含数字字母大小写)",
                    trigger: "blur",
                    pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/
                    },
            ],
            newPassword2: [
                {
                required: true,
                    message: "必填项不能为空(至少8位,包含数字字母大小写)",
                    trigger: "blur",
                    pattern: /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)[a-zA-Z\d]{8,}$/
                 },
                  { validator: validatenewPassword2, trigger: 'blur' }
            ],
        });
        const formRef = ref<typeof ElForm>()
        const handleSave = () => {
            formRef.value?.validate().then(() => {
                loading.value = true
                editPwsFun({
                    oldPassword: state.form.oldPassword,
                    newPassword: state.form.newPassword
                }).then((response) => {
                    ElMessage({
                        type: "success",
                        message: "密码已修改，请重新登录",
                    });
                    onClose()
                    // 密码已变更，清除本地登录信息并回到登录页，避免继续以旧会话在线
                    removeLoginInfo(true)
                    router.replace('/login')
                 }).finally(() => {
                    loading.value = false
                })
            })
        }
        const onClose =() =>{
            state.visible = false
            formRef.value?.resetFields();
            prop.close(300)
        }
        return {
            rules,
            formRef,
            loading,
            handleSave,
            onClose,
            ...toRefs(state)
        }
    }
})

</script>