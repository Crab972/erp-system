<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div><h2 class="text-2xl font-bold tracking-tight">订单管理</h2><p class="text-muted-foreground">处理客户订单、跟踪生产进度与发货状态</p></div>
          <button @click="handleCreateOrder" class="justify-center rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50 text-primary-foreground h-10 px-4 py-2 bg-blue-600 hover:bg-blue-500 flex items-center gap-2"><Plus class="h-4 w-4" />创建新订单</button>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm">
          <div class="flex flex-col space-y-1.5 p-6 pb-3">
            <div class="flex flex-wrap items-center gap-3">
              <div class="relative flex-1 max-w-sm"><Search class="absolute left-3 top-3 h-4 w-4 text-slate-400" /><input v-model="searchKeyword" @keyup.enter="doSearch" class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 pl-10" placeholder="搜索订单号或客户名称..."></div>
              <select v-model="filterStatus" @change="doSearch" class="h-10 rounded-md border border-input bg-background px-3 py-2 text-sm focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring">
                <option value="">全部状态</option>
                <option value="0">待审核</option><option value="1">已审核</option><option value="2">生产中</option><option value="3">已发货</option><option value="4">已完成</option><option value="5">已取消</option>
              </select>
            </div>
          </div>
          <div class="p-6 pt-0">
            <div class="relative w-full overflow-auto">
              <table class="w-full caption-bottom text-sm">
                <thead class="[&_tr]:border-b"><tr class="border-b"><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">订单号</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">客户名称</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">订单日期</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">总金额</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">状态</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">备注</th><th class="h-12 px-4 align-middle font-medium text-muted-foreground text-right">操作</th></tr></thead>
                <tbody class="[&_tr:last-child]:border-0">
                  <tr v-for="o in orders" :key="o.id" class="border-b transition-colors hover:bg-muted/50">
                    <td class="p-4 align-middle font-medium">{{ o.orderNo }}</td>
                    <td class="p-4 align-middle">{{ customerNames[o.customerId] || '客户#' + o.customerId }}</td>
                    <td class="p-4 align-middle">{{ o.orderDate || '-' }}</td>
                    <td class="p-4 align-middle font-bold">&yen;{{ o.totalAmount }}</td>
                    <td class="p-4 align-middle">
                      <span class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold border-transparent text-white" :class="statusClass(o.orderStatus)">{{ statusLabel(o.orderStatus) }}</span>
                    </td>
                    <td class="p-4 align-middle text-slate-500 text-xs truncate max-w-[150px]">{{ o.remark || '-' }}</td>
                    <td class="p-4 align-middle text-right">
                      <div class="flex justify-end gap-1">
                        <button @click="handleViewDetail(o)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-blue-600" title="详情"><Eye class="h-4 w-4" /></button>
                        <button v-if="o.orderStatus===0" @click="updateStatus(o,1)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-emerald-600" title="审核通过"><CircleCheckBig class="h-4 w-4" /></button>
                        <button v-if="o.orderStatus===1" @click="updateStatus(o,2)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-purple-500" title="开始生产"><Play class="h-4 w-4" /></button>
                        <button v-if="o.orderStatus===2" @click="updateStatus(o,3)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-blue-500" title="发货"><Truck class="h-4 w-4" /></button>
                        <button v-if="o.orderStatus===3" @click="updateStatus(o,4)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-emerald-500" title="确认收货"><PackageCheck class="h-4 w-4" /></button>
                        <button v-if="o.orderStatus!==5&&o.orderStatus!==4" @click="cancelOrder(o)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-rose-500" title="取消订单"><CircleX class="h-4 w-4" /></button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="orders.length===0"><td colspan="7" class="p-4 text-center text-slate-400">暂无订单数据</td></tr>
                </tbody>
              </table>
            </div>
            <div v-if="total>pageSize" class="flex items-center justify-between pt-4">
              <span class="text-sm text-slate-500">共 {{ total }} 条</span>
              <div class="flex gap-2">
                <button @click="goPage(pageNum-1)" :disabled="pageNum<=1" class="px-3 py-1 rounded border text-sm hover:bg-slate-100 disabled:opacity-30">上一页</button>
                <span class="px-3 py-1 text-sm">{{ pageNum }} / {{ totalPages }}</span>
                <button @click="goPage(pageNum+1)" :disabled="pageNum>=totalPages" class="px-3 py-1 rounded border text-sm hover:bg-slate-100 disabled:opacity-30">下一页</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 新增订单弹窗 -->
    <div v-if="dialogVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="closeDialog">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md p-6">
        <h3 class="text-lg font-semibold mb-4">新增订单</h3>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">客户</label><select v-model.number="form.customerId" class="w-full border rounded px-3 py-2 text-sm mt-1"><option :value="null" disabled>请选择客户</option><option v-for="c in customerList" :key="c.id" :value="c.id">{{ c.customerName }}</option></select></div>
          <div><label class="text-sm font-medium">订单日期</label><input v-model="form.orderDate" type="date" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">交付日期</label><input v-model="form.deliveryDate" type="date" class="w-full border rounded px-3 py-2 text-sm mt-1"><p v-if="dateError" class="text-red-500 text-xs mt-1">{{ dateError }}</p></div>
          <div><label class="text-sm font-medium">备注</label><textarea v-model="form.remark" class="w-full border rounded px-3 py-2 text-sm mt-1" rows="2"></textarea></div>
          <div><label class="text-sm font-medium">产品明细</label><div class="border rounded p-3 space-y-2">
            <!-- 表头 -->
            <div class="flex gap-2 text-xs font-medium text-slate-500 pb-1 border-b border-slate-100">
              <span class="flex-1">产品名称</span>
              <span class="w-20">数量</span>
              <span class="w-24">单价</span>
              <span class="w-16 text-center">操作</span>
            </div>
            <div v-for="(item, idx) in form.productItems" :key="idx" class="flex gap-2 items-center">
              <select v-model.number="item.productId" @change="onProductSelect(idx)" class="flex-1 border rounded px-2 py-1 text-sm"><option :value="null" disabled>请选择产品</option><option v-for="p in productList" :key="p.id" :value="p.id">{{ p.productName }}</option></select>
              <input v-model.number="item.quantity" type="number" placeholder="数量" class="w-20 border rounded px-2 py-1 text-sm">
              <input v-model.number="item.unitPrice" type="number" step="0.01" placeholder="自动填充" class="w-24 border rounded px-2 py-1 text-sm" @input="clearPriceWarning">
              <button @click="removeProductItem(idx)" class="w-16 text-rose-500 text-xs hover:text-rose-700 text-center">移除</button>
            </div>
            <p v-if="priceWarning" class="text-amber-600 text-xs mt-1">{{ priceWarning }}</p>
            <button @click="addProductItem" class="text-blue-600 text-xs mt-1 hover:text-blue-800">+ 添加产品</button>
          </div></div>
        </div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="closeDialog" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="saveOrder" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500">保存</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Search, Eye, CircleCheckBig, CircleX, Truck, PackageCheck, Play } from 'lucide-vue-next'
