export default [
  {
    url: '/user/org/parentId',
    type: 'get',
    response: _ => {
      [{
        'id': '1',
        'code': 'test',
        'name': '测试',
        'type': 'ORG',
        'parentId': null,
        'parentCode': null,
        'status': '1',
        'sortOrder': '1',
        'leaf': true,
        'orgLeaf': true,
        'level': 3,
        'namePath': '中国华融|测试|测试',
        'idPath': 'ORG100000002|test|test'
      }, {
        'id': '270245604086613831',
        'code': 'ORG100000002',
        'name': '中国华融资产管理股份有限公司',
        'type': 'ORG',
        'parentId': null,
        'parentCode': null,
        'status': '1',
        'sortOrder': '1',
        'leaf': false,
        'orgLeaf': false,
        'level': 1,
        'namePath': '中国华融',
        'idPath': 'ORG100000002'
      }]
    }
  },
  {
    url: '/user/sync',
    type: 'get',
    response: _ => {
      'mock sync OK'
    }
  }

]
