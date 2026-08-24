<template>
  <div class="tags-view-container" ref="tagsContainer">
    <div class="tags-wrapper" ref="tagsWrapper">
      <el-scrollbar wrap-class="tags-scrollbar" :wrap-style="{ height: '100%' }">
        <el-tabs
          v-model="activeTag"
          type="card"
          closable
          @tab-click="handleTabClick"
          @tab-remove="handleTabRemove"
          :tab-position="'top'"
        >
          <el-tab-pane
            v-for="tag in visitedTags"
            :key="tag.fullPath"
            :label="tagLabel(tag)"
            :name="tag.fullPath"
            :closable="!tag.meta?.affix"
            :disabled="tag.meta?.disabled"
          >
            <template #label>
              <el-icon v-if="tag.meta?.icon"><component :is="tag.meta.icon" /></el-icon>
              <span>{{ tag.meta?.title }}</span>
            </template>
          </el-tab-pane>
        </el-tabs>
      </el-scrollbar>
    </div>
    <div class="tags-operations">
      <el-dropdown trigger="click" @command="handleCommand">
        <el-icon class="more-icon"><More /></el-icon>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="refresh" divided>
              <el-icon><Refresh /></el-icon>
              刷新当前
            </el-dropdown-item>
            <el-dropdown-item command="close-others" divided>
              <el-icon><Close /></el-icon>
              关闭其他
            </el-dropdown-item>
            <el-dropdown-item command="close-all">
              <el-icon><Delete /></el-icon>
              关闭所有
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { h, resolveComponent } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useTagsViewStore } from '@/stores/tagsView'

const route = useRoute()
const router = useRouter()
const tagsViewStore = useTagsViewStore()

const activeTag = ref<string>(route.fullPath)
const tagsContainer = ref<HTMLElement>()
const tagsWrapper = ref<HTMLElement>()

const visitedTags = computed(() => tagsViewStore.visitedTags)

function tagLabel(tag: any) {
  if (tag.meta?.icon) {
    return h('span', { class: 'tag-label' }, [
      h('el-icon', { class: 'tag-icon' }, { default: () => h(resolveComponent(tag.meta.icon)) }),
      h('span', tag.meta.title)
    ])
  }
  return tag.meta?.title
}

watch(() => route.fullPath, (newPath: string) => {
  activeTag.value = newPath
})

function handleTabClick(_pane: any, _ev: Event) {
  // tab-click passes the TabPane component as first param, tab name is in pane.name
  // but we can just use the activeTag from v-model
}

function handleTabRemove(name: string | number) {
  const nameStr = String(name)
  tagsViewStore.delVisitedTag(nameStr)
  if (activeTag.value === nameStr) {
    const lastTag = tagsViewStore.visitedTags[tagsViewStore.visitedTags.length - 1]
    if (lastTag) router.push(lastTag.fullPath)
  }
}

function handleCommand(cmd: string) {
  switch (cmd) {
    case 'refresh':
      tagsViewStore.delCachedTag(route.fullPath)
      router.go(0)
      break
    case 'close-others':
      tagsViewStore.closeOthersTags(route)
      break
    case 'close-all':
      tagsViewStore.closeAllTags()
      router.push('/dashboard')
      break
  }
}
</script>

<style lang="scss" scoped>
.tags-view-container {
  height: 40px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  padding: 0 20px;
  overflow-x: auto;
  white-space: nowrap;
}

.tags-wrapper {
  flex: 1;
  overflow: hidden;
}

.tags-scrollbar {
  height: 100%;
}

::v-deep .el-tabs__header {
  margin: 0;
  border-bottom: none;
  padding: 0;
}

::v-deep .el-tabs__nav-wrap {
  margin-bottom: -1px;
}

::v-deep .el-tabs__nav {
  height: 100%;
  display: flex;
  align-items: center;
}

::v-deep .el-tabs__item {
  height: 100%;
  padding: 0 15px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 5px;
}

::v-deep .el-tabs__item.is-active {
  color: #409eff;
  font-weight: 600;
}

::v-deep .el-tabs__active-bar {
  height: 2px;
  background: #409eff;
}

::v-deep .el-tab-pane__close {
  font-size: 12px;
  margin-left: 5px;
}

.tags-operations {
  margin-left: 10px;
}

.more-icon {
  font-size: 14px;
  color: #909399;
  cursor: pointer;
  padding: 5px;
  border-radius: 4px;
  &:hover { color: #409eff; background: #f5f7fa; }
}

.tag-label {
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>