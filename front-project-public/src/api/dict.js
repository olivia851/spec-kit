import request from '@/utils/request'

export function getAllLeafDict() {
  return request({
    url: '/sys/setting/dictTree/all/leaf',
    method: 'get'
  })
}

export function getSelectDict() {
  return request({
    url: '/sys/setting/dictTree/findByParentCode',
    method: 'get'
  })
}

export function getAllDict() {
  return request({
    url: '/sys/setting/dictTree/find-by-id-path-starts',
    method: 'get',
    params: { id: '' }
  })
}
