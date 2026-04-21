<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as catalogApi from '@/api/catalog'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const router = useRouter()

const categories = ref([])
const products = ref([])
const loading = ref(true)

const current = computed(() => categories.value.find((c) => c.id === route.params.id))

async function load() {
  loading.value = true
  try {
    if (!categories.value.length) {
      categories.value = await catalogApi.fetchCategories()
    }
    products.value = await catalogApi.fetchProductsByCategory(route.params.id)
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(
  () => route.params.id,
  () => load(),
)
</script>

<template>
  <div class="page-shell">
    <el-page-header @back="router.push('/')">
      <template #content>
        <span class="title">{{ current?.name || '分类' }}</span>
      </template>
      <template #extra>
        <el-button @click="router.push({ name: 'search', query: { categoryId: route.params.id } })">
          高阶筛选
        </el-button>
      </template>
    </el-page-header>

    <el-skeleton v-if="loading" animated :rows="8" class="sk" />
    <template v-else>
      <el-empty v-if="!products.length" description="该分类暂无商品" />
      <el-row v-else :gutter="16">
        <el-col v-for="p in products" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6" class="col">
          <ProductCard :product="p" />
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<style scoped>
.title {
  font-weight: 800;
  font-size: 18px;
}
.sk {
  margin-top: 20px;
}
.col {
  margin-bottom: 16px;
}
</style>
