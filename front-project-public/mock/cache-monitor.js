export default [
  {
    url: 'cache',
    type: 'get',
    response: _ => {
      return [{
        name: 'dictCache',
        nativeCache: 'simple',
        key: '',
        value: ''
      }, {
        name: 'dictTreeGetByCode',
        nativeCache: 'simple',
        key: 'vocation_type, data_status',
        value: '[行业], [数据状态]'
      }]
    }
  }, {
    url: 'cache/refresh',
    type: 'get',
    response: config => {
      return 'OK'
    }
  }
]
