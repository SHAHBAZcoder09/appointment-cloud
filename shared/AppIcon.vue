<template>
  <svg
    class="app-icon"
    :width="size"
    :height="size"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.7"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <template v-if="name === 'heart'">
      <path d="M20.8 5.8a5.2 5.2 0 0 0-7.4 0L12 7.2l-1.4-1.4a5.2 5.2 0 0 0-7.4 7.4L12 22l8.8-8.8a5.2 5.2 0 0 0 0-7.4Z" />
    </template>
    <template v-else-if="name === 'spark'">
      <path d="M12 2.5 13.6 9l6.4 1.6-6.4 1.6L12 18.5l-1.6-6.3L4 10.6 10.4 9 12 2.5Z" />
      <path d="M19 3v3M17.5 4.5h3" />
    </template>
    <template v-else-if="name === 'baby'">
      <circle cx="12" cy="8" r="4" />
      <path d="M5 21v-2a5 5 0 0 1 5-5h4a5 5 0 0 1 5 5v2" />
      <path d="M9 7.5h.01M15 7.5h.01M10 10.2c1.2.8 2.8.8 4 0" />
    </template>
    <template v-else-if="name === 'brain'">
      <path d="M9.5 4.5a3 3 0 0 0-3 3 3.3 3.3 0 0 0-1.7 5.9A3.2 3.2 0 0 0 7 19a3 3 0 0 0 5 1.5V5.9a3 3 0 0 0-2.5-1.4Z" />
      <path d="M14.5 4.5a3 3 0 0 1 3 3 3.3 3.3 0 0 1 1.7 5.9A3.2 3.2 0 0 1 17 19a3 3 0 0 1-5 1.5" />
      <path d="M9.5 9.5h1.5M13 9.5h1.5M9.5 13.5H11M13 13.5h1.5" />
    </template>
    <template v-else-if="name === 'bone'">
      <path d="M7 17 17 7" />
      <path d="M5.5 18.5a2.5 2.5 0 1 0 3.5-3.5 2.5 2.5 0 1 0-3.5 3.5Z" />
      <path d="M15 8.5a2.5 2.5 0 1 0 3.5-3.5A2.5 2.5 0 1 0 15 8.5Z" />
    </template>
    <template v-else-if="name === 'eye'">
      <path d="M2.5 12S6 5.5 12 5.5 21.5 12 21.5 12 18 18.5 12 18.5 2.5 12 2.5 12Z" />
      <circle cx="12" cy="12" r="3" />
    </template>
    <template v-else-if="name === 'stethoscope'">
      <path d="M5 3v5a4 4 0 0 0 8 0V3" />
      <path d="M3 3h4M11 3h4" />
      <path d="M9 12v3a5 5 0 0 0 10 0v-2" />
      <circle cx="19" cy="10" r="2" />
    </template>
    <template v-else-if="name === 'pill'">
      <path d="M10.5 4.5 4.5 10.5a4.2 4.2 0 0 0 6 6l6-6a4.2 4.2 0 0 0-6-6Z" />
      <path d="m8 8 8 8" />
    </template>
    <template v-else-if="name === 'shield'">
      <path d="M12 3 4.5 6v5.5c0 4.5 3.2 7.5 7.5 9.5 4.3-2 7.5-5 7.5-9.5V6L12 3Z" />
      <path d="m8.8 11.8 2.2 2.2 4.2-4.4" />
    </template>
    <template v-else-if="name === 'lock'">
      <rect x="5" y="10" width="14" height="10" rx="2.5" />
      <path d="M8 10V7a4 4 0 0 1 8 0v3M12 14v3" />
    </template>
    <template v-else-if="name === 'file'">
      <path d="M6 3h8l4 4v14H6V3Z" />
      <path d="M14 3v5h5M9 13h6M9 17h6" />
    </template>
    <template v-else-if="name === 'calendar'">
      <rect x="3.5" y="5" width="17" height="16" rx="2.5" />
      <path d="M7.5 3v4M16.5 3v4M3.5 10h17M8 14h.01M12 14h.01M16 14h.01M8 17.5h.01M12 17.5h.01" />
    </template>
    <template v-else-if="name === 'users'">
      <circle cx="9" cy="8" r="3.2" />
      <path d="M3 20v-1.8A4.2 4.2 0 0 1 7.2 14h3.6A4.2 4.2 0 0 1 15 18.2V20" />
      <path d="M16 5.2a3.2 3.2 0 0 1 0 6.1M17 14h.5a3.5 3.5 0 0 1 3.5 3.5V20" />
    </template>
    <template v-else-if="name === 'activity'">
      <path d="M2.5 12h4l2.2-6 4.2 12 2.4-6h6.2" />
    </template>
    <template v-else-if="name === 'clock'">
      <circle cx="12" cy="12" r="9" />
      <path d="M12 7v5l3.2 2" />
    </template>
    <template v-else-if="name === 'phone'">
      <path d="M6.5 3.5 9 8 7 9.8a14 14 0 0 0 7.2 7.2L16 15l4.5 2.5v2A2.5 2.5 0 0 1 18 22 16 16 0 0 1 2 6a2.5 2.5 0 0 1 2.5-2.5h2Z" />
    </template>
    <template v-else-if="name === 'map'">
      <path d="M12 21s7-6.2 7-11a7 7 0 1 0-14 0c0 4.8 7 11 7 11Z" />
      <circle cx="12" cy="10" r="2.5" />
    </template>
    <template v-else-if="name === 'mail'">
      <rect x="3" y="5" width="18" height="14" rx="2.5" />
      <path d="m4 7 8 6 8-6" />
    </template>
    <template v-else-if="name === 'star'">
      <path d="m12 3 2.8 5.7 6.2.9-4.5 4.4 1.1 6.2L12 17.3l-5.6 2.9 1.1-6.2L3 9.6l6.2-.9L12 3Z" />
    </template>
    <template v-else-if="name === 'check'">
      <path d="m4.5 12.5 5 5 10-11" />
    </template>
    <template v-else-if="name === 'arrow'">
      <path d="M4 12h15M13 6l6 6-6 6" />
    </template>
    <template v-else-if="name === 'drop'">
      <path d="M12 2.5S5.5 9.4 5.5 14a6.5 6.5 0 0 0 13 0c0-4.6-6.5-11.5-6.5-11.5Z" />
      <path d="M9.2 14.2a2.8 2.8 0 0 0 2.8 2.8" />
    </template>
    <template v-else-if="name === 'sun'">
      <circle cx="12" cy="12" r="4" />
      <path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
    </template>
    <template v-else-if="name === 'moon'">
      <path d="M20.5 14.5A8.5 8.5 0 0 1 9.5 3.5a8.5 8.5 0 1 0 11 11Z" />
    </template>
    <template v-else-if="name === 'coffee'">
      <path d="M4 8h13v5a5 5 0 0 1-5 5H9a5 5 0 0 1-5-5V8Z" />
      <path d="M17 9h2a3 3 0 0 1 0 6h-2M6 3v2M10 3v2M14 3v2" />
    </template>
    <template v-else-if="name === 'search'">
      <circle cx="10.5" cy="10.5" r="6.5" />
      <path d="m15.5 15.5 5 5" />
    </template>
    <template v-else-if="name === 'alert'">
      <path d="M12 3 2.8 20h18.4L12 3Z" />
      <path d="M12 9v5M12 17.2h.01" />
    </template>
    <template v-else-if="name === 'book'">
      <path d="M4 4.5A2.5 2.5 0 0 1 6.5 2H20v17H6.5A2.5 2.5 0 0 0 4 21.5V4.5Z" />
      <path d="M4 19a2.5 2.5 0 0 1 2.5-2.5H20" />
    </template>
    <template v-else-if="name === 'chart'">
      <path d="M4 20V10M10 20V4M16 20v-7M22 20V7" />
      <path d="M2 20h20" />
    </template>
    <template v-else>
      <circle cx="12" cy="12" r="9" />
      <path d="M12 8v4M12 16h.01" />
    </template>
  </svg>
</template>

<script setup>
defineProps({
  name: { type: String, default: 'spark' },
  size: { type: [Number, String], default: 24 }
})
</script>

<style scoped>
.app-icon {
  display: inline-block;
  flex: none;
  vertical-align: -0.15em;
}
</style>
