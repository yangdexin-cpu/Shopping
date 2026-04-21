<script setup>
import { useRouter } from 'vue-router'

defineProps({
  banners: { type: Array, default: () => [] },
})

const router = useRouter()

function go(b) {
  if (b.linkCategoryId) {
    router.push({ name: 'category', params: { id: b.linkCategoryId } })
  }
}
</script>

<template>
  <el-carousel height="320px" class="hero" indicator-position="outside" :interval="5200">
    <el-carousel-item v-for="b in banners" :key="b.id">
      <div
        class="slide"
        :class="b.tone === 'light' ? 'slide-light' : 'slide-dark'"
        :style="{ backgroundImage: `url(${b.image})` }"
        @click="go(b)"
      >
        <div class="mask" />
        <div class="text">
          <h3>{{ b.title }}</h3>
          <p>{{ b.subtitle }}</p>
          <el-button type="primary" size="large" round @click.stop="go(b)">进入专区</el-button>
        </div>
      </div>
    </el-carousel-item>
  </el-carousel>
</template>

<style scoped>
.hero {
  border-radius: 18px;
  overflow: hidden;
  box-shadow: var(--mall-shadow);
}
.slide {
  height: 320px;
  background-size: cover;
  background-position: center;
  position: relative;
  cursor: pointer;
}
.mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(15, 23, 42, 0.72), rgba(15, 23, 42, 0.15));
}
.slide-light .mask {
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.92), rgba(255, 255, 255, 0.35));
}
.text {
  position: relative;
  z-index: 1;
  height: 100%;
  max-width: 520px;
  padding: 48px 40px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
}
.slide-dark .text {
  color: #fff;
}
.slide-light .text {
  color: #0f172a;
}
h3 {
  margin: 0;
  font-size: 28px;
  letter-spacing: 0.02em;
}
p {
  margin: 0;
  font-size: 15px;
  opacity: 0.92;
}
</style>
