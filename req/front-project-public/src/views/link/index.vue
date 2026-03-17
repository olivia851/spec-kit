<template>
  <div>
    <iframe :src="link" class="linkdiv" />
  </div>
</template>

<script>
export default {
  name: 'Demo',
  components: {
  },
  data() {
    return {
      link: ''
    }
  },
  created: function() {
    if (this.$route.meta.link) {
      this.link = this.$route.meta.link
    }
  },
  mounted() {
  }
}
</script>
<style scoped>
.linkdiv{
  width: 100%;
  height: calc(100vh - 84px);
  border: 1px solid #DCDFE6;
}
</style>
