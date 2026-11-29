<template>
  <page>
    <list>
      <template #list-action>
        <el-button type="primary" @click="openAdd">新增 Embedding 配置</el-button>
      </template>
      <el-alert
        class="config-tip"
        :title="enabledConfig ? `当前生效：${enabledConfig.name} / ${enabledConfig.model}` : '当前未启用 Embedding 模型，知识库无法建立语义索引'"
        :type="enabledConfig ? 'success' : 'info'"
        :closable="false"
        description="通用 OpenAI 兼容 /embeddings 接口；同一时间只能启用一个 Embedding 配置。未配置时文件仍可保存和预览，但不能参与知识库语义检索。"
        show-icon
      />
      <g-table :data="tableData" :loading="loading">
        <el-table-column label="序号" type="index" align="center" width="60" />
        <el-table-column prop="name" label="配置名称" min-width="130" />
        <el-table-column prop="baseUrl" label="接口地址" min-width="230" show-overflow-tooltip />
        <el-table-column prop="model" label="模型名" min-width="160" show-overflow-tooltip />
        <el-table-column prop="dimensions" label="维度" align="center" width="90">
          <template #default="{ row }">{{ row.dimensions ?? '默认' }}</template>
        </el-table-column>
        <el-table-column prop="apiKey" label="API Key" min-width="130" />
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
    :title="form.id ? '编辑 Embedding 配置' : '新增 Embedding 配置'"
    width="680px"
    :close-on-click-modal="false"
    @closed="resetForm"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="120px">
      <el-form-item label="配置名称" prop="name">
        <el-input v-model="form.name" maxlength="100" placeholder="例如：OpenAI Embedding" />
      </el-form-item>
      <el-form-item label="接口地址" prop="baseUrl">
        <el-input v-model="form.baseUrl" placeholder="例如：https://api.openai.com/v1" />
        <span class="field-tip">填 OpenAI 兼容基础地址，系统调用 /embeddings；也支持直接填完整 /embeddings 地址</span>
      </el-form-item>
      <el-form-item label="API Key" prop="apiKey">
        <el-input v-model="form.apiKey" type="password" show-password autocomplete="new-password" :placeholder="apiKeyPlaceholder" />
      </el-form-item>
      <el-form-item label="模型名" prop="model">
        <el-input v-model="form.model" placeholder="例如：text-embedding-3-small / nomic-embed-text" />
      </el-form-item>
      <el-form-item label="向量维度" prop="dimensions">
        <el-input-number v-model="form.dimensions" :min="1" :max="65536" :precision="0" placeholder="服务默认值" />
        <span class="field-tip">可选；留空使用模型服务默认维度</span>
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
  addEmbeddingModelConfig,
  disableEmbeddingModelConfig,
  editEmbeddingModelConfig,
  enableEmbeddingModelConfig,
  getEmbeddingModelConfigDetail,
  getEmbeddingModelConfigList,
  removeEmbeddingModelConfig,
  testEmbeddingModelConfig,
} from './service/embeddingApi'

interface EmbeddingConfig {
  id: number
  name: string
  baseUrl: string
  apiKey: string
  model: string
  dimensions?: number
  enabled: boolean
}

export default defineComponent({
  name: 'EmbeddingModelConfig',
  setup() {
    const tableData = ref<EmbeddingConfig[]>([])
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
      dimensions: undefined as number | undefined,
    })
    const form = reactive(emptyForm())
    const maskedApiKey = ref('')

    const enabledConfig = computed(() => tableData.value.find(item => item.enabled))
    const apiKeyPlaceholder = computed(() => {
      if (!form.id) return '请输入 API Key'
      return maskedApiKey.value ? `已保存 ${maskedApiKey.value}，留空则不修改` : '已保存，留空则不修改'
    })
    const rules: FormRules = {
      name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
      baseUrl: [
        { required: true, message: '请输入接口地址', trigger: 'blur' },
        { pattern: /^https?:\/\//i, message: '接口地址必须以 http:// 或 https:// 开头', trigger: 'blur' },
      ],
      apiKey: [{
        validator: (_rule: any, _value: any, callback: any) => {
          if (!form.id && !form.apiKey.trim()) callback(new Error('请输入 API Key'))
          else callback()
        },
        trigger: 'blur',
      }],
      model: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
    }

    const getList = async () => {
      loading.value = true
      try {
        const res = await getEmbeddingModelConfigList()
        tableData.value = res.data || []
      } finally {
        loading.value = false
      }
    }

    const openAdd = () => {
      resetForm()
      dialogVisible.value = true
    }

    const openEdit = async (row: EmbeddingConfig) => {
      const res = await getEmbeddingModelConfigDetail(row.id)
      const data = res.data
      maskedApiKey.value = data?.apiKey || ''
      Object.assign(form, emptyForm(), data, { apiKey: '' })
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
          dimensions: form.dimensions,
        }
        if (form.id) await editEmbeddingModelConfig(form.id, data)
        else await addEmbeddingModelConfig(data)
        ElMessage.success('保存成功')
        dialogVisible.value = false
        await getList()
      } finally {
        saving.value = false
      }
    }

    const toggleEnabled = async (row: EmbeddingConfig) => {
      switchingId.value = row.id
      try {
        if (row.enabled) await disableEmbeddingModelConfig(row.id)
        else await enableEmbeddingModelConfig(row.id)
        ElMessage.success(row.enabled ? '已停用 Embedding 模型' : '已启用 Embedding 模型')
        await getList()
      } finally {
        switchingId.value = null
      }
    }

    const testConnection = async (row: EmbeddingConfig) => {
      testingId.value = row.id
      try {
        const res = await testEmbeddingModelConfig(row.id)
        ElMessage.success(res.data || '连接成功')
      } finally {
        testingId.value = null
      }
    }

    const remove = async (row: EmbeddingConfig) => {
      const tip = row.enabled
        ? '该 Embedding 配置正在启用，删除后知识库索引将没有可用向量模型。确定删除吗？'
        : '确定删除该 Embedding 配置吗？'
      await ElMessageBox.confirm(tip, '提示', { type: 'warning' })
      await removeEmbeddingModelConfig(row.id)
      ElMessage.success('删除成功')
      await getList()
    }

    onMounted(getList)
    return {
      tableData, loading, saving, testingId, switchingId, dialogVisible, formRef, form, rules,
      maskedApiKey, enabledConfig, apiKeyPlaceholder,
      openAdd, openEdit, resetForm, submit, toggleEnabled, testConnection, remove,
    }
  },
})
</script>

<style lang="scss" scoped>
.config-tip {
  margin-bottom: 16px;
}
.field-tip {
  display: block;
  margin-top: 4px;
  color: #8a9691;
  font-size: 12px;
  line-height: 1.5;
}
</style>
