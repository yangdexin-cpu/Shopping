<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import * as orderApi from '@/api/order'
import { formatYuan } from '@/utils/money'

const route = useRoute()
const router = useRouter()
const order = ref(null)
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    order.value = await orderApi.fetchOrder(route.params.id)
  } catch {
    order.value = null
  } finally {
    loading.value = false
  }
}

onMounted(load)
watch(
  () => route.params.id,
  () => load(),
)

function fmtTime(iso) {
  if (!iso) return ''
  return new Date(iso).toLocaleString('zh-CN')
}
</script>

<template>
  <div class="page-shell">
    <el-page-header @back="router.push({ name: 'orders' })">
      <template #content>
        <span class="title">订单详情</span>
      </template>
    </el-page-header>

    <el-skeleton v-if="loading" animated :rows="8" class="sk" />
    <el-empty v-else-if="!order" description="订单不存在" />
    <template v-else>
      <el-card shadow="never" class="card">
        <el-descriptions title="概要" :column="2" border>
          <el-descriptions-item label="订单号">{{ order.id }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ order.status }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ fmtTime(order.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="实付">{{ formatYuan(order.totalCents) }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card shadow="never" class="card">
        <template #header><b>收货信息</b></template>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="收货人">{{ order.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="手机">{{ order.phone }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ order.address }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <el-card shadow="never" class="card">
        <template #header><b>商品明细</b></template>
        <el-table :data="order.lines" border>
          <el-table-column label="商品" min-width="220">
            <template #default="{ row }">
              <div class="line">
                <img :src="row.image" class="thumb" alt="" />
                <router-link :to="{ name: 'product', params: { id: row.productId } }">{{ row.name }}</router-link>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">{{ formatYuan(row.unitPriceCents) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
        </el-table>
      </el-card>
    </template>
  </div>
</template>

<style scoped>
.title {
  font-weight: 800;
}
.sk {
  margin-top: 16px;
}
.card {
  border-radius: 14px;
  margin-top: 16px;
}
.line {
  display: flex;
  align-items: center;
  gap: 10px;
}
.thumb {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
}
</style>
