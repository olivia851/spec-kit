import request from '@/utils/request'

export function getEffective(params) {
  return request({
    url: '/sys/config/getEffective',
    method: 'get',
    params
  })
}
export function setConfiguration(form) {
  return request({
    url: '/sys/config',
    method: 'post',
    headers: {
      'Content-Type': 'application/json;charset=UTF-8'
    },
    data: form
  })
}
