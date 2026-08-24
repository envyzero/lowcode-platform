<template>
  <div class="workflow-container">
    <div class="page-header">
      <h2>请假工作流</h2>
      <p class="sub-title">Flowable 流程演示：提交 → 部门经理审批 → 人事会签（并行） → 归档 / 驳回回退</p>
    </div>

    <div class="action-row">
      <el-card shadow="never" class="action-card">
        <template #header><span>发起请假</span></template>
        <el-form :model="leaveForm" label-width="90px" size="default">
          <el-form-item label="请假事由">
            <el-input v-model="leaveForm.reason" placeholder="如：年假回家" />
          </el-form-item>
          <el-form-item label="天数">
            <el-input-number v-model="leaveForm.days" :min="1" :max="30" style="width: 100%" />
          </el-form-item>
          <el-form-item label="部门经理">
            <el-select v-model="leaveForm.manager" filterable allow-create style="width: 100%">
              <el-option v-for="u in userOptions" :key="u" :label="u" :value="u" />
            </el-select>
          </el-form-item>
          <el-form-item label="人事会签人">
            <el-select v-model="leaveForm.hrUsers" multiple filterable allow-create style="width: 100%">
              <el-option v-for="u in userOptions" :key="u" :label="u" :value="u" />
            </el-select>
          </el-form-item>
          <el-button type="primary" style="width: 100%" :loading="startLoading" @click="handleStart">提交申请</el-button>
        </el-form>
        <p class="form-tip">提示：提交后用对应账号登录（如 dev2 / ops1）可在"我的待办"中看到审批任务</p>
      </el-card>

      <el-card shadow="never" class="todo-card">
        <template #header><span>我的待办</span></template>
        <el-table v-loading="todoLoading" :data="todoList" border max-height="360" style="width: 100%">
          <el-table-column prop="taskId" label="任务ID" min-width="150" show-overflow-tooltip />
          <el-table-column prop="taskName" label="节点" width="120" />
          <el-table-column prop="businessKey" label="业务单" min-width="130" show-overflow-tooltip />
          <el-table-column prop="createTime" label="到达时间" width="160" />
          <el-table-column label="操作" width="140" align="center" fixed="right">
            <template #default="scope">
              <el-button size="small" type="success" link @click="handleApprove(scope.row)">通过</el-button>
              <el-button size="small" type="danger" link @click="handleReject(scope.row)">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-card shadow="never">
      <template #header><span>流程历史</span></template>
      <el-table v-loading="historyLoading" :data="historyList" border style="width: 100%">
        <el-table-column prop="processInstanceId" label="流程实例ID" min-width="180" show-overflow-tooltip />
        <el-table-column prop="processDefinitionName" label="流程名" width="130" />
        <el-table-column prop="businessKey" label="业务单" min-width="140" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="165" />
        <el-table-column prop="endTime" label="结束时间" width="165">
          <template #default="scope">{{ scope.row.endTime || '-' }}</template>
        </el-table-column>
        <el-table-column prop="state" label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="scope.row.state === '已结束' ? 'success' : 'warning'">{{ scope.row.state }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { startProcess, getTodoList, getHistory, approve, reject } from '@/api/workflow'
import { listUser } from '@/api/system/user'

const leaveForm = reactive({
  reason: '年假回家',
  days: 1,
  manager: 'dev1',
  hrUsers: ['dev2', 'ops1'] as string[]
})
const startLoading = ref(false)

const todoLoading = ref(false)
const todoList = ref<any[]>([])

const historyLoading = ref(false)
const historyList = ref<any[]>([])

const userOptions = ref<string[]>(['admin', 'dev1', 'dev2', 'ops1'])

async function fetchUsers() {
  try {
    const { data } = await listUser({ pageNum: 1, pageSize: 100 })
    const rows = Array.isArray(data) ? data : (data.list || [])
    if (rows.length) {
      userOptions.value = rows.map((r: any) => r.username)
    }
  } catch {
    // 无用户列表权限时保留默认选项
  }
}

async function fetchTodo() {
  todoLoading.value = true
  try {
    const { data } = await getTodoList()
    todoList.value = Array.isArray(data) ? data : (data.list || data.records || [])
  } finally {
    todoLoading.value = false
  }
}

async function fetchHistory() {
  historyLoading.value = true
  try {
    const { data } = await getHistory()
    historyList.value = Array.isArray(data) ? data : (data.list || data.records || [])
  } finally {
    historyLoading.value = false
  }
}

async function handleStart() {
  if (!leaveForm.manager) {
    ElMessage.warning('请选择部门经理')
    return
  }
  if (!leaveForm.hrUsers.length) {
    ElMessage.warning('请至少选择一名人事会签人')
    return
  }
  startLoading.value = true
  try {
    const businessKey = `LEAVE-${Date.now()}`
    await startProcess({
      businessKey,
      manager: leaveForm.manager,
      hrUsers: leaveForm.hrUsers
    })
    ElMessage.success(`申请已提交，业务单号 ${businessKey}`)
    fetchTodo()
    fetchHistory()
  } finally {
    startLoading.value = false
  }
}

function handleApprove(row: any) {
  ElMessageBox.prompt('审批意见（可空）', '通过', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '同意'
  }).then(async ({ value }) => {
    await approve({ taskId: row.taskId, comment: value || '同意' })
    ElMessage.success('已通过')
    fetchTodo()
    fetchHistory()
  }).catch(() => {})
}

function handleReject(row: any) {
  ElMessageBox.prompt('驳回原因', '驳回', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '请填写驳回原因',
    inputValidator: (v: string) => !!v || '驳回原因必填'
  }).then(async ({ value }) => {
    await reject({ taskId: row.taskId, comment: value })
    ElMessage.success('已驳回')
    fetchTodo()
    fetchHistory()
  }).catch(() => {})
}

onMounted(() => {
  fetchUsers()
  fetchTodo()
  fetchHistory()
})
</script>

<style lang="scss" scoped>
.page-header {
  margin-bottom: 20px;
  h2 { font-size: 20px; font-weight: 600; color: #303133; }
  .sub-title { font-size: 13px; color: #909399; margin: 6px 0 0; }
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin: 10px 0 0;
}

.action-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  flex-wrap: wrap;

  .action-card {
    flex: 1;
    min-width: 300px;
  }

  .todo-card {
    flex: 2;
    min-width: 500px;
  }
}
</style>
