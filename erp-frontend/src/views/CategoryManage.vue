<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 class="text-2xl font-bold tracking-tight">产品分类管理</h2>
            <p class="text-muted-foreground">维护产品分类树结构，查看各分类下的产品数量</p>
          </div>
          <div class="flex gap-2">
            <button @click="expandAll" class="justify-center rounded-md text-sm font-medium h-9 px-3 py-1 border bg-white hover:bg-slate-50 flex items-center gap-1.5">
              <ChevronsDownUp class="h-4 w-4" />展开全部
            </button>
            <button @click="collapseAll" class="justify-center rounded-md text-sm font-medium h-9 px-3 py-1 border bg-white hover:bg-slate-50 flex items-center gap-1.5">
              <ChevronsUpDown class="h-4 w-4" />折叠全部
            </button>
            <button @click="showAddDialog(null)" class="justify-center rounded-md text-sm font-medium text-white h-9 px-4 py-1 bg-blue-600 hover:bg-blue-500 flex items-center gap-2">
              <Plus class="h-4 w-4" />新增顶级分类
            </button>
          </div>
        </div>

        <!-- 统计概览卡片 -->
        <div class="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div class="rounded-lg border bg-white p-4 shadow-sm">
            <div class="text-sm text-slate-500">顶级分类</div>
            <div class="text-2xl font-bold text-slate-800 mt-1">{{ tree.length }}</div>
          </div>
          <div class="rounded-lg border bg-white p-4 shadow-sm">
            <div class="text-sm text-slate-500">全部分类</div>
            <div class="text-2xl font-bold text-slate-800 mt-1">{{ totalCategoryCount }}</div>
          </div>
          <div class="rounded-lg border bg-white p-4 shadow-sm">
            <div class="text-sm text-slate-500">涉及产品</div>
            <div class="text-2xl font-bold text-blue-600 mt-1">{{ totalProductCount }}</div>
          </div>
        </div>

        <!-- 树形分类列表 -->
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
          <div v-if="tree.length===0" class="text-center text-slate-400 py-12">
            <FolderTree class="h-12 w-12 mx-auto mb-3 text-slate-300" />
            <p>暂无分类数据</p>
            <p class="text-xs mt-1">点击"新增顶级分类"开始创建</p>
          </div>

          <div v-else class="space-y-1">
            <template v-for="node in tree" :key="node.id">
              <div class="rounded-lg border bg-white hover:shadow-sm transition-shadow">
                <!-- 顶级分类行 -->
                <div class="flex items-center gap-2 p-3 cursor-pointer" @click="toggleExpand(node.id)">
                  <button class="text-slate-400 hover:text-slate-700 flex-shrink-0">
                    <ChevronRight class="h-4 w-4 transition-transform" :class="{ 'rotate-90': expanded[node.id] }" />
                  </button>
                  <div class="flex-1 min-w-0">
                    <div class="flex items-center gap-2">
                      <span class="font-semibold text-slate-800 truncate">{{ node.categoryName }}</span>
                      <span v-if="node.categoryCode" class="text-xs text-slate-400 font-mono">{{ node.categoryCode }}</span>
                      <span class="inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium"
                        :class="node.status===0?'bg-slate-100 text-slate-500':'bg-emerald-100 text-emerald-700'">
                        {{ node.status===0?'停用':'启用' }}
                      </span>
                    </div>
                    <div class="flex items-center gap-3 mt-0.5 text-xs text-slate-400">
                      <span>排序: {{ node.sortOrder }}</span>
                      <span v-if="node.children && node.children.length" class="text-blue-500">
                        {{ node.children.length }} 个子分类
                      </span>
                    </div>
                  </div>
                  <span class="inline-flex items-center gap-1 rounded-full bg-blue-50 px-2.5 py-1 text-xs font-semibold text-blue-700 flex-shrink-0">
                    <Package class="h-3 w-3" />{{ node.productCount ?? 0 }}
                  </span>
                  <div class="flex items-center gap-1 ml-2 flex-shrink-0" @click.stop>
                    <button @click="showAddDialog(node)" title="添加子分类" class="inline-flex items-center justify-center rounded-md text-sm hover:bg-blue-50 h-7 w-7 text-blue-600">
                      <Plus class="h-3.5 w-3.5" />
                    </button>
                    <button @click="showEditDialog(node)" title="编辑" class="inline-flex items-center justify-center rounded-md text-sm hover:bg-slate-100 h-7 w-7 text-slate-600">
                      <Pen class="h-3.5 w-3.5" />
                    </button>
                    <button @click="doDelete(node)" title="删除" class="inline-flex items-center justify-center rounded-md text-sm hover:bg-rose-50 h-7 w-7 text-rose-500">
                      <Trash2 class="h-3.5 w-3.5" />
                    </button>
                  </div>
                </div>

                <!-- 子分类列表 -->
                <div v-if="node.children && node.children.length && expanded[node.id]" class="border-t border-slate-100 bg-slate-50/50 rounded-b-lg divide-y divide-slate-100">
                  <div v-for="child in node.children" :key="child.id" class="flex items-center gap-2 px-3 py-2.5 pl-10 hover:bg-white/80 transition-colors">
                    <div class="w-4 flex-shrink-0"></div>
                    <div class="flex-1 min-w-0">
                      <div class="flex items-center gap-2">
                        <span class="font-medium text-slate-700 truncate">{{ child.categoryName }}</span>
                        <span v-if="child.categoryCode" class="text-xs text-slate-400 font-mono">{{ child.categoryCode }}</span>
                      </div>
                      <div class="text-xs text-slate-400">排序: {{ child.sortOrder }}</div>
                    </div>
                    <span class="inline-flex items-center gap-1 rounded-full bg-blue-50 px-2 py-0.5 text-xs font-semibold text-blue-700 flex-shrink-0">
                      <Package class="h-3 w-3" />{{ child.productCount ?? 0 }}
                    </span>
                    <div class="flex items-center gap-1 ml-2 flex-shrink-0">
                      <button @click="showEditDialog(child)" title="编辑" class="inline-flex items-center justify-center rounded-md text-sm hover:bg-slate-100 h-6 w-6 text-slate-500">
                        <Pen class="h-3 w-3" />
                      </button>
                      <button @click="doDelete(child)" title="删除" class="inline-flex items-center justify-center rounded-md text-sm hover:bg-rose-50 h-6 w-6 text-rose-400">
                        <Trash2 class="h-3 w-3" />
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </div>

    <!-- 弹窗 -->
    <div v-if="dialogVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/40" @click.self="closeDialog">
      <div class="bg-white rounded-lg shadow-lg w-full max-w-sm p-6">
        <h3 class="text-lg font-semibold mb-4">{{ isEdit ? '编辑分类' : '新增分类' }}</h3>
        <div v-if="form.parentId" class="text-xs text-slate-500 mb-3">父分类 ID: {{ form.parentId }}</div>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">分类名称</label><input v-model="form.categoryName" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="请输入分类名称"></div>
          <div><label class="text-sm font-medium">分类编码</label><input v-model="form.categoryCode" class="w-full border rounded px-3 py-2 text-sm mt-1 font-mono" placeholder="如 CAT-001"></div>
          <div><label class="text-sm font-medium">排序</label><input v-model.number="form.sortOrder" type="number" class="w-full border rounded px-3 py-2 text-sm mt-1" placeholder="数字越小越靠前"></div>
          <div><label class="text-sm font-medium">状态</label>
            <select v-model.number="form.status" class="w-full border rounded px-3 py-2 text-sm mt-1">
              <option :value="1">启用</option>
              <option :value="0">停用</option>
            </select>
          </div>
          <div><label class="text-sm font-medium">描述</label><textarea v-model="form.description" class="w-full border rounded px-3 py-2 text-sm mt-1" rows="2" placeholder="分类描述（选填）"></textarea></div>
        </div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="closeDialog" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="saveCategory" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500">保存</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, ChevronRight, Pen, Trash2, Package, FolderTree, ChevronsDownUp, ChevronsUpDown } from 'lucide-vue-next'
