<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Circulation Desk</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">
        Barcode-ready counter for issuing, returning, renewing, and settling fines.
      </p>
    </div>

    <v-row class="mb-6">
      <v-col cols="12" md="6">
        <v-card class="lib-card pa-6" height="100%">
          <div class="d-flex align-center ga-2 mb-4">
            <v-icon color="primary">mdi-book-arrow-right-outline</v-icon>
            <h2 class="font-serif text-h5 font-weight-bold" style="color: #0F2342;">Issue Volume</h2>
          </div>
          <v-form @submit.prevent="issueBook">
            <v-text-field
              v-model="issueForm.collegeId"
              label="Member College ID (e.g. STU-2024-042)"
              prepend-inner-icon="mdi-card-account-details-outline"
              class="mb-3"
              @keyup.enter="focusAccession"
            />
            <v-text-field
              ref="issueAccInput"
              v-model="issueForm.accessionNo"
              label="Copy Accession No (e.g. ACC-001002)"
              prepend-inner-icon="mdi-barcode-scan"
              class="mb-4"
            />
            <v-btn type="submit" color="primary" size="large" block :loading="issuing">
              Issue Copy
            </v-btn>
          </v-form>
        </v-card>
      </v-col>

      <v-col cols="12" md="6">
        <v-card class="lib-card pa-6" height="100%">
          <div class="d-flex align-center ga-2 mb-4">
            <v-icon color="#C59B27">mdi-book-arrow-left-outline</v-icon>
            <h2 class="font-serif text-h5 font-weight-bold" style="color: #0F2342;">Quick Return</h2>
          </div>
          <v-form @submit.prevent="returnByAccession">
            <v-text-field
              v-model="returnAccessionNo"
              label="Scan or enter Accession No"
              prepend-inner-icon="mdi-barcode-scan"
              class="mb-4"
            />
            <v-btn type="submit" color="accent" size="large" block :loading="returning">
              Process Return
            </v-btn>
          </v-form>

          <v-alert v-if="lastReturn" type="info" variant="tonal" class="mt-4" density="compact">
            Returned <strong>{{ lastReturn.bookTitle }}</strong> ({{ lastReturn.accessionNo }}).
            <span v-if="lastReturn.fine">
              Overdue fine generated: <strong>₹{{ Number(lastReturn.fine.amount).toFixed(2) }}</strong>.
            </span>
            <span v-else>No fine incurred.</span>
          </v-alert>
        </v-card>
      </v-col>
    </v-row>

    <v-card class="lib-card mb-6">
      <v-tabs v-model="tab" color="primary" class="px-4 pt-2" style="border-bottom: 1px solid #E6DFD3;">
        <v-tab value="active">Active Loans ({{ activeLoans.length }})</v-tab>
        <v-tab value="fines">Unpaid Fines ({{ unpaidFines.length }})</v-tab>
      </v-tabs>

      <v-window v-model="tab" class="pa-5">
        <v-window-item value="active">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Accession</th>
                <th>Title</th>
                <th>Member</th>
                <th>Due Date</th>
                <th>Status</th>
                <th class="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="loan in activeLoans" :key="loan.id">
                <td class="font-weight-bold text-no-wrap">{{ loan.accessionNo }}</td>
                <td>{{ loan.bookTitle }}</td>
                <td>{{ loan.memberName }} <span class="text-caption text-medium-emphasis text-no-wrap">({{ loan.collegeId }})</span></td>
                <td class="text-no-wrap">
                  <v-chip size="small" :color="loan.overdue ? 'error' : 'success'" variant="tonal">
                    {{ loan.dueDate }}
                  </v-chip>
                </td>
                <td class="text-no-wrap">{{ loan.overdue ? `${loan.daysOverdue}d overdue` : 'On Time' }}</td>
                <td class="text-right text-no-wrap">
                  <v-btn size="x-small" color="primary" variant="flat" class="mr-1" @click="returnLoan(loan.id)">Return</v-btn>
                  <v-btn size="x-small" color="primary" variant="outlined" class="mr-1" @click="renewLoan(loan.id)">Renew</v-btn>
                  <v-btn size="x-small" color="error" variant="text" @click="markLost(loan.id)">Lost</v-btn>
                </td>
              </tr>
              <tr v-if="!activeLoans.length">
                <td colspan="6" class="text-center text-medium-emphasis py-6">No active loans.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>

        <v-window-item value="fines">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Member</th>
                <th>Book Title</th>
                <th>Reason</th>
                <th>Amount</th>
                <th class="text-right">Action</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="fine in unpaidFines" :key="fine.id">
                <td>{{ fine.memberName }} ({{ fine.collegeId }})</td>
                <td>{{ fine.bookTitle }}</td>
                <td>{{ fine.reason }}</td>
                <td class="font-weight-bold text-error">₹{{ Number(fine.amount).toFixed(2) }}</td>
                <td class="text-right">
                  <v-btn size="small" color="success" variant="tonal" @click="openPayDialog(fine)">
                    Record Payment
                  </v-btn>
                </td>
              </tr>
              <tr v-if="!unpaidFines.length">
                <td colspan="5" class="text-center text-medium-emphasis py-6">No unpaid fines.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>
      </v-window>
    </v-card>

    <v-dialog v-model="payDialog" max-width="420">
      <v-card class="pa-6">
        <h3 class="font-serif text-h6 font-weight-bold mb-2" style="color: #0F2342;">Record Fine Payment</h3>
        <p class="text-body-2 text-medium-emphasis mb-4">
          Amount: <strong>₹{{ Number(selectedFine?.amount || 0).toFixed(2) }}</strong> for {{ selectedFine?.memberName }}
        </p>
        <v-text-field v-model="receiptNo" label="Receipt Number" placeholder="e.g. RCP-2026-081" />
        <div class="d-flex justify-end ga-2 mt-2">
          <v-btn variant="text" @click="payDialog = false">Cancel</v-btn>
          <v-btn color="success" @click="confirmPayFine">Confirm Payment</v-btn>
        </div>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'

