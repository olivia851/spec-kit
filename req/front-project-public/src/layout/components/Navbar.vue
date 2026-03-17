<template>
  <div class="navbar">
    <hamburger v-if="showMenu" :is-active="sidebar.opened" class="hamburger-container" @toggleClick="toggleSideBar" />

    <breadcrumb class="breadcrumb-container" />

    <div class="right-menu">
      <el-tooltip v-if="showHelpIcon" class="item" effect="dark" :content="helpIconTips" placement="bottom">
        <i v-if="helpIconType === 'icon'" class="iconfont ic-bangzhu-yuan-l" @click="goKB" />
        <el-link
          v-if="helpIconType === 'icon_text'"
          :underline="false"
          type="primary"
          class="help-icon-text"
          @click="goKB"
        ><i class="iconfont ic-bangzhu-yuan-l" />{{ helpIconText }}</el-link>
        <el-link v-if="helpIconType === 'text'" :underline="false" type="primary" class="help-text" @click="goKB">{{
          helpIconText
        }}</el-link>
      </el-tooltip>
      <el-tooltip
        v-if="workflowTenant && taskCount > 0"
        class="item"
        effect="dark"
        :content="tipContent"
        placement="bottom"
      >
        <el-badge :value="taskCount" class="item">
          <i class="iconfont ic-tongzhi-yuan-l" @click="goTodo" />
        </el-badge>
      </el-tooltip>
      <el-popover
        v-if="showEmg"
        v-model="showCurrentEmg"
        class="emg"
        placement="bottom"
        title="重要提示"
        width="300"
        trigger="click"
        popper-class="emg-tooltip"
      >
        <div class="emg-content">
          <div v-for="(str, i) in emgText.split('<br>')" :key="i">
            {{ str }}
          </div>
        </div>

        <div style="text-align: right; margin: 0">
          <el-button type="primary" size="mini" @click="hideEmg">关闭</el-button>
        </div>
        <i slot="reference" class="iconfont ic-tongzhi-l emg" />
      </el-popover>
      <span
        v-if="!moreInst"
        class="cur-org"
      ><span class="cur-org-name"> {{ userInfo.orgNamePath }} </span></span>
      <el-dropdown v-if="moreInst" trigger="hover">
        <span class="cur-org">
          <span class="cur-org-name"> {{ userInfo.orgNamePath }} </span><i
            v-if="moreInst"
            class="iconfont ic-jiantou-xia-cu-l"
          /></span>
        <el-dropdown-menu slot="dropdown" class="dropdown-org">
          <el-dropdown-item v-for="(otherOrg, index) in otherOrgList" :key="index">
            <span class="dropdown-span" @click="changeOrg(otherOrg.id)">
              {{ otherOrg.namePath }}
            </span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
      <span
        v-if="!moreRole && showCurRole"
        class="cur-role"
      ><span class="cur-role-name">{{ curRoleName.name }}</span></span>
      <el-dropdown v-if="moreRole && showCurRole" class="user-cur-role" trigger="hover">
        <span class="cur-role">
          <span class="cur-role-name">{{ curRoleName.name }}</span><i
            v-if="showCurRole"
            class="iconfont ic-jiantou-xia-cu-l"
          /></span>
        <el-dropdown-menu slot="dropdown" class="dropdown-role">
          <el-dropdown-item v-for="(otherRole, index) in otherRoleList" :key="index">
            <span class="dropdown-span" @click="changeRole(otherRole.id)">
              {{ otherRole.name }}
            </span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
      <el-dropdown class="avatar-container" trigger="hover">
        <div class="avatar-wrapper">
          <img :src="avatar" class="user-avatar">
          <span> {{ name }} </span>
          <i class="iconfont ic-jiantou-xia-cu-l" />
        </div>
        <el-dropdown-menu slot="dropdown" class="user-dropdown">
          <el-dropdown-item v-if="!showCurRole" class="item-role">
            <div @mouseenter="showRole" @mouseleave="showRole">
              <i class="icon iconfont ic-zuojiantou-xi-l" /> 我的角色
            </div>
            <ul v-show="showRoles" class="user-role">
              <li v-for="(role, index) in userInfo.roles" :key="index">
                {{ role.name }}
              </li>
              <div class="triangle" />
            </ul>
          </el-dropdown-item>
          <el-dropdown-item><span @click="showUserInfo">个人资料</span></el-dropdown-item>
          <el-dropdown-item><span @click="updatePassword">设置密码</span></el-dropdown-item>
          <el-dropdown-item><span @click="registryUser">注册用户</span></el-dropdown-item>
          <div class="line margin-top-10" />
          <el-dropdown-item @click.native="logout">
            <span style="display: block">退出</span>
          </el-dropdown-item>
        </el-dropdown-menu>
      </el-dropdown>
      <!-- <i class="iconfont ic-shezhi-l1" /> -->
      <i class="iconfont ic-guanji-l" @click="logout" />
    </div>

    <el-dialog
      title="用户信息"
      :visible.sync="userInfoVisible"
      :close-on-click-modal="false"
      :modal-append-to-body="false"
    >
      <el-form ref="userInfoForm" :model="userInfoForm" label-width="100px" disabled>
        <el-form-item label="用户姓名：">
          <el-input v-model="userInfoForm.name" />
        </el-form-item>
        <el-form-item label="域账户：">
          <el-input v-model="userInfoForm.domainAccount" />
        </el-form-item>
        <el-form-item label="邮箱：">
          <el-input v-model="userInfoForm.email" />
        </el-form-item>
        <el-form-item label="当前机构：">
          <el-input v-model="userInfoForm.orgNamePath" />
        </el-form-item>
        <el-form-item label="所有机构：">
          <span v-for="(org, index) in userInfoForm.allOrgs" :key="index" class="form-inner-span">{{
            org.namePath
          }}</span>
        </el-form-item>
        <el-form-item label="所有角色：">
          <span v-for="(role, index) in userInfoForm.roles" :key="index" class="form-inner-span">{{ role.name }}</span>
        </el-form-item>
      </el-form>
    </el-dialog>

    <el-dialog
      title="设置密码"
      :visible.sync="updatePwdVisible"
      :modal-append-to-body="false"
      :close-on-click-modal="false"
    >
      <el-form ref="pwdForm" :model="pwdForm" :rules="pwdRules" label-width="120px">
        <el-form-item label="原密码：" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" />
        </el-form-item>
        <el-form-item label="新密码：" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" />
        </el-form-item>
        <el-form-item label="确认新密码：" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" />
        </el-form-item>
      </el-form>
      <div class="dialog-footer">
        <el-button @click="closePwdDialog">取 消</el-button>
        <el-button @click="resetForm('ruleForm')">重置</el-button>
        <el-button type="primary" @click="submitForm('ruleForm')">确 定</el-button>
      </div>
    </el-dialog>

    <el-dialog :visible.sync="registryVisible" :modal-append-to-body="false" :close-on-click-modal="false">
      <RegistryManagement :visible.sync="registryVisible" />
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import Breadcrumb from '@/components/Breadcrumb'
import Hamburger from '@/components/Hamburger'
import request from '@/utils/request'
import { isEmpty } from '@/utils/commonJs'
import md5 from 'js-md5'
// import Axios from 'axios'
// import qs from 'Qs'

