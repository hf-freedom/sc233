<template>
  <div class="page">
    <el-card>
      <template #header>
        <span>补货统计</span>
      </template>
      <el-table :data="statisticsList" border stripe>
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="totalSales" label="总销量" width="100" />
        <el-table-column prop="totalReplenishment" label="总补货量" width="100" />
        <el-table-column prop="outOfStockCount" label="缺货次数" width="100">
          <template #default="{ row }">
            <el-tag :type="row.outOfStockCount > 3 ? 'danger' : row.outOfStockCount > 0 ? 'warning' : 'success'">
              {{ row.outOfStockCount }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="avgReplenishmentCycle" label="平均补货周期(小时)" width="180">
          <template #default="{ row }">
            {{ row.avgReplenishmentCycle.toFixed(1) }}
          </template>
        </el-table-column>
        <el-table-column prop="turnoverRate" label="周转率" width="100">
          <template #default="{ row }">
            {{ row.turnoverRate.toFixed(2) }}
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const statisticsList = ref([])

onMounted(() => {
  loadStatistics()
})

const loadStatistics = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/statistics')
    statisticsList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载统计数据失败')
  }
}
</script>

<style scoped>
.page {
  padding: 20px;
}
</style>
