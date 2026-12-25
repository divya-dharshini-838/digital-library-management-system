<template>
  <div>
    <div class="lib-page-header d-flex flex-wrap align-center justify-space-between ga-4">
      <div>
        <div class="text-caption text-uppercase font-weight-bold mb-1" style="color: #C59B27; letter-spacing: 0.08em;">
          {{ auth.isAdmin ? 'Administrator Console' : auth.isLibrarian ? 'Librarian Desk' : 'Member Portal' }}
        </div>
        <h1 class="font-serif text-h4 font-weight-bold" style="color: #0F2342;">
          Welcome back, {{ auth.user?.name }}
        </h1>
        <p class="text-body-2 text-medium-emphasis mb-0">
          {{ auth.user?.department }} · {{ auth.user?.collegeId }}
        </p>
      </div>
      <div class="d-flex flex-wrap ga-2">
        <v-btn color="primary" prepend-icon="mdi-book-search-outline" to="/catalogue">
          Browse Catalogue
        </v-btn>
        <v-btn v-if="auth.isStaff" color="accent" variant="flat" prepend-icon="mdi-barcode-scan" to="/circulation">
          Open Circulation Desk
        </v-btn>
      </div>
    </div>

    <v-progress-linear v-if="loading" indeterminate color="primary" class="mb-6" />

    <!-- STAFF DASHBOARD (ADMIN & LIBRARIAN) -->
    <template v-if="auth.isStaff && analytics">
      <v-row class="mb-4">
        <v-col cols="12" sm="6" lg="3">
          <v-card class="lib-card pa-5">
            <div class="d-flex justify-space-between align-start">
              <div>
                <div class="text-caption text-medium-emphasis text-uppercase font-weight-bold">Catalogue Holdings</div>
                <div class="font-serif text-h4 font-weight-bold mt-1" style="color: #0F2342;">
                  {{ analytics.totalBooks }}
                </div>
                <div class="text-caption text-medium-emphasis mt-1">
                  {{ analytics.availableCopies }} of {{ analytics.totalCopies }} copies available
                </div>
              </div>
              <v-avatar color="#F4EFE6" size="42">
                <v-icon color="primary">mdi-bookshelf</v-icon>
              </v-avatar>
            </div>
          </v-card>
        </v-col>

        <v-col cols="12" sm="6" lg="3">
          <v-card class="lib-card pa-5">
            <div class="d-flex justify-space-between align-start">
              <div>
                <div class="text-caption text-medium-emphasis text-uppercase font-weight-bold">Active Circulation</div>
                <div class="font-serif text-h4 font-weight-bold mt-1" style="color: #0F2342;">
                  {{ analytics.activeLoans }}
                </div>
                <div class="text-caption mt-1" :class="analytics.overdueLoans > 0 ? 'text-error font-weight-bold' : 'text-medium-emphasis'">
                  {{ analytics.overdueLoans }} overdue · {{ analytics.activeReservations }} in hold queue
                </div>
              </div>
              <v-avatar color="#F4EFE6" size="42">
                <v-icon color="primary">mdi-swap-horizontal</v-icon>
              </v-avatar>
            </div>
          </v-card>
        </v-col>

        <v-col cols="12" sm="6" lg="3">
          <v-card class="lib-card pa-5">
            <div class="d-flex justify-space-between align-start">
              <div>
                <div class="text-caption text-medium-emphasis text-uppercase font-weight-bold">Registered Members</div>
                <div class="font-serif text-h4 font-weight-bold mt-1" style="color: #0F2342;">
                  {{ analytics.totalMembers }}
                </div>
                <div class="text-caption mt-1" :class="analytics.pendingApprovals > 0 ? 'text-warning font-weight-bold' : 'text-medium-emphasis'">
                  {{ analytics.pendingApprovals }} pending approval
                </div>
              </div>
              <v-avatar color="#F4EFE6" size="42">
                <v-icon color="primary">mdi-account-school-outline</v-icon>
              </v-avatar>
            </div>
          </v-card>
        </v-col>

        <v-col cols="12" sm="6" lg="3">
          <v-card class="lib-card pa-5">
            <div class="d-flex justify-space-between align-start">
              <div>
                <div class="text-caption text-medium-emphasis text-uppercase font-weight-bold">Fine Ledger</div>
                <div class="font-serif text-h4 font-weight-bold mt-1" style="color: #0F2342;">
                  ₹{{ Number(analytics.unpaidFinesTotal).toFixed(0) }}
                </div>
                <div class="text-caption text-success mt-1">
                  ₹{{ Number(analytics.collectedFinesTotal).toFixed(0) }} collected to date
                </div>
              </div>
              <v-avatar color="#F4EFE6" size="42">
                <v-icon color="#C59B27">mdi-cash-multiple</v-icon>
              </v-avatar>
            </div>
          </v-card>
        </v-col>
      </v-row>

      <v-row class="mb-4">
        <v-col cols="12" md="6">
          <v-card class="lib-card pa-5" height="100%">
            <div class="d-flex align-center justify-space-between mb-4">
              <div>
                <h3 class="font-serif text-h6 font-weight-bold" style="color: #0F2342;">Collection by Subject</h3>
                <div class="text-caption text-medium-emphasis">Distribution of catalogued titles</div>
              </div>
            </div>
            <div style="height: 260px;">
              <Doughnut :data="categoryChartData" :options="doughnutOptions" />
            </div>
          </v-card>
        </v-col>

        <v-col cols="12" md="6">
          <v-card class="lib-card pa-5" height="100%">
            <div class="d-flex align-center justify-space-between mb-4">
              <div>
                <h3 class="font-serif text-h6 font-weight-bold" style="color: #0F2342;">Physical Copy Status</h3>
                <div class="text-caption text-medium-emphasis">Real-time inventory breakdown</div>
              </div>
            </div>
            <div style="height: 260px;">
              <Bar :data="statusChartData" :options="barOptions" />
            </div>
          </v-card>
        </v-col>
      </v-row>

      <v-card class="lib-card pa-5">
        <div class="d-flex align-center justify-space-between mb-3">
          <h3 class="font-serif text-h6 font-weight-bold" style="color: #0F2342;">Most Borrowed Titles</h3>
          <v-btn variant="text" color="primary" to="/reports" append-icon="mdi-arrow-right">Full Reports</v-btn>
        </div>
        <v-table class="lib-table">
          <thead>
            <tr>
              <th>Title</th>
              <th>ISBN</th>
              <th class="text-right">Total Loans</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in analytics.topBorrowedBooks" :key="item.bookId">
              <td>
                <router-link :to="`/catalogue/${item.bookId}`" class="font-weight-medium text-decoration-none" style="color: #0F2342;">
                  {{ item.title }}
                </router-link>
              </td>
              <td class="text-medium-emphasis">{{ item.isbn }}</td>
              <td class="text-right font-weight-bold">{{ item.borrowCount }}</td>
            </tr>
            <tr v-if="!analytics.topBorrowedBooks.length">
              <td colspan="3" class="text-center text-medium-emphasis py-4">No borrowing records yet</td>
            </tr>
          </tbody>
        </v-table>
      </v-card>
    </template>

    <!-- MEMBER DASHBOARD (STUDENT / FACULTY) -->
    <template v-else-if="!auth.isStaff">
      <v-row class="mb-6">
        <v-col cols="12" md="4">
          <v-card class="lib-card pa-5" height="100%">
            <div class="text-caption text-uppercase font-weight-bold text-medium-emphasis">Active Loans</div>
            <div class="font-serif text-h3 font-weight-bold mt-2" style="color: #0F2342;">{{ myLoans.length }}</div>
            <div class="text-body-2 text-medium-emphasis mt-1">
              {{ overdueCount > 0 ? `${overdueCount} overdue item(s) require attention` : 'All current loans are on schedule' }}
            </div>
            <v-btn variant="text" color="primary" class="px-0 mt-3" to="/my-library" append-icon="mdi-arrow-right">
              Manage Loans
            </v-btn>
          </v-card>
        </v-col>

        <v-col cols="12" md="4">
          <v-card class="lib-card pa-5" height="100%">
            <div class="text-caption text-uppercase font-weight-bold text-medium-emphasis">Outstanding Fines</div>
            <div class="font-serif text-h3 font-weight-bold mt-2" :style="{ color: unpaidTotal > 0 ? '#B83232' : '#1E7E5A' }">
              ₹{{ unpaidTotal.toFixed(2) }}
            </div>
            <div class="text-body-2 text-medium-emphasis mt-1">
              {{ unpaidTotal > 0 ? 'Settle dues at the library counter' : 'Zero pending dues' }}
            </div>
            <v-btn variant="text" color="primary" class="px-0 mt-3" to="/my-library" append-icon="mdi-arrow-right">
              View Fine Ledger
            </v-btn>
          </v-card>
        </v-col>

        <v-col cols="12" md="4">
          <v-card class="lib-card pa-5" height="100%">
            <div class="text-caption text-uppercase font-weight-bold text-medium-emphasis">No-Dues Clearance</div>
            <div class="mt-3">
              <v-chip :color="noDues?.cleared ? 'success' : 'warning'" variant="tonal" size="large">
                <v-icon start>{{ noDues?.cleared ? 'mdi-check-decagram' : 'mdi-clock-outline' }}</v-icon>
                {{ noDues?.cleared ? 'Cleared for Semester' : 'Active Obligations' }}
              </v-chip>
            </div>
            <div class="text-body-2 text-medium-emphasis mt-3">
              Requires 0 active loans and ₹0 unpaid fines.
            </div>
          </v-card>
        </v-col>
      </v-row>

      <div class="d-flex align-center justify-space-between mb-4">
        <div>
          <h2 class="font-serif text-h5 font-weight-bold" style="color: #0F2342;">New Arrivals</h2>
          <div class="text-body-2 text-medium-emphasis">Volumes added to the collection in the last 30 days</div>
        </div>
        <v-btn variant="outlined" color="primary" to="/catalogue">Full Catalogue</v-btn>
      </div>

      <v-row>
        <v-col v-for="book in newArrivals.slice(0, 4)" :key="book.id" cols="12" sm="6" md="3">
          <v-card class="lib-card lib-card-hover pa-4 h-100 d-flex flex-column" :to="`/catalogue/${book.id}`">
            <BookCoverArt
              :title="book.title"
              :authors="book.authors"
              :categories="book.categories"
              :year="book.publicationYear"
              :cover-url="book.coverUrl"
              :height="190"
            />
            <div class="mt-3 flex-grow-1">
              <div class="font-weight-bold text-body-1" style="color: #0F2342; line-height: 1.3;">{{ book.title }}</div>
              <div class="text-caption text-medium-emphasis mt-1">
                {{ book.authors.map(a => a.name).join(', ') }}
              </div>
            </div>
            <div class="mt-3">
              <v-chip size="x-small" :color="book.availableCopies > 0 ? 'success' : 'warning'" variant="tonal">
                {{ book.availableCopies }} of {{ book.totalCopies }} available
              </v-chip>
            </div>
          </v-card>
        </v-col>
      </v-row>
    </template>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Bar, Doughnut } from 'vue-chartjs'
