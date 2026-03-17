export default [
  {
    url: '/user/job',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/268795221304722016',
    type: 'get',
    response: config => {
      return {
        id: '268795221304722016',
        jobContent: '新增一个停用的',
        jobDate: '2020-05-04',
        stopUsing: false
      }
    }
  },
  {
    url: '/user/job/268739305045803616',
    type: 'get',
    response: config => {
      return {
        id: '268739305045803616',
        jobContent: '这是测试新增工作内容02',
        jobDate: '2020-05-11',
        stopUsing: false
      }
    }
  },
  {
    url: '/user/job/268789261471367776',
    type: 'get',
    response: config => {
      return {
        id: '268789261471367776',
        jobContent: '这是测试新增工作内容01222',
        jobDate: '2020-05-11',
        stopUsing: true
      }
    }
  },
  {
    url: '/user/job/268793065742844512',
    type: 'get',
    response: config => {
      return {
        id: '268793065742844512',
        jobContent: '这是测试新增工作内容0144444',
        jobDate: '2020-05-11',
        stopUsing: false
      }
    }
  },
  {
    url: '/user/job',
    type: 'get',
    response: _ => {
      return {
        content: [{
          id: '268795221304722016',
          jobContent: '新增一个停用的',
          jobDate: '2020-05-04',
          stopUsing: false
        }, {
          id: '268739305045803616',
          jobContent: '这是测试新增工作内容02',
          jobDate: '2020-05-11',
          stopUsing: false
        }, {
          id: '268789261471367776',
          jobContent: '这是测试新增工作内容01222',
          jobDate: '2020-05-11',
          stopUsing: true
        }, {
          id: '268793065742844512',
          jobContent: '这是测试新增工作内容0144444',
          jobDate: '2020-05-11',
          stopUsing: false
        }],
        first: true,
        last: true,
        number: 0,
        numberOfElements: 20,
        size: 20,
        sort: null,
        totalElements: '4',
        totalPages: 1
      }
    }
  },
  {
    url: '/user/job/268795221304722016/status',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/268739305045803616/status',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/268789261471367776/status',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/268793065742844512/status',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/delete/268795221304722016',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/delete/268739305045803616',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/delete/268789261471367776',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: '/user/job/delete/268793065742844512',
    type: 'post',
    response: config => {
      return 'OK'
    }
  }
]
