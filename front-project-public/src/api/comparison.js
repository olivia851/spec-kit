/**
 * 对比分析API
 * @module api/comparison
 */

import request from '@/utils/request'

/**
 * 多系统对比分析
 * @param {Object} data - 对比参数
 * @param {Array<number>} data.systemIds - 系统ID列表（最多5个）
 * @param {string} data.period - 对比周期
 * @returns {Promise} 返回Promise对象
 */
export function compareSystems(data) {
  return request({
    url: '/api/compare/systems',
    method: 'post',
    data
  })
}

/**
 * 获取历史对比数据
 * @param {Object} params - 查询参数
 * @param {number} params.systemId - 系统ID
 * @param {string} params.startPeriod - 开始周期
 * @param {string} params.endPeriod - 结束周期
 * @returns {Promise} 返回Promise对象
 */
export function getHistoricalComparison(params) {
  return request({
    url: '/api/compare/history',
    method: 'get',
    params
  })
}

/**
 * 获取维度对比数据
 * @param {Object} params - 查询参数
 * @param {number} params.systemId - 系统ID
 * @param {string} params.period - 周期
 * @returns {Promise} 返回Promise对象
 */
export function getDimensionComparison(params) {
  return request({
    url: '/api/compare/dimensions',
    method: 'get',
    params
  })
}

export default {
  compareSystems,
  getHistoricalComparison,
  getDimensionComparison
}
