export default [
  {
    url: '/login/registry/info',
    type: 'get',
    response: config => {
      return {
        content: [
          {
            id: '11',
            name: '系统管理员',
            orgName: '测试',
            userName: 'admin',
            userEmail: 'admin@chamc.com.cn',
            loginStatus: '1',
            errorLoginTimes: 1,
            loginBanTime: null
          },
          {
            id: '12',
            name: '张三',
            orgName: '软件开发部',
            userName: 'zhangsan',
            userEmail: 'zhangsan@chamc.com.cn',
            loginStatus: '1',
            errorLoginTimes: null,
            loginBanTime: null
          }
        ],
        last: true,
        totalElements: 2,
        totalPages: 1,
        number: 0,
        size: 20,
        sort: null,
        first: true,
        numberOfElements: 2
      }
    }
  },
  {
    url: '/login/delete/12',
    type: 'get',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/login/updateStatus',
    type: 'post',
    response: config => {
      return 'OK'
    }
  }
]
