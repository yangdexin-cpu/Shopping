<script setup>
import { onMounted } from 'vue'
import { useCartStore } from '@/stores/cart'
import AppHeader from '@/components/AppHeader.vue'
import AppFooter from '@/components/AppFooter.vue'

const cart = useCartStore()

onMounted(() => {
  cart.load().catch(() => {})
})
</script>

<template>
  <div class="layout">
    <AppHeader />
    <main class="layout-main">
      <router-view />
    </main>
    <AppFooter />
  </div>
</template>

<style scoped>
.layout {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}
.layout-main {
  flex: 1;
}
</style>
