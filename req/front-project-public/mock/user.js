import Mock from 'mockjs'
export default [
  {
    url: '/login/validate/img',
    type: 'get',
    response: _ => {
      return Mock.Random.image('200x100')
    }
  },
  // user logout
  {
    url: '/login/check',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/login/success',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/sys/login',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/sys/logout',
    type: 'post',
    response: _ => {
      return {
        code: 20000,
        data: 'success'
      }
    }
  },
  // 模拟脚手架currentUser接口
  {
    url: '/user/currentUser',
    type: 'get',
    response: _ => {
      return {
        id: '123456',
        orgId: '76251293029499223',
        orgCode: 'ORG100002274',
        orgName: '软件开发部',
        orgNamePath: '中国华融|子公司|华融科技|软件开发部',
        idPath: 'ORG100000002|ORG900000002|ORG100002267|ORG100002274',
        account: 'superman@chamc.com.cn@12345',
        domainAccount: 'superman',
        name: '测试_超级管理员',
        email: 'superman@chamc.com.cn',
        mobile: '',
        officePhone: '',
        status: '1',
        gmtUpdate: null,
        hasPassword: false,
        password: null,
        roles: [
          {
            id: '1',
            name: '系统管理员',
            code: 'ADMIN',
            desc: '拥有最高权限的系统管理员',
            status: '1',
            type: null,
            typeName: null
          }
        ],
        initRoles: [
          {
            id: '1',
            name: '系统管理员',
            code: 'ADMIN',
            desc: '拥有最高权限的系统管理员',
            status: '1',
            type: 'system_role',
            typeName: '系统角色'
          }
        ]
      }
    }
  },
  {
    url: '/ajaxLogin?',
    type: 'post',
    response: _ => {
      return 'OK'
    }
  },
  {
    url: '/login/ad-login-url',
    type: 'get',
    response: _ => {
      return 'http://localhost:8081/#/adLogin'
    }
  },
  {
    url: '/user/userOrgs',
    type: 'get',
    response: _ => {
      return [
        {
          id: '270245604443129665',
          code: 'ORG100002274',
          name: '软件开发部',
          type: 'DEPT',
          parentId: '270245604426352449',
          parentCode: 'ORG100002267',
          status: '1',
          sortOrder: '2736',
          leaf: false,
          orgLeaf: false,
          level: null,
          namePath: '中国华融|子公司|华融科技|软件开发部',
          idPath: 'ORG100000002|ORG900000002|ORG100002267|ORG100002274'
        }
      ]
    }
  },
  {
    url: '/common/system/currentUserInfo',
    type: 'get',
    response: _ => {
      return {
        userName: '张三',
        userAccount: 'zhangsan@chamc.com.cn@25419',
        orgInfo: {
          orgCode: 'ORG100002274',
          codePath: 'ORG100000002|ORG900000002|ORG100002267|ORG100002274',
          namePath: '中国华融|子公司|华融科技|软件开发部'
        },
        userRoles: ['normal_user'],
        authorities: [
          'ROLE_normal_user',
          'workflow',
          'taskList',
          'doneList',
          'taskManage',
          'taskInfo',
          'doneInfo',
          'fromDemo',
          'business:demo:formDemo:manage',
          'business:demo:formDemo:list',
          'workflow',
          'taskList',
          'doneList',
          'taskManage',
          'taskInfo',
          'doneInfo',
          'fromDemo',
          'business:demo:formDemo:manage',
          'business:demo:formDemo:list'
        ]
      }
    }
  }
]
