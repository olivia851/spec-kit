<template>
  <el-dialog
    :title="title"
    :visible.sync="visible"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <el-form
      ref="form"
      :model="formData"
      :rules="formRules"
      label-width="100px"
      label-position="right"
    >
      <el-form-item label="系统名称" prop="systemName">
        <el-input
          v-model="formData.systemName"
          placeholder="请输入系统名称"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="系统编码" prop="systemCode">
        <el-input
          v-model="formData.systemCode"
          placeholder="请输入系统编码"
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

      <el-form-item label="系统描述" prop="systemDesc">
        <el-input
          v-model="formData.systemDesc"
          type="textarea"
          placeholder="请输入系统描述"
          :rows="3"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="负责人" prop="owner">
        <el-input
          v-model="formData.owner"
          placeholder="请输入负责人姓名"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="负责人邮箱" prop="ownerEmail">
        <el-input
          v-model="formData.ownerEmail"
          placeholder="请输入负责人邮箱"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="formData.status">
          <el-radio label="ACTIVE">启用</el-radio>
          <el-radio label="INACTIVE">停用</el-radio>
        </el-radio-group>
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
import { createSystem, updateSystem, validateSystemCode } from '@/api/system'

export default {
  name: 'SystemForm',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    title: {
      type: String,
      default: '新增系统'
    },
    formData: {
      type: Object,
      default: null
    }
  },
  data() {
    const validateEmail = (rule, value, callback) => {
      if (!value) {
        callback()
        return
      }
      const emailRegex = /^[\w-]+(\.[\w-]+)*@[\w-]+(\.[\w-]+)+$/
      if (!emailRegex.test(value)) {
        callback(new Error('请输入正确的邮箱格式'))
      } else {
        callback()
      }
    }

    return {
      submitting: false,
      validating: false,
      innerFormData: {
        systemName: '',
        systemCode: '',
        systemDesc: '',
        owner: '',
        ownerEmail: '',
        status: 'ACTIVE',
        remarks: ''
      },
      formRules: {
        systemName: [
          { required: true, message: '请输入系统名称', trigger: 'blur' },
          { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
        ],
        systemCode: [
          { required: true, message: '请输入系统编码', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' },
          { pattern: /^[A-Z0-9_]+$/, message: '只能包含大写字母、数字和下划线', trigger: 'blur' }
        ],
        systemDesc: [
          { max: 500, message: '长度不能超过 500 个字符', trigger: 'blur' }
        ],
        owner: [
          { max: 50, message: '长度不能超过 50 个字符', trigger: 'blur' }
        ],
        ownerEmail: [
          { validator: validateEmail, trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择状态', trigger: 'change' }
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
        systemName: '',
        systemCode: '',
        systemDesc: '',
        owner: '',
        ownerEmail: '',
        status: 'ACTIVE',
        remarks: ''
      }
    },
    async handleValidateCode() {
      if (!this.innerFormData.systemCode) {
        this.$message.warning('请先输入系统编码')
        return
      }

      this.validating = true
      try {
        const res = await validateSystemCode(this.innerFormData.systemCode)
        if (res.code === 200) {
          if (res.data) {
            this.$message.success('系统编码可用')
          } else {
            this.$message.error('系统编码已存在')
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
            res = await updateSystem(this.innerFormData.id, this.innerFormData)
          } else {
            res = await createSystem(this.innerFormData)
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
.dialog-footer {
  text-align: right;
}
</style>