import {
  Chart as ChartJS,
  Title,
  Tooltip,
  Legend,
  ArcElement,
  BarElement,
  CategoryScale,
  LinearScale
} from 'chart.js'
import api from '@/api/client'
import { useAuthStore } from '@/stores/auth'
import { useNotifyStore } from '@/stores/notify'
import BookCoverArt from '@/components/BookCoverArt.vue'

ChartJS.register(Title, Tooltip, Legend, ArcElement, BarElement, CategoryScale, LinearScale)

const auth = useAuthStore()
const notify = useNotifyStore()
const loading = ref(true)
const analytics = ref(null)
const myLoans = ref([])
const myFines = ref([])
const noDues = ref(null)
const newArrivals = ref([])

const overdueCount = computed(() => myLoans.value.filter((l) => l.overdue).length)
const unpaidTotal = computed(() =>
  myFines.value.filter((f) => !f.paid).reduce((acc, f) => acc + Number(f.amount), 0)
)

const categoryChartData = computed(() => {
  const map = analytics.value?.booksByCategory || {}
  return {
    labels: Object.keys(map),
    datasets: [
      {
        data: Object.values(map),
        backgroundColor: ['#0F2342', '#C59B27', '#1D3557', '#2B5B84', '#1E7E5A', '#7B5E3B', '#5C677D', '#9C7A3C'],
        borderWidth: 2,
        borderColor: '#FFFFFF'
      }
    ]
  }
})

