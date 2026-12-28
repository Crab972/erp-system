<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div><h2 class="text-2xl font-bold tracking-tight">统计报表</h2><p class="text-muted-foreground">查看业务数据统计与分析</p></div>
        <div class="flex gap-4 border-b pb-2 mb-4">
          <button @click="activeTab='overview'" :class="activeTab==='overview'?'border-b-2 border-blue-600 text-blue-600 font-semibold':'text-slate-500'" class="pb-2 px-1 text-sm transition-colors duration-200">概览</button>
          <button @click="activeTab='order-stats'" :class="activeTab==='order-stats'?'border-b-2 border-blue-600 text-blue-600 font-semibold':'text-slate-500'" class="pb-2 px-1 text-sm transition-colors duration-200">订单统计</button>
          <button @click="activeTab='inventory-stats'" :class="activeTab==='inventory-stats'?'border-b-2 border-blue-600 text-blue-600 font-semibold':'text-slate-500'" class="pb-2 px-1 text-sm transition-colors duration-200">库存统计</button>
        </div>

        <div v-if="activeTab==='overview'" class="space-y-6">
          <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
            <h3 class="font-semibold mb-4">概览数据</h3>
            <div class="grid grid-cols-2 sm:grid-cols-4 gap-4">
              <div class="text-center p-4 rounded-lg bg-blue-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-blue-600">{{ dashboard.totalOrders }}</div><div class="text-xs text-slate-500 mt-1">订单总数</div></div>
              <div class="text-center p-4 rounded-lg bg-emerald-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-emerald-600">{{ dashboard.totalProducts }}</div><div class="text-xs text-slate-500 mt-1">产品总数</div></div>
              <div class="text-center p-4 rounded-lg bg-amber-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-amber-600">{{ dashboard.totalMaterials }}</div><div class="text-xs text-slate-500 mt-1">物料总数</div></div>
              <div class="text-center p-4 rounded-lg bg-purple-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-purple-600">{{ dashboard.totalInventory }}</div><div class="text-xs text-slate-500 mt-1">库存总量</div></div>
            </div>
          </div>
          <div class="grid gap-6 lg:grid-cols-2">
            <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
              <h3 class="font-semibold mb-4">业务数据对比</h3>
              <v-chart ref="overviewBarRef" :option="overviewBarOption" style="height: 360px" />
            </div>
            <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
              <h3 class="font-semibold mb-4">各模块占比</h3>
              <v-chart ref="overviewPieRef" :option="overviewPieOption" style="height: 360px" />
            </div>
          </div>
          <button @click="doExport('概览')" class="mt-2 px-4 py-2 border rounded text-sm hover:bg-slate-50 transition-colors duration-200">导出概览报表</button>
        </div>

        <div v-if="activeTab==='order-stats'" class="space-y-6">
          <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
            <h3 class="font-semibold mb-4">订单统计</h3>
            <div class="grid grid-cols-2 sm:grid-cols-4 gap-4 mb-4">
              <div class="text-center p-4 rounded-lg bg-amber-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-amber-600">{{ orderStats.pendingCount }}</div><div class="text-xs text-slate-500 mt-1">待审核</div></div>
              <div class="text-center p-4 rounded-lg bg-blue-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-blue-600">{{ orderStats.approvedCount }}</div><div class="text-xs text-slate-500 mt-1">已审核</div></div>
              <div class="text-center p-4 rounded-lg bg-emerald-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-emerald-600">{{ orderStats.completedCount }}</div><div class="text-xs text-slate-500 mt-1">已完成</div></div>
              <div class="text-center p-4 rounded-lg bg-slate-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-slate-600">{{ orderStats.totalCount }}</div><div class="text-xs text-slate-500 mt-1">订单总数</div></div>
            </div>
          </div>
          <div class="grid gap-6 lg:grid-cols-2">
            <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
              <h3 class="font-semibold mb-4">订单状态分布</h3>
              <v-chart ref="orderPieRef" :option="orderStatusPieOption" style="height: 360px" />
            </div>
            <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
              <h3 class="font-semibold mb-4">月度订单趋势</h3>
              <v-chart ref="orderLineRef" :option="orderTrendLineOption" style="height: 360px" />
            </div>
          </div>
          <button @click="doExport('订单统计')" class="mt-2 px-4 py-2 border rounded text-sm hover:bg-slate-50 transition-colors duration-200">导出订单报表</button>
        </div>

        <div v-if="activeTab==='inventory-stats'" class="space-y-6">
          <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
            <h3 class="font-semibold mb-4">库存统计</h3>
            <div class="grid grid-cols-2 sm:grid-cols-3 gap-4 mb-4">
              <div class="text-center p-4 rounded-lg bg-emerald-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-emerald-600">{{ invStats.totalQuantity }}</div><div class="text-xs text-slate-500 mt-1">库存总量</div></div>
              <div class="text-center p-4 rounded-lg bg-blue-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-blue-600">{{ invStats.warehouseCount }}</div><div class="text-xs text-slate-500 mt-1">仓库数量</div></div>
              <div class="text-center p-4 rounded-lg bg-amber-50 transition-all duration-300 hover:shadow-md"><div class="text-2xl font-bold text-amber-600">{{ invStats.materialKindCount }}</div><div class="text-xs text-slate-500 mt-1">物料种类</div></div>
            </div>
          </div>
          <div class="grid gap-6 lg:grid-cols-2">
            <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
              <h3 class="font-semibold mb-4">库存物料分布</h3>
              <v-chart ref="invPieRef" :option="inventoryPieOption" style="height: 360px" />
            </div>
            <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
              <h3 class="font-semibold mb-4">仓库库存对比</h3>
              <v-chart ref="whBarRef" :option="warehouseBarOption" style="height: 360px" />
            </div>
          </div>
          <button @click="doExport('库存统计')" class="mt-2 px-4 py-2 border rounded text-sm hover:bg-slate-50 transition-colors duration-200">导出库存报表</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { BarChart, PieChart, LineChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getOrderPage } from '@/api/order'
