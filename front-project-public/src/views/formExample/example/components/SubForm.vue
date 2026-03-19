<!-- eslint-disable vue/no-mutating-props -->
<template>
  <el-form class="inline-form" inline label-width="120px">
    <el-row>
      <el-col :span="6">
        <el-form-item label="项目编号">
          <el-input v-model="subForm.code" />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="项目名称">
          <el-input v-model="subForm.name" />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="项目所属行业">
          <el-input v-model="subForm.job" />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="项目简称">
          <el-input v-model="subForm.shortName" />
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="12">
        <el-form-item label="项目类型">
          <el-input v-model="subForm.projectType" />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="交易类型">
          <el-input v-model="subForm.type" />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="交易类型">
          <el-input v-model="subForm.type" />
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="18">
        <el-form-item label="项目类型">
          <el-input v-model="subForm.projectType" />
        </el-form-item>
      </el-col>
      <el-col :span="6">
        <el-form-item label="交易类型">
          <el-input v-model="subForm.type" />
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="12">
        <el-form-item label="每行2列">
          <el-input v-model="subForm.currencyType" />
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="每行2列">
          <el-input v-model="subForm.size" />
        </el-form-item>
      </el-col>
    </el-row>
    <el-row>
      <el-col :span="24">
        <el-form-item label="备注">
          <el-input v-model="subForm.comment" type="textarea" />
        </el-form-item>
      </el-col>
    </el-row>
  </el-form>
</template>
<script>
export default {
  props: {
    subForm: {
      type: Object,
      default: function() {
        return {}
      }
    }
  }
}
</script>
<style scoped>
.inline-form ::v-deep .el-form-item {
  width: 100%;
}
.inline-form ::v-deep .el-form-item__content {
  width: calc(100% - 120px);
}
.el-form {
  overflow: hidden;
}
</style>
