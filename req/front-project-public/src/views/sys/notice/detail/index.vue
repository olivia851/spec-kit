<template>
  <div>
    <notice-detail :id="id" />
  </div>

</template>

<script>
export default {
  name: 'NoticeDetailIndex',
  components: {
  },
  data: function() {
    return {
      id: ''
    }
  },
  created: function() {
    this.id = this.$route.params.id + ''
  },
  methods: {
  }
}
</script>

<style lang="scss" scoped>
</style>

