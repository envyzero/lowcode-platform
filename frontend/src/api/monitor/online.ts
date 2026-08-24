import request from '@/utils/request'

export interface OnlineUserQuery {
  pageNum?: number
  pageSize?: number
  userName?: string
  ipaddr?: string
}

export function listOnlineUser(params: OnlineUserQuery) {
  return request.get('/monitor/online/list', { params })
}

export function forceLogout(userId: number) {
  return request.delete(`/monitor/online/${userId}`)
}