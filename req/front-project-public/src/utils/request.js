import axios from 'axios'
import { singleMessage } from '@/message'
import { random } from '@/utils/commonJs'
import { Loading } from 'element-ui'
import md5 from 'js-md5'
import router from '@/router'
import store from '@/store'
import _ from 'lodash'
import qs from 'qs'
import { removeToken } from '@/utils/auth'
// create an axios instance
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API, // url = base url + request url
  // withCredentials: true, // send cookies when cross-domain requests
  // timeout: 500000 // request timeout
  paramsSerializer: function(params) {
    return qs.stringify(params, { arrayFormat: 'repeat' })
  }
})
let loadingInstance = ''
// request interceptor
service.interceptors.request.use(
  config => {
    const timeout = config.timeout ? config.timeout : 10000 // 默认超时时间是10秒钟
    config = _.cloneDeep(config)
    config.headers['CSRF-TOKEN'] = 'JSJCSRFTOKEN'
    config.headers['SEND-TIME'] = Date.now()
    if (config.method === 'get') {
      // config.paramsSerializer = function(params) {
      //   return qs.stringify(params, { arrayFormat: 'repeat' })
      // }
      const randomParam = random(20)
      config.headers['URL-RANDOM-PARAM'] = randomParam
      config.params = config.params || {}
      if (config.params._sign) {
        config.params._sign = null
      }
      let paramStr = ''
      for (const key in config.params) {
        if (config.params[key] !== undefined && config.params[key] !== null && config.params[key] !== '') {
          paramStr += key + '=' + config.params[key] + '&'
        }
      }
      if (paramStr.length > 0 && paramStr.lastIndexOf('&') === paramStr.length - 1) {
        paramStr = paramStr.substring(0, paramStr.length - 1)
        paramStr = '?' + paramStr
      }
      paramStr = config.baseURL + '/' + config.url + paramStr
      paramStr = paramStr.replace(/\/\//g, '/')
      config.params._sign = md5(paramStr + randomParam)
    } else {
      loadingInstance = Loading.service({
        fullscreen: true,
        text: '请稍候...',
        spinner: 'el-icon-loading',
        background: 'rgba(0, 0, 0, 0.6)',
        customClass: 'full-screen-loading'
      })
    }
    config.timeout = timeout
    return config
  },
  error => {
    // do something with request error
    if (loadingInstance) {
      loadingInstance.close()
    }
    console.log(error) // for debug
    return Promise.reject(error)
  }
)

// response interceptor
service.interceptors.response.use(
  /**
   * If you want to get http information such as headers or status
   * Please return  response => response
   */

  /**
   * Determine the request status by custom code
   * Here is just an example
   * You can also judge the status by HTTP Status Code
   */
  response => {
    // const loadingInstance = Loading.service({ fullscreen: true })
    if (loadingInstance) {
      loadingInstance.close()
    }
    if (response.status === 200) {
      return response
    } else {
      return Promise.reject(new Error(response.data || 'Error'))
    }
  },
  error => {
    if (loadingInstance) {
      loadingInstance.close()
    }
    if (error.response.status === 401) {
      singleMessage.error({
        showClose: true,
        message: error.response.data.message,
        duration: 1000
      })
      store.dispatch('tagsView/delAllViews', null, { root: true })
      // 重新身份认证
      removeToken()
      if (error.response.data.path === '/sys/login') {
        return Promise.reject(error)
      } else {
        // 登录验证不通过，当前系统的用户表中无此用户，跳转到登录页面
        if (error.response.data.error === 'Unauthorized') {
          router.push({ path: '/login' })
        } else {
          window.location.reload()
        }
      }
    } else if (error.response.status === 403) {
      const currentPath = router.history.current.path
      const currentView = store.getters.visitedViews.find(e => e.path === currentPath)
      store.dispatch('tagsView/delView', currentView).then(() => {
        router.push({ path: '/403' })
        return Promise.reject(error)
      })
    } else {
      singleMessage.error({
        showClose: true,
        message: error.response.data.message,
        duration: 1000
      })
      return Promise.reject(error)
    }
  }
)

export default service