export default {
  components: {
    Breadcrumb,
    Hamburger
  },
  props: {
    showMenu: {
      type: Boolean,
      default: true
    }
  },
  data: function() {
    const validConfirmPwd = (rule, value, callback) => {
      if (this.pwdForm.newPassword !== value) {
        callback(new Error('新密码与确认密码不一致'))
      } else {
        callback()
      }
    }
    const validPassword = (rule, value, callback) => {
      const reg = /^(?=.*[a-zA-Z])(?=.*[0-9])(?![a-zA-Z0-9]+$)[\x21-\x7e]{8,}$/
      if (!reg.test(value)) {
        callback(new Error('密码必须是由8位以上字母+数字+符号组合'))
      } else {
        callback()
      }
    }
    return {
      showRoles: false,
      otherOrgList: [],
      otherRoleList: [],
      userInfoVisible: false, // 展示用户信息标识
      updatePwdVisible: false, // 修改密码弹框标识
      userInfoForm: {},
      pwdForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      pwdRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { validator: validPassword, trigger: 'blur' }
        ],
        confirmPassword: [{ required: true, validator: validConfirmPwd, trigger: 'blur' }]
      },
      registryVisible: false,
      taskCount: '', // 待办数量
      tipContent: '', // 待办提醒tip提示内容
      workflowTenant: false,
      curRoleName: {
        name: '',
        id: ''
      },
      helpIconType: 'icon',
      helpIconText: '系统帮助',
      helpIconTips: '系统帮助',
      showEmg: false,
      showCurrentEmg: false,
      emgText: '',
      defaultShow: false
    }
  },
  computed: {
    ...mapGetters(['sidebar', 'avatar', 'name', 'userInfo', 'effectiveSysConfig']),
    moreInst: function() {
      return this.otherOrgList.length > 0
    },
    showCurRole: function() {
      return this.userInfo.roleChangeEnable
    },
    moreRole: function() {
      if (this.userInfo.initRoles && this.userInfo.initRoles.length > 1) {
        return true
      } else {
        return false
      }
    },
    showHelpIcon: function() {
      const helpLink = this.$store.getters.effectiveSysConfig.find(e => e.code === 'homepage_help_link')
      if (!isEmpty(helpLink)) {
        return true
      } else {
        return false
      }
    }
  },
  created: function() {
    const self = this
    self.userInfoForm = self.userInfo
    request({
      url: '/user/userOrgs',
      method: 'get'
    }).then(res => {
      self.userInfoForm['allOrgs'] = res.data
      self.initOrgList(res.data)
    })
    self.initRoleList()
    this.getWorkflowTenant()
    this.initHelp()
  },
  mounted: function() {
    this.$nextTick(() => {
      setTimeout(() => {
        this.initEmg()
      }, 500)
    })
  },
  methods: {
    hideEmg: function() {
      this.showCurrentEmg = false
    },
    initOrgList: function(orgList) {
      for (const org of orgList) {
        if (org.code !== this.userInfo.orgCode) {
          this.otherOrgList.push(org)
        }
      }
    },
    initRoleList: function() {
      this.showName()
      if (this.userInfo.initRoles && this.userInfo.initRoles.length > 1) {
        // this.otherRoleList = this.userInfo.initRoles
        this.filterOtherRole(this.userInfo.initRoles)
      }
      if (this.curRoleName.id !== '-1' && this.userInfo.initRoles.length !== 1) {
        const allRole = {
          name: '全部角色',
          id: '-1'
        }
        this.otherRoleList.push(allRole)
      }
      // for (const role of this.userInfo.initRoles) {
      //   this.otherRoleList.push(role)
      // }
    },
    showName: function() {
      if (this.userInfo.roles && this.userInfo.roles.length > 0) {
        if (this.userInfo.roles.length > 1) {
          this.curRoleName = {
            name: '全部角色',
            id: '-1'
          }
        } else {
          this.curRoleName = this.userInfo.roles[0]
        }
      }
    },
    filterOtherRole: function(initRoles) {
      this.otherRoleList = []
      const curRoleId = this.curRoleName.id
      for (const role of initRoles) {
        if (role.id !== curRoleId) {
          this.otherRoleList.push(role)
        }
      }
    },
    toggleSideBar() {
      this.$store.dispatch('app/toggleSideBar')
    },
    async logout() {
      await this.$store.dispatch('user/logout')
      this.$router.push(`/login?redirect=${this.$route.fullPath}`)
    },
    showRole: function() {
      this.showRoles = !this.showRoles
    },
    changeOrg: function(orgId) {
      request({
        url: '/user/currentOrg',
        method: 'get',
        params: {
          orgId: orgId
        }
      }).then(res => {
        window.location.reload()
      })
    },
    changeRole: function(roleId) {
      const self = this
      request({
        url: '/user/change/role',
        method: 'get',
        params: {
          orgId: self.userInfo.orgId,
          roleId: roleId
        }
      }).then(res => {
        window.location.href = window.location.origin + process.env.VUE_APP_PUBLIC_PATH + '/'
      })
    },
    showUserInfo: function() {
      // 从vuex中获取userInfo信息
      // 弹框展示当前用户的个人信息
      this.userInfoVisible = true
    },
    updatePassword: function() {
      // 修改登录密码
      this.updatePwdVisible = true
      for (const pwd in this.pwdForm) {
        this.pwdForm[pwd] = ''
      }
    },
    submitForm: function() {
      const self = this
      this.$refs['pwdForm'].validate(valid => {
        if (valid) {
          request({
            url: '/login/password',
            method: 'post',
            data: {
              oldPassword: md5(self.pwdForm.oldPassword),
              newPassword: md5(self.pwdForm.newPassword)
            }
          }).then(res => {
            self.$message({
              message: '密码修改成功',
              type: 'success',
              onClose: function() {
                self.updatePwdVisible = false
              }
            })
          })
        } else {
          return false
        }
      })
    },
    resetForm: function() {
      this.$refs['pwdForm'].resetFields()
    },
    closePwdDialog: function() {
      this.$refs['pwdForm'].clearValidate()
      this.updatePwdVisible = false
    },
    registryUser: function() {
      this.registryVisible = true
    },
    goKB() {
      const helpLink = this.$store.getters.effectiveSysConfig.find(e => e.code === 'homepage_help_link')
      if (!isEmpty(helpLink)) {
        window.open(helpLink.value, '_blank')
      } else {
        this.$message.warning({
          showClose: true,
          message: '帮助文档正在制作中，敬请期待！',
          duration: 10000
        })
      }
    },
    goTodo() {
      this.$router.push({ name: 'TaskList' })
    },
    getTaskList: function() {
      const self = this
      request({
        url: '/workFlow/todo/list',
        method: 'get'
      }).then(res => {
        self.workflowTenant = true
        self.taskCount = res.data.length
        if (self.taskCount > 0) {
          self.tipContent = '您在系统有' + self.taskCount + '条待办需要处理'
        } else {
          self.tipContent = '您在系统暂无需要处理的待办'
        }
      })
    },
    getWorkflowTenant: function() {
      request({
        url: '/common/system/property/tenant',
        method: 'get'
      }).then(res => {
        if (res.data) {
          this.getTaskList()
        }
      })
    },
    initEmg: function() {
      const emgFlag = this.$store.getters.effectiveSysConfig.find(e => e.code === 'sys_emergency')
      if (emgFlag && emgFlag.value === 'true') {
        this.showEmg = true
        this.$nextTick(() => {
          this.showCurrentEmg = true
        })
        const sysEmgText = this.$store.getters.effectiveSysConfig.find(e => e.code === 'sys_emergency_msg')
        if (sysEmgText) {
          this.emgText = sysEmgText.value
        }
      }
    },
    initHelp: function() {
      const helpIconType = this.$store.getters.effectiveSysConfig.find(e => e.code === 'homepage_helpIcon_type')
      const helpIconText = this.$store.getters.effectiveSysConfig.find(e => e.code === 'homepage_helpIcon_text')
      const helpIconTips = this.$store.getters.effectiveSysConfig.find(e => e.code === 'homepage_helpIcon_tipText')
      if (!isEmpty(helpIconType)) {
        this.helpIconType = helpIconType.value
        if (!isEmpty(helpIconText)) {
          this.helpIconText = helpIconText.value
        }
        if (!isEmpty(helpIconTips)) {
          this.helpIconTips = helpIconTips.value
        }
      }
    }
  }
}
</script>

