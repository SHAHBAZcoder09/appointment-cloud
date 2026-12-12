<template>
  <nav class="public-nav-links" aria-label="Public sections">
    <a v-for="link in links" :key="link.href" :href="link.href">{{ link.label }}</a>
    <a v-if="showSignIn" href="#signin" class="public-signin">Sign in</a>
  </nav>
</template>

<script setup>
import { publicNavLinks } from './clinicContent.js'

defineProps({
  showSignIn: { type: Boolean, default: true }
})
const links = publicNavLinks
</script>

<style scoped>
.public-nav-links {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 2px;
}
.public-nav-links a {
  padding: 7px 10px;
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.74);
  font-size: 12.5px;
  font-weight: 500;
  text-decoration: none;
  transition: background 0.18s ease, color 0.18s ease, transform 0.14s ease;
}
.public-nav-links a:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  transform: translateY(-1px);
}
.public-nav-links a:focus-visible {
  outline: 2px solid #fff;
  outline-offset: 2px;
}
.public-nav-links .public-signin {
  margin-left: 4px;
  background: #ff6a12;
  color: #fff;
  font-weight: 600;
}
.public-nav-links .public-signin:hover {
  background: #e05600;
}
@media (max-width: 1100px) {
  .public-nav-links a { padding: 7px 7px; font-size: 12px; }
}
@media (max-width: 720px) {
  .public-nav-links { width: 100%; justify-content: center; order: 3; }
}
</style>
