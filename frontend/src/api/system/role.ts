import request from '@/utils/request'

export interface RoleQuery {
  pageNum?: number
  pageSize?: number
  roleName?: string
  status?: string
}

export interface RoleForm {
  id?: number
  roleName: string
  roleKey: string
  sort: number
  status: number
  remark?: string
  dataScope: number
  deptIds?: number[]
  menuIds?: number[]
}

export function listRole(params: RoleQuery) {
  return request.get('/system/role/list', { params })
}

export function getRole(id: number) {
  return request.get(`/system/role/${id}`)
}

export function addRole(data: RoleForm) {
  return request.post('/system/role', data)
}

export function updateRole(data: RoleForm) {
  return request.put('/system/role', data)
}

export function deleteRole(id: number) {
  return request.delete(`/system/role/${id}`)
}

export function listAllRole() {
  return request.get('/system/role/all')
}