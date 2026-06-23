<template>
  <div class="order-list">
    <el-card>
      <template #header><span class="card-title">🔍 订单管理</span></template>
      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="订单编号"><el-input v-model="query.orderNo" placeholder="订单号" clearable /></el-form-item>
        <el-form-item label="订阅者"><el-input v-model="query.subscriberName" placeholder="姓名" clearable /></el-form-item>
        <el-form-item label="报刊/杂志名"><el-input v-model="query.publicationName" placeholder="名称" clearable /></el-form-item>
        <el-form-item label="出版社"><el-input v-model="query.publisherName" placeholder="出版社" clearable /></el-form-item>
        <el-form-item label="刊号"><el-input v-model="query.issnCn" placeholder="ISSN/CN" clearable /></el-form-item>
        <el-form-item label="年份"><el-input-number v-model="query.year" :min="2020" :max="2030" placeholder="年份" /></el-form-item>
        <el-form-item label="订阅日期">
          <el-date-picker v-model="dateRange" type="daterange" range-separator="至"
            start-placeholder="开始日期" end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD"
            @change="onDateChange" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 15px">
      <el-table :data="orderList" border stripe v-loading="loading" @row-click="showDetail" highlight-current-row>
        <el-table-column prop="orderNo" label="订单编号" width="200" />
        <el-table-column prop="totalAmount" label="金额(元)" width="120" sortable />
        <el-table-column prop="subscriptionStart" label="起始日期" width="120" />
        <el-table-column prop="subscriptionEnd" label="结束日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default>
            <el-tag type="success">已确认</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryAddress" label="投递地址" min-width="200" />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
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
import { useRouter } from 'vue-router'
import { queryOrders, getOrderDetail } from '../../api/order'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const dateRange = ref(null)

const query = ref({
  orderNo: '', subscriberName: '', publicationName: '', publisherName: '',
  issnCn: '', year: null, startDate: '', endDate: '', page: 1, size: 10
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
    const res = await queryOrders(query.value)
    if (res.data) {
      orderList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally { loading.value = false }
}

function resetQuery() {
  query.value = {
    orderNo: '', subscriberName: '', publicationName: '', publisherName: '',
    issnCn: '', year: null, startDate: '', endDate: '', page: 1, size: 10
  }
  dateRange.value = null
  search()
}

async function showDetail(row) {
  try {
    const res = await getOrderDetail(row.id)
    const order = res.data
    let detailHtml = `<p><b>订单编号:</b> ${order.orderNo}</p>
      <p><b>订阅者:</b> ${order.subscriberName} (${order.subscriberPhone})</p>
      <p><b>投递地址:</b> ${order.deliveryAddress}</p>
      <p><b>订阅周期:</b> ${order.subscriptionStart} ~ ${order.subscriptionEnd}</p>
      <p><b>总金额:</b> ¥${order.totalAmount}</p>`
    if (order.payment) {
      detailHtml += `<p><b>付款方式:</b> ${order.payment.paymentMethod} | <b>付款日期:</b> ${order.payment.paymentDate}</p>`
    }
    detailHtml += '<hr><b>订阅明细:</b><ul>'
    order.items.forEach(i => {
      detailHtml += `<li>${i.publicationName} × ${i.quantity}份 (${i.publisherName}) - ¥${i.subtotal}</li>`
    })
    detailHtml += '</ul>'
    ElMessage({ dangerouslyUseHTMLString: true, message: detailHtml, type: 'success', duration: 8000 })
  } catch (e) { /* ignore */ }
}

onMounted(() => search())
</script>

<style scoped>
.card-title { font-size: 16px; font-weight: 600; }
</style>
