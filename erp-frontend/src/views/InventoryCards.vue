<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div><h2 class="text-2xl font-bold tracking-tight">库存管理</h2><p class="text-muted-foreground">查看和管理各仓库库存情况</p></div>
          <div class="flex gap-2">
            <button @click="showInboundDialog()" class="justify-center rounded-md text-sm font-medium text-white h-10 px-4 py-2 bg-emerald-600 hover:bg-emerald-500 flex items-center gap-2"><ArrowDownToLine class="h-4 w-4" />入库</button>
            <button @click="showOutboundDialog()" class="justify-center rounded-md text-sm font-medium text-white h-10 px-4 py-2 bg-rose-600 hover:bg-rose-500 flex items-center gap-2"><ArrowUpFromLine class="h-4 w-4" />出库</button>
          </div>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
          <div class="flex items-center gap-3 mb-4">
            <div class="relative flex-1 max-w-sm"><Search class="absolute left-3 top-3 h-4 w-4 text-slate-400" /><input v-model="searchKeyword" @keyup.enter="doSearch" class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm pl-10" placeholder="搜索物料编码或名称..."></div>
          </div>
          <div class="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
            <div v-for="inv in inventory" :key="inv.id" class="rounded-lg border text-card-foreground shadow-sm p-4 hover:shadow-md transition-all"
              :class="(inv.quantity||0) < (inv.safetyStock||0) ? 'border-rose-400 bg-rose-50/40' : 'border-emerald-300 bg-emerald-50/30 bg-card'">
              <div class="flex items-start justify-between mb-3">
                <div>
                  <h3 class="font-semibold">{{ inv.materialName || inv.materialCode || '--' }}</h3>
                  <p class="text-xs text-slate-400 font-mono mt-0.5">{{ inv.materialCode || '-' }}</p>
                </div>
                <span class="inline-flex items-center rounded-full border px-2 py-0.5 text-xs font-semibold border-transparent text-white" :class="(inv.quantity||0) < (inv.safetyStock||0) ? 'bg-rose-500' : 'bg-emerald-500'">
                  {{ (inv.quantity||0) < (inv.safetyStock||0) ? '库存不足' : '库存充足' }}
                </span>
              </div>
              <div class="grid grid-cols-2 gap-3 text-sm">
                <div><span class="text-slate-400 block text-xs">库存数量</span><span class="font-bold text-lg tabular-nums">{{ inv.quantity || 0 }} {{ inv.materialUnit || '' }}</span></div>
                <div><span class="text-slate-400 block text-xs">库存预警值</span><span class="font-bold text-lg tabular-nums">{{ inv.safetyStock || 0 }} {{ inv.materialUnit || '' }}</span></div>
                <div><span class="text-slate-400 block text-xs">锁定数量</span><span class="font-bold text-lg tabular-nums">{{ inv.lockedQuantity || 0 }} {{ inv.materialUnit || '' }}</span></div>
                <div><span class="text-slate-400 block text-xs">仓库</span><span class="font-medium">{{ inv.warehouseName || '-' }}</span></div>
              </div>
              <div class="flex gap-2 mt-4">
                <button @click="showInboundDialog(inv)" class="flex-1 rounded border px-3 py-1.5 text-xs text-emerald-600 hover:bg-emerald-50">入库</button>
                <button @click="showOutboundDialog(inv)" class="flex-1 rounded border px-3 py-1.5 text-xs text-rose-600 hover:bg-rose-50">出库</button>
              </div>
            </div>
          </div>
          <div v-if="inventory.length===0" class="text-center py-8"><p class="text-slate-400 mb-2">暂无库存数据</p><p class="text-xs text-slate-300">请先完成入库操作以添加库存记录</p></div>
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

    <!-- 入库弹窗 -->
    <div v-if="inboundVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="inboundVisible=false">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md p-6">
        <h3 class="text-lg font-semibold mb-4">入库操作</h3>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">仓库</label>
            <select v-model.number="inboundForm.warehouseId" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option :value="null" disabled>请选择仓库</option>
              <option v-for="w in warehouseList" :key="w.id" :value="w.id">{{ w.warehouseName }} ({{ w.warehouseCode }})</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">物料</label>
            <select v-model.number="inboundForm.materialId" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option :value="null" disabled>请选择物料</option>
              <option v-for="m in materialList" :key="m.id" :value="m.id">{{ m.materialName }} ({{ m.materialCode }})</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">数量</label><input v-model.number="inboundForm.quantity" type="number" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">操作人</label>
            <select v-model="inboundForm.operator" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option value="">请选择操作人</option>
              <option v-for="u in userList" :key="u.id" :value="u.realName || u.username">{{ u.realName || u.username }}</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">备注</label><input v-model="inboundForm.remark" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
        </div>
        <div v-if="inboundError" class="mt-3 text-sm text-rose-600">{{ inboundError }}</div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="inboundVisible=false" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="submitInbound" :disabled="inboundLoading" class="px-4 py-2 bg-emerald-600 text-white rounded text-sm hover:bg-emerald-500 disabled:opacity-50">{{ inboundLoading ? '提交中...' : '确认入库' }}</button>
        </div>
      </div>
    </div>
    <!-- 出库弹窗 -->
    <div v-if="outboundVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="outboundVisible=false">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md p-6">
        <h3 class="text-lg font-semibold mb-4">出库操作</h3>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">仓库</label>
            <select v-model.number="outboundForm.warehouseId" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option :value="null" disabled>请选择仓库</option>
              <option v-for="w in warehouseList" :key="w.id" :value="w.id">{{ w.warehouseName }} ({{ w.warehouseCode }})</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">物料</label>
            <select v-model.number="outboundForm.materialId" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option :value="null" disabled>请选择物料</option>
              <option v-for="m in materialList" :key="m.id" :value="m.id">{{ m.materialName }} ({{ m.materialCode }})</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">数量</label><input v-model.number="outboundForm.quantity" type="number" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">操作人</label>
            <select v-model="outboundForm.operator" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option value="">请选择操作人</option>
              <option v-for="u in userList" :key="u.id" :value="u.realName || u.username">{{ u.realName || u.username }}</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">备注</label><input v-model="outboundForm.remark" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
        </div>
        <div v-if="outboundError" class="mt-3 text-sm text-rose-600">{{ outboundError }}</div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="outboundVisible=false" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="submitOutbound" :disabled="outboundLoading" class="px-4 py-2 bg-rose-600 text-white rounded text-sm hover:bg-rose-500 disabled:opacity-50">{{ outboundLoading ? '提交中...' : '确认出库' }}</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ArrowDownToLine, ArrowUpFromLine, Search } from 'lucide-vue-next'
