<template>
  <div class="login-container">
    <el-form
      ref="loginForm"
      :model="loginForm"
      :rules="loginRules"
      class="login-form"
      auto-complete="on"
      label-position="left"
    >
      <div class="title-container">
        <div class="logo-img"><img src="@/assets/ic-logo-rw-wb.png"></div>
        <span class="title">{{ title }}</span>
      </div>
      <el-form-item prop="email">
        <i class="icon iconfont ic-yonghu-l" />
        <el-input
          ref="email"
          v-model="loginForm.email"
          placeholder="请输入用户名"
          name="email"
          type="text"
          tabindex="1"
          auto-complete="on"
        />
      </el-form-item>
      <el-form-item prop="password">
        <i class="icon iconfont ic-mima-l" />
        <el-input
          :key="passwordType"
          ref="password"
          v-model="loginForm.password"
          :type="passwordType"
          placeholder="请输入密码"
          name="password"
          tabindex="2"
          auto-complete="on"
          @keyup.enter.native="handleLogin"
        />
        <span class="show-pwd" @click="showPwd">
          <i class="icon iconfont" :class="passwordType === 'password' ? 'ic-bukejian-l' : 'ic-kejian-l'" />
        </span>
      </el-form-item>
      <el-form-item prop="validateCode">
        <div class="verification">
          <el-input
            ref="validateCode"
            v-model="loginForm.validateCode"
            style="width: 200px"
            placeholder="请输入验证码"
          />
          <img :src="verificationImg" alt="" @click="acquireVerification">
        </div>
      </el-form-item>
      <div class="other-button login-button-div">
        <el-button
          :loading="loading"
          type="text"
          class="login-button-text"
          style="width: 50%"
          @click.native.prevent="registry"
        >用户注册</el-button>
        <el-button
          :loading="loading"
          type="primary"
          class="login-button"
          style="width: 50%"
          @click.native.prevent="handleLogin"
        >登 录</el-button>
      </div>
      <div class="other-button">
        <el-button
          :loading="loading"
          class="login-button login-button-ydl"
          type="success"
          @click.native.prevent="handleSSOLogin"
        >域登录</el-button>
      </div>
    </el-form>
    <el-dialog title="用户注册" :visible.sync="showReg" :close-on-click-modal="false" width="30%">
      <registry-management v-if="showReg" :visible.sync="showReg" />
    </el-dialog>
  </div>
</template>

<script>
import { ssoLogin } from '@/utils/login'
import { getImg } from '@/utils/login'

export default {
  name: 'Login',
  data() {
    const validateUsername = (rule, value, callback) => {
      if (value.length < 1) {
        callback(new Error('请输入用户名'))
      } else {
        callback()
      }
    }
    const validatePassword = (rule, value, callback) => {
      if (value.length < 1) {
        callback(new Error('请输入密码'))
      } else {
        callback()
      }
    }
    return {
      loginForm: {
        email: 'admin',
        password: 'admin',
        validateCode: ''
      },
      loginRules: {
        email: [{ required: true, trigger: 'blur', validator: validateUsername }],
        password: [{ required: true, trigger: 'blur', validator: validatePassword }]
      },
      title: '',
      loading: false,
      passwordType: 'password',
      redirect: undefined,
      showReg: false,
      verificationImg: ''
    }
  },
  watch: {
    $route: {
      handler: function(route) {
        this.redirect = route.query && route.query.redirect
      },
      immediate: true
    }
  },
  mounted() {
    this.setTitle()
    this.acquireVerification()
  },
  methods: {
    async setTitle() {
      let sysName = this.$store.getters.effectiveSysConfig.find(e => e.code === 'system_name_title')
      if (!sysName) {
        const sysConfig = await this.$store.dispatch('sysConfig/getEffectiveSysConfig')
        sysName = sysConfig.find(e => e.code === 'system_name_title')
      }

      this.title = sysName ? sysName.value : this.title
    },
    registry() {
      this.showReg = true
    },
    random(length) {
      var str = Math.random().toString(36).substr(2)
      if (str.length >= length) {
        return str.substr(0, length)
      }
      str += this.random(length - str.length)
      return str
    },
    showPwd() {
      if (this.passwordType === 'password') {
        this.passwordType = ''
      } else {
        this.passwordType = 'password'
      }
      this.$nextTick(() => {
        this.$refs.password.focus()
      })
    },
    handleSSOLogin() {
      ssoLogin()
    },
    acquireVerification() {
      getImg().then(res => {
        this.verificationImg = window.URL.createObjectURL(res.data)
      })
    },
    handleCheck() {
      this.$store.dispatch('user/check', this.loginForm).then(res => {
        this.handleLogin()
      })
    },
    handleLogin() {
      this.loading = true
      var randomParam = this.random(20)
      this.loginForm.password = this.$md5(this.loginForm.password) + randomParam
      this.loginForm.randomParam = randomParam
      this.$store
        .dispatch('user/login', this.loginForm)
        .then(() => {
          // this.$store.dispatch('user/loginSuccess', this.loginForm).then(() => {
          this.$router.push({ path: '/dashboard' })
          this.loading = false
          // })
        })
        .catch(err => {
          console.log('login err', err)
          this.loginForm.password = ''
          this.loading = false
          // return this.$store.dispatch('user/loginError', this.loginForm)
        })
        .then(msg => {
          console.log(msg)
        })
    }
  }
}
</script>

