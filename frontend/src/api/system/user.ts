import request from '@/utils/request'

export interface UserQuery {
  pageNum?: number
  pageSize?: number
  username?: string
  status?: string
  deptId?: number
  roleId?: number
}

export interface UserForm {
  id?: number
  username: string
  password?: string
  nickname: string
  email?: string
  phone?: string
  deptId?: number
  roleIds?: number[]
  status: number
}

export interface UserInfo {
  id: number
  username: string
  nickname: string
  email: string
  phone: string
  deptId: number
  deptName: string
  status: number
  createTime: string
  roleIds: number[]
  roleNames: string
}

export function listUser(params: UserQuery) {
  return request.get('/system/user/list', { params })
}

export function getUser(id: number) {
  return request.get(`/system/user/${id}`)
}

export function addUser(data: UserForm) {
  return request.post('/system/user', data)
}

export function updateUser(data: UserForm) {
  return request.put('/system/user', data)
}

export function deleteUser(id: number) {
  return request.delete(`/system/user/${id}`)
}

export function resetPwd(id: number, password: string) {
  return request.put(`/system/user/resetPwd/${id}`, { password })
}

export function getPerms() {
  return request.get('/system/user/perms')
}

export function changeStatus(id: number, status: number) {
  return request.put(`/system/user/${id}`, { status })
}