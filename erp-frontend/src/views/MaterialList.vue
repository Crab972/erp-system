<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div><h2 class="text-2xl font-bold tracking-tight">物料管理</h2><p class="text-muted-foreground">管理所有原材料、零部件等物料信息</p></div>
          <button @click="showAddDialog" class="justify-center rounded-md text-sm font-medium text-white h-10 px-4 py-2 bg-blue-600 hover:bg-blue-500 flex items-center gap-2"><Plus class="h-4 w-4" />新增物料</button>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm">
          <div class="flex flex-col space-y-1.5 p-6 pb-3">
            <div class="relative max-w-sm"><Search class="absolute left-3 top-3 h-4 w-4 text-slate-400" /><input v-model="searchKeyword" @keyup.enter="doSearch" class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm pl-10" placeholder="搜索物料名称或编码..."></div>
          </div>
          <div class="p-6 pt-0">
            <div class="relative w-full overflow-auto">
              <table class="w-full caption-bottom text-sm">
                <thead class="[&_tr]:border-b"><tr class="border-b"><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">物料编码</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">物料名称</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">规格</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">单位</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">分类</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">单价</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">安全库存</th><th class="h-12 px-4 align-middle font-medium text-muted-foreground text-right">操作</th></tr></thead>
                <tbody class="[&_tr:last-child]:border-0">
                  <tr v-for="m in materials" :key="m.id" class="border-b transition-colors hover:bg-muted/50">
                    <td class="p-4 align-middle font-mono text-xs">{{ m.materialCode }}</td>
                    <td class="p-4 align-middle font-medium">{{ m.materialName }}</td>
                    <td class="p-4 align-middle text-sm text-slate-500">{{ m.specification || '-' }}</td>
                    <td class="p-4 align-middle text-sm">{{ m.unit || '-' }}</td>
                    <td class="p-4 align-middle text-sm">{{ m.category || '-' }}</td>
                    <td class="p-4 align-middle">&yen;{{ m.unitPrice }}</td>
                    <td class="p-4 align-middle">{{ m.safetyStock }}</td>
                    <td class="p-4 align-middle text-right">
                      <div class="flex justify-end gap-1">
                        <button @click="showEditDialog(m)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-blue-600"><Pen class="h-4 w-4" /></button>
                        <button @click="doDelete(m)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-rose-600"><Trash2 class="h-4 w-4" /></button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="materials.length===0"><td colspan="8" class="p-4 text-center text-slate-400">暂无物料数据</td></tr>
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
        <h3 class="text-lg font-semibold mb-4">{{ isEdit ? '编辑物料' : '新增物料' }}</h3>
        <div class="space-y-3">
          <div class="flex gap-2 items-end">
            <div class="flex-1"><label class="text-sm font-medium">物料编码</label><input v-model="form.materialCode" class="w-full border rounded px-3 py-2 text-sm mt-1 font-mono" placeholder="输入编码或留空自动生成"></div>
            <button v-if="!isEdit" @click="generateCode" class="h-[38px] px-3 border rounded text-xs text-slate-500 hover:bg-slate-50 mb-[2px]" title="自动生成编码">自动生成</button>
          </div>
          <div><label class="text-sm font-medium">物料名称</label><input v-model="form.materialName" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="请输入物料名称"></div>
          <div class="grid grid-cols-2 gap-3">
            <div><label class="text-sm font-medium">规格</label><input v-model="form.specification" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="如 10mm x 2m"></div>
            <div><label class="text-sm font-medium">单位</label><input v-model="form.unit" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="如 个、米、kg"></div>
          </div>
          <div><label class="text-sm font-medium">分类</label>
            <select v-model="form.category" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option value="">无分类</option>
              <option v-for="c in categoryList" :key="c.id" :value="c.categoryName">{{ c.categoryName }}</option>
            </select>
          </div>
          <div class="grid grid-cols-2 gap-3">
            <div><label class="text-sm font-medium">单价</label><input v-model="form.unitPrice" type="number" step="0.01" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="0.00"></div>
            <div><label class="text-sm font-medium">安全库存</label><input v-model="form.safetyStock" type="number" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="0"></div>
          </div>
          <div><label class="text-sm font-medium">描述</label><textarea v-model="form.description" class="w-full border rounded px-3 py-2 text-sm mt-1" rows="2" placeholder="物料描述（选填）"></textarea></div>
        </div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="closeDialog" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="saveMaterial" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500">保存</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Pen, Trash2 } from 'lucide-vue-next'
