<template>
  <div class="common-component-div">
    <common-button @click="multiType = 'single'; selectType = 'user'; dialogTitle = '选择人员（单选）'; dialogVisible = true;">打开单选选人工具</common-button>
    <common-button @click="multiType = 'multi'; selectType = 'user'; dialogTitle = '选择人员（多选）'; dialogVisible = true;">打开多选选人工具</common-button>
    <common-button @click="multiType = 'single'; selectType = 'org'; dialogTitle = '选择机构（单选）'; dialogVisible = true;">打开单选机构工具</common-button>
    <common-button @click="multiType = 'multi'; selectType = 'org'; dialogTitle = '选择机构（多选）'; dialogVisible = true;">打开多选机构工具</common-button>
    <el-dialog :close-on-click-modal="false" :visible.sync="dialogVisible" width="70%" top="3vh" :title="dialogTitle" @closed="consoleResult">
      <user-selector v-if="dialogVisible" :visible.sync="dialogVisible" :result-list.sync="selectedList" :select-type="selectType" :multi-type="multiType" check-org-or-dept="Dept" />
    </el-dialog>
  </div>
</template>
<script>
export default {
  data: function() {
    return {
      dialogVisible: false,
      selectedList: [],
      selectType: 'user',
      multiType: 'multi',
      dialogTitle: '选择人员'
    }
  },
  methods: {
    consoleResult: function() {
      console.info(this.selectedList)
    }
  }
}
</script>
