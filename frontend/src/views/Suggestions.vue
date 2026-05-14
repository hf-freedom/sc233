<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>自动补货建议</span>
          <el-button type="primary" @click="refresh">
            <el-icon><Refresh /></el-icon>
            刷新建议
          </el-button>
        </div>
      </template>
      <el-table :data="suggestionsList" border stripe v-if="suggestionsList.length > 0">
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="requestQuantity" label="建议补货数量" width="150" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="createRequest(row)">
              生成申请
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无补货建议" />
    </el-card>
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

const suggestionsList = ref([])

const loadSuggestions = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/suggestions', {
      params: { storeId: props.storeId }
    })
    suggestionsList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载建议失败')
  }
}

watch(() => props.storeId, () => {
  loadSuggestions()
}, { immediate: true })

onMounted(() => {
  loadSuggestions()
})

const refresh = () => {
  loadSuggestions()
}

const createRequest = async (row) => {
  try {
    await axios.post('http://localhost:8002/api/inventory/replenishment', {
      storeId: row.storeId,
      productId: row.productId,
      quantity: row.requestQuantity,
      remark: '系统自动生成补货申请'
    })
    ElMessage.success('补货申请已生成')
    loadSuggestions()
  } catch (error) {
    ElMessage.error('生成申请失败')
  }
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
