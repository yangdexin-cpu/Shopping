<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { formatYuan } from '@/utils/money'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()
const cart = useCartStore()

const coupon = ref('')
const selectedIds = ref(new Set())

const FREE_SHIPPING_THRESHOLD = 9900
const SHIPPING_FEE = 1000

const isAllSelected = computed(() => {
  const lines = cart.view?.lines
  if (!lines?.length) return false
  return lines.every((l) => selectedIds.value.has(l.productId))
})

const selectedLines = computed(() => {
  const lines = cart.view?.lines || []
  return lines.filter((l) => selectedIds.value.has(l.productId))
})

const hasSelection = computed(() => selectedIds.value.size > 0)

const selectedSubtotal = computed(() => {
  return selectedLines.value.reduce((sum, l) => sum + l.lineTotalCents, 0)
})

function couponDiscount(subtotalCents, couponCode) {
  if (!couponCode || !couponCode.trim()) {
    return 0
  }
  const trimmed = couponCode.trim().toUpperCase()
  if (trimmed === 'MALL-88' && subtotalCents >= 20000) {
    return Math.min(8800, subtotalCents)
  }
  return 0
}

const selectedDiscount = computed(() => {
  return couponDiscount(selectedSubtotal.value, coupon.value)
})

const selectedActualSubtotal = computed(() => {
  return Math.max(0, selectedSubtotal.value - selectedDiscount.value)
})

const selectedIsFreeShipping = computed(() => {
  return selectedActualSubtotal.value >= FREE_SHIPPING_THRESHOLD
})

const selectedShipping = computed(() => {
  return selectedIsFreeShipping.value ? 0 : SHIPPING_FEE
})

const selectedAmountToFreeShipping = computed(() => {
  if (selectedIsFreeShipping.value) return 0
  return FREE_SHIPPING_THRESHOLD - selectedActualSubtotal.value
})

const selectedPayable = computed(() => {
  return selectedActualSubtotal.value + selectedShipping.value
})

const freeShippingThreshold = computed(() => FREE_SHIPPING_THRESHOLD)
const amountToFreeShipping = computed(() => selectedAmountToFreeShipping.value)
const isFreeShipping = computed(() => selectedIsFreeShipping.value)

async function refresh() {
  await cart.load(coupon.value || undefined)
}

onMounted(refresh)

watch(coupon, () => {
  refresh().catch(() => {})
})

async function changeQty(row, val) {
  if (val == null || Number.isNaN(val)) return
  await cart.setQty(row.productId, val)
}

async function remove(row) {
  await ElMessageBox.confirm(`从购物车移除「${row.name}」？`, '确认', { type: 'warning' })
  await cart.removeLine(row.productId)
  selectedIds.value.delete(row.productId)
}

function toggleSelect(productId) {
  if (selectedIds.value.has(productId)) {
    selectedIds.value.delete(productId)
  } else {
    selectedIds.value.add(productId)
  }
}

function toggleSelectAll() {
  const lines = cart.view?.lines || []
  if (isAllSelected.value) {
    selectedIds.value.clear()
  } else {
    selectedIds.value = new Set(lines.map((l) => l.productId))
  }
}

