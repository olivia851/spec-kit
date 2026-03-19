export default [
  {
    url: 'imitateLoginLog/274570804403996416',
    type: 'get',
    response: config => {
      return {
        id: '274570804403996416',
        imitateUserAccount: 'zhangsan@chamc.com.cn@25419',
        imitateUserName: '张三',
        imitateUserOrg: '中国华融|子公司|华融科技|软件开发部',
        clientInfo: '0:0:0:0:0:0:0:1',
        operation: '',
        position: 'String com.chamc.common.sys.SysRouterController.userRoleListEdit()',
        requestTime: '2020-05-27 16:06:21',
        requestUrl: '/sys/userRoleEdit',
        params: '{}',
        paramsDetail: null
      }
    }
  },
  {
    url: 'imitateLoginLog/search',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            id: '274570804403996416',
            imitateUserAccount: 'zhangsan@chamc.com.cn@25419',
            imitateUserName: '张三',
            imitateUserOrg: '中国华融|子公司|华融科技|软件开发部',
            clientInfo: '0:0:0:0:0:0:0:1',
            operation: '',
            position: 'String com.chamc.common.sys.SysRouterController.userRoleListEdit()',
            requestTime: '2020-05-27 16:06:21',
            requestUrl: '/sys/userRoleEdit',
            params: '{}',
            paramsDetail: null
          },
          {
            id: '274570805091862272',
            imitateUserAccount: 'zhangsan@chamc.com.cn@25419',
            imitateUserName: '张三',
            imitateUserOrg: '中国华融|子公司|华融科技|软件开发部',
            clientInfo: '0:0:0:0:0:0:0:1',
            operation: '查询系统配置列表',
            position: 'ResponseEntity com.chamc.common.sys.common.controller.SysConfigController.getAllEffectConfig()',
            requestTime: '2020-05-27 16:06:21',
            requestUrl: '/sys/config/getEffective',
            params: '{}',
            paramsDetail: null
          }
        ],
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
  },
  {
    url: 'imitateLoginLog/delete/custom',
    type: 'post',
    response: config => {
      return 'OK'
    }
  }
]
