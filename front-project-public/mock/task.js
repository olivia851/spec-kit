export default [
  {
    url: '/workFlow/done/page',
    type: 'get',
    response: _ => {
      return {
        content: []
      }
    }
  },
  {
    url: '/workFlow/todo/',
    type: 'get',
    response: _ => {
      return {
        content: [
          {
            definitionName: '脚手架工作流示例',
            taskId: '5573793',
            name: '下一步（不指定范围单选）',
            createTime: '2020-06-09 10:35:35',
            dueDate: null,
            executionId: null,
            processInstance: {
              id: '5573777',
              superInstanceId: null,
              title: '工作流模块演示 【sdsad】',
              businessKey: '279198558432888128',
              definitionId: 'work_example:137:5265722',
              definitionName: '脚手架工作流示例',
              currentActivity: null,
              currentActivitys: [
                {
                  id: 'next03',
                  name: '下一步（不指定范围单选）',
                  first: false,
                  last: false,
                  subFirst: false
                }
              ],
              startTime: '2020-06-09 10:35:35',
              endTime: null,
              startParticipant: {
                id: 'zhangsan@chamc.com.cn@27633',
                code: null,
                name: '张三(华融科技)',
                org: 'ORG100000002|ORG900000002|ORG100002267|ORG100002274',
                orgName: '中国华融|子公司|华融科技|软件开发部',
                type: null
              },
              suspensionState: 'ACTIVE',
              instanceState: 'RUNNING'
            },
            operations: [
              {
                op: 'reject',
                text: '回退至上一步',
                key: 'lastTask',
                url: 'business/demo/formDemo/workflow/todoBmp',
                available: true,
                userRange: null,
                plural: false,
                needUserId: false
              },
              {
                op: 'delegate',
                text: '转发',
                key: 'relay',
                url: 'business/demo/formDemo/workflow/todoBmp',
                available: true,
                userRange: null,
                plural: false,
                needUserId: true
              },
              {
                op: 'delegate',
                text: '转办',
                key: 'relay',
                url: 'business/demo/formDemo/workflow/todoBmp',
                available: true,
                userRange: null,
                plural: false,
                needUserId: true
              },
              {
                op: 'rejectToSpecified',
                text: '退回指定节点',
                key: 'appointTask',
                url: 'business/demo/formDemo/workflow/todoBmp',
                available: true,
                userRange: null,
                plural: false,
                needUserId: false
              },
              {
                op: 'assign',
                text: '下一步',
                key: 'assign',
                url: 'business/demo/formDemo/workflow/todoBmp',
                available: true,
                userRange: null,
                plural: true,
                needUserId: true
              }
            ],
            activity: {
              id: 'next03',
              name: '下一步（不指定范围单选）',
              first: false,
              last: false,
              subFirst: false
            },
            pcUrl: 'business/demo/formDemo/page/formDemoManage',
            mobileUrl: '',
            checkDate: null,
            createName: '张三(华融科技)',
            createOrg: '中国华融|子公司|华融科技|软件开发部'
          }
        ]
      }
    }
  },
  {
    url: '/workFlow/form/workflowDetail',
    type: 'get',
    response: _ => {
      return [
        {
          taskName: '提交',
          operator: 'zhangsan@chamc.com.cn@27633',
          userName: '张三(华融科技)',
          taskStatusName: 'WD01',
          activityId: 'submit',
          startTime: '2020-06-09 10:35:35',
          endTime: '2020-06-09 10:35:35',
          comment: '测试发起流程的评论',
          operateCode: 'COMPLETED',
          operateName: '下一步'
        },
        {
          taskName: '下一步（不指定范围单选）',
          operator: null,
          userName: '张三',
          taskStatusName: 'WD03',
          activityId: 'next03',
          startTime: '2020-06-09 10:35:35',
          endTime: null,
          comment: null,
          operateCode: null,
          operateName: null
        }
      ]
    }
  },
  {
    url: '/workflow-page/diagram',
    type: 'get',
    response: _ => {
      return '流程图'
    }
  }
]
