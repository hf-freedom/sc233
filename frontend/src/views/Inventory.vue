<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>门店库存</span>
        </div>
      </template>
      <el-table :data="inventoryList" border stripe>
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="quantity" label="当前库存" width="120">
          <template #default="{ row }">
            <el-tag :type="row.quantity < row.safetyStock ? 'danger' : 'success'">
              {{ row.quantity }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="safetyStock" label="安全库存" width="120" />
        <el-table-column label="库存状态" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.quantity >= row.safetyStock" type="success">正常</el-tag>
            <el-tag v-else-if="row.quantity >= row.safetyStock * 0.5" type="warning">偏低</el-tag>
            <el-tag v-else type="danger">不足</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="editSafetyStock(row)">
              修改安全库存
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="修改安全库存" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="商品名称">
          <el-input v-model="form.productName" disabled />
        </el-form-item>
        <el-form-item label="安全库存">
          <el-input-number v-model="form.safetyStock" :min="1" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSafetyStock">确定</el-button>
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

const inventoryList = ref([])
const dialogVisible = ref(false)
const form = ref({})

const loadInventory = async () => {
  if (!props.storeId) return
  try {
    const res = await axios.get(`http://localhost:8002/api/inventory/store/${props.storeId}`)
    inventoryList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载库存失败')
  }
}

const editSafetyStock = (row) => {
  form.value = { ...row }
  dialogVisible.value = true
}

const saveSafetyStock = async () => {
  try {
    await axios.put(`http://localhost:8002/api/inventory/safety-stock/${form.value.id}?safetyStock=${form.value.safetyStock}`)
    ElMessage.success('修改成功')
    dialogVisible.value = false
    loadInventory()
  } catch (error) {
    ElMessage.error('修改失败')
  }
}

watch(() => props.storeId, (newVal) => {
  if (newVal) {
    loadInventory()
  }
}, { immediate: true })

onMounted(() => {
  if (props.storeId) {
    loadInventory()
  }
})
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
