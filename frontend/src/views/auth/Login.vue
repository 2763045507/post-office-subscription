<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h1>📮 邮局订阅系统</h1>
        <p>欢迎登录</p>
      </div>

      <div class="login-tabs">
        <el-tabs v-model="activeTab" type="card">
          <el-tab-pane label="用户登录" name="user">
            <div class="tab-content">
              <el-form :model="loginForm" :rules="rules" ref="loginFormRef" label-width="0" class="login-form">
                <el-form-item prop="username">
                  <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="User" />
                </el-form-item>
                <el-form-item prop="password">
                  <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleLogin" :loading="loading" style="width: 100%">登录</el-button>
                </el-form-item>
              </el-form>
              <div class="register-link">
                <span>还没有账号？</span>
                <router-link to="/register">立即注册</router-link>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="管理员登录" name="admin">
            <div class="tab-content">
              <el-form :model="adminForm" :rules="adminRules" ref="adminFormRef" label-width="0" class="login-form">
                <el-form-item prop="username">
                  <el-input v-model="adminForm.username" placeholder="请输入管理员账号" prefix-icon="User" />
                </el-form-item>
                <el-form-item prop="password">
                  <el-input v-model="adminForm.password" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
                </el-form-item>
                <el-form-item>
                  <el-button type="danger" @click="handleAdminLogin" :loading="loading" style="width: 100%">管理员登录</el-button>
                </el-form-item>
              </el-form>
              <div class="admin-tips">
                <el-alert title="默认账号：admin，密码：123456" type="info" show-icon :closable="false" />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="login-footer">
        <p>邮局报刊杂志订阅管理系统 © 2026</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const activeTab = ref('user')
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const adminForm = reactive({
  username: 'admin',
  password: ''
})

const loginFormRef = ref(null)
const adminFormRef = ref(null)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const adminRules = {
  username: [
    { required: true, message: '请输入管理员账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

async function handleLogin() {
  if (!loginFormRef.value) return
  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      await performLogin(loginForm)
    }
  })
}

async function handleAdminLogin() {
  if (!adminFormRef.value) return
  await adminFormRef.value.validate(async (valid) => {
    if (valid) {
      await performLogin(adminForm)
    }
  })
}

async function performLogin(form) {
  loading.value = true
  try {
    const res = await login(form)
    if (res.code === 200) {
      const userInfo = res.data
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      localStorage.setItem('token', 'login-success')
      ElMessage.success('登录成功！')
      router.push('/subscribe')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    ElMessage.error('登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 450px;
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.login-header {
  text-align: center;
  margin-bottom: 20px;
}

.login-header h1 {
  margin: 0 0 10px 0;
  font-size: 28px;
  color: #333;
}

.login-header p {
  margin: 0;
  color: #666;
}

.login-tabs {
  margin-bottom: 20px;
}

.login-tabs :deep(.el-tabs__content) {
  padding: 20px 0;
}

.login-form {
  padding: 10px 0;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.login-form :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.register-link {
  text-align: center;
  margin-top: 15px;
  font-size: 14px;
  color: #666;
}

.register-link a {
  color: #409eff;
  text-decoration: none;
}

.register-link a:hover {
  text-decoration: underline;
}

.admin-tips {
  margin-top: 15px;
}

.login-footer {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.login-footer p {
  margin: 0;
  font-size: 12px;
  color: #999;
}
</style>