import { getCategoryTree, createCategory, updateCategory, deleteCategory } from '@/api/category'

const tree = ref([])
const expanded = ref({})
const dialogVisible = ref(false)
const isEdit = ref(false)
const form = reactive({ id: null, parentId: null, categoryName: '', categoryCode: '', sortOrder: 0, status: 1, description: '' })

const totalCategoryCount = computed(() => {
  function count(arr) {
    let n = 0
    for (const node of arr) {
      n++
      if (node.children && node.children.length) n += count(node.children)
    }
    return n
  }
  return count(tree.value)
})

const totalProductCount = computed(() => {
  function sum(arr) {
    let n = 0
    for (const node of arr) {
      n += node.productCount ?? 0
    }
    return n
  }
  return sum(tree.value)
})

async function fetchTree() {
  try {
    const res = await getCategoryTree()
    if (res.data.code === 200) {
      tree.value = res.data.data || []
      const initExpanded = {}
      tree.value.forEach(node => {
        if (node.children && node.children.length > 0) initExpanded[node.id] = true
      })
      expanded.value = initExpanded
    }
  } catch (_) {}
}

function toggleExpand(id) {
  expanded.value = { ...expanded.value, [id]: !expanded.value[id] }
}
function expandAll() {
  const newExpanded = { ...expanded.value }
  tree.value.forEach(n => { if (n.children && n.children.length > 0) newExpanded[n.id] = true })
  expanded.value = newExpanded
}
function collapseAll() {
  const newExpanded = {}
  Object.keys(expanded.value).forEach(k => { newExpanded[k] = false })
  expanded.value = newExpanded
}

