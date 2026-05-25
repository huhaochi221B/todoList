import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { planAPI } from '@/api/plan'

export const usePlanStore = defineStore('plan', () => {
  const plans = ref([])
  const total = ref(0)
  const currentPage = ref(1)
  const pageSize = ref(10)
  const currentPlan = ref(null)
  const loading = ref(false)
  const error = ref(null)

  const hasMore = computed(() => plans.value.length < total.value)

  async function fetchPlans(resetPage = false) {
    if (resetPage) {
      currentPage.value = 1
      plans.value = []
    }

    loading.value = true
    error.value = null

    try {
      const res = await planAPI.list({ page: currentPage.value, size: pageSize.value })
      if (res && res.records) {
        if (resetPage) {
          plans.value = res.records
        } else {
          plans.value = [...plans.value, ...res.records]
        }
        total.value = res.total || 0
      }
    } catch (e) {
      error.value = e
    } finally {
      loading.value = false
    }
  }

  async function fetchPlanDetail(id) {
    loading.value = true
    try {
      currentPlan.value = await planAPI.getById(id)
      // Also fetch tasks for this plan
      const tasksRes = await planAPI.getTasks(id)
      if (tasksRes && tasksRes.length > 0 && tasksRes[0].tasks) {
        currentPlan.value.tasks = tasksRes[0].tasks
      }
    } catch (e) {
      error.value = e
    } finally {
      loading.value = false
    }
  }

  async function createPlan(data) {
    const plan = await planAPI.create(data)
    plans.value.unshift(plan)
    total.value++
    return plan
  }

  async function updatePlan(id, data) {
    await planAPI.update(id, data)
    const idx = plans.value.findIndex(p => p.id === id)
    if (idx >= 0) {
      plans.value[idx] = { ...plans.value[idx], ...data }
    }
  }

  async function deletePlan(id, deleteTasks = false) {
    await planAPI.delete(id, deleteTasks)
    plans.value = plans.value.filter(p => p.id !== id)
    total.value--
  }

  return {
    plans, total, currentPage, currentPlan, loading, error, hasMore,
    fetchPlans, fetchPlanDetail, createPlan, updatePlan, deletePlan
  }
})
