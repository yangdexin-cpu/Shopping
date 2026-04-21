<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as orderApi from '@/api/order'
import { formatYuan } from '@/utils/money'

const router = useRouter()
const orders = ref([])
const loading = ref(true)

onMounted(async () => {
  loading.value = true
  try {
    orders.value = await orderApi.fetchOrders()
  } finally {
    loading.value = false
  }
})

function fmtTime(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  return d.toLocaleString('zh-CN')
}
</script>

<template>
  <div class="page-shell">
    <div class="mall-section-title">
      <h2>我的订单</h2>
      <el-button text @click="router.push('/')">去购物</el-button>
    </div>
    <el-card v-loading="loading" shadow="never" class="card">
      <el-empty v-if="!orders.length" description="暂无订单，先去下单试试吧" />
      <el-table v-else :data="orders" border @row-click="(row) => router.push({ name: 'order-detail', params: { id: row.id } })">
        <el-table-column prop="id" label="订单号" width="160" />
        <el-table-column label="下单时间" width="200">
          <template #default="{ row }">{{ fmtTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="140" />
        <el-table-column label="金额">
          <template #default="{ row }">{{ formatYuan(row.totalCents) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click.stop="router.push({ name: 'order-detail', params: { id: row.id } })">
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.card {
  border-radius: 14px;
}
:deep(.el-table__row) {
  cursor: pointer;
}
</style>
