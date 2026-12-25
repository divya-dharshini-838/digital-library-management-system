<template>
  <div class="book-cover-frame" :style="frameStyle">
    <img
      v-if="coverUrl && !imgError"
      :src="coverUrl"
      :alt="title"
      class="book-cover-img"
      @error="imgError = true"
    />
    <div v-else class="book-cover-illustrated" :style="{ background: palette.bg }">
      <div class="book-spine" :style="{ background: palette.spine }"></div>
      <div class="book-cover-inner">
        <div class="book-cover-top">
          <span class="book-cover-cat">{{ categoryLabel }}</span>
          <span class="book-cover-year" v-if="year">{{ year }}</span>
        </div>
        <div class="book-cover-emblem">
          <svg viewBox="0 0 48 48" width="28" height="28" fill="none">
            <rect x="6" y="8" width="36" height="32" rx="2" stroke="#C59B27" stroke-width="1.6" stroke-opacity="0.7" />
            <path d="M24 12V36M14 17H20M14 23H20M28 17H34M28 23H34" stroke="#C59B27" stroke-width="1.6" stroke-linecap="round" />
          </svg>
        </div>
        <div class="book-cover-title font-serif">{{ title }}</div>
        <div class="book-cover-author" v-if="authorLabel">{{ authorLabel }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  title: { type: String, default: 'Untitled Volume' },
  authors: { type: Array, default: () => [] },
  categories: { type: Array, default: () => [] },
  year: { type: [Number, String], default: null },
  coverUrl: { type: String, default: '' },
  height: { type: Number, default: 210 }
})

const imgError = ref(false)

const palettes = [
  { bg: 'linear-gradient(155deg, #0F2342 0%, #193764 100%)', spine: '#09162B' },
  { bg: 'linear-gradient(155deg, #1E3A5F 0%, #2B4C7E 100%)', spine: '#132640' },
  { bg: 'linear-gradient(155deg, #2C223B 0%, #433457 100%)', spine: '#1B1425' },
  { bg: 'linear-gradient(155deg, #1A3B36 0%, #27544D 100%)', spine: '#0F2622' },
  { bg: 'linear-gradient(155deg, #3D251E 0%, #59382E 100%)', spine: '#261612' }
]

const palette = computed(() => {
  const hash = (props.title || '').split('').reduce((acc, ch) => acc + ch.charCodeAt(0), 0)
  return palettes[hash % palettes.length]
})

const categoryLabel = computed(() => props.categories?.[0]?.name || 'Academic')
const authorLabel = computed(() => props.authors?.map((a) => a.name).join(', ') || '')

const frameStyle = computed(() => ({
  height: `${props.height}px`
}))
</script>

<style scoped>
.book-cover-frame {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid rgba(15, 35, 66, 0.12);
  box-shadow: 0 4px 12px rgba(15, 35, 66, 0.08);
}

.book-cover-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.book-cover-illustrated {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  color: #fbf8f3;
}

.book-spine {
  width: 12px;
  height: 100%;
  border-right: 1px solid rgba(197, 155, 39, 0.35);
  flex-shrink: 0;
}

.book-cover-inner {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  padding: 14px 14px 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  border-top: 2px solid rgba(197, 155, 39, 0.55);
}

.book-cover-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 6px;
  font-size: 0.68rem;
  text-transform: uppercase;
  letter-spacing: 0.08em;
  color: #e6d4a2;
}

.book-cover-cat {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.book-cover-year {
  flex-shrink: 0;
}

.book-cover-emblem {
  display: flex;
  justify-content: center;
  margin: 4px 0;
}

.book-cover-title {
  font-size: 0.98rem;
  line-height: 1.25;
  font-weight: 600;
  color: #ffffff;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.book-cover-author {
  font-size: 0.72rem;
  color: rgba(251, 248, 243, 0.78);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  border-top: 1px solid rgba(197, 155, 39, 0.3);
  padding-top: 6px;
}
</style>
