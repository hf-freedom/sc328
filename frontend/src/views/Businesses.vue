<template>
  <div class="businesses">
    <div class="page-header">
      <h2 class="page-title">业务管理</h2>
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon>
        新增业务
      </el-button>
    </div>

    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" size="small">
        <el-form-item label="业务名称">
          <el-input v-model="filterForm.name" placeholder="请输入业务名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterForm.status" placeholder="请选择状态" clearable>
            <el-option label="正常" value="正常" />
            <el-option label="警告" value="警告" />
            <el-option label="受限" value="受限" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="filteredBusinesses" stripe border>
        <el-table-column prop="name" label="业务名称" width="180" />
        <el-table-column prop="description" label="业务描述" />
        <el-table-column label="依赖证照" min-width="200">
          <template #default="{ row }">
            <div class="cert-tags">
              <el-tag
                v-for="certId in row.requiredCertIds"
                :key="certId"
                :type="getCertStatusType(certId)"
                style="margin-right: 5px; margin-bottom: 5px"
              >
                {{ getCertName(certId) }}
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="合规状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getBusinessStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="checkCompliance(row.id)">合规检查</el-button>
            <el-button size="small" @click="applyBusiness(row)">申请业务</el-button>
            <el-button size="small" type="danger" @click="deleteBiz(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>业务申请记录</span>
      </template>
      <el-table :data="applications" size="small" stripe border>
        <el-table-column prop="businessName" label="业务名称" width="180" />
        <el-table-column prop="applicantName" label="申请人" width="100" />
        <el-table-column prop="applyDate" label="申请日期" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === '已通过' ? 'success' : 'danger'">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rejectReason" label="拒绝原因" />
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑业务' : '新增业务'" width="600px">
      <el-form :model="bizForm" :rules="rules" ref="bizFormRef" label-width="100px">
        <el-form-item label="业务名称" prop="name">
          <el-input v-model="bizForm.name" />
        </el-form-item>
        <el-form-item label="业务描述" prop="description">
          <el-input v-model="bizForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="依赖证照" prop="requiredCertIds">
          <el-select v-model="bizForm.requiredCertIds" multiple style="width: 100%" placeholder="请选择依赖的证照">
            <el-option v-for="cert in certificates" :key="cert.id" :label="cert.name" :value="cert.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBiz">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="complianceDialogVisible" title="合规检查详情" width="650px">
      <div v-if="currentCompliance">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="业务名称">{{ currentCompliance.businessName }}</el-descriptions-item>
          <el-descriptions-item label="整体状态">
            <el-tag :type="currentCompliance.isCompliant ? 'success' : 'danger'">
              {{ currentCompliance.overallStatus }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        <el-table :data="currentCompliance.certDetails" size="small" style="margin-top: 20px" border>
          <el-table-column prop="certName" label="证照名称" />
          <el-table-column prop="expiryDate" label="到期日期" width="120" />
          <el-table-column prop="status" label="证照状态" width="100" />
          <el-table-column prop="isValid" label="是否有效" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isValid ? 'success' : 'danger'">
                {{ row.isValid ? '有效' : '无效' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="applyDialogVisible" :title="`业务申请 - ${applyBusinessInfo?.name}`" width="650px">
      <div v-if="applyBusinessInfo && applyCompliance">
        <el-alert
          :title="applyCompliance.isCompliant ? '当前业务合规，可以正常申请' : '当前业务存在证照问题，申请将被拒绝'"
          :type="applyCompliance.isCompliant ? 'success' : 'error'"
          :closable="false"
          style="margin-bottom: 20px"
        />

        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="业务名称">{{ applyBusinessInfo.name }}</el-descriptions-item>
          <el-descriptions-item label="业务描述">{{ applyBusinessInfo.description }}</el-descriptions-item>
          <el-descriptions-item label="合规状态">
            <el-tag :type="applyCompliance.isCompliant ? 'success' : 'danger'">
              {{ applyCompliance.overallStatus }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="依赖证照数量">{{ applyCompliance.certDetails.length }} 个</el-descriptions-item>
        </el-descriptions>

        <el-divider content-position="left">依赖证照清单</el-divider>

        <el-table :data="applyCompliance.certDetails" size="small" border style="margin-bottom: 20px">
          <el-table-column prop="certName" label="证照名称" />
          <el-table-column prop="expiryDate" label="到期日期" width="120" />
          <el-table-column prop="status" label="证照状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getCertStatusTypeByName(row.status)">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isValid" label="是否有效" width="100">
            <template #default="{ row }">
              <el-tag :type="row.isValid ? 'success' : 'danger'">
                {{ row.isValid ? '有效' : '无效' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>

        <div v-if="!applyCompliance.isCompliant" class="restriction-reason">
          <el-alert
            title="限制原因"
            type="error"
            :closable="false"
          >
            <template #default>
              <ul style="margin: 0; padding-left: 20px">
                <li v-for="(detail, index) in invalidCerts" :key="index">
                  <strong>{{ detail.certName }}</strong>
                  <span v-if="detail.status === '已过期'">已过期（到期日期：{{ detail.expiryDate }}）</span>
                  <span v-else-if="detail.status === '即将到期'">即将到期（到期日期：{{ detail.expiryDate }}）</span>
                  <span v-else>状态异常：{{ detail.status }}</span>
                </li>
              </ul>
            </template>
          </el-alert>
        </div>

        <el-divider content-position="left">申请信息</el-divider>

        <el-form :model="applyForm" label-width="100px">
          <el-form-item label="申请人姓名">
            <el-input v-model="applyForm.applicantName" placeholder="请输入申请人姓名" />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="applyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitApply">提交申请</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getBusinesses, addBusiness, updateBusiness, deleteBusiness,
  checkCompliance as checkBizComplianceAPI, applyBusiness as applyBiz, getApplications
} from '../api/business'
import { getCertificates } from '../api/certificate'

const businesses = ref([])
const certificates = ref([])
const applications = ref([])
const currentCompliance = ref(null)
const applyBusinessInfo = ref(null)
const applyCompliance = ref(null)

const filterForm = reactive({
  name: '',
  status: ''
})

const dialogVisible = ref(false)
const complianceDialogVisible = ref(false)
const applyDialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref('')
const applyBizId = ref('')
const bizFormRef = ref(null)

const bizForm = reactive({
  name: '',
  description: '',
  requiredCertIds: []
})

const applyForm = reactive({
  applicantName: ''
})

const rules = {
  name: [{ required: true, message: '请输入业务名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入业务描述', trigger: 'blur' }],
  requiredCertIds: [{ required: true, message: '请选择依赖证照', trigger: 'change' }]
}

const filteredBusinesses = computed(() => {
  return businesses.value.filter(b => {
    const nameMatch = !filterForm.name || b.name.includes(filterForm.name)
    const statusMatch = !filterForm.status || b.status === filterForm.status
    return nameMatch && statusMatch
  })
})

const getCertName = (certId) => {
  const cert = certificates.value.find(c => c.id === certId)
  return cert ? cert.name : certId
}

const getCertStatusType = (certId) => {
  const cert = certificates.value.find(c => c.id === certId)
  if (!cert) return 'info'
  const map = { '有效': 'success', '即将到期': 'warning', '已过期': 'danger' }
  return map[cert.status] || 'info'
}

const getBusinessStatusType = (status) => {
  const map = { '正常': 'success', '警告': 'warning', '受限': 'danger' }
  return map[status] || 'info'
}

const getCertStatusTypeByName = (status) => {
  const map = { '有效': 'success', '即将到期': 'warning', '已过期': 'danger' }
  return map[status] || 'info'
}

const invalidCerts = computed(() => {
  if (!applyCompliance.value) return []
  return applyCompliance.value.certDetails.filter(d => !d.isValid)
})

const loadData = async () => {
  try {
    const [bizList, certList, appList] = await Promise.all([
      getBusinesses(), getCertificates(), getApplications()
    ])
    businesses.value = bizList
    certificates.value = certList
    applications.value = appList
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
  Object.assign(bizForm, { name: '', description: '', requiredCertIds: [] })
  dialogVisible.value = true
}

const saveBiz = async () => {
  try {
    await bizFormRef.value.validate()
    if (isEdit.value) {
      await updateBusiness(editId.value, bizForm)
      ElMessage.success('更新成功')
    } else {
      await addBusiness(bizForm)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error(e.message || '保存失败')
  }
}

const deleteBiz = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该业务吗？', '确认', { type: 'warning' })
    await deleteBusiness(id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const checkCompliance = async (id) => {
  try {
    currentCompliance.value = await checkBizComplianceAPI(id)
    complianceDialogVisible.value = true
  } catch (e) {
    ElMessage.error('检查失败')
  }
}

const applyBusiness = async (row) => {
  try {
    applyBizId.value = row.id
    applyForm.applicantName = ''
    applyBusinessInfo.value = row
    applyCompliance.value = await checkBizComplianceAPI(row.id)
    applyDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取业务信息失败')
  }
}

const submitApply = async () => {
  try {
    const result = await applyBiz(applyBizId.value, {
      applicantId: 'USER001',
      applicantName: applyForm.applicantName
    })
    if (result.status === '已通过') {
      ElMessage.success('业务申请通过！')
    } else {
      ElMessage.warning(`申请被拒绝：${result.rejectReason}`)
    }
    applyDialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('申请失败')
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

.cert-tags {
  display: flex;
  flex-wrap: wrap;
}
</style>
