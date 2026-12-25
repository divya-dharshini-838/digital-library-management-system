<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Account &amp; Security</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">View your institutional profile and update your password.</p>
    </div>

    <v-row>
      <v-col cols="12" md="6">
        <v-card class="lib-card pa-6">
          <h2 class="font-serif text-h5 font-weight-bold mb-4" style="color: #0F2342;">Member Profile</h2>
          <v-list density="compact">
            <v-list-item title="Full Name" :subtitle="auth.user?.name" />
            <v-list-item title="College / Employee ID" :subtitle="auth.user?.collegeId" />
            <v-list-item title="Email" :subtitle="auth.user?.email" />
            <v-list-item title="Department" :subtitle="auth.user?.department" />
            <v-list-item title="Role & Type" :subtitle="`${auth.user?.role} · ${auth.user?.memberType}`" />
          </v-list>
        </v-card>
      </v-col>

      <v-col cols="12" md="6">
        <v-card class="lib-card pa-6">
          <h2 class="font-serif text-h5 font-weight-bold mb-4" style="color: #0F2342;">Change Password</h2>
          <v-form @submit.prevent="changePassword">
            <v-text-field v-model="currentPassword" label="Current Password" type="password" class="mb-3" />
            <v-text-field v-model="newPassword" label="New Password (min 6 chars)" type="password" class="mb-4" />
            <v-btn type="submit" color="primary" :loading="saving">Update Password</v-btn>
          </v-form>
        </v-card>
      </v-col>
    </v-row>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useNotifyStore } from '@/stores/notify'

const auth = useAuthStore()
const notify = useNotifyStore()
const currentPassword = ref('')
const newPassword = ref('')
const saving = ref(false)

async function changePassword() {
  saving.value = true
  try {
    await api.post('/auth/change-password', {
      currentPassword: currentPassword.value,
      newPassword: newPassword.value
    })
    notify.success('Password updated successfully')
    currentPassword.value = ''
    newPassword.value = ''
  } catch (err) {
    notify.error(err)
  } finally {
    saving.value = false
  }
}
</script>
