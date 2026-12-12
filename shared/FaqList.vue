<template>
  <div class="faq-list">
    <details v-for="item in items" :key="item.q" class="faq-item">
      <summary>{{ item.q }}<span class="faq-mark">+</span></summary>
      <p>{{ item.a }}</p>
    </details>
  </div>
</template>

<script setup>
defineProps({
  items: { type: Array, default: () => [] }
})
</script>

<style scoped>
.faq-list { display: grid; gap: 7px; }
.faq-item {
  border-radius: 12px;
  background: rgba(10, 9, 8, 0.32);
  border: 1px solid rgba(255, 255, 255, 0.14);
  overflow: hidden;
}
.faq-item summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 11px 13px;
  cursor: pointer;
  list-style: none;
  color: rgba(255, 255, 255, 0.86);
  font-size: 11.5px;
  font-weight: 600;
}
.faq-item summary::-webkit-details-marker { display: none; }
.faq-mark { color: #ff8a3d; font-size: 17px; line-height: 1; transition: transform 0.18s ease; }
.faq-item[open] .faq-mark { transform: rotate(45deg); }
.faq-item p { margin: 0; padding: 0 13px 12px; color: rgba(255, 255, 255, 0.62); font-size: 11px; line-height: 1.6; }
</style>
