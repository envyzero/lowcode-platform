<template>
  <div class="stock-container">
    <div class="page-header">
      <h2>库存管理</h2>
      <p class="sub-title">多租户演示：请求头 X-Tenant-Id 决定可见数据，租户1/租户2 数据互不可见</p>
    </div>
    <el-card shadow="never" class="search-card">
      <el-form inline size="small" label-width="90px">
        <el-form-item label="当前租户">
          <el-radio-group v-model="currentTenant" @change="handleTenantChange">
            <el-radio-button :label="1">租户 1</el-radio-button>
            <el-radio-button :label="2">租户 2</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="商品名">
          <el-input v-model="queryParams.productName" placeholder="商品名" clearable style="width: 180px" />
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
          <el-button type="primary" @click="handleAdd">新增库存</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="tenantId" label="租户ID" width="90" align="center">
          <template #default="scope">
            <el-tag size="small">{{ scope.row.tenantId }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="productName" label="商品名" min-width="160" />
        <el-table-column prop="quantity" label="数量" width="100" align="center" />
        <el-table-column prop="warehouse" label="仓库" min-width="120" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          :total="total"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增库存" width="500px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" label-position="right">
        <el-form-item label="商品名" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入商品名" />
        </el-form-item>
        <el-form-item label="数量" prop="quantity">
          <el-input-number v-model="form.quantity" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="仓库" prop="warehouse">
          <el-input v-model="form.warehouse" placeholder="请输入仓库名" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { StockQuery, StockForm } from '@/api/demo/stock'
import { listStock, addStock } from '@/api/demo/stock'
import request from '@/utils/request'

const currentTenant = ref(1)
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = reactive<StockQuery>({
  pageNum: 1,
  pageSize: 10,
  productName: ''
})

const dialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref()
const form = reactive<StockForm>({
  tenantId: 1,
  productName: '',
  quantity: 0,
  warehouse: ''
})
const rules = reactive({
  productName: [{ required: true, message: '请输入商品名', trigger: 'blur' }],
  warehouse: [{ required: true, message: '请输入仓库名', trigger: 'blur' }]
})

async function getList() {
  loading.value = true
  try {
    request.defaults.headers.common['X-Tenant-Id'] = String(currentTenant.value)
    const { data } = await listStock(queryParams)
    tableData.value = data.list || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

function handleTenantChange() {
  queryParams.pageNum = 1
  getList()
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.productName = ''
  queryParams.pageNum = 1
  getList()
}

function handleAdd() {
  form.tenantId = currentTenant.value
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    submitLoading.value = true
    try {
      request.defaults.headers.common['X-Tenant-Id'] = String(currentTenant.value)
      await addStock(form)
      ElMessage.success('新增成功')
      dialogVisible.value = false
      getList()
    } finally {
      submitLoading.value = false
    }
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
  .sub-title { font-size: 13px; color: #909399; margin: 6px 0 0; }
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
</style>
