<template>
  <main class="flex-1 overflow-y-auto p-6 bg-[#f8fafc]">
    <div class="mx-auto max-w-2xl">
      <div class="space-y-6">
        <div><h2 class="text-2xl font-bold tracking-tight">个人设置</h2><p class="text-muted-foreground">管理您的个人信息和安全设置</p></div>
        <div class="rounded-lg border bg-card text-card-foreground shadow-sm p-6">
          <div class="flex gap-4 border-b pb-2 mb-6">
            <button @click="activeTab='profile'" :class="activeTab==='profile'?'border-b-2 border-blue-600 text-blue-600 font-semibold':'text-slate-500'" class="pb-2 px-1 text-sm">个人信息</button>
            <button @click="activeTab='password'" :class="activeTab==='password'?'border-b-2 border-blue-600 text-blue-600 font-semibold':'text-slate-500'" class="pb-2 px-1 text-sm">修改密码</button>
            <button @click="activeTab='logs'" :class="activeTab==='logs'?'border-b-2 border-blue-600 text-blue-600 font-semibold':'text-slate-500'" class="pb-2 px-1 text-sm">操作日志</button>
          </div>

          <div v-if="activeTab==='profile'" class="space-y-4">
            <div class="flex items-center gap-4 mb-6">
              <div class="w-16 h-16 rounded-full bg-blue-100 flex items-center justify-center text-blue-600 font-bold text-xl">{{ form.realName?.charAt(0) || 'U' }}</div>
              <button @click="changeAvatar" class="text-sm text-blue-600 hover:underline">更换头像</button>
            </div>
            <div><label class="text-sm font-medium">用户名</label><input disabled :value="form.username" class="w-full border rounded px-3 py-2 text-sm mt-1 bg-slate-50 text-slate-400"></div>
            <div><label class="text-sm font-medium">真实姓名</label><input v-model="form.realName" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
            <div><label class="text-sm font-medium">电话</label><input v-model="form.phone" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
            <div><label class="text-sm font-medium">邮箱</label><input v-model="form.email" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
            <button @click="saveProfile" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500 mt-2">保存修改</button>
          </div>

          <div v-if="activeTab==='password'" class="space-y-4">
            <div><label class="text-sm font-medium">原密码</label><input v-model="pwForm.oldPassword" type="password" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
            <div><label class="text-sm font-medium">新密码</label><input v-model="pwForm.newPassword" type="password" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
            <div><label class="text-sm font-medium">确认新密码</label><input v-model="pwForm.confirmPassword" type="password" class="w-full border rounded px-3 py-2 text-sm mt-1"></div>
            <button @click="changePassword" class="px-4 py-2 bg-blue-600 text-white rounded text-sm hover:bg-blue-500 mt-2">修改密码</button>
          </div>

          <div v-if="activeTab==='logs'" class="space-y-2">
            <p class="text-slate-500 text-sm">操作日志列表（功能开发中，需对接 /api/user/logs）</p>
          </div>
        </div>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserInfo } from '@/api/user'

const activeTab = ref('profile')
const form = reactive({ username: '', realName: '', phone: '', email: '' })
const pwForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

async function loadProfile() {
  const stored = localStorage.getItem('user')
  if (stored) {
    try {
      const u = JSON.parse(stored)
      Object.assign(form, { username: u.username||'', realName: u.realName||'', phone: u.phone||'', email: u.email||'' })
    } catch (_) {}
  }
  try {
    const res = await getUserInfo()
    if (res.data.code === 200 && res.data.data) {
      const d = res.data.data
      Object.assign(form, { username: d.username||form.username, realName: d.realName||form.realName, phone: d.phone||form.phone, email: d.email||form.email })
    }
  } catch (_) {}
}

function changeAvatar() { alert('头像上传功能开发中') }

async function saveProfile() {
  if (!form.realName.trim()) { alert('真实姓名不能为空'); return }
  try {
    const { updateUser } = await import('@/api/user')
    const u = JSON.parse(localStorage.getItem('user') || '{}')
    const res = await updateUser({ id: u.id, realName: form.realName, phone: form.phone, email: form.email })
    if (res.data.code === 200) {
      u.realName = form.realName
      localStorage.setItem('user', JSON.stringify(u))
      alert('修改成功')
    } else { alert(res.data.message || '修改失败') }
  } catch (_) { alert('修改失败') }
}

async function changePassword() {
  if (!pwForm.oldPassword || !pwForm.newPassword) { alert('请填写密码'); return }
  if (pwForm.newPassword !== pwForm.confirmPassword) { alert('两次新密码不一致'); return }
  try {
    const { changePwd } = await import('@/api/user')
    const res = await changePwd({ oldPassword: pwForm.oldPassword, newPassword: pwForm.newPassword })
    if (res.data.code === 200) { alert('密码修改成功'); pwForm.oldPassword = ''; pwForm.newPassword = ''; pwForm.confirmPassword = '' }
    else { alert(res.data.message || '修改失败') }
  } catch (_) { alert('修改失败') }
}

onMounted(loadProfile)
</script>
