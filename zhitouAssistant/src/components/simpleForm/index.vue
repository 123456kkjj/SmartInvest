<template>
  <div class="main-form">
    <el-form :inline="true" :model="formData" :rules="rulesRef" ref="formRef" :label-width="labelWidth"
      :label-position="labelPosition" @submit.prevent>
      <template v-for="(item, index) in formatForm" :key="index">
        <el-form-item :label="item.label" :prop="item.prop" v-if="item.type !='hide'"
          :style="{width:item.width||'100%'}">
          <!-- 自定义标题 -->
          <template #label v-if="item.type == 'rowTitle'">
            <div class="custom-label"> <i>|</i>{{item.label}}</div>
          </template>
          <!-- input输入框 -->
          <el-input v-model="formData[item.prop]" :placeholder="item.placeholder || '请输入'" v-if="item.type == 'input'"
            :maxlength="item.maxLength?item.maxLength:100" @keyup.enter="keyEnter(item)" :disabled="item.disabled || isView"/>
          
          <!-- inputTag -->
          <el-input-tag v-else-if="item.type == 'inputTag'" v-model="formData[item.prop]" :placeholder="item.placeholder || '请输入'" :disabled="item.disabled || isView" v-bind="item" />

          <!-- input输入框 -->
          <el-input-number v-model="formData[item.prop]" :placeholder="item.placeholder || '请输入'" :max="item.max?item.max:999999999" :min="item.min<1?item.min:1"
            v-else-if="item.type == 'inputNumber'" :disabled="isView" />


          <g-rich-text v-model:data="formData[item.prop]" :placeholder="item.placeholder || '请输入'" :min="1" :max="999999"
            v-else-if="item.type == 'richText'" :disabled="isView" v-bind="item" />

          <gEditorTinymce v-else-if="item.type == 'editorTinymce'" v-model="formData[item.prop]" :placeholder="item.placeholder || '请输入'" :disabled="item.disabled || isView" :config="item.props" :height="item.height || 650"  v-bind="item"  />

          <!-- input多项输入框 -->
          <template v-else-if="item.type == 'inputArr'">
            <el-button @click="addInputArr(item.prop)">添加</el-button>
            <el-button @click="item.onSuffixBtnClick" v-if="item.suffixBtn">{{ item.suffixBtnTitle }}</el-button>
            <div class="g-flex w-full g-m-t-8" v-for="(inputItem, inputIndex) in formData[item.prop]" :key="inputIndex">
              <el-input class="" v-model="formData[item.prop][inputIndex]" :placeholder="item.placeholder || '请输入'"
                :maxlength="item.maxLength ? item.maxLength : 100" v-bind="$attrs">
                <template v-if="item.suffix" #append>
                  {{ item.suffix }}
                </template>
              </el-input>
              <el-icon class="close-input" @click="reduceInputArr(item.prop, inputIndex)">
                <CircleClose />
              </el-icon>
            </div>
          </template>


          <!-- 密码 -->
          <el-input v-model="formData[item.prop]" :placeholder="item.placeholder || '请输入'"
            v-else-if="item.type == 'password'" type="password" :disabled="item.disabled || isView" show-password />
          <!-- 日期选择器 -->
          <el-date-picker v-else-if="item.type == 'date-picker'" type="daterange" :disabled="item.disabled || isView"
            v-model="formData[item.prop]" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"
            unlink-panels value-format="YYYY-MM-DD" class="form-basic-width100">
          </el-date-picker>
          <!-- 日期时间选择器 -->
          <el-date-picker v-else-if="item.type == 'date-time-range'" type="datetimerange"
            :disabled="item.disabled || isView" v-model="formData[item.prop]" range-separator="至"
            start-placeholder="开始时间" end-placeholder="结束时间" unlink-panels value-format="YYYY-MM-DD HH:mm:ss"
            class="form-basic-width100">
          </el-date-picker>

          <!-- 日期时间选择器 -->
          <el-date-picker v-else-if="item.type == 'datetime'" v-model="formData[item.prop]" type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss" :disabled="item.disabled || isView" placeholder="请选择时间"
            :default-time="item.defaultTime" />
          <!-- 下拉框 -->

          <el-select v-model="formData[item.prop]" :placeholder="item.placeholder || '请选择'" clearable filterable
            :multiple="item.multiple" collapse-tags collapse-tags-tooltip v-else-if="item.type == 'select'"
            :disabled="item.disabled || isView" @change="handleSelect(formData[item.prop],item.prop, formData)">

            <template v-if="item.options?.length > 0">
              <el-option :label="oItem.label" :value="item.valueType == 'int'?Number(oItem.value):oItem.value" :disabled="oItem.disabled || isView" v-for="oItem in item.options" :key="oItem"></el-option>
            </template>

            <el-option :label="itemSub.label" :value="item.valueType == 'int'?Number(itemSub.value):itemSub.value" v-for="(itemSub, indexSub) in dicStore[item.dict]" :key="indexSub" :disabled="itemSub.disabled || isView" v-else></el-option>
          </el-select>
          <!-- 下拉树 -->
          <div v-else-if="item.type == 'tree' && dicStore[item.dict]" style="width: 100%;">
            <el-tree-select v-model="formData[item.prop]" :node-key="item.nodeKey || item.id"
              :props="item.defaultProps || { children: 'children', label: 'label' }" placeholder="请选择"
              :data="dicStore[item.dict]" :disabled="item.disabled || isView" filterable clearable default-expand-all
              check-strictly />
          </div>
          <el-cascader v-else-if="item.type == 'cascader'" v-model="formData[item.prop]" style="width: 100%;" clearable :options="item.options" :props="item.props" v-bind="item"/>
          <!-- 单选框 -->
          <el-radio-group v-model="formData[item.prop]" v-else-if="item.type == 'radio' && dicStore && item.dict"
            @change="handleSelect(formData[item.prop],item.prop, formData)" :disabled="item.disabled || isView">
            <el-radio :label="item.valueType == 'int'?Number(itemSub.value):itemSub.value"
              v-for="(itemSub, indexSub) in dicStore[item.dict]" :key="indexSub" :disabled="isView">{{ itemSub.label
              }}</el-radio>
          </el-radio-group>
          <!-- 复选框 -->
          <!-- <el-checkbox-group v-model="formData[item.prop]" v-else-if="item.type == 'checkbox' && dicStore && item.dict"
          :disabled="item.disabled || isView">
          <el-checkbox :label="itemSub.value" v-for="(itemSub, indexSub) in dicStore[item.dict]" :key="indexSub"
            :disabled="itemSub.disabled">{{ itemSub.label }}</el-checkbox>
        </el-checkbox-group> -->

          <template v-else-if="item.type == 'checkbox' && dicStore && (item.dict || item.options)">
            <div>
              <g-checkbox :dict="item.dict" v-model:data="formData[item.prop]" :disabled="item.disabled || isView"
                :options="item.options" v-bind="item" />
            </div>
          </template>

          <template v-else-if="item.type == 'custom-checkbox' && dicStore && (item.dict || item.options)">
            <div class="w-full">
              <g-custom-checkbox :dict="item.dict" :options="item.options" :disabled="item.disabled || isView"
                v-model:data="formData[item.prop]" v-bind="item"></g-custom-checkbox>
            </div>
          </template>

          <template v-else-if="item.type == 'picture-checkbox' && dicStore && (item.dict || item.options)">
            <div class="w-full">
              <g-picture-checkbox :dict="item.dict" :options="item.options" :disabled="item.disabled || isView"
                v-model:data="formData[item.prop]" @zoomInCallback="item.zoomInCallback" v-bind="item"></g-picture-checkbox>
            </div>
          </template>

          <template v-else-if="item.type == 'line-checkbox' && dicStore && (item.dict || item.options)">
            <div class="w-full">
              <g-line-checkbox :dict="item.dict" :options="item.options" :disabled="item.disabled || isView"
                v-model:data="formData[item.prop]" v-bind="item"></g-line-checkbox>
            </div>
          </template>

          <!-- 图标选择器 -->
          <gIconSelect v-model="formData[item.prop]" :disabled="item.disabled || isView" v-bind="item"
            v-else-if="item.type === 'iconSelect'" />

          <!-- 图片上传 -->
          <gAvatarUpload v-else-if="item.type === 'avatarUpload'" btnName="上传文件" v-bind="item"
            v-model:url="formData[item.prop]" />

