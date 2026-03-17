export default [
  {
    url: '/activeUser/all',
    type: 'get',
    response: config => {
      return {
        content: [
          {
            sessionId: 'c56bf0e1-06e2-4dd3-ae5c-d555a8e7bd98',
            lastRequest: '2020-06-01 10:26',
            userName: '张三(华融科技)',
            userAccount: 'zhangsan@chamc.com.cn@27633',
            userOrgName: '中国华融|子公司|华融科技|软件开发部'
          }
        ],
        last: true,
        totalElements: 1,
        totalPages: 1,
        number: 0,
        size: 20,
        sort: null,
        first: true,
        numberOfElements: 1
      }
    }
  },
  {
    url: '/activeUser/expire',
    type: 'get',
    response: config => {
      return 'OK'
    }
  }
]
