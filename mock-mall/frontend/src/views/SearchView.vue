<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as catalogApi from '@/api/catalog'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const router = useRouter()

const categories = ref([])
const allTags = ref([])
const products = ref([])
const hotProducts = ref([])
const loading = ref(false)
const hotLoading = ref(false)

const q = ref(route.query.q || '')
const categoryId = ref(route.query.categoryId || '')
const priceRange = ref([0, 800000])
const selectedTags = ref([])
const sortBy = ref(route.query.sortBy || 'sales')
const sortOrder = ref(route.query.sortOrder || 'desc')

const sortOptions = [
  { label: '综合排序', value: 'sales' },
  { label: '价格从低到高', value: 'price_asc' },
  { label: '价格从高到低', value: 'price_desc' },
  { label: '评分最高', value: 'rating' },
  { label: '销量最高', value: 'sales' },
]

async function loadCats() {
  categories.value = await catalogApi.fetchCategories()
}

async function loadTags() {
  allTags.value = await catalogApi.fetchTags()
}

async function loadHotProducts() {
  hotLoading.value = true
  try {
    hotProducts.value = await catalogApi.fetchHotProducts(8)
  } finally {
    hotLoading.value = false
  }
}

function getSortParams() {
  const sortVal = sortBy.value
  if (sortVal === 'price_asc') {
    return { sortBy: 'price', sortOrder: 'asc' }
  } else if (sortVal === 'price_desc') {
    return { sortBy: 'price', sortOrder: 'desc' }
  }
  return { sortBy: sortVal, sortOrder: sortOrder.value }
}

async function search() {
  loading.value = true
  try {
    const sortParams = getSortParams()
    products.value = await catalogApi.searchProducts({
      q: q.value || undefined,
      categoryId: categoryId.value || undefined,
      minPriceCents: priceRange.value[0] || undefined,
      maxPriceCents: priceRange.value[1] || undefined,
      tags: selectedTags.value.length ? selectedTags.value : undefined,
      sortBy: sortParams.sortBy,
      sortOrder: sortParams.sortOrder,
    })
    if (products.value.length === 0) {
      loadHotProducts()
    }
  } finally {
    loading.value = false
  }
}

function apply() {
  const sortParams = getSortParams()
  router.replace({
    name: 'search',
    query: {
      q: q.value || undefined,
      categoryId: categoryId.value || undefined,
      sortBy: sortParams.sortBy,
      sortOrder: sortParams.sortOrder,
    },
  })
  search()
}

function reset() {
  q.value = ''
  categoryId.value = ''
  priceRange.value = [0, 800000]
  selectedTags.value = []
  sortBy.value = 'sales'
  sortOrder.value = 'desc'
  apply()
}

function toggleTag(tag) {
  const idx = selectedTags.value.indexOf(tag)
  if (idx > -1) {
    selectedTags.value.splice(idx, 1)
  } else {
    selectedTags.value.push(tag)
  }
  search()
}

onMounted(async () => {
  await Promise.all([loadCats(), loadTags()])
  q.value = route.query.q || ''
  categoryId.value = route.query.categoryId || ''
  sortBy.value = route.query.sortBy || 'sales'
  sortOrder.value = route.query.sortOrder || 'desc'
  search()
})

watch(
  () => route.query,
  () => {
    q.value = route.query.q || ''
    categoryId.value = route.query.categoryId || ''
    sortBy.value = route.query.sortBy || 'sales'
    sortOrder.value = route.query.sortOrder || 'desc'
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
              <el-input v-model="q" clearable placeholder="例如：降噪、轻薄、折叠" @keyup.enter="apply" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="8">
            <el-form-item label="分类">
              <el-select v-model="categoryId" clearable placeholder="全部分类" style="width: 100%" @change="search">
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
            <el-form-item label="排序">
              <el-select v-model="sortBy" style="width: 100%" @change="search">
                <el-option
                  v-for="opt in sortOptions"
                  :key="opt.value"
                  :label="opt.label"
                  :value="opt.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="价格区间">
          <el-slider v-model="priceRange" range :max="800000" :step="1000" show-stops :show-tooltip="false" @change="search" />
          <span class="mall-muted hint">单位：分（演示）。右侧拉满可覆盖全部价位。</span>
        </el-form-item>
        <el-form-item label="标签筛选" v-if="allTags.length">
          <div class="tags-filter">
            <el-tag
              v-for="tag in allTags"
              :key="tag"
              :type="selectedTags.includes(tag) ? 'primary' : 'info'"
              :effect="selectedTags.includes(tag) ? 'dark' : 'plain'"
              class="tag-item"
              @click="toggleTag(tag)"
            >
              {{ tag }}
            </el-tag>
          </div>
        </el-form-item>
        <el-form-item label=" ">
          <el-button type="primary" native-type="submit">应用筛选</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-skeleton v-if="loading" animated :rows="6" class="sk" />
    <template v-else>
      <div class="mall-section-title">
        <h2>结果（{{ products.length }}）</h2>
      </div>

      <template v-if="products.length">
        <el-row :gutter="16">
          <el-col v-for="p in products" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6" class="col">
            <ProductCard :product="p" />
          </el-col>
        </el-row>
      </template>

      <template v-else>
        <el-empty description="没有匹配的商品，换个条件试试" />
        <div class="hot-recommend" v-if="hotProducts.length">
          <div class="mall-section-title">
            <h2>热门推荐</h2>
          </div>
          <el-skeleton v-if="hotLoading" animated :rows="4" />
          <el-row v-else :gutter="16">
            <el-col v-for="p in hotProducts" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6" class="col">
              <ProductCard :product="p" />
            </el-col>
          </el-row>
        </div>
      </template>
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
.tags-filter {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tag-item {
  cursor: pointer;
  transition: all 0.2s;
}
.tag-item:hover {
  opacity: 0.8;
}
.hot-recommend {
  margin-top: 32px;
}
</style>
