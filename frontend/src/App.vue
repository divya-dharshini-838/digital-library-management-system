<template>
  <v-app>
    <router-view />
    <v-snackbar
      v-model="notify.show"
      :color="notify.color"
      location="bottom right"
      :timeout="3600"
      rounded="lg"
    >
      <div class="d-flex align-center ga-2">
        <v-icon size="small">
          {{ notify.color === 'error' ? 'mdi-alert-circle' : notify.color === 'info' ? 'mdi-information' : 'mdi-check-circle' }}
        </v-icon>
        <span>{{ notify.message }}</span>
      </div>
      <template #actions>
        <v-btn variant="text" size="small" @click="notify.show = false">Close</v-btn>
      </template>
    </v-snackbar>
  </v-app>
</template>

<script setup>
import { useNotifyStore } from '@/stores/notify'
const notify = useNotifyStore()
</script>
