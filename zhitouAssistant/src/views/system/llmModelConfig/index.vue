<template>
  <page>
    <list>
      <template #list-action>
        <el-button type="primary" @click="openAdd">新增配置</el-button>
      </template>
      <el-alert
        class="config-tip"
        :title="enabledConfig ? `当前生效：${enabledConfig.name} / ${enabledConfig.model}` : '当前未启用任何模型配置，请先新增并启用一个模型'"
        :type="enabledConfig ? 'success' : 'info'"
        :closable="false"
        description="启用配置后，智能问答、标书智写等所有智能体请求立即使用该通道；同一时间只有一条配置生效，系统不自带默认模型，停用后需要重新启用其他配置。"
        show-icon
      />
      <g-table :data="tableData" :loading="loading">
        <el-table-column label="序号" type="index" align="center" width="60" />
        <el-table-column prop="name" label="配置名称" min-width="130" />
        <el-table-column prop="baseUrl" label="接口地址" min-width="230" show-overflow-tooltip />
        <el-table-column prop="model" label="模型名" min-width="150" show-overflow-tooltip />
        <el-table-column prop="apiKey" label="API Key" min-width="130" />
        <el-table-column prop="temperature" label="温度" align="center" width="80">
          <template #default="{ row }">{{ row.temperature ?? '默认' }}</template>
        </el-table-column>
        <el-table-column prop="maxTokens" label="最大 Token" align="center" width="110">
          <template #default="{ row }">{{ row.maxTokens ?? '默认' }}</template>
        </el-table-column>
        <el-table-column label="状态" align="center" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '已启用' : '未启用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="285" header-align="left">
          <template #default="{ row }">
            <el-link
              :type="row.enabled ? 'warning' : 'primary'"
              :underline="false"
              :loading="switchingId === row.id"
              @click="toggleEnabled(row)"
            >{{ row.enabled ? '停用' : '启用' }}</el-link>
            <el-link
              type="primary"
              :underline="false"
              class="g-m-l-12"
              :loading="testingId === row.id"
              @click="testConnection(row)"
            >测试连接</el-link>
            <el-link type="primary" :underline="false" class="g-m-l-12" @click="openEdit(row)">编辑</el-link>
            <el-link type="danger" :underline="false" class="g-m-l-12" @click="remove(row)">删除</el-link>
          </template>
        </el-table-column>
      </g-table>
    </list>
  </page>

  <el-dialog
    v-model="dialogVisible"
    :title="form.id ? '编辑模型配置' : '新增模型配置'"
    width="720px"
    :close-on-click-modal="false"
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
      <el-form-item label="配置名称" prop="name">
        <el-input v-model="form.name" maxlength="100" placeholder="例如：DeepSeek 生产通道" />
      </el-form-item>
      <el-form-item label="接口地址" prop="baseUrl">
        <el-input v-model="form.baseUrl" placeholder="例如：https://api.deepseek.com 或 http://host:port/v1" />
      </el-form-item>
      <el-form-item label="API Key" prop="apiKey">
        <el-input
          v-model="form.apiKey"
          type="password"
          show-password
          autocomplete="new-password"
          :placeholder="apiKeyPlaceholder"
        />
      </el-form-item>
      <el-form-item label="模型名" prop="model">
        <el-input v-model="form.model" placeholder="例如：deepseek-chat" />
      </el-form-item>
      <el-form-item label="温度" prop="temperature">
        <el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" placeholder="端点默认值" />
        <span class="field-tip">取值范围 0～2，留空使用模型通道默认值；应用级温度配置优先</span>
      </el-form-item>
      <el-form-item label="最大 Token" prop="maxTokens">
        <el-input-number v-model="form.maxTokens" :min="1" :max="200000" :precision="0" :step="512" placeholder="端点默认值" />
        <span class="field-tip">取值范围 1～200000，留空使用模型通道默认值；应用级配置优先</span>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts">
import { computed, defineComponent, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, FormInstance, FormRules } from 'element-plus'
import {
  addModelConfig,
  disableModelConfig,
  editModelConfig,
  enableModelConfig,
  getModelConfigDetail,
  getModelConfigList,
  removeModelConfig,
  testModelConfig,
} from './service/api'

interface ModelConfig {
  id: number
  name: string
  baseUrl: string
  apiKey: string
  model: string
  temperature?: number
  maxTokens?: number
  enabled: boolean
}

