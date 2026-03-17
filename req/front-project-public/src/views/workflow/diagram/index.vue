<template>
  <div v-if="visible">
    <iframe class="diagram-iframe" :src="url" />
    <task-history-comment
      :workflow-detail-status="$store.getters.allLeafDict.workflow_detail_status"
      :comment-data="commentData"
    />
  </div>
</template>

<script>
import { getInstanceDetail, workflowDetail } from '@/api/task'
export default {
  name: 'Diagram',
  components: {},
  data() {
    return {
      task: {},
      commentData: [],
      url: '',
      visible: false
    }
  },
  created() {
    const instanceId = this.$route.params && this.$route.params.instanceId

    if (instanceId) {
      getInstanceDetail(instanceId).then(res => {
        this.parseInstance(res.data)
      })
    }
  },
  methods: {
    parseInstance(instance) {
      this.visible = true
      this.url =
        process.env.VUE_APP_BASE_API +
        '/workflow-page/diagram?processDefinitionId=' +
        instance.definitionId +
        '&processInstanceId=' +
        instance.id
      workflowDetail(instance.id).then(res => {
        this.commentData = res.data
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.diagram-iframe {
  width: 100%;
  height: 50vh;
  border: 1px solid #dcdfe6;
}
</style>
