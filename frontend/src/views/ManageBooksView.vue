<template>
  <div>
    <div class="lib-page-header d-flex flex-wrap align-center justify-space-between ga-4">
      <div>
        <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Catalogue &amp; Copy Management</h1>
        <p class="text-body-2 text-medium-emphasis mb-0">
          Add or edit bibliographic titles and manage physical accession copies.
        </p>
      </div>
      <v-btn color="primary" prepend-icon="mdi-plus" @click="openBookDialog()">
        Add Book Title
      </v-btn>
    </div>

    <v-card class="lib-card pa-4 mb-4">
      <v-text-field
        v-model="searchQuery"
        label="Filter by title, author, or ISBN..."
        prepend-inner-icon="mdi-magnify"
        hide-details
        clearable
        @keyup.enter="loadBooks(1)"
      />
    </v-card>

    <v-card class="lib-card">
      <v-progress-linear v-if="loading" indeterminate color="primary" />
      <v-table class="lib-table">
        <thead>
          <tr>
            <th>Title &amp; Authors</th>
            <th>ISBN-13</th>
            <th>Shelf</th>
            <th>Availability</th>
            <th class="text-right">Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="book in books" :key="book.id">
            <td>
              <div class="font-weight-bold" style="color: #0F2342;">{{ book.title }}</div>
              <div class="text-caption text-medium-emphasis">{{ book.authors.map(a => a.name).join(', ') }}</div>
            </td>
            <td>{{ book.isbn }}</td>
            <td>{{ book.shelfLocation }}</td>
            <td>
              <v-chip size="small" :color="book.availableCopies > 0 ? 'success' : 'warning'" variant="tonal">
                {{ book.availableCopies }} / {{ book.totalCopies }}
              </v-chip>
            </td>
            <td class="text-right">
              <v-btn size="small" variant="text" color="primary" @click="openCopiesDialog(book)">Copies</v-btn>
              <v-btn size="small" variant="text" color="primary" @click="openBookDialog(book)">Edit</v-btn>
              <v-btn size="small" variant="text" color="error" @click="deleteBook(book.id)">Delete</v-btn>
            </td>
          </tr>
        </tbody>
      </v-table>
      <div class="d-flex justify-center py-4" v-if="totalPages > 1">
        <v-pagination v-model="page" :length="totalPages" color="primary" @update:model-value="loadBooks" />
      </div>
    </v-card>

    <!-- Add/Edit Book Dialog -->
    <v-dialog v-model="bookDialog" max-width="680">
      <v-card class="pa-6">
        <h3 class="font-serif text-h5 font-weight-bold mb-4" style="color: #0F2342;">
          {{ editingBookId ? 'Edit Book Title' : 'Add New Book Title' }}
        </h3>
        <v-form ref="bookFormRef" @submit.prevent="saveBook">
          <v-row dense>
            <v-col cols="12" sm="6">
              <v-text-field v-model="bookForm.isbn" label="ISBN-13" :rules="[v => !!v || 'Required']" />
            </v-col>
            <v-col cols="12" sm="6">
              <v-text-field v-model="bookForm.shelfLocation" label="Shelf Location" :rules="[v => !!v || 'Required']" />
            </v-col>
            <v-col cols="12">
              <v-text-field v-model="bookForm.title" label="Title" :rules="[v => !!v || 'Required']" />
            </v-col>
            <v-col cols="12" sm="4">
              <v-text-field v-model="bookForm.edition" label="Edition" />
            </v-col>
            <v-col cols="12" sm="4">
              <v-text-field v-model="bookForm.publisher" label="Publisher" :rules="[v => !!v || 'Required']" />
            </v-col>
            <v-col cols="12" sm="2">
              <v-text-field v-model.number="bookForm.publicationYear" label="Year" type="number" />
            </v-col>
            <v-col cols="12" sm="2">
              <v-text-field v-model="bookForm.language" label="Language" />
            </v-col>
            <v-col cols="12" sm="6">
              <v-autocomplete
                v-model="bookForm.authorIds"
                :items="authors"
                item-title="name"
                item-value="id"
                label="Authors"
                multiple
                chips
              />
            </v-col>
            <v-col cols="12" sm="6">
              <v-autocomplete
                v-model="bookForm.categoryIds"
                :items="categories"
                item-title="name"
                item-value="id"
                label="Categories"
                multiple
                chips
              />
            </v-col>
            <v-col cols="12">
              <v-text-field v-model="bookForm.coverUrl" label="Cover Image URL (optional)" />
            </v-col>
            <v-col cols="12">
              <v-textarea v-model="bookForm.description" label="Synopsis" rows="2" />
            </v-col>
          </v-row>
          <div class="d-flex justify-end ga-2 mt-3">
            <v-btn variant="text" @click="bookDialog = false">Cancel</v-btn>
            <v-btn type="submit" color="primary" :loading="saving">Save Book</v-btn>
          </div>
        </v-form>
      </v-card>
    </v-dialog>

    <!-- Copy Management Dialog -->
    <v-dialog v-model="copiesDialog" max-width="640">
      <v-card class="pa-6">
        <h3 class="font-serif text-h5 font-weight-bold mb-1" style="color: #0F2342;">Physical Copies</h3>
        <p class="text-body-2 text-medium-emphasis mb-4">{{ activeBookDetail?.title }}</p>

        <v-form @submit.prevent="addCopy" class="d-flex flex-wrap ga-2 mb-4">
          <v-text-field
            v-model="newCopyAcc"
            label="New Accession No (e.g. ACC-009001)"
            hide-details
            style="min-width: 220px;"
          />
          <v-select
            v-model="newCopyCond"
            :items="['GOOD', 'DAMAGED']"
            label="Condition"
            hide-details
            style="max-width: 140px;"
          />
          <v-btn type="submit" color="primary" height="48">Add Copy</v-btn>
        </v-form>

        <v-table class="lib-table" density="compact">
          <thead>
            <tr>
              <th>Accession No</th>
              <th>Condition</th>
              <th>Status</th>
              <th>Update Condition</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="c in activeBookDetail?.copies || []" :key="c.id">
              <td class="font-weight-bold">{{ c.accessionNo }}</td>
              <td>{{ c.bookCondition }}</td>
              <td>
                <v-chip size="x-small" :color="c.status === 'AVAILABLE' ? 'success' : 'info'" variant="tonal">
                  {{ c.status }}
                </v-chip>
              </td>
              <td>
                <v-btn size="x-small" variant="text" color="primary" @click="toggleCondition(c)">
                  Mark {{ c.bookCondition === 'GOOD' ? 'DAMAGED' : 'GOOD' }}
                </v-btn>
              </td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </v-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import api from '@/api/client'
