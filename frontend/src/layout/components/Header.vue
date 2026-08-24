<template>
  <header class="header-container">
    <div class="left">
      <el-icon class="hamburger" @click="toggleSidebar"><Fold /></el-icon>
      <Breadcrumb />
    </div>
    <div class="right">
      <el-dropdown trigger="click">
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item divided @click="goProfile">
              <el-icon><User /></el-icon>
              个人中心
            </el-dropdown-item>
            <el-dropdown-item @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
        <div class="avatar-wrapper">
          <el-avatar :size="32" :src="avatar" />
          <span class="username" v-if="!collapsed">{{ userStore.userInfo.nickname || userStore.userInfo.username }}</span>
        </div>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useUserStore } from '@/stores/user'
import router from '@/router'

defineProps<{ collapsed: boolean }>()
const emit = defineEmits<{ toggle: [] }>()

const userStore = useUserStore()

const avatar = computed(() => userStore.userInfo.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')

function toggleSidebar() {
  emit('toggle')
}

function goProfile() {
  router.push('/profile')
}

function handleLogout() {
  userStore.logout()
}
</script>

<style lang="scss" scoped>
.header-container {
  height: 50px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.hamburger {
  font-size: 18px;
  color: #606266;
  cursor: pointer;
  transition: color 0.3s;
  &:hover { color: #409eff; }
}

.right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.avatar-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;

  .username {
    font-size: 14px;
    color: #303133;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
    max-width: 120px;
  }
}

::v-deep .el-breadcrumb {
  font-size: 14px;
}

::v-deep .el-breadcrumb__inner a {
  color: #606266;
  &:hover { color: #409eff; }
}

::v-deep .el-dropdown-menu__item {
  padding: 8px 16px;
}
</style>