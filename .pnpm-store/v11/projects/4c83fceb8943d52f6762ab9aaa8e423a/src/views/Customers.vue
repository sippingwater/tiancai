<script setup>
import { nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { Delete, EditPen, Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createCustomer,
  deleteCustomer,
  getCustomers,
  updateCustomer
} from '../api/customer'

const loading = ref(false)
const submitting = ref(false)
const customers = ref([])
const keyword = ref('')
const dialogVisible = ref(false)
const dialogMode = ref('create')
const editingId = ref(null)
const formRef = ref()
const latestRequestId = ref(0)

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const createInitialForm = () => ({
  name: '',
  company: '',
  email: '',
  phone: '',
  status: 'potential',
  totalSales: 0,
  points: 0,
  lastContact: getTodayString()
})

const form = reactive(createInitialForm())

const validateLastContact = (_rule, value, callback) => {
  if (!value) {
    callback(new Error('请选择最后联系日期'))
    return
  }

  const selectedDate = new Date(`${value}T00:00:00`)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  if (Number.isNaN(selectedDate.getTime())) {
    callback(new Error('最后联系日期格式不正确'))
  } else if (selectedDate.getTime() > today.getTime()) {
    callback(new Error('最后联系日期不能大于当前日期'))
  } else {
    callback()
  }
}

const formRules = {
  name: [
    { required: true, message: '请输入客户姓名', trigger: 'blur' },
    { max: 100, message: '客户姓名不能超过100个字符', trigger: 'blur' }
  ],
  company: [
    { required: true, message: '请输入公司名称', trigger: 'blur' },
    { max: 200, message: '公司不能超过200个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱', trigger: ['blur', 'change'] }
  ],
  phone: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    {
      pattern: /^[0-9+()\-\s]{6,20}$/,
      message: '请输入6-20位有效电话号码',
      trigger: 'blur'
    }
  ],
  status: [{ required: true, message: '请选择客户状态', trigger: 'change' }],
  totalSales: [{ required: true, message: '请输入累计销售额', trigger: 'blur' }],
  points: [{ required: true, message: '请输入积分', trigger: 'blur' }],
  lastContact: [
    { required: true, message: '请选择最后联系日期', trigger: 'change' },
    { validator: validateLastContact, trigger: ['blur', 'change'] }
  ]
}

let searchTimer = null

watch(keyword, () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    pagination.pageNum = 1
    fetchCustomers()
  }, 300)
})

onMounted(fetchCustomers)

onBeforeUnmount(() => {
  if (searchTimer) clearTimeout(searchTimer)
})

