export default [
  {
    url: '/sys/config/54526950708975600',
    type: 'get',
    response: config => {
      return {
        id: '54526950708975600',
        code: 'exception_message_send',
        description: '系统异常邮件发送配置',
        status: '1',
        value: '1',
        createUser: '16438779526253420',
        gmtCreate: '2018-09-28 11:10',
        updateUser: '16438780037958496',
        gmtUpdate: '2018-10-18 16:34'
      }
    }
  }, {
    url: '/sys/config',
    type: 'get',
    response: config => {
      return [{
        id: '54526950708975600',
        code: 'exception_message_send',
        description: '系统异常邮件发送配置',
        status: '1',
        value: '1',
        createUser: '16438779526253420',
        gmtCreate: '2018-09-28 11:10',
        updateUser: '16438780037958496',
        gmtUpdate: '2018-10-18 16:34'
      }, {
        id: '69382618251210336',
        code: 'max_error_login_times',
        description: '一定时间间隔内允许的最大错误登录次数',
        status: '1',
        value: '5',
        createUser: '16438779526253420',
        gmtCreate: '2018-11-08 11:01',
        updateUser: '16438779526253420',
        gmtUpdate: '2018-11-08 14:32'
      }, {
        id: '183530941727246080',
        code: 'workflow_refresh_flag',
        description: '待办列表是否需要自动刷新',
        status: '1',
        value: 'false',
        createUser: '112149917705799048',
        gmtCreate: '2019-09-19 10:46',
        updateUser: '112149917705799048',
        gmtUpdate: '2019-09-19 10:46'
      },
      {
        'id': '114731775496914304',
        'code': 'system_name_title',
        'description': '设置首页和登录页面系统名称显示',
        'status': '1',
        'value': '软件开发平台2.0',
        'createUser': '16438779526253420',
        'gmtCreate': '2019-03-13T19:23:06.000+0000',
        'updateUser': '16438779526253420',
        'gmtUpdate': '2019-03-14T15:49:34.000+0000'
      }]
    }
  }, {
    url: '/sys/config',
    type: 'post',
    response: config => {
      return 'OK'
    }
  }, {
    url: 'sys/config/delete/54526950708975600',
    type: 'get',
    response: config => {
      return 'OK'
    }
  }, {
    url: 'sys/config/updateStatus',
    type: 'post',
    response: config => {
      return 'OK'
    }
  }
]
