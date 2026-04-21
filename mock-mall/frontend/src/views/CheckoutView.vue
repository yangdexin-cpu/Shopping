<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import * as orderApi from '@/api/order'
import * as addressApi from '@/api/address'
import { formatYuan } from '@/utils/money'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const cart = useCartStore()

const formRef = ref()
const submitting = ref(false)
const showAddressDialog = ref(false)
const addresses = ref([])
const selectedAddressId = ref('')

const selectedProductIds = computed(() => {
  const ids = route.query.productIds
  if (!ids) return null
  if (typeof ids === 'string') {
    return ids.split(',').map(s => s.trim()).filter(s => s)
  }
  if (Array.isArray(ids)) {
    return ids.map(s => String(s).trim()).filter(s => s)
  }
  return null
})

const form = reactive({
  receiverName: '张三',
  phone: '13800138000',
  province: '上海市',
  city: '上海市',
  district: '浦东新区',
  address: '演示路 88 号星云大厦 10F',
  couponCode: (route.query.coupon || '').toString(),
})

const addressForm = reactive({
  receiverName: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false,
})

const rules = {
  receiverName: [{ required: true, message: '请填写收货人', trigger: 'blur' }],
  phone: [
    { required: true, message: '请填写手机号', trigger: 'blur' },
    { pattern: /^1\d{10}$/, message: '手机号需为 11 位且以 1 开头', trigger: 'blur' },
  ],
  province: [{ required: true, message: '请选择省份', trigger: 'blur' }],
  city: [{ required: true, message: '请选择城市', trigger: 'blur' }],
  district: [{ required: true, message: '请选择区县', trigger: 'blur' }],
  address: [{ required: true, message: '请填写详细地址', trigger: 'blur' }],
}

const fullAddress = computed(() => {
  return `${form.province}${form.city}${form.district}${form.address}`
})

async function loadCart() {
  await cart.load(form.couponCode || undefined, selectedProductIds.value)
}

onMounted(async () => {
  await loadCart()
  if (!cart.view?.lines?.length) {
    router.replace({ name: 'cart' })
  }
  await loadAddresses()
})

watch(
  () => form.couponCode,
  async (c) => {
    if (!cart.view?.lines?.length) return
    await cart.load(c || undefined, selectedProductIds.value)
  },
)

async function loadAddresses() {
  try {
    addresses.value = await addressApi.fetchAddresses()
    if (addresses.value.length > 0) {
      const defaultAddr = addresses.value.find(a => a.isDefault) || addresses.value[0]
      selectAddress(defaultAddr)
    }
  } catch (e) {
    console.error('加载地址失败', e)
  }
}

function selectAddress(addr) {
  selectedAddressId.value = addr.id
  form.receiverName = addr.receiverName
  form.phone = addr.phone
  form.province = addr.province
  form.city = addr.city
  form.district = addr.district
  form.address = addr.detail
}

function openAddressDialog() {
  showAddressDialog.value = true
}

async function saveAddress() {
  try {
    await addressApi.addAddress(addressForm)
    showAddressDialog.value = false
    ElMessage.success('地址添加成功')
    await loadAddresses()
    resetAddressForm()
  } catch (e) {
    ElMessage.error('添加地址失败')
  }
}

function resetAddressForm() {
  Object.assign(addressForm, {
    receiverName: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false,
  })
}

