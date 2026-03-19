export default [
  // user login
  {
    url: '/sys/setting/dictTree/findByParentId',
    type: 'get',
    response: config => {
      return [{
        'id': '271272035323277824',
        'code': 'public',
        'name': '测试_公开',
        'parentId': '271271897611694592',
        'typeCode': null,
        'level': 2,
        'leaf': true,
        'sortOrder': '1',
        'status': true,
        'createUser': '270245707069359937',
        'gmtUpdate': '2020-05-18 13:38:13',
        'updateUser': '270245707069359937',
        'rootCode': null
      }, {
        'id': '271272111684776448',
        'code': 'private',
        'name': '测试_私密',
        'parentId': '271271897611694592',
        'typeCode': null,
        'level': 2,
        'leaf': true,
        'sortOrder': '2',
        'status': true,
        'createUser': '270245707069359937',
        'gmtUpdate': '2020-05-18 13:38:31',
        'updateUser': '270245707069359937',
        'rootCode': null
      }]
    }
  },
  {
    url: '/notice/noticeList',
    type: 'post',
    response: _ => {
      return [{
        'content': [
          {
            'id': '271329648174007376',
            'title': '111',
            'type': 'private',
            'role': null,
            'org': [
              {
                'id': '270245604426352449',
                'name': '华融融通(北京)科技有限公司'
              },
              {
                'id': '270245604824811338',
                'name': '中国华融国际控股有限公司'
              }],
            'status': '0',
            'gmtCreate': '2020-05-18 17:27',
            'createUser': '测试_超级管理员',
            'createOrg': '华融融通(北京)科技有限公司',
            'gmtUpdate': '2020-05-19 10:10'
          },
          {
            'id': '271332153461146704',
            'title': '111',
            'type': 'private',
            'role': null,
            'org': [
              {
                'id': '270245604824811338',
                'name': '中国华融国际控股有限公司'
              },
              {
                'id': '270245604992583493',
                'name': '华融通远（上海）投资管理有限公司'
              }],
            'status': '1',
            'gmtCreate': '2020-05-18 17:37',
            'createUser': '测试_超级管理员',
            'createOrg': '华融融通(北京)科技有限公司',
            'gmtUpdate': null
          },
          {
            'id': '271332767079433296',
            'title': '111',
            'type': 'private',
            'role': null,
            'org': [
              {
                'id': '270245604824811338',
                'name': '中国华融国际控股有限公司'
              }],
            'status': '1',
            'gmtCreate': '2020-05-18 17:39',
            'createUser': '测试_超级管理员',
            'createOrg': '华融融通(北京)科技有限公司',
            'gmtUpdate': null
          },
          {
            'id': '271334461280453712',
            'title': '111',
            'type': 'private',
            'role': '系统管理员',
            'org': [
              {
                'id': '270245604824811338',
                'name': '中国华融国际控股有限公司'
              }],
            'status': '1',
            'gmtCreate': '2020-05-18 17:46',
            'createUser': '测试_超级管理员',
            'createOrg': '华融融通(北京)科技有限公司',
            'gmtUpdate': null
          },
          {
            'id': '271572173392544848',
            'title': '111',
            'type': 'private',
            'role': '系统管理员',
            'org': [
              {
                'id': '270245604241803074',
                'name': '华融黑龙江分公司'
              },
              {
                'id': '270245604426352449',
                'name': '华融融通(北京)科技有限公司'
              },
              {
                'id': '270245604824811338',
                'name': '中国华融国际控股有限公司'
              }],
            'status': '1',
            'gmtCreate': '2020-05-19 09:30',
            'createUser': '测试_超级管理员',
            'createOrg': '华融融通(北京)科技有限公司',
            'gmtUpdate': null
          },
          {
            'id': '274924341394768976',
            'title': '一个标题',
            'type': 'public',
            'role': null,
            'org': [
              {
                'id': '270245604426352449',
                'name': '华融融通(北京)科技有限公司'
              }],
            'status': '1',
            'gmtCreate': '2020-05-28 15:31',
            'createUser': '测试_超级管理员',
            'createOrg': '华融融通(北京)科技有限公司',
            'gmtUpdate': null
          }],
        'last': true,
        'totalElements': '6',
        'totalPages': 1,
        'size': 20,
        'number': 0,
        'sort': null,
        'first': true,
        'numberOfElements': 6
      }
      ]
    }
  },
  {
    url: '/notice/notice',
    type: 'post',
    response: _ => {
      'OK'
    }
  }
]
