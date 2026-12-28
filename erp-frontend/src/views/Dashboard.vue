<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="mb-6">
        <h2 class="text-2xl font-bold tracking-tight">工作台</h2>
        <p class="text-muted-foreground">欢迎使用箱包ERP管理系统</p>
      </div>
      <!-- 统计卡片 -->
      <div class="grid gap-4 md:grid-cols-2 lg:grid-cols-4 mb-8">
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6 transition-all duration-300 hover:shadow-md hover:-translate-y-0.5">
          <div class="flex items-center justify-between">
            <div><p class="text-sm font-medium text-slate-500">订单总数</p><p class="text-2xl font-bold">{{ stats.totalOrders }}</p></div>
            <div class="w-10 h-10 rounded-full bg-blue-100 flex items-center justify-center"><ClipboardList class="h-5 w-5 text-blue-600" /></div>
          </div>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6 transition-all duration-300 hover:shadow-md hover:-translate-y-0.5">
          <div class="flex items-center justify-between">
            <div><p class="text-sm font-medium text-slate-500">库存总量</p><p class="text-2xl font-bold">{{ stats.totalInventory }}</p></div>
            <div class="w-10 h-10 rounded-full bg-amber-100 flex items-center justify-center"><Package class="h-5 w-5 text-amber-600" /></div>
          </div>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6 transition-all duration-300 hover:shadow-md hover:-translate-y-0.5">
          <div class="flex items-center justify-between">
            <div><p class="text-sm font-medium text-slate-500">物料总数</p><p class="text-2xl font-bold">{{ stats.totalMaterials }}</p></div>
            <div class="w-10 h-10 rounded-full bg-emerald-100 flex items-center justify-center"><Blocks class="h-5 w-5 text-emerald-600" /></div>
          </div>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6 transition-all duration-300 hover:shadow-md hover:-translate-y-0.5">
          <div class="flex items-center justify-between">
            <div><p class="text-sm font-medium text-slate-500">产品总数</p><p class="text-2xl font-bold">{{ stats.totalProducts }}</p></div>
            <div class="w-10 h-10 rounded-full bg-purple-100 flex items-center justify-center"><FolderTree class="h-5 w-5 text-purple-600" /></div>
          </div>
        </div>
      </div>
      <!-- 图表区 -->
      <div class="grid gap-6 lg:grid-cols-2 mb-8">
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
          <h3 class="font-semibold mb-4">订单状态分布</h3>
          <v-chart ref="pieChartRef" :option="orderStatusChartOption" style="height: 360px" />
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
          <h3 class="font-semibold mb-4">月度订单趋势</h3>
          <v-chart ref="lineChartRef" :option="orderTrendChartOption" style="height: 360px" />
        </div>
      </div>
      <!-- 最近订单 -->
      <div class="rounded-lg border bg-card text-card-foreground shadow-sm">
        <div class="p-6 pb-3 flex items-center justify-between">
          <h3 class="font-semibold">最近订单</h3>
          <RouterLink to="/orders" class="text-sm text-blue-600 hover:underline">查看全部</RouterLink>
        </div>
        <div class="p-6 pt-0">
          <div class="relative w-full overflow-auto">
            <table class="w-full caption-bottom text-sm">
              <thead class="[&_tr]:border-b"><tr class="border-b"><th class="h-10 px-4 text-left align-middle font-medium text-muted-foreground">订单号</th><th class="h-10 px-4 text-left align-middle font-medium text-muted-foreground">客户</th><th class="h-10 px-4 text-left align-middle font-medium text-muted-foreground">金额</th><th class="h-10 px-4 text-left align-middle font-medium text-muted-foreground">状态</th><th class="h-10 px-4 text-left align-middle font-medium text-muted-foreground">日期</th></tr></thead>
              <tbody class="[&_tr:last-child]:border-0">
                <tr v-for="o in recentOrders" :key="o.id" class="border-b transition-colors hover:bg-muted/50">
                  <td class="p-3 align-middle font-medium">{{ o.orderNo }}</td>
                  <td class="p-3 align-middle">{{ customerNames[o.customerId] || '客户#' + o.customerId }}</td>
                  <td class="p-3 align-middle">&yen;{{ o.totalAmount }}</td>
                  <td class="p-3 align-middle">
                    <span class="inline-flex items-center rounded-full border px-2 py-0.5 text-xs font-semibold border-transparent text-white" :class="statusCls(o.orderStatus)">{{ statusLabel(o.orderStatus) }}</span>
                  </td>
                  <td class="p-3 align-middle text-sm text-slate-500">{{ o.orderDate || '-' }}</td>
                </tr>
                <tr v-if="recentOrders.length===0"><td colspan="5" class="p-3 text-center text-slate-400">暂无订单</td></tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ClipboardList, Package, Blocks, FolderTree } from 'lucide-vue-next'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getOrderPage } from '@/api/dashboard'