async function submit() {
  await formRef.value.validate().catch(() => Promise.reject())
  submitting.value = true
  try {
    const order = await orderApi.submitOrder({
      receiverName: form.receiverName,
      phone: form.phone,
      address: fullAddress.value,
      couponCode: form.couponCode || null,
      productIds: selectedProductIds.value || undefined,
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
          <template #header>
            <div class="card-header">
              <b>收货信息</b>
              <el-button type="primary" link @click="openAddressDialog">
                管理地址
              </el-button>
            </div>
          </template>

          <div class="address-list" v-if="addresses.length">
            <div
              v-for="addr in addresses"
              :key="addr.id"
              class="address-item"
              :class="{ selected: selectedAddressId === addr.id }"
              @click="selectAddress(addr)"
            >
              <div class="addr-header">
                <span class="addr-name">{{ addr.receiverName }}</span>
                <span class="addr-phone">{{ addr.phone }}</span>
                <el-tag v-if="addr.isDefault" type="primary" size="small" effect="plain">默认</el-tag>
              </div>
              <div class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</div>
            </div>
          </div>

          <el-divider />

          <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
            <el-form-item label="收货人" prop="receiverName">
              <el-input v-model="form.receiverName" maxlength="20" show-word-limit />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" maxlength="11" />
            </el-form-item>
            <el-form-item label="省市区">
              <el-row :gutter="8">
                <el-col :span="8">
                  <el-input v-model="form.province" placeholder="省份" />
                </el-col>
                <el-col :span="8">
                  <el-input v-model="form.city" placeholder="城市" />
                </el-col>
                <el-col :span="8">
                  <el-input v-model="form.district" placeholder="区县" />
                </el-col>
              </el-row>
            </el-form-item>
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" type="textarea" :rows="2" maxlength="120" show-word-limit />
            </el-form-item>
            <el-form-item label="优惠券">
              <el-input v-model="form.couponCode" placeholder="满 200 元可用：MALL-88" clearable />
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

          <div class="price-summary">
            <div class="price-row">
              <span class="label">商品件数：</span>
              <span class="value">{{ cart.view?.lines?.length || 0 }} 件</span>
            </div>
            <div class="price-row">
              <span class="label">商品总价：</span>
              <span class="value">{{ formatYuan(cart.view?.subtotalCents || 0) }}</span>
            </div>
            <div class="price-row" v-if="cart.view?.discountCents > 0">
              <span class="label">优惠券：</span>
              <span class="value discount">-{{ formatYuan(cart.view.discountCents) }}</span>
            </div>
            <div class="price-row">
              <span class="label">运费：</span>
              <span class="value" :class="{ free: cart.view?.freeShipping }">
                {{ cart.view?.freeShipping ? '免运费' : formatYuan(cart.view?.shippingCents || 0) }}
              </span>
            </div>
            <el-divider />
            <div class="price-row total">
              <span class="label">应付：</span>
              <span class="value">{{ formatYuan(cart.view?.payableCents || 0) }}</span>
            </div>
          </div>

          <el-alert
            v-if="!cart.view?.freeShipping && cart.view?.amountToFreeShippingCents > 0"
            type="warning"
            show-icon
            :closable="false"
            class="shipping-alert"
          >
            再买 <b>{{ formatYuan(cart.view.amountToFreeShippingCents) }}</b> 即可免运费
          </el-alert>

          <el-alert
            v-else-if="cart.view?.freeShipping"
            type="success"
            show-icon
            :closable="false"
            class="shipping-alert"
          >
            🎉 已满足免运费条件
          </el-alert>

          <el-form-item class="submit-row">
            <el-button type="primary" size="large" :loading="submitting" @click="submit">
              提交订单（演示）
            </el-button>
            <el-button size="large" @click="router.push({ name: 'cart' })">返回购物车</el-button>
          </el-form-item>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="showAddressDialog" title="选择/添加地址" width="600px">
      <div class="dialog-address-list" v-if="addresses.length">
        <h4 class="section-title">已有地址</h4>
        <div
          v-for="addr in addresses"
          :key="addr.id"
          class="dialog-address-item"
          :class="{ selected: selectedAddressId === addr.id }"
          @click="selectAddress(addr)"
        >
          <div class="addr-header">
            <span class="addr-name">{{ addr.receiverName }}</span>
            <span class="addr-phone">{{ addr.phone }}</span>
            <el-tag v-if="addr.isDefault" type="primary" size="small" effect="plain">默认</el-tag>
          </div>
          <div class="addr-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</div>
        </div>
      </div>

      <el-divider />

      <h4 class="section-title">新增地址</h4>
      <el-form label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="addressForm.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="addressForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省份">
          <el-input v-model="addressForm.province" placeholder="请输入省份" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="addressForm.city" placeholder="请输入城市" />
        </el-form-item>
        <el-form-item label="区县">
          <el-input v-model="addressForm.district" placeholder="请输入区县" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="addressForm.detail" type="textarea" :rows="2" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-checkbox v-model="addressForm.isDefault">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showAddressDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddress">保存地址</el-button>
      </template>
    </el-dialog>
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
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.address-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.address-item {
  padding: 16px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}
.address-item:hover {
  border-color: #94a3b8;
}
.address-item.selected {
  border-color: #4f6bed;
  background: #f0f4ff;
}
.addr-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}
.addr-name {
  font-weight: 600;
  font-size: 16px;
}
.addr-phone {
  color: #64748b;
}
.addr-detail {
  color: #475569;
  font-size: 14px;
}
.price-summary {
  padding: 0 8px;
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
.shipping-alert {
  margin-top: 16px;
}
.shipping-alert b {
  color: #e11d48;
}
.submit-row {
  margin-top: 24px;
  margin-bottom: 0;
  display: flex;
  gap: 12px;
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
.section-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #475569;
}
.dialog-address-list {
  max-height: 300px;
  overflow-y: auto;
}
.dialog-address-item {
  padding: 12px;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.2s;
}
.dialog-address-item:hover {
  border-color: #94a3b8;
}
.dialog-address-item.selected {
  border-color: #4f6bed;
  background: #f0f4ff;
}
</style>
