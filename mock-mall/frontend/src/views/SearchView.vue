<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as catalogApi from '@/api/catalog'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const router = useRouter()

const categories = ref([])
const products = ref([])
const loading = ref(false)

const q = ref(route.query.q || '')
const categoryId = ref(route.query.categoryId || '')
const priceRange = ref([0, 800000])

async function loadCats() {
  categories.value = await catalogApi.fetchCategories()
}

async function search() {
  loading.value = true
  try {
    products.value = await catalogApi.searchProducts({
      q: q.value || undefined,
      categoryId: categoryId.value || undefined,
      minPriceCents: priceRange.value[0] || undefined,
      maxPriceCents: priceRange.value[1] || undefined,
    })
  } finally {
    loading.value = false
  }
}

function apply() {
  router.replace({
    name: 'search',
    query: {
      q: q.value || undefined,
      categoryId: categoryId.value || undefined,
    },
  })
  search()
}

onMounted(async () => {
  await loadCats()
  q.value = route.query.q || ''
  categoryId.value = route.query.categoryId || ''
  search()
})

watch(
  () => route.query,
  () => {
    q.value = route.query.q || ''
    categoryId.value = route.query.categoryId || ''
    search()
  },
)
</script>

<template>
  <div class="page-shell">
    <h2 class="head">商品筛选</h2>
    <el-card shadow="never" class="panel">
      <el-form label-width="88px" @submit.prevent="apply">
        <el-row :gutter="16">
          <el-col :xs="24" :md="8">
            <el-form-item label="关键词">
              <el-input v-model="q" clearable placeholder="例如：降噪、轻薄、折叠" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="分类">
              <el-select v-model="categoryId" clearable placeholder="全部分类" style="width: 100%">
                <el-option
                  v-for="c in categories"
                  :key="c.id"
                  :label="c.name"
                  :value="c.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label=" ">
              <el-button type="primary" native-type="submit">应用筛选</el-button>
              <el-button @click="(q = ''), (categoryId = ''), (priceRange = [0, 800000]), apply()">
                重置
              </el-button>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="价格区间">
          <el-slider v-model="priceRange" range :max="800000" :step="1000" show-stops :show-tooltip="false" />
          <span class="mall-muted hint">单位：分（演示）。右侧拉满可覆盖全部价位。</span>
        </el-form-item>
      </el-form>
    </el-card>

    <el-skeleton v-if="loading" animated :rows="6" class="sk" />
    <template v-else>
      <div class="mall-section-title">
        <h2>结果（{{ products.length }}）</h2>
      </div>
      <el-empty v-if="!products.length" description="没有匹配的商品，换个条件试试" />
      <el-row v-else :gutter="16">
        <el-col v-for="p in products" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6" class="col">
          <ProductCard :product="p" />
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<style scoped>
.head {
  margin: 0 0 12px;
  font-size: 22px;
}
.panel {
  border-radius: 14px;
  margin-bottom: 16px;
}
.hint {
  margin-left: 12px;
  font-size: 12px;
}
.sk {
  margin-top: 16px;
}
.col {
  margin-bottom: 16px;
}
</style>
