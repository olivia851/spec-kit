export default [
  // 模拟常用入口接口
  {
    url: '/entry',
    type: 'get',
    response: _ => {
      return [
        {
          'id': '276347038028891968',
          'userId': '270245704112375624',
          'userName': null,
          'orgId': '270245604443129665',
          'orgName': null,
          'menuId': '84211954363926704',
          'menuName': '方案查询',
          'menuCode': 'taskList',
          'icon': 'icon iconfont ic-jiantou-xia-xi-l',
          'color': '#F7B51B',
          'url': 'workflow/taskList'
        }
      ]
    }
  }
]