import { getMaterialPage, createMaterial, updateMaterial, deleteMaterial } from '@/api/material'
import { getCategoryTree } from '@/api/category'

const materials = ref([])
const categoryList = ref([])
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ id: null, materialCode: '', materialName: '', specification: '', unit: '', unitPrice: '', safetyStock: 0, category: '', description: '', status: 1 })

function flattenCategories(nodes, result = []) {
  for (const node of nodes) {
    result.push(node)
    if (node.children && node.children.length) flattenCategories(node.children, result)
  }
  return result
}

async function fetchMaterials() {
  try {
    const res = await getMaterialPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: searchKeyword.value || undefined })
    if (res.data.code === 200 && res.data.data) { materials.value = res.data.data.list || []; total.value = res.data.data.total || 0 }
  } catch (_) {}
}

async function loadCategories() {
  try {
    const res = await getCategoryTree()
    if (res.data.code === 200 && res.data.data) {
      categoryList.value = flattenCategories(res.data.data)
    }
  } catch (_) {}
}

function doSearch() { pageNum.value = 1; fetchMaterials() }
function goPage(p) { if (p >= 1 && p <= totalPages.value) { pageNum.value = p; fetchMaterials() } }

function generateCode() {
  const now = new Date()
  const y = now.getFullYear()
  const m = String(now.getMonth() + 1).padStart(2, '0')
  const d = String(now.getDate()).padStart(2, '0')
  const seq = String(Math.floor(Math.random() * 900) + 100)
  form.materialCode = `MAT-${y}${m}${d}-${seq}`
}

function resetForm() { form.id = null; form.materialCode = ''; form.materialName = ''; form.specification = ''; form.unit = ''; form.unitPrice = ''; form.safetyStock = 0; form.category = ''; form.description = ''; form.status = 1 }
function showAddDialog() { isEdit.value = false; resetForm(); dialogVisible.value = true }
function showEditDialog(m) { isEdit.value = true; Object.assign(form, { id: m.id, materialCode: m.materialCode||'', materialName: m.materialName||'', specification: m.specification||'', unit: m.unit||'', unitPrice: m.unitPrice||'', safetyStock: m.safetyStock||0, category: m.category||'', description: m.description||'', status: m.status??1 }); dialogVisible.value = true }
function closeDialog() { dialogVisible.value = false }

async function saveMaterial() {
  if (!form.materialCode.trim()) { form.materialCode = ''; generateCode() }
  if (!form.materialCode.trim() || !form.materialName.trim()) { alert('物料编码和名称不能为空'); return }
  try {
    const payload = { materialCode: form.materialCode, materialName: form.materialName, specification: form.specification, unit: form.unit, unitPrice: form.unitPrice ? Number(form.unitPrice) : 0, safetyStock: Number(form.safetyStock), category: form.category, description: form.description, status: Number(form.status) }
    const res = isEdit.value ? await updateMaterial({ id: form.id, ...payload }) : await createMaterial(payload)
    if (res.data.code === 200) { alert(isEdit.value ? '更新成功' : '创建成功'); closeDialog(); fetchMaterials() }
    else { alert(res.data.message || '操作失败') }
  } catch (_) { alert('操作失败') }
}

async function doDelete(m) {
  if (!confirm(`确定要删除物料 "${m.materialName}" (${m.materialCode}) 吗？`)) return
  try {
    const res = await deleteMaterial(m.id)
    if (res.data.code === 200) { alert('删除成功'); fetchMaterials() }
    else { alert(res.data.message || '删除失败') }
  } catch (_) { alert('删除失败') }
}

onMounted(() => { fetchMaterials(); loadCategories() })
</script>
