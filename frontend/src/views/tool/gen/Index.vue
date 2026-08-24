<template>
  <div class="gen-container">
    <div class="page-header">
      <h2>AI 代码生成器</h2>
      <p class="sub-title">选择要创建什么 → 选择数据表 → 一键生成全栈代码</p>
    </div>

    <el-steps :active="currentStep" finish-status="success" align-center style="margin-bottom:24px">
      <el-step title="选择组件类型" description="你要创建什么" />
      <el-step title="选择数据表" description="基于哪张表生成" />
      <el-step title="生成代码" description="预览并下载" />
    </el-steps>

    <!-- 第一步：选择组件类型 + 前台/后台 -->
    <el-card v-if="currentStep === 0" shadow="never">
      <h3 style="margin:0 0 16px;font-size:16px;color:#303133">选择组件类型</h3>
      <div class="component-grid">
        <div v-for="ct in componentTypes" :key="ct.value" class="component-card" :class="{ selected: selectedComponent === ct.value }" @click="selectComponent(ct)">
          <div class="component-icon">{{ componentIcon(ct.value) }}</div>
          <div class="component-label">{{ ct.label }}</div>
          <div class="component-desc">{{ ct.description }}</div>
          <el-tag v-if="ct.frontendOnly" type="warning" size="small" style="margin-top:4px">仅前台</el-tag>
        </div>
      </div>
      <div v-if="selectedComponent" style="margin-top:20px;padding-top:16px;border-top:1px solid #ebeef5">
        <template v-if="selectedComponent === 'CUSTOM'">
          <h3 style="margin:0 0 12px;font-size:16px;color:#303133">自定义页面名称</h3>
          <el-input v-model="customPageName" placeholder="例如：article、notice、employee" size="large" clearable />
          <div style="margin-top:8px;font-size:12px;color:#909399">输入英文名称，将用作表名、类名和路由路径</div>
        </template>
        <template v-else>
          <h3 style="margin:0 0 12px;font-size:16px;color:#303133">生成位置</h3>
          <el-radio-group v-model="genStyle" :disabled="selectedComponentInfo?.frontendOnly" size="large">
            <el-radio-button label="front">
              <span style="margin-right:4px">🖥️</span>前台页面
            </el-radio-button>
            <el-radio-button label="admin">
              <span style="margin-right:4px">⚙️</span>后台管理
            </el-radio-button>
          </el-radio-group>
          <div v-if="selectedComponentInfo?.frontendOnly" style="margin-top:8px;font-size:12px;color:#e6a23c">该组件类型通常只有前台界面</div>
        </template>
      </div>
      <div style="margin-top:20px;text-align:center">
        <el-button type="primary" size="large" :disabled="!selectedComponent" @click="enterStep1">下一步</el-button>
      </div>
    </el-card>

    <!-- 第二步：选择数据表 -->
    <template v-if="currentStep === 1">
      <el-alert v-if="selectedComponentInfo" :title="selectedComponentInfo.hint" :type="selectedComponentInfo.frontendOnly ? 'warning' : 'info'" :closable="false" show-icon style="margin-bottom:16px" />
      <el-card shadow="never">
        <div style="display:flex;gap:24px;align-items:flex-start">
          <!-- 左：数据库选表 -->
          <div style="flex:1">
            <h4 style="margin:0 0 12px;font-size:14px;color:#606266">从数据库选择表</h4>
            <el-select v-model="selectedTable" filterable remote :remote-method="searchTables" :loading="tableLoading" placeholder="输入表名搜索..." style="width:100%" size="large" clearable @focus="searchTables('')" @clear="selectedTable = ''">
              <el-option v-for="t in allTables" :key="t.tableName" :label="`${t.tableName}（${t.tableComment || ''}）`" :value="t.tableName" />
            </el-select>
            <div v-if="selectedTable" style="margin-top:12px;padding:12px;background:#f5f7fa;border-radius:6px">
              <div style="font-size:13px;color:#606266">已选择：<b style="color:#303133">{{ selectedTable }}</b></div>
              <el-button size="small" type="primary" link style="margin-top:4px" @click="showMeta(selectedTable)">查看字段结构</el-button>
            </div>
          </div>
          <div style="padding-top:40px;color:#dcdfe6;font-size:18px;font-weight:600">或</div>
          <!-- 右：上传 SQL -->
          <div style="flex:1">
            <h4 style="margin:0 0 12px;font-size:14px;color:#606266">上传 SQL 建表语句</h4>
            <el-upload drag :auto-upload="false" :show-file-list="false" accept=".sql,.txt" @change="handleSqlUpload">
              <div style="padding:24px 0">
                <div style="font-size:32px;color:#c0c4cc">📄</div>
                <div style="font-size:13px;color:#909399;margin-top:8px">拖拽 .sql 文件到这里，或点击上传</div>
                <div style="font-size:12px;color:#c0c4cc;margin-top:4px">支持 CREATE TABLE 语句，自动解析表结构</div>
              </div>
            </el-upload>
            <div v-if="uploadedSql" style="margin-top:12px;padding:12px;background:#f0f9eb;border-radius:6px;border:1px solid #e1f3d8">
              <div style="font-size:13px;color:#67c23a">✅ 已解析：{{ uploadedSql.tableName }}</div>
              <div style="font-size:12px;color:#909399;margin-top:4px">{{ uploadedSql.columns.length }} 个字段，点击下一步将基于此表结构生成代码</div>
            </div>
          </div>
        </div>
        <div style="margin-top:24px;text-align:center">
          <el-button @click="currentStep = 0">上一步</el-button>
          <el-button type="primary" :disabled="!selectedTable && !uploadedSql" @click="goStep2">下一步</el-button>
        </div>
      </el-card>
    </template>

    <!-- 第三步：配置 & 生成 -->
    <template v-if="currentStep === 2">
      <el-card shadow="never">
        <div class="config-summary">
          <div><b>组件类型：</b>{{ selectedComponentInfo?.label }}</div>
          <div><b>数据表：</b>{{ selectedTable || uploadedSql?.tableName || customPageName || '未指定' }}</div>
          <div><b>生成位置：</b>{{ genStyle === 'front' ? '前台页面' : '后台管理' }}
            <el-tag v-if="suggestion?.source === 'llm'" type="success" size="small" effect="dark" style="margin-left:8px">AI 识别</el-tag>
            <el-tag v-else-if="suggestion?.source === 'component'" type="primary" size="small" effect="dark" style="margin-left:8px">组件配置</el-tag>
            <el-tag v-else type="info" size="small" effect="plain" style="margin-left:8px">规则识别</el-tag>
          </div>
          <div v-if="suggestion?.reasons?.length"><b>理由：</b>{{ suggestion.reasons.join('；') }}</div>
        </div>
      </el-card>
      <el-card v-if="previewReady" shadow="never" style="margin-top:16px">
        <el-tabs v-model="previewTab">
          <el-tab-pane label="源码" name="code">
            <el-tabs v-model="activeFile">
              <el-tab-pane v-for="(content, name) in previewFiles" :key="name" :label="String(name)" :name="String(name)">
                <div class="preview-toolbar">
                  <span class="file-name">{{ name }}</span>
                  <div>
                    <el-button size="small" @click="copyFile(content)">复制</el-button>
                    <el-button size="small" type="primary" @click="downloadFile(String(name), content)">下载</el-button>
                  </div>
                </div>
                <pre class="code-pre">{{ content }}</pre>
              </el-tab-pane>
            </el-tabs>
          </el-tab-pane>
          <el-tab-pane label="页面效果" name="live" lazy>
            <p class="sandbox-tip">沙箱预览：模板真实渲染，数据为按表结构生成的模拟数据</p>
            <div class="sandbox-frame"><div ref="sandboxRef"></div></div>
          </el-tab-pane>
        </el-tabs>
      </el-card>
      <div style="margin-top:16px;text-align:center">
        <el-button @click="currentStep = selectedComponent === 'CUSTOM' ? 0 : 1">上一步</el-button>
        <el-button type="primary" :loading="generating" @click="handleGenerate">生成代码</el-button>
        <el-button type="success" :loading="zipLoading" :disabled="!previewReady" @click="handleDownloadZip">下载 ZIP</el-button>
      </div>
    </template>

    <!-- 元数据弹窗 -->
    <el-dialog v-model="metaVisible" :title="`表结构 - ${metaTable}`" width="800px">
      <el-table v-loading="metaLoading" :data="metaColumns" border max-height="450" style="width: 100%">
        <el-table-column prop="columnName" label="字段名" min-width="140" />
        <el-table-column prop="columnComment" label="注释" min-width="140" />
        <el-table-column prop="dataType" label="类型" min-width="110" />
        <el-table-column prop="javaType" label="Java 类型" min-width="110" />
        <el-table-column label="主键" width="70" align="center">
          <template #default="scope"><el-tag v-if="scope.row.isPk" type="warning" size="small">PK</el-tag></template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onBeforeUnmount, nextTick, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import type { TableQuery, SuggestResult, ComponentTypeInfo } from '@/api/tool/gen'
