import request from '@/utils/request'

export function getUserJobTable(queryParam) {
  return request({
    url: '/user/job',
    method: 'get',
    params: queryParam
  })
}
