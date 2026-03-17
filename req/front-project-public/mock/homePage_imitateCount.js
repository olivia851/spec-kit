export default [
  // 模拟模拟登陆访问数量接口
  {
    url: '/imitateLoginLog/currentDate/search',
    type: 'get',
    response: _ => {
      return '30'
    }
  }
]
