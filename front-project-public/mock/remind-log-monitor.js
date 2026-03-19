export default [
  {
    url: 'sys/setting/remindLog/274472466446911296',
    type: 'get',
    response: config => {
      return {
        id: '274472466446911296',
        businessName: '工作流待办',
        businessKey: '5391661',
        remindType: 'RT01',
        remindTitle: '待办提醒',
        remindContent: '您在<b>【开发者平台脚手架系统】</b>有新的待办任务，需要您办理。',
        remindUserAccount: '[zhangsan@chamc.com.cn@25419]',
        remindStatus: 'RS01',
        failReason: null,
        gmtCreate: '2020-05-27 09:35:35'
      }
    }
  },
  {
    url: 'sys/setting/remindLog',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            id: '274472466446911296',
            businessName: '工作流待办',
            businessKey: '5391661',
            remindType: 'RT01',
            remindTitle: '待办提醒',
            remindContent: '您在<b>【开发者平台脚手架系统】</b>有新的待办任务，需要您办理。',
            remindUserAccount: '[zhangsan@chamc.com.cn@25419]',
            remindStatus: 'RS01',
            failReason: null,
            gmtCreate: '2020-05-27 09:35:35'
          },
          {
            id: '274472466446911297',
            businessName: '工作流待办',
            businessKey: '5391661',
            remindType: 'RT02',
            remindTitle: '待办提醒',
            remindContent: '您在<b>【开发者平台脚手架系统】</b>有新的待办任务，需要您办理。',
            remindUserAccount: '[zhangsan@chamc.com.cn@25419]',
            remindStatus: 'RS01',
            failReason: null,
            gmtCreate: '2020-05-27 11:11:43'
          }
        ],
        totalElements: 4,
        last: true,
        totalPages: 1,
        number: 0,
        size: 20,
        sort: null,
        first: true,
        numberOfElements: 4
      }
    }
  },
  {
    url: 'sys/setting/remindLog/export',
    type: 'post',
    response: config => {
      return 'OK'
    }
  },
  {
    url: 'sys/setting/template/remindLog-import.xlsx',
    type: 'get',
    response: config => {
      return 'OK'
    }
  }
]
