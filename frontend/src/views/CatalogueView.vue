<template>
  <div>
    <div class="lib-page-header d-flex flex-wrap align-center justify-space-between ga-4">
      <div>
        <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">OPAC Catalogue Search</h1>
        <p class="text-body-2 text-medium-emphasis mb-0">
          Search by title, author, ISBN-13, or publisher with real-time shelf availability.
        </p>
      </div>
      <v-btn
        :variant="showNewArrivals ? 'flat' : 'outlined'"
        :color="showNewArrivals ? 'accent' : 'primary'"
        prepend-icon="mdi-star-four-points-outline"
        @click="toggleNewArrivals"
      >
        New Arrivals (30 Days)
      </v-btn>
    </div>

    <v-card class="lib-card pa-4 pa-md-5 mb-6" v-if="!showNewArrivals">
      <v-row dense align="center">
        <v-col cols="12" md="5">
          <v-text-field
            v-model="filters.q"
            label="Search books, authors, ISBN..."
            prepend-inner-icon="mdi-magnify"
            clearable
            hide-details
            @keyup.enter="loadBooks(1)"
          />
        </v-col>
        <v-col cols="12" sm="6" md="2">
          <v-select
            v-model="filters.language"
            label="Language"
            :items="['All', ...languages]"
            hide-details
          />
        </v-col>
        <v-col cols="12" sm="6" md="2">
          <v-select
            v-model="filters.sort"
            label="Sort By"
            :items="sortOptions"
            item-title="label"
            item-value="value"
            hide-details
          />
        </v-col>
        <v-col cols="12" md="3" class="d-flex align-center justify-space-between ga-2">
          <v-switch
            v-model="filters.availableOnly"
            label="Available only"
            color="success"
            hide-details
            density="compact"
          />
          <v-btn color="primary" @click="loadBooks(1)">Search</v-btn>
        </v-col>
      </v-row>

      <div class="d-flex flex-wrap ga-2 mt-4">
        <v-chip
          :color="filters.categoryId === null ? 'primary' : 'default'"
          :variant="filters.categoryId === null ? 'flat' : 'outlined'"
          size="small"
          @click="selectCategory(null)"
        >
          All Subjects
        </v-chip>
        <v-chip
          v-for="cat in categories"
          :key="cat.id"
          :color="filters.categoryId === cat.id ? 'primary' : 'default'"
          :variant="filters.categoryId === cat.id ? 'flat' : 'outlined'"
          size="small"
          @click="selectCategory(cat.id)"
        >
          {{ cat.name }}
        </v-chip>
      </div>
    </v-card>

    <v-progress-linear v-if="loading" indeterminate color="primary" class="mb-4" />

    <v-row v-if="displayedBooks.length">
      <v-col v-for="book in displayedBooks" :key="book.id" cols="12" sm="6" md="4" lg="3">
        <v-card class="lib-card lib-card-hover pa-4 h-100 d-flex flex-column" :to="`/catalogue/${book.id}`">
          <BookCoverArt
            :title="book.title"
            :authors="book.authors"
            :categories="book.categories"
            :year="book.publicationYear"
            :cover-url="book.coverUrl"
            :height="200"
          />
          <div class="mt-3 flex-grow-1">
            <div class="font-weight-bold text-body-1" style="color: #0F2342; line-height: 1.3;">
              {{ book.title }}
            </div>
            <div class="text-caption text-medium-emphasis mt-1">
              {{ book.authors.map(a => a.name).join(', ') }}
            </div>
            <div class="text-caption text-medium-emphasis mt-1">
              {{ book.publisher }} · {{ book.publicationYear }}
            </div>
          </div>

          <div class="d-flex align-center justify-space-between mt-3 pt-2" style="border-top: 1px solid #F4EFE6;">
            <v-chip
              size="x-small"
              :color="book.availableCopies > 0 ? 'success' : 'warning'"
              variant="tonal"
              class="font-weight-bold"
            >
              {{ book.availableCopies }} of {{ book.totalCopies }} available
            </v-chip>
            <span class="text-caption text-medium-emphasis">{{ book.shelfLocation }}</span>
          </div>
        </v-card>
      </v-col>
    </v-row>

    <v-card v-else-if="!loading" class="lib-card pa-10 text-center">
      <v-icon size="48" color="medium-emphasis" class="mb-3">mdi-book-off-outline</v-icon>
      <div class="font-serif text-h6" style="color: #0F2342;">No matching volumes found</div>
      <div class="text-body-2 text-medium-emphasis mt-1">Try broadening your search terms or clearing subject filters.</div>
    </v-card>

    <div class="d-flex justify-center mt-6" v-if="!showNewArrivals && totalPages > 1">
      <v-pagination
        v-model="page"
        :length="totalPages"
        color="primary"
        @update:model-value="loadBooks"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'
import BookCoverArt from '@/components/BookCoverArt.vue'

const notify = useNotifyStore()
const loading = ref(false)
const books = ref([])
const newArrivals = ref([])
const showNewArrivals = ref(false)
const categories = ref([])
const languages = ref([])
const page = ref(1)
const totalPages = ref(1)

const filters = reactive({
  q: '',
  categoryId: null,
  language: 'All',
  availableOnly: false,
  sort: 'title,asc'
})

const sortOptions = [
  { label: 'Title (A–Z)', value: 'title,asc' },
  { label: 'Title (Z–A)', value: 'title,desc' },
  { label: 'Year (Newest)', value: 'publicationYear,desc' },
  { label: 'Year (Oldest)', value: 'publicationYear,asc' }
]

const displayedBooks = computed(() => (showNewArrivals.value ? newArrivals.value : books.value))

async function loadBooks(targetPage = 1) {
  page.value = targetPage
  loading.value = true
  try {
    const params = {
      q: filters.q || undefined,
      categoryId: filters.categoryId || undefined,
      language: filters.language && filters.language !== 'All' ? filters.language : undefined,
      availableOnly: filters.availableOnly,
      page: targetPage - 1,
      size: 10,
      sort: filters.sort
    }
    const { data } = await api.get('/books', { params })
    books.value = data.content
    totalPages.value = Math.max(1, data.totalPages)
  } catch (err) {
    notify.error(err)
  } finally {
    loading.value = false
  }
}

function selectCategory(id) {
  filters.categoryId = id
  loadBooks(1)
}

async function toggleNewArrivals() {
  showNewArrivals.value = !showNewArrivals.value
  if (showNewArrivals.value && !newArrivals.value.length) {
    loading.value = true
    try {
      const { data } = await api.get('/books/new-arrivals')
      newArrivals.value = data
    } catch (err) {
      notify.error(err)
    } finally {
      loading.value = false
    }
  }
}

watch(() => [filters.availableOnly, filters.sort, filters.language], () => {
  if (!showNewArrivals.value) loadBooks(1)
})

onMounted(async () => {
  try {
    const [catRes, langRes] = await Promise.all([api.get('/categories'), api.get('/books/languages')])
    categories.value = catRes.data
    languages.value = langRes.data
  } catch (err) {
    notify.error(err)
  }
  loadBooks(1)
})
</script>
