/**
 * 获取随机数
 * @param {Number} length 随机数长度
 */
export function random(length) {
  var str = Math.random().toString(36).substr(2)
  if (str.length >= length) {
    return str.substr(0, length)
  }
  str += random(length - str.length)
  return str
}

/*
 * 獲取列表頁面table的高度
*/
export function computeTableHeight() {
  let navbarHeight = 0 // 系统框架navbar的高度
  let tagsHeigth = 0 // 系统框架tags的高度
  let searchTitle = 0 // 查询条件高度
  let contentTitle = 0 // 查询结果的头部高度
  let pageContent = 0 // 翻页控件高度
  // 如果存在系统框架navbar，计算navbar的高度
  if (document.getElementsByClassName('navbar').length > 0) {
    navbarHeight = parseInt(document.getElementsByClassName('navbar')[0].offsetHeight)
  }
  // 如果存在系统框架tags，则计算其高度
  if (document.getElementsByClassName('tags-view-container').length > 0) {
    tagsHeigth = parseInt(document.getElementsByClassName('tags-view-container')[0].offsetHeight)
  }
  // 如果存在查询条件，则计算其高度
  if (document.getElementsByClassName('common-search-form').length > 0) {
    searchTitle = parseInt(document.getElementsByClassName('common-search-form')[0].offsetHeight)
  }
  // 如果存在查询结果的头部，则计算其高度
  if (document.getElementsByClassName('common-title').length > 0) {
    contentTitle = parseInt(document.getElementsByClassName('common-title')[0].offsetHeight)
  }
  // 如果存在分页组件，则计算其高度
  if (document.getElementsByClassName('el-pagination').length > 0) {
    pageContent = parseInt(document.getElementsByClassName('el-pagination')[0].offsetHeight)
  }
  const totalHeight = navbarHeight + tagsHeigth + searchTitle + contentTitle + pageContent + 20
  const tableHeight = window.innerHeight - totalHeight
  return tableHeight
}

/*
判断一个变量是否为空
 */
export function isEmpty(value) {
  // 先判断参数的类型：字符串、数组、对象
  const valueType = typeof value
  switch (valueType) {
    case 'undefined':
      return true
    case 'string':
      if (value === '') {
        return true
      } else {
        return false
      }
    case 'object':
      // null
      if (value === null) {
        return true
      } else if (Array.isArray(value) && value.lengh === 0) {
        // 数组
        return true
      } else if (value instanceof Function) {
        // 函数
        return false
      } else {
        // 其他js对象: json对象、Map、Set等
        return Object.keys(value).length === 0
      }
    default:
      return true
  }
}

/*
** 判断参数的数据类型
 */
export function getDataType(value) {
  const valueType = Object.prototype.toString.call(value).slice(8, -1)
  if (valueType === 'Null' || valueType === 'Undefined') {
    return valueType
  } else {
    return value.constructor.name
  }
}
