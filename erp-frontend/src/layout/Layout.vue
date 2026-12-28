<template>
  <div class="h-screen flex overflow-hidden bg-[#f8fafc]">
    <!-- 侧边栏 -->
    <aside class="w-64 bg-white border-r border-slate-200 flex flex-col shrink-0">
      <div class="h-16 flex items-center px-6 border-b border-slate-200">
        <div class="inline-flex items-center justify-center w-8 h-8 rounded-lg bg-blue-600 text-white text-sm font-bold mr-3">箱</div>
        <span class="font-bold text-slate-800">箱包ERP</span>
      </div>
      <nav class="flex-1 overflow-y-auto py-4 px-3 space-y-1">
        <div class="px-3 py-1 text-xs font-semibold text-slate-400 uppercase tracking-wider">系统管理</div>
        <RouterLink to="/" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/' }"><LayoutDashboard class="h-4 w-4" />工作台</RouterLink>

        <div class="px-3 py-1 text-xs font-semibold text-slate-400 uppercase tracking-wider mt-4">业务管理</div>
        <RouterLink to="/orders" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/orders' }"><ClipboardList class="h-4 w-4" />订单管理</RouterLink>

        <div class="px-3 py-1 text-xs font-semibold text-slate-400 uppercase tracking-wider mt-4">基础数据</div>
        <RouterLink to="/products" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/products' }"><Package class="h-4 w-4" />产品管理</RouterLink>
        <RouterLink to="/categories" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/categories' }"><FolderTree class="h-4 w-4" />产品分类</RouterLink>
        <RouterLink to="/bom" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/bom' }"><Component class="h-4 w-4" />BOM管理</RouterLink>
        <RouterLink to="/materials" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/materials' }"><Blocks class="h-4 w-4" />物料管理</RouterLink>

        <div class="px-3 py-1 text-xs font-semibold text-slate-400 uppercase tracking-wider mt-4">仓库管理</div>
        <RouterLink to="/inventory" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/inventory' }"><Warehouse class="h-4 w-4" />库存管理</RouterLink>
        <RouterLink to="/warehouses" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/warehouses' }"><Building2 class="h-4 w-4" />仓库设置</RouterLink>
        <RouterLink to="/customers" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/customers' }"><Users class="h-4 w-4" />客户管理</RouterLink>

        <div class="px-3 py-1 text-xs font-semibold text-slate-400 uppercase tracking-wider mt-4">系统设置</div>
        <RouterLink to="/users" class="flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition-colors hover:bg-slate-100" :class="{ 'bg-blue-50 text-blue-600 font-medium': $route.path === '/users' }"><Shield class="h-4 w-4" />用户管理</RouterLink>
      </nav>
      <div class="p-4 border-t border-slate-200">
        <RouterLink to="/reports" class="flex items-center gap-2 text-sm text-slate-500 hover:text-blue-600 transition-colors"><BarChart3 class="h-4 w-4" />统计报表</RouterLink>
      </div>
    </aside>

    <!-- 主内容区 -->
    <div class="flex-1 flex flex-col overflow-hidden">
      <header class="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 shrink-0">
        <div class="text-sm text-slate-400">广州铭鑫皮具有限公司</div>
        <div class="flex items-center gap-4">
          <RouterLink to="/profile" class="text-sm text-slate-500 hover:text-blue-600 transition-colors">{{ userDisplayName }}</RouterLink>
          <button @click="doLogout" class="text-sm text-slate-400 hover:text-rose-600 transition-colors">退出登录</button>
        </div>
      </header>
      <RouterView />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { LayoutDashboard, ClipboardList, Package, FolderTree, Component, Blocks, Warehouse, Building2, Users, Shield, BarChart3 } from 'lucide-vue-next'

const router = useRouter()

const userDisplayName = computed(() => {
  const stored = localStorage.getItem('user')
  if (stored) {
    try {
      const u = JSON.parse(stored)
      return u.realName || u.username || '系统管理员'
    } catch (_) {}
  }
  return '系统管理员'
})

function doLogout() {
  if (confirm('确定要退出登录吗？')) {
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    router.push('/login')
  }
}
</script>
