import router from './router'
import store from './store'
import { Message } from 'element-ui'
import NProgress from 'nprogress' // progress bar
import 'nprogress/nprogress.css' // progress bar style
import { getToken, removeToken } from '@/utils/auth' // get token from cookie
import getPageTitle from '@/utils/get-page-title'
import { resetRouter } from '@/router'

import { ssoLogin } from '@/utils/login'
NProgress.configure({ showSpinner: false }) // NProgress Configuration

const whiteList = ['/login', '/adLogin', '/403'] // no redirect whitelist
const storage = window.sessionStorage

router.beforeEach(async(to, from, next) => {
  // 进login页，清除token
  if (to.path === '/login') {
    removeToken()
  }
  if (storage && !storage.baseUrl) {
    storage.baseUrl = process.env.VUE_APP_BASE_API
    storage.publicPath = process.env.VUE_APP_PUBLIC_PATH
  }
  const sysConfig =
    store.getters.effectiveSysConfig.length === 0
      ? await store.dispatch('sysConfig/getEffectiveSysConfig')
      : store.getters.effectiveSysConfig
  // start progress bar
  NProgress.start()
  // set page title
  const sysTitle = sysConfig.find(e => e.code === 'system_name_title')
  const sysTitleValue = sysTitle ? sysTitle.value : '软件开发平台'
  document.title = getPageTitle(sysTitleValue)
  const hasToken = getToken()
  if (hasToken) {
    const normalViews = {
      notice: 'NoticeViewList',
      news: 'NewsViewList',
      jobtablelist: 'jobTableViewList'
    }
    // normalViews.hasOwnProperty(to.name.toLowerCase())
    if (
      to.name &&
      Object.prototype.hasOwnProperty.call(normalViews, to.name.toLowerCase()) &&
      !store.getters.menus.find(e => e.name.toLowerCase() === to.name.toLowerCase())
    ) {
      next({
        name: normalViews[to.name.toLowerCase()]
      })
    }
    const hasAuth =
      store.getters.authorities &&
      store.getters.authorities.authorities &&
      store.getters.authorities.authorities.length > 0
    if (hasAuth) {
      const hasDict = store.getters.allLeafDict && Object.keys(store.getters.allLeafDict).length > 0
      if (!hasDict) {
        store.dispatch('dict/setAllLeafDict')
        store.dispatch('dict/setSelectDict')
        store.dispatch('dict/setAllNonSelectDict')
        store.dispatch('org/setAllOrgList')
      }
      next()
    } else {
      if (whiteList.indexOf(to.path) !== -1) {
        next()
        return
      }
      try {
        resetRouter()
        await store.dispatch('user/getInfo')
        const auth = await store.dispatch('user/getAuthorities')
        const sysName = sysConfig.find(e => e.code === 'system_name_title')
        const sysNameValue = sysName ? sysName.value : ''
        const accessRoutes = await store.dispatch('permission/generateRoutes', {
          authorities: auth.authorities,
          name: sysNameValue
        })
        router.addRoutes(accessRoutes)
        // 因为要提供基础路由导航，需要先让用户获取路由再跳转403
        if (auth.authorities.length === 0) {
          next('/403')
          return
        }
        next({ ...to, replace: true })
      } catch (error) {
        await store.dispatch('user/resetToken')
        // Message.error(error || 'Has Error')
        Message.error({ message: error || 'Has Error' })
        next(`/login?redirect=${to.path}`)
        NProgress.done()
      }
    }
  } else {
    if (whiteList.indexOf(to.path) !== -1) {
      next()
    } else {
      // 域登录后redirect
      ssoLogin(to.fullPath)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})
