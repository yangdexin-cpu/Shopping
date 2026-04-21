<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import * as orderApi from '@/api/order'
import { formatYuan } from '@/utils/money'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()

const formRef = ref()
const submitting = ref(false)

const form = reactive({
  receiverName: '张三',
  phone: '13800138000',
  address: '上海市浦东新区演示路 88 号星云大厦 10F',
  couponCode: (route.query.coupon || '').toString(),
})

const rules = {
  receiverName: [{ required: true, message: '请填写收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号需为 11 位且以 1 开头', trigger: 'blur' },
  ],
  address: [{ required: true, message: '请填写地址', trigger: 'blur' }],
}

onMounted(async () => {
  await cart.load(form.couponCode || undefined)
  if (!cart.view?.lines?.length) {
    router.replace({ name: 'cart' })
  }
})

watch(
  () => form.couponCode,
  async (c) => {
    if (!cart.view?.lines?.length) return
    await cart.load(c || undefined)
  },
)

async function submit() {
  await formRef.value.validate().catch(() => Promise.reject())
  submitting.value = true
  try {
    const order = await orderApi.submitOrder({
      receiverName: form.receiverName,
      phone: form.phone,
      address: form.address,
      couponCode: form.couponCode || null,
    })
    await cart.load()
    router.replace({ name: 'order-detail', params: { id: order.id } })
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <div class="page-shell">
    <h2 class="head">确认订单</h2>
    <el-row :gutter="20">
      <el-col :xs="24" :md="14">
        <el-card shadow="never" class="card">
          <template #header><b>收货信息</b></template>
          <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
            <el-form-item label="收货人" prop="receiverName">
              <el-input v-model="form.receiverName" maxlength="20" show-word-limit />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" maxlength="11" />
            </el-form-item>
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" type="textarea" :rows="3" maxlength="120" show-word-limit />
            </el-form-item>
            <el-form-item label="优惠券">
              <el-input v-model="form.couponCode" placeholder="满 200 元可用：MALL-88" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" size="large" :loading="submitting" @click="submit">提交订单（演示）</el-button>
              <el-button size="large" @click="router.push({ name: 'cart' })">返回购物车</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="10">
        <el-card shadow="never" class="card">
          <template #header><b>结算清单</b></template>
          <el-scrollbar max-height="360px">
            <div v-for="l in cart.view?.lines" :key="l.productId" class="row">
              <img :src="l.image" alt="" class="thumb" />
              <div class="grow">
                <div class="pn">{{ l.name }}</div>
                <div class="mall-muted">× {{ l.quantity }}</div>
              </div>
              <div>{{ formatYuan(l.lineTotalCents) }}</div>
            </div>
          </el-scrollbar>
          <el-divider />
          <div class="nums">
            <div>小计：{{ formatYuan(cart.view?.subtotalCents) }}</div>
            <div>优惠：-{{ formatYuan(cart.view?.discountCents) }}</div>
            <div class="pay">应付：{{ formatYuan(cart.view?.payableCents) }}</div>
          </div>
          <el-alert
            title="提交后购物车会被清空（后端逻辑），订单可在「我的订单」查看。"
            type="warning"
            show-icon
            :closable="false"
            class="alert"
          />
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
.card {
  border-radius: 14px;
  margin-bottom: 16px;
}
.row {
  display: flex;
  gap: 10px;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f1f5f9;
}
.thumb {
  width: 44px;
  height: 44px;
  border-radius: 8px;
  object-fit: cover;
}
.grow {
  flex: 1;
  min-width: 0;
}
.pn {
  font-weight: 600;
  font-size: 13px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.nums {
  text-align: right;
  line-height: 1.8;
}
.pay {
  font-size: 18px;
  font-weight: 800;
  color: #e11d48;
}
.alert {
  margin-top: 12px;
}
</style>
