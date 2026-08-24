<template>
  <div class="app-container">
    <Sidebar :collapsed="collapsed" @toggle="toggleSidebar" />
    <div class="main-wrapper" :class="{ 'is-collapsed': collapsed }">
      <Header :collapsed="collapsed" @toggle="toggleSidebar" />
      <TagsView @close-tag="closeTag" @close-others="closeOthersTags" @close-all="closeAllTags" />
      <main class="main-container">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <keep-alive :include="cachedViews">
              <component :is="Component" />
            </keep-alive>
          </transition>
        </router-view>
      </main>
      <Footer />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { useTagsViewStore } from '@/stores/tagsView'
import Sidebar from './components/Sidebar.vue'
import Header from './components/Header.vue'
import TagsView from './components/TagsView.vue'
import Footer from './components/Footer.vue'

const route = useRoute()
const tagsViewStore = useTagsViewStore()

const collapsed = ref(false)
const cachedViews = computed(() => tagsViewStore.getCachedViews)

function toggleSidebar() {
  collapsed.value = !collapsed.value
}

function closeTag(view: any) {
  tagsViewStore.delVisitedTag(view.fullPath)
}

function closeOthersTags() {
  tagsViewStore.closeOthersTags(route)
}

function closeAllTags() {
  tagsViewStore.closeAllTags()
}
</script>

<style lang="scss" scoped>
.app-container {
  display: flex;
  height: 100%;
  width: 100%;
  background-color: #f0f2f5;
}

.main-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.main-container {
  flex: 1;
  padding: 20px;
  overflow: auto;
  background-color: #f0f2f5;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>