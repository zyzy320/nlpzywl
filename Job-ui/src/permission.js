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
    const userStore = useUserStore()
    const permissionStore = usePermissionStore()

    to.meta.title && useSettingsStore().setTitle(to.meta.title)

    if (to.path === '/login' || to.path === '/register') {
      if (userStore.roles.length === 0) {
        userStore.getInfo().then(() => {
          redirectBasedOnRole(userStore.roles, next)
          NProgress.done()
        })
      } else {
        redirectBasedOnRole(userStore.roles, next)
        NProgress.done()
      }
      return
    }

    if (userStore.roles.length === 0) {
      isRelogin.show = true
      userStore.getInfo().then(() => {
        isRelogin.show = false
        if (shouldForceLoginForIndex(to, userStore.roles)) {
          userStore.logOut().then(() => {
            next(`/login?redirect=${to.fullPath}`)
            NProgress.done()
          })
          return
        }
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
      }).catch(err => {
        userStore.logOut().then(() => {
          ElMessage.error(err)
          next({ path: '/' })
        })
      })
      return
    }

    if (shouldForceLoginForIndex(to, userStore.roles)) {
      userStore.logOut().then(() => {
        next(`/login?redirect=${to.fullPath}`)
        NProgress.done()
      })
      return
    }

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
    } else if (checkRoleAccess(to, userStore.roles, next)) {
      next()
    }
  } else if (isWhiteList(to.path)) {
    next()
  } else {
    next(`/login?redirect=${to.fullPath}`)
    NProgress.done()
  }
})

function redirectBasedOnRole(roles, next) {
  console.log('[Permission] Redirecting based on roles:', roles)
  if (roles.includes('student') || roles.includes('candidate')) next('/candidate')
  else if (roles.includes('teacher') || roles.includes('enterprise')) next('/enterprise')
  else if (roles.includes('sys_admin') || roles.includes('admin') || roles.includes('comp_admin')) next('/sys-admin/data-governance')
  else next('/index')
}

function shouldForceLoginForIndex(to, roles) {
  return to.path === '/index' && !isAdminOnlyAccount(roles)
}

function isAdminOnlyAccount(roles) {
  return roles.includes('admin') && !roles.includes('sys_admin')
}

function checkRoleAccess(to, roles, next) {
  if (to.meta && to.meta.roles && to.meta.roles.length > 0) {
    const normalizedRoles = roles.flatMap(role => {
      if (role === 'student' || role === 'candidate') return ['student', 'candidate']
      if (role === 'teacher' || role === 'enterprise') return ['teacher', 'enterprise']
      return [role]
    })
    const hasRole = normalizedRoles.some(role => to.meta.roles.includes(role))
    if (!hasRole) {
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
