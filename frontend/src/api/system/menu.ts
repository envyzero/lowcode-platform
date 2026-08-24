import request from '@/utils/request'

export interface MenuForm {
  id?: number
  parentId: number
  menuName: string
  menuType: number
  path?: string
  component?: string
  perms?: string
  icon?: string
  sort: number
  status: number
}

export function listMenuTree() {
  return request.get('/system/menu/tree')
}

export function listMenuUser() {
  return request.get('/system/menu/user')
}

export function listMenuPerms() {
  return request.get('/system/menu/perms')
}

export function getMenu(id: number) {
  return request.get(`/system/menu/${id}`)
}

export function addMenu(data: MenuForm) {
  return request.post('/system/menu', data)
}

export function updateMenu(data: MenuForm) {
  return request.put('/system/menu', data)
}

export function deleteMenu(id: number) {
  return request.delete(`/system/menu/${id}`)
}