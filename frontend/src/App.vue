<template>
  <el-container class="layout-container">
    <el-header class="header">
      <div class="header-content">
        <h1 class="title">门店补货预测系统</h1>
        <div class="current-store">
          <el-select v-model="currentStore" placeholder="选择门店" @change="handleStoreChange" size="large">
            <el-option
              v-for="store in stores"
              :key="store.id"
              :label="store.name"
              :value="store"
            />
          </el-select>
        </div>
      </div>
    </el-header>
    <el-container>
      <el-aside width="200px" class="aside">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#545c64"
          text-color="#fff"
          active-text-color="#ffd04b"
        >
          <el-menu-item index="/inventory">
            <el-icon><ShoppingBag /></el-icon>
            <span>门店库存</span>
          </el-menu-item>
          <el-menu-item index="/sales">
            <el-icon><Document /></el-icon>
            <span>销售记录</span>
          </el-menu-item>
          <el-menu-item index="/replenishment">
            <el-icon><RefreshLeft /></el-icon>
            <span>补货申请</span>
          </el-menu-item>
          <el-menu-item index="/warehouse">
            <el-icon><Warehouse /></el-icon>
            <span>仓库分配</span>
          </el-menu-item>
          <el-menu-item index="/intransit">
            <el-icon><Van /></el-icon>
            <span>在途跟踪</span>
          </el-menu-item>
          <el-menu-item index="/alerts">
            <el-icon><Bell /></el-icon>
            <span>缺货预警</span>
          </el-menu-item>
          <el-menu-item index="/statistics">
            <el-icon><DataAnalysis /></el-icon>
            <span>补货统计</span>
          </el-menu-item>
          <el-menu-item index="/suggestions">
            <el-icon><Lightbulb /></el-icon>
            <span>自动建议</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main class="main">
        <router-view :store-id="currentStore?.id" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const stores = ref([])
const currentStore = ref(null)

const activeMenu = computed(() => route.path)

onMounted(async () => {
  await loadStores()
})

const loadStores = async () => {
  try {
    const res = await axios.get('http://localhost:8002/api/stores')
    stores.value = res.data.data
    if (stores.value.length > 0) {
      currentStore.value = stores.value[0]
    }
  } catch (error) {
    console.error('加载门店失败:', error)
  }
}

const handleStoreChange = () => {
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  padding: 0 20px;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  margin: 0;
  font-size: 24px;
  font-weight: 500;
}

.current-store :deep(.el-select) {
  width: 200px;
}

.aside {
  background-color: #545c64;
}

.main {
  background-color: #f5f7fa;
  overflow-y: auto;
}
</style>
