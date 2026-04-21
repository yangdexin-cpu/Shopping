<script setup>
import { ShoppingCart, StarFilled } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useFavoritesStore } from '@/stores/favorites'
import { formatYuan } from '@/utils/money'
import { ElMessage } from 'element-plus'

const props = defineProps({
  product: { type: Object, required: true },
})

const router = useRouter()
const cart = useCartStore()
const fav = useFavoritesStore()

async function add() {
  try {
    await cart.add(props.product.id, 1)
    ElMessage.success('已加入购物车')
  } catch {
    /* http 已提示 */
  }
}

function open() {
  router.push({ name: 'product', params: { id: props.product.id } })
}
</script>

<template>
  <el-card class="card" shadow="never" :body-style="{ padding: '0' }">
    <div class="media" @click="open">
      <img :src="product.image" :alt="product.name" loading="lazy" />
      <div class="media-overlay">
        <el-button
          type="primary"
          size="small"
          round
          :icon="ShoppingCart"
          @click.stop="add"
        >
          加购
        </el-button>
      </div>
      <el-button
        class="fav"
        circle
        size="small"
        :type="fav.has(product.id) ? 'danger' : 'default'"
        @click.stop="fav.toggle(product.id)"
      >
        <el-icon><StarFilled /></el-icon>
      </el-button>
      <div class="sales-badge" v-if="product.monthlySales > 1000">
        月售 {{ product.monthlySales > 10000 ? (product.monthlySales / 10000).toFixed(1) + '万' : product.monthlySales }}
      </div>
    </div>
    <div class="body" @click="open">
      <div class="tags">
        <el-tag v-for="t in product.tags.slice(0, 2)" :key="t" size="small" effect="plain" type="primary">
          {{ t }}
        </el-tag>
      </div>
      <div class="name">{{ product.name }}</div>
      <div class="summary mall-muted">{{ product.summary }}</div>
      <div class="price-row">
        <div class="price">
          <span class="symbol">¥</span>
          <span class="cur">{{ formatYuan(product.priceCents).replace('¥', '') }}</span>
          <span v-if="product.originalPriceCents" class="orig mall-muted">
            ¥{{ formatYuan(product.originalPriceCents).replace('¥', '') }}
          </span>
        </div>
      </div>
      <div class="meta">
        <span class="rating">
          <span class="stars">★</span>
          <span class="score">{{ product.rating }}</span>
        </span>
        <span class="sales">月销 {{ product.monthlySales }}</span>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.card {
  border-radius: var(--mall-radius);
  overflow: hidden;
  border: 1px solid #eef1f7;
  transition: var(--mall-transition);
  background: #fff;
}

.card:hover {
  border-color: rgba(79, 107, 237, 0.3);
  box-shadow: 0 8px 30px rgba(79, 107, 237, 0.12);
  transform: translateY(-4px);
}

.media {
  position: relative;
  height: 220px;
  background: #f8fafc;
  cursor: pointer;
  overflow: hidden;
}

.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s ease;
}

.card:hover .media img {
  transform: scale(1.05);
}

.media-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.4), transparent 50%);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  padding-bottom: 16px;
  opacity: 0;
  transition: var(--mall-transition);
}

.card:hover .media-overlay {
  opacity: 1;
}

.fav {
  position: absolute;
  right: 12px;
  top: 12px;
  opacity: 0.9;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: var(--mall-transition);
}

.fav:hover {
  transform: scale(1.1);
}

.sales-badge {
  position: absolute;
  left: 12px;
  top: 12px;
  background: linear-gradient(135deg, #f59e0b, #ef4444);
  color: #fff;
  font-size: 11px;
  padding: 4px 10px;
  border-radius: 4px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.3);
}

.body {
  padding: 14px 14px 16px;
  cursor: pointer;
}

.tags {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
}

.name {
  font-weight: 600;
  font-size: 15px;
  line-height: 1.4;
  min-height: 42px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  color: #1f2937;
  transition: color 0.2s;
}

.card:hover .name {
  color: var(--mall-primary);
}

.summary {
  font-size: 12px;
  margin: 6px 0 10px;
  min-height: 34px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  color: #9ca3af;
}

.price-row {
  margin-bottom: 8px;
}

.price {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.symbol {
  font-size: 14px;
  color: #e11d48;
  font-weight: 500;
}

.cur {
  font-size: 20px;
  font-weight: 800;
  color: #e11d48;
  letter-spacing: -0.5px;
}

.orig {
  text-decoration: line-through;
  font-size: 12px;
  margin-left: 4px;
}

.meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: 10px;
  border-top: 1px solid #f3f4f6;
  font-size: 12px;
  color: #9ca3af;
}

.rating {
  display: flex;
  align-items: center;
  gap: 4px;
}

.stars {
  color: #f59e0b;
}

.score {
  font-weight: 500;
  color: #6b7280;
}

.sales {
  color: #9ca3af;
}
</style>
