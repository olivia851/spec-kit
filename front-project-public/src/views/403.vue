<template>
  <div class="error-wapper">
    <div>
      <img src="@/assets/403_images/403.png" alt="">
    </div>
    <div class="big-blue-text padding-left-20 margin-top-34">您暂无访问权限！</div>
    <div class="gray-text padding-left-20 text-bold">尊敬的用户，您好！</div>
    <div id="remindtext" class="gray-text padding-left-20">您暂时未获得该页面的访问权限，如需访问，请联系管理员。</div>
    <div id="phone" class="contact-text padding-left-20">
      <span> 联系电话：010-59618206</span>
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
.text-bold {
    font-weight: 700;
}
</style>
