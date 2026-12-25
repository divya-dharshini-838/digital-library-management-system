<template>
  <div class="d-flex" style="min-height: 100vh;">
    <v-navigation-drawer
      v-model="drawer"
      :rail="rail && !mobile"
      :temporary="mobile"
      width="264"
      color="#0F2342"
      theme="dark"
      border="0"
    >
      <div class="pa-4 d-flex align-center ga-3" style="border-bottom: 1px solid rgba(255,255,255,0.08);">
        <LibraryLogo :size="36" />
        <div v-show="!rail || mobile" class="overflow-hidden">
          <div class="font-serif text-subtitle-1 font-weight-bold text-white" style="line-height: 1.1;">
            Athenaeum
          </div>
          <div class="text-caption" style="color: #D4B563; letter-spacing: 0.06em;">
            UNIVERSITY LIBRARY
          </div>
        </div>
      </div>

      <v-list nav density="comfortable" class="px-2 py-3">
        <div v-show="!rail || mobile" class="px-3 pb-1 text-overline" style="color: rgba(255,255,255,0.48); font-size: 0.68rem;">
          Discovery &amp; Account
        </div>
        <v-list-item
          v-for="item in primaryNav"
          :key="item.to"
          :to="item.to"
          :exact="item.to === '/'"
          :prepend-icon="item.icon"
          :title="item.title"
          rounded="lg"
          active-class="nav-active-item"
          class="mb-1"
        />

        <template v-if="auth.isStaff">
          <v-divider class="my-3" style="border-color: rgba(255,255,255,0.08);" />
          <div v-show="!rail || mobile" class="px-3 pb-1 text-overline" style="color: rgba(255,255,255,0.48); font-size: 0.68rem;">
            Library Operations
          </div>
          <v-list-item
            v-for="item in staffNav"
            :key="item.to"
            :to="item.to"
            :prepend-icon="item.icon"
            :title="item.title"
            rounded="lg"
            active-class="nav-active-item"
            class="mb-1"
          />
        </template>

        <template v-if="auth.isAdmin">
          <v-divider class="my-3" style="border-color: rgba(255,255,255,0.08);" />
          <div v-show="!rail || mobile" class="px-3 pb-1 text-overline" style="color: rgba(255,255,255,0.48); font-size: 0.68rem;">
            Administration
          </div>
          <v-list-item
            to="/policies"
            prepend-icon="mdi-tune-variant"
            title="Loan Policies"
            rounded="lg"
            active-class="nav-active-item"
          />
        </template>
      </v-list>

      <template #append>
        <div class="pa-3" style="border-top: 1px solid rgba(255,255,255,0.08);">
          <v-list-item
            to="/profile"
            rounded="lg"
            class="px-2"
            :title="rail && !mobile ? '' : auth.user?.name"
            :subtitle="rail && !mobile ? '' : `${auth.user?.collegeId} · ${auth.role}`"
          >
            <template #prepend>
              <v-avatar color="#C59B27" size="34">
                <span class="text-caption font-weight-bold text-white">{{ initials }}</span>
              </v-avatar>
            </template>
          </v-list-item>
        </div>
      </template>
    </v-navigation-drawer>

    <v-app-bar flat color="#FFFFFF" style="border-bottom: 1px solid #E6DFD3;">
      <v-app-bar-nav-icon @click="mobile ? (drawer = !drawer) : (rail = !rail)" color="#0F2342" />
      <div class="d-flex align-center ga-2 ml-1">
        <span class="font-serif text-h6 font-weight-bold" style="color: #0F2342;">{{ currentTitle }}</span>
      </div>
      <v-spacer />
      <v-chip
        size="small"
        variant="tonal"
        color="primary"
        class="mr-3 d-none d-sm-flex"
        prepend-icon="mdi-shield-account-outline"
      >
        {{ auth.user?.role }} · {{ auth.user?.memberType }}
      </v-chip>
      <v-btn
        variant="text"
        color="primary"
        prepend-icon="mdi-logout"
        @click="handleLogout"
        data-testid="logout-btn"
      >
        <span class="d-none d-sm-inline">Sign Out</span>
      </v-btn>
    </v-app-bar>

    <v-main style="background-color: #FBF8F3;">
      <v-container fluid class="pa-4 pa-md-7" style="max-width: 1420px;">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </v-container>
    </v-main>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useDisplay } from 'vuetify'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import LibraryLogo from '@/components/LibraryLogo.vue'

const { mobile } = useDisplay()
const drawer = ref(true)
const rail = ref(false)
const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const primaryNav = [
  { to: '/', title: 'Dashboard', icon: 'mdi-view-dashboard-outline' },
  { to: '/catalogue', title: 'OPAC Catalogue', icon: 'mdi-book-search-outline' },
  { to: '/my-library', title: 'My Library', icon: 'mdi-bookshelf' }
]

const staffNav = [
  { to: '/circulation', title: 'Circulation Desk', icon: 'mdi-barcode-scan' },
  { to: '/manage/books', title: 'Books & Copies', icon: 'mdi-book-edit-outline' },
  { to: '/manage/authors-categories', title: 'Authors & Categories', icon: 'mdi-tag-multiple-outline' },
  { to: '/manage/reservations', title: 'Reservations Queue', icon: 'mdi-clock-outline' },
  { to: '/manage/members', title: 'Members & Approvals', icon: 'mdi-account-group-outline' },
  { to: '/reports', title: 'Reports & No-Dues', icon: 'mdi-file-chart-outline' }
]

const titleMap = {
  dashboard: 'Library Overview',
  catalogue: 'Online Public Access Catalogue',
  'book-detail': 'Volume Details & Holdings',
  'my-library': 'My Borrowing & Fines',
  circulation: 'Circulation Counter',
  'manage-books': 'Catalogue Administration',
  'manage-taxonomy': 'Authors & Categories',
  'manage-reservations': 'Reservation Hold Queue',
  'manage-members': 'Member Directory',
  reports: 'Library Reports & Clearance',
  policies: 'Loan Policy Configuration',
  profile: 'Account & Security'
}

const currentTitle = computed(() => titleMap[route.name] || 'Athenaeum DLMS')

const initials = computed(() => {
  const parts = (auth.user?.name || 'U').split(' ')
  return parts.slice(0, 2).map((p) => p[0]).join('').toUpperCase()
})

function handleLogout() {
  auth.logout()
  router.push('/login')
}
</script>

<style scoped>
.nav-active-item {
  background: rgba(197, 155, 39, 0.18) !important;
  color: #f6e7bd !important;
  border-left: 3px solid #c59b27;
}
</style>
