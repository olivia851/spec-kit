<template>
  <div
    v-loading="loading"
    :class="{ 'div-loading': loading }"
    element-loading-text="请稍候"
    element-loading-spinner="el-icon-loading"
    element-loading-background="rgba(0, 0, 0, 0.6)"
  >
    <div v-if="todoDetail.taskId">
      <task-detail-head :detail="todoDetail" :show-diagram-direct="true" :comment-data="commentData" />
      <div class="divide-line-10" />
      <component
        :is="rendertpl"
        ref="oneForm"
        :detail="todoDetail"
        page-type="taskInfo"
        :need-show-user-list.sync="showUserList"
        :show-select-sign-user.sync="showSelectSignUser"
        :show-add-button.sync="showAddButton"
        :form-name.sync="formName"
        :form-buttons.sync="formButtons"
        :busi-param.sync="busiParam"
        :approve-component-add.sync="approveComponentAdd"
        :comment-type.sync="commentType"
        @refresh="refresh"
      />
      <div v-if="showHistoryComment" class="divide-line-10" />
      <task-history-comment v-if="showHistoryComment && commentType === 'table'" :detail="todoDetail" show-delete :workflow-detail-status="$store.getters.allLeafDict.workflow_detail_status" :comment-data="commentData" @removeAttachment="getWorkflowDetail" />
      <transfer-step v-if="showHistoryComment && commentType === 'step'" :detail="todoDetail" :transfer-list="commentData" />
      <custom-transfer v-if="showHistoryComment && commentType === 'custom'" :detail="todoDetail" :transfer-list="commentData" />
      <div v-if="(showComment || showFiles) && showTitle" class="divide-line-10" />
      <!-- 审批组件改为可自定义，使用文档参照kb链接：https://kb.chamc.com.cn/x/rDmzAQ -->
      <component
        :is="approveComponent"
        ref="approveComponent"
        :activity="activity"
        :todo-detail="todoDetail"
        :form-name="formName"
        :form-buttons="formButtons"
        :busi-param="busiParam"
        :show-add-button="showAddButton"
        :need-show-user-list="showUserList"
        :show-select-sign-user="showSelectSignUser"
        :rules="rules"
        :show-files="showFiles"
        :show-comment="showComment"
        :show-title="showTitle"
        :show-task-button="showTaskButton"
      />
      <!-- <task-comment v-if="showComment || showFiles" :comment-content="comment" :rules="rules" :show-files="showFiles" :show-comment="showComment" :comment-name.sync="commentName" :activity="activity" :task-id="todoDetail.taskId" />
      <div class="divide-line-10" />
      <task-button :show-add-button="showAddButton" :detail="todoDetail" :need-show-user-list="showUserList" :form-name="formName" :form-buttons="formButtons" :comment-name="commentName" :comment="comment" :busi-param="busiParam" @operate-action="operateAction" /> -->
    </div>
    <div v-else class="div-loading" />
  </div>
</template>

<script>
import { todo, workflowDetail } from '@/api/task'
import { taskMixin } from '@/views/workflow/mixins/task'
import TransferStep from '@/views/workflow/transfer/TransferStep.vue'
import CustomTransfer from '@/views/workflow/transfer/CustomTransfer.vue'
export default {
  name: 'TaskInfo',
  components: {
    TransferStep,
    CustomTransfer
  },
  mixins: [taskMixin],
  data() {
    return {
      id: '',
      formName: {},
      formButtons: [],
      commentName: {},
      todoDetail: {
      },
      showUserList: true,
      showSelectSignUser: true, // 是否需要在下一节点为会签节点时，点击按钮进行会签用户的选择（若为不需要选择会签用户，比如一些节点在表单上已经选择好了会签用户，则可以将此值设置为false）
      activity: {},
      businessKey: '',
      // 流转明细
      commentData: [],
      // 当前审批意见：意见与附件分离，
      comment: {
        comment: '',
        files: []
      },
      files: [],
      busiParam: {},
      rules: {},
      loading: true,
      rendertpl: null,
      showAddButton: true,
      // 0：待办明细加载完成
      // 1：业务表单加载完成
      loadResult: [false, false],
      approveComponentAdd: '/workflow/operateForm/NormalApprove',
      approveComponent: (resolve) => require(['@/views/workflow/operateForm/NormalApprove'], resolve), // 审批组件，这里默认为有附件上传以及意见框的组件，如需替换可在表单页面替换此值，详细见文档
      commentType: 'table'
    }
  },
  watch: {
    approveComponentAdd: function(newVal) {
      this.approveComponent = (resolve) => require([`@/views${newVal}`], resolve)
    }
  },
  created() {
    const id = (this.$route.params && this.$route.params.taskId) || (this.$route.query && this.$route.query.taskId)
    if (id) {
      this.loading = true
      todo(id).then(res => {
        if (res.data.taskId) {
          this.todoDetail = res.data
          const URL = this.todoDetail.pcUrl
          this.rendertpl = (resolve) => require([`@/views/${URL}`], resolve)
          this.activity = this.todoDetail.activity
          const instanceId = this.todoDetail.processInstance.id
          this.businessKey = this.todoDetail.processInstance.businessKey
          return workflowDetail(instanceId)
        } else {
          this.$message({
            message: '无法查询到该待办信息',
            type: 'warning',
            duration: 1000
          })
          throw new Error('无法查询到该待办信息')
        }
      }).then(res => {
        this.changeLoading(0)
        this.commentData.push(...res.data)
      }).catch(err => {
        this.changeLoading(0)
        console.log('err', err)
      })
    }
  },
  mounted() {

  },
  methods: {
    changeLoading(id) {
      this.loadResult[id] = true
      if (this.loadResult.filter(e => e === false).length === 0) {
        this.loading = false
      }
    },
    getWorkflowDetail() {
      workflowDetail(this.todoDetail.processInstance.id).then(res => {
        this.commentData = res.data
      })
    },
    operateAction: function(op, callback) {
      if (typeof this.$refs.oneForm.workflowAction === 'function') {
        this.$refs.oneForm.workflowAction(op).then(res => {
          callback(res)
        })
      } else {
        callback(true)
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.upload-demo{
  background: #ffffff;
  width: 100%;
  padding: 10px;
}
.task-button{
  padding: 10px;
}
.dialog-button {
  padding-top: 10px;
}
.content-title .right-button .icon-button {
  padding: 9px 15px 0 15px;
}
.div-loading
{
  height:calc(100vh);
}

</style>
