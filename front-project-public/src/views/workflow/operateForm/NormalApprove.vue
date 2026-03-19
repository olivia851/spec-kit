<!-- 只需要展示审批框以及操作按钮时调用此组件 -->
<template>
  <div class="normal-approve">
    <task-comment v-if="showComment || showFiles" :comment-content="comment" :rules="rules" :show-files="showFiles" :show-comment="showComment" :show-title="showTitle" :comment-name.sync="commentName" :activity="activity" :task-id="todoDetail.taskId" />
    <div class="divide-line-10" />
    <task-button
      v-if="((todoDetail.operations && todoDetail.operations.length > 0) || formButtons.length > 0) && showTaskButton"
      :need-select-sign-user="showSelectSignUser"
      :show-add-button="showAddButton"
      :detail="todoDetail"
      :need-show-user-list="needShowUserList"
      :form-name="formName"
      :form-buttons="formButtons"
      :comment-name="commentName"
      :comment="comment"
      :busi-param="busiParam"
      @operate-action="operateAction"
    />
  </div>
</template>
<script>
export default {
  name: 'NormalApprove',
  props: {
    todoDetail: {
      type: Object,
      required: true
    },
    formName: {
      type: Object,
      default: function() {
        return {}
      }
    },
    formButtons: {
      type: Array,
      default: function() {
        return []
      }
    },
    busiParam: {
      type: Object,
      default: function() {
        return {}
      }
    },
    showAddButton: {
      type: Boolean,
      default: true
    },
    needShowUserList: {
      type: Boolean,
      default: true
    },
    showSelectSignUser: {
      type: Boolean,
      default: true
    },
    activity: {
      type: Object,
      default: function() {
        return {}
      }
    },
    rules: {
      type: Object,
      default: function() {
        return {}
      }
    },
    showFiles: {
      type: Boolean,
      default: true
    },
    showComment: {
      type: Boolean,
      default: true
    },
    showTitle: {
      type: Boolean,
      default: true
    },
    showTaskButton: {
      type: Boolean,
      default: true
    }
  },
  data: function() {
    return {
      commentName: {},
      comment: {
        comment: '',
        files: []
      }
    }
  },
  methods: {
    operateAction: function(op, callback) {
      console.info(this.busiParam)
      if (typeof this.$parent.$refs.oneForm.workflowAction === 'function') {
        this.$parent.$refs.oneForm.workflowAction(op).then(res => {
          callback(res)
        })
      } else {
        callback(true)
      }
    }
  }
}
</script>
