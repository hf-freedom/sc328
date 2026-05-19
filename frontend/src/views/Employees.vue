<template>
  <div class="employees">
    <h2 class="page-title">人员管理</h2>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>部门列表</span>
            </div>
          </template>
          <el-table :data="departments" size="small" stripe border>
            <el-table-column prop="name" label="部门名称" width="180" />
            <el-table-column label="部门经理" width="140">
              <template #default="{ row }">
                {{ getManagerName(row.managerId) }}
              </template>
            </el-table-column>
            <el-table-column label="员工数量" width="100">
              <template #default="{ row }">
                {{ row.employeeIds?.length || 0 }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>员工列表</span>
              <el-button type="primary" size="small" @click="showAddDialog">
                <el-icon><Plus /></el-icon>
                新增员工
              </el-button>
            </div>
          </template>
          <el-table :data="employees" size="small" stripe border>
            <el-table-column prop="name" label="姓名" width="120" />
            <el-table-column label="部门" width="120">
              <template #default="{ row }">
                {{ getDeptName(row.departmentId) }}
              </template>
            </el-table-column>
            <el-table-column prop="position" label="职位" width="140" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isActive ? 'success' : 'info'">
                  {{ row.isActive ? '在职' : '离职' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button
                  v-if="row.isActive"
                  size="small"
                  type="warning"
                  @click="markResigned(row)"
                >
                  标记离职
                </el-button>
                <el-button size="small" type="danger" @click="deleteEmp(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑员工' : '新增员工'" width="500px">
      <el-form :model="empForm" :rules="rules" ref="empFormRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="empForm.name" />
        </el-form-item>
        <el-form-item label="部门" prop="departmentId">
          <el-select v-model="empForm.departmentId" style="width: 100%">
            <el-option v-for="dept in departments" :key="dept.id" :label="dept.name" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职位" prop="position">
          <el-input v-model="empForm.position" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveEmp">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getEmployees, addEmployee, updateEmployee, deleteEmployee, getDepartments
} from '../api/employee'

const employees = ref([])
const departments = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref('')
const empFormRef = ref(null)

const empForm = reactive({
  name: '',
  departmentId: '',
  position: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  departmentId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  position: [{ required: true, message: '请输入职位', trigger: 'blur' }]
}

const getDeptName = (deptId) => {
  const dept = departments.value.find(d => d.id === deptId)
  return dept ? dept.name : '-'
}

const getManagerName = (managerId) => {
  const emp = employees.value.find(e => e.id === managerId)
  return emp ? emp.name : '-'
}

const loadData = async () => {
  try {
    const [emps, depts] = await Promise.all([getEmployees(), getDepartments()])
    employees.value = emps
    departments.value = depts
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

const showAddDialog = () => {
  isEdit.value = false
  editId.value = ''
  Object.assign(empForm, { name: '', departmentId: '', position: '' })
  dialogVisible.value = true
}

const saveEmp = async () => {
  try {
    await empFormRef.value.validate()
    await addEmployee(empForm)
    ElMessage.success('新增成功')
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

const markResigned = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要将 ${row.name} 标记为离职吗？其未完成的任务将自动转交给部门主管。`,
      '确认',
      { type: 'warning' }
    )
    const emp = { ...row, isActive: false }
    await updateEmployee(row.id, emp)
    ElMessage.success('标记成功，任务已自动转交')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const deleteEmp = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该员工吗？', '确认', { type: 'warning' })
    await deleteEmployee(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-title {
  font-size: 24px;
  color: #303133;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
