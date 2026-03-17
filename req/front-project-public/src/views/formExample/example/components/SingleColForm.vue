<template>
  <div class="single-col-form-div">
    <common-title title="基础表单（单列）" />
    <common-form-title>
      <template #leftSlot>
        <span>单位：元</span>
      </template>
      <template #rightSlot> <i class="iconfont ic-bangzhu-yuan-l1" /><span>帮助说明与使用问题</span> </template>
    </common-form-title>
    <el-form ref="singleForm" :model="singleFormData" class="single-col-form" label-width="120px">
      <el-form-item label="项目编号">
        <el-input v-model="singleFormData.code" />
      </el-form-item>
      <el-form-item label="项目名称">
        <el-input v-model="singleFormData.name" />
      </el-form-item>
      <el-form-item
        label="项目简称"
        required
        prop="shortName"
        :rules="[{ required: true, message: '请输入项目简称', trigger: 'blur' }]"
      >
        <el-input v-model="singleFormData.shortName" />
      </el-form-item>
      <el-form-item
        label="项目类型"
        required
        prop="type"
        :rules="[{ required: true, message: '请选择项目类型', trigger: 'change' }]"
      >
        <el-select v-model="singleFormData.type" />
      </el-form-item>
      <el-form-item
        label="币别"
        required
        prop="currencyType"
        :rules="[{ required: true, message: '请选择币种', trigger: 'change' }]"
      >
        <el-select v-model="singleFormData.currencyType" />
      </el-form-item>
      <el-form-item label="项目所属行业">
        <el-input v-model="singleFormData.job" />
      </el-form-item>
      <el-form-item label="是否联合投放">
        <el-input v-model="singleFormData.isJoin" />
      </el-form-item>
      <el-form-item label="批复日期">
        <el-date-picker v-model="singleFormData.date" type="date" placeholder="选择日期" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="singleFormData.comment" type="textarea" />
      </el-form-item>
    </el-form>
    <div class="dialog-button">
      <common-button type="reset" @click="resetForm">重置</common-button>
      <common-button @click="saveForm">保存</common-button>
    </div>
  </div>
</template>
<script>
export default {
  data: function() {
    return {
      singleFormData: {
        currencyType: '',
        type: '',
        shortName: ''
      }
    }
  },
  methods: {
    resetForm: function() {
      // 如果不是所有字段均初始化，需如下执行
      // this.$refs.singleForm.clearValidate()
      // this.singleFormData = {}
      // 如果所有字段均初始化，可以如下执行
      this.$refs.singleForm.resetFields()
    },
    saveForm: function() {
      this.$refs.singleForm.validate(valid => {
        if (valid) {
          console.info('校验通过')
          // TODO: 添加保存代码
        } else {
          console.info('校验失败')
          return false
        }
      })
    }
  }
}
</script>
<style scoped>
.single-col-form {
  width: 50%;
  margin: 0 auto;
}
.el-select {
  width: 100%;
}
.el-date-editor.el-input,
.el-date-editor.el-input__inner {
  width: 100%;
}
</style>
