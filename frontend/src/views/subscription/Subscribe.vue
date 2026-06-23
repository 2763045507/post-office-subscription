<template>
  <div class="subscribe-page">
    <el-card>
      <template #header>
        <span class="card-title">📋 新建订阅订单</span>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" size="default">
        <!-- 订阅者选择 -->
        <el-divider content-position="left">订阅者信息</el-divider>
        <el-form-item label="订阅者" prop="subscriberId">
          <el-select
            v-model="form.subscriberId"
            filterable
            remote
            reserve-keyword
            placeholder="请输入姓名或电话搜索订阅者"
            :remote-method="searchSubscribers"
            :loading="subLoading"
            style="width: 400px"
            @change="onSubscriberChange"
          >
            <el-option
              v-for="s in subscriberList"
              :key="s.id"
              :label="`${s.name} (${s.phone}) - ${s.address}`"
              :value="s.id"
            />
          </el-select>
          <el-button type="primary" link @click="showSubDialog = true" style="margin-left: 10px">
            新建订阅者
          </el-button>
        </el-form-item>
        <el-form-item label="投递地址">
          <el-input v-model="form.deliveryAddress" type="textarea" :rows="2" style="width: 400px"
            placeholder="留空则使用订阅者默认地址" />
        </el-form-item>

        <!-- 订阅周期 -->
        <el-divider content-position="left">订阅周期</el-divider>
        <el-form-item label="起始日期" prop="subscriptionStart">
          <el-date-picker v-model="form.subscriptionStart" type="date" placeholder="选择起始日期"
            format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="结束日期" prop="subscriptionEnd">
          <el-date-picker v-model="form.subscriptionEnd" type="date" placeholder="选择结束日期"
            format="YYYY-MM-DD" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <span class="hint">订阅最短期为季度（90天），当前天数：<b>{{ subscriptionDays }}</b> 天</span>
        </el-form-item>

        <!-- 订阅明细 -->
        <el-divider content-position="left">订阅明细</el-divider>
        <el-form-item label="订阅明细" prop="items">
          <div style="width: 100%">
            <div v-for="(item, index) in form.items" :key="index" class="item-row">
              <el-select v-model="item.publicationId" filterable placeholder="选择报刊/杂志"
                style="width: 250px" @change="calcTotal">
                <el-option
                  v-for="pub in publicationList"
                  :key="pub.id"
                  :label="`${pub.name} (¥${pub.unitPrice}/${pub.periodType === 'DAILY' ? '日' : pub.periodType === 'WEEKLY' ? '周' : pub.periodType === 'MONTHLY' ? '月' : '季'})`"
                  :value="pub.id"
                />
              </el-select>
              <span class="item-label">份数：</span>
              <el-input-number v-model="item.quantity" :min="1" :max="100" @change="calcTotal" />
              <span v-if="item.subtotal" class="item-subtotal">
                小计：<b>¥{{ item.subtotal }}</b>
              </span>
              <el-button type="danger" :icon="Delete" circle size="small"
                @click="removeItem(index)" v-if="form.items.length > 1" />
            </div>
            <el-button type="primary" :icon="Plus" size="small" @click="addItem" style="margin-top: 10px">
              添加报刊/杂志
            </el-button>
          </div>
        </el-form-item>

        <!-- 付款信息 -->
        <el-divider content-position="left">付款信息</el-divider>
        <el-form-item label="订单总金额">
          <span class="total-amount">¥{{ totalAmount }}</span>
        </el-form-item>
        <el-form-item label="付款方式" prop="paymentMethod">
          <el-radio-group v-model="form.paymentMethod">
            <el-radio value="CASH">现金</el-radio>
            <el-radio value="TRANSFER">转账</el-radio>
            <el-radio value="CHECK">支票</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.notes" type="textarea" :rows="2" style="width: 400px" />
        </el-form-item>

        <el-form-item>
          <el-button type="success" size="large" @click="submitOrder" :loading="submitting">
            确认订阅并付款
          </el-button>
          <el-button size="large" @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 订阅成功对话框 -->
    <el-dialog v-model="showResult" title="订阅成功" width="600px">
      <el-descriptions v-if="orderResult" :column="2" border>
        <el-descriptions-item label="订单编号">{{ orderResult.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">{{ orderResult.status }}</el-descriptions-item>
        <el-descriptions-item label="订阅者">{{ orderResult.subscriberName }}</el-descriptions-item>
        <el-descriptions-item label="总金额">¥{{ orderResult.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="订阅周期" :span="2">
          {{ orderResult.subscriptionStart }} 至 {{ orderResult.subscriptionEnd }}
        </el-descriptions-item>
        <el-descriptions-item label="付款方式" v-if="orderResult.payment">
          {{ orderResult.payment.paymentMethod === 'CASH' ? '现金' : orderResult.payment.paymentMethod === 'TRANSFER' ? '转账' : '支票' }}
        </el-descriptions-item>
        <el-descriptions-item label="付款金额" v-if="orderResult.payment">
          ¥{{ orderResult.payment.amount }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="showResult = false">关闭</el-button>
        <el-button type="primary" @click="showResult = false; resetForm()">继续订阅</el-button>
      </template>
    </el-dialog>

    <!-- 新建订阅者对话框 -->
    <el-dialog v-model="showSubDialog" title="新建订阅者" width="450px">
      <el-form :model="newSub" label-width="100px">
        <el-form-item label="姓名"><el-input v-model="newSub.name" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="newSub.phone" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="newSub.address" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="邮政编码"><el-input v-model="newSub.postalCode" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="newSub.idNumber" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSubDialog = false">取消</el-button>
        <el-button type="primary" @click="createSubscriber" :loading="subCreating">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import { queryPublications, createOrder } from '../../api/order'
import { searchSubscribers as searchSubscribersApi, createSubscriber as createSub } from '../../api/subscriber'

const formRef = ref(null)
const submitting = ref(false)
const showResult = ref(false)
const orderResult = ref(null)
const subLoading = ref(false)
const subscriberList = ref([])
const publicationList = ref([])
const showSubDialog = ref(false)
const subCreating = ref(false)

const newSub = ref({
  name: '', phone: '', address: '', postalCode: '', idNumber: ''
})

const currentUser = JSON.parse(localStorage.getItem('userInfo') || localStorage.getItem('user') || 'null')

const form = ref({
  userId: currentUser?.id || null,
  subscriberId: null,
  deliveryAddress: '',
  subscriptionStart: '',
  subscriptionEnd: '',
  paymentMethod: 'CASH',
  notes: '',
  items: [{ publicationId: null, quantity: 1 }]
})

const rules = {
  subscriberId: [{ required: true, message: '请选择订阅者', trigger: 'change' }],
  subscriptionStart: [{ required: true, message: '请选择起始日期', trigger: 'change' }],
  subscriptionEnd: [{ required: true, message: '请选择结束日期', trigger: 'change' }],
  paymentMethod: [{ required: true, message: '请选择付款方式', trigger: 'change' }]
}

const subscriptionDays = computed(() => {
  if (form.value.subscriptionStart && form.value.subscriptionEnd) {
    const start = new Date(form.value.subscriptionStart)
    const end = new Date(form.value.subscriptionEnd)
    return Math.ceil((end - start) / (1000 * 60 * 60 * 24))
  }
  return 0
})

const totalAmount = computed(() => {
  return form.value.items.reduce((sum, item) => sum + (item.subtotal || 0), 0).toFixed(2)
})

function calcTotal() {
  form.value.items.forEach(item => {
    if (item.publicationId && item.quantity && form.value.subscriptionStart && form.value.subscriptionEnd) {
      const pub = publicationList.value.find(p => p.id === item.publicationId)
      if (pub) {
        const days = subscriptionDays.value
        let periods = 1
        switch (pub.periodType) {
          case 'DAILY': periods = days; break
          case 'WEEKLY': periods = Math.floor(days / 7); break
          case 'MONTHLY': periods = Math.floor(days / 30); break
          case 'QUARTERLY': periods = Math.floor(days / 90); break
          default: periods = Math.floor(days / 30)
        }
        if (periods < 1) periods = 1
        item.subtotal = pub.unitPrice * item.quantity * periods
      }
    }
  })
}

function addItem() {
  form.value.items.push({ publicationId: null, quantity: 1 })
}

function removeItem(index) {
  form.value.items.splice(index, 1)
}

async function searchSubscribers(keyword) {
  if (!keyword) return
  subLoading.value = true
  try {
    const res = await searchSubscribersApi(keyword)
    subscriberList.value = res.data || []
  } finally {
    subLoading.value = false
  }
}

function onSubscriberChange(val) {
  const sub = subscriberList.value.find(s => s.id === val)
  if (sub && !form.value.deliveryAddress) {
    form.value.deliveryAddress = sub.address
  }
}

async function createSubscriber() {
  if (!newSub.value.name || !newSub.value.address) {
    ElMessage.warning('请填写姓名和地址')
    return
  }
  subCreating.value = true
  try {
    const res = await createSub(newSub.value)
    const sub = res.data
    subscriberList.value.push(sub)
    form.value.subscriberId = sub.id
    form.value.deliveryAddress = sub.address
    showSubDialog.value = false
    newSub.value = { name: '', phone: '', address: '', postalCode: '', idNumber: '' }
    ElMessage.success('订阅者创建成功')
  } finally {
    subCreating.value = false
  }
}

async function submitOrder() {
  await formRef.value.validate()
  if (subscriptionDays.value < 90) {
    ElMessage.warning('订阅最短期为季度（90天），请调整订阅周期')
    return
  }
  if (form.value.items.some(i => !i.publicationId)) {
    ElMessage.warning('请完善所有订阅明细')
    return
  }
  submitting.value = true
  try {
    const res = await createOrder(form.value)
    orderResult.value = res.data
    showResult.value = true
    ElMessage.success('订阅成功！')
  } finally {
    submitting.value = false
  }
}

function resetForm() {
  form.value = {
    userId: currentUser?.id || null,
    subscriberId: null,
    deliveryAddress: '',
    subscriptionStart: '',
    subscriptionEnd: '',
    paymentMethod: 'CASH',
    notes: '',
    items: [{ publicationId: null, quantity: 1 }]
  }
  orderResult.value = null
}

onMounted(async () => {
  try {
    const res = await queryPublications({ size: 200 })
    publicationList.value = (res.data && res.data.records) ? res.data.records : []
  } catch (e) {
    // ignore
  }
})
</script>

<style scoped>
.card-title {
  font-size: 16px;
  font-weight: 600;
}

.hint {
  color: #909399;
  font-size: 13px;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.item-label {
  color: #606266;
  white-space: nowrap;
}

.item-subtotal {
  color: #e6a23c;
  white-space: nowrap;
}

.total-amount {
  font-size: 24px;
  font-weight: 700;
  color: #f56c6c;
}
</style>
