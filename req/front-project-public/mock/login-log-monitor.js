export default [
  {
    url: '/log/login/search',
    type: 'get',
    reponse: config => {
      return {
        content: [
          {
            id: '276302319353693952',
            userName: '张三',
            userAccount: 'zhangsan@chamc.com.cn@27240',
            orgNamePath: '中国华融|子公司|华融科技|软件开发部',
            loginTime: '2020-06-01 10:46',
            loginType: '0',
            ip: null,
            imitateUserName: null
          },
          {
            id: '276297653270185792',
            userName: '李四',
            userAccount: 'lisi@chamc.com.cn@27386',
            orgNamePath: '中国华融|子公司|华融科技|软件开发部',
            loginTime: '2020-06-01 10:46',
            loginType: '2',
            ip: null,
            imitateUserName: '李华'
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
    url: '/log/login/delete/custom',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/log/login/org',
    type: 'get',
    response: config => {
      return [
        {
          text: '中国华融|测试|测试',
          value: 'ORG100000002|test|test'
        },
        {
          text: '中国华融|子公司|华融科技|软件开发部',
          value: 'ORG100000002|ORG900000002|ORG100002267|ORG100002274'
        }
      ]
    }
  }
]
