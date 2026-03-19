import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

/* Layout */
import Layout from '@/layout'

/**
 * Note: sub-menu only appear when route children.length >= 1
 *
 * hidden: true                   if set true, item will not show in the sidebar(default is false)
 * alwaysShow: true               if set true, will always show the root menu
 *                                if not set alwaysShow, when item has more than one children route,
 *                                it will becomes nested mode, otherwise not show the root menu
 * redirect: noRedirect           if set noRedirect will no redirect in the breadcrumb
 * name:'router-name'             the name is used by <keep-alive> (must set!!!)
 * meta : {
    roles: ['admin','editor']    control the page roles (you can set multiple roles)
    title: 'title'               the name show in sidebar and breadcrumb (recommend set)
    icon: 'svg-name'             the icon show in the sidebar
    breadcrumb: false            if set false, the item will hidden in breadcrumb(default is true)
    activeMenu: '/example/list'  if set path, the sidebar will highlight the path you set
  }
 */
const kmsTaskRoutes = [
  {
    path: '/kms/workflow/taskInfo',
    name: 'kmsTaskInfo',
    hidden: true,
    component: () => import('@/views/workflow/taskInfo/index'),
    meta: { title: '待办详情', icon: 'icon iconfont ic-hr-logo-l' }
  },
  {
    path: '/kms/workflow/doneInfo',
    name: 'kmsDoneInfo',
    hidden: true,
    component: () => import('@/views/workflow/doneInfo/index'),
    meta: { title: '已办详情', icon: 'icon iconfont ic-hr-logo-l' }
  },
  {
    path: '/kms/workflow/diagram/:instanceId(\\d+)',
    name: 'kmsDiagram',
    hidden: true,
    component: () => import('@/views/workflow/diagram/index'),
    meta: { title: '流程跟踪', icon: 'icon iconfont ic-hr-logo-l' }
  }
]

/**
 * constantRoutes
 * a base page that does not have permission requirements
 * all roles can be accessed
 */
export const constantRoutes = [
  {
    path: '/redirect',
    component: Layout,
    hidden: true,
    children: [
      {
        path: '/redirect/:path(.*)',
        component: () => import('@/views/redirect/index')
      }
    ]
  },
  {
    path: '/login',
    component: () => import('@/views/login/index'),
    hidden: true
  },
  {
    path: '/adLogin',
    component: () => import('@/views/adLogin/index'),
    hidden: true
  },
  {
    path: '/404',
    component: () => import('@/views/404'),
    hidden: true
  },
  ...kmsTaskRoutes
]

const inner403 = {
  path: '403',
  name: '403',
  component: () => import('@/views/403'),
  hidden: true,
  meta: { title: '403' }
}

const innerViews = [
  {
    path: 'OuterLink/:link',
    name: 'OuterLink',
    component: () => import('@/views/link/index'),
    hidden: true,
    meta: { title: '外部链接' }
  },
  {
    path: 'NoticeViewList',
    name: 'NoticeViewList',
    component: () => import('@/views/sys/notice/list/index'),
    hidden: true,
    meta: { title: '通知公告列表' }
  },
  {
    path: 'NewsViewList',
    name: 'NewsViewList',
    component: () => import('@/views/sys/setting/news/index'),
    hidden: true,
    meta: { title: '消息列表' }
  },
  {
    path: 'jobTableViewList',
    name: 'jobTableViewList',
    component: () => import('@/views/sys/jobTable/index'),
    hidden: true,
    meta: { title: '个人工作台' }
  }
]
export const multiDashBoard = function(name) {
  const dashboardList = {
    'admin': [{
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [{
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index'),
        meta: {
          title: name,
          icon: 'icon iconfont ic-hr-logo-l',
          logo: true,
          noCache: true // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
        }
      }
      ]
    }
    ],
    'normal': [{
      path: '/',
      component: Layout,
      redirect: '/dashboard',
      children: [{
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/indexNormal'),
        meta: {
          title: name,
          icon: 'icon iconfont ic-hr-logo-l',
          logo: true,
          noCache: true // 如果设置为true，则不会被 <keep-alive> 缓存(默认 false)
        }
      }
      ]
    }
    ]
  }
  Object.keys(dashboardList).map(e => {
    dashboardList[e].push({
      path: '/examples',
      component: () => import('@/views/formExample/example/index')
    })
    dashboardList[e][0].children = dashboardList[e][0].children.concat([inner403]).concat(innerViews)
  })
  return dashboardList
}

/**
 * asyncRoutes
 * the routes that need to be dynamically loaded based on user roles
 */
export const asyncRoutes = [
  // 评价系统路由
  {
    path: '/evaluation',
    component: Layout,
    redirect: '/evaluation/dashboard',
    meta: {
      title: '系统评价',
      icon: 'icon iconfont ic-data-analysis'
    },
    children: [
      {
        path: 'dashboard',
        name: 'EvaluationDashboard',
        component: () => import('@/views/dashboard/evaluation'),
        meta: {
          title: '评价仪表板',
          icon: 'icon iconfont ic-monitor'
        }
      }
    ]
  },
  
  // 404 page must be placed at the end !!!
  { path: '*', redirect: '/404', hidden: true }
]

const createRouter = () => new Router({
  // mode: 'history', // require service support
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

const router = createRouter()

// Detail see: https://github.com/vuejs/vue-router/issues/1234#issuecomment-357941465
export function resetRouter() {
  const newRouter = createRouter()
  router.matcher = newRouter.matcher // reset router
}

export default router
