import Vue from 'vue'
import 'babel-polyfill'
import 'normalize.css/normalize.css' // A modern alternative to CSS resets
import ElementUI from 'element-ui'
import './styles/element-variables.module.scss'
import '@/styles/index.scss' // global css

import App from './App'
import store from './store'
import router from './router'
import echarts from 'echarts'
// 解决chrome控制台警告Added non-passive event listener to a scroll-blocking 'mousewheel' event
import 'default-passive-events'

import '@/permission' // permission control
import md5 from 'js-md5'
Vue.prototype.$md5 = md5
import { openTab } from '@/utils/link'
Vue.prototype.openTab = openTab
Vue.use(ElementUI, { size: 'small' })
import { singleMessage } from './message'
Vue.prototype.$message = singleMessage
Vue.prototype.$echarts = echarts
import ChamcWebModules from 'chamc-web-modules'
import 'chamc-web-modules/lib/style/index.css'
import '@/styles/common.css'
Vue.use(ChamcWebModules)

// 代码生成功能 生产请注释
import 'bpmn-js/dist/assets/diagram-js.css'
import 'bpmn-js/dist/assets/bpmn-font/css/bpmn-embedded.css'
import ToolsGen from 'chamc-web-modules/lib/tools-gen.js'
import 'chamc-web-modules/lib/style/tools-gen.css'
Vue.use(ToolsGen)

// 在组件库之后引入字体样式，防止被组件库覆盖
import '@/iconfont/iconfont.css'

import { hasAuthority, disabledAuthority, subTableAuthority, Capitalized } from './authority'
Vue.prototype.hasAuthority = hasAuthority
Vue.prototype.disabledAuthority = disabledAuthority
Vue.prototype.subTableAuthority = subTableAuthority
Vue.prototype.Capitalized = Capitalized

Vue.config.productionTip = false
Vue.config.errorHandler = function(error, vm, info) {
  if (process.env.VUE_APP_OPEN_FRONT_ERROR_TIP === 'true') {
    ElementUI.MessageBox.alert('错误触发位置: <br> ' + info + '<br> 错误信息为: <br>' + error, '前端报错信息提示', {
      type: 'error',
      dangerouslyUseHTMLString: true
    })
  }
  console.error(error)
}
var vue = new Vue({
  el: '#app',
  router,
  store,
  render: h => h(App)
})
export default vue