import { listTables, getTableMeta, generateCode, downloadGenCode, getSuggest, getComponentTypes } from '@/api/tool/gen'

const currentStep = ref(0)
const componentTypes = ref<ComponentTypeInfo[]>([])
const selectedComponent = ref('')
const selectedComponentInfo = computed(() => componentTypes.value.find(c => c.value === selectedComponent.value))

const tableLoading = ref(false)
const allTables = ref<any[]>([])
const selectedTable = ref('')
const queryParams = reactive<TableQuery>({ pageNum: 1, pageSize: 50, tableName: '', tableComment: '' })

const uploadedSql = ref<{ tableName: string; columns: any[] } | null>(null)
const generating = ref(false)
const suggestion = ref<SuggestResult | null>(null)
const genStyle = ref<'admin' | 'front'>('admin')
const previewReady = ref(false)
const previewFiles = ref<Record<string, string>>({})
const activeFile = ref('')
const previewTab = ref('code')
const sandboxRef = ref<HTMLElement>()
let sandboxApp: any = null
let metaCache: any = null

const metaVisible = ref(false)
const metaLoading = ref(false)
const metaTable = ref('')
const metaColumns = ref<any[]>([])
const customPageName = ref('')
const zipLoading = ref(false)

const componentIcons: Record<string, string> = {
  SHOPPING_CART: '🛒', ORDER_LIST: '📋', PRODUCT_DISPLAY: '🛍️',
  DATA_TABLE: '📊', FORM_PAGE: '📝', DASHBOARD: '📈',
  NAVIGATION: '🧭', CUSTOM: '⚙️'
}
function componentIcon(v: string) { return componentIcons[v] || '📦' }

