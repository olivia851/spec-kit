export default [
  // 模拟当年系统访问数量
  {
    url: '/log/login/stat/login',
    type: 'get',
    response: _ => {
      return [
        {
          'month': 'MARCH',
          'count': '17'
        }, {
          'month': 'APRIL',
          'count': '20'
        }, {
          'month': 'MAY',
          'count': '264'
        }, {
          'month': 'JUNE',
          'count': '38'
        }
      ]
    }
  }
]
