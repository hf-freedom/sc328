<template>
  <div class="tasks">
    <div class="page-header">
      <h2 class="page-title">续办任务</h2>
      <el-button type="primary" @click="generateTasks">
        <el-icon><Refresh /></el-icon>
        生成续办任务
      </el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" size="small">
        <el-form-item label="任务状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="材料准备" value="材料准备" />
            <el-option label="提交审核" value="提交审核" />
            <el-option label="结果确认" value="结果确认" />
            <el-option label="完成" value="完成" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="filterForm.assigneeId" placeholder="请选择负责人" clearable>
            <el-option v-for="emp in employees" :key="emp.id" :label="emp.name" :value="emp.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="filteredTasks" stripe border>
        <el-table-column prop="certificateName" label="证照名称" width="160" />
        <el-table-column prop="type" label="任务类型" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getTaskStatusType(row.status)" :effect="row.isOverdue ? 'dark' : 'light'">
              {{ row.status }}
              <el-icon v-if="row.isOverdue" style="margin-left: 4px"><WarningFilled /></el-icon>
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assigneeName" label="负责人" width="100" />
        <el-table-column prop="dueDate" label="应完成日期" width="120" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="320" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">详情</el-button>
            <el-button size="small" type="primary" @click="processTask(row)">处理</el-button>
            <el-button size="small" @click="reassignTask(row)">转交</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="processDialogVisible" :title="`处理任务 - ${currentTask?.certificateName}`" width="650px">
      <div v-if="currentTask">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="证照名称">{{ currentTask.certificateName }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">{{ currentTask.status }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ currentTask.assigneeName }}</el-descriptions-item>
          <el-descriptions-item label="应完成日期">{{ currentTask.dueDate }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">各阶段处理结果</el-divider>

        <el-form :model="currentTask" label-width="120px" size="small">
          <el-form-item label="材料准备结果">
            <el-input
              v-model="currentTask.materialPreparationNote"
              type="textarea"
              :rows="2"
              placeholder="材料准备阶段的处理结果"
              :disabled="currentTask.status === '材料准备'"
            />
          </el-form-item>
          <el-form-item label="提交审核结果">
            <el-input
              v-model="currentTask.submissionNote"
              type="textarea"
              :rows="2"
              placeholder="提交审核阶段的处理结果"
              :disabled="currentTask.status === '材料准备' || currentTask.status === '提交审核'"
            />
          </el-form-item>
          <el-form-item label="结果确认结果">
            <el-input
              v-model="currentTask.resultNote"
              type="textarea"
              :rows="2"
              placeholder="结果确认阶段的处理结果"
              :disabled="currentTask.status !== '完成'"
            />
          </el-form-item>
        </el-form>

        <el-divider content-position="left">当前处理</el-divider>

        <el-form :model="processForm" label-width="120px">
          <el-form-item label="下一步状态">
            <el-select v-model="processForm.status" style="width: 100%">
              <el-option v-for="s in nextStatuses" :key="s" :label="s" :value="s" />
            </el-select>
          </el-form-item>
          <el-form-item label="处理备注">
            <el-input v-model="processForm.note" type="textarea" :rows="3" placeholder="请输入当前阶段的处理结果备注" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="processDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveProcess">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reassignDialogVisible" title="转交任务" width="500px">
      <el-form :model="reassignForm" label-width="100px">
        <el-form-item label="转交至">
          <el-select v-model="reassignForm.assigneeId" style="width: 100%">
            <el-option v-for="emp in employees" :key="emp.id" :label="emp.name" :value="emp.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reassignDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveReassign">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" :title="`任务详情 - ${currentTask?.certificateName}`" width="600px">
      <div v-if="currentTask">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="证照名称">{{ currentTask.certificateName }}</el-descriptions-item>
          <el-descriptions-item label="任务类型">{{ currentTask.type }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="getTaskStatusType(currentTask.status)" :effect="currentTask.isOverdue ? 'dark' : 'light'">
              {{ currentTask.status }}
              <el-icon v-if="currentTask.isOverdue" style="margin-left: 4px"><WarningFilled /></el-icon>
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="负责人">{{ currentTask.assigneeName }}</el-descriptions-item>
          <el-descriptions-item label="应完成日期">{{ currentTask.dueDate }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentTask.createTime }}</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">各阶段处理结果</el-divider>

        <el-form label-width="120px" size="small">
          <el-form-item label="材料准备结果">
            <el-input
              :value="currentTask.materialPreparationNote || '暂无'"
              type="textarea"
              :rows="2"
              disabled
            />
          </el-form-item>
          <el-form-item label="提交审核结果">
            <el-input
              :value="currentTask.submissionNote || '暂无'"
              type="textarea"
              :rows="2"
              disabled
            />
          </el-form-item>
          <el-form-item label="结果确认结果">
            <el-input
              :value="currentTask.resultNote || '暂无'"
              type="textarea"
              :rows="2"
              disabled
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button v-if="currentTask && currentTask.status !== '完成'" type="primary" @click="goToProcess">
          去处理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTasks, updateTaskStatus, reassignTask as reassignTaskAPI, generateRenewalTasks } from '../api/task'
import { getEmployees } from '../api/employee'

const tasks = ref([])
const employees = ref([])

const filterForm = reactive({
  status: '',
  assigneeId: ''
})

const processDialogVisible = ref(false)
const reassignDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentTask = ref(null)
const currentTaskId = ref('')

const processForm = reactive({
  status: '',
  note: ''
})

const reassignForm = reactive({
  assigneeId: ''
})

const statusFlow = {
  '材料准备': ['提交审核', '完成'],
  '提交审核': ['结果确认', '完成'],
  '结果确认': ['完成'],
  '完成': []
}

const nextStatuses = computed(() => {
  return currentTask.value ? statusFlow[currentTask.value.status] || [] : []
})

const filteredTasks = computed(() => {
  return tasks.value.filter(t => {
    const statusMatch = !filterForm.status || t.status === filterForm.status
    const assigneeMatch = !filterForm.assigneeId || t.assigneeId === filterForm.assigneeId
    return statusMatch && assigneeMatch
  })
})

const getTaskStatusType = (status) => {
  const map = {
    '材料准备': 'info',
    '提交审核': 'warning',
    '结果确认': 'primary',
    '完成': 'success'
  }
  return map[status] || 'info'
}

const loadData = async () => {
  try {
    const [taskList, empList] = await Promise.all([getTasks(), getEmployees()])
    tasks.value = taskList
    employees.value = empList
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

const resetFilter = () => {
  filterForm.status = ''
  filterForm.assigneeId = ''
  loadData()
}

const generateTasks = async () => {
  try {
    await generateRenewalTasks()
    ElMessage.success('续办任务生成成功')
    loadData()
  } catch (e) {
    ElMessage.error('生成失败')
  }
}

const processTask = (row) => {
  currentTask.value = row
  currentTaskId.value = row.id
  processForm.status = nextStatuses.value[0] || ''
  processForm.note = ''
  detailDialogVisible.value = false
  processDialogVisible.value = true
}

const viewDetail = (row) => {
  currentTask.value = row
  currentTaskId.value = row.id
  detailDialogVisible.value = true
}

const goToProcess = () => {
  detailDialogVisible.value = false
  processForm.status = nextStatuses.value[0] || ''
  processForm.note = ''
  processDialogVisible.value = true
}

const saveProcess = async () => {
  try {
    await updateTaskStatus(currentTaskId.value, processForm)
    ElMessage.success('处理成功')
    processDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('处理失败')
  }
}

const reassignTask = (row) => {
  currentTaskId.value = row.id
  reassignForm.assigneeId = ''
  reassignDialogVisible.value = true
}

const saveReassign = async () => {
  try {
    await reassignTaskAPI(currentTaskId.value, reassignForm)
    ElMessage.success('转交成功')
    reassignDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('转交失败')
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
