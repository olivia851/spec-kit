/**
 * 计算与仪表板API
 * @module api/calculation
 */

import request from '@/utils/request'

/**
 * 计算单个系统得分
 * @param {number} systemId - 系统ID
 * @param {string} period - 周期（YYYY-MM）
 * @returns {Promise} 返回Promise对象
 */
export function calculateSystem(systemId, period) {
  return request({
    url: '/api/calculate/system',
    method: 'post',
    data: { systemId, period }
  })
}

/**
 * 重新计算所有系统得分
 * @returns {Promise} 返回Promise对象
 */
export function recalculateAll() {
  return request({
    url: '/api/calculate/recalculate',
    method: 'post'
  })
}

/**
 * 获取计算结果列表
 * @param {Object} params - 查询参数
 * @param {number} params.systemId - 系统ID
 * @param {string} params.period - 周期
 * @param {number} params.page - 页码
 * @param {number} params.size - 每页大小
 * @returns {Promise} 返回Promise对象
 */
export function getCalculationResults(params) {
  return request({
    url: '/api/calculate/results',
    method: 'get',
    params
  })
}

/**
 * 获取仪表板数据
 * @param {Object} params - 查询参数
 * @param {number} params.systemId - 系统ID（可选）
 * @param {string} params.period - 周期（YYYY-MM）
 * @returns {Promise} 返回Promise对象
 */
export function getDashboardData(params) {
  return request({
    url: '/api/dashboard',
    method: 'get',
    params
  })
}

/**
 * 获取维度得分
 * @param {number} systemId - 系统ID
 * @param {string} period - 周期
 * @param {string} dimension - 维度编码
 * @returns {Promise} 返回Promise对象
 */
export function getDimensionScore(systemId, period, dimension) {
  return request({
    url: '/api/calculate/dimension-score',
    method: 'get',
    params: { systemId, period, dimension }
  })
}

/**
 * 获取指标得分
 * @param {number} systemId - 系统ID
 * @param {string} period - 周期
 * @param {number} indicatorId - 指标ID
 * @returns {Promise} 返回Promise对象
 */
export function getIndicatorScore(systemId, period, indicatorId) {
  return request({
    url: '/api/calculate/indicator-score',
    method: 'get',
    params: { systemId, period, indicatorId }
  })
}

export default {
  calculateSystem,
  recalculateAll,
  getCalculationResults,
  getDashboardData,
  getDimensionScore,
  getIndicatorScore
}
