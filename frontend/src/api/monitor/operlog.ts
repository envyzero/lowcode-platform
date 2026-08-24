import request from '@/utils/request'

export interface OperLogQuery {
  pageNum?: number
  pageSize?: number
  title?: string
  operName?: string
  status?: string
  beginTime?: string
  endTime?: string
}

export function listOperLog(params: OperLogQuery) {
  return request.get('/monitor/operlog/list', { params })
}

export function deleteOperLog(id: number) {
  return request.delete(`/monitor/operlog/${id}`)
}

export function cleanOperLog() {
  return request.delete('/monitor/operlog/clean')
}