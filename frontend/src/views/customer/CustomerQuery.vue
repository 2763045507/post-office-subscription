<template>
  <div class="customer-query">
    <el-tabs v-model="activeTab">
      <!-- 报刊杂志查询 -->
      <el-tab-pane label="报刊/杂志查询" name="pub">
        <el-card>
          <el-form :inline="true" :model="pubQuery" size="default">
            <el-form-item label="关键词">
              <el-input v-model="pubQuery.keyword" placeholder="名称/ISSN/CN刊号" clearable />
            </el-form-item>
            <el-form-item label="类型">
              <el-select v-model="pubQuery.type" clearable placeholder="全部">
                <el-option label="报纸" value="NEWSPAPER" />
                <el-option label="杂志" value="MAGAZINE" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchPubs">查询</el-button>
            </el-form-item>
          </el-form>
          <el-table :data="pubList" border stripe v-loading="pubLoading" height="400">
            <el-table-column prop="name" label="名称" width="180" />
            <el-table-column prop="type" label="类型" width="80">
              <template #default="{ row }">{{ row.type === 'NEWSPAPER' ? '报纸' : '杂志' }}</template>
            </el-table-column>
            <el-table-column prop="issnCn" label="刊号" width="150" />
            <el-table-column prop="periodType" label="发行周期" width="100">
              <template #default="{ row }">
                {{ row.periodType === 'DAILY' ? '日报' : row.periodType === 'WEEKLY' ? '周刊' : row.periodType === 'MONTHLY' ? '月刊' : '季刊' }}
              </template>
            </el-table-column>
            <el-table-column prop="unitPrice" label="单价(元)" width="100" />
            <el-table-column prop="description" label="描述" min-width="200" />
          </el-table>
          <el-pagination
            v-model:current-page="pubQuery.page"
            :page-size="pubQuery.size"
            :total="pubTotal"
            layout="total, prev, pager, next"
            @current-change="searchPubs"
            style="margin-top: 15px; justify-content: center"
          />
        </el-card>
      </el-tab-pane>

      <!-- 订阅者查询 -->
      <el-tab-pane label="订阅者订阅查询" name="sub">
        <el-card>
          <el-form :inline="true" size="default">
            <el-form-item label="订阅者姓名/电话">
              <el-input v-model="subKeyword" placeholder="输入订阅者信息搜索" clearable
                @keyup.enter="searchSubs" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchSubs">搜索</el-button>
            </el-form-item>
          </el-form>
          <el-table :data="subResults" border stripe v-loading="subSearchLoading" height="250"
            @row-click="showSubOrders" highlight-current-row>
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column prop="phone" label="电话" width="150" />
            <el-table-column prop="address" label="地址" min-width="250" />
            <el-table-column prop="postalCode" label="邮编" width="100" />
          </el-table>

          <el-divider v-if="selectedSub" />
          <div v-if="selectedSub">
            <h4 style="margin-bottom: 10px">{{ selectedSub.name }} 的订阅记录</h4>
            <el-table :data="subOrders" border stripe v-loading="orderLoading" height="300">
              <el-table-column prop="orderNo" label="订单编号" width="200" />
              <el-table-column prop="subscriptionStart" label="起始日期" width="120" />
              <el-table-column prop="subscriptionEnd" label="结束日期" width="120" />
              <el-table-column prop="totalAmount" label="总金额(元)" width="120" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag type="success">{{ row.status === 'CONFIRMED' ? '已确认' : row.status }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="订阅明细" min-width="300">
                <template #default="{ row }">
                  <div v-for="item in row.items" :key="item.id" class="order-item-line">
                    {{ item.publicationName }} × {{ item.quantity }}份 ({{ item.publisherName }})
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link @click="showDetail(row)">详情</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 订单详情对话框 -->
    <el-dialog v-model="showDetailDialog" title="订单详情" width="700px">
      <el-descriptions v-if="detailOrder" :column="2" border>
        <el-descriptions-item label="订单编号">{{ detailOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag type="success">已确认</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="订阅者">{{ detailOrder.subscriberName }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ detailOrder.subscriberPhone }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ detailOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="订阅周期">
          {{ detailOrder.subscriptionStart }} ~ {{ detailOrder.subscriptionEnd }}
        </el-descriptions-item>
        <el-descriptions-item label="投递地址" :span="2">{{ detailOrder.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ detailOrder.notes || '无' }}</el-descriptions-item>
        <el-descriptions-item label="付款方式" v-if="detailOrder.payment">
          {{ detailOrder.payment.paymentMethod === 'CASH' ? '现金' : detailOrder.payment.paymentMethod === 'TRANSFER' ? '转账' : '支票' }}
        </el-descriptions-item>
        <el-descriptions-item label="付款日期" v-if="detailOrder.payment">
          {{ detailOrder.payment.paymentDate }}
        </el-descriptions-item>
      </el-descriptions>
      <h4 style="margin: 15px 0 10px">订阅明细</h4>
      <el-table :data="detailOrder ? detailOrder.items : []" border size="small">
        <el-table-column prop="publicationName" label="报刊/杂志" />
        <el-table-column prop="publisherName" label="出版社" />
        <el-table-column prop="quantity" label="份数" width="80" />
        <el-table-column prop="unitPrice" label="单价(元)" width="100" />
        <el-table-column prop="subtotal" label="小计(元)" width="120" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { queryPublications } from '../../api/order'
import { searchSubscribers, getSubscriberOrders } from '../../api/subscriber'
import { getOrderDetail } from '../../api/order'

const activeTab = ref('pub')
const pubQuery = ref({ keyword: '', type: '', page: 1, size: 10 })
const pubList = ref([])
const pubTotal = ref(0)
const pubLoading = ref(false)

const subKeyword = ref('')
const subResults = ref([])
const subSearchLoading = ref(false)
const selectedSub = ref(null)
const subOrders = ref([])
const orderLoading = ref(false)
const showDetailDialog = ref(false)
const detailOrder = ref(null)

async function searchPubs() {
  pubLoading.value = true
  try {
    const res = await queryPublications(pubQuery.value)
    if (res.data) {
      pubList.value = res.data.records || []
      pubTotal.value = res.data.total || 0
    }
  } finally { pubLoading.value = false }
}

async function searchSubs() {
  if (!subKeyword.value) return
  subSearchLoading.value = true
  try {
    const res = await searchSubscribers(subKeyword.value)
    subResults.value = res.data || []
  } finally { subSearchLoading.value = false }
}

async function showSubOrders(row) {
  selectedSub.value = row
  orderLoading.value = true
  try {
    const res = await getSubscriberOrders(row.id)
    subOrders.value = res.data || []
  } finally { orderLoading.value = false }
}

async function showDetail(row) {
  try {
    const res = await getOrderDetail(row.id)
    detailOrder.value = res.data
    showDetailDialog.value = true
  } catch (e) { /* ignore */ }
}

// 初始加载
searchPubs()
</script>

<style scoped>
.order-item-line {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}
</style>
