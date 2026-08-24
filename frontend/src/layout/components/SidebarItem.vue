<template>
  <template v-if="route.children && route.children.length > 0">
    <el-sub-menu :index="basePath">
      <template #title>
        <el-icon v-if="route.meta.icon"><component :is="route.meta.icon" /></el-icon>
        <span v-if="!collapsed">{{ route.meta.title }}</span>
      </template>
      <sidebar-item
        v-for="child in route.children"
        :key="child.path"
        :route="child"
        :base-path="basePath + '/' + child.path"
        :collapsed="collapsed"
      />
    </el-sub-menu>
  </template>
  <template v-else>
    <el-menu-item :index="basePath">
      <el-icon v-if="route.meta.icon"><component :is="route.meta.icon" /></el-icon>
      <span v-if="!collapsed">{{ route.meta.title }}</span>
    </el-menu-item>
  </template>
</template>

<script setup lang="ts">
interface Props {
  route: any
  basePath: string
  collapsed: boolean
}

defineProps<Props>()
</script>