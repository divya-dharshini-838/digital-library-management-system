<template>
  <div class="d-flex align-center justify-center pa-6" style="min-height: 100vh; background-color: #FBF8F3;">
    <v-card class="lib-card pa-7 pa-sm-9" max-width="520" width="100%">
      <div class="d-flex align-center ga-3 mb-6">
        <LibraryLogo :size="38" />
        <div>
          <div class="font-serif text-h6 font-weight-bold" style="color: #0F2342;">Athenaeum</div>
          <div class="text-caption text-medium-emphasis">University Library Registration</div>
        </div>
      </div>

      <template v-if="registered">
        <v-alert type="success" variant="tonal" class="mb-5">
          <div class="font-weight-bold mb-1">Registration Submitted — Pending Approval</div>
          <div class="text-body-2">
            Your library membership request for <strong>{{ form.collegeId }}</strong> has been recorded.
            A librarian will verify your college ID and activate your account shortly.
          </div>
        </v-alert>
        <v-btn color="primary" block size="large" to="/login">Return to Sign In</v-btn>
      </template>

      <template v-else>
        <h2 class="font-serif text-h4 font-weight-bold mb-1" style="color: #0F2342;">Create Member Account</h2>
        <p class="text-body-2 text-medium-emphasis mb-6">
          Register with your university roll number or employee ID.
        </p>

        <v-alert v-if="errorMsg" type="error" variant="tonal" class="mb-4" density="compact">
          {{ errorMsg }}
        </v-alert>

        <v-form @submit.prevent="submit" ref="formRef">
          <v-row dense>
            <v-col cols="12" sm="6">
              <v-text-field
                v-model="form.collegeId"
                label="College / Employee ID"
                placeholder="e.g. STU-2026-014"
                :rules="[v => !!v || 'College ID is required']"
              />
            </v-col>
            <v-col cols="12" sm="6">
              <v-select
                v-model="form.memberType"
                label="Member Type"
                :items="['STUDENT', 'FACULTY']"
              />
            </v-col>
            <v-col cols="12">
              <v-text-field
                v-model="form.name"
                label="Full Name"
                :rules="[v => !!v || 'Full name is required']"
              />
            </v-col>
            <v-col cols="12">
              <v-text-field
                v-model="form.email"
                label="University Email"
                type="email"
                :rules="[v => !!v || 'Email is required']"
              />
            </v-col>
            <v-col cols="12">
              <v-text-field
                v-model="form.department"
                label="Department"
                placeholder="e.g. Computer Science & Engineering"
                :rules="[v => !!v || 'Department is required']"
              />
            </v-col>
            <v-col cols="12">
              <v-text-field
                v-model="form.password"
                label="Password (min 6 characters)"
                type="password"
                :rules="[v => (v && v.length >= 6) || 'Minimum 6 characters']"
              />
            </v-col>
          </v-row>

          <v-btn type="submit" color="primary" size="large" block class="mt-3" :loading="loading">
            Submit Registration
          </v-btn>
        </v-form>

        <div class="text-center mt-5 text-body-2 text-medium-emphasis">
          Already have an active account?
          <router-link to="/login" class="font-weight-bold text-decoration-none" style="color: #0F2342;">
            Sign In
          </router-link>
        </div>
      </template>
    </v-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import LibraryLogo from '@/components/LibraryLogo.vue'

const auth = useAuthStore()
const formRef = ref(null)
const loading = ref(false)
const registered = ref(false)
const errorMsg = ref('')

const form = reactive({
  collegeId: '',
  memberType: 'STUDENT',
  name: '',
  email: '',
  department: '',
  password: ''
})

async function submit() {
  const { valid } = await formRef.value.validate()
  if (!valid) return
  loading.value = true
  errorMsg.value = ''
  try {
    await auth.register(form)
    registered.value = true
  } catch (err) {
    errorMsg.value = err?.response?.data?.message || 'Registration failed'
  } finally {
    loading.value = false
  }
}
</script>
