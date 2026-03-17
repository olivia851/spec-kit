export default [
  {
    url: '/role/type/list',
    type: 'get',
    response: _ => {
      return [
        {
          code: 'system_role',
          codePath: null,
          desc: '脚手架系统角色',
          id: '1',
          idPath: null,
          isLeaf: false,
          level: null,
          name: '系统角色',
          parentId: null
        },
        {
          code: 'sys-1',
          codePath: 'system_role|sys-1',
          desc: '测试系统子角色',
          id: '267219036670050912',
          idPath: null,
          isLeaf: true,
          level: 1,
          name: '系统子角色1',
          parentId: '1'
        }
      ]
    }
  },
  {
    url: '/role/search',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            code: 'ADMIN',
            createUser: '1',
            desc: '拥有最高权限的系统管理员',
            gmtCreate: '2019-02-26 15:55',
            gmtUpdate: '2020-05-22 09:32',
            id: '1',
            manageUserRange: 'RU01',
            name: 'MOCK系统管理员',
            status: '1',
            type: '系统角色',
            updateUser: '241218316498110100'
          },
          {
            code: 'normal_user',
            createUser: '1',
            desc: '一般用户，作为默认角色',
            gmtCreate: '2019-02-26 15:54',
            gmtUpdate: '2020-05-20 15:05',
            id: '109318988872385920',
            manageUserRange: 'RU01',
            name: 'MOCK一般用户',
            status: '1',
            type: '系统角色',
            updateUser: '241218316498110100'
          }
        ],
        first: true,
        last: true,
        number: 0,
        numberOfElements: 9,
        size: 20,
        sort: null,
        totalElements: '9',
        totalPages: 1
      }
    }
  },
  {
    url: '/workFlow/syncRole',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/role/1',
    type: 'get',
    response: _ => {
      return {
        code: 'ADMIN',
        createUser: '1',
        desc: '拥有最高权限的系统管理员',
        gmtCreate: '2019-02-26 15:55',
        gmtUpdate: '2020-05-22 09:32',
        id: '1',
        manageUserRange: 'RU01',
        name: '系统管理员',
        status: '1',
        type: 'system_role',
        updateUser: '241218316498110100'
      }
    }
  },
  {
    url: '/role/users/list/1',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            account: '1',
            email: 'admin@chamc.com.cn',
            id: '1',
            mobile: '11111111111',
            name: '管理员',
            officePhone: null,
            orgCode: 'test',
            orgCodePath: 'ORG100000002|test|test',
            orgId: '1',
            orgName: '测试',
            orgNamePath: '中国华融|测试|测试',
            status: '1'
          },
          {
            account: 'zhangsan@chamc.com.cn@27640',
            email: 'zhangsan@chamc.com.cn',
            id: '241218316498110100',
            mobile: '',
            name: 'MOCK11',
            officePhone: '',
            orgCode: 'ORG100002274',
            orgCodePath: 'ORG100000002|ORG900000002|ORG100002267|ORG100002274',
            orgId: '241218254338524818',
            orgName: '软件开发部',
            orgNamePath: '中国华融|子公司|华融科技|软件开发部',
            status: '1'
          }
        ],
        first: true,
        last: true,
        number: 0,
        numberOfElements: 3,
        size: 20,
        sort: null,
        totalElements: '3',
        totalPages: 1
      }
    }
  },
  {
    url: '/user/org/parentCode',
    type: 'get',
    response: _ => {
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
    }
  },
  {
    url: '/role/users',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/role/users',
    type: 'get',
    response: _ => {
      return [
        {
          account: 'zhangsan@chamc.com.cn@25032',
          email: 'zhangsan@chamc.com.cn',
          id: '241218301708994192',
          mobile: '',
          name: '张三',
          officePhone: '',
          orgCode: 'ORG100002474',
          orgCodePath: 'ORG100000002|ORG900000002|ORG100002267|ORG100002474',
          orgId: '241218253197674136',
          orgName: '团委工作组',
          orgNamePath: '中国华融|子公司|华融科技|团委',
          status: '1'
        },
        {
          account: 'zhangsan@28115',
          email: 'zhangsan@chamc.com.cn',
          id: '241218302820484757',
          mobile: '',
          name: '德勤审计(重庆分公司)',
          officePhone: '',
          orgCode: 'ORG100000008',
          orgCodePath: 'ORG100000002|ORG900000001|ORG100000008',
          orgId: '241218253482886801',
          orgName: '华融重庆分公司',
          orgNamePath: '中国华融|分公司|重庆分公司',
          status: '1'
        }
      ]
    }
  },
  {
    url: '/role/roleMenus',
    type: 'get',
    response: _ => [
      {
        address: '',
        checked: false,
        code: 'workflow',
        id: '84211620228892848',
        level: 1,
        name: '我们任务',
        pId: null,
        pid: null,
        type: 'menu'
      },
      {
        address: 'workflow/taskList',
        checked: false,
        code: 'taskList',
        id: '84211954363926704',
        level: 2,
        name: '我的待办',
        pId: '84211620228892848',
        pid: '84211620228892848',
        type: 'menu'
      },
      {
        address: 'workflow/doneList',
        checked: false,
        code: 'doneList',
        id: '84212338318903472',
        level: 2,
        name: '我的已办',
        pId: '84211620228892848',
        pid: '84211620228892848',
        type: 'menu'
      },
      {
        address: 'workflow/taskInfo',
        checked: false,
        code: 'taskInfo',
        id: '162605365520893696',
        level: 2,
        name: '待办详情页',
        pId: '84211620228892848',
        pid: '84211620228892848',
        type: 'page'
      }
    ]
  },
  {
    url: '/role/detail',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/role/delete',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/common/system/property/tenant',
    type: 'get',
    response: _ => {
      return 'questionnaire'
    }
  },
  {
    url: '/common/system/property/syncTyp',
    type: 'get',
    response: _ => {
      return 'rest'
    }
  }
]
