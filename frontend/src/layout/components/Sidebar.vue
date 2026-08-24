<template>
  <aside class="sidebar-container" :class="{ 'is-collapsed': collapsed }">
    <div class="logo-container">
      <h1 v-if="!collapsed" class="logo-text">LowCode Platform</h1>
      <div v-else class="logo-icon"><el-icon><Monitor /></el-icon></div>
    </div>
    <div class="menu-container">
      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :unique-opened="true"
        :router="true"
        mode="vertical"
        background-color="#fff"
        text-color="#303133"
        active-text-color="#409eff"
      >
        <sidebar-item v-for="route in routes" :key="route.path" :route="route" :base-path="route.path" :collapsed="collapsed" />
      </el-menu>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import SidebarItem from './SidebarItem.vue'

const route = useRoute()
const router = useRouter()

defineProps<{ collapsed: boolean }>()
defineEmits<{ toggle: [] }>()

const routes = computed<RouteRecordRaw[]>(() => {
  const tops = router.options.routes.filter(
    (r: RouteRecordRaw) => r.meta?.title && !r.meta.hidden
  )
  const result: RouteRecordRaw[] = []
  for (const r of tops) {
    if (r.path === '/' && r.children?.length) {
      for (const c of r.children) {
        result.push({ ...c, path: `${r.path === '/' ? '' : r.path}/${c.path}` })
      }
    } else {
      result.push(r)
    }
  }
  return result
})

const activeMenu = computed(() => route.path)
</script>

<style lang="scss" scoped>
.sidebar-container {
  width: 210px;
  height: 100%;
  background: #fff;
  border-right: 1px solid #ebeef5;
  transition: width 0.3s;
  overflow: hidden;
  display: flex;
  flex-direction: column;

  &.is-collapsed {
    width: 64px;
  }
}

.logo-container {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #ebeef5;
  transition: all 0.3s;

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    color: #303133;
    white-space: nowrap;
  }

  .logo-icon {
    font-size: 20px;
    color: #409eff;
  }
}

.menu-container {
  flex: 1;
  overflow-y: auto;
  padding: 10px 0;

  ::v-deep .el-menu {
    border-right: none;
  }

  ::v-deep .el-menu-item {
    height: auto;
    padding: 0 20px;
    line-height: normal;
    border-radius: 0;
    margin: 4px 10px;
    transition: all 0.3s;

    &.is-active {
      background-color: #ecf5ff;
      color: #409eff;
    }
  }

  ::v-deep .el-sub-menu__title {
    height: auto;
    padding: 0 20px;
    line-height: normal;
    margin: 4px 10px;
    border-radius: 4px;
  }
}
</style>