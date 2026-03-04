import router from './router'
import { ElMessage } from 'element-plus'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { getToken } from '@/utils/auth'
import { isHttp, isPathMatch } from '@/utils/validate'
import { isRelogin } from '@/utils/request'
import useUserStore from '@/store/modules/user'
import useSettingsStore from '@/store/modules/settings'
import usePermissionStore from '@/store/modules/permission'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login', '/register', '/auth-redirect', '/bind', '/404', '/401']

const isWhiteList = (path) => {
  return whiteList.some(pattern => isPathMatch(pattern, path))
}

router.beforeEach((to, from, next) => {
  NProgress.start()
  console.log('[Permission] To:', to.path, 'From:', from.path)
  if (getToken()) {
    to.meta.title && useSettingsStore().setTitle(to.meta.title)
    /* has token*/
    if (to.path === '/login' || to.path === '/register') {
      const userStore = useUserStore()
      if (userStore.roles.length === 0) {
        userStore.getInfo().then(() => {
           // 已登录状态下访问 login/register，根据角色跳转
           redirectBasedOnRole(userStore.roles, next)
           NProgress.done()
        })
      } else {
         // 已登录状态下访问 login/register，根据角色跳转
         redirectBasedOnRole(userStore.roles, next)
         NProgress.done()
      }
    } else {
      const userStore = useUserStore()
      const permissionStore = usePermissionStore()
      
      if (userStore.roles.length === 0) {
        isRelogin.show = true
        userStore.getInfo().then(() => {
          isRelogin.show = false
          permissionStore.generateRoutes().then(accessRoutes => {
            accessRoutes.forEach(route => {
              if (!isHttp(route.path)) {
                router.addRoute(route)
              }
            })
            // check permission after routes generated
            if (checkRoleAccess(to, userStore.roles, next)) {
               next({ ...to, replace: true }) 
            }
          })
        }).catch(err => {
          userStore.logOut().then(() => {
            ElMessage.error(err)
            next({ path: '/' })
          })
        })
      } else {
        if (permissionStore.sidebarRouters.length === 0) {
           permissionStore.generateRoutes().then(accessRoutes => {
             accessRoutes.forEach(route => {
               if (!isHttp(route.path)) {
                 router.addRoute(route)
               }
             })
             if (checkRoleAccess(to, userStore.roles, next)) {
                next({ ...to, replace: true })
             }
           })
        } else {
           if (checkRoleAccess(to, userStore.roles, next)) {
              next()
           }
        }
      }
    }
  } else {
    // 没有token
    if (isWhiteList(to.path)) {
      // 在免登录白名单，直接进入
      next()
    } else {
      next(`/login?redirect=${to.fullPath}`) // 否则全部重定向到登录页
      NProgress.done()
    }
  }
})

// 辅助函数：基于角色重定向
function redirectBasedOnRole(roles, next) {
  console.log('[Permission] Redirecting based on roles:', roles)
  if (roles.includes('student')) next('/student')
  else if (roles.includes('teacher')) next('/teacher')
  else if (roles.includes('sys_admin') || roles.includes('admin') || roles.includes('comp_admin')) next('/sys-admin')
  else next('/index')
}

// 辅助函数：检查角色访问权限
function checkRoleAccess(to, roles, next) {
  if (to.meta && to.meta.roles && to.meta.roles.length > 0) {
    const hasRole = roles.some(role => to.meta.roles.includes(role))
    if (!hasRole) {
      // 无权限，重定向回自己的主页
      redirectBasedOnRole(roles, next)
      NProgress.done()
      return false
    }
  }
  return true
}

router.afterEach(() => {
  NProgress.done()
})
