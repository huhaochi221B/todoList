import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { taskAPI } from '@/api/task'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref([])
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(20)
  const loading = ref(false)
  const error = ref(null)
  const todayTasks = ref([])
  const upcomingTasks = ref([])
  const statistics = ref(null)

  const filters = ref({
    status: '',
    priority: '',
    planId: null,
    keyword: '',
    sortBy: 'sortOrder',
    sortOrder: 'asc'
  })

  const hasMore = computed(() => tasks.value.length < total.value)

  async function fetchTasks(resetPage = false) {
    if (resetPage) {
      currentPage.value = 1
      tasks.value = []
    }

    loading.value = true
    error.value = null

    try {
      const params = {
        page: currentPage.value,
        size: pageSize.value,
        status: filters.value.status || undefined,
        priority: filters.value.priority || undefined,
        planId: filters.value.planId || undefined,
        keyword: filters.value.keyword || undefined,
        sortBy: filters.value.sortBy,
        sortOrder: filters.value.sortOrder
      }
      const res = await taskAPI.list(params)
      if (res && res.records) {
        if (resetPage) {
          tasks.value = res.records
        } else {
          tasks.value = [...tasks.value, ...res.records]
        }
        total.value = res.total || 0
        currentPage.value = res.current || currentPage.value
      }
    } catch (e) {
      error.value = e
    } finally {
      loading.value = false
    }
  }

  async function loadMore() {
    if (!hasMore.value || loading.value) return
    currentPage.value++
    await fetchTasks(false)
  }

  async function refreshTasks() {
    await fetchTasks(true)
  }

  async function fetchTodayTasks() {
    try {
      todayTasks.value = await taskAPI.getToday()
    } catch (e) {
      // ignore
    }
  }

  async function fetchUpcomingTasks(days = 7) {
    try {
      upcomingTasks.value = await taskAPI.getUpcoming(days)
    } catch (e) {
      // ignore
    }
  }

  async function fetchStatistics(planId = null) {
    try {
      statistics.value = await taskAPI.getStatistics(planId)
    } catch (e) {
      statistics.value = { total: 0, pending: 0, inProgress: 0, completed: 0, cancelled: 0 }
    }
  }

  async function createTask(data) {
    await taskAPI.create(data)
    await fetchTasks(true)
    await fetchStatistics()
  }

  async function updateTask(id, data) {
    await taskAPI.update(id, data)
    // Update in local list
    const idx = tasks.value.findIndex(t => t.id === id)
    if (idx >= 0) {
      const res = await taskAPI.getById(id)
      tasks.value[idx] = res
    }
  }

  async function updateTaskStatus(id, status) {
    // Optimistic update
    const task = tasks.value.find(t => t.id === id)
    if (task) {
      task.status = status
    }
    try {
      await taskAPI.updateStatus(id, status)
      await fetchStatistics()
    } catch (e) {
      // Revert on error
      if (task) {
        task.status = task.status
      }
      throw e
    }
  }

  async function deleteTask(id) {
    await taskAPI.delete(id)
    tasks.value = tasks.value.filter(t => t.id !== id)
    total.value--
    await fetchStatistics()
  }

  function setFilter(key, value) {
    filters.value[key] = value
  }

  function clearFilters() {
    filters.value = {
      status: '',
      priority: '',
      planId: null,
      keyword: '',
      sortBy: 'sortOrder',
      sortOrder: 'asc'
    }
  }

  return {
    tasks, total, currentPage, pageSize, loading, error,
    todayTasks, upcomingTasks, statistics, filters, hasMore,
    fetchTasks, loadMore, refreshTasks,
    fetchTodayTasks, fetchUpcomingTasks, fetchStatistics,
    createTask, updateTask, updateTaskStatus, deleteTask,
    setFilter, clearFilters
  }
})
