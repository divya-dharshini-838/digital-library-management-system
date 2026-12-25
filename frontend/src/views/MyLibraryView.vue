<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">My Library</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">
        Track current loans, renew eligible items, manage reservations, and inspect fines.
      </p>
    </div>

    <v-card class="lib-card">
      <v-tabs v-model="tab" color="primary" class="px-4 pt-2" style="border-bottom: 1px solid #E6DFD3;">
        <v-tab value="active">Active Loans ({{ activeLoans.length }})</v-tab>
        <v-tab value="reservations">Reservations ({{ reservations.length }})</v-tab>
        <v-tab value="history">Borrowing History ({{ historyLoans.length }})</v-tab>
        <v-tab value="fines">Fines ({{ fines.length }})</v-tab>
      </v-tabs>

      <v-progress-linear v-if="loading" indeterminate color="primary" />

      <v-window v-model="tab" class="pa-5">
        <v-window-item value="active">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Title</th>
                <th>Accession No</th>
                <th>Issued</th>
                <th>Due Date</th>
                <th>Renewals</th>
                <th class="text-right">Action</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="loan in activeLoans" :key="loan.id">
                <td class="font-weight-medium">
                  <router-link :to="`/catalogue/${loan.bookId}`" class="text-decoration-none" style="color: #0F2342;">
                    {{ loan.bookTitle }}
                  </router-link>
                </td>
                <td>{{ loan.accessionNo }}</td>
                <td>{{ loan.issueDate }}</td>
                <td>
                  <v-chip size="small" :color="dueChipColor(loan)" variant="tonal">
                    {{ loan.dueDate }}
                    <span v-if="loan.overdue" class="ml-1">({{ loan.daysOverdue }}d overdue)</span>
                  </v-chip>
                </td>
                <td>{{ loan.renewCount }}</td>
                <td class="text-right">
                  <v-btn
                    size="small"
                    color="primary"
                    variant="outlined"
                    :loading="actionId === loan.id"
                    @click="renewLoan(loan.id)"
                  >
                    Renew
                  </v-btn>
                </td>
              </tr>
              <tr v-if="!activeLoans.length">
                <td colspan="6" class="text-center text-medium-emphasis py-6">You have no active loans.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>

        <v-window-item value="reservations">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Book Title</th>
                <th>ISBN</th>
                <th>Status</th>
                <th>Hold Until</th>
                <th class="text-right">Action</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="res in reservations" :key="res.id">
                <td class="font-weight-medium">{{ res.bookTitle }}</td>
                <td>{{ res.isbn }}</td>
                <td>
                  <v-chip size="small" :color="res.status === 'HELD' ? 'success' : res.status === 'WAITING' ? 'warning' : 'default'" variant="tonal">
                    {{ res.status }}
                  </v-chip>
                </td>
                <td>{{ res.holdUntil || '—' }}</td>
                <td class="text-right">
                  <v-btn
                    v-if="res.status === 'WAITING' || res.status === 'HELD'"
                    size="small"
                    color="error"
                    variant="text"
                    @click="cancelReservation(res.id)"
                  >
                    Cancel
                  </v-btn>
                </td>
              </tr>
              <tr v-if="!reservations.length">
                <td colspan="5" class="text-center text-medium-emphasis py-6">No reservations found.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>

        <v-window-item value="history">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Title</th>
                <th>Accession No</th>
                <th>Issued</th>
                <th>Due Date</th>
                <th>Returned</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="loan in historyLoans" :key="loan.id">
                <td class="font-weight-medium">{{ loan.bookTitle }}</td>
                <td>{{ loan.accessionNo }}</td>
                <td>{{ loan.issueDate }}</td>
                <td>{{ loan.dueDate }}</td>
                <td>{{ loan.returnDate || '—' }}</td>
                <td>
                  <v-chip size="small" :color="loan.status === 'RETURNED' ? 'success' : loan.status === 'LOST' ? 'error' : 'info'" variant="tonal">
                    {{ loan.status }}
                  </v-chip>
                </td>
              </tr>
              <tr v-if="!historyLoans.length">
                <td colspan="6" class="text-center text-medium-emphasis py-6">No borrowing history yet.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>

        <v-window-item value="fines">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Title</th>
                <th>Accession No</th>
                <th>Reason</th>
                <th>Amount</th>
                <th>Status</th>
                <th>Receipt No</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="fine in fines" :key="fine.id">
                <td class="font-weight-medium">{{ fine.bookTitle }}</td>
                <td>{{ fine.accessionNo }}</td>
                <td>{{ fine.reason }}</td>
                <td class="font-weight-bold">₹{{ Number(fine.amount).toFixed(2) }}</td>
                <td>
                  <v-chip size="small" :color="fine.paid ? 'success' : 'error'" variant="tonal">
                    {{ fine.paid ? 'PAID' : 'UNPAID' }}
                  </v-chip>
                </td>
                <td>{{ fine.receiptNo || '—' }}</td>
              </tr>
              <tr v-if="!fines.length">
                <td colspan="6" class="text-center text-medium-emphasis py-6">No fines on your account.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>
      </v-window>
    </v-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'

const notify = useNotifyStore()
const tab = ref('active')
const loading = ref(true)
const actionId = ref(null)
const allLoans = ref([])
const reservations = ref([])
const fines = ref([])

const activeLoans = computed(() => allLoans.value.filter((l) => l.status === 'ACTIVE'))
const historyLoans = computed(() => allLoans.value)

function dueChipColor(loan) {
  if (loan.overdue) return 'error'
  const diff = (new Date(loan.dueDate) - new Date()) / (1000 * 60 * 60 * 24)
  return diff <= 2 ? 'warning' : 'success'
}

async function loadAll() {
  loading.value = true
  try {
    const [loansRes, resRes, finesRes] = await Promise.all([
      api.get('/members/me/loans'),
      api.get('/members/me/reservations'),
      api.get('/members/me/fines')
    ])
    allLoans.value = loansRes.data
    reservations.value = resRes.data
    fines.value = finesRes.data
  } catch (err) {
    notify.error(err)
  } finally {
    loading.value = false
  }
}

async function renewLoan(id) {
  actionId.value = id
  try {
    await api.post(`/loans/${id}/renew`)
    notify.success('Loan renewed successfully')
    await loadAll()
  } catch (err) {
    notify.error(err)
  } finally {
    actionId.value = null
  }
}

async function cancelReservation(id) {
  try {
    await api.delete(`/reservations/${id}`)
    notify.success('Reservation cancelled')
    await loadAll()
  } catch (err) {
    notify.error(err)
  }
}

onMounted(loadAll)
</script>
