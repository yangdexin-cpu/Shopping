<script setup>
import { ArrowDown } from '@element-plus/icons-vue'
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useFavoritesStore } from '@/stores/favorites'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const cart = useCartStore()
const fav = useFavoritesStore()
const session = useSessionStore()

const keyword = ref('')

const cartBadge = computed(() => cart.lineCount)

function goSearch() {
  const q = keyword.value.trim()
  router.push({ name: 'search', query: q ? { q } : {} })
}

function resetDemo() {
  session.reset()
  cart.load().catch(() => {})
}
</script>

<template>
  <header class="header">
    <div class="header-inner page-shell">
      <router-link class="brand" to="/">
        <span class="brand-mark" />
        <span class="brand-text">心心商城</span>
      </router-link>

      <div class="search">
        <el-input
          v-model="keyword"
          placeholder="搜索商品：手机、耳机、笔记本…"
          clearable
          @keyup.enter="goSearch"
        >
          <template #append>
            <el-button type="primary" @click="goSearch">搜索</el-button>
          </template>
        </el-input>
      </div>

      <nav class="nav">
        <el-button text @click="router.push({ name: 'orders' })">我的订单</el-button>
        <el-badge :value="fav.count" :hidden="fav.count === 0" class="badge-wrap">
          <el-button text @click="router.push({ name: 'favorites' })">收藏</el-button>
        </el-badge>
        <el-badge :value="cartBadge" :hidden="cartBadge === 0" class="badge-wrap">
          <el-button type="primary" plain @click="router.push({ name: 'cart' })">购物车</el-button>
        </el-badge>
        <el-dropdown trigger="click">
          <el-button text>
            账户
            <el-icon class="el-icon--right"><ArrowDown /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push({ name: 'promo' })">领券中心</el-dropdown-item>
              <el-dropdown-item @click="router.push({ name: 'help' })">帮助中心</el-dropdown-item>
              <el-dropdown-item divided @click="resetDemo">重置会话（新购物车）</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </nav>
    </div>
    <div class="subnav">
      <div class="subnav-inner page-shell">
        <router-link class="sub-link" to="/category/cat-phone">手机数码</router-link>
        <router-link class="sub-link" to="/category/cat-pc">电脑办公</router-link>
        <router-link class="sub-link" to="/category/cat-audio">影音娱乐</router-link>
        <router-link class="sub-link" to="/category/cat-home">智能家居</router-link>
        <router-link class="sub-link" to="/category/cat-wear">穿戴出行</router-link>
        <router-link class="sub-link" to="/category/cat-life">生活好物</router-link>
        <router-link class="sub-link highlight" to="/promo">领券中心</router-link>
      </div>
    </div>
  </header>
</template>

<style scoped>
.header {
  position: sticky;
  top: 0;
  z-index: 50;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid #e8ecf4;
}
.header-inner {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 20px;
  padding-top: 12px;
  padding-bottom: 12px;
}
.brand {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  font-weight: 800;
  letter-spacing: 0.02em;
}
.brand-mark {
  width: 12px;
  height: 28px;
  border-radius: 4px;
  background: linear-gradient(180deg, #4f6bed, #9b5de5);
}
.brand-text {
  font-size: 18px;
}
.search {
  max-width: 520px;
  width: 100%;
  margin: 0 auto;
}
.nav {
  display: flex;
  align-items: center;
  gap: 4px;
}
.badge-wrap :deep(.el-badge__content) {
  border: none;
}
.subnav {
  background: #fff;
  border-bottom: 1px solid #eef1f7;
}
.subnav-inner {
  display: flex;
  flex-wrap: wrap;
  gap: 14px 18px;
  padding-top: 8px;
  padding-bottom: 8px;
  font-size: 13px;
}
.sub-link {
  color: #4b5563;
}
.sub-link.router-link-active {
  color: var(--mall-primary);
  font-weight: 600;
}
.sub-link.highlight {
  color: #e11d48;
  font-weight: 600;
}
@media (max-width: 900px) {
  .header-inner {
    grid-template-columns: 1fr;
  }
  .search {
    order: 3;
    max-width: none;
  }
}
</style>
