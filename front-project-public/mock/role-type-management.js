export default [{
  url: 'role/type/274567617026557248',
  type: 'get',
  response: config => {
    return {
      id: '274567617026557248',
      code: 'test',
      name: '测试角色',
      codePath: 'system_role-test',
      idPath: 'null',
      parentId: 1,
      isLead: 'true',
      level: 2,
      desc: '测试专用角色'
    }
  }
},
{
  url: '/role/type',
  type: 'get',
  response: _ => {
    return {
      content: [{
        id: '1',
        code: 'system_role',
        name: '系统角色',
        codePath: 'system_role',
        idPath: '1',
        parentId: null,
        isLead: 'false',
        level: 1,
        desc: '脚手架系统角色'
      }, {
        id: '274567617026557248',
        code: 'test',
        name: '测试角色',
        codePath: 'system_role-test',
        idPath: 'null',
        parentId: 1,
        isLead: 'true',
        level: 2,
        desc: '测试专用角色'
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
  url: 'role/type',
  type: 'post',
  response: config => {
    return 'OK'
  }
}
]
