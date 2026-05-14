<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>补货申请</span>
          <el-button type="primary" @click="showRequestDialog">
            <el-icon><Plus /></el-icon>
            新增申请
          </el-button>
        </div>
      </template>
      <el-table :data="requestList" border stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="requestQuantity" label="申请数量" width="100" />
        <el-table-column prop="allocatedQuantity" label="已分配数量" width="120" />
        <el-table-column prop="receivedQuantity" label="已收货数量" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestTime" label="申请时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.requestTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增补货申请" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="商品">
          <el-select v-model="form.productId" placeholder="请选择商品">
            <el-option
              v-for="product in products"
              :key="product.id"
              :label="product.name"
              :value="product.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="form.quantity" :min="1" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRequest">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const props = defineProps({
  storeId: {
    type: Number,
    default: null
  }
})

const requestList = ref([])
const products = ref([])
const dialogVisible = ref(false)
const form = ref({
  productId: null,
  quantity: 1,
  remark: ''
})

const loadRequests = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/replenishment', {
      params: { storeId: props.storeId }
    })
    requestList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载补货申请失败')
  }
}

const loadProducts = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/products')
    products.value = res.data.data
  } catch (error) {
    ElMessage.error('加载商品失败')
  }
}

watch(() => props.storeId, (newVal) => {
  if (newVal) {
    loadRequests()
  }
}, { immediate: true })

onMounted(() => {
  loadProducts()
  if (props.storeId) {
    loadRequests()
  }
})

const showRequestDialog = () => {
  form.value = { productId: null, quantity: 1, remark: '' }
  dialogVisible.value = true
}

const submitRequest = async () => {
  if (!props.storeId || !form.value.productId) {
    ElMessage.warning('请选择门店和商品')
    return
  }
  try {
    await axios.post('http://localhost:8002/api/inventory/replenishment', {
      storeId: props.storeId,
      productId: form.value.productId,
      quantity: form.value.quantity,
      remark: form.value.remark
    })
    ElMessage.success('申请提交成功')
    dialogVisible.value = false
    loadRequests()
  } catch (error) {
    ElMessage.error('提交失败')
  }
}

const getStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'PARTIAL': 'info',
    'ALLOCATED': 'primary',
    'PARTIAL_RECEIVED': 'warning',
    'COMPLETED': 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待分配',
    'PARTIAL': '部分分配',
    'ALLOCATED': '已分配',
    'PARTIAL_RECEIVED': '部分收货',
    'COMPLETED': '已完成'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.page {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
