<template>
  <div class="order-container">
    <div class="page-header">
      <h2>订单管理</h2>
      <p class="sub-title">数据权限演示：admin 看全部 / dev2 本部门及以下 / dev1、ops1 仅本人（用不同账号登录对比）</p>
    </div>
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline size="small" label-width="80px">
        <el-form-item label="订单号">
          <el-input v-model="queryParams.orderNo" placeholder="订单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="userId" label="下单用户ID" width="110" align="center" />
        <el-table-column prop="deptId" label="部门ID" width="90" align="center" />
        <el-table-column prop="amount" label="金额(元)" width="120" align="right">
          <template #default="scope">
            ¥{{ scope.row.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="(['', 'success', 'warning', 'danger'][scope.row.status] || 'info') as any">
              {{ ['', '已完成', '待支付', '已取消'][scope.row.status] || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="170" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { OrderQuery } from '@/api/demo/order'
import { listOrder } from '@/api/demo/order'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const queryParams = reactive<OrderQuery>({
  pageNum: 1,
  pageSize: 10,
  orderNo: ''
})

async function getList() {
  loading.value = true
  try {
    const { data } = await listOrder(queryParams)
    const d: any = data
    if (Array.isArray(d)) {
      tableData.value = d
      total.value = d.length
    } else {
      tableData.value = d.list || []
      total.value = d.total || 0
    }
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  queryParams.orderNo = ''
  queryParams.pageNum = 1
  getList()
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

.pagination-container {
  margin-top: 15px;
  display: flex;
  justify-content: flex-end;
}
</style>
