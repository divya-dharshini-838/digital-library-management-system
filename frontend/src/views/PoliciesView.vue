<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Loan Policy Configuration</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">
        Configure borrowing duration, volume limits, overdue fine rates, and renewal allowances by member type.
      </p>
    </div>

    <v-row>
      <v-col v-for="policy in policies" :key="policy.memberType" cols="12" md="6">
        <v-card class="lib-card pa-6">
          <div class="d-flex align-center justify-space-between mb-4">
            <h2 class="font-serif text-h5 font-weight-bold" style="color: #0F2342;">{{ policy.memberType }} Policy</h2>
            <v-chip color="primary" variant="tonal" size="small">Active Rule</v-chip>
          </div>
          <v-row dense>
            <v-col cols="6">
              <v-text-field v-model.number="policy.loanDays" label="Loan Period (Days)" type="number" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model.number="policy.maxBooks" label="Max Allowed Books" type="number" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model.number="policy.finePerDay" label="Fine Per Day (₹)" type="number" step="0.5" />
            </v-col>
            <v-col cols="6">
              <v-text-field v-model.number="policy.maxRenewals" label="Max Renewals" type="number" />
            </v-col>
          </v-row>
          <v-btn color="primary" class="mt-2" @click="savePolicy(policy)">Save {{ policy.memberType }} Policy</v-btn>
        </v-card>
      </v-col>
    </v-row>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'

const notify = useNotifyStore()
const policies = ref([])

async function loadPolicies() {
  const { data } = await api.get('/policies')
  policies.value = data
}

async function savePolicy(policy) {
  try {
    await api.put(`/policies/${policy.memberType}`, {
      loanDays: policy.loanDays,
      maxBooks: policy.maxBooks,
      finePerDay: policy.finePerDay,
      maxRenewals: policy.maxRenewals
    })
    notify.success(`${policy.memberType} policy updated`)
  } catch (err) {
    notify.error(err)
  }
}

onMounted(loadPolicies)
</script>
