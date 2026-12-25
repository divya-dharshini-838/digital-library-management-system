<template>
  <div class="auth-shell">
    <div class="auth-left d-none d-md-flex flex-column justify-space-between pa-10">
      <div class="d-flex align-center ga-3">
        <LibraryLogo :size="44" />
        <div>
          <div class="font-serif text-h6 font-weight-bold text-white">Athenaeum</div>
          <div class="text-caption" style="color: #D4B563; letter-spacing: 0.08em;">UNIVERSITY CENTRAL LIBRARY</div>
        </div>
      </div>

      <div>
        <div class="lib-gold-rule mb-5"></div>
        <h1 class="font-serif text-h3 font-weight-bold text-white mb-4" style="line-height: 1.15;">
          Scholarly Access,<br />Modern Circulation.
        </h1>
        <p class="text-body-1" style="color: rgba(251,248,243,0.78); max-width: 440px; line-height: 1.65;">
          Search over 50,000 academic volumes, check real-time shelf availability, place reservations,
          and manage borrowing and no-dues clearance from one unified portal.
        </p>

        <div class="mt-8 pa-5 rounded-lg" style="background: rgba(255,255,255,0.06); border: 1px solid rgba(197,155,39,0.25);">
          <div class="text-caption text-uppercase mb-2" style="color: #D4B563; letter-spacing: 0.08em;">
            Quick Demo Access
          </div>
          <div class="d-flex flex-wrap ga-2">
            <v-btn size="small" variant="outlined" color="#FBF8F3" @click="fillDemo('admin@university.edu', 'Admin@123')">
              Admin
            </v-btn>
            <v-btn size="small" variant="outlined" color="#FBF8F3" @click="fillDemo('librarian@university.edu', 'Librarian@123')">
              Librarian
            </v-btn>
            <v-btn size="small" variant="outlined" color="#FBF8F3" @click="fillDemo('student@university.edu', 'Student@123')">
              Student
            </v-btn>
            <v-btn size="small" variant="outlined" color="#FBF8F3" @click="fillDemo('faculty@university.edu', 'Faculty@123')">
              Faculty
            </v-btn>
          </div>
        </div>
      </div>

      <div class="text-caption" style="color: rgba(251,248,243,0.55);">
        Academic Session 2026–27 · Central Library &amp; OPAC Portal
      </div>
    </div>

    <div class="auth-right d-flex align-center justify-center pa-6 pa-sm-10">
      <v-card class="lib-card pa-7 pa-sm-9" max-width="440" width="100%">
        <div class="d-flex d-md-none align-center ga-3 mb-6">
          <LibraryLogo :size="38" />
          <div>
            <div class="font-serif text-h6 font-weight-bold" style="color: #0F2342;">Athenaeum</div>
            <div class="text-caption text-medium-emphasis">University Digital Library</div>
          </div>
        </div>

        <h2 class="font-serif text-h4 font-weight-bold mb-1" style="color: #0F2342;">Sign In</h2>
        <p class="text-body-2 text-medium-emphasis mb-6">
          Enter your institutional email and password to continue.
        </p>

        <v-alert v-if="errorMsg" type="error" variant="tonal" class="mb-5" density="compact">
          {{ errorMsg }}
        </v-alert>

        <v-form @submit.prevent="submit" ref="formRef">
          <v-text-field
            v-model="email"
            label="University Email"
            type="email"
            prepend-inner-icon="mdi-email-outline"
            :rules="[v => !!v || 'Email is required']"
            class="mb-3"
          />
          <v-text-field
            v-model="password"
            label="Password"
            :type="showPass ? 'text' : 'password'"
            prepend-inner-icon="mdi-lock-outline"
            :append-inner-icon="showPass ? 'mdi-eye-off' : 'mdi-eye'"
            @click:append-inner="showPass = !showPass"
            :rules="[v => !!v || 'Password is required']"
            class="mb-5"
          />

          <v-btn
            type="submit"
            color="primary"
            size="large"
            block
            :loading="loading"
          >
            Sign In to Library
          </v-btn>
        </v-form>

        <div class="d-flex d-md-none flex-wrap ga-2 mt-5 pt-4" style="border-top: 1px solid #E6DFD3;">
          <v-btn size="x-small" variant="tonal" color="primary" @click="fillDemo('admin@university.edu', 'Admin@123')">Admin</v-btn>
          <v-btn size="x-small" variant="tonal" color="primary" @click="fillDemo('librarian@university.edu', 'Librarian@123')">Librarian</v-btn>
          <v-btn size="x-small" variant="tonal" color="primary" @click="fillDemo('student@university.edu', 'Student@123')">Student</v-btn>
          <v-btn size="x-small" variant="tonal" color="primary" @click="fillDemo('faculty@university.edu', 'Faculty@123')">Faculty</v-btn>
        </div>

        <div class="text-center mt-6 text-body-2 text-medium-emphasis">
          New student or faculty member?
          <router-link to="/register" class="font-weight-bold text-decoration-none text-no-wrap" style="color: #0F2342;">
            Request Library Account
          </router-link>
        </div>
      </v-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useNotifyStore } from '@/stores/notify'
import LibraryLogo from '@/components/LibraryLogo.vue'

const email = ref('')
const password = ref('')
const showPass = ref(false)
const loading = ref(false)
const errorMsg = ref('')
const formRef = ref(null)

const auth = useAuthStore()
const notify = useNotifyStore()
const router = useRouter()
const route = useRoute()

function fillDemo(demoEmail, demoPass) {
  email.value = demoEmail
  password.value = demoPass
  errorMsg.value = ''
}

async function submit() {
  const { valid } = await formRef.value.validate()
  if (!valid) return
  loading.value = true
  errorMsg.value = ''
  try {
    const user = await auth.login(email.value, password.value)
    notify.success(`Welcome back, ${user.name}`)
    router.push(route.query.redirect || '/')
  } catch (err) {
    const data = err?.response?.data
    errorMsg.value =
      (typeof data === 'object' && data?.message) ||
      (typeof data === 'string' && data.trim()) ||
      'Invalid credentials or account inactive'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-shell {
  display: flex;
  min-height: 100vh;
}
.auth-left {
  flex: 1.05;
  background: linear-gradient(155deg, #09162B 0%, #0F2342 55%, #1A365D 100%);
  border-right: 3px solid #C59B27;
}
.auth-right {
  flex: 1;
  background-color: #FBF8F3;
}
</style>