import { useNotifyStore } from '@/stores/notify'

const notify = useNotifyStore()
const loading = ref(false)
const saving = ref(false)
const searchQuery = ref('')
const books = ref([])
const authors = ref([])
const categories = ref([])
const page = ref(1)
const totalPages = ref(1)

const bookDialog = ref(false)
const bookFormRef = ref(null)
const editingBookId = ref(null)
const copiesDialog = ref(false)
const activeBookDetail = ref(null)
const newCopyAcc = ref('')
const newCopyCond = ref('GOOD')

const bookForm = reactive({
  isbn: '',
  title: '',
  edition: '',
  publisher: '',
  publicationYear: new Date().getFullYear(),
  language: 'English',
  shelfLocation: '',
  coverUrl: '',
  description: '',
  authorIds: [],
  categoryIds: []
})

async function loadBooks(targetPage = 1) {
  page.value = targetPage
  loading.value = true
  try {
    const { data } = await api.get('/books', {
      params: { q: searchQuery.value || undefined, page: targetPage - 1, size: 10, sort: 'title,asc' }
    })
    books.value = data.content
    totalPages.value = Math.max(1, data.totalPages)
  } catch (err) {
    notify.error(err)
  } finally {
    loading.value = false
  }
}

function openBookDialog(book = null) {
  if (book) {
    editingBookId.value = book.id
    Object.assign(bookForm, {
      isbn: book.isbn,
      title: book.title,
      edition: book.edition || '',
      publisher: book.publisher || '',
      publicationYear: book.publicationYear,
      language: book.language,
      shelfLocation: book.shelfLocation || '',
      coverUrl: book.coverUrl || '',
      description: book.description || '',
      authorIds: book.authors.map((a) => a.id),
      categoryIds: book.categories.map((c) => c.id)
    })
  } else {
    editingBookId.value = null
    Object.assign(bookForm, {
      isbn: '',
      title: '',
      edition: '',
      publisher: '',
      publicationYear: new Date().getFullYear(),
      language: 'English',
      shelfLocation: '',
      coverUrl: '',
      description: '',
      authorIds: [],
      categoryIds: []
    })
  }
  bookDialog.value = true
}

async function saveBook() {
  const { valid } = await bookFormRef.value.validate()
  if (!valid) return
  saving.value = true
  try {
    if (editingBookId.value) {
      await api.put(`/books/${editingBookId.value}`, bookForm)
      notify.success('Book updated')
    } else {
      await api.post('/books', bookForm)
      notify.success('Book added to catalogue')
    }
    bookDialog.value = false
    await loadBooks(page.value)
  } catch (err) {
    notify.error(err)
  } finally {
    saving.value = false
  }
}

async function deleteBook(id) {
  try {
    await api.delete(`/books/${id}`)
    notify.success('Book deleted')
    await loadBooks(page.value)
  } catch (err) {
    notify.error(err)
  }
}

async function openCopiesDialog(book) {
  try {
    const { data } = await api.get(`/books/${book.id}`)
    activeBookDetail.value = data
    copiesDialog.value = true
  } catch (err) {
    notify.error(err)
  }
}

async function addCopy() {
  if (!newCopyAcc.value) return
  try {
    await api.post(`/books/${activeBookDetail.value.id}/copies`, {
      accessionNo: newCopyAcc.value,
      bookCondition: newCopyCond.value
    })
    newCopyAcc.value = ''
    notify.success('Physical copy added')
    const { data } = await api.get(`/books/${activeBookDetail.value.id}`)
    activeBookDetail.value = data
    await loadBooks(page.value)
  } catch (err) {
    notify.error(err)
  }
}

async function toggleCondition(copy) {
  const nextCond = copy.bookCondition === 'GOOD' ? 'DAMAGED' : 'GOOD'
  try {
    await api.patch(`/copies/${copy.accessionNo}`, { bookCondition: nextCond })
    notify.success(`Updated ${copy.accessionNo} condition`)
    const { data } = await api.get(`/books/${activeBookDetail.value.id}`)
    activeBookDetail.value = data
  } catch (err) {
    notify.error(err)
  }
}

onMounted(async () => {
  const [aRes, cRes] = await Promise.all([api.get('/authors'), api.get('/categories')])
  authors.value = aRes.data
  categories.value = cRes.data
  loadBooks(1)
})
</script>