async function removeSelected() {
  if (selectedIds.value.size === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  await ElMessageBox.confirm(`删除选中的 ${selectedIds.value.size} 件商品？`, '确认', { type: 'warning' })
  await cart.removeLinesBatch(Array.from(selectedIds.value))
  selectedIds.value.clear()
}

async function clearAll() {
  if (!cart.view?.lines?.length) return
  await ElMessageBox.confirm('确定清空购物车？', '确认', { type: 'warning' })
  await cart.clear()
  selectedIds.value.clear()
}

function addCoupon(code) {
  coupon.value = code
}

function goCheckout() {
  const query = {}
  if (coupon.value) {
    query.coupon = coupon.value
  }
  if (selectedIds.value.size > 0) {
    query.productIds = Array.from(selectedIds.value).join(',')
  }
  router.push({ name: 'checkout', query })
}
</script>

<template>
  <div class="page-shell">
    <div class="mall-section-title">
      <h2>购物车</h2>
      <router-link class="mall-muted" to="/">继续逛逛</router-link>
    </div>

    <el-card v-loading="cart.loading" shadow="never" class="card">
      <el-empty v-if="!cart.view?.lines?.length" description="购物车还是空的">
        <el-button type="primary" @click="router.push('/')">去首页</el-button>
      </el-empty>

      <template v-else>
        <div class="table-header">
          <el-checkbox v-model="isAllSelected" @change="toggleSelectAll" class="select-all">全选</el-checkbox>
          <span class="header-item">商品</span>
          <span class="header-item">单价</span>
          <span class="header-item">数量</span>
          <span class="header-item">小计</span>
          <span class="header-item">操作</span>
        </div>

        <div class="cart-list">
          <div v-for="l in cart.view.lines" :key="l.productId" class="cart-item" :class="{ selected: selectedIds.has(l.productId) }">
            <el-checkbox
              :model-value="selectedIds.has(l.productId)"
              @change="() => toggleSelect(l.productId)"
              class="item-checkbox"
            />
            <div class="item-product">
              <img :src="l.image" alt="" class="thumb" />
              <router-link class="pn" :to="{ name: 'product', params: { id: l.productId } }">
                {{ l.name }}
              </router-link>
            </div>
            <div class="item-price">
              <span class="price">{{ formatYuan(l.unitPriceCents) }}</span>
            </div>
            <div class="item-qty">
              <el-input-number
                :model-value="l.quantity"
                :min="0"
                :max="l.stock"
                size="small"
                @change="(v) => changeQty(l, v)"
              />
            </div>
            <div class="item-subtotal">
              <span class="subtotal">{{ formatYuan(l.lineTotalCents) }}</span>
            </div>
            <div class="item-actions">
              <el-button type="danger" link @click="remove(l)">删除</el-button>
            </div>
          </div>
        </div>

        <div class="shipping-hint" v-if="hasSelection && !selectedIsFreeShipping && selectedAmountToFreeShipping > 0">
          <el-alert
            type="warning"
            :closable="false"
            show-icon
          >
            <template #title>
              再买 <b class="highlight">{{ formatYuan(selectedAmountToFreeShipping) }}</b> 即可免运费（满 {{ formatYuan(freeShippingThreshold) }} 免运费）
            </template>
          </el-alert>
        </div>

        <div class="free-shipping-hint" v-else-if="hasSelection && selectedIsFreeShipping">
          <el-alert
            type="success"
            :closable="false"
            show-icon
          >
            <template #title>
              🎉 已满足免运费条件！
            </template>
          </el-alert>
        </div>

        <div class="sum">
          <div class="left-actions">
            <el-button type="danger" :disabled="selectedIds.size === 0" @click="removeSelected">
              删除选中 ({{ selectedIds.size }})
            </el-button>
            <el-button :disabled="!cart.view?.lines?.length" @click="clearAll">清空购物车</el-button>
          </div>

          <div class="coupon-section">
            <span class="mall-muted label">优惠券</span>
            <div class="coupon-input-row">
              <el-input v-model="coupon" placeholder="试试输入 MALL-88" clearable style="max-width: 220px" />
              <el-tag
                v-if="!coupon"
                type="primary"
                effect="plain"
                class="quick-coupon"
                @click="addCoupon('MALL-88')"
              >
                满200减88
              </el-tag>
            </div>
          </div>

          <div class="nums" v-if="hasSelection">
            <div class="price-row">
              <span class="label">商品件数：</span>
              <span class="value">{{ selectedLines.length }} 件</span>
            </div>
            <div class="price-row">
              <span class="label">商品总价：</span>
              <span class="value">{{ formatYuan(selectedSubtotal) }}</span>
            </div>
            <div class="price-row" v-if="selectedDiscount > 0">
              <span class="label">优惠券：</span>
              <span class="value discount">-{{ formatYuan(selectedDiscount) }}</span>
            </div>
            <div class="price-row">
              <span class="label">运费：</span>
              <span class="value" :class="{ free: selectedIsFreeShipping }">
                {{ selectedIsFreeShipping ? '免运费' : formatYuan(selectedShipping) }}
              </span>
            </div>
            <el-divider class="divider" />
            <div class="price-row total">
              <span class="label">应付：</span>
              <span class="value">{{ formatYuan(selectedPayable) }}</span>
            </div>
          </div>

          <div class="nums" v-else>
            <div class="price-row">
              <span class="label">商品件数：</span>
              <span class="value">{{ cart.view.lines?.length || 0 }} 件</span>
            </div>
            <div class="price-row">
              <span class="label">商品总价：</span>
              <span class="value">{{ formatYuan(cart.view.subtotalCents || 0) }}</span>
            </div>
            <div class="price-row" v-if="cart.view.discountCents > 0">
              <span class="label">优惠券：</span>
              <span class="value discount">-{{ formatYuan(cart.view.discountCents) }}</span>
            </div>
            <div class="price-row">
              <span class="label">运费：</span>
              <span class="value">
                请先选择商品
              </span>
            </div>
          </div>
        </div>

        <div class="foot">
          <div class="foot-left">
            <el-checkbox v-model="isAllSelected" @change="toggleSelectAll" class="select-all-foot">全选</el-checkbox>
            <span class="mall-muted">已选 {{ selectedIds.size }} 件</span>
          </div>
          <el-button
            type="primary"
            size="large"
            :disabled="!hasSelection"
            @click="goCheckout"
          >
            去结算 ({{ selectedIds.size }})
          </el-button>
        </div>
      </template>
    </el-card>
  </div>
</template>

<style scoped>
.card {
  border-radius: 14px;
}
.table-header {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 8px 8px 0 0;
  font-size: 14px;
  color: #64748b;
}
.select-all {
  flex: 0 0 80px;
}
.header-item {
  text-align: center;
}
.header-item:nth-child(2) {
  flex: 1;
  text-align: left;
  padding-left: 16px;
}
.header-item:nth-child(3),
.header-item:nth-child(4),
.header-item:nth-child(5),
.header-item:nth-child(6) {
  flex: 0 0 120px;
}
.cart-list {
  border: 1px solid #e2e8f0;
  border-top: none;
  border-radius: 0 0 8px 8px;
}
.cart-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #f1f5f9;
  transition: background 0.2s;
}
.cart-item:hover {
  background: #fafafa;
}
.cart-item:last-child {
  border-bottom: none;
  border-radius: 0 0 8px 8px;
}
.cart-item.selected {
  background: #eff6ff;
}
.item-checkbox {
  flex: 0 0 60px;
}
.item-product {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}
.thumb {
  width: 72px;
  height: 72px;
  object-fit: cover;
  border-radius: 8px;
}
.pn {
  font-weight: 500;
  font-size: 14px;
  color: #1e293b;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.pn:hover {
  color: #4f6bed;
}
.item-price,
.item-qty,
.item-subtotal,
.item-actions {
  flex: 0 0 120px;
  text-align: center;
}
.price {
  font-size: 15px;
  font-weight: 500;
  color: #1e293b;
}
.subtotal {
  font-size: 15px;
  font-weight: 600;
  color: #e11d48;
}
.shipping-hint {
  margin-top: 16px;
}
.highlight {
  color: #e11d48;
}
.free-shipping-hint {
  margin-top: 16px;
}
.sum {
  margin-top: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.left-actions {
  display: flex;
  gap: 8px;
}
.coupon-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 8px;
}
.coupon-section .label {
  font-size: 14px;
}
.coupon-input-row {
  display: flex;
  align-items: center;
  gap: 12px;
}
.quick-coupon {
  cursor: pointer;
}
.quick-coupon:hover {
  opacity: 0.8;
}
.nums {
  align-self: flex-end;
  padding: 20px;
  background: #fafafa;
  border-radius: 12px;
  min-width: 320px;
}
.price-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
}
.price-row .label {
  color: #64748b;
}
.price-row .value {
  font-weight: 500;
}
.price-row .value.discount {
  color: #16a34a;
}
.price-row .value.free {
  color: #16a34a;
}
.divider {
  margin: 12px 0;
}
.price-row.total {
  font-size: 18px;
  margin-bottom: 0;
}
.price-row.total .label {
  color: #1e293b;
  font-weight: 500;
}
.price-row.total .value {
  font-size: 22px;
  font-weight: 700;
  color: #e11d48;
}
.foot {
  margin-top: 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #f8fafc;
  border-radius: 8px;
}
.foot-left {
  display: flex;
  align-items: center;
  gap: 12px;
}
.select-all-foot {
  margin: 0;
}
</style>
