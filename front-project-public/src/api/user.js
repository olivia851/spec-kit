import request from '@/utils/request'

export function check(data) {
  return request({
    url: '/login/check',
    headers: {
      'CSRF-TOKEN': 'JSJCSRFTOKEN',
      'SEND-TIME': Date.now()
    },
    method: 'post',
    params: data
  })
}

export function login(data, randomParam) {
  return request({
    url: '/sys/login',
    headers: {
      'CSRF-TOKEN': 'JSJCSRFTOKEN',
      'SEND-TIME': Date.now(),
      'RANDOM-PARAM': randomParam
    },
    method: 'post',
    params: data
  })
}

export function loginError(email) {
  return request({
    url: '/login/error?email=' + email,
    headers: {
      'CSRF-TOKEN': 'JSJCSRFTOKEN',
      'SEND-TIME': Date.now()
    },
    method: 'post'
  })
}

export function loginSuccess(email) {
  return request({
    url: '/login/success?email=' + email,
    headers: {
      'CSRF-TOKEN': 'JSJCSRFTOKEN',
      'SEND-TIME': Date.now()
    },
    method: 'post'
  })
}

export function logout() {
  return request({
    url: '/sys/logout',
    method: 'post'
  })
}

export function getSSOUrl() {
  return request({
    url: '/login/ad-login-url',
    method: 'get'
  })
}

export function csAjaxLogin(data) {
  return request({
    url: '/ajaxLogin?userInfo58914=' + data,
    method: 'post'
  })
}

export function getCurrentUser() {
  return request({
    url: '/user/currentUser',
    method: 'get'
  })
}

export function getCurrentUserInfo() {
  return request({
    url: '/common/system/currentUserInfo',
    method: 'get'
  })
}
