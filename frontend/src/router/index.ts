import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import { useUserStore } from '@/stores/user'

const Layout = () => import('@/layout/Index.vue')

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Index.vue'),
    meta: { hidden: true, title: '登录' }
  },
  {
    path: '/404',
    name: '404',
    component: () => import('@/views/error/404.vue'),
    meta: { hidden: true, title: '404' }
  },
  {
    path: '/403',
    name: '403',
    component: () => import('@/views/error/403.vue'),
    meta: { hidden: true, title: '403' }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    meta: { title: '首页', icon: 'House' },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Index.vue'),
        meta: { title: '工作台', icon: 'Monitor', affix: true }
      }
    ]
  },
  {
    path: '/system',
    component: Layout,
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'SysUser',
        component: () => import('@/views/system/user/Index.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'role',
        name: 'SysRole',
        component: () => import('@/views/system/role/Index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled' }
      },
      {
        path: 'menu',
        name: 'SysMenu',
        component: () => import('@/views/system/menu/Index.vue'),
        meta: { title: '菜单管理', icon: 'Menu' }
      },
      {
        path: 'dept',
        name: 'SysDept',
        component: () => import('@/views/system/dept/Index.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding' }
      },
      {
        path: 'dict',
        name: 'SysDict',
        component: () => import('@/views/system/dict/Index.vue'),
        meta: { title: '字典管理', icon: 'Notebook' }
      }
    ]
  },
  {
    path: '/monitor',
    component: Layout,
    redirect: '/monitor/operlog',
    meta: { title: '系统监控', icon: 'DataLine' },
    children: [
      {
        path: 'online',
        name: 'MonitorOnline',
        component: () => import('@/views/monitor/online/Index.vue'),
        meta: { title: '在线用户', icon: 'Connection' }
      },
      {
        path: 'operlog',
        name: 'MonitorOperLog',
        component: () => import('@/views/monitor/operlog/Index.vue'),
        meta: { title: '操作日志', icon: 'Document' }
      }
    ]
  },
  {
    path: '/tool',
    component: Layout,
    redirect: '/tool/gen',
    meta: { title: '系统工具', icon: 'Tools' },
    children: [
      {
        path: 'gen',
        name: 'ToolGen',
        component: () => import('@/views/tool/gen/Index.vue'),
        meta: { title: '代码生成', icon: 'MagicStick' }
      }
    ]
  },
  {
    path: '/demo',
    component: Layout,
    redirect: '/demo/order',
    meta: { title: '功能演示', icon: 'Present' },
    children: [
      {
        path: 'order',
        name: 'DemoOrder',
        component: () => import('@/views/demo/order/Index.vue'),
        meta: { title: '数据权限', icon: 'Tickets' }
      },
      {
        path: 'stock',
        name: 'DemoStock',
        component: () => import('@/views/demo/stock/Index.vue'),
        meta: { title: '多租户', icon: 'Shop' }
      },
      {
        path: 'leave',
        name: 'WorkflowLeave',
        component: () => import('@/views/workflow/leave/Index.vue'),
        meta: { title: '请假工作流', icon: 'Promotion' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/404' }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior: () => ({ left: 0, top: 0 })
})

router.beforeEach(async (to, _, next) => {
  NProgress.start()
  const userStore = useUserStore()
  const hasToken = userStore.token

  if (hasToken) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      const hasRoles = userStore.roles.length > 0
      if (hasRoles) {
        next()
      } else {
        try {
          await userStore.getUserInfo()
          next({ ...to, replace: true })
        } catch (error) {
          await userStore.logout()
          next({ path: '/login', query: { redirect: to.fullPath } })
          NProgress.done()
        }
      }
    }
  } else {
    if (['/login', '/404', '/403'].includes(to.path)) {
      next()
    } else {
      next({ path: '/login', query: { redirect: to.fullPath } })
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router