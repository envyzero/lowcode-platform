import request from '@/utils/request'

export interface StockQuery {
  pageNum?: number
  pageSize?: number
  productName?: string
}

export interface StockInfo {
  id: number
  tenantId: number
  productName: string
  quantity: number
  warehouse: string
  createTime: string
  updateTime: string
}

export interface StockForm {
  id?: number
  tenantId: number
  productName: string
  quantity: number
  warehouse: string
}

export function listStock(params: StockQuery) {
  return request.get('/demo/stock/list', { params })
}

export function addStock(data: StockForm) {
  return request.post('/demo/stock', data)
}