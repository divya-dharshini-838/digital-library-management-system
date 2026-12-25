<template>
  <div>
    <v-btn variant="text" color="primary" prepend-icon="mdi-arrow-left" to="/catalogue" class="mb-4 px-0">
      Back to Catalogue
    </v-btn>

    <v-progress-linear v-if="loading" indeterminate color="primary" class="mb-4" />

    <template v-if="book">
      <v-card class="lib-card pa-6 pa-md-8 mb-6">
        <v-row>
          <v-col cols="12" sm="4" md="3">
            <BookCoverArt
              :title="book.title"
              :authors="book.authors"
              :categories="book.categories"
              :year="book.publicationYear"
              :cover-url="book.coverUrl"
              :height="290"
            />
          </v-col>

          <v-col cols="12" sm="8" md="9">
            <div class="d-flex flex-wrap ga-2 mb-2">
              <v-chip v-for="cat in book.categories" :key="cat.id" size="small" color="primary" variant="tonal">
                {{ cat.name }}
              </v-chip>
            </div>

            <h1 class="font-serif text-h4 font-weight-bold mb-2" style="color: #0F2342;">
              {{ book.title }}
            </h1>
            <div class="text-subtitle-1 text-medium-emphasis mb-4">
              by <strong>{{ book.authors.map(a => a.name).join(', ') }}</strong>
            </div>

            <p class="text-body-1 mb-5" style="color: #2E3748; line-height: 1.65;">
              {{ book.description || 'No synopsis recorded for this volume.' }}
            </p>

            <v-row dense class="mb-5 pa-4 rounded-lg" style="background: #FBF8F3; border: 1px solid #E6DFD3;">
              <v-col cols="6" sm="3">
                <div class="text-caption text-medium-emphasis">ISBN-13</div>
                <div class="font-weight-bold">{{ book.isbn }}</div>
              </v-col>
              <v-col cols="6" sm="3">
                <div class="text-caption text-medium-emphasis">Publisher &amp; Year</div>
                <div class="font-weight-bold">{{ book.publisher }} ({{ book.publicationYear }})</div>
              </v-col>
              <v-col cols="6" sm="3">
                <div class="text-caption text-medium-emphasis">Edition / Language</div>
                <div class="font-weight-bold">{{ book.edition || 'Standard' }} · {{ book.language }}</div>
              </v-col>
              <v-col cols="6" sm="3">
                <div class="text-caption text-medium-emphasis">Shelf Location</div>
                <div class="font-weight-bold">{{ book.shelfLocation }}</div>
              </v-col>
            </v-row>

            <div class="d-flex flex-wrap align-center ga-4">
              <v-chip :color="book.availableCopies > 0 ? 'success' : 'warning'" variant="flat" size="large">
                {{ book.availableCopies }} of {{ book.totalCopies }} copies available
              </v-chip>

              <v-btn
                v-if="book.availableCopies === 0"
                color="accent"
                size="large"
                prepend-icon="mdi-bookmark-plus-outline"
                :loading="reserving"
                @click="reserveTitle"
              >
                Place Reservation ({{ book.waitingReservations }} in queue)
              </v-btn>
            </div>
          </v-col>
        </v-row>
      </v-card>

      <v-card class="lib-card pa-6">
        <h2 class="font-serif text-h5 font-weight-bold mb-4" style="color: #0F2342;">Physical Copies &amp; Holdings</h2>
        <v-table class="lib-table">
          <thead>
            <tr>
              <th>Accession No</th>
              <th>Shelf Location</th>
              <th>Condition</th>
              <th>Acquired On</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="copy in book.copies" :key="copy.id">
              <td class="font-weight-bold">{{ copy.accessionNo }}</td>
              <td>{{ book.shelfLocation }}</td>
              <td>{{ copy.bookCondition }}</td>
              <td>{{ copy.acquiredOn }}</td>
              <td>
                <v-chip size="small" :color="statusColor(copy.status)" variant="tonal">
                  {{ copy.status }}
                </v-chip>
              </td>
            </tr>
            <tr v-if="!book.copies.length">
              <td colspan="5" class="text-center text-medium-emphasis py-4">No physical copies registered yet.</td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </template>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'
import BookCoverArt from '@/components/BookCoverArt.vue'

const route = useRoute()
const notify = useNotifyStore()
const loading = ref(true)
const reserving = ref(false)
const book = ref(null)

function statusColor(status) {
  if (status === 'AVAILABLE') return 'success'
  if (status === 'ON_LOAN') return 'info'
  if (status === 'RESERVED') return 'warning'
  return 'error'
}

async function loadDetail() {
  loading.value = true
  try {
    const { data } = await api.get(`/books/${route.params.id}`)
    book.value = data
  } catch (err) {
    notify.error(err)
  } finally {
    loading.value = false
  }
}

async function reserveTitle() {
  reserving.value = true
  try {
    await api.post(`/books/${book.value.id}/reservations`)
    notify.success('Reservation placed! You will be notified when a copy is held for you.')
    await loadDetail()
  } catch (err) {
    notify.error(err)
  } finally {
    reserving.value = false
  }
}

onMounted(loadDetail)
</script>
