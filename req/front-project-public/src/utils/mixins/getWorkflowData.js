import { todo, workflowDetail, done } from '@/api/task'
export const workflowMixin = {
  data() {
    return {
      todoDetail: {}, // 流程的详细信息，需要业务组自己调用流程接口去查询
      commentData: [], // 流转明细数据
      activity: {}, // 当前节点信息，用于判断流转过程中上传的附件的删除权限
      // 流程的审批意见：意见与附件分离，将用户输入的审批意见和上传附件传递给工作流的数据
      comment: {
        comment: '同意',
        files: []
      },
      // 主要用了调用审批信息组件task-comment的uploadFiles方法，必须得写，否则流程流转无法上传附件
      commentName: {}
    }
  },
  methods: {
    async getTaskDetail(taskId) {
      await todo(taskId).then(res => {
        if (res.data.taskId) {
          this.todoDetail = res.data
          this.activity = this.todoDetail.activity
          return workflowDetail(this.$route.params.instanceId, false)
        } else {
          this.$message({
            message: '无法查询到该待办信息',
            type: 'warning',
            duration: 1000
          })
          throw new Error('无法查询到该待办信息')
        }
      }).then(res => {
        this.commentData = res.data
      }).catch(err => {
        console.log('err', err)
      })
    },

    async getDoneDetail(taskId) {
      await done(taskId).then(res => {
        if (res.data.taskId) {
          this.todoDetail = res.data
          this.activity = this.todoDetail.activity
          return workflowDetail(this.$route.params.instanceId, false)
        } else {
          this.$message({
            message: '无法查询到该待办信息',
            type: 'warning',
            duration: 1000
          })
          throw new Error('无法查询到该待办信息')
        }
      }).then(res => {
        this.commentData = res.data
      }).catch(err => {
        console.log('err', err)
      })
    },

    getWorkflowDetail() {
      workflowDetail(this.todoDetail.processInstance.id, false).then(res => {
        this.commentData = res.data
      })
    },
    operateAction: function(op, callback) {
      if (typeof this.workflowAction === 'function') {
        this.workflowAction(op).then(res => {
          callback(res)
        })
      } else {
        callback(true)
      }
    }
  }
}
