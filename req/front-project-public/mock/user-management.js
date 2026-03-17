export default [
  // 模拟脚手架currentUser接口
  {
    url: '/user/org/parentId',
    type: 'get',
    response: _ => {
      if (_.query.nodeid === undefined || _.query.nodeid === null || _.query.nodeid === '') {
        return [
          {
            code: 'test',
            id: '1',
            idPath: 'ORG100000002|test|test',
            leaf: true,
            level: 3,
            name: '测试',
            namePath: '中国华融|测试|测试',
            orgLeaf: true,
            parentCode: null,
            parentId: null,
            sortOrder: '1',
            status: '1',
            type: '1'
          },
          {
            code: 'ORG100000002',
            id: '241218253197674128',
            idPath: 'ORG100000002',
            leaf: false,
            level: 1,
            name: '中国华融资产管理股份有限公司',
            namePath: '中国华融',
            orgLeaf: false,
            parentCode: null,
            parentId: null,
            sortOrder: '1',
            status: '1',
            type: 'ORG'
          }
        ]
      } else if (_.query.nodeid === '241218253197674128') {
        return [
          {
            code: 'test',
            id: '222222222222',
            idPath: 'ORG100000002|zongbu',
            leaf: true,
            level: 2,
            name: '总部',
            namePath: '中国华融|总部',
            orgLeaf: true,
            parentCode: null,
            parentId: null,
            sortOrder: '1',
            status: '1',
            type: '1'
          },
          {
            code: 'ORG100000002',
            id: '24121825319765464',
            idPath: 'ORG100000002|br',
            leaf: false,
            level: 2,
            name: '北京分公司',
            namePath: '中国华融',
            orgLeaf: true,
            parentCode: null,
            parentId: null,
            sortOrder: '1',
            status: '1',
            type: 'ORG'
          }
        ]
      } else {
        return [
          {
            code: 'test',
            id: '222222222222333',
            idPath: 'ORG100000002|zongbu',
            leaf: true,
            level: 2,
            name: '总部',
            namePath: '中国华融|总部',
            orgLeaf: true,
            parentCode: null,
            parentId: null,
            sortOrder: '1',
            status: '1',
            type: '1'
          },
          {
            code: 'ORG100000002',
            id: '241214444433333',
            idPath: 'ORG100000002|br',
            leaf: false,
            level: 2,
            name: '北京分公司',
            namePath: '中国华融',
            orgLeaf: true,
            parentCode: null,
            parentId: null,
            sortOrder: '1',
            status: '1',
            type: 'ORG'
          }
        ]
      }
    }
  },
  {
    url: '/user/search',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            account: 'zhangsan@chamc.com.cn',
            domainAccount: 'baiguohong',
            email: 'zhangsan@chamc.com.cn',
            gmtUpdate: '2020-02-26 10:08',
            hasPassword: false,
            id: '241218314870720148',
            idPath: 'ORG100000002|ORG900000001|ORG100000027|ORG100000200',
            mobile: '',
            name: '张三',
            officePhone: '',
            orgCode: 'ORG100000200',
            orgId: '241218255064139408',
            orgName: '公司领导',
            orgNamePath: '中国华融|分公司|甘肃分公司|公司领导',
            password: null,
            roles: null,
            status: '1'
          },
          {
            account: 'lihua@chamc.com.cn',
            domainAccount: 'lichunlei',
            email: 'lihua@chamc.com.cn',
            gmtUpdate: '2020-02-26 10:07',
            hasPassword: false,
            id: '241218297439192720',
            idPath: 'ORG100000002|ORG900000002|ORG100001949|ORG100001950',
            mobile: '',
            name: '李华',
            officePhone: '',
            orgCode: 'ORG100001950',
            orgId: '241218254367884944',
            orgName: '公司领导',
            orgNamePath: '中国华融|子公司|华融交易中心|公司领导',
            password: null,
            roles: null,
            status: '1'
          },
          {
            account: 'ceshi@chamc.com.cn',
            domainAccount: 'ceshi',
            email: 'ceshi@chamc.com.cn',
            gmtUpdate: '2020-02-26 10:07',
            hasPassword: false,
            id: '241218307899786896',
            idPath: 'ORG100000002|ORG900000001|ORG100000030|ORG100000197',
            mobile: '',
            name: '测试',
            officePhone: '',
            orgCode: 'ORG100000197',
            orgId: '241218255047362193',
            orgName: '公司领导',
            orgNamePath: '中国华融|分公司|云南分公司|公司领导',
            password: null,
            roles: null,
            status: '1'
          }
        ],
        first: true,
        last: false,
        number: 0,
        numberOfElements: 20,
        size: 20,
        sort: null,
        totalElements: '10663',
        totalPages: 534
      }
    }
  },
  {
    url: '/user/detail',
    type: 'get',
    response: _ => {
      return {
        account: 'zhangsan@chamc.com.cn',
        domainAccount: 'baiguohong',
        email: 'zhangsan@chamc.com.cn',
        gmtUpdate: '2020-02-26 10:08',
        hasPassword: false,
        id: '241218314870720148',
        idPath: 'ORG100000002|ORG900000001|ORG100000027|ORG100000200',
        mobile: '',
        name: '张三',
        officePhone: '',
        orgCode: 'ORG100000200',
        orgId: '241218255064139408',
        orgName: '公司领导',
        orgNamePath: '中国华融|分公司|甘肃分公司|公司领导',
        password: null,
        roles: [
          {
            id: '109319952153019776',
            name: '二级管理员',
            code: 'Secondary_admin',
            desc: '二级系统管理员',
            status: '1',
            type: 'system_role',
            typeName: '系统角色'
          },
          {
            code: 'dev',
            desc: '',
            id: '244868985453020816',
            name: 'sherrytest测试角色dev',
            status: '1',
            type: 'system_role',
            typeName: '系统角色'
          }
        ],
        status: '1'
      }
    }
  },
  {
    url: '/user/role/defaultRole',
    type: 'get',
    response: _ => {
      return [
        {
          code: 'ADMIN',
          desc: '拥有最高权限的系统管理员',
          id: '1',
          name: '系统管理员',
          status: '1',
          type: 'system_role',
          typeName: '系统角色'
        },
        {
          code: 'normal_user',
          desc: '一般用户，作为默认角色',
          id: '109318988872385920',
          name: '一般用户',
          status: '1',
          type: 'system_role',
          typeName: '系统角色'
        },
        {
          code: 'test-sys-child-1',
          desc: '',
          id: '267219342795522656',
          name: '测试系统子角色',
          status: '1',
          type: 'sys-1',
          typeName: '系统子角色1'
        }
      ]
    }
  },
  {
    url: '/user/roles',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/sys/user/imitateLogin',
    type: 'get',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/log/login/update/imitate',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  }
]
