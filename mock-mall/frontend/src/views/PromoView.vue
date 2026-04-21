<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="page-shell">
    <h2 class="head">领券中心</h2>
    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <el-card class="coupon" shadow="hover">
          <div class="left">
            <div class="amt">¥88</div>
            <div class="mall-muted">满 ¥200 可用</div>
          </div>
          <div class="right">
            <h3>全场通用券 · MALL-88</h3>
            <p class="mall-muted">结算页或购物车试算中输入券码即可抵扣（演示金额）。</p>
            <div class="row">
              <el-tag type="success" effect="dark">券码：MALL-88</el-tag>
              <el-button type="primary" @click="router.push({ name: 'cart' })">去使用</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="12">
        <el-card shadow="never" class="tips">
          <template #header><b>使用说明</b></template>
          <ol>
            <li>本券仅在本演示站点有效，不与其它虚构活动叠加。</li>
            <li>若订单金额未满 ¥200，则券不会生效（后端校验）。</li>
            <li>重启 Spring Boot 后订单与购物车会丢失。</li>
          </ol>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.head {
  margin: 0 0 16px;
  font-size: 22px;
}
.coupon {
  display: flex;
  border-radius: 16px;
  overflow: hidden;
  border: none;
  background: linear-gradient(135deg, #4f6bed, #9b5de5);
  color: #fff;
}
.coupon :deep(.el-card__body) {
  display: flex;
  width: 100%;
  padding: 0;
}
.left {
  width: 140px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.12);
  padding: 20px;
}
.amt {
  font-size: 36px;
  font-weight: 900;
}
.right {
  flex: 1;
  padding: 20px 22px;
  color: #fff;
}
.right h3 {
  margin: 0 0 8px;
}
.right p {
  margin: 0 0 14px;
  opacity: 0.92;
}
.row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.tips {
  border-radius: 14px;
  height: 100%;
}
ol {
  margin: 0;
  padding-left: 18px;
  line-height: 1.9;
  color: #4b5563;
}
</style>