const statusChartData = computed(() => {
  const map = analytics.value?.copiesByStatus || {}
  return {
    labels: Object.keys(map),
    datasets: [
      {
        label: 'Physical Copies',
        data: Object.values(map),
        backgroundColor: ['#1E7E5A', '#0F2342', '#C59B27', '#C87D1E', '#B83232'],
        borderRadius: 6
      }
    ]
  }
})

const doughnutOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { position: 'right', labels: { boxWidth: 12, font: { family: 'Plus Jakarta Sans' } } }
  }
}

const barOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { display: false } },
  scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
}

onMounted(async () => {
  loading.value = true
  try {
    if (auth.isStaff) {
      const { data } = await api.get('/reports/analytics')
      analytics.value = data
    } else {
      const [loansRes, finesRes, noDuesRes, arrivalsRes] = await Promise.all([
        api.get('/members/me/loans', { params: { status: 'ACTIVE' } }),
        api.get('/members/me/fines'),
        api.get(`/members/${auth.user.collegeId}/no-dues`),
        api.get('/books/new-arrivals')
      ])
      myLoans.value = loansRes.data
      myFines.value = finesRes.data
      noDues.value = noDuesRes.data
      newArrivals.value = arrivalsRes.data
    }
  } catch (err) {
    notify.error(err)
  } finally {
    loading.value = false
  }
})
</script>
