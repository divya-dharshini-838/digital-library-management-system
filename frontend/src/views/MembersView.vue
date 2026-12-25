<template>
  <div>
    <div class="lib-page-header d-flex flex-wrap align-center justify-space-between ga-4">
      <div>
        <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Member Directory &amp; Approvals</h1>
        <p class="text-body-2 text-medium-emphasis mb-0">
          Approve pending registrations, manage member status, and create librarian accounts.
        </p>
      </div>
      <v-btn v-if="auth.isAdmin" color="primary" prepend-icon="mdi-account-plus-outline" @click="libDialog = true">
        Create Librarian
      </v-btn>
    </div>

    <v-card class="lib-card pa-4 mb-4">
      <v-row dense align="center">
        <v-col cols="12" md="6">
          <v-text-field
            v-model="q"
            label="Search by name, college ID, email, or department..."
            prepend-inner-icon="mdi-magnify"
            hide-details
            clearable
            @keyup.enter="loadMembers"
          />
        </v-col>
        <v-col cols="6" md="3">
          <v-select
            v-model="activeFilter"
            label="Status"
            :items="[{ title: 'All Accounts', value: null }, { title: 'Pending Approval', value: false }, { title: 'Active', value: true }]"
            hide-details
          />
        </v-col>
        <v-col cols="6" md="3" class="text-right">
          <v-btn color="primary" @click="loadMembers">Filter</v-btn>
        </v-col>
      </v-row>
    </v-card>

    <v-card class="lib-card">
      <v-table class="lib-table">
        <thead>
          <tr>
            <th>College ID</th>
            <th>Name &amp; Email</th>
            <th>Department</th>
            <th>Role / Type</th>
            <th>Status</th>
            <th class="text-right">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="m in members" :key="m.id">
            <td class="font-weight-bold">{{ m.collegeId }}</td>
            <td>
              <div class="font-weight-medium">{{ m.name }}</div>
              <div class="text-caption text-medium-emphasis">{{ m.email }}</div>
            </td>
            <td>{{ m.department }}</td>
            <td>{{ m.role }} · {{ m.memberType }}</td>
            <td>
              <v-chip size="small" :color="m.active ? 'success' : 'warning'" variant="tonal">
                {{ m.active ? 'Active' : 'Pending / Inactive' }}
              </v-chip>
            </td>
            <td class="text-right">
              <v-btn
                size="small"
                :color="m.active ? 'error' : 'success'"
                variant="tonal"
                @click="toggleStatus(m)"
              >
                {{ m.active ? 'Deactivate' : 'Approve & Activate' }}
              </v-btn>
            </td>
          </tr>
        </tbody>
      </v-table>
    </v-card>

    <v-dialog v-model="libDialog" max-width="480">
      <v-card class="pa-6">
        <h3 class="font-serif text-h5 font-weight-bold mb-4" style="color: #0F2342;">Create Librarian Account</h3>
        <v-form @submit.prevent="createLibrarian">
          <v-text-field v-model="libForm.collegeId" label="Employee ID" class="mb-3" />
          <v-text-field v-model="libForm.name" label="Full Name" class="mb-3" />
          <v-text-field v-model="libForm.email" label="Email" type="email" class="mb-3" />
          <v-text-field v-model="libForm.department" label="Department" class="mb-3" />
          <v-text-field v-model="libForm.password" label="Initial Password" type="password" class="mb-4" />
          <div class="d-flex justify-end ga-2">
            <v-btn variant="text" @click="libDialog = false">Cancel</v-btn>
            <v-btn type="submit" color="primary">Create Librarian</v-btn>
          </div>
        </v-form>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useNotifyStore } from '@/stores/notify'

const auth = useAuthStore()
const notify = useNotifyStore()
const q = ref('')
const activeFilter = ref(null)
const members = ref([])
const libDialog = ref(false)
const libForm = reactive({ collegeId: '', name: '', email: '', department: 'Central Library', password: '' })

async function loadMembers() {
  try {
    const { data } = await api.get('/members', {
      params: { q: q.value || undefined, active: activeFilter.value === null ? undefined : activeFilter.value, size: 50 }
    })
    members.value = data.content
  } catch (err) {
    notify.error(err)
  }
}

async function toggleStatus(m) {
  try {
    await api.patch(`/members/${m.id}/status`, { active: !m.active })
    notify.success(`${m.name} is now ${!m.active ? 'active' : 'inactive'}`)
    await loadMembers()
  } catch (err) {
    notify.error(err)
  }
}

async function createLibrarian() {
  try {
    await api.post('/members/librarians', libForm)
    notify.success('Librarian account created')
    libDialog.value = false
    Object.assign(libForm, { collegeId: '', name: '', email: '', department: 'Central Library', password: '' })
    await loadMembers()
  } catch (err) {
    notify.error(err)
  }
}

watch(activeFilter, loadMembers)
onMounted(loadMembers)
</script>