<!-- 
          <gBtnUpload  btnName="上传文件" v-bind="item"
            v-model:url="formData[item.prop]" /> -->

            <!-- @fileChange="fileChange" @callback="uploadFileCB" -->
          <gAnalysisUpload v-else-if="item.type === 'analysisUpload'" v-model:data="formData[item.prop]" v-bind="item"></gAnalysisUpload>

          <el-divider v-else-if="item.type === 'divider'" />

          <!-- 多行文本 -->
          <div v-else-if="item.type == 'textarea'" style="width:100%">
            <el-input type="textarea" :disabled="item.disabled || isView" :rows="item.rows || 2 "
              :placeholder="item.placeholder || '请输入内容 '" v-model="formData[item.prop]"
              :maxlength="item.maxLength?item.maxLength:255" v-bind="item"  @keyup.enter="keyEnter(item)">
            </el-input>
          </div>
          <el-color-picker v-else-if="item.type == 'color-picker'" v-model="formData[item.prop]"
            :disabled="item.disabled" />
          <!-- 开关 -->
          <el-switch v-else-if="item.type == 'switch'" v-model="formData[item.prop]" class="ml-2" v-bind="item" />
          <span v-else-if="item.type == 'text' || item.disabled || isView" class="font-over">
            <!-- <i v-if="item.dict && !item.isTree">{{dictfilter(item.dict,formData[item.prop])}}</i>
          <i v-else :title="formData[item.prop]">{{formData[item.prop]}}</i> -->
            <i v-if="item.isTree">{{ formData[item.parlabel] }}</i>
            <i v-else-if="item.dict">{{dictfilter(item.dict,formData[item.prop]) || '--'}}</i>
            <i v-else :title="formData[item.prop]">{{formData[item.prop] || '--'}}</i>
          </span>

          <div class="tips" v-if="item.tips">{{ item.tips }}</div>

        </el-form-item>
      </template>
      <slot></slot>
      <el-form-item style="width: 100%;margin-top: 20px;" v-if="!isView && submitBtn">
        <slot name="bottom">
          <div class="g-text-center" style="width: 100%;">
            <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
              保存
            </el-button>
            <el-button @click="cancel">
              取消
            </el-button>
          </div>
        </slot>

      </el-form-item>
    </el-form>
  </div>
