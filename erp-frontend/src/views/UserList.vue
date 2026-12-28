<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-7xl">
      <div class="space-y-6">
        <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div><h2 class="text-2xl font-bold tracking-tight">用户管理</h2><p class="text-muted-foreground">管理系统用户及其角色权限</p></div>
          <button @click="showAddDialog" class="justify-center rounded-md text-sm font-medium text-white h-10 px-4 py-2 bg-blue-600 hover:bg-blue-500 flex items-center gap-2"><Plus class="h-4 w-4" />新增用户</button>
        </div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm">
          <div class="flex flex-col space-y-1.5 p-6 pb-3">
            <div class="relative max-w-sm"><Search class="absolute left-3 top-3 h-4 w-4 text-slate-400" /><input v-model="searchKeyword" @keyup.enter="doSearch" class="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm pl-10" placeholder="搜索用户名或真实姓名..."></div>
          </div>
          <div class="p-6 pt-0">
            <div class="relative w-full overflow-auto">
              <table class="w-full caption-bottom text-sm">
                <thead class="[&_tr]:border-b"><tr class="border-b"><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">用户名</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">真实姓名</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">电话</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">角色</th><th class="h-12 px-4 text-left align-middle font-medium text-muted-foreground">状态</th><th class="h-12 px-4 align-middle font-medium text-muted-foreground text-right">操作</th></tr></thead>
                <tbody class="[&_tr:last-child]:border-0">
                  <tr v-for="u in users" :key="u.id" class="border-b transition-colors hover:bg-muted/50">
                    <td class="p-4 align-middle font-medium">{{ u.username }}</td>
                    <td class="p-4 align-middle">{{ u.realName || '-' }}</td>
                    <td class="p-4 align-middle text-sm">{{ u.phone || '-' }}</td>
                    <td class="p-4 align-middle"><span class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold border-transparent text-white" :class="(u.roleId||u.username==='admin')?'bg-purple-500':'bg-blue-500'">{{ roleNames[u.roleId] || (u.username==='admin' ? '管理员' : '普通用户') }}</span></td>
                    <td class="p-4 align-middle"><span class="inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold border-transparent text-white" :class="u.status===1?'bg-emerald-500':'bg-slate-500'">{{ u.status===1?'正常':'禁用' }}</span></td>
                    <td class="p-4 align-middle text-right">
                      <div class="flex justify-end gap-1">
                        <button @click="showEditDialog(u)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-blue-600"><Pen class="h-4 w-4" /></button>
                        <button @click="doDelete(u)" class="inline-flex items-center justify-center rounded-md text-sm font-medium hover:bg-accent hover:text-accent-foreground h-8 w-8 text-rose-600"><Trash2 class="h-4 w-4" /></button>
                      </div>
                    </td>
                  </tr>
                  <tr v-if="users.length===0"><td colspan="6" class="p-4 text-center text-slate-400">暂无用户数据</td></tr>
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
        <h3 class="text-lg font-semibold mb-4">{{ isEdit ? '编辑用户' : '新增用户' }}</h3>
        <div class="space-y-3">
          <div><label class="text-sm font-medium">用户名</label><input v-model="form.username" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">{{ isEdit ? '密码（留空不修改）' : '密码' }}</label><input v-model="form.password" type="password" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">真实姓名</label><input v-model="form.realName" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">电话</label><input v-model="form.phone" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">邮箱</label><input v-model="form.email" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
          <div><label class="text-sm font-medium">角色</label><select v-model.number="form.roleId" class="w-full border rounded px-3 py-2 text-sm mt-1"><option :value="null" disabled>请选择角色</option><option v-for="r in roleList" :key="r.id" :value="r.id">{{ r.roleName }}</option></select></div>
          <div><label class="text-sm font-medium">状态</label><select v-model="form.status" class="w-full border rounded px-3 py-2 text-sm mt-1"><option :value="1">正常</option><option :value="0">禁用</option></select></div>
        </div>
        <div class="flex justify-end gap-2 mt-6">
          <button @click="closeDialog" class="px-4 py-2 border rounded text-sm hover:bg-slate-50">取消</button>
          <button @click="saveUser" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500">保存</button>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { Plus, Search, Pen, Trash2 } from 'lucide-vue-next'
import { getUserPage, createUser, updateUser, deleteUser } from '@/api/user'
import { getRolePage } from '@/api/role'

const users = ref([])
const searchKeyword = ref('')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const totalPages = computed(() => Math.ceil(total.value / pageSize.value) || 1)
const dialogVisible = ref(false)
const roleNames = ref({})
const roleList = ref([])
const isEdit = ref(false)
const form = reactive({ id: null, username: '', password: '', realName: '', phone: '', email: '', roleId: null, status: 1 })

async function fetchUsers() {
  try {
    const res = await getUserPage({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: searchKeyword.value || undefined })
    if (res.data.code === 200 && res.data.data) { users.value = res.data.data.list || []; total.value = res.data.data.total || 0 }
  } catch (_) {}
}

function doSearch() { pageNum.value = 1; fetchUsers() }
function goPage(p) { if (p >= 1 && p <= totalPages.value) { pageNum.value = p; fetchUsers() } }

function resetForm() { form.id = null; form.username = ''; form.password = ''; form.realName = ''; form.phone = ''; form.email = ''; form.roleId = null; form.status = 1 }
function showAddDialog() { isEdit.value = false; resetForm(); dialogVisible.value = true }
function showEditDialog(u) { isEdit.value = true; Object.assign(form, { id: u.id, username: u.username||'', password: '', realName: u.realName||'', phone: u.phone||'', email: u.email||'', roleId: u.roleId||null, status: u.status??1 }); dialogVisible.value = true }
function closeDialog() { dialogVisible.value = false }

async function saveUser() {
  if (!form.username.trim()) { alert('用户名不能为空'); return }
  if (!isEdit.value && !form.password.trim()) { alert('密码不能为空'); return }
  try {
    const payload = { username: form.username, realName: form.realName, phone: form.phone, email: form.email, roleId: form.roleId, status: Number(form.status) }
    if (form.password.trim()) payload.password = form.password
    const res = isEdit.value ? await updateUser({ id: form.id, ...payload }) : await createUser(payload)
    if (res.data.code === 200) { alert(isEdit.value ? '更新成功' : '创建成功'); closeDialog(); fetchUsers() }
    else { alert(res.data.message || '操作失败') }
  } catch (_) { alert('操作失败') }
}

async function doDelete(u) {
  if (!confirm(`确定要删除用户 "${u.realName || u.username}" 吗？`)) return
  try {
    const res = await deleteUser(u.id)
    if (res.data.code === 200) { alert('删除成功'); fetchUsers() }
    else { alert(res.data.message || '删除失败') }
  } catch (_) { alert('删除失败') }
}

async function loadRoles() {
  try {
    const res = await getRolePage({ pageNum: 1, pageSize: 100 })
    if (res.data.code === 200 && res.data.data) {
      roleList.value = res.data.data.list || []
      const map = {}
      roleList.value.forEach(r => { map[r.id] = r.roleName })
      roleNames.value = map
    }
  } catch (_) {}
}

onMounted(() => { fetchUsers(); loadRoles() })
</script>
