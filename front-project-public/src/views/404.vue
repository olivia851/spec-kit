<template>
  <div class="error-wapper">
    <div>
      <img src="@/assets/404_images/404.png" alt="">
    </div>
    <div class="big-blue-text margin-top-54">别着急，我们正在拼命恢复中…</div>
    <div class="gray-text">尊敬的用户，您好！</div>
    <div class="gray-text">由于系统原因给您造成不便，请联系技术支持协助解决。</div>
    <div class="contact-text" />
    <div class="blue-button">
      <el-button @click.native="sendMessage">返回首页</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Page404',
  computed: {
    message() {
      return 'The webmaster said that you can not enter this page...'
    }
  },
  methods: {
    sendMessage() {
      this.$router.push({ path: '/' })
    }
  }
}
</script>

<style lang="scss" scoped>
.error-wapper {
  display: block;
  width: 420px;
  margin: 80px auto 0px auto;
}
.error-wapper img {
  margin: 0px 0px 0px 15px;
}
.big-blue-text {
  font-size: 30px;
  color: #346dc7;
  text-align: left;
  padding: 4px 0px 18px 0px;
}
.gray-text {
  font-size: 16px;
  color: #303133;
  letter-spacing: 0;
  line-height: 32px;
}
.contact-text {
  font-size: 16px;
  color: #346dc7;
  letter-spacing: 0;
  line-height: 32px;
  padding: 3px 0px 0px 0px;
}
.blue-button {
  margin-top: 30px;
}
.blue-button button {
  font-size: 16px;
  color: #fff;
  background: #2d5fad;
  border: 1px solid #2d5fad;
  border-radius: 4px;
  padding: 9px 25px 9px 25px;
  cursor: pointer;
}
.margin-top-54 {
  margin-top: 34px;
}
</style>
