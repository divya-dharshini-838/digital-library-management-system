<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Reports &amp; No-Dues Clearance</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">
        Overdue tracking, printable semester no-dues certificates, and collection demand analytics.
      </p>
    </div>

    <v-card class="lib-card">
      <v-tabs v-model="tab" color="primary" class="px-4 pt-2" style="border-bottom: 1px solid #E6DFD3;">
        <v-tab value="overdue">Overdue Loans ({{ overdueList.length }})</v-tab>
        <v-tab value="nodues">No-Dues Checker</v-tab>
        <v-tab value="popular">Most Borrowed Titles</v-tab>
      </v-tabs>

      <v-window v-model="tab" class="pa-5">
        <v-window-item value="overdue">
          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Member</th>
                <th>Department</th>
                <th>Title</th>
                <th>Accession No</th>
                <th>Due Date</th>
                <th>Days Overdue</th>
                <th class="text-right">Est. Fine</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in overdueList" :key="row.loanId">
                <td>{{ row.memberName }} <span class="text-no-wrap text-caption text-medium-emphasis">({{ row.collegeId }})</span></td>
                <td>{{ row.department }}</td>
                <td class="font-weight-medium">{{ row.bookTitle }}</td>
                <td class="text-no-wrap">{{ row.accessionNo }}</td>
                <td class="text-no-wrap">{{ row.dueDate }}</td>
                <td class="text-no-wrap">
                  <v-chip size="small" color="error" variant="tonal">{{ row.daysOverdue }} days</v-chip>
                </td>
                <td class="text-right font-weight-bold text-no-wrap">₹{{ Number(row.estimatedFine).toFixed(2) }}</td>
              </tr>
              <tr v-if="!overdueList.length">
                <td colspan="7" class="text-center text-medium-emphasis py-6">No overdue loans at this time.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>

        <v-window-item value="nodues">
          <div class="d-flex flex-wrap ga-3 align-center mb-6 no-print">
            <v-text-field
              v-model="collegeId"
              label="Enter College ID (e.g. STU-2024-042)"
              hide-details
              style="max-width: 340px;"
              @keyup.enter="checkNoDues"
            />
            <v-btn color="primary" height="48" @click="checkNoDues">Verify Clearance</v-btn>
            <v-btn v-if="noDues" variant="outlined" color="primary" height="48" prepend-icon="mdi-printer" @click="printCert">
              Print Certificate
            </v-btn>
          </div>

          <v-card v-if="noDues" class="pa-8" style="border: 2px solid #0F2342; background: #FFFEFA;">
            <div class="text-center mb-6">
              <div class="text-overline font-weight-bold" style="color: #C59B27; letter-spacing: 0.14em;">
                UNIVERSITY CENTRAL LIBRARY
              </div>
              <h2 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">No-Dues Clearance Certificate</h2>
            </div>

            <v-row class="mb-4">
              <v-col cols="6">
                <div class="text-caption text-medium-emphasis">Member Name</div>
                <div class="font-weight-bold text-body-1">{{ noDues.memberName }}</div>
              </v-col>
              <v-col cols="6">
                <div class="text-caption text-medium-emphasis">College / Employee ID</div>
                <div class="font-weight-bold text-body-1">{{ noDues.collegeId }}</div>
              </v-col>
              <v-col cols="6">
                <div class="text-caption text-medium-emphasis">Department</div>
                <div class="font-weight-bold">{{ noDues.department }}</div>
              </v-col>
              <v-col cols="6">
                <div class="text-caption text-medium-emphasis">Member Type</div>
                <div class="font-weight-bold">{{ noDues.memberType }}</div>
              </v-col>
            </v-row>

            <v-alert :type="noDues.cleared ? 'success' : 'error'" variant="tonal" class="mt-4">
              <div class="font-weight-bold">
                {{ noDues.cleared ? 'CLEARED — No active loans or unpaid library fines.' : 'NOT CLEARED — Outstanding obligations remain.' }}
              </div>
              <div class="text-body-2 mt-1">
                Active Loans: {{ noDues.activeLoans }} · Unpaid Fines: {{ noDues.unpaidFineCount }} (₹{{ Number(noDues.unpaidFineTotal).toFixed(2) }})
              </div>
            </v-alert>
          </v-card>
        </v-window-item>

        <v-window-item value="popular">
          <div class="d-flex flex-wrap ga-3 align-center mb-4">
            <v-text-field v-model="fromDate" label="From" type="date" hide-details style="max-width: 190px;" />
            <v-text-field v-model="toDate" label="To" type="date" hide-details style="max-width: 190px;" />
            <v-btn color="primary" height="48" @click="loadMostBorrowed">Apply Range</v-btn>
          </div>

          <v-table class="lib-table">
            <thead>
              <tr>
                <th>Rank</th>
                <th>Title</th>
                <th>ISBN</th>
                <th class="text-right">Times Borrowed</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, idx) in mostBorrowed" :key="item.bookId">
                <td class="font-weight-bold">#{{ idx + 1 }}</td>
                <td class="font-weight-medium">{{ item.title }}</td>
                <td>{{ item.isbn }}</td>
                <td class="text-right font-weight-bold">{{ item.borrowCount }}</td>
              </tr>
              <tr v-if="!mostBorrowed.length">
                <td colspan="4" class="text-center text-medium-emphasis py-6">No loans in selected date range.</td>
              </tr>
            </tbody>
          </v-table>
        </v-window-item>
      </v-window>
    </v-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'

const notify = useNotifyStore()
const tab = ref('overdue')
const overdueList = ref([])
const collegeId = ref('')
const noDues = ref(null)
const mostBorrowed = ref([])
const fromDate = ref(new Date(Date.now() - 180 * 86400000).toISOString().slice(0, 10))
const toDate = ref(new Date().toISOString().slice(0, 10))

async function loadOverdue() {
  try {
    const { data } = await api.get('/reports/overdue', { params: { size: 50 } })
    overdueList.value = data.content
  } catch (err) {
    notify.error(err)
  }
}

async function checkNoDues() {
  if (!collegeId.value) return
  try {
    const { data } = await api.get(`/members/${collegeId.value.trim()}/no-dues`)
    noDues.value = data
  } catch (err) {
    noDues.value = null
    notify.error(err)
  }
}

async function loadMostBorrowed() {
  try {
    const { data } = await api.get('/reports/most-borrowed', {
      params: { from: fromDate.value, to: toDate.value, limit: 15 }
    })
    mostBorrowed.value = data
  } catch (err) {
    notify.error(err)
  }
}

function printCert() {
  window.print()
}

onMounted(() => {
  loadOverdue()
  loadMostBorrowed()
})
</script>
