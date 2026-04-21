<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <footer class="footer">
    <div class="page-shell footer-grid">
      <div>
        <div class="footer-title">购物指南</div>
        <ul>
          <li><a href="#" @click.prevent="router.push({ name: 'help' })">下单流程</a></li>
          <li><a href="#" @click.prevent="router.push({ name: 'help' })">配送说明</a></li>
          <li><a href="#" @click.prevent="router.push({ name: 'help' })">支付方式</a></li>
        </ul>
      </div>
      <div>
        <div class="footer-title">售后服务</div>
        <ul>
          <li><a href="#" @click.prevent="router.push({ name: 'help' })">退换货政策</a></li>
          <li><a href="#" @click.prevent="router.push({ name: 'help' })">价格保护</a></li>
          <li><a href="#" @click.prevent="router.push({ name: 'help' })">发票说明</a></li>
        </ul>
      </div>
      <div>
        <div class="footer-title">关于演示</div>
        <ul>
          <li>无真实支付与发货</li>
          <li>数据仅存内存，重启后端会清空</li>
          <li>图片素材来自 Unsplash</li>
        </ul>
      </div>
      <div class="cta">
        <div class="footer-title">需要帮助？</div>
        <p class="mall-muted">这是学习/演示项目，可自由改造接口与页面。</p>
        <el-button type="primary" @click="router.push({ name: 'promo' })">查看优惠券</el-button>
      </div>
    </div>
    <div class="copy">© {{ new Date().getFullYear() }} 心心商城 · Vue 3 + Spring Boot</div>
  </footer>
</template>

<style scoped>
.footer {
  margin-top: 32px;
  background: #0f172a;
  color: #e5e7eb;
  padding: 32px 0 20px;
}
.footer-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 24px;
}
.footer-title {
  font-weight: 700;
  margin-bottom: 12px;
  color: #fff;
}
ul {
  list-style: none;
  padding: 0;
  margin: 0;
  font-size: 13px;
  line-height: 1.9;
  color: #cbd5e1;
}
a {
  color: #cbd5e1;
}
a:hover {
  color: #fff;
}
.cta .mall-muted {
  color: #94a3b8;
}
.copy {
  text-align: center;
  font-size: 12px;
  color: #64748b;
  margin-top: 28px;
}
@media (max-width: 768px) {
  .footer-grid {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
