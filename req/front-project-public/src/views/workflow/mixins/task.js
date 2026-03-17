// 待办已办页
// 表单详情的callback
// 历史审批意见
// 审批信息的显示
export const taskMixin = {
  data() {
    return {
      showHistoryComment: true,
      showFiles: false,
      showComment: true,
      // 默认显示按钮
      showTaskButton: true,
      showTitle: true
    }
  },
  methods: {
    incommingFirst(oldVal, newVal) {
      return (newVal !== null && newVal !== undefined) ? newVal : oldVal
    },
    refresh(args = {}) {
      this.changeLoading(1)
      const self = this
      const { taskCommentRules, showFiles, busiParam, showComment, showHistoryComment, showTitle, showTaskButton } = args
      self.rules = self.incommingFirst(self.rules, taskCommentRules)
      self.showFiles = self.incommingFirst(self.showFiles, showFiles)
      self.showTitle = self.incommingFirst(self.showTitle, showTitle)
      self.showComment = self.incommingFirst(self.showComment, showComment)
      self.busiParam = self.incommingFirst(self.busiParam, busiParam)
      self.showHistoryComment = self.incommingFirst(self.showHistoryComment, showHistoryComment)
      self.showTaskButton = self.incommingFirst(self.showTaskButton, showTaskButton)
    }
  }
}
