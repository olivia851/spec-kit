export default [
  // 模拟首页待办关注接口
  {
    url: '/user/task/attention',
    type: 'get',
    response: _ => {
      return {
        status: 200,
        data: {
          titleName: '我的关注',
          attention: [
            {
              name: '关于收购客户1项目的审批流程',
              status: '项目经理审核'
            },
            {
              name: '关于收购客户2项目的审批流程',
              status: '分管领导审批中'
            },
            {
              name: '关于收购客户3项目的审批流程',
              status: '总经理审批中'
            }
          ]
        }
      }
    }
  }
]
