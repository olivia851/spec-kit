import { asyncRoutes, constantRoutes, multiDashBoard } from '@/router'
import { getMenus, getAllMenus } from '@/api/role'
import Layout from '@/layout'
/**
 * Use meta.role to determine if the current user has permission
 * @param roles
 * @param route
 */
function hasPermission(roles, route) {
  if (route.meta && route.meta.roles) {
    return roles.some(role => route.meta.roles.includes(role))
  } else {
    return true
  }
}

function generateMenus(commit, data) {
  let item
  const newMenu = []

  for (var i = 0, length = data.length; i < length; i++) {
    try {
      const path = data[i].path.replace('\\\\', '\\')
      item = {
        id: data[i].id,
        parentId: data[i].parentId,
        path: path,
        hidden: !!data[i].hidden,
        alwaysShow: data[i].alwaysShow,
        redirect: data[i].redirect && !data[i].leaf ? data[i].redirect === 'noRedirect' ? 'noRedirect' : '' : '',
        name: data[i].routeName.trim(),
        meta: {
          title: data[i].name,
          icon: data[i].icon,
          roles: ['admin'],
          noCache: data[i].noCache
        },
        sortOrder: data[i].sortOrder
      }
      if (data[i].isLink === '1') {
        if (data[i].innerLink === '1') {
          item.path = 'link/' + data[i].path.replace(/[^a-zA-Z]/g, '')
          item.meta['link'] = data[i].path
          item.component = () => import('@/views/link/index')
        }
      } else {
        const localComponent = !data[i].component ? '' : data[i].component.replace('@/views', '')
        item.component = (!localComponent) ? Layout : r => require.ensure([], () => r(require(`@/views${localComponent}`)), 'routerfiles_modules')
      }
      newMenu.push(item)
    } catch (error) {
      console.log(data[i], error)
    }
  }
  commit('SET_MENUS', newMenu)
  return newMenu
}

function buildDataWithChildren(menus) {
  var dataWithChildren = []
  var dataObj = {}
  menus.sort(function(a, b) {
    if (a.sortOrder > b.sortOrder) {
      return 1
    } else if (a.sortOrder < b.sortOrder) {
      return -1
    } else {
      return 0
    }
  })
  for (let i = 0; i < menus.length; i++) {
    menus[i].children = []
    dataObj[menus[i]['id']] = menus[i]
    if (menus[i].parentId == null) {
      dataWithChildren.push(menus[i])
    }
  }
  for (let i = 0; i < menus.length; i++) {
    if (menus[i].parentId != null) {
      if (dataObj[menus[i].parentId] == null) {
        continue
      }
      if (dataObj[menus[i].parentId].children == null) {
        // eslint-disable-next-line no-array-constructor
        dataObj[menus[i].parentId].children = new Array()
      }
      dataObj[menus[i].parentId].children.push(menus[i])
    }
  }
  return dataWithChildren
}

/**
 * Filter asynchronous routing tables by recursion
 * @param routes asyncRoutes
 * @param roles
 */
export function filterAsyncRoutes(routes, roles) {
  const res = []

  routes.forEach(route => {
    const tmp = { ...route }
    if (hasPermission(roles, tmp)) {
      if (tmp.children) {
        tmp.children = filterAsyncRoutes(tmp.children, roles)
      }
      res.push(tmp)
    }
  })

  return res
}

const state = {
  menus: [],
  routes: [],
  addRoutes: []
}

const mutations = {
  SET_MENUS: (state, menus) => {
    state.menus = menus
  },
  SET_ROUTES: (state, routes) => {
    state.addRoutes = routes
    state.routes = constantRoutes.concat(routes)
  }
}

function combineRoute(menus, authorities, name) {
  let accessedRoutes
  if (authorities.find(e => e.toUpperCase() === 'ROLE_ADMIN')) {
    accessedRoutes = multiDashBoard(name)['admin'].concat(menus).concat(asyncRoutes)
  } else {
    accessedRoutes = multiDashBoard(name)['normal'].concat(menus).concat(asyncRoutes)
  }
  return accessedRoutes
}
const actions = {
  generateRoutes({ commit }, { authorities, name }) {
    return new Promise(resolve => {
      const p1 = getMenus()
      const p2 = getAllMenus()
      Promise.all([p1, p2]).then((result) => {
        const userMenuList = result[0].data
        const allMenuList = result[1].data
        allMenuList.forEach(ami => {
          if (!userMenuList.find(umi => umi.id === ami.id)) {
            if (ami.component !== '') {
              ami.component = '@/views/403'
            }
          }
        })
        const menus = buildDataWithChildren(generateMenus(commit, userMenuList))
        const accessedRoutes = combineRoute(menus, authorities, name)
        // 把用户有权限的设置为菜单
        commit('SET_ROUTES', accessedRoutes)
        const allMenus = buildDataWithChildren(generateMenus(commit, allMenuList))
        const allAccessedRoutes = combineRoute(allMenus, authorities)
        // 但是路由需要为所有，才能判断403
        resolve(allAccessedRoutes)
      }).catch((err) => {
        console.log('getMenus err:', err)
      })
    })
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}
