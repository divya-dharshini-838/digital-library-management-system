<template>
  <svg :width="size" :height="size" viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg">
    <rect x="3" y="3" width="42" height="42" rx="10" fill="#0F2342" />
    <rect x="5" y="5" width="38" height="38" rx="8" stroke="#C59B27" stroke-opacity="0.65" stroke-width="1.2" />
    <path
      d="M14 15.5C14 14.67 14.67 14 15.5 14H22.5C23.33 14 24 14.67 24 15.5V33.5C24 32.67 23.33 32 22.5 32H15.5C14.67 32 14 32.67 14 33.5V15.5Z"
      stroke="#FBF8F3"
      stroke-width="1.8"
      stroke-linejoin="round"
    />
    <path
      d="M34 15.5C34 14.67 33.33 14 32.5 14H25.5C24.67 14 24 14.67 24 15.5V33.5C24 32.67 24.67 32 25.5 32H32.5C33.33 32 34 32.67 34 33.5V15.5Z"
      stroke="#C59B27"
      stroke-width="1.8"
      stroke-linejoin="round"
    />
    <path d="M17.5 19H20.5M17.5 23H20.5M27.5 19H30.5M27.5 23H30.5" stroke="#FBF8F3" stroke-width="1.4" stroke-linecap="round" />
  </svg>
</template>

<script setup>
defineProps({
  size: { type: Number, default: 36 }
})
</script>
