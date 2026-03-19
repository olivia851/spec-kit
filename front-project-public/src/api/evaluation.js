// 评价指标体系相关API

import request from '@/utils/request'

/**
 * 系统管理API
 */
export const systemApi = {
  // 获取系统列表
  getSystemList: (params) => {
    return request({
      url: '/api/systems',
      method: 'get',
      params
    })
  },
  
  // 创建系统
  createSystem: (data) => {
    return request({
      url: '/api/systems',
      method: 'post',
      data
    })
  },
  
  // 更新系统
  updateSystem: (id, data) => {
    return request({
      url: `/api/systems/${id}`,
      method: 'put',
      data
    })
  },
  
  // 删除系统
  deleteSystem: (id) => {
    return request({
      url: `/api/systems/${id}`,
      method: 'delete'
    })
  }
}

/**
 * 指标管理API
 */
export const indicatorApi = {
  // 获取指标列表
  getIndicatorList: (params) => {
    return request({
      url: '/api/indicators',
      method: 'get',
      params
    })
  },
  
  // 获取指标详情
  getIndicator: (id) => {
    return request({
      url: `/api/indicators/${id}`,
      method: 'get'
    })
  },
  
  // 创建指标
  createIndicator: (data) => {
    return request({
      url: '/api/indicators',
      method: 'post',
      data
    })
  },
  
  // 更新指标
  updateIndicator: (id, data) => {
    return request({
      url: `/api/indicators/${id}`,
      method: 'put',
      data
    })
  },
  
  // 删除指标
  deleteIndicator: (id) => {
    return request({
      url: `/api/indicators/${id}`,
      method: 'delete'
    })
  }
}

/**
 * 数据录入API
 */
export const dataApi = {
  // 获取数据列表
  getDataList: (params) => {
    return request({
      url: '/api/data',
      method: 'get',
      params
    })
  },
  
  // 创建数据记录
  createData: (data) => {
    return request({
      url: '/api/data',
      method: 'post',
      data
    })
  },
  
  // 批量创建数据
  batchCreateData: (data) => {
    return request({
      url: '/api/data/batch',
      method: 'post',
      data
    })
  },
  
  // 更新数据
  updateData: (id, data) => {
    return request({
      url: `/api/data/${id}`,
      method: 'put',
      data
    })
  },
  
  // 删除数据
  deleteData: (id) => {
    return request({
      url: `/api/data/${id}`,
      method: 'delete'
    })
  }
}

/**
 * 计算API
 */
export const calculationApi = {
  // 计算单个系统得分
  calculateSystem: (systemId, period) => {
    return request({
      url: '/api/calculate/system',
      method: 'post',
      data: { systemId, period }
    })
  },
  
  // 重新计算
  recalculate: (resultId) => {
    return request({
      url: '/api/calculate/recalculate',
      method: 'post',
      data: { resultId }
    })
  },
  
  // 获取计算结果
  getCalculationResult: (params) => {
    return request({
      url: '/api/calculate/results',
      method: 'get',
      params
    })
  }
}

/**
 * 维度配置API
 */
export const dimensionApi = {
  // 获取维度列表
  getDimensionList: (params) => {
    return request({
      url: '/api/dimensions',
      method: 'get',
      params
    })
  },
  
  // 获取维度详情
  getDimension: (id) => {
    return request({
      url: `/api/dimensions/${id}`,
      method: 'get'
    })
  },
  
  // 创建维度
  createDimension: (data) => {
    return request({
      url: '/api/dimensions',
      method: 'post',
      data
    })
  },
  
  // 更新维度
  updateDimension: (id, data) => {
    return request({
      url: `/api/dimensions/${id}`,
      method: 'put',
      data
    })
  },
  
  // 删除维度
  deleteDimension: (id) => {
    return request({
      url: `/api/dimensions/${id}`,
      method: 'delete'
    })
  },
  
  // 批量更新维度权重
  updateDimensionWeights: (data) => {
    return request({
      url: '/api/dimensions/weights',
      method: 'put',
      data
    })
  }
}

/**
 * 仪表板API
 */
export const dashboardApi = {
  // 获取仪表板数据
  getDashboardData: (params) => {
    return request({
      url: '/api/dashboard',
      method: 'get',
      params
    })
  }
}

/**
 * 导入导出API
 */
export const importExportApi = {
  // 导入Excel
  importExcel: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    
    return request({
      url: '/api/import-export/import',
      method: 'post',
      data: formData,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  // 导出Excel
  exportExcel: (params) => {
    return request({
      url: '/api/import-export/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}

export default {
  systemApi,
  indicatorApi,
  dataApi,
  calculationApi,
  dashboardApi,
  importExportApi,
  dimensionApi
}