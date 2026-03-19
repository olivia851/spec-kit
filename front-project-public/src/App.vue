<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      beforeUnload_time: '',
      gap_time: ''
    }
  },
  mounted: function() {
    // 关闭页面操作
    window.addEventListener('beforeunload', e => this.beforeunloadHandler(e))
    window.addEventListener('unload', e => this.unloadHandler(e))
  },
  destroyed: function() {
    window.removeEventListener('beforeunload', e =>
      this.beforeunloadHandler(e)
    )
    window.removeEventListener('unload', e => this.unloadHandler(e))
  },
  methods: {
    async beforeunloadHandler(e) {
      this.beforeUnload_time = new Date().getTime()
    },
    async unloadHandler(e) {
      this.gap_time = new Date().getTime() - this.beforeUnload_time
      // 判断是窗口关闭还是刷新
      if (this.gap_time <= 5) {
        // 窗口关闭
        navigator.sendBeacon(
          window.location.origin + process.env.VUE_APP_BASE_API + '/sys/logout'
        )
      } else {
        // 刷新
        // window.location.reload()
      }
    }
  }
}
</script>
<style>
.dropdown-org {
  margin-top: 20px !important;
}
</style>
