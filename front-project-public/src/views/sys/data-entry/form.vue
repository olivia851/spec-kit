<template>
  <el-dialog :title="title" :visible.sync="visible" width="600px" @close="handleClose">
    <el-form ref="form" :model="formData" :rules="formRules" label-width="100px">
      <el-form-item label="系统" prop="systemId">
        <el-select v-model="formData.systemId" placeholder="请选择系统" style="width: 100%" @change="handleSystemChange">
          <el-option v-for="system in systemList" :key="system.id" :label="system.systemName" :value="system.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="指标" prop="indicatorId">
        <el-select v-model="formData.indicatorId" placeholder="请选择指标" style="width: 100%" :disabled="!formData.systemId">
          <el-option v-for="indicator in indicatorList" :key="indicator.id" :label="indicator.indicatorName" :value="indicator.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="周期" prop="period">
        <el-date-picker v-model="formData.period" type="month" placeholder="选择周期" format="yyyy-MM" value-format="yyyy-MM" style="width: 100%" />
      </el-form-item>
      <el-form-item label="实际值" prop="actualValue">
        <el-input-number v-model="formData.actualValue" :min="0" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="数据来源" prop="dataSource">
        <el-input v-model="formData.dataSource" placeholder="请输入数据来源" maxlength="100" show-word-limit />
      </el-form-item>
      <el-form-item label="备注" prop="remarks">
        <el-input v-model="formData.remarks" type="textarea" :rows="3" placeholder="请输入备注" maxlength="500" show-word-limit />
      </el-form-item>
    </el-form>
    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { createData, updateData } from '@/api/data'
import { getSystemList } from '@/api/system'
import { getIndicatorList } from '@/api/indicator'

export default {
  name: 'DataForm',
  props: {
    visible: Boolean,
    title: { type: String, default: '添加数据' },
    formData: Object,
    systemList: Array,
    indicatorList: Array
  },
  data() {
    return {
      submitting: false,
      innerFormData: { systemId: '', indicatorId: '', period: '', actualValue: 0, dataSource: '', remarks: '' },
      formRules: {
        systemId: [{ required: true, message: '请选择系统', trigger: 'change' }],
        indicatorId: [{ required: true, message: '请选择指标', trigger: 'change' }],
        period: [{ required: true, message: '请选择周期', trigger: 'change' }],
        actualValue: [{ required: true, message: '请输入实际值', trigger: 'blur' }]
      }
    }
  },
  computed: {
    isEdit() { return this.title.includes('编辑') || this.formData?.id }
  },
  watch: {
    formData: { handler(val) { if (val) this.innerFormData = { ...this.innerFormData, ...val } }, immediate: true }
  },
  methods: {
    handleClose() { this.$emit('update:visible', false); this.$refs.form?.resetFields() },
    handleSystemChange() { this.innerFormData.indicatorId = ''; this.$emit('update:indicatorList', []) },
    handleSubmit() {
      this.$refs.form.validate(async(valid) => {
        if (!valid) return
        this.submitting = true
        try {
          const res = this.isEdit ? await updateData(this.innerFormData.id, this.innerFormData) : await createData(this.innerFormData)
          if (res.code === 200) {
            this.$message.success(this.isEdit ? '更新成功' : '创建成功')
            this.$emit('success'); this.handleClose()
          } else { this.$message.error(res.message || '操作失败') }
        } catch (error) { this.$message.error('操作失败') } finally { this.submitting = false }
      })
    }
  }
}
</script>
