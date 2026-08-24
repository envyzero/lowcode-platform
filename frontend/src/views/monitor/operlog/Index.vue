<template>
  <div class="operlog-container">
    <div class="page-header">
      <h2>操作日志</h2>
    </div>
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline size="small" label-width="80px">
        <el-form-item label="模块">
          <el-input v-model="queryParams.title" placeholder="模块名称" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="操作人">
          <el-input v-model="queryParams.operName" placeholder="操作人" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="状态" clearable style="width: 130px">
            <el-option label="成功" value="0" />
            <el-option label="失败" value="1" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <div class="table-toolbar">
        <div class="left">
          <el-button type="danger" @click="handleClean">清空日志</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="title" label="模块" min-width="110" />
        <el-table-column prop="businessType" label="操作类型" width="100" align="center">
          <template #default="scope">
            {{ ['', '新增', '修改', '删除', '授权', '导出', '导入', '强退', '清空', '其他'][scope.row.businessType] || '其他' }}
          </template>
        </el-table-column>
        <el-table-column prop="method" label="方法" min-width="220" show-overflow-tooltip />
        <el-table-column prop="operName" label="操作人" width="100" />
        <el-table-column prop="operIp" label="IP" width="130" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.status === 0 ? 'success' : 'danger'">
              {{ scope.row.status === 0 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="costTime" label="耗时(ms)" width="90" align="center" />
        <el-table-column prop="operTime" label="时间" width="170" />
        <el-table-column label="详情" width="80" align="center" fixed="right">
          <template #default="scope">
            <el-button size="small" type="primary" link @click="showDetail(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" title="日志详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="模块">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="操作人">{{ detail.operName }}</el-descriptions-item>
        <el-descriptions-item label="请求方式">{{ detail.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="请求URL">{{ detail.operUrl }}</el-descriptions-item>
        <el-descriptions-item label="IP">{{ detail.operIp }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.costTime }} ms</el-descriptions-item>
        <el-descriptions-item label="时间" :span="2">{{ detail.operTime }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <pre class="log-pre">{{ formatJson(detail.operParam) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item label="返回结果" :span="2">
          <pre class="log-pre">{{ formatJson(detail.jsonResult) }}</pre>
        </el-descriptions-item>
        <el-descriptions-item v-if="detail.errorMsg" label="异常信息" :span="2">
          <pre class="log-pre error">{{ detail.errorMsg }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { OperLogQuery } from '@/api/monitor/operlog'
import { listOperLog, cleanOperLog } from '@/api/monitor/operlog'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = reactive<OperLogQuery>({
  pageNum: 1,
  pageSize: 10,
  title: '',
  operName: '',
  status: ''
})

const detailVisible = ref(false)
const detail = ref<any>({})

async function getList() {
  loading.value = true
  try {
    const { data } = await listOperLog(queryParams)
    tableData.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.title = ''
  queryParams.operName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  getList()
}

function showDetail(row: any) {
  detail.value = row
  detailVisible.value = true
}

function formatJson(str?: string) {
  if (!str) return '-'
  try {
    return JSON.stringify(JSON.parse(str), null, 2)
  } catch {
    return str
  }
}

function handleClean() {
  ElMessageBox.confirm('确定清空所有操作日志吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await cleanOperLog()
    ElMessage.success('清空成功')
    getList()
  })
}

function handleSizeChange(size: number) {
  queryParams.pageSize = size
  getList()
}

function handleCurrentChange(page: number) {
  queryParams.pageNum = page
  getList()
}

onMounted(() => {
  getList()
})
</script>

<style lang="scss" scoped>
.page-header {
  margin-bottom: 20px;
  h2 { font-size: 20px; font-weight: 600; color: #303133; }
}

.search-card {
  margin-bottom: 20px;
  :deep(.el-form-item) { margin-bottom: 0; }
}

.table-toolbar {
  margin-bottom: 15px;
  .left { display: flex; gap: 10px; }
}

.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}

.log-pre {
  max-height: 200px;
  overflow: auto;
  font-size: 12px;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;

  &.error { color: #f56c6c; }
}
</style>
