<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div><h2 class="text-2xl font-bold tracking-tight">仓库管理</h2><p class="text-muted-foreground">管理所有仓库信息</p></div>
          <button @click="showAddDialog" class="justify-center rounded-md text-sm font-medium text-white h-10 px-4 py-2 bg-blue-600 hover:bg-blue-500 flex items-center gap-2"><Plus class="h-4 w-4" />新增仓库</button>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm">
          <div class="flex flex-col space-y-1.5 p-6 pb-3">
            <div class="relative max-w-sm"><Search class="absolute left-3 top-3 h-4 w-4 text-slate-400" /><input v-model="searchKeyword" @keyup.enter="doSearch" class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm pl-10" placeholder="搜索仓库名称或编号..."></div>
          </div>
          <div class="p-6 pt-0">
            <div class="relative w-full overflow-auto">
              <table class="w-full caption-bottom text-sm">
                <thead class="[&_tr]:border-b"><tr class="border-b"><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">仓库编码</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">仓库名称</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">地址</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">负责人</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">状态</th><th class="h-12 px-4 align-middle font-medium text-muted-foreground text-right">操作</th></tr></thead>
                <tbody class="[&_tr:last-child]:border-0">
                  <tr v-for="w in warehouses" :key="w.id" class="border-b transition-colors hover:bg-muted/50">
                    <td class="p-4 align-middle font-mono text-xs">{{ w.warehouseCode }}</td>
                    <td class="p-4 align-middle font-medium">{{ w.warehouseName }}</td>
                    <td class="p-4 align-middle text-sm text-slate-500">{{ w.address || '-' }}</td>
                    <td class="p-4 align-middle">{{ w.manager || '-' }}</td>
                    <td class="p-4 align-middle"><span class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold border-transparent text-white" :class="w.status===1?'bg-emerald-500':'bg-slate-500'">{{ w.status===1?'启用':'停用' }}</span></td>
                    <td class="p-4 align-middle text-right">
                      <div class="flex justify-end gap-1">
                        <button @click="showEditDialog(w)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-blue-600"><Pen class="h-4 w-4" /></button>
                        <button @click="doDelete(w)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-rose-600"><Trash2 class="h-4 w-4" /></button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="warehouses.length===0"><td colspan="6" class="p-4 text-center text-slate-400">暂无仓库数据</td></tr>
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
    <div v-if="dialogVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="closeDialog">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md p-6">
        <h3 class="text-lg font-semibold mb-4">{{ isEdit ? '编辑仓库' : '新增仓库' }}</h3>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">仓库编码</label><input v-model="form.warehouseCode" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">仓库名称</label><input v-model="form.warehouseName" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">地址</label><input v-model="form.address" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">负责人</label><input v-model="form.manager" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">状态</label><select v-model="form.status" class="w-full border rounded px-3 py-2 text-sm mt-1"><option :value="1">启用</option><option :value="0">停用</option></select></div>
        </div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="closeDialog" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="saveWarehouse" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500">保存</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Pen, Trash2 } from 'lucide-vue-next'
import { getWarehousePage, createWarehouse, updateWarehouse, deleteWarehouse } from '@/api/warehouse'

const warehouses = ref([])
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ id: null, warehouseCode: '', warehouseName: '', address: '', manager: '', status: 1, remark: '' })

async function fetchWarehouses() {
  try {
    const res = await getWarehousePage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: searchKeyword.value || undefined })
    if (res.data.code === 200 && res.data.data) { warehouses.value = res.data.data.list || []; total.value = res.data.data.total || 0 }
  } catch (_) {}
}

function doSearch() { pageNum.value = 1; fetchWarehouses() }
function goPage(p) { if (p >= 1 && p <= totalPages.value) { pageNum.value = p; fetchWarehouses() } }

function resetForm() { form.id = null; form.warehouseCode = ''; form.warehouseName = ''; form.address = ''; form.manager = ''; form.status = 1; form.remark = '' }
function showAddDialog() { isEdit.value = false; resetForm(); dialogVisible.value = true }
function showEditDialog(w) { isEdit.value = true; Object.assign(form, { id: w.id, warehouseCode: w.warehouseCode||'', warehouseName: w.warehouseName||'', address: w.address||'', manager: w.manager||'', status: w.status??1, remark: w.remark||'' }); dialogVisible.value = true }
function closeDialog() { dialogVisible.value = false }

async function saveWarehouse() {
  if (!form.warehouseCode.trim() || !form.warehouseName.trim()) { alert('仓库编码和名称不能为空'); return }
  try {
    const payload = { warehouseCode: form.warehouseCode, warehouseName: form.warehouseName, address: form.address, manager: form.manager, status: Number(form.status), remark: form.remark }
    const res = isEdit.value ? await updateWarehouse({ id: form.id, ...payload }) : await createWarehouse(payload)
    if (res.data.code === 200) { alert(isEdit.value ? '更新成功' : '创建成功'); closeDialog(); fetchWarehouses() }
    else { alert(res.data.message || '操作失败') }
  } catch (_) { alert('操作失败') }
}

async function doDelete(w) {
  if (!confirm(`确定要删除仓库 "${w.warehouseName}" (${w.warehouseCode}) 吗？`)) return
  try {
    const res = await deleteWarehouse(w.id)
    if (res.data.code === 200) { alert('删除成功'); fetchWarehouses() }
    else { alert(res.data.message || '删除失败') }
  } catch (_) { alert('删除失败') }
}

onMounted(fetchWarehouses)
</script>