<style lang="scss" scoped>
@import '~@/styles/variables.module.scss';
::v-deep .el-badge__content.is-fixed {
  right: 18px !important;
  transform: translate(100%, -50%) scale(0.83, 0.83) !important;
}
::v-deep .el-form-item__error {
  left: auto !important;
  right: 10px !important;
  max-width: none !important;
}
.navbar {
  overflow: hidden;
  position: relative;
  background: #fff;
  box-shadow: 0 1px 0px rgba(0, 21, 41, 0.08);
  padding: 0 10px;
  .hamburger-container {
    line-height: 36px;
    height: 100%;
    float: left;
    cursor: pointer;
    transition: background 0.3s;
    -webkit-tap-highlight-color: transparent;

    &:hover {
      background: rgba(0, 0, 0, 0.025);
    }
  }
  .breadcrumb-container {
    float: left;
  }
  .right-menu {
    float: right;
    height: 100%;
    &:focus {
      outline: none;
    }
    .iconfont {
      cursor: pointer;
      margin-left: 6px;
      color: #303133;
      vertical-align: middle;
    }
    .ic-bangzhu-yuan-l,
    .ic-tongzhi-yuan-l {
      margin-right: 6px;
    }
    .ic-jiantou-xia-cu-l {
      font-size: 14px;
    }
    .ic-guanji-l {
      border-left: 1px solid #e7e7e7;
      padding-left: 10px;
      color: #f13632;
    }
    .ic-tongzhi-yuan-l,
    .ic-bangzhu-yuan-l {
      font-size: 18px;
    }
    .right-menu-item {
      display: inline-block;
      padding: 0 8px;
      height: 100%;
      font-size: 18px;
      color: #5a5e66;
      vertical-align: text-bottom;

      &.hover-effect {
        cursor: pointer;
        transition: background 0.3s;

        &:hover {
          background: rgba(0, 0, 0, 0.025);
        }
      }
    }
    .help-icon-text {
      margin-right: 8px;
      .ic-bangzhu-yuan-l {
        color: #46a7ff;
        margin-right: 4px;
      }
    }
    .help-text {
      margin-top: -3px;
      margin-right: 8px;
    }
    .avatar-container {
      .avatar-wrapper {
        position: relative;
        line-height: 36px;
        font-size: 14px;
        .user-avatar {
          cursor: pointer;
          width: 24px;
          height: 24px;
          border-radius: 50%;
          border: 1px solid rgba(48, 49, 51, 0.1);
          vertical-align: middle;
          margin-right: 3px;
          margin-left: 5px;
        }
      }
    }
  }
}
.item-role {
  position: relative;
  border: 1px solid #ff5551;
  border-radius: 12px;
  color: #ff5551;
}
.el-dropdown {
  color: #303133;
}
.el-dropdown-menu--small .item-role:hover {
  color: #ff5551;
}
.user-cur-role {
  margin-left: 10px;
}
.user-role {
  position: absolute;
  top: 0;
  right: 105px;
  box-shadow: (0 0 10px #cccccc);
  max-width: 150px;
  background: #ffffff;
  padding: 0 10px;
  border-radius: 3px;
  li {
    padding: 10px 0;
    text-align: center;
    display: inline-block;
    width: 100%;
    text-overflow: ellipsis;
    white-space: nowrap;
    word-break: break-word;
    overflow: hidden;
  }
  .triangle {
    position: absolute;
    right: -5px;
    top: 7px;
    width: 0;
    height: 0;
    border-top: 5px solid transparent;
    border-left: 5px solid #ffffff;
    border-bottom: 7px solid transparent;
  }
}
.ic-zuojiantou-xi-l {
  font-size: 14px;
}
.el-dropdown-menu--small {
  padding: 2px 10px 10px 10px;
}
.el-dropdown-menu--small .el-dropdown-menu__item {
  line-height: 1;
  padding: 3px 5px;
  margin-top: 10px;
}
.el-dropdown-menu--small .el-dropdown-menu__item.el-dropdown-menu__item--divided {
  margin-top: 7px;
}
.el-dropdown-menu--small .el-dropdown-menu__item.el-dropdown-menu__item--divided:before {
  height: 7px;
}
.margin-top-10 {
  margin-top: 10px;
}
.cur-role {
  margin: 0 5px;
}
.cur-role .cur-role-name {
  color: #303133;
}
.cur-org-name {
  color: #303133;
}
.navbar .right-menu .cur-org .cur-role {
  display: inline-block;
  margin: 0 5px;
  color: #303133;
  .cur-org-name .cur-role-name {
    display: inline-block;
    margin-right: 4px;
    font-size: 14px;
  }
}
.form-inner-span {
  display: inline-block;
  margin-right: 10px;
  border: 1px solid $primaryColor;
  border-radius: 3px;
  padding: 0 8px;
  color: #95989e;
}
.dropdown-span {
  display: inline-block;
  width: 100%;
}
.emg {
  margin: 6px;
  color: #f56c6c !important;
}
.emg-content {
  max-height: 600px;
  overflow: auto;
}
</style>
<style>
.emg-tooltip {
  box-shadow: 0 0 12px 0 rgba(0, 0, 0, 0.5) !important;
}
</style>
