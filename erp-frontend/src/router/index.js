import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/Layout.vue'
import Login from '../views/Login.vue'
import Dashboard from '../views/Dashboard.vue'
import UserList from '../views/UserList.vue'
import CategoryManage from '../views/CategoryManage.vue'
import ProductList from '../views/ProductList.vue'
import MaterialList from '../views/MaterialList.vue'
import BomManager from '../views/BomManager.vue'
import OrderKanban from '../views/OrderKanban.vue'
import CustomerWall from '../views/CustomerWall.vue'
import WarehouseGrid from '../views/WarehouseGrid.vue'
import InventoryCards from '../views/InventoryCards.vue'
import ReportsDashboard from '../views/ReportsDashboard.vue'
import ProfilePanel from '../views/ProfilePanel.vue'

const routes = [
  { path: '/login', name: 'Login', component: Login },
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', name: 'Dashboard', component: Dashboard },
      { path: 'users', name: 'UserList', component: UserList },
      { path: 'categories', name: 'CategoryManage', component: CategoryManage },
      { path: 'products', name: 'ProductList', component: ProductList },
      { path: 'materials', name: 'MaterialList', component: MaterialList },
      { path: 'bom', name: 'BomManager', component: BomManager },
      { path: 'orders', name: 'OrderKanban', component: OrderKanban },
      { path: 'customers', name: 'CustomerWall', component: CustomerWall },
      { path: 'warehouses', name: 'WarehouseGrid', component: WarehouseGrid },
      { path: 'inventory', name: 'InventoryCards', component: InventoryCards },
      { path: 'reports', name: 'ReportsDashboard', component: ReportsDashboard },
      { path: 'profile', name: 'ProfilePanel', component: ProfilePanel },
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    return '/login'
  }
})

export default router
