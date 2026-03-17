<template>
  <div class="multi-col-form-div">
    <common-title title="基础表单(多列)_不使用col，自动换行" />
    <el-form ref="multiForm" :model="multiFormData" inline label-width="120px">
      <el-form-item label="项目编号">
        <el-input v-model="multiFormData.code" />
      </el-form-item>
      <el-form-item label="项目名称">
        <el-input v-model="multiFormData.name" />
      </el-form-item>
      <el-form-item label="项目所属行业">
        <el-input v-model="multiFormData.job" />
      </el-form-item>
      <el-form-item label="项目简称">
        <el-input v-model="multiFormData.shortName" />
      </el-form-item>
      <el-form-item label="币别">
        <el-input v-model="multiFormData.currencyType" />
      </el-form-item>
      <el-form-item label="项目规模">
        <el-input v-model="multiFormData.size" />
      </el-form-item>
      <el-form-item label="项目类型">
        <el-input v-model="multiFormData.projectType" />
      </el-form-item>
      <el-form-item label="交易类型">
        <el-input v-model="multiFormData.type" />
      </el-form-item>
      <el-form-item label="项目期限">
        <el-input v-model="multiFormData.endDate" />
      </el-form-item>
    </el-form>
    <common-title title="基础表单(多列)_使用col，每列固定百分比，超过百分比自动换行" />
    <sub-form :sub-form="multiFormData" />
    <div class="dialog-button">
      <common-button type="reset" @click="resetForm">重置</common-button>
      <common-button @click="saveForm">保存</common-button>
    </div>
  </div>
</template>
<script>
import SubForm from './SubForm'
export default {
  components: {
    SubForm
  },
  data: function() {
    return {
      multiFormData: {}
    }
  },
  methods: {
    resetForm: function() {
      this.multiFormData = {}
      this.$refs.multiForm.clearValidate()
    },
    saveForm: function() {
    }
  }
}
</script>
<style scoped>
.el-form {
  overflow: hidden;
}
</style>
