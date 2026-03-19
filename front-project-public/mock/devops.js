export default [
  {
    url: '/devops/272769543568459072',
    type: 'get',
    response: config => {
      return {
        id: '272769543568459072',
        devopsName: '张三',
        devopsOrgName: '软件开发部',
        domainAccount: true,
        account: 'zhangsan@chamc.com.cn @27633',
        email: 'zhangsan@chamc.com.cn',
        mobile: 123,
        systemName: 'aaa',
        messageReceiveStatus: true
      }
    }
  }, {
    url: '/devops',
    type: 'get',
    response: _ => {
      return {
        content: [{
          id: '272769543568459072',
          devopsName: '张三',
          devopsOrgName: '软件开发部',
          domainAccount: true,
          account: 'zhangsan@chamc.com.cn @27633',
          email: 'zhangsan@chamc.com.cn',
          mobile: 123,
          systemName: 'aaa',
          messageReceiveStatus: true
        }, {
          id: 272784687925134656,
          devopsName: '李四',
          devopsOrgName: '软件开发部',
          domainAccount: true,
          account: 'lisi@chamc.com.cn @27645',
          email: 'lisi@chamc.com.cn',
          mobile: 123, systemName: 'ee',
          messageReceiveStatus: false
        }],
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
  }, {
    url: '/devops/delelte/272784687925134656',
    type: 'get',
    response: config => {
      return 'OK'
    }
  }, {
    url: 'devops/updateStatus?id=272769543568459072&status=false',
    type: 'get',
    response: config => {
      return 'OK'
    }
  }, {
    url: 'devops',
    type: 'post',
    response: config => {
      return 'OK'
    }
  }
]
