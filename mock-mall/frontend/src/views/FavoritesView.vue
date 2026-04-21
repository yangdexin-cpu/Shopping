<script setup>
import { onMounted, ref, watch } from 'vue'
import * as catalogApi from '@/api/catalog'
import { useFavoritesStore } from '@/stores/favorites'
import ProductCard from '@/components/ProductCard.vue'

const fav = useFavoritesStore()
const products = ref([])
const loading = ref(false)

async function loadProducts() {
  if (!fav.ids.length) {
    products.value = []
    return
  }
  loading.value = true
  try {
    products.value = await Promise.all(fav.ids.map((id) => catalogApi.fetchProduct(id)))
  } finally {
    loading.value = false
  }
}

onMounted(loadProducts)
watch(
  () => fav.ids,
  () => loadProducts(),
  { deep: true },
)
</script>

<template>
  <div class="page-shell">
    <div class="mall-section-title">
      <h2>我的收藏</h2>
      <span class="mall-muted">收藏仅保存在本机浏览器</span>
    </div>
    <el-skeleton v-if="loading" animated :rows="6" />
    <el-empty v-else-if="!products.length" description="还没有收藏，去首页点点星标吧" />
    <el-row v-else :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6" class="col">
        <ProductCard :product="p" />
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.col {
  margin-bottom: 16px;
}
</style>
