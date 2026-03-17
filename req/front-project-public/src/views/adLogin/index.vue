<template>
  <div class="ad-login">
    <span class="login-text color-white">
      <i class="el-icon-loading" style="font-size:32px" /><br>请稍候</span>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'

export default {
  name: 'AdLogin',
  computed: {
    ...mapGetters([
      'name',
      'roles'
    ])
  },
  mounted() {
    const loading = this.$loading({
      lock: true,
      // text: '请稍候',
      spinner: 'el-icon-loading',
      background: 'rgba(0, 0, 0, 0.6)'
    })
    const userInfo58914 = this.$route.query.userInfo58914
    const redirect = this.$route.query.redirect
    this.$store.dispatch('user/ajaxLogin', userInfo58914).then((res) => {
      if (res === 'OK') {
        loading.close()
        this.$router.push({
          path: redirect || '/dashboard'
          // path: '/dashboard'
        })
      }
    }).catch(err => {
      console.log(err)
      this.$router.push({
        // path: (!!redirect) : redirect ? '/dashboard'
        path: '/login'
      })
    })
  }
}
</script>

<style lang="scss" scoped>
  .ad-login {
    width: 100%;
    height: 100%;
    background: rgba(0,0,0,0.6);
    .login-text {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%,-50%);
      font-size: 14px;
      text-align: center;
      .iconfont {
        display: inline-block;
      }
    }
  }
  .color-white{
    color: white;
  }
</style>
