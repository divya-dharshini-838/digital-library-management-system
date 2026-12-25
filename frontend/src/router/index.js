import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

export const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { guest: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/views/RegisterView.vue'),
    meta: { guest: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/AppLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue')
      },
      {
        path: 'catalogue',
        name: 'catalogue',
        component: () => import('@/views/CatalogueView.vue')
      },
      {
        path: 'catalogue/:id',
        name: 'book-detail',
        component: () => import('@/views/BookDetailView.vue')
      },
      {
        path: 'my-library',
        name: 'my-library',
        component: () => import('@/views/MyLibraryView.vue')
      },
      {
        path: 'circulation',
        name: 'circulation',
        component: () => import('@/views/CirculationView.vue'),
        meta: { roles: ['LIBRARIAN', 'ADMIN'] }
      },
      {
        path: 'manage/books',
        name: 'manage-books',
        component: () => import('@/views/ManageBooksView.vue'),
        meta: { roles: ['LIBRARIAN', 'ADMIN'] }
      },
      {
        path: 'manage/authors-categories',
        name: 'manage-taxonomy',
        component: () => import('@/views/AuthorsCategoriesView.vue'),
        meta: { roles: ['LIBRARIAN', 'ADMIN'] }
      },
      {
        path: 'manage/reservations',
        name: 'manage-reservations',
        component: () => import('@/views/ReservationsQueueView.vue'),
        meta: { roles: ['LIBRARIAN', 'ADMIN'] }
      },
      {
        path: 'manage/members',
        name: 'manage-members',
        component: () => import('@/views/MembersView.vue'),
        meta: { roles: ['LIBRARIAN', 'ADMIN'] }
      },
      {
        path: 'reports',
        name: 'reports',
        component: () => import('@/views/ReportsView.vue'),
        meta: { roles: ['LIBRARIAN', 'ADMIN'] }
      },
      {
        path: 'policies',
        name: 'policies',
        component: () => import('@/views/PoliciesView.vue'),
        meta: { roles: ['ADMIN'] }
      },
      {
        path: 'profile',
        name: 'profile',
        component: () => import('@/views/ProfileView.vue')
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  if (to.meta.guest && auth.isAuthenticated) {
    return { name: 'dashboard' }
  }
  if (to.meta.roles && !to.meta.roles.includes(auth.role)) {
    return { name: 'dashboard' }
  }
  return true
})

export default router