const notify = useNotifyStore()
const tab = ref('active')
const issuing = ref(false)
const returning = ref(false)
const issueAccInput = ref(null)
const returnAccessionNo = ref('')
const lastReturn = ref(null)
const activeLoans = ref([])
const unpaidFines = ref([])
const payDialog = ref(false)
const selectedFine = ref(null)
const receiptNo = ref('')

const issueForm = reactive({
  collegeId: '',
  accessionNo: ''
})

function focusAccession() {
  issueAccInput.value?.focus()
}

async function loadData() {
  try {
    const [loansRes, finesRes] = await Promise.all([
      api.get('/loans/active', { params: { size: 50 } }),
      api.get('/fines/unpaid')
    ])
    activeLoans.value = loansRes.data.content
    unpaidFines.value = finesRes.data
  } catch (err) {
    notify.error(err)
  }
}

async function issueBook() {
  if (!issueForm.collegeId || !issueForm.accessionNo) return
  issuing.value = true
  try {
    const { data } = await api.post('/loans', issueForm)
    notify.success(`Issued ${data.accessionNo} to ${data.memberName} (due ${data.dueDate})`)
    issueForm.accessionNo = ''
    await loadData()
  } catch (err) {
    notify.error(err)
  } finally {
    issuing.value = false
  }
}

async function returnByAccession() {
  if (!returnAccessionNo.value) return
  returning.value = true
  try {
    const { data } = await api.post('/loans/return-by-accession', { accessionNo: returnAccessionNo.value })
    lastReturn.value = data
    returnAccessionNo.value = ''
    notify.success(`Returned ${data.accessionNo}`)
    await loadData()
  } catch (err) {
    notify.error(err)
  } finally {
    returning.value = false
  }
}

async function returnLoan(id) {
  try {
    const { data } = await api.post(`/loans/${id}/return`)
    lastReturn.value = data
    notify.success(`Returned ${data.accessionNo}`)
    await loadData()
  } catch (err) {
    notify.error(err)
  }
}

async function renewLoan(id) {
  try {
    await api.post(`/loans/${id}/renew`)
    notify.success('Loan renewed')
    await loadData()
  } catch (err) {
    notify.error(err)
  }
}

async function markLost(id) {
  try {
    await api.post(`/loans/${id}/lost`)
    notify.info('Copy marked as lost and replacement charge applied')
    await loadData()
  } catch (err) {
    notify.error(err)
  }
}

function openPayDialog(fine) {
  selectedFine.value = fine
  receiptNo.value = `RCP-${new Date().getFullYear()}-${String(fine.id).padStart(4, '0')}`
  payDialog.value = true
}

async function confirmPayFine() {
  try {
    await api.post(`/fines/${selectedFine.value.id}/payment`, { receiptNo: receiptNo.value })
    notify.success('Fine payment recorded')
    payDialog.value = false
    await loadData()
  } catch (err) {
    notify.error(err)
  }
}

onMounted(loadData)
</script>
