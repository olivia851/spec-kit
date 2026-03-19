
/**
 * 功能: 根据字典code获取字典name
 * param dictList 从store中获取的对应type的字典列表
 * param code 字典编码
*/
export function getDictName(dictList, code) {
  const codes = dictList
  let codeName = '--'
  if (codes && codes.length > 0) {
    codes.forEach(function(item, index) {
      if (item.code === code) {
        codeName = item.name
        return codeName
      }
    })
  }
  return codeName
}
