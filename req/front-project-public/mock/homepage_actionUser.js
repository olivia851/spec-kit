export default [
  // 模拟在线用户接口
  {
    url: '/activeUser/all',
    type: 'get',
    response: _ => {
      return {
        content: {
          sessionId: '5f69f9e9-fa05-4128-9666-d68d94972de6',
          lastRequest: '2020-06-01 14:14',
          userName: '李华',
          userAccount: 'lihua@chamc.com.cn@25419',
          userOrgName: '中国华融|子公司|华融科技|软件开发部'
        },
        numberOfElements: '2',
        totalElements: '2'
      }
    }
  }
]
