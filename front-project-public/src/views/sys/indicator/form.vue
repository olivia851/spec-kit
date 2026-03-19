<template>
  <el-dialog
    :title="title"
    :visible.sync="visible"
    width="700px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="form"
      :model="formData"
      :rules="formRules"
      label-width="120px"
      label-position="right"
    >
      <el-form-item label="指标名称" prop="indicatorName">
        <el-input
          v-model="formData.indicatorName"
          placeholder="请输入指标名称"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="指标编码" prop="indicatorCode">
        <el-input
          v-model="formData.indicatorCode"
          placeholder="请输入指标编码"
          maxlength="50"
          show-word-limit
          :disabled="isEdit"
        >
          <el-button
            slot="append"
            icon="el-icon-check"
            :loading="validating"
            @click="handleValidateCode"
          >验证</el-button>
        </el-input>
      </el-form-item>

      <el-form-item label="所属维度" prop="dimension">
        <el-select v-model="formData.dimension" placeholder="请选择维度" style="width: 100%">
          <el-option label="安全维度" value="SAFETY" />
          <el-option label="稳定维度" value="STABILITY" />
          <el-option label="实用维度" value="PRACTICALITY" />
          <el-option label="好用维度" value="USABILITY" />
          <el-option label="智能维度" value="INTELLIGENCE" />
        </el-select>
      </el-form-item>

      <el-form-item label="指标性质" prop="nature">
        <el-radio-group v-model="formData.nature">
          <el-radio label="positive">正向指标（值越大越好）</el-radio>
          <el-radio label="negative">负向指标（值越小越好）</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item label="权重" prop="weight">
        <el-slider
          v-model="formData.weight"
          :min="0"
          :max="1"
          :step="0.01"
          show-input
          input-size="mini"
        />
        <div class="form-tips">权重范围：0-1，所有指标权重总和应为1.0</div>
      </el-form-item>

      <el-form-item label="计算方式" prop="calculationMethod">
        <el-select v-model="formData.calculationMethod" placeholder="请选择计算方式" style="width: 100%">
          <el-option label="平均值" value="AVERAGE" />
          <el-option label="累加值" value="SUM" />
          <el-option label="最大值" value="MAX" />
          <el-option label="最小值" value="MIN" />
          <el-option label="最新值" value="LATEST" />
        </el-select>
      </el-form-item>

      <el-form-item label="计算公式" prop="formula">
        <el-input
          v-model="formData.formula"
          placeholder="请输入计算公式，例如: 100 - x * 0.5"
        />
        <div class="form-tips">
          <p>公式说明：</p>
          <p>• x 代表归一化后的值（0-100）</p>
          <p>• 支持 +、-、*、/ 四则运算</p>
          <p>• 示例: 100 - x * 0.5（表示得分随x增大而减小）</p>
        </div>
      </el-form-item>

      <el-form-item label="数据来源" prop="dataSource">
        <el-input
          v-model="formData.dataSource"
          placeholder="请输入数据来源说明"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="指标说明" prop="description">
        <el-input
          v-model="formData.description"
          type="textarea"
          placeholder="请输入指标详细说明"
          :rows="3"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="备注" prop="remarks">
        <el-input
          v-model="formData.remarks"
          type="textarea"
          placeholder="请输入备注信息（可选）"
          :rows="2"
          maxlength="200"
          show-word-limit
        />
      </el-form-item>
    </el-form>

    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
    </div>
  </el-dialog>
</template>

<script>
import { createIndicator, updateIndicator, validateIndicatorCode } from '@/api/indicator'

export default {
  name: 'IndicatorForm',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    title: {
      type: String,
      default: '新增指标'
    },
    formData: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      submitting: false,
      validating: false,
      innerFormData: {
        indicatorName: '',
        indicatorCode: '',
        dimension: '',
        nature: 'positive',
        weight: 0.1,
        calculationMethod: 'AVERAGE',
        formula: '',
        dataSource: '',
        description: '',
        remarks: ''
      },
      formRules: {
        indicatorName: [
          { required: true, message: '请输入指标名称', trigger: 'blur' },
          { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
        ],
        indicatorCode: [
          { required: true, message: '请输入指标编码', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' },
          { pattern: /^[A-Z0-9_]+$/, message: '只能包含大写字母、数字和下划线', trigger: 'blur' }
        ],
        dimension: [
          { required: true, message: '请选择所属维度', trigger: 'change' }
        ],
        nature: [
          { required: true, message: '请选择指标性质', trigger: 'change' }
        ],
        weight: [
          { required: true, message: '请设置权重', trigger: 'blur' },
          { type: 'number', min: 0, max: 1, message: '权重必须在0-1之间', trigger: 'blur' }
        ],
        calculationMethod: [
          { required: true, message: '请选择计算方式', trigger: 'change' }
        ],
        dataSource: [
          { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' }
        ],
        description: [
          { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
        ],
        remarks: [
          { max: 200, message: '长度不能超过 200 个字符', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    isEdit() {
      return this.title.includes('编辑') || this.formData?.id
    }
  },
  watch: {
    formData: {
      handler(val) {
        if (val) {
          this.innerFormData = { ...this.innerFormData, ...val }
        } else {
          this.resetForm()
        }
      },
      immediate: true
    },
    visible(val) {
      if (val) {
        this.$nextTick(() => {
          this.$refs.form?.clearValidate()
        })
      }
    }
  },
  methods: {
    resetForm() {
      this.innerFormData = {
        indicatorName: '',
        indicatorCode: '',
        dimension: '',
        nature: 'positive',
        weight: 0.1,
        calculationMethod: 'AVERAGE',
        formula: '',
        dataSource: '',
        description: '',
        remarks: ''
      }
    },
    async handleValidateCode() {
      if (!this.innerFormData.indicatorCode) {
        this.$message.warning('请先输入指标编码')
        return
      }

      this.validating = true
      try {
        const res = await validateIndicatorCode(this.innerFormData.indicatorCode)
        if (res.code === 200) {
          if (res.data) {
            this.$message.success('指标编码可用')
          } else {
            this.$message.error('指标编码已存在')
          }
        } else {
          this.$message.error(res.message || '验证失败')
        }
      } catch (error) {
        this.$message.error('验证失败')
      } finally {
        this.validating = false
      }
    },
    handleClose() {
      this.$emit('update:visible', false)
      this.resetForm()
      this.$refs.form?.clearValidate()
    },
    handleSubmit() {
      this.$refs.form.validate(async(valid) => {
        if (!valid) {
          return
        }

        this.submitting = true
        try {
          let res
          if (this.isEdit) {
            res = await updateIndicator(this.innerFormData.id, this.innerFormData)
          } else {
            res = await createIndicator(this.innerFormData)
          }

          if (res.code === 200) {
            this.$message.success(this.isEdit ? '更新成功' : '创建成功')
            this.$emit('success')
            this.handleClose()
          } else {
            this.$message.error(res.message || '操作失败')
          }
        } catch (error) {
          this.$message.error('操作失败')
        } finally {
          this.submitting = false
        }
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.form-tips {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  margin-top: 5px;
}

.dialog-footer {
  text-align: right;
}
</style>
