import request from '@/utils/request'

export function todo(taskId) {
  return request({
    url: '/workFlow/todo/' + taskId,
    method: 'get',
    params: {
      // assignedUserAccount: 'zhangsan@chamc.com.cn@25419'
    }
  })
}
/*
 * 查询流转明细
 * @param id: instanceId 流程实例id
 * @param allFlag: 是否查询所有流转明细，默认是false。主要是针对调用活动的流程，如果当前节点在调用活动内部，此标识是false时，流转明细中不展示主流程的节点信息
 **/
export function workflowDetail(id, allFlag = false) {
  return request({
    url: '/workFlow/form/workflowDetail',
    method: 'get',
    params: {
      id: id,
      all: allFlag
    }
  })
}
export function done(taskId) {
  return request({
    url: '/workFlow/done/' + taskId,
    method: 'get'
  })
}

export function getInstanceDetail(instanceId) {
  return request({
    url: '/workFlow/getInstanceDetail',
    method: 'get',
    params: {
      instanceId: instanceId
    }
  })
}