<style lang="scss">
/* 修复input 背景不协调 和光标变色 */

$bg: #283443;
$light_gray: #fff;
$cursor: #fff;

@supports (-webkit-mask: none) and (not (cater-color: $cursor)) {
  .login-form .el-input input {
    color: $cursor;
  }
}
.login-container {
  background-image: url('~@/assets/bg.webp');
  background-position: center center;
}
/* reset element-ui css */
.login-form {
  .el-input {
    display: inline-block;
    height: 38px;
    width: 85%;

    input {
      background: transparent;
      border: 0px;
      -webkit-appearance: none;
      border-radius: 0px;
      color: $light_gray;
      caret-color: $cursor;
      vertical-align: middle;
      &:-webkit-autofill {
        box-shadow: 0 0 0px 1000px $bg inset !important;
        -webkit-text-fill-color: $cursor !important;
      }
    }
  }
  img {
    vertical-align: middle;
  }

  .el-form-item {
    background: rgba(0, 0, 0, 0.1);
    color: #454545;
    border-bottom: 1px solid #ffffff;
    width: 60%;
    margin: 0 auto;
    text-align: left;
    margin-bottom: 20px;

    .iconfont {
      font-size: 14px;
      color: #ffffff;
    }
  }
}
</style>

<style lang="scss" scoped>
@import '~@/styles/variables.module.scss';
$bg: #2d3a4b;
$dark_gray: #889aa4;
$light_gray: #eee;

.login-container {
  min-height: 100%;
  width: 100%;
  background-color: $bg;
  overflow: hidden;

  .login-form {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    width: 500px;
    max-width: 100%;
    overflow: hidden;
    .login-button-parent {
      margin: 0 auto;
      text-align: center;
      margin-top: 10px;
    }
    .login-button {
      height: 40px !important;
      width: 100%;
      height: 48px;
      font-family: MicrosoftYaHei;
      font-size: 16px !important;
      color: #ffffff;
      letter-spacing: 0;
      border-radius: 0;
      // line-height: 18px;
    }
    .login-button-div {
      display: flex;
      align-items: center;
    }
    ::v-deep .el-form-item__error {
      font-size: 14px;
    }
  }
  .other-button {
    width: 60%;
    margin: 15px auto 0 auto !important;
    .other-button-col {
      padding-left: 0 !important;
      padding-right: 0 !important;
    }
  }

  .tips {
    font-size: 14px;
    color: #fff;
    margin-bottom: 10px;

    span {
      &:first-of-type {
        margin-right: 16px;
      }
    }
  }

  .svg-container {
    padding: 6px 5px 6px 15px;
    color: $dark_gray;
    vertical-align: middle;
    width: 30px;
    display: inline-block;
  }

  .title-container {
    position: relative;
    text-align: center;
    .title-logo {
      font-size: 55px;
      color: #c7000b;
    }
    .title {
      margin: calc(10px) 0 55px 0;
      font-family: MicrosoftYaHei-Bold;
      font-size: 28px;
      color: #ffffff;
      letter-spacing: 0;
      text-align: center;
      vertical-align: super;
      display: inline-block;
      margin-left: 10px;
    }
  }

  ::v-deep .el-input {
    width: 220px;
    font-size: $fontSize;
    border-top-width: 0px;
    border-left-width: 0px;
    border-right-width: 0px;
    /*outline: medium;*/
  }

  .show-pwd {
    position: absolute;
    right: 10px;
    top: 3px;
    font-size: 16px;
    color: $dark_gray;
    cursor: pointer;
    user-select: none;
  }
  .login-button-text {
    font-family: MicrosoftYaHei;
    font-size: 16px;
    letter-spacing: 0;
    padding: 0 !important;
    text-align: left !important;
  }
  .login-button-ydl:active {
    border: dashed 2px #fff;
  }

  .logo-img {
    text-align: center;
    img {
      height: 38px;
    }
  }
}
</style>
