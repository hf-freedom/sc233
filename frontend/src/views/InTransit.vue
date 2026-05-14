<template>
  <div class="page">
    <el-card>
      <template #header>
        <span>在途库存</span>
      </template>
      <el-table :data="inTransitList" border stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="quantity" label="在途数量" width="100" />
        <el-table-column prop="shipTime" label="发货时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.shipTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'SHIPPED' ? 'warning' : 'danger'">
              {{ row.status === 'SHIPPED' ? '运输中' : '逾期' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="receive(row)" v-if="row.status === 'SHIPPED'">
              确认收货
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" title="确认收货" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="商品名称">
          <el-input v-model="form.productName" disabled />
        </el-form-item>
        <el-form-item label="在途数量">
          <el-input v-model="form.quantity" disabled />
        </el-form-item>
        <el-form-item label="收货数量">
          <el-input-number v-model="form.receiveQuantity" :min="1" :max="form.quantity" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReceive">确定</el-button>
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

const inTransitList = ref([])
const dialogVisible = ref(false)
const form = ref({})

const loadInTransit = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/in-transit', {
      params: { storeId: props.storeId }
    })
    inTransitList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载在途库存失败')
  }
}

watch(() => props.storeId, () => {
  loadInTransit()
}, { immediate: true })

onMounted(() => {
  loadInTransit()
})

const receive = (row) => {
  form.value = {
    ...row,
    receiveQuantity: row.quantity
  }
  dialogVisible.value = true
}

const submitReceive = async () => {
  try {
    await axios.post('http://localhost:8002/api/inventory/receive', {
      inTransitId: form.value.id,
      quantity: form.value.receiveQuantity
    })
    ElMessage.success('收货成功')
    dialogVisible.value = false
    loadInTransit()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '收货失败')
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
</style>
