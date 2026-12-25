import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import api from '@/api/client'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('dlms_token') || '')
  const user = ref(JSON.parse(localStorage.getItem('dlms_user') || 'null'))

  const isAuthenticated = computed(() => Boolean(token.value && user.value))
  const role = computed(() => user.value?.role || '')
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isLibrarian = computed(() => role.value === 'LIBRARIAN')
  const isStaff = computed(() => role.value === 'ADMIN' || role.value === 'LIBRARIAN')
  const isMember = computed(() => role.value === 'MEMBER')

  async function login(email, password) {
    const { data } = await api.post('/auth/login', { email, password })
    token.value = data.token
    user.value = data.user
    localStorage.setItem('dlms_token', data.token)
    localStorage.setItem('dlms_user', JSON.stringify(data.user))
    return data.user
  }

  async function register(payload) {
    const { data } = await api.post('/auth/register', payload)
    return data
  }

  async function refreshProfile() {
    if (!token.value) return null
    const { data } = await api.get('/auth/me')
    user.value = data
    localStorage.setItem('dlms_user', JSON.stringify(data))
    return data
  }

  function logout() {
    token.value = ''
    user.value = null
    localStorage.removeItem('dlms_token')
    localStorage.removeItem('dlms_user')
  }

  return {
    token,
    user,
    role,
    isAuthenticated,
    isAdmin,
    isLibrarian,
    isStaff,
    isMember,
    login,
    register,
    refreshProfile,
    logout
  }
})
