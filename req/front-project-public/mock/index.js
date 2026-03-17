import Mock from 'mockjs'
import { param2Obj } from '../src/utils'

import user from './user'
import menu from './menu'
import userManagement from './user-management'
import jobTable from './job-table'
import homePage from './homepage'
import actionUser from './homepage_actionUser'
import visitCount from './homepage_visitCount'
import imitateCount from './homePage_imitateCount'
import exceptionCount from './homepage_exceptionCount'
import loginStat from './homepage_loginStat'
import entry from './homepage_entry'
import userJob from './homePage_userJob'
import notice from './homePage_notice'
import news from './homepage_news'
import devops from './devops'
import roleTypeManagerment from './role-type-management'
import imitateLoginLogMonitor from './imitate-login-log-monitor'
import remindLogMonitor from './remind-log-monitor'
import cacheMonitor from './cache-monitor'
import roleManagement from './role-management'
import dictManagement from './dict-management'
import noticeManagement from './notice-management'
import orgManagement from './org-management'
import activeUserManagement from './active-user-management'
import configurationManagement from './configuration-management'
import exceptionMonitor from './exception-monitor'
import loginLogMonitor from './login-log-monitor'
import registerUserManagement from './register-user-management'
import taskLogMonitor from './task-log-monitor'
import task from './task'

const mocks = [
  ...user,
  ...menu,
  ...userManagement,
  ...jobTable,
  ...homePage,
  ...actionUser,
  ...visitCount,
  ...imitateCount,
  ...exceptionCount,
  ...entry,
  ...userJob,
  ...notice,
  ...news,
  ...loginStat,
  ...userManagement,
  ...jobTable,
  ...devops,
  ...imitateLoginLogMonitor,
  ...roleTypeManagerment,
  ...remindLogMonitor,
  ...cacheMonitor,
  ...roleManagement,
  ...dictManagement,
  ...orgManagement,
  ...noticeManagement,
  ...activeUserManagement,
  ...configurationManagement,
  ...exceptionMonitor,
  ...loginLogMonitor,
  ...registerUserManagement,
  ...taskLogMonitor,
  ...task
]

// for front mock
// please use it cautiously, it will redefine XMLHttpRequest,
// which will cause many of your third-party libraries to be invalidated(like progress event).
function mockXHR() {
  // mock patch
  // https://github.com/nuysoft/Mock/issues/300
  Mock.XHR.prototype.proxy_send = Mock.XHR.prototype.send
  Mock.XHR.prototype.send = function() {
    if (this.custom.xhr) {
      this.custom.xhr.withCredentials = this.withCredentials || false

      if (this.responseType) {
        this.custom.xhr.responseType = this.responseType
      }
    }
    this.proxy_send(...arguments)
  }

  function XHR2ExpressReqWrap(respond) {
    return function(options) {
      let result = null
      if (respond instanceof Function) {
        const { body, type, url } = options
        // https://expressjs.com/en/4x/api.html#req
        result = respond({
          method: type,
          body: JSON.parse(body),
          query: param2Obj(url)
        })
      } else {
        result = respond
      }
      return Mock.mock(result)
    }
  }

  for (const i of mocks) {
    Mock.mock(new RegExp(i.url), i.type || 'get', XHR2ExpressReqWrap(i.response))
  }
}

module.exports = {
  mocks,
  mockXHR
}
