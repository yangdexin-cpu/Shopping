<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import * as orderApi from '@/api/order'
import { formatYuan } from '@/utils/money'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cart = useCartStore()

const orders = ref([])
const allStatuses = ref([])
const selectedStatus = ref('')
const loading = ref(false)
const reorderLoading = ref(false)

const statusOptions = computed(() => {
  return [
    { label: '全部', value: '' },
    ...allStatuses.value.map(s => ({ label: s, value: s }))
  ]
})

async function loadOrders() {
  loading.value = true
  try {
    orders.value = await orderApi.fetchOrders(selectedStatus.value || undefined)
  } finally {
    loading.value = false
  }
}

async function loadStatuses() {
  try {
    allStatuses.value = await orderApi.fetchOrderStatuses()
  } catch (e) {
    console.error('加载状态失败', e)
  }
}

onMounted(async () => {
  await loadStatuses()
  await loadOrders()
})

watch(selectedStatus, () => {
  loadOrders()
})

function fmtTime(iso) {
  if (!iso) return ''
  const d = new Date(iso)
  return d.toLocaleString('zh-CN')
}

function getStatusTagType(status) {
  const statusMap = {
    '待付款': 'warning',
    '已付款（演示）': 'primary',
    '待发货': 'info',
    '已发货': 'info',
    '已完成': 'success',
    '已取消': 'danger',
  }
  return statusMap[status] || 'info'
}

async function quickReorder(order) {
  await ElMessageBox.confirm(`确认将「${order.id}」的商品加入购物车？`, '快速复购', { type: 'info' })
  reorderLoading.value = true
  try {
    await orderApi.reorder(order.id)
    await cart.load()
    ElMessage.success('已加入购物车，快去结算吧！')
    router.push({ name: 'cart' })
  } catch (e) {
    ElMessage.error('复购失败，请检查商品是否还有库存')
  } finally {
    reorderLoading.value = false
  }
}
</script>

<template>
  <div class="page-shell">
    <div class="mall-section-title">
      <h2>我的订单</h2>
      <el-button text @click="router.push('/')">去购物</el-button>
    </div>

    <el-card v-loading="loading" shadow="never" class="card">
      <div class="filter-bar">
        <el-select v-model="selectedStatus" placeholder="筛选订单状态" style="width: 180px" clearable>
          <el-option
            v-for="opt in statusOptions"
            :key="opt.value"
            :label="opt.label"
            :value="opt.value"
          />
        </el-select>
        <span class="mall-muted count-tip">共 {{ orders.length }} 个订单</span>
      </div>

      <el-empty v-if="!orders.length" description="暂无订单，先去下单试试吧">
        <el-button type="primary" @click="router.push('/')">去首页</el-button>
      </el-empty>

      <template v-else>
        <div v-for="order in orders" :key="order.id" class="order-card" @click="(e) => !e.defaultPrevented && router.push({ name: 'order-detail', params: { id: order.id } })">
          <div class="order-header">
            <div class="order-left">
              <span class="order-id">{{ order.id }}</span>
              <span class="order-time">{{ fmtTime(order.createdAt) }}</span>
            </div>
            <div class="order-right">
              <el-tag :type="getStatusTagType(order.status)" effect="plain">
                {{ order.status }}
              </el-tag>
            </div>
          </div>

          <div class="order-content">
            <div class="order-products">
              <div v-for="line in order.lines" :key="line.productId" class="order-product">
                <img :src="line.image" :alt="line.name" class="product-thumb" />
                <div class="product-info">
                  <div class="product-name">{{ line.name }}</div>
                  <div class="product-meta">
                    <span class="mall-muted">单价: {{ formatYuan(line.unitPriceCents) }}</span>
                    <span class="mall-muted">× {{ line.quantity }}</span>
                  </div>
                </div>
              </div>
            </div>

            <div class="order-actions">
              <div class="order-summary">
                <span class="mall-muted">共 {{ order.lines.length }} 件商品</span>
                <span class="order-total">订单金额：<b>{{ formatYuan(order.totalCents) }}</b></span>
              </div>
              <div class="action-btns">
                <el-button type="primary" link @click.stop="(e) => { e.preventDefault(); router.push({ name: 'order-detail', params: { id: order.id } }) }">
                  查看详情
                </el-button>
                <el-button
                  type="success"
                  link
                  :loading="reorderLoading"
                  @click.stop="(e) => { e.preventDefault(); quickReorder(order) }"
                >
                  快速复购
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.card {
  border-radius: 14px;
}
.filter-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}
.count-tip {
  font-size: 14px;
}
.order-card {
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.2s;
}
.order-card:hover {
  border-color: #cbd5e1;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #f8fafc;
  border-radius: 12px 12px 0 0;
}
.order-left {
  display: flex;
  align-items: center;
  gap: 16px;
}
.order-id {
  font-weight: 600;
  font-size: 15px;
  color: #1e293b;
}
.order-time {
  font-size: 13px;
  color: #64748b;
}
.order-content {
  padding: 16px 20px;
}
.order-products {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}
.order-product {
  display: flex;
  gap: 12px;
  align-items: center;
  min-width: 200px;
}
.product-thumb {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 8px;
}
.product-info {
  flex: 1;
  min-width: 0;
}
.product-name {
  font-size: 14px;
  font-weight: 500;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}
.product-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
}
.order-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #f1f5f9;
}
.order-summary {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.order-total {
  font-size: 14px;
}
.order-total b {
  font-size: 16px;
  font-weight: 700;
  color: #e11d48;
}
.action-btns {
  display: flex;
  gap: 8px;
}
</style>
