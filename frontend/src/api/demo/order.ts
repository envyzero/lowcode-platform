import request from '@/utils/request'

export interface OrderQuery {
  pageNum?: number
  pageSize?: number
  orderNo?: string
  status?: number
}

export interface OrderInfo {
  id: number
  orderNo: string
  userId: number
  deptId: number
  amount: number
  status: number
  remark: string
  createTime: string
  updateTime: string
}

export function listOrder(params: OrderQuery) {
  return request.get('/demo/order/list', { params })
}