async function fetchCustomers() {
  const requestId = ++latestRequestId.value
  loading.value = true
  try {
    const result = await getCustomers({
      keyword: keyword.value.trim() || undefined,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
    if (requestId !== latestRequestId.value) return

    customers.value = result.data.list || []
    pagination.total = result.data.total || 0
    pagination.pageNum = result.data.pageNum || 1
  } finally {
    if (requestId === latestRequestId.value) loading.value = false
  }
}

function getTodayString() {
  const today = new Date()
  const localTime = new Date(today.getTime() - today.getTimezoneOffset() * 60_000)
  return localTime.toISOString().slice(0, 10)
}

function disableFutureDate(time) {
  const today = new Date()
  today.setHours(23, 59, 59, 999)
  return time.getTime() > today.getTime()
}

function resetForm() {
  Object.assign(form, createInitialForm())
  editingId.value = null
  formRef.value?.clearValidate()
}

function openCreateDialog() {
  dialogMode.value = 'create'
  resetForm()
  dialogVisible.value = true
}

async function openEditDialog(customer) {
  dialogMode.value = 'edit'
  editingId.value = customer.id
  Object.assign(form, {
    name: customer.name,
    company: customer.company,
    email: customer.email,
    phone: customer.phone,
    status: customer.status,
    totalSales: Number(customer.totalSales ?? 0),
    points: Number(customer.points ?? 0),
    lastContact: customer.lastContact || getTodayString()
  })
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

async function submitForm() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  const payload = {
    name: form.name.trim(),
    company: form.company.trim(),
    email: form.email.trim(),
    phone: form.phone.trim(),
    status: form.status,
    totalSales: Number(form.totalSales),
    points: Number(form.points),
    lastContact: form.lastContact
  }

  try {
    if (dialogMode.value === 'create') {
      await createCustomer(payload)
      pagination.pageNum = 1
      ElMessage.success('新增客户成功')
    } else {
      await updateCustomer(editingId.value, payload)
      ElMessage.success('编辑客户成功')
    }
    dialogVisible.value = false
    await fetchCustomers()
  } finally {
    submitting.value = false
  }
}

async function handleDelete(customer) {
  try {
    await ElMessageBox.confirm(
      `确定删除客户“${customer.name}”吗？删除后客户将变为不活跃状态。`,
      '删除确认',
      {
        confirmButtonText: '确认删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await deleteCustomer(customer.id)
    ElMessage.success('删除客户成功')
    if (customers.value.length === 1 && pagination.pageNum > 1) {
      pagination.pageNum -= 1
    }
    await fetchCustomers()
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      // 业务错误已由请求拦截器统一提示。
    }
  }
}

function handlePageChange(pageNum) {
  pagination.pageNum = pageNum
  fetchCustomers()
}

function handleSizeChange(pageSize) {
  pagination.pageSize = pageSize
  pagination.pageNum = 1
  fetchCustomers()
}

function formatCurrency(value) {
  return new Intl.NumberFormat('zh-CN', {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 0,
    maximumFractionDigits: 2
  }).format(Number(value || 0))
}

function statusText(status) {
  return status === 'active' ? '活跃' : '潜在'
}

function statusType(status) {
  return status === 'active' ? 'success' : 'warning'
}
</script>

<template>
  <section class="customers-page">
    <div class="toolbar-card">
      <el-input
        v-model="keyword"
        clearable
        class="search-input"
        placeholder="搜索客户姓名、公司或邮箱..."
        :prefix-icon="Search"
      />
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">
        新增客户
      </el-button>
    </div>

    <div class="table-card">
      <el-table
        v-loading="loading"
        :data="customers"
        row-key="id"
        stripe
        class="customer-table"
        empty-text="暂无客户数据"
      >
        <el-table-column prop="name" label="姓名" min-width="110" show-overflow-tooltip />
        <el-table-column prop="company" label="公司" min-width="165" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="205" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" min-width="135" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" effect="light" round>
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="累计销售额" min-width="130" align="right">
          <template #default="{ row }">
            <span class="sales-value">{{ formatCurrency(row.totalSales) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="points" label="积分" width="90" align="right" />
        <el-table-column prop="lastContact" label="最后联系" width="120" align="center" />
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" :icon="EditPen" @click="openEditDialog(row)">
              编辑
            </el-button>
            <el-button link type="danger" :icon="Delete" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-bar">
        <span class="total-text">共 {{ pagination.total }} 条客户记录</span>
        <el-pagination
          background
          :current-page="pagination.pageNum"
          :page-size="pagination.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          :total="pagination.total"
          layout="sizes, prev, pager, next, jumper"
          @current-change="handlePageChange"
          @size-change="handleSizeChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogMode === 'create' ? '新增客户' : '编辑客户'"
      width="min(680px, 92vw)"
      destroy-on-close
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
        class="customer-form"
      >
        <div class="form-grid">
          <el-form-item label="姓名" prop="name">
            <el-input v-model="form.name" maxlength="100" placeholder="请输入客户姓名" />
          </el-form-item>
          <el-form-item label="公司" prop="company">
            <el-input v-model="form.company" maxlength="200" placeholder="请输入公司名称" />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" maxlength="255" placeholder="请输入客户邮箱" />
          </el-form-item>
          <el-form-item label="电话" prop="phone">
            <el-input v-model="form.phone" maxlength="20" placeholder="请输入联系电话" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" class="full-width" placeholder="请选择客户状态">
              <el-option label="活跃" value="active" />
              <el-option label="潜在" value="potential" />
            </el-select>
          </el-form-item>
          <el-form-item label="最后联系日期" prop="lastContact">
            <el-date-picker
              v-model="form.lastContact"
              class="full-width"
              type="date"
              value-format="YYYY-MM-DD"
              format="YYYY-MM-DD"
              placeholder="请选择最后联系日期"
              :disabled-date="disableFutureDate"
            />
          </el-form-item>
          <el-form-item label="累计销售额" prop="totalSales">
            <el-input-number
              v-model="form.totalSales"
              class="full-width"
              :min="0"
              :max="9999999999999.99"
              :precision="2"
              :step="1000"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="积分" prop="points">
            <el-input-number
              v-model="form.points"
              class="full-width"
              :min="0"
              :max="2147483647"
              :precision="0"
              controls-position="right"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <el-button :disabled="submitting" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitForm">
          {{ dialogMode === 'create' ? '确认新增' : '保存修改' }}
        </el-button>
      </template>
    </el-dialog>
  </section>
</template>

<style scoped>
.customers-page {
  width: min(1440px, 100%);
  margin: 0 auto;
}

.toolbar-card,
.table-card {
  border: 1px solid #e6eaf0;
  border-radius: 10px;
  background: #fff;
  box-shadow: 0 2px 8px rgb(31 45 61 / 3%);
}

.toolbar-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 72px;
  padding: 16px;
  gap: 16px;
}

.search-input {
  width: min(450px, 62vw);
}

.table-card {
  margin-top: 20px;
  overflow: hidden;
}

.customer-table {
  width: 100%;
}

.customer-table :deep(.el-table__header th) {
  height: 48px;
  color: #60697a;
  background: #fafbfd;
  font-size: 12px;
  font-weight: 600;
}

.customer-table :deep(.el-table__row td) {
  height: 62px;
  color: #2f3545;
  font-size: 13px;
}

.customer-table :deep(.el-tag) {
  border: 0;
}

.sales-value {
  color: #202637;
  font-variant-numeric: tabular-nums;
  font-weight: 600;
}

.pagination-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 68px;
  padding: 14px 18px;
  gap: 20px;
  border-top: 1px solid #edf0f4;
}

.total-text {
  flex: 0 0 auto;
  color: #727989;
  font-size: 12px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 20px;
}

.customer-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.customer-form :deep(.el-form-item__label) {
  color: #3f4656;
  font-weight: 600;
}

.full-width {
  width: 100%;
}

@media (max-width: 760px) {
  .toolbar-card {
    align-items: stretch;
    flex-direction: column;
  }

  .search-input,
  .toolbar-card .el-button {
    width: 100%;
  }

  .pagination-bar {
    align-items: flex-start;
    flex-direction: column;
    overflow-x: auto;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
