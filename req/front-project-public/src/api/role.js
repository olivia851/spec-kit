import request from '@/utils/request'

export function getMenus() {
  return request({
    url: '/menu/menus',
    method: 'get'
  })
}

export function postMenu(data) {
  return request({
    url: '/role/menus/',
    method: 'post',
    data
  })
}

export function getAllMenus() {
  return request({
    url: '/menu/allMenus',
    method: 'get'
  })
}
