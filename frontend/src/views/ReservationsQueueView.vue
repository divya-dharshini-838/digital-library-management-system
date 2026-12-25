<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Reservations Queue</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">Active waiting and held reservations ordered first-come, first-served.</p>
    </div>

    <v-card class="lib-card">
      <v-table class="lib-table">
        <thead>
          <tr>
            <th>Book Title</th>
            <th>Member</th>
            <th>College ID</th>
            <th>Status</th>
            <th>Hold Until</th>
            <th class="text-right">Action</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in queue" :key="r.id">
            <td class="font-weight-medium">{{ r.bookTitle }}</td>
            <td>{{ r.memberName }}</td>
            <td>{{ r.collegeId }}</td>
            <td>
              <v-chip size="small" :color="r.status === 'HELD' ? 'success' : 'warning'" variant="tonal">
                {{ r.status }}
              </v-chip>
            </td>
            <td>{{ r.holdUntil || 'Waiting for return' }}</td>
            <td class="text-right">
              <v-btn size="small" color="error" variant="text" @click="cancel(r.id)">Cancel</v-btn>
            </td>
          </tr>
          <tr v-if="!queue.length">
            <td colspan="6" class="text-center text-medium-emphasis py-6">Reservation queue is empty.</td>
          </tr>
        </tbody>
      </v-table>
    </v-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'

const notify = useNotifyStore()
const queue = ref([])

async function loadQueue() {
  try {
    const { data } = await api.get('/reservations')
    queue.value = data
  } catch (err) {
    notify.error(err)
  }
}

async function cancel(id) {
  try {
    await api.delete(`/reservations/${id}`)
    notify.success('Reservation cancelled')
    await loadQueue()
  } catch (err) {
    notify.error(err)
  }
}

onMounted(loadQueue)
</script>
