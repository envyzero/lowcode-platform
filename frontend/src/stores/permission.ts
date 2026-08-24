import { defineStore } from 'pinia'
import { ref } from 'vue'

export const usePermissionStore = defineStore('permission', () => {
  const routes = ref<any[]>([])
  const addRoutes = ref<any[]>([])

  function generateRoutes() {
    addRoutes.value = []
    routes.value = []
  }

  function resetRoutes() {
    addRoutes.value = []
    routes.value = []
  }

  return { routes, addRoutes, generateRoutes, resetRoutes }
})