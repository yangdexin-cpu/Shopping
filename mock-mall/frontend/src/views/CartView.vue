<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { formatYuan } from '@/utils/money'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const cart = useCartStore()

const coupon = ref('')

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
        <el-table :data="cart.view.lines" border>
          <el-table-column label="商品" min-width="260">
            <template #default="{ row }">
              <div class="line">
                <img :src="row.image" alt="" class="thumb" />
                <router-link class="pn" :to="{ name: 'product', params: { id: row.productId } }">{{
                  row.name
                }}</router-link>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="120">
            <template #default="{ row }">{{ formatYuan(row.unitPriceCents) }}</template>
          </el-table-column>
          <el-table-column label="数量" width="160">
            <template #default="{ row }">
              <el-input-number
                :model-value="row.quantity"
                :min="0"
                :max="row.stock"
                size="small"
                @change="(v) => changeQty(row, v)"
              />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="120">
            <template #default="{ row }">{{ formatYuan(row.lineTotalCents) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button type="danger" link @click="remove(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="sum">
          <div class="coupon">
            <span class="mall-muted">优惠券试算</span>
            <el-input v-model="coupon" placeholder="试试输入 MALL-88" clearable style="max-width: 260px" />
          </div>
          <div class="nums">
            <div>商品合计：<b>{{ formatYuan(cart.view.subtotalCents) }}</b></div>
            <div>优惠：<b class="disc">-{{ formatYuan(cart.view.discountCents) }}</b></div>
            <div class="pay">
              应付：<b>{{ formatYuan(cart.view.payableCents) }}</b>
            </div>
          </div>
        </div>

        <div class="foot">
          <el-button
            type="primary"
            size="large"
            :disabled="!cart.view.lines.length"
            @click="router.push({ name: 'checkout', query: coupon ? { coupon } : {} })"
          >
            去结算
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
.line {
  display: flex;
  align-items: center;
  gap: 12px;
}
.thumb {
  width: 56px;
  height: 56px;
  object-fit: cover;
  border-radius: 8px;
}
.pn {
  font-weight: 600;
}
.sum {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  gap: 16px;
  margin-top: 20px;
}
.coupon {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.nums {
  text-align: right;
  font-size: 14px;
  line-height: 1.8;
}
.disc {
  color: #16a34a;
}
.pay {
  font-size: 18px;
}
.pay b {
  color: #e11d48;
}
.foot {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
