export default [
  // 模拟访问系统数量接口
  {
    url: '/log/login/currentDate/search',
    type: 'get',
    response: _ => {
      return '10'
    }
  }
]