import { getOrderPage, getOrderDetail, updateOrderStatus, createOrder } from '@/api/order'
import { getCustomerPage } from '@/api/customer'
import { getProductPage } from '@/api/product'

const router = useRouter()
const orders = ref([])
const customerNames = ref({})
const searchKeyword = ref('')
const filterStatus = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const customerList = ref([])
const productList = ref([])
const isEdit = ref(false)
const priceWarning = ref('')
const form = reactive({ id: null, customerId: null, orderDate: '', deliveryDate: '', remark: '', productItems: [] })
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
const dateError = computed(() => {
  if (form.orderDate && form.deliveryDate && form.deliveryDate < form.orderDate) {
    return '交付日期不能早于订单日期'
  }
  return ''
})

const statusMap = { 0: { label: '待审核', cls: 'bg-amber-500' }, 1: { label: '已审核', cls: 'bg-blue-500' }, 2: { label: '生产中', cls: 'bg-purple-500' }, 3: { label: '已发货', cls: 'bg-cyan-500' }, 4: { label: '已完成', cls: 'bg-emerald-500' }, 5: { label: '已取消', cls: 'bg-slate-500' } }
function statusClass(s) { return statusMap[s]?.cls || 'bg-slate-500' }
function statusLabel(s) { return statusMap[s]?.label || s }

async function fetchOrders() {
  try {
    const res = await getOrderPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: searchKeyword.value || undefined, orderStatus: filterStatus.value || undefined })
    if (res.data.code === 200 && res.data.data) {
      orders.value = res.data.data.list || []
      total.value = res.data.data.total || 0
    }
  } catch (_) {}
}

function doSearch() { pageNum.value = 1; fetchOrders() }
function goPage(p) { if (p >= 1 && p <= totalPages.value) { pageNum.value = p; fetchOrders() } }

function handleCreateOrder() { isEdit.value = false; resetForm(); dialogVisible.value = true }

