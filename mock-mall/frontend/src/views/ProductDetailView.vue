<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as catalogApi from '@/api/catalog'
import { useCartStore } from '@/stores/cart'
import { useFavoritesStore } from '@/stores/favorites'
import { formatYuan } from '@/utils/money'
import { ElMessage } from 'element-plus'
import ProductCard from '@/components/ProductCard.vue'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()
const fav = useFavoritesStore()

const product = ref(null)
const loading = ref(true)
const qty = ref(1)
const recommendations = ref([])
const recLoading = ref(false)

const crumbs = computed(() => [
  { label: '首页', to: '/' },
  { label: '分类', to: { name: 'category', params: { id: product.value?.categoryId || 'cat-phone' } } },
  { label: product.value?.name || '商品详情' },
])

async function load() {
  loading.value = true
  try {
    product.value = await catalogApi.fetchProduct(route.params.id)
    qty.value = 1
    loadRecommendations()
  } catch {
    product.value = null
  } finally {
    loading.value = false
  }
}

async function loadRecommendations() {
  if (!product.value) return
  recLoading.value = true
  try {
    recommendations.value = await catalogApi.fetchRecommendations(
      product.value.id,
      product.value.categoryId,
      6
    )
  } catch {
    recommendations.value = []
  } finally {
    recLoading.value = false
  }
}

onMounted(load)
watch(
  () => route.params.id,
  () => load(),
)

async function addCart() {
  if (!product.value) return
  try {
    await cart.add(product.value.id, qty.value)
    ElMessage.success('已加入购物车')
  } catch {
    /* */
  }
}

async function addRecToCart(recProduct) {
  try {
    await cart.add(recProduct.id, 1)
    ElMessage.success(`已将「${recProduct.name}」加入购物车`)
  } catch {
    /* */
  }
}
</script>

<template>
  <div class="page-shell">
    <el-skeleton v-if="loading" animated :rows="12" />
    <el-empty v-else-if="!product" description="商品不存在" />
    <template v-else>
      <el-breadcrumb separator="/" class="bc">
        <el-breadcrumb-item v-for="(c, i) in crumbs" :key="i">
          <router-link v-if="c.to" :to="c.to">{{ c.label }}</router-link>
          <span v-else>{{ c.label }}</span>
        </el-breadcrumb-item>
      </el-breadcrumb>

      <el-row :gutter="24" class="main">
        <el-col :xs="24" :md="10">
          <el-card shadow="never" class="gallery">
            <img :src="product.image" :alt="product.name" />
          </el-card>
        </el-col>
        <el-col :xs="24" :md="14">
          <div class="tags">
            <el-tag v-for="t in product.tags" :key="t" effect="dark" type="primary">{{ t }}</el-tag>
          </div>
          <h1 class="name">{{ product.name }}</h1>
          <p class="summary">{{ product.summary }}</p>
          <div class="price-row">
            <span class="price">{{ formatYuan(product.priceCents) }}</span>
            <span v-if="product.originalPriceCents" class="orig mall-muted">{{
              formatYuan(product.originalPriceCents)
            }}</span>
          </div>
          <el-descriptions :column="2" border class="desc">
            <el-descriptions-item label="评分">{{ product.rating }} / 5</el-descriptions-item>
            <el-descriptions-item label="评价数">{{ product.reviewCount }}</el-descriptions-item>
            <el-descriptions-item label="月销量">{{ product.monthlySales }}</el-descriptions-item>
            <el-descriptions-item label="库存">{{ product.stock }}</el-descriptions-item>
          </el-descriptions>

          <div class="actions">
            <span class="lab">数量</span>
            <el-input-number v-model="qty" :min="1" :max="product.stock" />
            <el-button type="danger" size="large" @click="fav.toggle(product.id)">
              {{ fav.has(product.id) ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="primary" size="large" @click="addCart">加入购物车</el-button>
            <el-button size="large" @click="router.push({ name: 'cart' })">去购物车</el-button>
          </div>
        </el-col>
      </el-row>

      <el-card shadow="never" class="detail-card">
        <el-tabs>
          <el-tab-pane label="商品详情">
            <div class="html" v-html="product.detailHtml" />
          </el-tab-pane>
          <el-tab-pane label="规格参数（演示）">
            <el-table :data="[{ k: '品牌', v: '星云演示' }, { k: '产地', v: '虚拟工厂' }]" border>
              <el-table-column prop="k" label="项目" width="180" />
              <el-table-column prop="v" label="内容" />
            </el-table>
          </el-tab-pane>
          <el-tab-pane label="售后（演示）">
            <p>7 天无理由退货（仅文案）；本环境不提供真实售后。</p>
          </el-tab-pane>
        </el-tabs>
      </el-card>

      <div class="recommend-section" v-if="recommendations.length || recLoading">
        <div class="mall-section-title">
          <h2>🎁 凑单/搭配推荐</h2>
          <span class="mall-muted">更多精选好物，一起买更划算</span>
        </div>
        <el-skeleton v-if="recLoading" animated :rows="3" />
        <el-row v-else :gutter="16">
          <el-col v-for="p in recommendations" :key="p.id" :xs="24" :sm="12" :md="8" :lg="4" class="rec-col">
            <el-card shadow="hover" class="rec-card">
              <router-link :to="{ name: 'product', params: { id: p.id } }">
                <img :src="p.image" :alt="p.name" class="rec-img" />
              </router-link>
              <div class="rec-info">
                <router-link :to="{ name: 'product', params: { id: p.id } }" class="rec-name">
                  {{ p.name }}
                </router-link>
                <div class="rec-price-row">
                  <span class="rec-price">{{ formatYuan(p.priceCents) }}</span>
                  <el-button type="primary" size="small" @click="addRecToCart(p)">加购</el-button>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </template>
  </div>
</template>

<style scoped>
.bc {
  margin-bottom: 16px;
}
.gallery img {
  width: 100%;
  border-radius: 12px;
  display: block;
  max-height: 420px;
  object-fit: cover;
}
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}
.name {
  margin: 0 0 8px;
  font-size: 26px;
  line-height: 1.25;
}
.summary {
  color: #6b7280;
  margin: 0 0 16px;
}
.price-row {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 16px;
}
.price {
  font-size: 30px;
  font-weight: 900;
  color: #e11d48;
}
.orig {
  text-decoration: line-through;
}
.desc {
  margin-bottom: 20px;
}
.actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}
.lab {
  font-size: 14px;
  color: #6b7280;
}
.detail-card {
  margin-top: 20px;
  border-radius: 14px;
}
.html :deep(p) {
  line-height: 1.7;
}
.html :deep(ul) {
  padding-left: 20px;
}
.recommend-section {
  margin-top: 32px;
}
.rec-col {
  margin-bottom: 16px;
}
.rec-card {
  border-radius: 12px;
  transition: all 0.2s;
}
.rec-card:hover {
  transform: translateY(-2px);
}
.rec-img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 12px;
}
.rec-info {
  padding: 0 4px;
}
.rec-name {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: #1f2937;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.rec-name:hover {
  color: #4f6bed;
}
.rec-price-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.rec-price {
  font-size: 16px;
  font-weight: 700;
  color: #e11d48;
}
</style>
