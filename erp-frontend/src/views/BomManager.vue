<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div><h2 class="text-2xl font-bold tracking-tight">BOM管理</h2><p class="text-muted-foreground">管理产品物料清单（Bill of Materials）</p></div>
          <button @click="showAddDialog" class="justify-center rounded-md text-sm font-medium text-white h-10 px-4 py-2 bg-blue-600 hover:bg-blue-500 flex items-center gap-2"><Plus class="h-4 w-4" />新增BOM</button>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm">
          <div class="flex flex-col space-y-1.5 p-6 pb-3">
            <div class="relative max-w-sm"><Search class="absolute left-3 top-3 h-4 w-4 text-slate-400" /><input v-model="searchKeyword" @keyup.enter="doSearch" class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm pl-10" placeholder="搜索BOM编号或产品名称.."></div>
          </div>
          <div class="p-6 pt-0">
            <div class="relative w-full overflow-auto">
              <table class="w-full caption-bottom text-sm">
                <thead class="[&_tr]:border-b"><tr class="border-b"><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">BOM编号</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">产品名称</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">版本</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">状态</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">生效日期</th><th class="h-12 px-4 align-middle font-medium text-muted-foreground text-right">操作</th></tr></thead>
                <tbody class="[&_tr:last-child]:border-0">
                  <tr v-for="b in boms" :key="b.id" class="border-b transition-colors hover:bg-muted/50">
                    <td class="p-4 align-middle font-medium">{{ b.bomCode }}</td>
                    <td class="p-4 align-middle">{{ b.description || '-' }}</td>
                    <td class="p-4 align-middle">{{ b.version }}</td>
                    <td class="p-4 align-middle"><span class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold border-transparent text-white" :class="b.status===1?'bg-emerald-500':'bg-slate-500'">{{ b.status===1?'启用':'停用' }}</span></td>
                    <td class="p-4 align-middle text-sm text-slate-500">{{ b.createTime || '-' }}</td>
                    <td class="p-4 align-middle text-right">
                      <div class="flex justify-end gap-1">
                        <button @click="handleViewDetail(b)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-blue-600"><Eye class="h-4 w-4" /></button>
                        <button @click="showEditDialog(b)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-slate-600"><Pen class="h-4 w-4" /></button>
                        <button @click="doDelete(b)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-rose-600"><Trash2 class="h-4 w-4" /></button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="boms.length===0"><td colspan="6" class="p-4 text-center text-slate-400">暂无BOM数据</td></tr>
                </tbody>
              </table>
            </div>
            <div v-if="total>pageSize" class="flex items-center justify-between pt-4">
              <span class="text-sm text-slate-500">共{{ total }} 条</span>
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
    <!-- 新增/编辑弹窗 -->
    <div v-if="dialogVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="closeDialog">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-md p-6">
        <h3 class="text-lg font-semibold mb-4">{{ isEdit ? '编辑BOM' : '新增BOM' }}</h3>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">BOM编号</label><input v-model="form.bomCode" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">产品</label><select v-model.number="form.productId" class="w-full border rounded px-3 py-2 text-sm mt-1"><option :value="null" disabled>请选择产品</option><option v-for="p in productList" :key="p.id" :value="p.id">{{ p.productName }} ({{ p.productCode }})</option></select></div>
          <div><label class="text-sm font-medium">描述</label><input v-model="form.description" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">版本</label><input v-model="form.version" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">状态</label><select v-model="form.status" class="w-full border rounded px-3 py-2 text-sm mt-1"><option :value="1">启用</option><option :value="0">停用</option></select></div>
          <div><label class="text-sm font-medium">生效日期</label><input v-model="form.createTime" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">备注</label><textarea v-model="form.remark" class="w-full border rounded px-3 py-2 text-sm mt-1" rows="2"></textarea></div>
        </div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="closeDialog" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="saveBom" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500">保存</button>
        </div>
      </div>
    </div>
    <!-- 明细弹窗 -->
    <div v-if="detailDialogVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="detailDialogVisible = false">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-2xl p-6 max-h-[80vh] flex flex-col">
        <h3 class="text-lg font-semibold mb-4">物料明细 - {{ detailBomCode }}</h3>
        <div class="flex-1 overflow-auto">
          <table class="w-full caption-bottom text-sm" v-if="detailItems.length > 0">
            <thead><tr class="border-b"><th class="h-10 px-3 text-left align-middle font-medium text-muted-foreground">物料名称</th><th class="h-10 px-3 text-left align-middle font-medium text-muted-foreground">数量</th><th class="h-10 px-3 text-left align-middle font-medium text-muted-foreground">单位</th></tr></thead>
            <tbody>
              <tr v-for="(it, idx) in detailItems" :key="idx" class="border-b"><td class="p-3 align-middle">{{ it.materialName }}</td><td class="p-3 align-middle">{{ it.quantity }}</td><td class="p-3 align-middle">{{ it.unit || '-' }}</td></tr>
            </tbody>
          </table>
          <p v-else class="text-slate-400 text-center py-8">暂无物料明细</p>
        </div>
        <div class="flex justify-end mt-4 pt-3 border-t">
          <button @click="detailDialogVisible = false" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">关闭</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Eye, Pen, Trash2 } from 'lucide-vue-next'
