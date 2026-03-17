export default [
  // 模拟系统当天访问数量
  {
    url: '/exception/currentDate/count',
    type: 'get',
    response: _ => {
      return '10'
    }
  }
]
