export default [
  // 模拟首页通知访问接口
  {
    url: '/notice/userNotice',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            id: '271329648174007376',
            title: '测试通知',
            type: 'private',
            role: null,
            org: [
              {
                id: '270245604426352449',
                name: '华融融通(北京)科技有限公司'
              },
              {
                id: '270245604824811338',
                name: '中国华融国际控股有限公司'
              }
            ],
            status: '0',
            gmtCreate: '2020-05-18 17:27',
            createUser: '张三',
            createOrg: '华融融通(北京)科技有限公司',
            gmtUpdate: '2020-05-19 10:10'
          },
          {
            id: '271572173392544848',
            title: '111',
            type: 'private',
            role: '系统管理员',
            org: [
              {
                id: '270245604241803074',
                name: '华融黑龙江分公司'
              },
              {
                id: '270245604426352449',
                name: '华融融通(北京)科技有限公司'
              },
              {
                id: '270245604824811338',
                name: '中国华融国际控股有限公司'
              }
            ],
            status: '1',
            gmtCreate: '2020-05-19 09:30',
            createUser: '张三',
            createOrg: '华融融通(北京)科技有限公司',
            gmtUpdate: null
          },
          {
            id: '274924341394768976',
            title: '一个标题',
            type: 'public',
            role: null,
            org: [
              {
                id: '270245604426352449',
                name: '华融融通(北京)科技有限公司'
              }
            ],
            status: '1',
            gmtCreate: '2020-05-28 15:31',
            createUser: '张三',
            createOrg: '华融融通(北京)科技有限公司',
            gmtUpdate: null
          }
        ],
        totalElements: '3',
        last: true,
        totalPages: 1,
        number: 0,
        size: 5,
        sort: null,
        first: true,
        numberOfElements: 3
      }
    }
  }
]