import { getProductPage } from '@/api/product'
import { getMaterialPage } from '@/api/material'
import { getInventoryPage } from '@/api/inventory'
import { getCustomerPage } from '@/api/customer'

use([PieChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const stats = reactive({ totalOrders: 0, totalInventory: 0, totalMaterials: 0, totalProducts: 0 })
const recentOrders = ref([])
const customerNames = ref({})
const orderStatusCounts = reactive({ pending: 0, approved: 0, producing: 0, shipped: 0, completed: 0, cancelled: 0 })

const statusMap = {
  0: { l: '待审核', c: 'bg-amber-500' },
  1: { l: '已审核', c: 'bg-blue-500' },
  2: { l: '生产中', c: 'bg-purple-500' },
  3: { l: '已发货', c: 'bg-cyan-500' },
  4: { l: '已完成', c: 'bg-emerald-500' },
  5: { l: '已取消', c: 'bg-slate-500' }
}
function statusCls(s) { return statusMap[s]?.c || 'bg-slate-500' }
function statusLabel(s) { return statusMap[s]?.l || String(s) }

const orderStatusChartOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}: {c}' },
    data: [
      { value: orderStatusCounts.pending, name: '待审核', itemStyle: { color: '#f59e0b' } },
      { value: orderStatusCounts.approved, name: '已审核', itemStyle: { color: '#3b82f6' } },
      { value: orderStatusCounts.producing, name: '生产中', itemStyle: { color: '#8b5cf6' } },
      { value: orderStatusCounts.shipped, name: '已发货', itemStyle: { color: '#06b6d4' } },
      { value: orderStatusCounts.completed, name: '已完成', itemStyle: { color: '#10b981' } },
      { value: orderStatusCounts.cancelled, name: '已取消', itemStyle: { color: '#94a3b8' } }
    ].filter(d => d.value > 0)
  }]
}))

const orderTrendChartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'] },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    name: '订单数',
    type: 'line',
    smooth: true,
    areaStyle: { opacity: 0.15 },
    data: orderTrendData.value,
    lineStyle: { color: '#3b82f6', width: 2 },
    itemStyle: { color: '#3b82f6' }
  }]
}))

const orderTrendData = ref(new Array(12).fill(0))

const pieChartRef = ref(null)
const lineChartRef = ref(null)

async function loadDashboard() {
  const pSize = { pageNum: 1, pageSize: 1 }

  const [oRes, pRes, mRes, iRes] = await Promise.allSettled([
    getOrderPage({ pageNum: 1, pageSize: 5 }),
    getProductPage(pSize),
    getMaterialPage(pSize),
    getInventoryPage(pSize)
  ])

  if (oRes.status === 'fulfilled' && oRes.value.data.code === 200 && oRes.value.data.data) {
    const d = oRes.value.data.data
    stats.totalOrders = d.total ?? 0
    recentOrders.value = d.list || []
  }

  if (pRes.status === 'fulfilled' && pRes.value.data.code === 200 && pRes.value.data.data) {
    stats.totalProducts = pRes.value.data.data.total ?? 0
  }

  if (mRes.status === 'fulfilled' && mRes.value.data.code === 200 && mRes.value.data.data) {
    stats.totalMaterials = mRes.value.data.data.total ?? 0
  }

  if (iRes.status === 'fulfilled' && iRes.value.data.code === 200 && iRes.value.data.data) {
    stats.totalInventory = iRes.value.data.data.total ?? 0
  }

  // 加载客户名称映射
  try {
    const cRes = await getCustomerPage({ pageNum: 1, pageSize: 100 })
    if (cRes.data.code === 200 && cRes.data.data) {
      const map = {}
      ;(cRes.data.data.list || []).forEach(c => { map[c.id] = c.customerName })
      customerNames.value = map
    }
  } catch (_) {}

  // 加载全量订单用于图表统计
  try {
    const allRes = await getOrderPage({ pageNum: 1, pageSize: 1000 })
    if (allRes.data.code === 200 && allRes.data.data) {
      const orders = allRes.data.data.list || []
      orderStatusCounts.pending = orders.filter(o => o.orderStatus === 0).length
      orderStatusCounts.approved = orders.filter(o => o.orderStatus === 1).length
      orderStatusCounts.producing = orders.filter(o => o.orderStatus === 2).length
      orderStatusCounts.shipped = orders.filter(o => o.orderStatus === 3).length
      orderStatusCounts.completed = orders.filter(o => o.orderStatus === 4).length
      orderStatusCounts.cancelled = orders.filter(o => o.orderStatus === 5).length

      // 按月统计订单趋势
      const monthly = new Array(12).fill(0)
      orders.forEach(o => {
        if (o.orderDate) {
          const m = new Date(o.orderDate).getMonth()
          if (m >= 0 && m < 12) monthly[m]++
        }
      })
      orderTrendData.value = monthly
    }
  } catch (_) {}
}

onMounted(async () => {
  await loadDashboard()
  await nextTick()
  pieChartRef.value?.resize()
  lineChartRef.value?.resize()
})
</script>
