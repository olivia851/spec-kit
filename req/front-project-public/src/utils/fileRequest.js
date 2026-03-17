import axios from 'axios'
import { Loading } from 'element-ui'
import { singleMessage } from '../utils/message'
import { ssoLogin } from '../utils/login'
import md5 from 'js-md5'
import _ from 'lodash'
import qs from 'qs'

axios.defaults.withCredentials = true

function random(length) {
  var str = Math.random().toString(36).substr(2)
  if (str.length >= length) {
    return str.substr(0, length)
  }
  str += random(length - str.length)
  return str
}

// create an axios instance
const storage = window.sessionStorage
const service = axios.create({
  baseURL: process.env.VUE_APP_BASE_API,
  // baseURL: (storage && storage.baseUrl) || '',
  // baseURL: process.env.VUE_APP_BASE_API, // url = base url + request url
  // withCredentials: true, // send cookies when cross-domain requests
  timeout: 5000, // request timeout
  responseType: 'blob',
  paramsSerializer: function(params) {
    return qs.stringify(params, { arrayFormat: 'repeat' })
  }
})

let loadingInstance = ''

// request interceptor
service.interceptors.request.use(
  config => {
    config = _.cloneDeep(config)
    config.baseURL = (storage && storage.baseUrl) || ''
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
        background: 'rgba(0, 0, 0, 0.8)',
        customClass: 'full-screen-loading'
      })
    }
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
  response => {
    if (loadingInstance) {
      loadingInstance.close()
    }
    if (response.status === 401 || response.status === 403) {
      ssoLogin()
      return
    }
    if (response.status === 200) {
      return response
    } else {
      return Promise.reject(new Error(response.data || 'Error'))
    }
  },
  error => {
    console.log('err' + error) // for debug
    if (loadingInstance) {
      loadingInstance.close()
    }
    if (error.response.status === 500) {
      singleMessage.error({
        showClose: true,
        message: error.response.data.message,
        offset: document.body.clientHeight / 2,
        duration: 1000
      })
    } else {
      singleMessage.error({
        showClose: true,
        message: error.message,
        offset: document.body.clientHeight / 2,
        duration: 1000
      })
    }

    return Promise.reject(error)
  }
)

export default service
