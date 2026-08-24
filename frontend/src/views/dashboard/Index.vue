<template>
  <div class="dashboard-container">
    <div class="page-header">
      <h2>工作台</h2>
    </div>

    <div class="stat-row">
      <el-card shadow="never" v-for="item in stats" :key="item.key" :class="['stat-card', item.class]">
        <div class="stat-content">
          <div class="stat-icon" :class="item.iconClass">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <p class="stat-value">{{ item.value }}</p>
            <p class="stat-label">{{ item.label }}</p>
          </div>
        </div>
      </el-card>
    </div>

    <div class="info-row">
      <el-card shadow="never" class="info-card">
        <template #header>
          <div class="card-header">
            <span>快捷操作</span>
          </div>
        </template>
        <div class="quick-actions">
          <el-button
            v-for="action in quickActions"
            :key="action.path"
            :type="action.type"
            class="action-btn"
            @click="router.push(action.path)"
          >
            <el-icon><component :is="action.icon" /></el-icon>
            <span>{{ action.label }}</span>
          </el-button>
        </div>
      </el-card>
      <el-card shadow="never" class="info-card">
        <template #header>
          <div class="card-header">
            <span>系统信息</span>
          </div>
        </template>
        <div class="sys-info">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="项目名称">LowCode Platform</el-descriptions-item>
            <el-descriptions-item label="版本">1.0.0</el-descriptions-item>
            <el-descriptions-item label="技术栈">Vue 3 + Element Plus + Vite + Pinia</el-descriptions-item>
            <el-descriptions-item label="后端">Spring Boot 3 + MyBatis-Plus + Flowable</el-descriptions-item>
            <el-descriptions-item label="数据库">MySQL 8.0 + Redis</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

type IconClass = '' | 'icon-primary' | 'icon-success' | 'icon-warning' | 'icon-info'

interface StatItem {
  key: string
  label: string
  value: string
  icon: string
  iconClass: IconClass
  class: string
}

const stats = ref<StatItem[]>([
  { key: 'users', label: '用户总数', value: '4', icon: 'User', iconClass: 'icon-primary' as IconClass, class: 'stat-primary' },
  { key: 'roles', label: '角色数', value: '3', icon: 'UserFilled', iconClass: 'icon-success' as IconClass, class: 'stat-success' },
  { key: 'menus', label: '菜单数', value: '25', icon: 'Menu', iconClass: 'icon-warning' as IconClass, class: 'stat-warning' },
  { key: 'depts', label: '部门数', value: '5', icon: 'OfficeBuilding', iconClass: 'icon-info' as IconClass, class: 'stat-info' }
])

type ButtonType = '' | 'primary' | 'success' | 'warning' | 'info' | 'danger' | 'text' | 'default'

const quickActions = ref([
  { label: '用户管理', path: '/system/user', icon: 'User', type: 'primary' as ButtonType },
  { label: '角色管理', path: '/system/role', icon: 'UserFilled', type: 'success' as ButtonType },
  { label: '部门管理', path: '/system/dept', icon: 'OfficeBuilding', type: 'info' as ButtonType },
  { label: '字典管理', path: '/system/dict', icon: 'Notebook', type: 'warning' as ButtonType },
  { label: '代码生成', path: '/tool/gen', icon: 'MagicStick', type: 'primary' as ButtonType },
  { label: '数据权限', path: '/demo/order', icon: 'Tickets', type: 'success' as ButtonType }
])
</script>

<style lang="scss" scoped>
.dashboard-container {
  .page-header {
    margin-bottom: 20px;
    h2 { font-size: 20px; font-weight: 600; color: #303133; }
  }

  .stat-row {
    display: flex;
    gap: 20px;
    margin-bottom: 20px;
    flex-wrap: wrap;
  }

  .stat-card {
    flex: 1;
    min-width: 200px;

    .stat-content {
      display: flex;
      align-items: center;
      gap: 15px;

      .stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 22px;

        &.icon-primary { background: #ecf5ff; color: #409eff; }
        &.icon-success { background: #f0f9eb; color: #67c23a; }
        &.icon-warning { background: #fdf6ec; color: #e6a23c; }
        &.icon-info { background: #f4f4f5; color: #909399; }
      }

      .stat-info {
        .stat-value {
          font-size: 24px;
          font-weight: 600;
          color: #303133;
          margin: 0 0 4px;
        }
        .stat-label {
          font-size: 13px;
          color: #909399;
          margin: 0;
        }
      }
    }
  }

  .quick-actions {
    display: flex;
    flex-direction: column;
    gap: 12px;

    .action-btn {
      width: 100%;
      height: 44px;
      flex-direction: row;
      justify-content: flex-start;
      gap: 8px;
      font-size: 14px;
      border-radius: 8px;

      & + .action-btn {
        margin-left: 0;
      }

      :deep(.el-icon) { font-size: 18px; }
    }
  }

  .info-row {
    display: flex;
    gap: 20px;
    flex-wrap: wrap;
  }

  .info-card {
    flex: 1;
    min-width: 320px;
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-bottom: 10px;
    border-bottom: 1px solid #ebeef5;
    margin-bottom: 10px;
  }

  .sys-info {
    :deep(.el-descriptions__table) { font-size: 13px; }
    :deep(.el-descriptions__label) { color: #909399; }
    :deep(.el-descriptions__value) { color: #303133; }
  }
}
</style>