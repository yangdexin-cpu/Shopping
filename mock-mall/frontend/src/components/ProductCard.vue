<script setup>
import { StarFilled } from '@element-plus/icons-vue'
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
  <el-card class="card" shadow="hover" :body-style="{ padding: '0' }">
    <div class="media" @click="open">
      <img :src="product.image" :alt="product.name" loading="lazy" />
      <el-button
        class="fav"
        circle
        size="small"
        :type="fav.has(product.id) ? 'danger' : 'default'"
        @click.stop="fav.toggle(product.id)"
      >
        <el-icon><StarFilled /></el-icon>
      </el-button>
    </div>
    <div class="body" @click="open">
      <div class="tags">
        <el-tag v-for="t in product.tags.slice(0, 2)" :key="t" size="small" effect="plain">{{ t }}</el-tag>
      </div>
      <div class="name">{{ product.name }}</div>
      <div class="summary mall-muted">{{ product.summary }}</div>
      <div class="row">
        <div class="price">
          <span class="cur">{{ formatYuan(product.priceCents) }}</span>
          <span v-if="product.originalPriceCents" class="orig mall-muted">{{
            formatYuan(product.originalPriceCents)
          }}</span>
        </div>
        <el-button type="primary" size="small" round @click.stop="add">加购</el-button>
      </div>
      <div class="meta mall-muted">
        <span>{{ product.rating }} 分</span>
        <span>月售 {{ product.monthlySales }}</span>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.card {
  border-radius: var(--mall-radius);
  overflow: hidden;
  border: 1px solid #eef1f7;
}
.media {
  position: relative;
  height: 200px;
  background: #f1f5f9;
  cursor: pointer;
}
.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}
.fav {
  position: absolute;
  right: 10px;
  top: 10px;
  opacity: 0.95;
}
.body {
  padding: 12px 14px 14px;
  cursor: pointer;
}
.tags {
  display: flex;
  gap: 6px;
  margin-bottom: 6px;
}
.name {
  font-weight: 700;
  font-size: 15px;
  line-height: 1.35;
  min-height: 40px;
}
.summary {
  font-size: 12px;
  margin: 6px 0 10px;
  min-height: 34px;
}
.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
}
.price {
  display: flex;
  align-items: baseline;
  gap: 8px;
}
.cur {
  font-size: 18px;
  font-weight: 800;
  color: #e11d48;
}
.orig {
  text-decoration: line-through;
  font-size: 12px;
}
.meta {
  display: flex;
  justify-content: space-between;
  margin-top: 8px;
  font-size: 12px;
}
</style>
