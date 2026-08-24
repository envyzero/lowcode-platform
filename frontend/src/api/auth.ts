import request from '@/utils/request'

export interface LoginData {
  username: string
  password: string
}

export interface LoginResult {
  accessToken: string
  refreshToken: string
}

export function login(data: LoginData) {
  return request.post<LoginResult>('/auth/login', data)
}

export function logout() {
  return request.post('/auth/logout')
}

export function refreshToken(refreshToken: string) {
  return request.post<LoginResult>('/auth/refresh', { refreshToken })
}

export function getInfo() {
  return request.get('/system/profile/me')
}