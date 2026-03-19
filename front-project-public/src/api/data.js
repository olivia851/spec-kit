/**
 * 数据录入API
 * @module api/data
 */

import request from '@/utils/request'

/**
 * 获取数据列表
 * @param {Object} params - 查询参数
 * @param {number} params.systemId - 系统ID
 * @param {number} params.indicatorId - 指标ID
 * @param {string} params.period - 周期（YYYY-MM）
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页大小
 * @returns {Promise} 返回Promise对象
 */
export function getDataList(params) {
  return request({
    url: '/api/data/list',
    method: 'get',
    params
  })
}

/**
 * 获取数据详情
 * @param {number} id - 数据ID
 * @returns {Promise} 返回Promise对象
 */
export function getData(id) {
  return request({
    url: `/api/data/${id}`,
    method: 'get'
  })
}

/**
 * 创建数据记录
 * @param {Object} data - 数据记录
 * @param {number} data.systemId - 系统ID
 * @param {number} data.indicatorId - 指标ID
 * @param {string} data.period - 周期（YYYY-MM）
 * @param {number} data.actualValue - 实际值
 * @param {string} data.remarks - 备注
 * @param {string} data.dataSource - 数据来源
 * @returns {Promise} 返回Promise对象
 */
export function createData(data) {
  return request({
    url: '/api/data/create',
    method: 'post',
    data
  })
}

/**
 * 批量创建数据记录
 * @param {Array<Object>} dataList - 数据记录列表
 * @returns {Promise} 返回Promise对象
 */
export function batchCreateData(dataList) {
  return request({
    url: '/api/data/batch',
    method: 'post',
    data: dataList
  })
}

/**
 * 更新数据记录
 * @param {number} id - 数据ID
 * @param {Object} data - 数据记录
 * @returns {Promise} 返回Promise对象
 */
export function updateData(id, data) {
  return request({
    url: `/api/data/update/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除数据记录
 * @param {number} id - 数据ID
 * @returns {Promise} 返回Promise对象
 */
export function deleteData(id) {
  return request({
    url: `/api/data/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 导入Excel文件
 * @param {File} file - Excel文件
 * @returns {Promise} 返回Promise对象
 */
export function importExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  
  return request({
    url: '/api/data/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

/**
 * 下载导入模板
 * @returns {Promise} 返回Promise对象，blob类型
 */
export function downloadTemplate() {
  return request({
    url: '/api/data/template',
    method: 'get',
    responseType: 'blob'
  })
}

/**
 * 批量删除数据记录
 * @param {Array<number>} ids - 数据ID列表
 * @returns {Promise} 返回Promise对象
 */
export function batchDeleteData(ids) {
  return request({
    url: '/api/data/batch-delete',
    method: 'post',
    data: { ids }
  })
}

/**
 * 获取指定系统和指标的数据
 * @param {number} systemId - 系统ID
 * @param {number} indicatorId - 指标ID
 * @returns {Promise} 返回Promise对象
 */
export function getDataBySystemAndIndicator(systemId, indicatorId) {
  return request({
    url: '/api/data/by-system-indicator',
    method: 'get',
    params: { systemId, indicatorId }
  })
}

/**
 * 获取指定系统的所有数据
 * @param {number} systemId - 系统ID
 * @returns {Promise} 返回Promise对象
 */
export function getDataBySystem(systemId) {
  return request({
    url: '/api/data/by-system',
    method: 'get',
    params: { systemId }
  })
}

/**
 * 审核数据记录
 * @param {number} id - 数据ID
 * @param {string} auditStatus - 审核状态（APPROVED/REJECTED）
 * @param {string} auditOpinion - 审核意见
 * @returns {Promise} 返回Promise对象
 */
export function auditData(id, auditStatus, auditOpinion) {
  return request({
    url: `/api/data/audit/${id}`,
    method: 'put',
    data: { auditStatus, auditOpinion }
  })
}

export default {
  getDataList,
  getData,
  createData,
  batchCreateData,
  updateData,
  deleteData,
  importExcel,
  downloadTemplate,
  batchDeleteData,
  getDataBySystemAndIndicator,
  getDataBySystem,
  auditData
}
