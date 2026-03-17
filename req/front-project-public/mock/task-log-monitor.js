export default [
  {
    url: '/sys/setting/taskResult',
    type: 'get',
    response: config => {
      return {
        content: [
          {
            id: '276294327937893696',
            taskId: '276294051835249984',
            taskName: '调度功能测试',
            taskGroup: 'TG01',
            startTime: '2020-06-01 00:00:00',
            endTime: '2020-06-01 00:00:00',
            taskResult: '成功',
            reason: '测试样例执行代码',
            remark: null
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
