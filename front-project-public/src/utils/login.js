import store from '@/store'
import request from '@/utils/request'

export function ssoLogin(toPath) {
  store.dispatch('user/getSSOUrl').then((res) => {
    let ssoUrl = res
    if (toPath) {
      ssoUrl = ssoUrl.replace('adLogin', 'adLogin?redirect=' + toPath)
    }
    window.location.href = ssoUrl
  })
}

export function getImg() {
  return request({
    url: '/login/validate/img',
    method: 'get',
    responseType: 'blob'
  })
}
