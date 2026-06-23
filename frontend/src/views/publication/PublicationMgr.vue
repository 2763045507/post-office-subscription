<template>
  <div class="pub-mgr">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">📰 报刊/杂志信息维护</span>
          <el-button type="primary" @click="showAdd">添加报刊/杂志</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键词"><el-input v-model="query.keyword" placeholder="名称/刊号" clearable @keyup.enter="search" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部">
            <el-option label="报纸" value="NEWSPAPER" />
            <el-option label="杂志" value="MAGAZINE" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部">
            <el-option label="在用" value="ACTIVE" />
            <el-option label="停用" value="INACTIVE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="pubList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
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
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'ACTIVE' ? 'success' : 'info'">
              {{ row.status === 'ACTIVE' ? '在用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="150" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showEdit(row)">编辑</el-button>
            <el-button v-if="row.status === 'ACTIVE'" type="danger" size="small" @click="handleDelete(row.id)">停用</el-button>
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

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑报刊/杂志' : '添加报刊/杂志'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type">
            <el-option label="报纸" value="NEWSPAPER" />
            <el-option label="杂志" value="MAGAZINE" />
          </el-select>
        </el-form-item>
        <el-form-item label="出版社ID"><el-input-number v-model="form.publisherId" :min="1" /></el-form-item>
        <el-form-item label="刊号"><el-input v-model="form.issnCn" /></el-form-item>
        <el-form-item label="发行周期">
          <el-select v-model="form.periodType">
            <el-option label="日报" value="DAILY" />
            <el-option label="周刊" value="WEEKLY" />
            <el-option label="月刊" value="MONTHLY" />
            <el-option label="季刊" value="QUARTERLY" />
          </el-select>
        </el-form-item>
        <el-form-item label="单价(元)"><el-input-number v-model="form.unitPrice" :min="0" :precision="2" :step="0.5" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listPublications, createPublication, updatePublication, deletePublication } from '../../api/publication'

const loading = ref(false)
const pubList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const query = ref({ keyword: '', type: '', status: '', page: 1, size: 10 })

const form = ref({
  id: null, name: '', type: 'MAGAZINE', publisherId: 1, issnCn: '',
  periodType: 'MONTHLY', unitPrice: 10, description: ''
})

async function search() {
  loading.value = true
  try {
    const res = await listPublications(query.value)
    if (res.data) {
      pubList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally { loading.value = false }
}

function showAdd() {
  isEdit.value = false
  form.value = { id: null, name: '', type: 'MAGAZINE', publisherId: 1, issnCn: '',
    periodType: 'MONTHLY', unitPrice: 10, description: '' }
  dialogVisible.value = true
}

function showEdit(row) {
  isEdit.value = true
  form.value = { ...row }
  dialogVisible.value = true
}

async function handleSave() {
  saving.value = true
  try {
    if (isEdit.value) {
      await updatePublication(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createPublication(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    search()
  } finally { saving.value = false }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要停用该报刊/杂志吗？', '提示', { type: 'warning' })
    await deletePublication(id)
    ElMessage.success('已停用')
    search()
  } catch (e) { /* cancelled */ }
}

onMounted(() => search())
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 16px; font-weight: 600; }
</style>
