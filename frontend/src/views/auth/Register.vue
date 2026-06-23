<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h1>📮 用户注册</h1>
        <p>创建您的账号</p>
      </div>

      <el-form :model="registerForm" :rules="rules" ref="registerFormRef" label-width="100px" class="register-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="registerForm.username" placeholder="请输入用户名" @blur="checkUsername" />
          <span v-if="usernameCheckResult" :class="usernameCheckResult.exists ? 'username-error' : 'username-success'">
            {{ usernameCheckResult.exists ? '用户名已存在' : '用户名可用' }}
          </span>
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input v-model="registerForm.password" type="password" placeholder="请输入密码（至少6位）" show-password />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" show-password />
        </el-form-item>

        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="registerForm.nickname" placeholder="请输入昵称（选填）" />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input v-model="registerForm.phone" placeholder="请输入手机号（选填）" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleRegister" :loading="loading" style="width: 100%">注册</el-button>
        </el-form-item>
      </el-form>

      <div class="login-link">
        <span>已有账号？</span>
        <router-link to="/login">立即登录</router-link>
      </div>

      <div class="register-footer">
        <p>邮局报刊杂志订阅管理系统 © 2026</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { register, checkUsername as apiCheckUsername } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const usernameCheckResult = ref(null)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  phone: ''
})

const registerFormRef = ref(null)

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

function validateConfirmPassword(rule, value, callback) {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

async function checkUsername() {
  if (!registerForm.username) {
    usernameCheckResult.value = null
    return
  }
  try {
    const res = await apiCheckUsername(registerForm.username)
    usernameCheckResult.value = res.data
  } catch (error) {
    usernameCheckResult.value = null
  }
}

async function handleRegister() {
  if (!registerFormRef.value) return
  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      if (usernameCheckResult.value?.exists) {
        ElMessage.error('用户名已存在')
        return
      }

      loading.value = true
      try {
        const res = await register({
          username: registerForm.username,
          password: registerForm.password,
          nickname: registerForm.nickname || registerForm.username,
          phone: registerForm.phone
        })

        if (res.code === 200) {
          ElMessage.success('注册成功！请登录')
          router.push('/login')
        } else {
          ElMessage.error(res.message || '注册失败')
        }
      } catch (error) {
        ElMessage.error('注册失败，请稍后重试')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.register-box {
  width: 500px;
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
}

.register-header {
  text-align: center;
  margin-bottom: 20px;
}

.register-header h1 {
  margin: 0 0 10px 0;
  font-size: 28px;
  color: #333;
}

.register-header p {
  margin: 0;
  color: #666;
}

.register-form {
  padding: 10px 0;
}

.register-form :deep(.el-form-item) {
  margin-bottom: 15px;
}

.register-form :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.username-error {
  color: #f56c6c;
  font-size: 12px;
  margin-left: 100px;
}

.username-success {
  color: #67c23a;
  font-size: 12px;
  margin-left: 100px;
}

.login-link {
  text-align: center;
  margin-top: 15px;
  font-size: 14px;
  color: #666;
}

.login-link a {
  color: #409eff;
  text-decoration: none;
}

.login-link a:hover {
  text-decoration: underline;
}

.register-footer {
  text-align: center;
  padding-top: 20px;
  margin-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.register-footer p {
  margin: 0;
  font-size: 12px;
  color: #999;
}
</style>