</template>
<script lang="ts">
import { defineComponent, PropType, reactive, watch, ref, onMounted } from "vue";
import { ElForm, ElMessage } from "element-plus"
import store from '@/store';
import { FormItem } from './data'
import {deepCopy, dictfilter} from '@/utils/index'
import { computed } from "@vue/reactivity";
import { camelCase } from "lodash";
export default defineComponent({
  name: 'simpleForm',
  props: {
    inline: {
      type: Boolean,
      default: false
    },
    dictList: {
      type: Object
    },
    data: {
      type: Object,
      default: () => { return {} }
    },
    form: {                                 /** 表格数据 */
      type: Object as PropType<FormItem[]>
    },
    rulesRef: {                             /** 对应规则 */
      type: Object
    },
    labelPosition: {                        /** 标签的位置 */
      type: String as PropType<'right' | 'top' | 'left'>,
      default: 'right'
    },
    labelWidth: {                           /** 标签文字大小 */
      type: String,
      default: '100px'
    },
    submitLoading: {                           /** 表单后端请求接口 */
      type: Boolean,
      default: false
    },
    submit: {
      type: Function,
    },
    submitBtn: {
      type: Boolean,
      default: true
    },
    isView: {
      type: Boolean,
      default: false
    },
    keyEnterSubmit:{ type: Function },
    onCancel: { type: Function },
    changeSelect: { type: Function },
  },
  setup(prop, { emit }) {
    onMounted(() => {
      formatData();
    })
    const dicStore = computed<any>(() => {
      return store.state.dict
    })
    watch(()=>prop.isView,(val)=>{
      formatData()
    })
    watch(()=>prop.form,(val)=>{
      formatData()
    },
    {deep:true}
    )
    watch(()=>prop.data,(val)=>{
      formatData()
    },
    {deep:true}
    )
    /** 根据data, form 传过来的值，转换成一个 formData */
    let formData = reactive<{ [key: string]: any }>({})
    let formatForm = ref<any>({})
    watch(() => formData, (val) => {
      // 返回表单内完整的字段
      const d = { ...prop.data, ...val }
      const diff = JSON.stringify(d) !== JSON.stringify(prop.data)
      if (diff) {
        emit('update:data', d)
      }
    }, { deep: true })
    const handleSelect = (val?:any,prop?:string, formData?:any)=>{
      emit('changeSelect',{val:val,prop:prop, formData: formData})
    }
    const keyEnter = (item) => {
      if (item.iskeyup) {
        emit('keyEnterSubmit')
      }
    }
    const formatData = () => {
      resetFields();
      let data = prop.data;
      formatForm.value = deepCopy(prop.form)
      if (formatForm.value && formatForm.value.length > 0) {
        if (prop.data.value && prop.data.value.constructor === Object) {
          /** 传过来动态值 */
          data = prop.data.value
        }
        formatForm.value.forEach((item: FormItem) => {
          if (typeof (data[item.prop]) == "undefined") 
            formData[item.prop] = data[item.prop];
          else if ((data[item.prop] === null)) { 
            formData[item.prop] = ''; 
          }
          else if (item.type == 'tree') {
            let id = parseInt(data[item.prop])
            formData[item.prop] = id;
            formData[item.parlabel] = data[item.parlabel];
          }
          if (item.value) {
            formData[item.prop] = item.value
          }
          if (prop.isView || item.disabled) {
            formData[item.prop] = data[item.prop]
            if (item.type != 'hide') {
                item.type = 'text'
            }
          }
          else {
            formData[item.prop] = data[item.prop]
          }
        })
      }
    }
    watch(prop, () => {
      let data = prop.data;
      if (prop.data.value && prop.data.value.constructor === Object) {
        /** 传过来动态值 */
        data = prop.data.value
      }
      if (data.id !== formData.id) formatData();
    })

    watch(() => formData, (val) => {
            // 返回表单内完整的字段
            const d = { ...prop.data, ...val };
            const diff = JSON.stringify(d) !== JSON.stringify(prop.data);
            if (diff) {
                emit('update:data', d);
            }
        }, { deep: true });

    
    // 增加inputArr的个数
    const addInputArr = (prop) => {
      const originData = formData[prop]
      if (!originData) {
        formData[prop] = []
      }
      formData[prop].push('')
    }
    // 减少inputArr的个数
    const reduceInputArr = (prop, index) => {
      formData[prop].splice(index, 1)
    }

    // form
    const formRef = ref<typeof ElForm>()
    // 重置
    const resetFields = () => {
      formRef.value?.resetFields();
    }
    const validate = (cb?) => {
      return new Promise((resolve) => {
        formRef.value?.validate((valid => {
          cb && cb(valid)
        }))
      })
    }
    // 提交
    const handleSubmit = async () => {
      const valid: boolean | undefined =  await formRef.value?.validate()
      if (valid === true) {
        await prop.submit(formData)
      }
    };
    const cancel = () => {
      emit('onCancel')
    }
    return {
      formData,
      handleSubmit,
      resetFields,
      formRef,
      cancel,
      dicStore,
      formatForm,
      dictfilter,
      handleSelect,
      validate,
      addInputArr,
      reduceInputArr,
      keyEnter
    }

  }
})
</script>
<style lang="scss" scoped >
.main-form {
  .el-form-item {
    margin: 8px 0 8px 0;
    width: 45%;
    // min-width: 300px;

  }

  .el-form-item__label {
    font-size: 15px;
    font-family: PingFang SC-Medium, PingFang SC;
    font-weight: 500;
    color: rgba(0, 0, 0, 0.8500);
    .custom-label{
      color: #343636;
      i{
        font-size: 16px;
        font-weight: bold;
        color: #3f9ce7;
        margin-right: 8px;
      }
    }
  }
    .el-input {
        height: 32px;
        font-size: 15px;
        font-family: PingFang SC-Medium, PingFang SC;
        font-weight: 500;
        border-radius: 2px 2px 2px 2px !important;

    }

    .el-input__wrapper {
        color: rgba(0, 0, 0, 0.4500);
        padding: 6px 6px 6px 16px;
    }
}

.close-input {
  padding: 0 8px 0 16px;
  cursor: pointer;
}
.tips {
  color: rgba(144, 147, 153, 0.8);
}
</style>