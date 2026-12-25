import { describe, expect, it, beforeEach } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createMemoryHistory } from 'vue-router'
import { routes } from '@/router'
import { useAuthStore } from '@/stores/auth'
import BookCoverArt from '@/components/BookCoverArt.vue'

describe('DLMS Frontend Tests', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('redirects unauthenticated users to login via router guard', async () => {
    const router = createRouter({
      history: createMemoryHistory(),
      routes
    })
    router.beforeEach((to) => {
      const auth = useAuthStore()
      if (to.meta.requiresAuth && !auth.isAuthenticated) {
        return { name: 'login', query: { redirect: to.fullPath } }
      }
      return true
    })

    await router.push('/catalogue')
    await router.isReady()
    expect(router.currentRoute.value.name).toBe('login')
    expect(router.currentRoute.value.query.redirect).toBe('/catalogue')
  })

  it('renders illustrated book cover with title, category, and author', () => {
    const wrapper = mount(BookCoverArt, {
      props: {
        title: 'Operating System Concepts',
        authors: [{ id: 1, name: 'Abraham Silberschatz' }],
        categories: [{ id: 1, name: 'Computer Science' }],
        year: 2021
      }
    })
    expect(wrapper.text()).toContain('Operating System Concepts')
    expect(wrapper.text()).toContain('Abraham Silberschatz')
    expect(wrapper.text()).toContain('Computer Science')
  })

  it('clears token and user state on logout', () => {
    const auth = useAuthStore()
    auth.token = 'sample-jwt'
    auth.user = { id: 1, name: 'Aarav', role: 'MEMBER' }
    auth.logout()
    expect(auth.isAuthenticated).toBe(false)
    expect(auth.token).toBe('')
    expect(auth.user).toBeNull()
  })
})
