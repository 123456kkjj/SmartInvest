<template>
  <div class="activate-page">
    <div class="activate-card">
      <h2 class="title">软件激活</h2>
      <p class="status" :class="{ error: blocked }">{{ statusText }}</p>

      <div class="field">
        <label>本机机器码</label>
        <el-input :model-value="machineCode" readonly>
          <template #append>
            <el-button @click="copyMachineCode">复制</el-button>
          </template>
        </el-input>
      </div>

      <template v-if="!activated">
        <div class="field">
          <label>激活码</label>
          <el-input
            v-model="code"
            type="textarea"
            :rows="4"
            resize="none"
            placeholder="请粘贴厂商提供的激活码"
          />
        </div>
        <el-button class="submit" type="primary" :loading="loading" @click="onActivate">激活</el-button>
      </template>
      <el-button v-else class="submit" type="success" @click="enter">进入系统</el-button>

      <p class="tip">激活后软件与本机绑定，换机请联系厂商重新签发。用户数据仅保存在本机，不会上传。</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { loadLicenseStatus } from '@/utils/env'

const router = useRouter()
const status = ref(null)
const code = ref('')
const loading = ref(false)

const machineCode = computed(() => (status.value && status.value.machineCode) || '')
const activated = computed(() => ['ACTIVATED', 'TRIAL', 'DISABLED'].includes(status.value && status.value.state))
const blocked = computed(() => ['EXPIRED', 'INVALID'].includes(status.value && status.value.state))
const statusText = computed(() => {
  const s = status.value
  if (!s) return '正在读取授权状态…'
  if (s.message) return s.message
  switch (s.state) {
    case 'DISABLED': return '当前版本无需激活'
    case 'TRIAL': return `试用中，剩余 ${s.trialDaysLeft} 天`
    case 'ACTIVATED': return '已激活'
    case 'EXPIRED': return '授权已过期，请输入激活码'
    default: return '授权无效，请输入激活码'
  }
})

const refresh = async (force = false) => {
  status.value = await loadLicenseStatus(force)
}

const onActivate = async () => {
  if (!code.value.trim()) {
    ElMessage.warning('请粘贴激活码')
    return
  }
  loading.value = true
  try {
    const res = await request({ url: '/app/license/activate', method: 'post', data: { code: code.value.trim() } })
    const data = res && res.data
    status.value = data
    if (data && data.state === 'ACTIVATED') {
      ElMessage.success('激活成功')
      await loadLicenseStatus(true)
      router.replace('/login')
    } else {
      ElMessage.error((data && data.message) || '激活失败')
    }
  } catch (e) {
    ElMessage.error((e && e.response && e.response.data && e.response.data.msg) || '激活失败')
  } finally {
    loading.value = false
  }
}

const copyMachineCode = async () => {
  if (!machineCode.value) return
  try {
    await navigator.clipboard.writeText(machineCode.value)
    ElMessage.success('机器码已复制')
  } catch (e) {
    ElMessage.warning('复制失败，请手动选择复制')
  }
}

const enter = () => router.replace('/login')

onMounted(() => refresh(true))
</script>

<style scoped>
.activate-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #eef7f3 0%, #f6fbf8 100%);
}
.activate-card {
  width: 520px;
  max-width: calc(100vw - 40px);
  padding: 36px 40px 28px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 12px 40px rgba(0, 120, 90, 0.12);
}
.title {
  margin: 0 0 8px;
  font-size: 22px;
  color: #1f2d2a;
  text-align: center;
}
.status {
  margin: 0 0 24px;
  text-align: center;
  color: #4a5a56;
  font-size: 14px;
}
.status.error {
  color: #d9534f;
}
.field {
  margin-bottom: 18px;
}
.field label {
  display: block;
  margin-bottom: 8px;
  color: #3a4a46;
  font-size: 14px;
}
.submit {
  width: 100%;
  margin-top: 6px;
}
.tip {
  margin: 18px 0 0;
  color: #8a9a96;
  font-size: 12px;
  line-height: 1.6;
  text-align: center;
}
</style>
