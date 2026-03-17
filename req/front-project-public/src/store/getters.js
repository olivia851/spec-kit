import { parseTreeData } from 'chamc-web-modules/lib/modulesCommonJs'
const getters = {
  sidebar: state => state.app.sidebar,
  device: state => state.app.device,
  visitedViews: state => state.tagsView.visitedViews,
  cachedViews: state => state.tagsView.cachedViews,
  token: state => state.user.token,
  avatar: state => state.user.avatar,
  name: state => state.user.name,
  roles: state => state.user.roles,
  userInfo: state => state.user.userInfo,
  orgPathName: state => state.user.orgPathName,
  menus: state => state.permission.menus,
  permission_routes: state => state.permission.routes,
  allLeafDict: state => state.dict.allLeafDict,
  selectDict: state => state.dict.selectDict,
  dictCascaderData: state => parseTreeData(state.dict.allNonLeafDict, 'parentId'),
  effectiveSysConfig: state => state.sysConfig.effectiveSysConfig,
  authorities: state => state.user.authorities,
  allOrgList: state => state.org.allOrgList,
  allOrgCodeNameItem: state => state.org.allOrgCodeNameItem
}
export default getters
