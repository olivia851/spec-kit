<template>
  <div class="multi-level-form">
    <common-title title="多层表单" />
    <el-divider content-position="left">深圳分公司（主办）</el-divider>
    <sub-form :sub-form="shenzhenObj" />
    <el-divider content-position="left">海南分公司</el-divider>
    <sub-form :sub-form="hainanObj" />
    <div class="dialog-button">
      <common-button type="reset">重置</common-button>
      <common-button>保存</common-button>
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
      shenzhenObj: {},
      hainanObj: {}
    }
  }
}
</script>
<style scoped>
.inline-form .el-form-item {
  width: 100%;
}
.el-form {
  overflow: hidden;
}
</style>