import { getBomPage, getBomDetail, createBom, updateBom, deleteBom } from '@/api/bom'
import { getProductPage } from '@/api/product'

const boms = ref([])
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ id: null, bomCode: '', productId: null, description: '', version: '', status: 1, createTime: '', remark: '' })
const detailDialogVisible = ref(false)
const detailBomCode = ref('')
const detailItems = ref([])
const productList = ref([])

async function fetchBoms() {
  try {
    const res = await getBomPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: searchKeyword.value || undefined })
    if (res.data.code === 200 && res.data.data) { boms.value = res.data.data.list || []; total.value = res.data.data.total || 0 }
  } catch (_) {}
}

function doSearch() { pageNum.value = 1; fetchBoms() }
function goPage(p) { if (p >= 1 && p <= totalPages.value) { pageNum.value = p; fetchBoms() } }

function resetForm() { form.id = null; form.bomCode = ''; form.description = ''; form.version = ''; form.status = 1; form.createTime = ''; form.remark = '' }
function showAddDialog() { isEdit.value = false; resetForm(); dialogVisible.value = true }
function showEditDialog(b) { isEdit.value = true; Object.assign(form, { id: b.id, bomCode: b.bomCode||'', productId: b.productId, description: b.description||'', version: b.version||'', status: b.status??1, createTime: b.createTime||'', remark: b.remark||'' }); dialogVisible.value = true }
function closeDialog() { dialogVisible.value = false }

async function saveBom() {
  if (!form.bomCode.trim()) { alert('BOM编号不能为空'); return }
  try {
    const payload = { bomCode: form.bomCode, productId: form.productId, version: form.version, description: form.description, status: Number(form.status), remark: form.remark }
    const res = isEdit.value ? await updateBom({ id: form.id, ...payload }) : await createBom(payload)
    if (res.data.code === 200) { alert(isEdit.value ? '更新成功' : '创建成功'); closeDialog(); fetchBoms() }
    else { alert(res.data.message || '操作失败') }
  } catch (_) { alert('操作失败') }
}

async function handleViewDetail(b) {
  try {
    const res = await getBomDetail(b.id)
    // API returns { code:200, data:[{id,bomId,materialId,materialName,quantity,unit,remark}] }
    const payload = res.data
    const items = Array.isArray(payload) ? payload : (Array.isArray(payload?.data) ? payload.data : (Array.isArray(payload?.list) ? payload.list : []))
    if (items.length > 0 || (payload?.code === 200)) {
      detailBomCode.value = b.bomCode
      detailItems.value = items
      detailDialogVisible.value = true
    } else {
      alert(payload?.message || '获取明细失败')
    }
  } catch (_) { alert(`查看BOM ${b.bomCode} 详情失败`) }
}

async function doDelete(b) {
  if (!confirm(`确定要删除BOM "${b.bomCode}" 吗？`)) return
  try {
    const res = await deleteBom(b.id)
    if (res.data.code === 200) { alert('删除成功'); fetchBoms() }
    else { alert(res.data.message || '删除失败') }
  } catch (_) { alert('删除失败') }
}

async function loadProducts() {
  try {
    const res = await getProductPage({ pageNum: 1, pageSize: 100 })
    if (res.data.code === 200 && res.data.data) { productList.value = res.data.data.list || [] }
  } catch (_) {}
}

onMounted(() => { fetchBoms(); loadProducts() })
</script>
