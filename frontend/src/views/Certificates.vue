<template>
  <div class="certificates">
    <div class="page-header">
      <h2 class="page-title">证照管理</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        新增证照
      </el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" size="small">
        <el-form-item label="证照名称">
          <el-input v-model="filterForm.name" placeholder="请输入证照名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="有效" value="有效" />
            <el-option label="即将到期" value="即将到期" />
            <el-option label="已过期" value="已过期" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="filteredCerts" stripe border>
        <el-table-column prop="name" label="证照名称" width="140" />
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="certNumber" label="证照编号" width="200" />
        <el-table-column prop="issueDate" label="签发日期" width="120" />
        <el-table-column prop="expiryDate" label="到期日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="责任部门" width="120">
          <template #default="{ row }">
            {{ getDeptName(row.responsibleDeptId) }}
          </template>
        </el-table-column>
        <el-table-column label="负责人" width="100">
          <template #default="{ row }">
            {{ getEmployeeName(row.responsiblePersonId) }}
          </template>
        </el-table-column>
        <el-table-column prop="inspectionCycle" label="年检周期(月)" width="120" />
        <el-table-column label="关键证照" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isCritical ? 'danger' : 'info'">
              {{ row.isCritical ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewHistory(row.id)">历史</el-button>
            <el-button size="small" type="primary" @click="editCert(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="deleteCert(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑证照' : '新增证照'" width="700px">
      <el-form :model="certForm" :rules="rules" ref="certFormRef" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="证照名称" prop="name">
              <el-input v-model="certForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-input v-model="certForm.type" placeholder="如：经营证照、税务证照" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="证照编号" prop="certNumber">
              <el-input v-model="certForm.certNumber" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="年检周期(月)" prop="inspectionCycle">
              <el-input-number v-model="certForm.inspectionCycle" :min="1" :max="120" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="签发日期" prop="issueDate">
              <el-date-picker v-model="certForm.issueDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="到期日期" prop="expiryDate">
              <el-date-picker v-model="certForm.expiryDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="责任部门" prop="responsibleDeptId">
              <el-select v-model="certForm.responsibleDeptId" style="width: 100%" @change="onDeptChange">
                <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="负责人" prop="responsiblePersonId">
              <el-select v-model="certForm.responsiblePersonId" style="width: 100%">
                <el-option v-for="emp in deptEmployees" :key="emp.id" :label="emp.name" :value="emp.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="上次年检日期">
              <el-date-picker v-model="certForm.lastInspectionDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="关键证照">
              <el-switch v-model="certForm.isCritical" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="certForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item v-if="isEdit" label="变更原因">
          <el-input v-model="certForm.changeReason" type="textarea" :rows="2" placeholder="请输入变更原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCert">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="historyDialogVisible" :title="`证照历史版本 - ${currentCertName}`" width="700px">
      <el-empty v-if="historyList.length === 0" description="暂无历史变更记录" />
      <el-table v-else :data="historyList" size="small" stripe border>
        <el-table-column prop="version" label="版本" width="100" />
        <el-table-column prop="changeReason" label="变更原因" />
        <el-table-column prop="changedBy" label="变更人" width="120" />
        <el-table-column prop="changeDate" label="变更日期" width="120" />
        <el-table-column prop="oldValue" label="原值（到期日期）" width="180" />
        <el-table-column prop="newValue" label="新值（到期日期）" width="180" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getCertificates, addCertificate, updateCertificate, deleteCertificate, getCertificateHistory
} from '../api/certificate'
import { getDepartments, getEmployees } from '../api/employee'

const certificates = ref([])
const departments = ref([])
const employees = ref([])
const historyList = ref([])
const currentCertName = ref('')

const filterForm = reactive({
  name: '',
  status: ''
})

const dialogVisible = ref(false)
const historyDialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref('')
const certFormRef = ref(null)

const certForm = reactive({
  name: '',
  type: '',
  certNumber: '',
  issueDate: '',
  expiryDate: '',
  responsibleDeptId: '',
  responsiblePersonId: '',
  inspectionCycle: 12,
  lastInspectionDate: '',
  description: '',
  isCritical: false,
  changeReason: ''
})

const rules = {
  name: [{ required: true, message: '请输入证照名称', trigger: 'blur' }],
  type: [{ required: true, message: '请输入类型', trigger: 'blur' }],
  certNumber: [{ required: true, message: '请输入证照编号', trigger: 'blur' }],
  issueDate: [{ required: true, message: '请选择签发日期', trigger: 'change' }],
  expiryDate: [{ required: true, message: '请选择到期日期', trigger: 'change' }],
  responsibleDeptId: [{ required: true, message: '请选择责任部门', trigger: 'change' }],
  responsiblePersonId: [{ required: true, message: '请选择负责人', trigger: 'change' }],
  inspectionCycle: [{ required: true, message: '请输入年检周期', trigger: 'blur' }]
}

const deptEmployees = computed(() => {
  return employees.value.filter(e => e.departmentId === certForm.responsibleDeptId)
})

const filteredCerts = computed(() => {
  return certificates.value.filter(c => {
    const nameMatch = !filterForm.name || c.name.includes(filterForm.name)
    const statusMatch = !filterForm.status || c.status === filterForm.status
    return nameMatch && statusMatch
  })
})

const getStatusType = (status) => {
  const map = { '有效': 'success', '即将到期': 'warning', '已过期': 'danger' }
  return map[status] || 'info'
}

const getDeptName = (deptId) => {
  const dept = departments.value.find(d => d.id === deptId)
  return dept ? dept.name : '-'
}

const getEmployeeName = (empId) => {
  const emp = employees.value.find(e => e.id === empId)
  return emp ? emp.name : '-'
}

const loadData = async () => {
  try {
    const [certs, depts, emps] = await Promise.all([
      getCertificates(), getDepartments(), getEmployees()
    ])
    certificates.value = certs
    departments.value = depts
    employees.value = emps
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

const resetFilter = () => {
  filterForm.name = ''
  filterForm.status = ''
  loadData()
}

const showAddDialog = () => {
  isEdit.value = false
  editId.value = ''
  Object.assign(certForm, {
    name: '',
    type: '',
    certNumber: '',
    issueDate: '',
    expiryDate: '',
    responsibleDeptId: '',
    responsiblePersonId: '',
    inspectionCycle: 12,
    lastInspectionDate: '',
    description: '',
    isCritical: false,
    changeReason: ''
  })
  dialogVisible.value = true
}

const editCert = (row) => {
  isEdit.value = true
  editId.value = row.id
  Object.assign(certForm, {
    name: row.name,
    type: row.type,
    certNumber: row.certNumber,
    issueDate: row.issueDate,
    expiryDate: row.expiryDate,
    responsibleDeptId: row.responsibleDeptId,
    responsiblePersonId: row.responsiblePersonId,
    inspectionCycle: row.inspectionCycle,
    lastInspectionDate: row.lastInspectionDate,
    description: row.description,
    isCritical: row.isCritical,
    changeReason: ''
  })
  dialogVisible.value = true
}

const onDeptChange = () => {
  certForm.responsiblePersonId = ''
}

const saveCert = async () => {
  try {
    await certFormRef.value.validate()
    if (isEdit.value) {
      await updateCertificate(editId.value, certForm)
      ElMessage.success('更新成功')
    } else {
      await addCertificate(certForm)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

const deleteCert = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该证照吗？', '确认', { type: 'warning' })
    await deleteCertificate(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const viewHistory = async (id) => {
  try {
    const cert = certificates.value.find(c => c.id === id)
    currentCertName.value = cert ? cert.name : ''
    historyList.value = await getCertificateHistory(id)
    historyDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取历史失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  color: #303133;
  margin: 0;
}

.filter-card {
  margin-bottom: 20px;
}
</style>