import { getProductPage } from '@/api/product'
import { getMaterialPage } from '@/api/material'
import { getInventoryPage } from '@/api/inventory'
import { exportReport } from '@/api/report'
import { getWarehousePage } from '@/api/warehouse'
import { ElMessage } from 'element-plus'

use([BarChart, PieChart, LineChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent, CanvasRenderer])

const activeTab = ref('overview')
const dashboard = reactive({ totalOrders: 0, totalProducts: 0, totalMaterials: 0, totalInventory: 0 })
const orderStats = reactive({ pendingCount: 0, approvedCount: 0, completedCount: 0, totalCount: 0, producingCount: 0, shippedCount: 0, cancelledCount: 0 })
const invStats = reactive({ totalQuantity: 0, warehouseCount: 0, materialKindCount: 0 })
const orderTrendData = ref(new Array(12).fill(0))
const warehouseNames = ref([])
const warehouseQuantities = ref([])
const materialNames = ref([])
const materialQuantities = ref([])

const overviewBarRef = ref(null)
const overviewPieRef = ref(null)
const orderPieRef = ref(null)
const orderLineRef = ref(null)
const invPieRef = ref(null)
const whBarRef = ref(null)

const overviewBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: ['订单总数', '产品总数', '物料总数', '库存总量'] },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    type: 'bar',
    data: [
      { value: dashboard.totalOrders, itemStyle: { color: '#3b82f6' } },
      { value: dashboard.totalProducts, itemStyle: { color: '#10b981' } },
      { value: dashboard.totalMaterials, itemStyle: { color: '#f59e0b' } },
      { value: dashboard.totalInventory, itemStyle: { color: '#8b5cf6' } }
    ],
    barWidth: '50%',
    itemStyle: { borderRadius: [6, 6, 0, 0] }
  }]
}))

const overviewPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['45%', '75%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { formatter: '{b}\n{c}' },
    data: [
      { value: dashboard.totalOrders, name: '订单', itemStyle: { color: '#3b82f6' } },
      { value: dashboard.totalProducts, name: '产品', itemStyle: { color: '#10b981' } },
      { value: dashboard.totalMaterials, name: '物料', itemStyle: { color: '#f59e0b' } },
      { value: dashboard.totalInventory, name: '库存', itemStyle: { color: '#8b5cf6' } }
    ].filter(d => d.value > 0)
  }]
}))

const orderStatusPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { formatter: '{b}: {c}' },
    data: [
      { value: orderStats.pendingCount, name: '待审核', itemStyle: { color: '#f59e0b' } },
      { value: orderStats.approvedCount, name: '已审核', itemStyle: { color: '#3b82f6' } },
      { value: orderStats.producingCount, name: '生产中', itemStyle: { color: '#8b5cf6' } },
      { value: orderStats.shippedCount, name: '已发货', itemStyle: { color: '#06b6d4' } },
      { value: orderStats.completedCount, name: '已完成', itemStyle: { color: '#10b981' } },
      { value: orderStats.cancelledCount, name: '已取消', itemStyle: { color: '#94a3b8' } }
    ].filter(d => d.value > 0)
  }]
}))

const orderTrendLineOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: ['1月','2月','3月','4月','5月','6月','7月','8月','9月','10月','11月','12月'] },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    name: '订单数', type: 'line', smooth: true,
    areaStyle: { opacity: 0.15 },
    data: orderTrendData.value,
    lineStyle: { color: '#3b82f6', width: 2 },
    itemStyle: { color: '#3b82f6' }
  }]
}))

const inventoryPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { type: 'scroll', bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['40%', '70%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { formatter: '{b}' },
    data: materialNames.value.map((name, i) => ({
      value: materialQuantities.value[i] || 0,
      name
    }))
  }]
}))

const warehouseBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: warehouseNames.value, axisLabel: { rotate: 30 } },
  yAxis: { type: 'value', minInterval: 1 },
  series: [{
    type: 'bar',
    data: warehouseQuantities.value,
    barWidth: '50%',
    itemStyle: { color: '#10b981', borderRadius: [6, 6, 0, 0] }
  }]
}))

async function fetchDashboard() {
  const results = await Promise.allSettled([
    getOrderPage({ pageNum: 1, pageSize: 1 }),
    getProductPage({ pageNum: 1, pageSize: 1 }),
    getMaterialPage({ pageNum: 1, pageSize: 1 }),
    getInventoryPage({ pageNum: 1, pageSize: 1 }),
    getOrderPage({ pageNum: 1, pageSize: 1000 }),
    getWarehousePage({ pageNum: 1, pageSize: 100 }),
    getInventoryPage({ pageNum: 1, pageSize: 1000 })
  ])

  const [orderRes, productRes, materialRes, inventoryRes, allOrdersRes, whRes, allInventoryRes] = results

  if (orderRes.status === 'fulfilled' && orderRes.value?.data?.code === 200) {
    dashboard.totalOrders = orderRes.value.data.data?.total ?? 0
  }
  if (productRes.status === 'fulfilled' && productRes.value?.data?.code === 200) {
    dashboard.totalProducts = productRes.value.data.data?.total ?? 0
  }
  if (materialRes.status === 'fulfilled' && materialRes.value?.data?.code === 200) {
    dashboard.totalMaterials = materialRes.value.data.data?.total ?? 0
  }
  if (inventoryRes.status === 'fulfilled' && inventoryRes.value?.data?.code === 200) {
    dashboard.totalInventory = inventoryRes.value.data.data?.total ?? 0
  }

  if (allOrdersRes.status === 'fulfilled' && allOrdersRes.value?.data?.code === 200) {
    const orders = allOrdersRes.value.data.data?.list || []
    orderStats.totalCount = orders.length
    orderStats.pendingCount = orders.filter(o => o.orderStatus === 0).length
    orderStats.approvedCount = orders.filter(o => o.orderStatus === 1).length
    orderStats.producingCount = orders.filter(o => o.orderStatus === 2).length
    orderStats.shippedCount = orders.filter(o => o.orderStatus === 3).length
    orderStats.completedCount = orders.filter(o => o.orderStatus === 4).length
    orderStats.cancelledCount = orders.filter(o => o.orderStatus === 5).length

    const monthly = new Array(12).fill(0)
    orders.forEach(o => {
      if (o.orderDate) {
        const m = new Date(o.orderDate).getMonth()
        if (m >= 0 && m < 12) monthly[m]++
      }
    })
    orderTrendData.value = monthly
  }

  // 库存统计和物料分布 — 用全量库存数据(allInventoryRes)而非 pageSize=1
  if (allInventoryRes.status === 'fulfilled' && allInventoryRes.value?.data?.code === 200) {
    const items = allInventoryRes.value.data.data?.list || []
    invStats.totalQuantity = items.reduce((sum, i) => sum + (i.quantity || 0), 0)
    invStats.materialKindCount = allInventoryRes.value.data.data?.total || 0

    // 物料分布
    const nameMap = {}
    items.forEach(i => {
      const name = i.materialName || '未知物料'
      nameMap[name] = (nameMap[name] || 0) + (i.quantity || 0)
    })
    materialNames.value = Object.keys(nameMap).slice(0, 10)
    materialQuantities.value = materialNames.value.map(n => nameMap[n])
  }

  if (whRes.status === 'fulfilled' && whRes.value?.data?.code === 200) {
    invStats.warehouseCount = whRes.value.data.data?.total || 0
  }

  // 仓库库存分布
  if (allInventoryRes.status === 'fulfilled' && allInventoryRes.value?.data?.code === 200) {
    const items = allInventoryRes.value.data.data?.list || []
    const whMap = {}
    items.forEach(i => {
      const name = i.warehouseName || '未知仓库'
      whMap[name] = (whMap[name] || 0) + (i.quantity || 0)
    })
    warehouseNames.value = Object.keys(whMap)
    warehouseQuantities.value = warehouseNames.value.map(n => whMap[n])
  }
}

function doExport(label) {
  const typeMap = { '概览': 'overview', '订单统计': 'order', '库存统计': 'inventory' }
  const type = typeMap[label]
  if (!type) {
    ElMessage.warning('不支持的导出类型: ' + label)
    return
  }
  ElMessage.info('正在生成导出文件...')
  exportReport(type).then(res => {
    const blob = new Blob([res.data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    const now = new Date()
    link.download = `${label}_${now.getFullYear()}${String(now.getMonth() + 1).padStart(2, '0')}${String(now.getDate()).padStart(2, '0')}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(label + '导出成功')
  }).catch(() => {
    ElMessage.error(label + '导出失败')
  })
}

onMounted(async () => {
  await fetchDashboard()
  await nextTick()
  overviewBarRef.value?.resize()
  overviewPieRef.value?.resize()
})
</script>