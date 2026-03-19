<template>
  <div class="form-example">
    <el-tabs v-model="activeName">
      <el-tab-pane label="单列表单样例" name="singleColForm">
        <single-col-form />
      </el-tab-pane>
      <el-tab-pane label="多列表单样例" name="multiColForm">
        <multi-col-form />
      </el-tab-pane>
      <el-tab-pane label="多层表单样例" name="multiLevelForm">
        <multi-level-form />
      </el-tab-pane>
      <el-tab-pane label="选人工具样例" name="userSelector">
        <user-selector-page />
      </el-tab-pane>
      <el-tab-pane label="公共组件使用样例" name="commonComponent">
        <common-component ref="commonComp" />
      </el-tab-pane>
      <el-tab-pane label="业务系统相关表单" name="businessComponent">
        <business-component />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
<script>
import SingleColForm from './components/SingleColForm'
import MultiColForm from './components/MultiColForm'
import MultiLevelForm from './components/MultiLevelForm'
import UserSelectorPage from './components/UserSelectorPage'
import CommonComponent from './components/CommonComponentExample'
import BusinessComponent from './components/BusinessComponent'
export default {
  name: 'FormModulePage',
  components: {
    SingleColForm,
    MultiColForm,
    MultiLevelForm,
    UserSelectorPage,
    CommonComponent,
    BusinessComponent
  },
  data: function() {
    return {
      activeName: 'singleColForm'
    }
  },
  watch: {
    activeName: function(newVal) {
      if (newVal === 'commonComponent') {
        this.$nextTick(() => {
          this.$refs.commonComp.$refs.dynamicAnchor.initPosition()
        })
      }
    }
  }
}
</script>
<style scoped>
.form-example {
  margin: 5px 15px;
  background: #ffffff;
}
.form-example ::v-deep .el-tabs__content {
  overflow: auto;
}
.el-form {
  overflow: hidden;
}
</style>
<style lang="scss" scoped>
.el-input__inner {
  border-radius: 0;
}
.el-select {
  width: 100%;
}
.el-date-editor.el-input {
  width: 100%;
}
.form-bottom-button {
  text-align: center;
}
.inline-form ::v-deep .el-form-item {
  width: 100%;
}
.inline-form ::v-deep .el-form-item__content {
  width: calc(100% - 120px);
}
</style>
