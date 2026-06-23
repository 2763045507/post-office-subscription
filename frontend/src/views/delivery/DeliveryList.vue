<template>
  <div class="delivery-list">
    <el-card>
      <template #header><span class="card-title">📦 投递管理</span></template>
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="季度">
          <el-select v-model="query.quarter" clearable placeholder="选择季度">
            <el-option v-for="q in quarters" :key="q" :label="q" :value="q" />
          </el-select>
        </el-form-item>
        <el-form-item label="投递地址">
          <el-input v-model="query.address" placeholder="地址关键词" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部">
            <el-option label="待投递" value="PENDING" />
            <el-option label="已投递" value="DELIVERED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="exportData">导出</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 15px">
      <el-table :data="deliveryList" border stripe v-loading="loading">
        <el-table-column prop="quarter" label="季度" width="100" />
        <el-table-column prop="deliveryAddress" label="投递地址" min-width="200" />
        <el-table-column prop="subscriberName" label="订阅者" width="100" />
        <el-table-column prop="publicationName" label="报刊/杂志" width="180" />
        <el-table-column prop="periodType" label="周期" width="80">
          <template #default="{ row }">
            {{ row.periodType === 'DAILY' ? '日报' : row.periodType === 'WEEKLY' ? '周刊' : row.periodType === 'MONTHLY' ? '月刊' : '季刊' }}
          </template>
        </el-table-column>
        <el-table-column prop="quantity" label="份数" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'DELIVERED' ? 'success' : 'warning'">
              {{ row.status === 'DELIVERED' ? '已投递' : '待投递' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" type="success" size="small"
              @click="markDelivered(row)">标记已投递</el-button>
            <span v-else style="color: #67c23a">✓ 完成</span>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="query.page"
        :page-size="query.size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="search"
        style="margin-top: 15px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { queryDeliveries, exportDeliveries, updateDeliveryStatus } from '../../api/delivery'

const loading = ref(false)
const deliveryList = ref([])
const total = ref(0)

// 生成近8个季度选项
const quarters = ref([])
function genQuarters() {
  const now = new Date()
  for (let i = 0; i < 8; i++) {
    const d = new Date(now.getFullYear(), now.getMonth() - i * 3, 1)
    const q = Math.floor(d.getMonth() / 3) + 1
    quarters.value.push(`${d.getFullYear()}Q${q}`)
  }
}
genQuarters()

const query = ref({
  quarter: quarters.value[0],
  address: '',
  status: '',
  page: 1,
  size: 10
})

async function search() {
  loading.value = true
  try {
    const res = await queryDeliveries(query.value)
    if (res.data) {
      deliveryList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally { loading.value = false }
}

async function markDelivered(row) {
  try {
    await updateDeliveryStatus(row.id, 'DELIVERED')
    ElMessage.success('已标记为已投递')
    search()
  } catch (e) { /* ignore */ }
}

async function exportData() {
  try {
    const res = await exportDeliveries(query.value)
    const data = res.data || []
    // 简单导出为CSV
    let csv = '季度,投递地址,订阅者,报刊杂志,份数,状态\n'
    data.forEach(d => {
      csv += `${d.quarter},${d.deliveryAddress},${d.subscriberName},${d.publicationName},${d.quantity},${d.status}\n`
    })
    const blob = new Blob(['﻿' + csv], { type: 'text/csv;charset=utf-8' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url; a.download = `投递列表_${new Date().toISOString().slice(0,10)}.csv`
    a.click(); URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) { /* ignore */ }
}

onMounted(() => search())
</script>

<style scoped>
.card-title { font-size: 16px; font-weight: 600; }
</style>
