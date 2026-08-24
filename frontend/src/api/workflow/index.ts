import request from '@/utils/request'

export interface StartProcessData {
  businessKey: string
  manager: string
  hrUsers: string[]
}

export interface TaskQuery {
  pageNum?: number
  pageSize?: number
}

export interface TaskInfo {
  taskId: string
  taskName: string
  processInstanceId: string
  businessKey: string
  createTime: string
}

export interface ApproveData {
  taskId: string
  comment?: string
}

export interface RejectData {
  taskId: string
  comment?: string
}

export interface HistoryQuery {
  pageNum?: number
  pageSize?: number
}

export interface HistoryInfo {
  processInstanceId: string
  processDefinitionName: string
  businessKey: string
  startTime: string
  endTime: string
  state: string
}

export function startProcess(data: StartProcessData) {
  return request.post('/workflow/leave/start', data)
}

export function getTodoList(params?: TaskQuery) {
  return request.get('/workflow/todo', { params })
}

export function getHistory(params?: HistoryQuery) {
  return request.get('/workflow/history', { params })
}

export function approve(data: ApproveData) {
  return request.post('/workflow/approve', data)
}

export function reject(data: RejectData) {
  return request.post('/workflow/reject', data)
}