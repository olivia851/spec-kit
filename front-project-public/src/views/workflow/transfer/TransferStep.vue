<template>
  <transfer-detail-step :transfer-list="cusTransferList" :download-url="downloadUrl" />
</template>
<script>
export default {
  props: {
    transferList: {
      type: Array,
      default: function() {
        return []
      }
    },
    downloadUrl: {
      type: String,
      default: '/workFlow/attachmentDownload'
    },
    detail: {
      type: Object,
      default: function() {
        return {}
      }
    }
  },
  data: function() {
    return {
      cusTransferList: []
    }
  },
  watch: {
    transferList: {
      handler: function(newVal) {
        const $this = this
        const tempList = []
        newVal.forEach((transfer) => {
          if ($this.detail.activity && $this.detail.activity.id === transfer.activityId && transfer.operator === $this.$store.getters.userInfo.account) {
            transfer.enableDelete = true
            transfer.enableFileReplace = true
          }
          if (transfer.endTime || !this.containsActivity(tempList, transfer.activityId)) {
            tempList.push(transfer)
          }
        })
        this.cusTransferList = tempList
      },
      immediate: true
    }
  },
  methods: {
    containsActivity: function(list, activityId) {
      const tempList = list.filter(transfer => transfer.activityId === activityId)
      return tempList.length > 0
    }
  }
}
</script>
