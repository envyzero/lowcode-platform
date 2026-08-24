import request from '@/utils/request'

export interface TableQuery {
  pageNum?: number
  pageSize?: number
  tableName?: string
  tableComment?: string
}

export interface ComponentTypeInfo {
  value: string
  label: string
  defaultStyle: string
  defaultLayout: string | null
  frontendOnly: boolean
  description: string
  hint: string
}

export interface SuggestResult {
  tableName: string
  style: 'admin' | 'front'
  layout: 'product' | 'order' | null
  reasons: string[]
  source: 'llm' | 'rule' | 'component'
  componentType?: string
  frontendOnly?: boolean
  scores?: { front: number; admin: number }
}

export function listTables(params: TableQuery) {
  return request.get('/tool/gen/tables', { params })
}

export function getComponentTypes() {
  return request.get('/tool/gen/component-types')
}

export function getTableMeta(tableName: string) {
  return request.get(`/tool/gen/meta/${tableName}`)
}

export type GenStyle = 'admin' | 'front' | 'auto'

export function getSuggest(tableName: string, componentType?: string) {
  return request.get(`/tool/gen/suggest/${tableName}`, { params: componentType ? { componentType } : {} })
}

export function getSuggestBatch(tableNames: string[]) {
  return request.post('/tool/gen/suggest-batch', tableNames)
}

export function generateCode(tableName: string, style: GenStyle = 'auto', componentType?: string) {
  return request.get<Record<string, string>>(`/tool/gen/generate/${tableName}`, { params: { style, componentType } })
}

export function generateBatch(tableNames: string[], styles?: Record<string, string>) {
  return request.post('/tool/gen/generate-batch', { tableNames, styles })
}

export function downloadGenCode(tableName: string, style: GenStyle = 'auto', componentType?: string) {
  return request.get(`/tool/gen/download/${tableName}`, { params: { style, componentType }, responseType: 'blob' })
}

export function downloadBatch(tableNames: string[], styles?: Record<string, string>) {
  return request.post('/tool/gen/download-batch', { tableNames, styles }, { responseType: 'blob' })
}
