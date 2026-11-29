<template>
  <div class="activate-page">
    <div class="activate-card">
      <h2 class="title">软件激活</h2>
      <p class="status" :class="{ error: blocked }">{{ statusText }}</p>
      <p class="meta" v-if="metaText">{{ metaText }}</p>

      <div class="field">
        <label>本机机器码</label>
        <el-input :model-value="machineCode" readonly>
          <template #append>
            <el-button @click="copyMachineCode">复制</el-button>
          </template>
        </el-input>
      </div>

      <template v-if="!isDisabled">
        <div class="field">
          <label>{{ activated ? '续期激活码' : '激活码' }}</label>
          <el-input
            v-model="code"
            type="textarea"
            :rows="4"
            resize="none"
            placeholder="请粘贴管理员提供的激活码"
          />
        </div>
        <el-button class="submit" type="primary" :loading="loading" @click="onActivate">{{ buttonText }}</el-button>
      </template>
      <el-button v-if="canEnter" class="submit" type="success" @click="enter">进入系统</el-button>

      <p class="tip">激活后软件与本机绑定，换机请联系管理员重新签发。用户数据仅保存在本机，不会上传。</p>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { loadLicenseStatus, isPersonalMode } from '@/utils/env'

const router = useRouter()
const status = ref(null)
const code = ref('')
const loading = ref(false)

const machineCode = computed(() => (status.value && status.value.machineCode) || '')
const state = computed(() => (status.value && status.value.state) || '')
const activated = computed(() => state.value === 'ACTIVATED')
const blocked = computed(() => ['EXPIRED', 'INVALID'].includes(state.value))
const isDisabled = computed(() => state.value === 'DISABLED')
// 试用期也必须先输入激活码；只有已激活/开发模式才允许进入系统
const canEnter = computed(() => ['ACTIVATED', 'DISABLED'].includes(state.value))
const buttonText = computed(() => (activated.value ? '续期' : '激活'))

const formatDate = (seconds) => {
  if (!seconds) return ''
  const d = new Date(seconds * 1000)
  const p = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${p(d.getMonth() + 1)}-${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`
}

const statusText = computed(() => {
  const s = status.value
  if (!s) return '正在读取授权状态…'
  if (s.message) return s.message
  switch (s.state) {
    case 'DISABLED': return '当前版本无需激活'
    case 'TRIAL': return `试用中，剩余 ${s.trialDaysLeft} 天`
    case 'ACTIVATED': return '已激活'
    case 'EXPIRED': return '试用已到期，请激活'
    default: return '授权无效，请输入激活码'
  }
})

const metaText = computed(() => {
  const s = status.value
  if (!s) return ''
  if (s.state === 'TRIAL') {
    return `试用剩余 ${s.trialDaysLeft} 天。到期后将不能使用，如需继续使用请联系管理员获取激活码。`
  }
  if (s.state === 'ACTIVATED') {
    if (s.expireAt) return `到期时间：${formatDate(s.expireAt)}。到期后将不能使用，如需续期请联系管理员。`
    return '永久授权。'
  }
  if (s.state === 'EXPIRED') {
    return '试用已结束，软件已停用；数据已保留，激活后可继续使用。请联系管理员获取激活码。'
  }
  if (s.state === 'INVALID') {
    return '授权无效，请联系管理员重新签发。'
  }
  return ''
})

const refresh = async (force = false) => {
  status.value = await loadLicenseStatus(force)
}

const onActivate = async () => {
  if (!code.value.trim()) {
    ElMessage.warning('请粘贴激活码')
    return
  }
  const wasActivated = activated.value
  loading.value = true
  try {
    const res = await request({ url: '/app/license/activate', method: 'post', data: { code: code.value.trim() } })
    const data = res && res.data
    status.value = data
    if (data && data.state === 'ACTIVATED') {
      ElMessage.success(wasActivated ? '续期成功' : '激活成功')
      await loadLicenseStatus(true)
      code.value = ''
      if (!wasActivated) {
        if (isPersonalMode.value) {
          sessionStorage.setItem('licenseEntryAcknowledged', '1')
        }
        router.replace(isPersonalMode.value ? '/aiDoc/myFiles' : '/login')
      }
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

// 个人版：直接进业务页，守卫会自动登录；企业版仍走登录页
const enter = () => {
  if (isPersonalMode.value) {
    sessionStorage.setItem('licenseEntryAcknowledged', '1')
  }
  router.replace(isPersonalMode.value ? '/aiDoc/myFiles' : '/login')
}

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
  box-shadow: 0 12px 40px 0 rgba(0, 120, 90, 0.12);
}
.title {
  margin: 0 0 8px;
  font-size: 22px;
  color: #1f2d2a;
  text-align: center;
}
.status {
  margin: 0 0 6px;
  text-align: center;
  color: #4a5a56;
  font-size: 14px;
}
.status.error {
  color: #d9534f;
}
.meta {
  margin: 0 0 22px;
  text-align: center;
  color: #8a9a96;
  font-size: 12px;
  line-height: 1.6;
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
  display: flex;
  width: 100%;
  margin: 6px 0 0;
  box-sizing: border-box;
}
/* Element Plus 默认给相邻按钮加 margin-left，两个 100% 宽的按钮会因此错位 */
.submit + .submit {
  margin: 10px 0 0;
}
.tip {
  margin: 18px 0 0;
  color: #8a9a96;
  font-size: 12px;
  line-height: 1.6;
  text-align: center;
}
</style>