export default defineComponent({
  name: 'LlmModelConfig',
  setup() {
    const tableData = ref<ModelConfig[]>([])
    const loading = ref(false)
    const saving = ref(false)
    const testingId = ref<number | null>(null)
    const switchingId = ref<number | null>(null)
    const dialogVisible = ref(false)
    const formRef = ref<FormInstance>()
    const emptyForm = () => ({
      id: undefined as number | undefined,
      name: '',
      baseUrl: '',
      apiKey: '',
      model: '',
      temperature: undefined as number | undefined,
      maxTokens: undefined as number | undefined,
    })
    const form = reactive(emptyForm())

    // 编辑时展示后端返回的脱敏 Key（不落进输入框，留空即不修改）
    const maskedApiKey = ref('')
    const apiKeyPlaceholder = computed(() => {
      if (!form.id) return '请输入 API Key'
      return maskedApiKey.value ? `已保存 ${maskedApiKey.value}，留空则不修改` : '已保存，留空则不修改'
    })

    const enabledConfig = computed(() => tableData.value.find(item => item.enabled))

    const rules: FormRules = {
      name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
      baseUrl: [
        { required: true, message: '请输入接口地址', trigger: 'blur' },
        { pattern: /^https?:\/\//i, message: '接口地址必须以 http:// 或 https:// 开头', trigger: 'blur' },
      ],
      apiKey: [
        {
          validator: (_rule: any, _value: any, callback: any) => {
            // 编辑时留空表示沿用原 Key，仅新增时必填
            if (!form.id && !form.apiKey.trim()) callback(new Error('请输入 API Key'))
            else callback()
          },
          trigger: 'blur',
        },
      ],
      model: [{ required: true, message: '请输入模型名', trigger: 'blur' }],
      temperature: [
        {
          validator: (_rule: any, value: any, callback: any) => {
            if (value === undefined || value === null || value === '') return callback()
            if (value < 0 || value > 2) callback(new Error('温度取值范围为 0～2'))
            else callback()
          },
          trigger: 'blur',
        },
      ],
      maxTokens: [
        {
          validator: (_rule: any, value: any, callback: any) => {
            if (value === undefined || value === null || value === '') return callback()
            if (!Number.isInteger(Number(value))) callback(new Error('最大 Token 必须是整数'))
            else if (Number(value) < 1 || Number(value) > 200000) callback(new Error('最大 Token 取值范围为 1～200000'))
            else callback()
          },
          trigger: 'blur',
        },
      ],
    }

    const getList = async () => {
      loading.value = true
      try {
        const res = await getModelConfigList()
        tableData.value = res.data || []
      } finally {
        loading.value = false
      }
    }

    const openAdd = () => {
      resetForm()
      dialogVisible.value = true
    }

    const openEdit = async (row: ModelConfig) => {
      const res = await getModelConfigDetail(row.id)
      const data = res.data
      maskedApiKey.value = data?.apiKey || ''
      Object.assign(form, emptyForm(), data, {
        apiKey: '',
      })
      dialogVisible.value = true
    }

    const resetForm = () => {
      Object.assign(form, emptyForm())
      maskedApiKey.value = ''
      formRef.value?.clearValidate()
    }

    const submit = async () => {
      const valid = await formRef.value?.validate()
      if (!valid) return
      saving.value = true
      try {
        const data = {
          name: form.name,
          baseUrl: form.baseUrl,
          apiKey: form.apiKey,
          model: form.model,
          temperature: form.temperature,
          maxTokens: form.maxTokens,
        }
        if (form.id) await editModelConfig(form.id, data)
        else await addModelConfig(data)
        ElMessage.success('保存成功')
        dialogVisible.value = false
        await getList()
      } finally {
        saving.value = false
      }
    }

    const toggleEnabled = async (row: ModelConfig) => {
      switchingId.value = row.id
      try {
        if (row.enabled) await disableModelConfig(row.id)
        else await enableModelConfig(row.id)
        ElMessage.success(row.enabled ? '已停用，后续请求使用平台默认配置' : '已启用，后续请求立即使用该模型')
        await getList()
      } finally {
        switchingId.value = null
      }
    }

    const testConnection = async (row: ModelConfig) => {
      testingId.value = row.id
      try {
        const res = await testModelConfig(row.id)
        ElMessage.success(res.data || '连接成功')
      } finally {
        testingId.value = null
      }
    }

    const remove = async (row: ModelConfig) => {
      const tip = row.enabled
        ? '该配置正在启用，删除后智能体请求将没有可用模型，需要先启用其他配置。确定删除吗？'
        : '确定删除该模型配置吗？'
      await ElMessageBox.confirm(tip, '提示', { type: 'warning' })
      await removeModelConfig(row.id)
      ElMessage.success('删除成功')
      await getList()
    }

    onMounted(getList)
    return {
      tableData, loading, saving, testingId, switchingId, dialogVisible, formRef, form, rules,
      maskedApiKey, apiKeyPlaceholder,
      enabledConfig, openAdd, openEdit, resetForm, submit, toggleEnabled, testConnection, remove,
    }
  },
})
</script>

<style lang="scss" scoped>
.config-tip {
  margin-bottom: 16px;
}
.field-tip {
  margin-left: 12px;
  color: #8a9691;
  font-size: 12px;
  line-height: 1.5;
}
.el-textarea + .field-tip {
  display: block;
  margin-left: 0;
  margin-top: 4px;
}
</style>
