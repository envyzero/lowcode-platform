import request from '@/utils/request'

export interface DictTypeQuery {
  pageNum?: number
  pageSize?: number
  dictName?: string
  dictType?: string
  status?: string
}

export interface DictTypeForm {
  id?: number
  dictName: string
  dictType: string
  status: number
  remark?: string
}

export interface DictDataQuery {
  pageNum?: number
  pageSize?: number
  dictType: string
  dictLabel?: string
  status?: string
}

export interface DictDataForm {
  id?: number
  dictType: string
  dictLabel: string
  dictValue: string
  sort: number
  status: number
  remark?: string
}

export function listDictType(params: DictTypeQuery) {
  return request.get('/system/dict/type/list', { params })
}

export function getDictType(id: number) {
  return request.get(`/system/dict/type/${id}`)
}

export function addDictType(data: DictTypeForm) {
  return request.post('/system/dict/type', data)
}

export function updateDictType(data: DictTypeForm) {
  return request.put('/system/dict/type', data)
}

export function deleteDictType(id: number) {
  return request.delete(`/system/dict/type/${id}`)
}

export function listDictData(params: DictDataQuery) {
  return request.get('/system/dict/data/list', { params })
}

export function getDictDataByType(dictType: string) {
  return request.get(`/system/dict/data/list/${dictType}`)
}

export function addDictData(data: DictDataForm) {
  return request.post('/system/dict/data', data)
}

export function updateDictData(data: DictDataForm) {
  return request.put('/system/dict/data', data)
}

export function deleteDictData(id: number) {
  return request.delete(`/system/dict/data/${id}`)
}

export function getAllDictData() {
  return request.get('/system/dict/all')
}