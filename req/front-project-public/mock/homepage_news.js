export default [
  {
    url: '/news/userNews',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            id: '389098462038227312',
            title: '1',
            content: null,
            expiration: '2021-04-08 16:58:19',
            status: '0',
            gmtCreate: '2021-04-08 16:58:22',
            createUser: '测试人员'
          }
        ],
        pageable: {
          sort: {
            sorted: false,
            unsorted: true,
            empty: true
          },
          pageSize: 5,
          pageNumber: 0,
          offset: '0',
          unpaged: false,
          paged: true
        },
        totalElements: '1',
        last: true,
        totalPages: 1,
        first: true,
        sort: {
          sorted: false,
          unsorted: true,
          empty: true
        },
        number: 0,
        numberOfElements: 1,
        size: 5,
        empty: false
      }
    }
  },
  // 模拟消息访问接口
  {
    url: '/news/newsList',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            id: '272037665056064592',
            title: '张三发布消息',
            content: '张三发布消息',
            expiration: '2020-05-20 16:11',
            status: '0',
            gmtCreate: '2020-05-21 16:20',
            createUser: null
          },
          {
            id: '272038296516920400',
            title: '111',
            content: '222',
            expiration: '2020-05-20 16:23',
            status: '0',
            gmtCreate: '2020-05-20 16:23',
            createUser: null
          },
          {
            id: '272302766333985872',
            title: '333',
            content: '张三发布消息',
            expiration: '2020-05-05 00:00',
            status: '0',
            gmtCreate: '2020-05-21 09:53',
            createUser: null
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