function showAddDialog(parent) {
  isEdit.value = false
  form.id = null; form.parentId = parent ? parent.id : null
  form.categoryName = ''; form.categoryCode = ''; form.sortOrder = 0; form.status = 1; form.description = ''
  dialogVisible.value = true
}
function showEditDialog(node) {
  isEdit.value = true
  form.id = node.id; form.parentId = node.parentId ?? null
  form.categoryName = node.categoryName || ''; form.categoryCode = node.categoryCode || ''
  form.sortOrder = node.sortOrder || 0; form.status = node.status ?? 1; form.description = node.description || ''
  dialogVisible.value = true
}
function closeDialog() { dialogVisible.value = false }

async function saveCategory() {
  if (!form.categoryName.trim()) { alert('分类名称不能为空'); return }
  try {
    const payload = {
      categoryName: form.categoryName,
      categoryCode: form.categoryCode || undefined,
      sortOrder: Number(form.sortOrder),
      status: Number(form.status),
      parentId: form.parentId || null,
      description: form.description || ''
    }
    const res = isEdit.value ? await updateCategory({ id: form.id, ...payload }) : await createCategory(payload)
    if (res.data.code === 200) { alert(isEdit.value ? '更新成功' : '创建成功'); closeDialog(); fetchTree() }
    else { alert(res.data.message || '操作失败') }
  } catch (_) { alert('操作失败') }
}

async function doDelete(node) {
  if (!confirm(`确定要删除分类 "${node.categoryName}" 吗？${node.children && node.children.length ? '(其子分类可能受影响)' : ''}`)) return
  try {
    const res = await deleteCategory(node.id)
    if (res.data.code === 200) { alert('删除成功'); fetchTree() }
    else { alert(res.data.message || '删除失败') }
  } catch (_) { alert('删除失败') }
}

onMounted(fetchTree)
</script>
