<template>
  <div class="dashboard">
    <h2 class="page-title">数据概览</h2>

    <el-row :gutter="20" class="stats-row">
      <el-col :span="4.8">
        <el-card class="stat-card valid">
          <div class="stat-icon">
            <el-icon :size="40"><CircleCheck /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.validCount }}</div>
            <div class="stat-label">有效证照</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4.8">
        <el-card class="stat-card warning">
          <div class="stat-icon">
            <el-icon :size="40"><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.expiringCount }}</div>
            <div class="stat-label">即将到期</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4.8">
        <el-card class="stat-card danger">
          <div class="stat-icon">
            <el-icon :size="40"><CircleClose /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.expiredCount }}</div>
            <div class="stat-label">已过期</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4.8">
        <el-card class="stat-card info">
          <div class="stat-icon">
            <el-icon :size="40"><List /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.pendingTasks }}</div>
            <div class="stat-label">待办任务</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="4.8">
        <el-card class="stat-card danger-outline">
          <div class="stat-icon">
            <el-icon :size="40"><AlarmClock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.overdueTasks }}</div>
            <div class="stat-label">续办超时</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span>即将到期证照</span>
              <el-button type="primary" size="small" @click="refreshData">刷新</el-button>
            </div>
          </template>
          <el-table :data="expiringCerts" size="small" stripe>
            <el-table-column prop="name" label="证照名称" />
            <el-table-column prop="certNumber" label="证照编号" />
            <el-table-column prop="expiryDate" label="到期日期" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span>待办续办任务</span>
              <el-button type="primary" size="small" @click="generateTasks">生成续办任务</el-button>
            </div>
          </template>
          <el-table :data="pendingTasks" size="small" stripe>
            <el-table-column prop="certificateName" label="证照名称" />
            <el-table-column prop="assigneeName" label="负责人" />
            <el-table-column prop="dueDate" label="应完成日期" />
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag :type="row.isOverdue ? 'danger' : 'warning'">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="section-card">
          <template #header>
            <div class="card-header">
              <span>续办超时任务（已超过应完成日期）</span>
              <el-tag type="danger">风险预警</el-tag>
            </div>
          </template>
          <el-table :data="overdueTasks" size="small" stripe>
            <el-table-column prop="certificateName" label="证照名称" />
            <el-table-column prop="assigneeName" label="负责人" />
            <el-table-column prop="dueDate" label="应完成日期" />
            <el-table-column prop="status" label="当前状态">
              <template #default="{ row }">
                <el-tag type="danger">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="超时天数">
              <template #default="{ row }">
                <el-tag type="danger">{{ getOverdueDays(row.dueDate) }} 天</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="section-card">
      <template #header>
        <span>业务合规状态</span>
      </template>
      <el-table :data="businesses" size="small" stripe>
        <el-table-column prop="name" label="业务名称" />
        <el-table-column prop="description" label="业务描述" />
        <el-table-column prop="status" label="合规状态">
          <template #default="{ row }">
            <el-tag :type="getBusinessStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="checkCompliance(row.id)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="complianceDialogVisible" title="合规详情" width="600px">
      <div v-if="currentCompliance">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="业务名称">{{ currentCompliance.businessName }}</el-descriptions-item>
          <el-descriptions-item label="整体状态">
            <el-tag :type="currentCompliance.isCompliant ? 'success' : 'danger'">
              {{ currentCompliance.overallStatus }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-table :data="currentCompliance.certDetails" size="small" style="margin-top: 20px">
          <el-table-column prop="certName" label="证照名称" />
          <el-table-column prop="expiryDate" label="到期日期" />
          <el-table-column prop="status" label="证照状态" />
          <el-table-column prop="isValid" label="是否有效">
            <template #default="{ row }">
              <el-tag :type="row.isValid ? 'success' : 'danger'">
                {{ row.isValid ? '有效' : '无效' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { CircleCheck, Warning, CircleClose, List, AlarmClock } from '@element-plus/icons-vue'
import { getCertificates, getExpiringCertificates, getExpiredCertificates } from '../api/certificate'
import { getTasks, generateRenewalTasks, getOverdueTasks } from '../api/task'
import { getBusinesses, checkCompliance as checkBizCompliance } from '../api/business'

const stats = ref({
  validCount: 0,
  expiringCount: 0,
  expiredCount: 0,
  pendingTasks: 0,
  overdueTasks: 0
})

const expiringCerts = ref([])
const pendingTasks = ref([])
const overdueTasks = ref([])
const businesses = ref([])
const complianceDialogVisible = ref(false)
const currentCompliance = ref(null)

const getStatusType = (status) => {
  const map = { '有效': 'success', '即将到期': 'warning', '已过期': 'danger' }
  return map[status] || 'info'
}

const getBusinessStatusType = (status) => {
  const map = { '正常': 'success', '警告': 'warning', '受限': 'danger' }
  return map[status] || 'info'
}

const getOverdueDays = (dueDate) => {
  const today = new Date()
  const due = new Date(dueDate)
  const diff = Math.floor((today - due) / (1000 * 60 * 60 * 24))
  return Math.max(0, diff)
}

const loadData = async () => {
  try {
    const [certs, expiring, expired, tasks, bizList, overdueList] = await Promise.all([
      getCertificates(),
      getExpiringCertificates(30),
      getExpiredCertificates(),
      getTasks(),
      getBusinesses(),
      getOverdueTasks()
    ])

    stats.value = {
      validCount: certs.filter(c => c.status === '有效').length,
      expiringCount: expiring.length,
      expiredCount: expired.length,
      pendingTasks: tasks.filter(t => t.status !== '完成').length,
      overdueTasks: overdueList.length
    }

    expiringCerts.value = expiring
    pendingTasks.value = tasks.filter(t => t.status !== '完成')
    overdueTasks.value = overdueList
    businesses.value = bizList
  } catch (e) {
    ElMessage.error('加载数据失败')
  }
}

const refreshData = () => {
  loadData()
  ElMessage.success('刷新成功')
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

const checkCompliance = async (id) => {
  try {
    currentCompliance.value = await checkBizCompliance(id)
    complianceDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取合规状态失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.page-title {
  font-size: 24px;
  margin-bottom: 20px;
  color: #303133;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 8px;
  overflow: hidden;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-card.valid .stat-icon {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.stat-card.warning .stat-icon {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.stat-card.danger .stat-icon {
  background: linear-gradient(135deg, #f56c6c, #f78989);
}

.stat-card.info .stat-icon {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.stat-card.danger-outline .stat-icon {
  background: linear-gradient(135deg, #c00, #ff3333);
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.section-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
