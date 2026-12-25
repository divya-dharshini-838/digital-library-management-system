<template>
  <div>
    <div class="lib-page-header">
      <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">Authors &amp; Categories</h1>
      <p class="text-body-2 text-medium-emphasis mb-0">Maintain bibliographic master data.</p>
    </div>

    <v-row>
      <v-col cols="12" md="6">
        <v-card class="lib-card pa-5">
          <div class="d-flex justify-space-between align-center mb-4">
            <h2 class="font-serif text-h5 font-weight-bold" style="color: #0F2342;">Authors</h2>
            <v-btn size="small" color="primary" prepend-icon="mdi-plus" @click="openAuthor()">Add Author</v-btn>
          </div>
          <v-table class="lib-table" density="comfortable">
            <thead>
              <tr>
                <th>Name</th>
                <th class="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="a in authors" :key="a.id">
                <td>
                  <div class="font-weight-medium">{{ a.name }}</div>
                  <div class="text-caption text-medium-emphasis text-truncate" style="max-width: 260px;">{{ a.biography }}</div>
                </td>
                <td class="text-right">
                  <v-btn size="x-small" variant="text" color="primary" @click="openAuthor(a)">Edit</v-btn>
                  <v-btn size="x-small" variant="text" color="error" @click="deleteAuthor(a.id)">Delete</v-btn>
                </td>
              </tr>
            </tbody>
          </v-table>
        </v-card>
      </v-col>

      <v-col cols="12" md="6">
        <v-card class="lib-card pa-5">
          <div class="d-flex justify-space-between align-center mb-4">
            <h2 class="font-serif text-h5 font-weight-bold" style="color: #0F2342;">Categories</h2>
            <v-btn size="small" color="primary" prepend-icon="mdi-plus" @click="openCategory()">Add Category</v-btn>
          </div>
          <v-table class="lib-table" density="comfortable">
            <thead>
              <tr>
                <th>Name</th>
                <th class="text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="c in categories" :key="c.id">
                <td>
                  <div class="font-weight-medium">{{ c.name }}</div>
                  <div class="text-caption text-medium-emphasis">{{ c.description }}</div>
                </td>
                <td class="text-right">
                  <v-btn size="x-small" variant="text" color="primary" @click="openCategory(c)">Edit</v-btn>
                  <v-btn size="x-small" variant="text" color="error" @click="deleteCategory(c.id)">Delete</v-btn>
                </td>
              </tr>
            </tbody>
          </v-table>
        </v-card>
      </v-col>
    </v-row>

    <v-dialog v-model="authorDialog" max-width="460">
      <v-card class="pa-6">
        <h3 class="font-serif text-h6 font-weight-bold mb-4">{{ authorForm.id ? 'Edit Author' : 'New Author' }}</h3>
        <v-text-field v-model="authorForm.name" label="Author Name" class="mb-3" />
        <v-textarea v-model="authorForm.biography" label="Biography" rows="3" />
        <div class="d-flex justify-end ga-2 mt-2">
          <v-btn variant="text" @click="authorDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveAuthor">Save</v-btn>
        </div>
      </v-card>
    </v-dialog>

    <v-dialog v-model="categoryDialog" max-width="460">
      <v-card class="pa-6">
        <h3 class="font-serif text-h6 font-weight-bold mb-4">{{ categoryForm.id ? 'Edit Category' : 'New Category' }}</h3>
        <v-text-field v-model="categoryForm.name" label="Category Name" class="mb-3" />
        <v-textarea v-model="categoryForm.description" label="Description" rows="2" />
        <div class="d-flex justify-end ga-2 mt-2">
          <v-btn variant="text" @click="categoryDialog = false">Cancel</v-btn>
          <v-btn color="primary" @click="saveCategory">Save</v-btn>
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
const authors = ref([])
const categories = ref([])
const authorDialog = ref(false)
const categoryDialog = ref(false)

const authorForm = reactive({ id: null, name: '', biography: '' })
const categoryForm = reactive({ id: null, name: '', description: '' })

async function loadAll() {
  const [aRes, cRes] = await Promise.all([api.get('/authors'), api.get('/categories')])
  authors.value = aRes.data
  categories.value = cRes.data
}

function openAuthor(a = null) {
  Object.assign(authorForm, a ? { ...a } : { id: null, name: '', biography: '' })
  authorDialog.value = true
}

function openCategory(c = null) {
  Object.assign(categoryForm, c ? { ...c } : { id: null, name: '', description: '' })
  categoryDialog.value = true
}

async function saveAuthor() {
  try {
    if (authorForm.id) {
      await api.put(`/authors/${authorForm.id}`, { name: authorForm.name, biography: authorForm.biography })
    } else {
      await api.post('/authors', { name: authorForm.name, biography: authorForm.biography })
    }
    notify.success('Author saved')
    authorDialog.value = false
    await loadAll()
  } catch (err) {
    notify.error(err)
  }
}

async function deleteAuthor(id) {
  try {
    await api.delete(`/authors/${id}`)
    notify.success('Author deleted')
    await loadAll()
  } catch (err) {
    notify.error(err)
  }
}

async function saveCategory() {
  try {
    if (categoryForm.id) {
      await api.put(`/categories/${categoryForm.id}`, { name: categoryForm.name, description: categoryForm.description })
    } else {
      await api.post('/categories', { name: categoryForm.name, description: categoryForm.description })
    }
    notify.success('Category saved')
    categoryDialog.value = false
    await loadAll()
  } catch (err) {
    notify.error(err)
  }
}

async function deleteCategory(id) {
  try {
    await api.delete(`/categories/${id}`)
    notify.success('Category deleted')
    await loadAll()
  } catch (err) {
    notify.error(err)
  }
}

onMounted(loadAll)
</script>
