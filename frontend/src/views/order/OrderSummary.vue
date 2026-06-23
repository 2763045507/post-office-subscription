<template>
  <div class="order-summary">
    <el-card v-loading="loading">
      <template #header><span class="card-title">📊 订单汇总统计（按出版社）</span></template>
      <el-table :data="summaryData" border stripe>
        <el-table-column prop="publisherName" label="出版社/杂志社" width="200" />
        <el-table-column prop="publisherType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.publisherType === 'NEWSPAPER' ? 'warning' : 'primary'">
              {{ row.publisherType === 'NEWSPAPER' ? '报社' : '杂志社' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderCount" label="订单数" width="100" sortable />
        <el-table-column prop="publicationCount" label="报刊种类" width="100" sortable />
        <el-table-column prop="totalQuantity" label="订阅总份数" width="120" sortable />
        <el-table-column prop="totalAmount" label="总金额(元)" width="150" sortable>
          <template #default="{ row }">¥{{ row.totalAmount }}</template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 20px; display: flex; gap: 20px; flex-wrap: wrap">
        <el-statistic-card v-for="s in summaryData" :key="s.publisherId"
          :title="s.publisherName" :value="'¥' + (s.totalAmount || 0)"
          :description="`${s.orderCount || 0} 笔订单 · ${s.totalQuantity || 0} 份`"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrderSummary } from '../../api/order'

const loading = ref(false)
const summaryData = ref([])

onMounted(async () => {
  loading.value = true
  try {
    const res = await getOrderSummary()
    summaryData.value = res.data || []
  } finally { loading.value = false }
})
</script>

<style scoped>
.card-title { font-size: 16px; font-weight: 600; }
</style>
