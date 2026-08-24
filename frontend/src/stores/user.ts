import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, getInfo, refreshToken } from '@/api/auth'
import router from '@/router'
import { ElMessage } from 'element-plus'
import Cookies from 'js-cookie'

const TOKEN_KEY = 'access_token'
const REFRESH_KEY = 'refresh_token'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(Cookies.get(TOKEN_KEY) || '')
  const refresh = ref<string>(Cookies.get(REFRESH_KEY) || '')
  const userInfo = ref<Record<string, any>>({})
  const roles = ref<string[]>([])
  const perms = ref<string[]>([])
  const permissions = ref<Record<string, any>>({})

  const isLoggedIn = computed(() => !!token.value)

  function setToken(newToken: string, newRefresh?: string) {
    token.value = newToken
    Cookies.set(TOKEN_KEY, newToken, { expires: 7 })
    if (newRefresh) {
      refresh.value = newRefresh
      Cookies.set(REFRESH_KEY, newRefresh, { expires: 7 })
    }
  }

  function clearToken() {
    token.value = ''
    refresh.value = ''
    userInfo.value = {}
    roles.value = []
    perms.value = []
    permissions.value = {}
    Cookies.remove(TOKEN_KEY)
    Cookies.remove(REFRESH_KEY)
  }

  async function login(username: string, password: string) {
    const { data } = await apiLogin({ username, password })
    setToken(data.accessToken, data.refreshToken)
    await getUserInfo()
    const redirect = router.currentRoute.value.query.redirect as string || '/'
    router.push(redirect)
  }

  async function getUserInfo() {
    const { data } = await getInfo()
    userInfo.value = data
    roles.value = data.roles || []
    perms.value = data.perms || []
    permissions.value = Object.fromEntries(perms.value.map(p => [p, true]))
    return data
  }

  function hasPerm(perm: string): boolean {
    if (!perm) return true
    if (permissions.value['*:*:*']) return true
    return !!permissions.value[perm]
  }

  function hasRole(role: string): boolean {
    return roles.value.includes(role)
  }

  async function logout() {
    clearToken()
    router.push('/login')
    ElMessage.success('已退出登录')
  }

  async function tryRefreshToken() {
    if (!refresh.value) return false
    try {
      const { data } = await refreshToken(refresh.value)
      setToken(data.accessToken, data.refreshToken)
      return true
    } catch (e) {
      await logout()
      return false
    }
  }

  return {
    token,
    refresh,
    userInfo,
    roles,
    perms,
    permissions,
    isLoggedIn,
    setToken,
    clearToken,
    login,
    getUserInfo,
    hasPerm,
    hasRole,
    logout,
    tryRefreshToken
  }
})