<template>
  <div class="member-center">
    <div class="member-header">
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="member-card">
            <div class="member-info">
              <div class="avatar">
                <el-icon :size="48"><UserFilled /></el-icon>
              </div>
              <div class="info">
                <h2>{{ currentUser?.nickname || currentUser?.username || '用户' }}</h2>
                <p>{{ currentUser?.role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
                <el-tag :type="levelType" size="large">{{ memberInfo.levelName }}</el-tag>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-row :gutter="10">
            <el-col :span="12">
              <el-card class="stat-card">
                <div class="stat-item">
                  <span class="stat-label">可用积分</span>
                  <span class="stat-value">{{ memberInfo.points }}</span>
                </div>
              </el-card>
            </el-col>
            <el-col :span="12">
              <el-card class="stat-card">
                <div class="stat-item">
                  <span class="stat-label">会员折扣</span>
                  <span class="stat-value">{{ memberInfo.discount }}%</span>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-card class="stat-card" style="margin-top: 10px;">
            <div class="stat-item">
              <span class="stat-label">累计消费</span>
              <span class="stat-value">¥{{ memberInfo.totalSpent }}</span>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="member-body">
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card>
            <template #header>
              <span>积分兑换</span>
            </template>
            <div class="exchange-section">
              <el-form :model="exchangeForm" label-width="100px">
                <el-form-item label="选择兑换项目">
                  <el-select v-model="exchangeForm.item" placeholder="请选择">
                    <el-option label="5元优惠券 (500积分)" :value="{ name: '5元优惠券', points: 500, value: 5 }" />
                    <el-option label="10元优惠券 (1000积分)" :value="{ name: '10元优惠券', points: 1000, value: 10 }" />
                    <el-option label="20元优惠券 (2000积分)" :value="{ name: '20元优惠券', points: 2000, value: 20 }" />
                    <el-option label="免费订阅30天 (3000积分)" :value="{ name: '免费订阅30天', points: 3000, value: 30 }" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="exchangePoints" :disabled="!canExchange">立即兑换</el-button>
                  <span v-if="!canExchange" class="tips">积分不足</span>
                </el-form-item>
              </el-form>
            </div>
          </el-card>

          <el-card style="margin-top: 20px;">
            <template #header>
              <span>积分历史记录</span>
            </template>
            <el-table :data="pointsHistory" border>
              <el-table-column prop="typeName" label="类型" width="120">
                <template #default="scope">
                  <el-tag :type="scope.row.type === 'EARN' ? 'success' : scope.row.type === 'SPEND' ? 'warning' : 'info'">
                    {{ scope.row.typeName }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="amount" label="积分" width="100">
                <template #default="scope">
                  <span :class="scope.row.type === 'EARN' ? 'earn' : 'spend'">
                    {{ scope.row.type === 'EARN' ? '+' : '-' }}{{ scope.row.amount }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="描述" />
              <el-table-column prop="createdAt" label="时间" width="180">
                <template #default="scope">
                  {{ formatDate(scope.row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="pageNum"
              :page-sizes="[10, 20, 50]"
              :page-size="pageSize"
              :total="total"
              layout="total, sizes, prev, pager, next, jumper"
              style="margin-top: 20px; text-align: right;"
            />
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card>
            <template #header>
              <span>会员等级说明</span>
            </template>
            <div class="level-info">
              <div class="level-item">
                <el-tag type="info">普通会员</el-tag>
                <p>消费金额 < 1000元</p>
                <p>无折扣</p>
              </div>
              <div class="level-item">
                <el-tag type="primary">银卡会员</el-tag>
                <p>1000元 ≤ 消费 < 2000元</p>
                <p>95折优惠</p>
              </div>
              <div class="level-item">
                <el-tag type="warning">金卡会员</el-tag>
                <p>2000元 ≤ 消费 < 5000元</p>
                <p>9折优惠</p>
              </div>
              <div class="level-item">
                <el-tag type="danger">钻石会员</el-tag>
                <p>消费 ≥ 5000元</p>
                <p>85折优惠</p>
              </div>
            </div>
          </el-card>

          <el-card style="margin-top: 20px;">
            <template #header>
              <span>积分规则</span>
            </template>
            <div class="rules">
              <p>• 每消费1元可获得1积分</p>
              <p>• 积分可兑换优惠券</p>
              <p>• 积分有效期为2年</p>
              <p>• 会员等级根据累计消费自动升级</p>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { UserFilled } from '@element-plus/icons-vue'
import { getMemberInfoByUserId, getPointsHistory, spendPoints } from '@/api/member'
import { ElMessage } from 'element-plus'

const storedUser = localStorage.getItem('userInfo') || localStorage.getItem('user') || 'null'
const currentUser = ref(JSON.parse(storedUser))

const memberInfo = ref({
  userId: null,
  subscriberId: null,
  subscriberName: '',
  phone: '',
  points: 0,
  level: 'NORMAL',
  levelName: '',
  discount: 0,
  totalSpent: 0,
  availableDiscount: 0
})

const exchangeForm = ref({
  item: null
})

const pointsHistory = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const levelType = computed(() => {
  switch (memberInfo.value.level) {
    case 'SILVER': return 'primary'
    case 'GOLD': return 'warning'
    case 'DIAMOND': return 'danger'
    default: return 'info'
  }
})

const canExchange = computed(() => {
  return exchangeForm.value.item && memberInfo.value.points >= exchangeForm.value.item.points
})

async function loadMemberInfo() {
  if (!currentUser.value?.id) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const res = await getMemberInfoByUserId(currentUser.value.id)
    memberInfo.value = res.data
  } catch (error) {
    console.error('加载会员信息失败', error)
  }
}

async function loadPointsHistory() {
  if (!currentUser.value?.id) return
  try {
    const res = await getPointsHistory({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      userId: currentUser.value.id
    })
    pointsHistory.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载积分历史失败', error)
  }
}

async function exchangePoints() {
  if (!canExchange.value || !currentUser.value?.id) return
  try {
    await spendPoints({
      userId: currentUser.value.id,
      amount: exchangeForm.value.item.points,
      description: `兑换${exchangeForm.value.item.name}`
    })
    ElMessage.success(`成功兑换${exchangeForm.value.item.name}`)
    exchangeForm.value.item = null
    await loadMemberInfo()
    await loadPointsHistory()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '兑换失败')
  }
}

function handleSizeChange(val) {
  pageSize.value = val
  loadPointsHistory()
}

function handleCurrentChange(val) {
  pageNum.value = val
  loadPointsHistory()
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadMemberInfo()
  loadPointsHistory()
})
</script>

<style scoped>
.member-center {
  padding: 20px;
}

.member-header {
  margin-bottom: 20px;
}

.member-card {
  height: 100%;
}

.member-info {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.info h2 {
  margin: 0 0 5px 0;
  font-size: 24px;
}

.info p {
  margin: 5px 0;
  color: #666;
}

.stat-card {
  height: 100%;
}

.stat-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.exchange-section {
  padding: 20px 0;
}

.tips {
  color: #f56c6c;
  margin-left: 10px;
}

.earn {
  color: #67c23a;
}

.spend {
  color: #f56c6c;
}

.level-info {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.level-item {
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.level-item p {
  margin: 5px 0;
  font-size: 13px;
  color: #666;
}

.rules p {
  margin: 8px 0;
  font-size: 13px;
  color: #666;
}
</style>