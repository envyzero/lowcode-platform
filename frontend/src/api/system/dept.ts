import request from '@/utils/request'

export interface DeptForm {
  id?: number
  parentId: number
  deptName: string
  sort: number
  status: number
}

export function listDeptTree() {
  return request.get('/system/dept/tree')
}

export function getDept(id: number) {
  return request.get(`/system/dept/${id}`)
}

export function addDept(data: DeptForm) {
  return request.post('/system/dept', data)
}

export function updateDept(data: DeptForm) {
  return request.put('/system/dept', data)
}

export function deleteDept(id: number) {
  return request.delete(`/system/dept/${id}`)
}