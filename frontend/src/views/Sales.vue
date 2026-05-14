<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>销售记录</span>
          <el-button type="primary" @click="showSaleDialog">
            <el-icon><Plus /></el-icon>
            新增销售
          </el-button>
        </div>
      </template>
      <el-table :data="salesList" border stripe>
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="quantity" label="销售数量" width="120" />
        <el-table-column prop="price" label="单价(元)" width="120" />
        <el-table-column prop="totalAmount" label="总金额(元)" width="120" />
        <el-table-column prop="saleTime" label="销售时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.saleTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增销售" width="400px">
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
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitSale">确定</el-button>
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

const salesList = ref([])
const products = ref([])
const dialogVisible = ref(false)
const form = ref({
  productId: null,
  quantity: 1
})

const loadSales = async () => {
  if (!props.storeId) return
  try {
    const res = await axios.get(`http://localhost:8002/api/inventory/sales/${props.storeId}`)
    salesList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载销售记录失败')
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
    loadSales()
  }
}, { immediate: true })

onMounted(() => {
  loadProducts()
  if (props.storeId) {
    loadSales()
  }
})

const showSaleDialog = () => {
  form.value = { productId: null, quantity: 1 }
  dialogVisible.value = true
}

const submitSale = async () => {
  if (!props.storeId || !form.value.productId) {
    ElMessage.warning('请选择门店和商品')
    return
  }
  try {
    await axios.post('http://localhost:8002/api/inventory/sale', {
      storeId: props.storeId,
      productId: form.value.productId,
      quantity: form.value.quantity
    })
    ElMessage.success('销售记录添加成功')
    dialogVisible.value = false
    loadSales()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '销售失败')
  }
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
