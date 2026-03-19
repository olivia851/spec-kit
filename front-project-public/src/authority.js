export function hasAuthority(key, permissionData) {
  if (
    !permissionData ||
    !Object.prototype.hasOwnProperty.call(permissionData, key) ||
    permissionData[key] === 'UNAUTHORIZED'
  ) {
    return false
  }
  return true
}
export function disabledAuthority(key, permissionData) {
  if (!!key && !!permissionData) {
    if (key in permissionData) {
      if (permissionData[key] === 'READ') {
        return true
      }
      if (permissionData[key] === 'EDIT') {
        return false
      }
    }
  } else {
    return true
  }
}

export function subTableAuthority(key, permissionData) {
  if (!!permissionData && Object.prototype.hasOwnProperty.call(permissionData, 'subtable')) {
    const subtable = permissionData['subtable'][key]
    if (!!subtable && subtable['permission'] === 'EDIT') {
      return true
    }
  }
  return false
}

export function Capitalized(str) {
  // 正则法
  str = str.toLowerCase()
  var reg = /\b(\w)|\s(\w)/g // \b判断边界\s判断空格
  return str.replace(reg, function(m) {
    return m.toUpperCase()
  })
}
