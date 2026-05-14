import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/inventory'
  },
  {
    path: '/inventory',
    name: 'Inventory',
    component: () => import('../views/Inventory.vue'),
    props: true
  },
  {
    path: '/sales',
    name: 'Sales',
    component: () => import('../views/Sales.vue'),
    props: true
  },
  {
    path: '/replenishment',
    name: 'Replenishment',
    component: () => import('../views/Replenishment.vue'),
    props: true
  },
  {
    path: '/warehouse',
    name: 'Warehouse',
    component: () => import('../views/Warehouse.vue'),
    props: true
  },
  {
    path: '/intransit',
    name: 'InTransit',
    component: () => import('../views/InTransit.vue'),
    props: true
  },
  {
    path: '/alerts',
    name: 'Alerts',
    component: () => import('../views/Alerts.vue'),
    props: true
  },
  {
    path: '/statistics',
    name: 'Statistics',
    component: () => import('../views/Statistics.vue'),
    props: true
  },
  {
    path: '/suggestions',
    name: 'Suggestions',
    component: () => import('../views/Suggestions.vue'),
    props: true
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
