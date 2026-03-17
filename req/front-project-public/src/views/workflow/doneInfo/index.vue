<template>
  <div
    v-loading="loading"
    element-loading-text="请稍候"
    :class="{ 'div-loading': loading }"
    element-loading-spinner="el-icon-loading"
    element-loading-background="rgba(0, 0, 0, 0.6)"
  >
    <task-detail-head :detail="doneDetail" :show-diagram-direct="true" :comment-data="commentData" />
    <div class="divide-line-5" />
    <component :is="rendertpl" ref="oneForm" :detail="doneDetail" page-type="doneInfo" :form-name.sync="formName" @refreshDone="refresh" />
    <template v-if="showHistoryComment">
      <div class="divide-line-5" />
      <task-history-comment :detail="doneDetail" :workflow-detail-status="$store.getters.allLeafDict.workflow_detail_status" :comment-data="commentData" :show-delete="true" />
    </template>

    <template v-if="doneDetail.operations">
      <div v-if="showComment || showFiles" class="divide-line-5" />
      <task-comment v-if="showComment || showFiles" :comment-content="comment" :rules="rules" :show-files="showFiles" :show-comment="showComment" :comment-name.sync="commentName" :activity="activity" :task-id="doneDetail.taskId" />
    </template>
    <div class="divide-line-5" />
    <task-button v-if="showTaskButton" :detail="doneDetail" :form-name="formName" :comment-name="commentName" :comment="comment" @operate-action="operateAction" />
  </div>
</template>

<script>
import { done, workflowDetail } from '@/api/task'
import { taskMixin } from '@/views/workflow/mixins/task'
export default {
  name: 'DoneInfo',
  components: {
  },
  mixins: [taskMixin],
  data() {
    return {
      id: '',
      formName: {},
      commentName: {},
      doneDetail: {
      },
      activity: {},
      businessKey: '',
      commentData: [],
      // 当前审批意见：意见与附件分离，
      comment: {
        comment: '',
        files: []
      },
      loading: true,
      files: [],
      rules: {},
      rendertpl: null,
      loadResult: [false, true]
    }
  },
  created() {
    const id = (this.$route.params && this.$route.params.taskId) || (this.$route.query && this.$route.query.taskId)
    if (id) {
      this.loading = true
      done(id).then(res => {
        if (res.data.taskId) {
          this.doneDetail = res.data
          const URL = this.doneDetail.pcUrl
          this.rendertpl = (resolve) => require([`@/views/${URL}`], resolve)
          const instanceId = this.doneDetail.processInstance.id
          this.businessKey = this.doneDetail.processInstance.businessKey
          return workflowDetail(instanceId)
        } else {
          this.$message({
            message: '无法查询到该已办信息',
            type: 'warning',
            duration: 1000
          })
          throw new Error('无法查询到该已办信息')
        }
      }).then(res => {
        this.changeLoading(0)
        this.commentData = res.data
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
  height:100vh;
}
</style>
