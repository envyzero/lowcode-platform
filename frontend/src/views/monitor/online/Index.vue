<template>
  <div class="online-container">
    <div class="page-header">
      <h2>在线用户</h2>
    </div>
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline size="small" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.userName" placeholder="用户名" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="IP">
          <el-input v-model="queryParams.ipaddr" placeholder="IP 地址" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleQuery">搜索</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <el-table v-loading="loading" :data="tableData" border style="width: 100%">
        <el-table-column prop="userId" label="ID" width="70" align="center" />
        <el-table-column prop="userName" label="用户名" min-width="120" />
        <el-table-column prop="nickname" label="昵称" min-width="120" />
        <el-table-column prop="ipaddr" label="登录 IP" min-width="130" />
        <el-table-column prop="loginTime" label="登录时间" width="170" />
        <el-table-column label="操作" width="120" align="center">
          <template #default="scope">
            <el-popconfirm title="确定强制该用户下线吗？" confirm-button-text="确定" cancel-button-text="取消" @confirm="handleForceLogout(scope.row.userId)">
              <el-button size="small" type="danger" link>强退</el-button>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { OnlineUserQuery } from '@/api/monitor/online'
import { listOnlineUser, forceLogout } from '@/api/monitor/online'

const loading = ref(false)
const tableData = ref<any[]>([])
const queryParams = reactive<OnlineUserQuery>({
  pageNum: 1,
  pageSize: 20,
  userName: '',
  ipaddr: ''
})

async function getList() {
  loading.value = true
  try {
    const { data } = await listOnlineUser(queryParams)
    tableData.value = Array.isArray(data) ? data : (data.list || [])
  } finally {
    loading.value = false
  }
}

function handleQuery() {
  getList()
}

function resetQuery() {
  queryParams.userName = ''
  queryParams.ipaddr = ''
  getList()
}

async function handleForceLogout(userId: number) {
  await forceLogout(userId)
  ElMessage.success('强退成功')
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
</style>
