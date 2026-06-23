<template>
  <div class="my-orders">
    <el-card>
      <template #header><span class="card-title">📋 我的订单</span></template>
      <el-table :data="orderList" border stripe v-loading="loading">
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
        <el-table-column label="操作" width="120">
          <template #default="scope">
            <el-button type="primary" size="small" @click="showDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadOrders"
        style="margin-top: 15px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMyOrders, getOrderDetail } from '../../api/order'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const orderList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)

const currentUser = JSON.parse(localStorage.getItem('userInfo') || localStorage.getItem('user') || 'null')

async function loadOrders() {
  if (!currentUser?.id) {
    ElMessage.warning('请先登录')
    return
  }
  loading.value = true
  try {
    const res = await getMyOrders({
      userId: currentUser.id,
      page: pageNum.value,
      size: pageSize.value
    })
    if (res.data) {
      orderList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载订单失败', error)
  } finally {
    loading.value = false
  }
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

onMounted(() => loadOrders())
</script>

<style scoped>
.card-title { font-size: 16px; font-weight: 600; }
</style>