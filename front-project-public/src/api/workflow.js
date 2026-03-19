import request from '@/utils/request.js'
export function getNextConfig(queryParams) {
  return request({
    url: '/workFlow/nextConfigInfor',
    method: 'post',
    data: queryParams
  })
}

export function getCurrentConfig(queryParams) {
  return request({
    url: '/workFlow/currentConfigInfor',
    method: 'post',
    data: queryParams
  })
}

export function getNextUsers(queryParams) {
  return request({
    url: '/workFlow/getNextUsers',
    method: 'post',
    data: queryParams
  })
}
export function operateButton(operateParams, operateUrl) {
  return request({
    url: operateUrl,
    method: 'post',
    data: operateParams
  })
}
export function getVariablesByInstanceId(instanceId) {
  return request({
    url: '/workFlow/getAllVariables',
    method: 'get',
    params: { instanceId: instanceId }
  })
}
export function getVariablesByTaskId(taskId) {
  return request({
    url: '/workFlow/getVariables',
    method: 'get',
    params: { taskId: taskId }
  })
}
export function queryFirstConfig(queryParams) {
  return request({
    url: '/workFlow/firstInfor',
    method: 'post',
    data: queryParams
  })
}

export function getBackToReject(taskId) {
  return request({
    url: '/workFlow/todo/' + taskId + '/back-reject/activity',
    method: 'get'
  })
}

export function rejectNotes(taskId, definitionId, rejectType) {
  return request({
    url: '/workFlow/getRejectNotes?taskId=' + taskId + '&definitionId=' + definitionId + '&rejectType=' + rejectType,
    method: 'get'
  })
}

export function getVariableByName(instanceId, varName) {
  return request({
    url: '/workFlow/getVariableByName',
    method: 'get',
    params: {
      instanceId: instanceId,
      name: varName
    }
  })
}
