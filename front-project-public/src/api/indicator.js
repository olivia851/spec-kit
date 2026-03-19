/**
 * 指标管理API
 * @module api/indicator
 */

import request from '@/utils/request'

/**
 * 获取指标列表
 * @param {Object} params - 查询参数
 * @param {string} params.dimension - 维度编码
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页大小
 * @returns {Promise} 返回Promise对象
 */
export function getIndicatorList(params) {
  return request({
    url: '/api/indicators/list',
    method: 'get',
    params
  })
}

/**
 * 获取指标详情
 * @param {number} id - 指标ID
 * @returns {Promise} 返回Promise对象
 */
export function getIndicator(id) {
  return request({
    url: `/api/indicators/${id}`,
    method: 'get'
  })
}

/**
 * 创建指标
 * @param {Object} data - 指标数据
 * @param {string} data.indicatorName - 指标名称
 * @param {string} data.indicatorCode - 指标编码
 * @param {string} data.dimension - 维度编码
 * @param {string} data.nature - 指标性质（positive/negative）
 * @param {number} data.weight - 权重（0-1）
 * @param {string} data.formula - 计算公式
 * @param {string} data.dataSource - 数据来源
 * @param {string} data.calculationMethod - 计算方式
 * @returns {Promise} 返回Promise对象
 */
export function createIndicator(data) {
  return request({
    url: '/api/indicators/create',
    method: 'post',
    data
  })
}

/**
 * 更新指标
 * @param {number} id - 指标ID
 * @param {Object} data - 指标数据
 * @returns {Promise} 返回Promise对象
 */
export function updateIndicator(id, data) {
  return request({
    url: `/api/indicators/update/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除指标
 * @param {number} id - 指标ID
 * @returns {Promise} 返回Promise对象
 */
export function deleteIndicator(id) {
  return request({
    url: `/api/indicators/delete/${id}`,
    method: 'delete'
  })
}

/**
 * 批量更新指标权重
 * @param {Array<Object>} weights - 权重列表
 * @param {number} weights[].id - 指标ID
 * @param {number} weights[].weight - 权重值（0-1）
 * @returns {Promise} 返回Promise对象
 */
export function updateIndicatorWeights(weights) {
  return request({
    url: '/api/indicators/weights',
    method: 'put',
    data: { weights }
  })
}

/**
 * 获取维度下的所有指标
 * @param {string} dimension - 维度编码
 * @returns {Promise} 返回Promise对象
 */
export function getIndicatorsByDimension(dimension) {
  return request({
    url: '/api/indicators/by-dimension',
    method: 'get',
    params: { dimension }
  })
}

/**
 * 验证指标编码是否可用
 * @param {string} indicatorCode - 指标编码
 * @returns {Promise} 返回Promise对象，data为boolean类型
 */
export function validateIndicatorCode(indicatorCode) {
  return request({
    url: '/api/indicators/validate',
    method: 'get',
    params: { indicatorCode }
  })
}

/**
 * 批量删除指标
 * @param {Array<number>} ids - 指标ID列表
 * @returns {Promise} 返回Promise对象
 */
export function batchDeleteIndicators(ids) {
  return request({
    url: '/api/indicators/batch-delete',
    method: 'post',
    data: { ids }
  })
}

export default {
  getIndicatorList,
  getIndicator,
  createIndicator,
  updateIndicator,
  deleteIndicator,
  updateIndicatorWeights,
  getIndicatorsByDimension,
  validateIndicatorCode,
  batchDeleteIndicators
}
