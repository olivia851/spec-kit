import request from '@/utils/request'

export function getAllOrg() {
  return request({
    url: '/user/org/parentCode',
    method: 'get'
  })
}
