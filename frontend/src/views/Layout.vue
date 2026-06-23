<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <h2>📮 邮局订阅系统</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-sub-menu index="customer">
          <template #title>
            <el-icon><User /></el-icon>
            <span>客户服务子系统</span>
          </template>
          <el-menu-item index="/subscribe">
            <el-icon><Edit /></el-icon>
            <span>订阅</span>
          </el-menu-item>
          <el-menu-item index="/customer-query" v-if="isAdmin">
            <el-icon><Search /></el-icon>
            <span>顾客事务处理</span>
          </el-menu-item>
          <el-menu-item index="/my-orders" v-if="!isAdmin">
            <el-icon><Document /></el-icon>
            <span>我的订单</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="internal" v-if="isAdmin">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>内务管理子系统</span>
          </template>
          <el-menu-item index="/orders">
            <el-icon><Document /></el-icon>
            <span>订单管理</span>
          </el-menu-item>
          <el-menu-item index="/orders/summary">
            <el-icon><DataAnalysis /></el-icon>
            <span>订单汇总统计</span>
          </el-menu-item>
          <el-menu-item index="/deliveries">
            <el-icon><Van /></el-icon>
            <span>投递管理</span>
          </el-menu-item>
          <el-menu-item index="/fees">
            <el-icon><Money /></el-icon>
            <span>报费管理</span>
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="data" v-if="isAdmin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>原始数据管理子系统</span>
          </template>
          <el-menu-item index="/publications">
            <el-icon><Notebook /></el-icon>
            <span>报刊杂志信息维护</span>
          </el-menu-item>
          <el-menu-item index="/publishers">
            <el-icon><HomeFilled /></el-icon>
            <span>报社杂志社信息维护</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/member">
          <el-icon><Medal /></el-icon>
          <span>会员中心</span>
        </el-menu-item>

        <el-menu-item index="/chatbot">
          <el-icon><ChatDotRound /></el-icon>
          <span>智能客服</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <el-header class="header">
        <span class="header-title">{{ $route.meta.title || '邮局报刊杂志订阅管理系统' }}</span>
        <div class="user-info">
          <el-dropdown>
            <span class="dropdown-trigger">
              <el-icon :size="20"><User /></el-icon>
              <span>{{ userInfo.nickname || userInfo.username }}</span>
              <el-tag :type="userInfo.role === 'ADMIN' ? 'danger' : 'success'" size="small">
                {{ userInfo.role === 'ADMIN' ? '管理员' : '用户' }}
              </el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">
                  <el-icon><Setting /></el-icon>
                  <span>退出登录</span>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
      <el-footer class="footer">
        <span>邮局报刊杂志订阅管理系统 © 2026</span>
      </el-footer>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { User, Edit, Search, OfficeBuilding, Document, DataAnalysis, Van, Money, Setting, Notebook, HomeFilled, Medal, ChatDotRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const activeMenu = computed(() => route.path)

const userInfo = reactive({
  id: null,
  username: '',
  nickname: '',
  role: '',
  phone: '',
  email: ''
})

const isAdmin = computed(() => userInfo.role === 'ADMIN')

function initUserInfo() {
  let info = localStorage.getItem('userInfo')
  if (!info) {
    info = localStorage.getItem('user')
  }
  if (info) {
    const parsed = JSON.parse(info)
    Object.assign(userInfo, parsed)
  }
}

function handleLogout() {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('user')
  localStorage.removeItem('token')
  Object.assign(userInfo, { id: null, username: '', nickname: '', role: '', phone: '', email: '' })
  ElMessage.success('已退出登录')
  router.push('/login')
}

initUserInfo()
</script>

<style scoped>
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  overflow-y: auto;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4a;
}

.logo h2 {
  color: #fff;
  font-size: 16px;
  white-space: nowrap;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  padding: 0 20px;
  height: 60px;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.user-info {
  margin-left: auto;
}

.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: #303133;
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}

.footer {
  background-color: #fff;
  border-top: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  color: #909399;
  font-size: 13px;
}
</style>
