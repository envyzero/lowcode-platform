import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

interface TagView {
  fullPath: string
  name?: string
  meta?: any
}

export const useTagsViewStore = defineStore('tagsView', () => {
  const visitedTags = ref<TagView[]>([])
  const cachedTags = ref<string[]>([])

  function addVisitedTag(route: any) {
    if (route.meta?.affix) return
    if (visitedTags.value.some(t => t.fullPath === route.fullPath)) return
    visitedTags.value.push({ ...route, fullPath: route.fullPath } as TagView)
    if (route.meta?.keepAlive && route.name) {
      addCachedTag(route.name as string)
    }
  }

  function addCachedTag(name: string) {
    if (!cachedTags.value.includes(name)) {
      cachedTags.value.push(name)
    }
  }

  function delVisitedTag(fullPath: string) {
    const idx = visitedTags.value.findIndex(t => t.fullPath === fullPath)
    if (idx > -1) {
      const tag = visitedTags.value[idx]
      visitedTags.value.splice(idx, 1)
      if (tag.name) delCachedTag(tag.name as string)
    }
  }

  function delCachedTag(name: string) {
    const idx = cachedTags.value.indexOf(name)
    if (idx > -1) cachedTags.value.splice(idx, 1)
  }

  function closeOthersTags(currentRoute: any) {
    const affixPaths = visitedTags.value.filter(t => t.meta?.affix).map(t => t.fullPath)
    visitedTags.value = visitedTags.value.filter(t => t.fullPath === currentRoute.fullPath || affixPaths.includes(t.fullPath))
    const keepNames = visitedTags.value.map(t => t.name).filter(Boolean) as string[]
    cachedTags.value = cachedTags.value.filter(n => keepNames.includes(n))
  }

  function closeAllTags() {
    const affixTags = visitedTags.value.filter(t => t.meta?.affix)
    visitedTags.value = affixTags
    cachedTags.value = affixTags.map(t => t.name).filter(Boolean) as string[]
  }

  const getCachedViews = computed(() => cachedTags.value)

  return {
    visitedTags,
    cachedTags,
    addVisitedTag,
    addCachedTag,
    delVisitedTag,
    delCachedTag,
    closeOthersTags,
    closeAllTags,
    getCachedViews
  }
})