async function handleViewDetail(o) {
  try {
    const res = await getOrderDetail(o.id)
    if (res.data.code === 200) {
      const d = res.data.data
      let msg = `订单号: ${d.orderNo}\n客户: ${customerNames[d.customerId] || '客户#' + d.customerId}\n金额: ¥${d.totalAmount}\n状态: ${d.orderStatus}`
      if (d.details) msg += `\n明细项: ${d.details.length} 条`
      alert(msg)
    }
  } catch (_) { alert(`查看订单 ${o.orderNo} 详情失败`) }
}

async function updateStatus(o, status) {
  try {
    const res = await updateOrderStatus({ id: o.id, orderStatus: status })
    if (res.data.code === 200) { alert(`订单 ${o.orderNo} 状态已更新为 ${statusLabel(status)}`); fetchOrders() }
    else { alert(res.data.message || '操作失败') }
  } catch (_) { alert('操作失败') }
}

async function cancelOrder(o) {
  if (!confirm(`确定要取消订单 ${o.orderNo} 吗？`)) return
  await updateStatus(o, 5)
}

function resetForm() { form.id = null; form.customerId = null; form.orderDate = ''; form.deliveryDate = ''; form.remark = ''; form.productItems = [] }
function addProductItem() { form.productItems.push({ productId: null, quantity: 1, unitPrice: 0 }) }
function onProductSelect(idx) { const item = form.productItems[idx]; if (!item) return; const p = productList.value.find(p => p.id === item.productId); if (p) { item.quantity = item.quantity || 1; if (!p.defaultPrice || p.defaultPrice <= 0) { item.unitPrice = 0; priceWarning.value = `产品「${p.productName}」未设置有效单价，请手动输入` } else { item.unitPrice = p.defaultPrice; priceWarning.value = '' } } }
function removeProductItem(idx) { form.productItems.splice(idx, 1) }
function closeDialog() { dialogVisible.value = false; priceWarning.value = '' }
function clearPriceWarning() { priceWarning.value = '' }

async function saveOrder() {
  if (!form.customerId) { alert('请选择客户'); return }
  if (form.orderDate && form.deliveryDate && form.deliveryDate < form.orderDate) { alert('交付日期不能早于订单日期'); return }
  for (let idx = 0; idx < form.productItems.length; idx++) {
    const item = form.productItems[idx]
    if (!item.productId) continue
    const p = productList.value.find(p => p.id === item.productId)
    const productName = p ? p.productName : `第${idx+1}行`
    if (!item.quantity || item.quantity <= 0) { alert(`产品「${productName}」数量必须大于0`); return }
    if (item.unitPrice === null || item.unitPrice === undefined || item.unitPrice === '' || Number(item.unitPrice) <= 0) {
      alert(`产品「${productName}」单价无效，请输入大于0的有效单价`)
      return
    }
  }
  try {
    const totalAmount = form.productItems
      .filter(it => it.productId)
      .reduce((sum, it) => sum + ((Number(it.quantity)||0)*(Number(it.unitPrice)||0)), 0)
    const items = form.productItems.filter(it => it.productId).map(it => ({
      productId: it.productId,
      quantity: Number(it.quantity) || 1,
      unitPrice: Number(it.unitPrice) || 0,
      totalPrice: (Number(it.quantity) || 1) * (Number(it.unitPrice) || 0)
    }))
    const payload = { customerId: form.customerId, orderDate: form.orderDate || undefined, deliveryDate: form.deliveryDate || undefined, remark: form.remark || undefined, totalAmount, productItems: items }
    const res = await createOrder(payload)
    if (res.data.code === 200) { alert('创建成功'); closeDialog(); fetchOrders() }
    else { alert(res.data.message || '创建失败') }
  } catch (error) { alert(error.response?.data?.msg || error.message || '创建失败') }
}

async function loadCustomerList() {
  try {
    const res = await getCustomerPage({ pageNum: 1, pageSize: 100 })
    if (res.data.code === 200 && res.data.data) {
      customerList.value = res.data.data.list || []
      const map = {}
      customerList.value.forEach(c => { map[c.id] = c.customerName })
      customerNames.value = map
    }
  } catch (_) {}
}

async function loadProducts() { try { const res = await getProductPage({ pageNum: 1, pageSize: 200 }); if (res.data.code === 200 && res.data.data) { productList.value = res.data.data.list || [] } } catch (_) {} }

onMounted(async () => { await Promise.all([loadCustomerList(), loadProducts()]); fetchOrders() })
</script>
