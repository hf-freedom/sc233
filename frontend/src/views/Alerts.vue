<template>
  <div class="page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>缺货预警</span>
          <el-radio-group v-model="statusFilter" @change="loadAlerts">
            <el-radio-button label="">全部</el-radio-button>
            <el-radio-button label="ACTIVE">未处理</el-radio-button>
            <el-radio-button label="RESOLVED">已处理</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      <el-table :data="alertList" border stripe>
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="currentStock" label="当前库存" width="100" />
        <el-table-column prop="safetyStock" label="安全库存" width="100" />
        <el-table-column prop="level" label="预警级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">
              {{ getLevelText(row.level) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="alertTime" label="预警时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.alertTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'warning' : 'success'">
              {{ row.status === 'ACTIVE' ? '未处理' : '已处理' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card style="margin-top: 20px;" v-if="overdueList.length > 0">
      <template #header>
        <span>
          <el-tag type="danger" size="small">异常</el-tag>
          长期未到货补货单
        </span>
      </template>
      <el-table :data="overdueList" border stripe>
        <el-table-column prop="requestNo" label="申请单号" width="180" />
        <el-table-column prop="storeName" label="门店名称" width="120" />
        <el-table-column prop="productName" label="商品名称" width="150" />
        <el-table-column prop="quantity" label="在途数量" width="100" />
        <el-table-column prop="shipTime" label="发货时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.shipTime) }}
          </template>
        </el-table-column>
        <el-table-column label="超时时长" width="120">
          <template #default="{ row }">
            <span style="color: #F56C6C;">{{ getOverdueTime(row.shipTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag type="danger">异常</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const alertList = ref([])
const overdueList = ref([])
const statusFilter = ref('')
let timer = null

onMounted(() => {
  loadAlerts()
  loadOverdueInTransit()
  timer = setInterval(() => {
    loadOverdueInTransit()
  }, 30000)
})

onUnmounted(() => {
  if (timer) {
    clearInterval(timer)
  }
})

const loadAlerts = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/alerts', {
      params: { status: statusFilter.value || undefined }
    })
    alertList.value = res.data.data
  } catch (error) {
    ElMessage.error('加载预警失败')
  }
}

const loadOverdueInTransit = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/inventory/in-transit')
    overdueList.value = res.data.data.filter(item => item.status === 'OVERDUE')
  } catch (error) {
    console.error('加载逾期在途库存失败')
  }
}

const getLevelType = (level) => {
  const map = {
    'LOW': 'info',
    'MEDIUM': 'warning',
    'HIGH': 'danger'
  }
  return map[level] || 'info'
}

const getLevelText = (level) => {
  const map = {
    'LOW': '低',
    'MEDIUM': '中',
    'HIGH': '高'
  }
  return map[level] || level
}

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString()
}

const getOverdueTime = (shipTime) => {
  if (!shipTime) return ''
  const now = new Date()
  const ship = new Date(shipTime)
  const diffMinutes = Math.floor((now - ship) / (1000 * 60))
  if (diffMinutes < 60) {
    return `${diffMinutes} 分钟`
  } else if (diffMinutes < 1440) {
    return `${Math.floor(diffMinutes / 60)} 小时 ${diffMinutes % 60} 分`
  } else {
    const days = Math.floor(diffMinutes / 1440)
    const hours = Math.floor((diffMinutes % 1440) / 60)
    return `${days} 天 ${hours} 小时`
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