import { getInventoryPage, inbound, outbound } from '@/api/inventory'
import { getWarehouseEnabled } from '@/api/warehouse'
import { getMaterialPage } from '@/api/material'
import { getUserPage } from '@/api/user'

const inventory = ref([])
const warehouseList = ref([])
const materialList = ref([])
const userList = ref([])
const inboundVisible = ref(false)
const outboundVisible = ref(false)
const inboundLoading = ref(false)
const outboundLoading = ref(false)
const inboundError = ref('')
const outboundError = ref('')
const inboundForm = reactive({ warehouseId: null, materialId: null, quantity: 0, operator: '', remark: '' })
const outboundForm = reactive({ warehouseId: null, materialId: null, quantity: 0, operator: '', remark: '' })
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(9)
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)

async function fetchInventory() {
  try {
    const res = await getInventoryPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: searchKeyword.value || undefined })
    if (res.data.code === 200 && res.data.data) { inventory.value = res.data.data.list || []; total.value = res.data.data.total || 0 }
  } catch (_) {}
}

async function loadDropdowns() {
  try {
    const [wRes, mRes, uRes] = await Promise.all([
      getWarehouseEnabled(),
      getMaterialPage({ pageNum: 1, pageSize: 1000 }),
      getUserPage({ pageNum: 1, pageSize: 100 })
    ])
    if (wRes.data.code === 200) warehouseList.value = wRes.data.data || []
    if (mRes.data.code === 200 && mRes.data.data) materialList.value = mRes.data.data.list || []
    if (uRes.data.code === 200 && uRes.data.data) userList.value = uRes.data.data.list || []
  } catch (_) {}
}

function doSearch() { pageNum.value = 1; fetchInventory() }
function goPage(p) { if (p >= 1 && p <= totalPages.value) { pageNum.value = p; fetchInventory() } }

function showInboundDialog(inv) {
  inboundError.value = ''
  if (inv) {
    inboundForm.warehouseId = inv.warehouseId || null
    inboundForm.materialId = inv.materialId || null
  } else {
    inboundForm.warehouseId = null
    inboundForm.materialId = null
  }
  inboundForm.quantity = 0
  inboundForm.operator = ''
  inboundForm.remark = ''
  inboundVisible.value = true
}
function showOutboundDialog(inv) {
  outboundError.value = ''
  if (inv) {
    outboundForm.warehouseId = inv.warehouseId || null
    outboundForm.materialId = inv.materialId || null
  } else {
    outboundForm.warehouseId = null
    outboundForm.materialId = null
  }
  outboundForm.quantity = 0
  outboundForm.operator = ''
  outboundForm.remark = ''
  outboundVisible.value = true
}
async function submitInbound() {
  inboundError.value = ''
  if (!inboundForm.warehouseId || !inboundForm.materialId || inboundForm.quantity <= 0) {
    inboundError.value = '请选择仓库、物料并填写有效数量'
    return
  }
  inboundLoading.value = true
  try {
    const res = await inbound({
      warehouseId: inboundForm.warehouseId,
      materialId: inboundForm.materialId,
      quantity: inboundForm.quantity,
      operator: inboundForm.operator || undefined,
      remark: inboundForm.remark || undefined
    })
    if (res.data.code === 200) {
      inboundVisible.value = false
      fetchInventory()
    } else {
      inboundError.value = res.data.message || '入库失败'
    }
  } catch (e) {
    inboundError.value = e.response?.data?.message || e.message || '入库请求失败'
  } finally {
    inboundLoading.value = false
  }
}
async function submitOutbound() {
  outboundError.value = ''
  if (!outboundForm.warehouseId || !outboundForm.materialId || outboundForm.quantity <= 0) {
    outboundError.value = '请选择仓库、物料并填写有效数量'
    return
  }
  outboundLoading.value = true
  try {
    const res = await outbound({
      warehouseId: outboundForm.warehouseId,
      materialId: outboundForm.materialId,
      quantity: outboundForm.quantity,
      operator: outboundForm.operator || undefined,
      remark: outboundForm.remark || undefined
    })
    if (res.data.code === 200) {
      outboundVisible.value = false
      fetchInventory()
    } else {
      outboundError.value = res.data.message || '出库失败'
    }
  } catch (e) {
    outboundError.value = e.response?.data?.message || e.message || '出库请求失败'
  } finally {
    outboundLoading.value = false
  }
}

onMounted(() => { fetchInventory(); loadDropdowns() })
</script>
