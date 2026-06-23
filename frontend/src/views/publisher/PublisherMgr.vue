<template>
  <div class="pub-mgr">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="card-title">🏢 报社/杂志社信息维护</span>
          <el-button type="primary" @click="showAdd">添加报社/杂志社</el-button>
        </div>
      </template>

      <el-form :inline="true" :model="query" size="default">
        <el-form-item label="关键词"><el-input v-model="query.keyword" placeholder="名称" clearable @keyup.enter="search" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="query.type" clearable placeholder="全部">
            <el-option label="报社" value="NEWSPAPER" />
            <el-option label="杂志社" value="MAGAZINE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="pubList" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="名称" width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.type === 'NEWSPAPER' ? 'warning' : 'primary'">
              {{ row.type === 'NEWSPAPER' ? '报社' : '杂志社' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="contactPerson" label="联系人" width="100" />
        <el-table-column prop="phone" label="电话" width="150" />
        <el-table-column prop="address" label="地址" min-width="200" />
        <el-table-column prop="bankAccount" label="银行账号" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="showEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑报社/杂志社' : '添加报社/杂志社'" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.type">
            <el-option label="报社" value="NEWSPAPER" />
            <el-option label="杂志社" value="MAGAZINE" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系人"><el-input v-model="form.contactPerson" /></el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" type="textarea" /></el-form-item>
        <el-form-item label="银行账号"><el-input v-model="form.bankAccount" /></el-form-item>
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
import { listPublishers, createPublisher, updatePublisher, deletePublisher } from '../../api/publisher'

const loading = ref(false)
const pubList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const query = ref({ keyword: '', type: '', page: 1, size: 10 })

const form = ref({
  id: null, name: '', type: 'NEWSPAPER', contactPerson: '', phone: '', address: '', bankAccount: ''
})

async function search() {
  loading.value = true
  try {
    const res = await listPublishers(query.value)
    if (res.data) {
      pubList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally { loading.value = false }
}

function showAdd() {
  isEdit.value = false
  form.value = { id: null, name: '', type: 'NEWSPAPER', contactPerson: '', phone: '', address: '', bankAccount: '' }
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
      await updatePublisher(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createPublisher(form.value)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    search()
  } finally { saving.value = false }
}

async function handleDelete(id) {
  try {
    await ElMessageBox.confirm('确定要删除吗？关联的报刊/杂志将受影响', '提示', { type: 'warning' })
    await deletePublisher(id)
    ElMessage.success('已删除')
    search()
  } catch (e) { /* cancelled */ }
}

onMounted(() => search())
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 16px; font-weight: 600; }
</style>
