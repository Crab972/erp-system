<template>
  <div class="min-h-screen bg-gradient-to-br from-blue-50 to-indigo-100 flex items-center justify-center p-4">
    <div class="w-full max-w-md">
      <div class="text-center mb-8">
        <div class="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-blue-600 text-white text-2xl font-bold mb-4 shadow-lg">箱</div>
        <h1 class="text-2xl font-bold text-slate-800">箱包ERP管理系统</h1>
        <p class="text-slate-500 mt-1">请登录您的账号</p>
      </div>
      <div class="bg-white rounded-2xl shadow-xl p-8">
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">用户名</label>
            <input v-model="username" @keyup.enter="handleLogin" class="w-full px-4 py-3 rounded-lg border border-slate-200 focus:border-blue-500 focus:ring-2 focus:ring-blue-200 outline-none transition" type="text" placeholder="请输入用户名" autocomplete="username">
          </div>
          <div>
            <label class="block text-sm font-medium text-slate-700 mb-1">密码</label>
            <input v-model="password" @keyup.enter="handleLogin" class="w-full px-4 py-3 rounded-lg border border-slate-200 focus:border-blue-500 focus:ring-2 focus:ring-blue-200 outline-none transition" type="password" placeholder="请输入密码" autocomplete="current-password">
          </div>
          <button @click="handleLogin" :disabled="loading" class="w-full py-3 bg-blue-600 hover:bg-blue-500 text-white rounded-lg font-medium transition disabled:opacity-50 disabled:cursor-not-allowed">
            {{ loading ? '登录中...' : '登 录' }}
          </button>
        </div>
        <p v-if="errorMsg" class="text-rose-500 text-sm text-center mt-4">{{ errorMsg }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api/user'

const router = useRouter()
const username = ref('')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

async function handleLogin() {
  errorMsg.value = ''
  if (!username.value.trim()) { errorMsg.value = '请输入用户名'; return }
  if (!password.value.trim()) { errorMsg.value = '请输入密码'; return }
  if (password.value.length < 6) { errorMsg.value = '密码长度不能少于6位'; return }

  loading.value = true
  try {
    const res = await login({ username: username.value.trim(), password: password.value })
    if (res.data.code === 200) {
      const data = res.data.data
      localStorage.setItem('token', data.token || '')
      localStorage.setItem('user', JSON.stringify(data.user || data))
      window.location.href = '/'
    } else {
      errorMsg.value = res.data.message || '登录失败'
    }
  } catch (e) {
    errorMsg.value = e.response?.data?.message || '登录失败，请检查网络连接'
  } finally {
    loading.value = false
  }
}
</script>
