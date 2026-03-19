/**
 * 系统管理API
 * @module api/system
 */

import request from '@/utils/request'

/**
 * 获取系统列表
 * @param {Object} params - 查询参数
 * @param {string} params.name - 系统名称（模糊查询）
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页大小
 * @returns {Promise} 返回Promise对象
 */
export function getSystemList(params) {
  return request({
    url: '/api/systems/list',
    method: 'get',
    params
  })
}

/**
 * 获取系统详情
 * @param {number} id - 系统ID
 * @returns {Promise} 返回Promise对象
 */
export function getSystem(id) {
  return request({
    url: `/api/systems/${id}`,
    method: 'get'
  })
}

/**
 * 创建系统
 * @param {Object} data - 系统数据
 * @param {string} data.systemName - 系统名称
 * @param {string} data.systemCode - 系统编码
 * @param {string} data.systemDesc - 系统描述
 * @param {string} data.owner - 负责人
 * @param {string} data.ownerEmail - 负责人邮箱
 * @returns {Promise} 返回Promise对象
 */
export function createSystem(data) {
  return request({
    url: '/api/systems/create',
    method: 'post',
    data
  })
}

/**
 * 更新系统
 * @param {number} id - 系统ID
 * @param {Object} data - 系统数据
 * @returns {Promise} 返回Promise对象
 */
export function updateSystem(id, data) {
  return request({
    url: `/api/systems/update/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除系统
 * @param {number} id - 系统ID
 * @returns {Promise} 返回Promise对象
 */
export function deleteSystem(id) {
  return request({
    url: `/api/systems/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 验证系统编码是否可用
 * @param {string} systemCode - 系统编码
 * @returns {Promise} 返回Promise对象，data为boolean类型
 */
export function validateSystemCode(systemCode) {
  return request({
    url: '/api/systems/validate',
    method: 'get',
    params: { systemCode }
  })
}

/**
 * 批量删除系统
 * @param {Array<number>} ids - 系统ID列表
 * @returns {Promise} 返回Promise对象
 */
export function batchDeleteSystems(ids) {
  return request({
    url: '/api/systems/batch-delete',
    method: 'post',
    data: { ids }
  })
}

export default {
  getSystemList,
  getSystem,
  createSystem,
  updateSystem,
  deleteSystem,
  validateSystemCode,
  batchDeleteSystems
}
