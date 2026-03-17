export default [
  {
    url: 'exception/276297598270277440',
    type: 'get',
    response: config => {
      return {
        id: '276297598270277440',
        position:
          '10.65.48.116;zhangsan3.chamc.com.cn;com.chamc.common.sys.common.controller.SysLoginInfoController;errorLoginCountCheck',
        systemName: 'jsj-sys',
        message:
          'BussinessException(message=用户不存在或未设置登录信息，请您检查！) at com.chamc.common.sys.common.service.SysLoginInfoService.errorLoginCountCheck(SysLoginInfoService.java:71)',
        exceptionClass: 'com.chamc.boot.web.support.BussinessException',
        time: '2020-06-01 10:28:00',
        params: '{"email":["helinfang"]}',
        paramsDetail: null
      }
    }
  },
  {
    url: 'exception',
    type: 'get',
    response: config => {
      return {
        content: [
          {
            id: '276297598270277440',
            position:
              '10.65.48.116;zhangsan3.chamc.com.cn;com.chamc.common.sys.common.controller.SysLoginInfoController;errorLoginCountCheck',
            systemName: 'jsj-sys',
            message:
              'BussinessException(message=用户不存在或未设置登录信息，请您检查！) at com.chamc.common.sys.common.service.SysLoginInfoService.errorLoginCountCheck(SysLoginInfoService.java:71)',
            exceptionClass: 'com.chamc.boot.web.support.BussinessException',
            time: '2020-06-01 10:28:00',
            params: '{"email":["helinfang"]}',
            paramsDetail: null
          }
        ],
        last: true,
        totalElements: 1,
        totalPages: 1,
        number: 0,
        size: 20,
        sort: null,
        first: true,
        numberOfElements: 1
      }
    }
  }
]