// ========== SQL 解析 ==========
function parseCreateTable(sql: string): { tableName: string; columns: any[] } | null {
  const tableMatch = sql.match(/CREATE\s+TABLE\s+[`"']?(\w+)[`"']?\s*\(([\s\S]*?)\)\s*(?:ENGINE|DEFAULT|CHARSET|;|$)/i)
  if (!tableMatch) return null
  const tableName = tableMatch[1]
  const body = tableMatch[2]
  const columns: any[] = []
  const javaTypeMap: Record<string, string> = {
    'bigint': 'Long', 'int': 'Integer', 'integer': 'Integer', 'smallint': 'Integer', 'tinyint': 'Integer',
    'decimal': 'BigDecimal', 'numeric': 'BigDecimal', 'float': 'Float', 'double': 'Double',
    'varchar': 'String', 'char': 'String', 'text': 'String', 'longtext': 'String', 'mediumtext': 'String',
    'date': 'LocalDate', 'datetime': 'LocalDateTime', 'timestamp': 'LocalDateTime',
    'boolean': 'Boolean', 'bit': 'Boolean', 'blob': 'byte[]'
  }
  for (const line of body.split('\n')) {
    const trimmed = line.trim().replace(/,$/, '')
    if (!trimmed || trimmed.toUpperCase().startsWith('PRIMARY') || trimmed.toUpperCase().startsWith('UNIQUE')
        || trimmed.toUpperCase().startsWith('INDEX') || trimmed.toUpperCase().startsWith('KEY')
        || trimmed.toUpperCase().startsWith('CONSTRAINT') || trimmed.toUpperCase().startsWith('CHECK')) continue
    const colMatch = trimmed.match(/[`"']?(\w+)[`"']?\s+(\w+)/)
    if (colMatch) {
      const dataType = colMatch[2].toLowerCase()
      columns.push({
        columnName: colMatch[1],
        columnType: colMatch[2],
        dataType: dataType,
        javaType: javaTypeMap[dataType] || 'String',
        comment: '',
        primaryKey: trimmed.toUpperCase().includes('PRIMARY KEY'),
        propertyName: colMatch[1].replace(/_([a-z])/g, (_: string, c: string) => c.toUpperCase()),
        propertyNameCap: colMatch[1].replace(/(^|_)([a-z])/g, (_: string, __: string, c: string) => c.toUpperCase()),
        isPk: trimmed.toUpperCase().includes('PRIMARY KEY'),
        nullable: !trimmed.toUpperCase().includes('NOT NULL'),
        columnDefault: null,
        extra: ''
      })
    }
  }
  return columns.length ? { tableName, columns } : null
}

function handleSqlUpload(file: any) {
  const raw = file?.raw
  if (!raw) return
  const reader = new FileReader()
  reader.onload = (e) => {
    const sql = e.target?.result as string
    const parsed = parseCreateTable(sql)
    if (parsed) {
      uploadedSql.value = parsed
      selectedTable.value = ''
      ElMessage.success(`已解析表 ${parsed.tableName}，${parsed.columns.length} 个字段`)
    } else {
      ElMessage.error('未能解析出 CREATE TABLE 语句，请检查 SQL 格式')
    }
  }
  reader.readAsText(raw)
}

// ========== 第一步 ==========
function selectComponent(ct: ComponentTypeInfo) {
  selectedComponent.value = ct.value
  genStyle.value = (ct.defaultStyle as any) || 'admin'
}

function enterStep1() {
  if (selectedComponent.value === 'CUSTOM') {
    if (!customPageName.value.trim()) { ElMessage.warning('请输入页面名称'); return }
    currentStep.value = 2
    loadSuggestion()
  } else {
    currentStep.value = 1
    searchTables('')
  }
}

// ========== 第二步 ==========
async function searchTables(query: string) {
  tableLoading.value = true
  try {
    queryParams.tableName = query || ''
    const { data } = await listTables(queryParams)
    const d: any = data
    allTables.value = Array.isArray(d) ? d : (d.list || [])
  } catch { allTables.value = [] }
  finally { tableLoading.value = false }
}

function goStep2() {
  if (!selectedTable.value && !uploadedSql.value) { ElMessage.warning('请选择一张表或上传 SQL'); return }
  currentStep.value = 2
  loadSuggestion()
}

async function loadSuggestion() {
  const tableName = selectedTable.value || uploadedSql.value?.tableName || customPageName.value
  if (!tableName) { ElMessage.warning('请先选择数据表或输入页面名称'); return }
  try {
    const resp: any = await getSuggest(tableName, selectedComponent.value)
    suggestion.value = resp.data || null
    if (suggestion.value?.style) genStyle.value = suggestion.value.style as any
  } catch { suggestion.value = null }
  await loadPreview()
}

// ========== 第三步 ==========
async function handleGenerate() {
  generating.value = true
  try { await loadPreview() }
  catch { ElMessage.error('生成失败') }
  finally { generating.value = false }
}

async function loadPreview() {
  const tableName = selectedTable.value || uploadedSql.value?.tableName || customPageName.value
  if (!tableName) { ElMessage.warning('请先选择数据表或输入页面名称'); return }
  try {
    const { data } = await generateCode(tableName, genStyle.value, selectedComponent.value)
    previewFiles.value = data || {}
    const names = Object.keys(previewFiles.value)
    if (!names.length) { ElMessage.warning('未生成任何文件'); return }
    activeFile.value = names.find(n => n.endsWith('.vue')) || names[0]
    previewReady.value = true
    if (previewTab.value === 'live') nextTick(() => mountSandbox())
  } catch { ElMessage.error('生成失败') }
}

watch(previewTab, tab => { if (tab === 'live') nextTick(() => mountSandbox()); else unmountSandbox() })

// ========== 沙箱 ==========
function extractBlocks(source: string): { template: string; style: string } {
  const t = source.match(/<template>([\s\S]*?)<\/template>/)
  const s = source.match(/<style[^>]*>([\s\S]*?)<\/style>/)
  return { template: t ? t[1] : '<div>模板解析失败</div>', style: s ? s[1] : '' }
}
async function buildMockRows(): Promise<any[]> {
  const tableName = selectedTable.value || uploadedSql.value?.tableName || customPageName.value
  if (!tableName) return []
  if (uploadedSql.value && !selectedTable.value) {
    metaCache = { columns: uploadedSql.value.columns }
  } else {
    try { const resp: any = await getTableMeta(tableName); metaCache = resp?.data || null } catch { metaCache = null }
  }
  const cols: any[] = metaCache?.columns || []; const rows: any[] = []
  for (let i = 1; i <= 3; i++) {
    const row: any = { id: i }
    for (const c of cols) {
      if (c.primaryKey || c.isPk || ['createTime', 'updateTime', 'deleted'].includes(c.propertyName)) continue
      const t = String(c.javaType)
      if (t === 'Long' || t === 'Integer') row[c.propertyName] = i * 10 + Math.floor(Math.random() * 9)
      else if (t === 'BigDecimal' || t === 'Double' || t === 'Float') row[c.propertyName] = Number((Math.random() * 1000).toFixed(2))
      else row[c.propertyName] = `示例${c.comment || c.propertyName}${i}`
    }
    rows.push(row)
  }
  return rows
}
async function mountSandbox() {
  unmountSandbox()
  const vueSource = Object.entries(previewFiles.value).find(([name]) => name.endsWith('.vue'))?.[1]
  if (!vueSource || !sandboxRef.value) { ElMessage.warning('未找到 Vue 文件'); return }
  try {
    const { template, style } = extractBlocks(vueSource)
    const mockRows = await buildMockRows()
    sandboxApp = createApp({
      setup() {
        return {
          list: mockRows, total: mockRows.length, query: reactive({ page: 1, size: 10 }),
          fetch: () => ElMessage.info('预览模式'), fetchList: () => ElMessage.info('预览模式'),
          openForm: () => ElMessage.info('预览模式'), remove: () => ElMessage.info('预览模式'),
          addToCart: (row: any) => ElMessage.success(`已加入购物车：${row?.id ?? ''}`),
          buyNow: (row: any) => ElMessage.info(`跳转下单：${row?.id ?? ''}`),
          payOrder: (row: any) => ElMessage.success(`跳转支付：${row?.id ?? ''}`),
          viewDetail: (row: any) => ElMessage.info(`查看详情：${row?.id ?? ''}`),
          statusText: (s: any) => ({ 0: '待支付', 1: '已完成', 2: '待发货', 3: '已取消' } as any)[s] ?? '-',
          statusTag: (s: any) => ({ 0: 'warning', 1: 'success', 2: 'primary', 3: 'info' } as any)[s] ?? 'info'
        }
      }, template
    })
    sandboxApp.use(ElementPlus)
    sandboxApp.mount(sandboxRef.value)
    // 注入 scoped 样式到沙箱容器
    if (style) {
      const styleEl = document.createElement('style')
      styleEl.textContent = style.replace(/\.(\w[\w-]*)/g, '.sandbox-scope .$1')
      sandboxRef.value.appendChild(styleEl)
      sandboxRef.value.classList.add('sandbox-scope')
    }
  } catch (e: any) { ElMessage.error('渲染失败：' + (e?.message || e)) }
}
function unmountSandbox() { if (sandboxApp) { sandboxApp.unmount(); sandboxApp = null } }

// ========== 工具 ==========
async function copyFile(content: string) { try { await navigator.clipboard.writeText(content); ElMessage.success('已复制') } catch { ElMessage.error('复制失败') } }
function downloadFile(name: string, content: string) { const blob = new Blob([content], { type: 'text/plain;charset=utf-8' }); const url = window.URL.createObjectURL(blob); const link = document.createElement('a'); link.href = url; link.download = name; link.click(); window.URL.revokeObjectURL(url) }
async function handleDownloadZip() {
  zipLoading.value = true
  const tableName = selectedTable.value || uploadedSql.value?.tableName || customPageName.value
  if (!tableName) { ElMessage.warning('请先选择数据表或输入页面名称'); zipLoading.value = false; return }
  try {
    const res: any = await downloadGenCode(tableName, genStyle.value, selectedComponent.value)
    const blob = res instanceof Blob ? res : new Blob([res]); const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a'); link.href = url; link.download = `${tableName}-${genStyle.value}-code.zip`; link.click(); window.URL.revokeObjectURL(url)
    ElMessage.success('ZIP 已下载')
  } catch { ElMessage.error('下载失败') }
  finally { zipLoading.value = false }
}

function showMeta(tableName: string) { metaTable.value = tableName; metaVisible.value = true; metaLoading.value = true; getTableMeta(tableName).then(({ data }: any) => { metaColumns.value = data?.columns || [] }).finally(() => { metaLoading.value = false }) }
function showUploadedMeta() { metaTable.value = uploadedSql.value?.tableName || ''; metaColumns.value = uploadedSql.value?.columns || []; metaVisible.value = true }

onMounted(async () => {
  try { const { data } = await getComponentTypes(); componentTypes.value = (data as any) || [] } catch { componentTypes.value = [] }
})
onBeforeUnmount(() => { unmountSandbox() })
</script>

<style lang="scss" scoped>
.page-header { margin-bottom: 20px; h2 { font-size: 20px; font-weight: 600; color: #303133; } .sub-title { font-size: 13px; color: #909399; margin: 6px 0 0; } }
.component-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.component-card {
  border: 2px solid #e4e7ed; border-radius: 8px; padding: 20px 16px; text-align: center; cursor: pointer; transition: all .2s;
  &:hover { border-color: #409eff; background: #f5f7ff; }
  &.selected { border-color: #409eff; background: #ecf5ff; }
  .component-icon { font-size: 32px; margin-bottom: 8px; }
  .component-label { font-size: 15px; font-weight: 600; color: #303133; margin-bottom: 4px; }
  .component-desc { font-size: 12px; color: #909399; }
}
.config-summary { background: #f5f7fa; border-radius: 6px; padding: 16px; div { margin-bottom: 6px; font-size: 14px; &:last-child { margin-bottom: 0; } } }
.preview-toolbar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 10px; .file-name { font-size: 13px; font-weight: 600; color: #303133; } }
.code-pre { max-height: 60vh; overflow: auto; background: #282c34; color: #abb2bf; padding: 16px; border-radius: 6px; font-size: 12px; line-height: 1.6; white-space: pre; margin: 0; }
.sandbox-tip { font-size: 12px; color: #909399; margin: 0 0 10px; }
.sandbox-frame { border: 1px solid #ebeef5; border-radius: 6px; padding: 16px; background: #fff; max-height: 60vh; overflow: auto; }
</style>
