export default [
  // 模拟首页用户工作台接口
  {
    url: '/user/job',
    type: 'get',
    response: _ => {
      return {
        'content': [
          {
            'id': '271217370162366272',
            'jobContent': '报表上报',
            'jobDate': '2020-05-20',
            'stopUsing': false
          }, {
            'id': '271217370166560576',
            'jobContent': '生产巡检报表是否正常',
            'jobDate': '2020-06-25',
            'stopUsing': false
          }
        ],
        'totalElements': '2',
        'last': true,
        'totalPages': 1,
        'number': 0,
        'size': 10,
        'sort': null,
        'first': true,
        'numberOfElements': 2
      }
    }
  }
]
