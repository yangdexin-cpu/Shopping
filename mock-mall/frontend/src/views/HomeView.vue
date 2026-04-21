<script setup>
import { ArrowRight, Calendar, OfficeBuilding, Refresh, Ticket } from '@element-plus/icons-vue'
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as catalogApi from '@/api/catalog'
import * as homeApi from '@/api/home'
import BannerCarousel from '@/components/BannerCarousel.vue'
import ProductCard from '@/components/ProductCard.vue'

const router = useRouter()

const iconMap = { Ticket, Calendar, Refresh, OfficeBuilding }

const banners = ref([])
const tiles = ref([])
const categories = ref([])
const featured = ref([])
const loading = ref(true)

onMounted(async () => {
  loading.value = true
  try {
    const [b, t, c, f] = await Promise.all([
      homeApi.fetchBanners(),
      homeApi.fetchTiles(),
      catalogApi.fetchCategories(),
      catalogApi.fetchFeatured(),
    ])
    banners.value = b
    tiles.value = t
    categories.value = c
    featured.value = f
  } finally {
    loading.value = false
  }
})

function goTile(tile) {
  if (tile.to?.startsWith('/')) router.push(tile.to)
  else router.push(tile.to || '/')
}

function goCategory(id) {
  router.push({ name: 'category', params: { id } })
}
</script>

<template>
  <div>
    <section class="page-shell">
      <el-skeleton v-if="loading" animated :rows="10" />
      <template v-else>
        <BannerCarousel :banners="banners" />

        <div class="tiles">
          <el-card
            v-for="tile in tiles"
            :key="tile.id"
            class="tile"
            shadow="hover"
            @click="goTile(tile)"
          >
            <div class="tile-inner">
              <el-icon class="tile-icon" :size="26">
                <component :is="iconMap[tile.icon] || Ticket" />
              </el-icon>
              <div>
                <div class="tile-label">{{ tile.label }}</div>
                <div class="mall-muted tile-hint">{{ tile.hint }}</div>
              </div>
              <el-icon class="chev"><ArrowRight /></el-icon>
            </div>
          </el-card>
        </div>

        <div class="mall-section-title">
          <h2>分类导航</h2>
          <span class="mall-muted">点击色块进入列表</span>
        </div>
        <div class="cats">
          <div
            v-for="c in categories"
            :key="c.id"
            class="cat"
            :style="{ background: c.bannerColor }"
            @click="goCategory(c.id)"
          >
            <span class="cat-ico">{{ c.icon }}</span>
            <div>
              <div class="cat-name">{{ c.name }}</div>
              <div class="cat-sub mall-muted">热卖精选</div>
            </div>
          </div>
        </div>

        <div class="mall-section-title">
          <h2>为你推荐</h2>
          <router-link class="mall-muted" to="/search">更多筛选</router-link>
        </div>
        <el-row :gutter="16">
          <el-col v-for="p in featured" :key="p.id" :xs="24" :sm="12" :md="8" :lg="6" class="col">
            <ProductCard :product="p" />
          </el-col>
        </el-row>

        <el-alert
          class="tip"
          title="本项目为无数据库演示：购物车与订单保存在后端内存中，并以浏览器本地会话 ID 关联。"
          type="info"
          show-icon
          :closable="false"
        />
      </template>
    </section>
  </div>
</template>

<style scoped>
.tiles {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
  margin: 20px 0 8px;
}
.tile {
  border-radius: 14px;
  cursor: pointer;
}
.tile-inner {
  display: flex;
  align-items: center;
  gap: 12px;
}
.tile-icon {
  color: var(--mall-primary);
}
.tile-label {
  font-weight: 700;
}
.tile-hint {
  font-size: 12px;
}
.chev {
  margin-left: auto;
  color: #94a3b8;
}
.cats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}
.cat {
  border-radius: 16px;
  padding: 18px 16px;
  color: #fff;
  display: flex;
  gap: 12px;
  align-items: center;
  cursor: pointer;
  min-height: 72px;
  box-shadow: var(--mall-shadow);
}
.cat-ico {
  font-size: 28px;
}
.cat-name {
  font-weight: 800;
  font-size: 16px;
}
.cat-sub {
  color: rgba(255, 255, 255, 0.85);
  font-size: 12px;
}
.col {
  margin-bottom: 16px;
}
.tip {
  margin-top: 24px;
}
@media (max-width: 900px) {
  .tiles {
    grid-template-columns: 1fr 1fr;
  }
  .cats {
    grid-template-columns: 1fr;
  }
}
</style>
