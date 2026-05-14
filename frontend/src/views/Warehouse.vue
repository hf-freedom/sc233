<template>
  <div class="page">
    <el-card>
      <template #header>
        <span>仓库库存</span>
      </template>
      <el-table :data="warehouseList" border stripe style="margin-bottom: 20px;">
        <el-table-column prop="productName" label="商品名称" width="200" />
        <el-table-column prop="quantity" label="库存数量" width="150" />
      </el-table>
    </el-card>

    <el-card style="margin-top: 20px;">
      <template #header>
        <span>待分配补货申请</span>
      </template>
      <el-table :data="pendingList" border stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="requestQuantity" label="申请数量" width="100" />
        <el-table-column prop="allocatedQuantity" label="已分配" width="100" />
        <el-table-column label="待分配数量" width="120">
          <template #default="{ row }">
            {{ row.requestQuantity - row.allocatedQuantity }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'PENDING'" type="warning">待分配</el-tag>
            <el-tag v-else-if="row.status === 'PARTIAL'" type="info">部分分配</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="allocate(row)">
              分配
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="分配库存" width="450px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="商品名称">
          <el-input v-model="form.productName" disabled />
        </el-form-item>
        <el-form-item label="申请数量">
          <el-input v-model="form.requestQuantity" disabled />
        </el-form-item>
        <el-form-item label="已分配数量">
          <el-input v-model="form.allocatedQuantity" disabled />
        </el-form-item>
        <el-form-item label="仓库可用库存">
          <el-input :value="getWarehouseStock(form.productId)" disabled>
            <template #suffix>件</template>
          </el-input>
        </el-form-item>
        <el-form-item label="本次分配">
          <el-input-number v-model="form.quantity" :min="1" :max="maxAllocate" />
          <div v-if="isPartialAllocate" style="color: #E6A23C; font-size: 12px; margin-top: 5px;">
            ⚠️ 仓库库存不足，将部分满足
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAllocate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const warehouseList = ref([])
const pendingList = ref([])
const dialogVisible = ref(false)
const form = ref({})

const getWarehouseStock = (productId) => {
  const item = warehouseList.value.find(w => w.productId === productId)
  return item ? item.quantity : 0
}

const maxAllocate = computed(() => {
  if (!form.value.productId) return 0
  const remainingRequest = form.value.requestQuantity - form.value.allocatedQuantity
  const warehouseStock = getWarehouseStock(form.value.productId)
  return Math.min(remainingRequest, warehouseStock)
})

const isPartialAllocate = computed(() => {
  if (!form.value.productId) return false
  const remainingRequest = form.value.requestQuantity - form.value.allocatedQuantity
  const warehouseStock = getWarehouseStock(form.value.productId)
  return warehouseStock < remainingRequest
})

onMounted(() => {
  loadWarehouseInventory()
  loadPendingRequests()
})

const loadWarehouseInventory = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/warehouse')
    warehouseList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载仓库库存失败')
  }
}

const loadPendingRequests = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/replenishment')
    pendingList.value = res.data.data.filter(
      (item) => item.status === 'PENDING' || item.status === 'PARTIAL'
    )
  } catch (error) {
    ElMessage.error('加载补货申请失败')
  }
}

const allocate = (row) => {
  form.value = { 
    ...row,
    quantity: 0
  }
  dialogVisible.value = true
  setTimeout(() => {
    form.value.quantity = maxAllocate.value
  }, 0)
}

const submitAllocate = async () => {
  try {
    await axios.post('http://localhost:8002/api/inventory/allocate', {
      requestId: form.value.id,
      quantity: form.value.quantity
    })
    const remaining = form.value.requestQuantity - form.value.allocatedQuantity - form.value.quantity
    if (remaining > 0) {
      ElMessage.warning(`部分分配成功，还有 ${remaining} 件待后续分配`)
    } else {
      ElMessage.success('分配成功')
    }
    dialogVisible.value = false
    loadWarehouseInventory()
    loadPendingRequests()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '分配失败')
  }
}
</script>

<style scoped>
.page {
  padding: 20px;
}
</style>
