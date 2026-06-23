<template>
  <div class="fee-mgmt">
    <el-card>
      <template #header><span class="card-title">💰 报费管理</span></template>

      <!-- 统计汇总 -->
      <el-row :gutter="20">
        <el-col :span="6">
          <el-statistic title="收费总笔数" :value="summary.totalCount || 0" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="收费总金额" :value="'¥' + (summary.totalAmount || 0)" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="现金收费" :value="'¥' + (summary.cashAmount || 0)" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="转账收费" :value="'¥' + (summary.transferAmount || 0)" />
        </el-col>
      </el-row>
    </el-card>

    <!-- 收费记录列表 -->
    <el-card style="margin-top: 15px">
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="日期范围">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
            start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD"
            @change="onDateChange" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="paymentList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderId" label="订单ID" width="80" />
        <el-table-column prop="amount" label="金额(元)" width="120">
          <template #default="{ row }">¥{{ row.amount }}</template>
        </el-table-column>
        <el-table-column prop="paymentMethod" label="付款方式" width="100">
          <template #default="{ row }">
            <el-tag :type="row.paymentMethod === 'CASH' ? 'warning' : row.paymentMethod === 'TRANSFER' ? 'primary' : 'info'">
              {{ row.paymentMethod === 'CASH' ? '现金' : row.paymentMethod === 'TRANSFER' ? '转账' : '支票' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="paymentDate" label="付款日期" width="180" />
        <el-table-column prop="notes" label="备注" min-width="150" />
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
import { queryPayments, getPaymentSummary } from '../../api/payment'

const loading = ref(false)
const paymentList = ref([])
const total = ref(0)
const dateRange = ref(null)
const summary = ref({})

const query = ref({
  startDate: '', endDate: '', page: 1, size: 10
})

function onDateChange(val) {
  if (val) {
    query.value.startDate = val[0]
    query.value.endDate = val[1]
  } else {
    query.value.startDate = ''
    query.value.endDate = ''
  }
}

async function search() {
  loading.value = true
  try {
    const [payRes, sumRes] = await Promise.all([
      queryPayments(query.value),
      query.value.startDate && query.value.endDate
        ? getPaymentSummary(query.value.startDate, query.value.endDate)
        : Promise.resolve({ data: {} })
    ])
    if (payRes.data) {
      paymentList.value = payRes.data.records || []
      total.value = payRes.data.total || 0
    }
    if (sumRes.data) {
      summary.value = sumRes.data
    }
  } finally { loading.value = false }
}

onMounted(() => {
  // 默认查询本月
  const now = new Date()
  const first = new Date(now.getFullYear(), now.getMonth(), 1)
  query.value.startDate = first.toISOString().slice(0, 10)
  query.value.endDate = now.toISOString().slice(0, 10)
  dateRange.value = [query.value.startDate, query.value.endDate]
  search()
})
</script>

<style scoped>
.card-title { font-size: 16px; font-weight: 600; }
.el-statistic { padding: 15px; background: #f5f7fa; border-radius: 8px; text-align: center; }
</style>
