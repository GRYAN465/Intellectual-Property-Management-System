<template>
  <DashboardLayout pageTitle="审批页">
  <div class="approval-process-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">著作权申请审批</h1>
      <div class="page-subtitle">申请ID: {{ applicationId }}</div>
    </div>

    <!-- 主要内容区域 -->
    <div class="content-wrapper">
      <!-- 左侧：申请信息 -->
      <div class="left-panel">
        <!-- 根据状态显示不同的信息卡片 -->
        <div v-if="showBasicInfoCard" class="info-card basic">
          <div class="card-header">
            <h3 class="card-title">基本信息</h3>
            <span class="card-subtitle">申请的基本信息</span>
          </div>

          <div class="info-grid">
            <div class="info-row">
              <div class="info-item">
                <span class="label">作品名称：</span>
                <span class="value">{{ applicationData.ipName || '--' }}</span>
              </div>
              <div class="info-item">
                <span class="label">作品类型：</span>
                <span class="value">{{ getWorkTypeText(applicationData.workType) }}</span>
              </div>
            </div>

            <div class="info-row">
              <div class="info-item">
                <span class="label">第一作者：</span>
                <span class="value">{{ applicationData.firstAuthor || '--' }}</span>
              </div>
              <div class="info-item">
                <span class="label">作者数量：</span>
                <span class="value">{{ applicationData.authorCount || 0 }} 人</span>
              </div>
            </div>

            <div class="info-row">
              <div class="info-item">
                <span class="label">著作权人：</span>
                <span class="value">{{ applicationData.copyrightOwner || '--' }}</span>
              </div>
              <div class="info-item">
                <span class="label">权利人类型：</span>
                <span class="value">{{ getOwnerTypeText(applicationData.ownerType) }}</span>
              </div>
            </div>
          </div>

          <div class="card-footer">
            <span class="update-time">更新于 {{ formatDateTime(applicationData.updateTime) }}</span>
          </div>
        </div>

        <!-- 文件信息卡片 -->
        <div class="info-card file">
          <div class="card-header">
            <h3 class="card-title">文件信息</h3>
            <span class="card-subtitle">上传的文件</span>
          </div>

          <div class="file-list">
            <div class="file-item" @click="previewFile('certificate')">
              <div class="file-icon-container">
                <el-icon class="file-icon"><Document /></el-icon>
              </div>
              <div class="file-details">
                <div class="file-name">著作权证书文件</div>
                <div class="file-time">上传: {{ formatDateTime(applicationData.createTime) }}</div>
              </div>
              <el-button type="primary" text class="preview-btn">预览</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧：审批流程 -->
      <div class="right-panel">
        <!-- 审批流程卡片 -->
        <div class="process-card">
          <div class="card-header">
            <h3 class="card-title">审批流程</h3>
            <div class="current-step">当前: {{ getCurrentStepText(currentStep) }}</div>
          </div>

          <!-- 横向流程图 -->
          <div class="process-flow">
            <div
                v-for="(step, index) in approvalSteps"
                :key="index"
                class="step-container"
                :class="{
            'active': isCurrentStep(step.step),
            'completed': isStepCompleted(step.step),
            'pending': isStepPending(step.step),
            'rejected': isStepRejected(step.step)
          }"
            >
              <div class="step-icon">
                <el-icon v-if="isStepCompleted(step.step)" class="completed-icon">
                  <Check />
                </el-icon>
                <el-icon v-else-if="isStepRejected(step.step)" class="rejected-icon">
                  <Close />
                </el-icon>
                <div v-else class="step-number">
                  {{ step.step + 1 }}
                </div>
              </div>
              <div class="step-info">
                <div class="step-title">{{ step.title }}</div>
                <div class="step-desc">{{ getStepDescription(step) }}</div>
                <div v-if="step.time" class="step-time">{{ formatDate(step.time) }}</div>
                <div v-if="step.approver" class="step-approver">{{ step.approver }}</div>
                <div v-if="step.comment" class="step-comment" :title="step.comment">
                  <el-icon><ChatLineRound /></el-icon>
                  <span>有审批意见</span>
                </div>
              </div>

              <!-- 连接线 -->
              <div v-if="index < approvalSteps.length - 1" class="step-connector"></div>
            </div>
          </div>

          <!-- 流程状态图例 -->
          <div class="process-legend">
            <div class="legend-item">
              <div class="legend-icon current"></div>
              <span>当前步骤</span>
            </div>
            <div class="legend-item">
              <div class="legend-icon completed"></div>
              <span>已完成</span>
            </div>
            <div class="legend-item">
              <div class="legend-icon pending"></div>
              <span>未开始</span>
            </div>
            <div class="legend-item">
              <div class="legend-icon rejected"></div>
              <span>已驳回</span>
            </div>
          </div>
        </div>

        <!-- 审批操作卡片 -->
<!--        v-if="showApprovalActions"-->
        <div  class="action-card">
          <div class="card-header">
            <h3 class="card-title">审批操作</h3>
            <span class="card-subtitle">请填写审批意见</span>
          </div>

          <div class="approval-form">
            <el-form
                ref="approvalFormRef"
                :model="approvalForm"
                :rules="approvalRules"
                label-width="80px"
                size="large"
            >
              <el-form-item label="审批意见" prop="comment">
                <el-input
                    v-model="approvalForm.comment"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入审批意见（可选）"
                    maxlength="200"
                    show-word-limit
                />
              </el-form-item>

              <div class="action-buttons">
                <el-button
                    v-if="showRejectButton"
                    type="danger"
                    class="reject-btn"
                    @click="handleReject"
                    :loading="loading"
                >
                  驳回申请
                </el-button>
<!--                v-if="showApproveButton"-->
                <el-button

                    type="success"
                    class="approve-btn"
                    @click="handleApprove"
                    :loading="loading"
                >
                  通过审批
                </el-button>
              </div>
            </el-form>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部操作栏 -->
    <div class="footer-actions">
      <el-button @click="goBack" :disabled="loading">
        返回列表
      </el-button>
      <el-button
          v-if="showResubmitButton"
          type="warning"
          @click="handleResubmit"
          :loading="loading"
      >
        重新提交
      </el-button>
      <el-button
          v-if="showWithdrawButton"
          type="warning"
          @click="handleWithdraw"
          :loading="loading"
      >
        撤回申请
      </el-button>
    </div>

    <!-- 文件预览对话框 -->
    <el-dialog
        v-model="previewDialogVisible"
        :title="previewDialogTitle"
        width="80%"
        top="5vh"
    >
      <div class="preview-content">
        <div class="file-preview">
          <div class="preview-placeholder">
            <el-icon><Document /></el-icon>
            <p>文件预览</p>
            <p class="preview-hint">这里可以集成PDF预览组件或其他文件预览组件</p>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="previewDialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="downloadFile">下载文件</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 驳回原因对话框 -->
    <el-dialog
        v-model="rejectDialogVisible"
        title="请输入驳回原因"
        width="500px"
    >
      <el-input
          v-model="rejectReason"
          type="textarea"
          :rows="4"
          placeholder="请详细说明驳回原因，以便申请人修改后重新提交"
          maxlength="500"
          show-word-limit
      />
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmReject">确认驳回</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
  </DashboardLayout>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  ElMessage,
  ElMessageBox,
  ElLoading
} from 'element-plus'
import {
  Document,
  Check,
  Close,
  ChatLineRound
} from '@element-plus/icons-vue'
import DashboardLayout from "@/components/DashboardLayout.vue";
import { approveApplication} from '@/api/approveApi'
const route = useRoute()
const router = useRouter()

// 申请ID
const applicationId = ref(route.params.id || '')

// 从后端获取的申请数据
const applicationData = ref({})

// 从后端获取的审批流程数据
const approvalProcessData = ref({})

// 审批步骤定义（从后端获取）
const approvalSteps = ref([
  {
    step: 0,
    title: '草稿',
    description: '申请创建',
    status: 'completed', // completed, pending, rejected
    time: null,
    approver: null,
    comment: null
  },
  {
    step: 1,
    title: '申请中',
    description: '已提交申请',
    status: 'completed',
    time: null,
    approver: null,
    comment: null
  },
  {
    step: 2,
    title: '组长审批',
    description: '组长审核中',
    status: 'pending', // 从后端获取实际状态
    time: null,
    approver: null,
    comment: null
  },
  {
    step: 3,
    title: '管理员审批',
    description: '待管理员审批',
    status: 'pending',
    time: null,
    approver: null,
    comment: null
  },
  {
    step: 4,
    title: '已归档',
    description: '审批完成',
    status: 'pending',
    time: null,
    approver: null,
    comment: null
  }
])

// 审批表单
const approvalForm = reactive({
  comment: ''
})

// 驳回原因
const rejectReason = ref('')

// 对话框控制
const previewDialogVisible = ref(false)
const previewFileType = ref('certificate')
const rejectDialogVisible = ref(false)

// 当前审批步骤（根据后端数据计算）
const currentStep = computed(() => {
  // 找到第一个状态为 pending 的步骤
  const pendingStep = approvalSteps.value.find(step => step.status === 'pending')
  return pendingStep ? pendingStep.step : approvalSteps.value.length - 1
})

// 是否被驳回
const isRejected = computed(() => {
  return approvalSteps.value.some(step => step.status === 'rejected')
})

// 驳回的步骤
const rejectedStep = computed(() => {
  return approvalSteps.value.find(step => step.status === 'rejected')
})

// 计算属性
const statusText = computed(() => {
  if (isRejected.value) {
    return '已驳回'
  }

  const current = approvalSteps.value.find(step => step.step === currentStep.value)
  if (current) {
    const statusMap = {
      'completed': '已完成',
      'pending': '进行中',
      'rejected': '已驳回'
    }
    return `${current.title} ${statusMap[current.status] || ''}`
  }
  return '未知状态'
})

const statusTagType = computed(() => {
  if (isRejected.value) return 'danger'

  const current = approvalSteps.value.find(step => step.step === currentStep.value)
  if (current) {
    const typeMap = {
      'completed': 'success',
      'pending': 'warning',
      'rejected': 'danger'
    }
    return typeMap[current.status] || 'info'
  }
  return 'info'
})

// 步骤状态判断
const isCurrentStep = (step) => {
  return step === currentStep.value
}

const isStepCompleted = (step) => {
  const stepData = approvalSteps.value.find(s => s.step === step)
  return stepData?.status === 'completed'
}

const isStepPending = (step) => {
  const stepData = approvalSteps.value.find(s => s.step === step)
  return stepData?.status === 'pending'
}

const isStepRejected = (step) => {
  const stepData = approvalSteps.value.find(s => s.step === step)
  return stepData?.status === 'rejected'
}

// 获取步骤描述
const getStepDescription = (step) => {
  // 如果是被驳回的步骤，显示驳回原因
  if (step.status === 'rejected' && step.comment) {
    return `已驳回: ${step.comment}`
  }

  // 如果是当前步骤，根据状态显示不同描述
  if (step.step === currentStep.value) {
    if (step.status === 'pending') {
      return '待审批'
    } else if (step.status === 'completed') {
      return '已完成'
    }
  }

  return step.description
}

// 当前步骤文本
const getCurrentStepText = () => {
  const current = approvalSteps.value.find(step => step.step === currentStep.value)
  if (current) {
    const statusMap = {
      'completed': '已完成',
      'pending': '待审批',
      'rejected': '已驳回'
    }
    return `${current.title} (${statusMap[current.status] || ''})`
  }
  return '未知步骤'
}

// 页面加载
onMounted(() => {
  loadApplicationData()
})

// 加载申请数据
const loadApplicationData = async () => {
  const loadingInstance = ElLoading.service({
    lock: true,
    text: '加载申请数据中...',
    background: 'rgba(0, 0, 0, 0.7)'
  })

  try {
    // 1. 获取申请基本信息
    // const appResponse = await getApplicationById(applicationId.value)
    // applicationData.value = appResponse.data

    // 2. 获取审批流程数据
    // const processResponse = await getApprovalProcess(applicationId.value)
    // approvalProcessData.value = processResponse.data

    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))

    // 模拟从后端获取的数据
    const mockProcessData = {
      applicationId: applicationId.value,
      steps: [
        {
          step: 0,
          status: 'completed',
          time: '2023-10-10 10:00:00',
          approver: '张三',
          comment: null
        },
        {
          step: 1,
          status: 'completed',
          time: '2023-10-10 14:30:00',
          approver: '张三',
          comment: null
        },
        {
          step: 2,
          status: 'pending', // 这里可以从后端获取实际状态：pending, completed, rejected
          time: null,
          approver: null,
          comment: null
        },
        {
          step: 3,
          status: 'pending',
          time: null,
          approver: null,
          comment: null
        },
        {
          step: 4,
          status: 'pending',
          time: null,
          approver: null,
          comment: null
        }
      ]
    }

    // 更新审批步骤数据
    updateApprovalSteps(mockProcessData.steps)

  } catch (error) {
    ElMessage.error('加载申请数据失败: ' + error.message)
  } finally {
    loadingInstance.close()
  }
}

// 更新审批步骤数据
const updateApprovalSteps = (stepsData) => {
  // 将后端数据合并到审批步骤中
  stepsData.forEach(stepData => {
    const step = approvalSteps.value.find(s => s.step === stepData.step)
    if (step) {
      step.status = stepData.status
      step.time = stepData.time
      step.approver = stepData.approver
      step.comment = stepData.comment
    }
  })
}

// 时间格式化
const formatDate = (dateStr) => {
  if (!dateStr) return '--'
  return dateStr.split(' ')[0]
}

// 审批通过
const handleApprove = async () => {
  try {
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在提交审批...',
      background: 'rgba(0, 0, 0, 0.7)'
    })

    try {
      // 调用后端API提交审批
      const params = {
        applicationId: 1,
        comment: approvalForm.comment,
        approvalAction: 1
      }
      await approveApplication(params)
      //
      // await new Promise(resolve => setTimeout(resolve, 1000))
      //
      // // 更新本地状态
      // const current = approvalSteps.value.find(step => step.step === currentStep.value)
      // if (current) {
      //   current.status = 'completed'
      //   current.time = new Date().toLocaleString('zh-CN')
      //   current.approver = '当前用户' // 从登录信息获取
      //   current.comment = approvalForm.comment
      //
      //   // 如果当前是组长审批，自动进入下一步
      //   if (current.step === 2) {
      //     const nextStep = approvalSteps.value.find(step => step.step === 3)
      //     if (nextStep) {
      //       nextStep.status = 'pending'
      //       nextStep.description = '待管理员审批'
      //     }
      //   }

        // 清空表单
        approvalForm.comment = ''

        ElMessage.success('审批通过成功')


    } finally {
      loadingInstance.close()
    }

  } catch (error) {
    console.error('审批失败:', error)
    ElMessage.error('审批操作失败: ' + error.message)
  }
}

// 驳回申请
const handleReject = () => {
  rejectDialogVisible.value = true
}

// 确认驳回
const confirmReject = async () => {
  if (!rejectReason.value.trim()) {
    ElMessage.warning('请输入驳回原因')
    return
  }

  try {
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在提交驳回...',
      background: 'rgba(0, 0, 0, 0.7)'
    })

    try {
      // 调用后端API提交驳回
      // await rejectApplication(applicationId.value, {
      //   comment: rejectReason.value,
      //   step: currentStep.value
      // })

      await new Promise(resolve => setTimeout(resolve, 1000))

      // 更新本地状态
      const current = approvalSteps.value.find(step => step.step === currentStep.value)
      if (current) {
        current.status = 'rejected'
        current.time = new Date().toLocaleString('zh-CN')
        current.approver = '当前用户' // 从登录信息获取
        current.comment = rejectReason.value
        current.description = '已驳回'
      }

      // 清空表单
      rejectReason.value = ''
      rejectDialogVisible.value = false

      ElMessage.success('申请已驳回')

    } finally {
      loadingInstance.close()
    }

  } catch (error) {
    console.error('驳回失败:', error)
    ElMessage.error('驳回操作失败: ' + error.message)
  }
}

const formatDateTime = (dateTimeStr) => {
  if (!dateTimeStr) return '--'
  return dateTimeStr
}

// 显示审批操作按钮的条件
const showApprovalActions = computed(() => {
  if (isRejected.value) return false
  let currentUserRole = 'leader';
  if (currentUserRole.value === 'leader' && currentStep.value === 2) return true
  if (currentUserRole.value === 'admin' && currentStep.value === 3) return true
  return false
})

const showRejectButton = computed(() => {
  return showApprovalActions.value
})

const showApproveButton = computed(() => {
  return showApprovalActions.value
})

// 显示重新提交按钮的条件
const showResubmitButton = computed(() => {
  return isRejected.value && currentUserRole.value === 'applicant'
})

// 显示撤回按钮的条件
const showWithdrawButton = computed(() => {
  return !isRejected.value && currentStep.value < 2 && currentUserRole.value === 'applicant'
})

// 审批表单验证规则
const approvalRules = {
  comment: [
    { max: 200, message: '审批意见不能超过200个字符', trigger: 'blur' }
  ]
}

// 页面加载
onMounted(() => {
  loadApplicationData()
})

// 预览文件
const previewFile = (type) => {
  previewFileType.value = type
  previewDialogVisible.value = true
}

// 下载文件
const downloadFile = () => {
  ElMessage.success('开始下载文件')
  previewDialogVisible.value = false
}

// 重新提交
const handleResubmit = async () => {
  try {
    loading.value = true

    await ElMessageBox.confirm(
        '确定要重新提交申请吗？',
        '确认重新提交',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          center: true
        }
    )

    await new Promise(resolve => setTimeout(resolve, 1000))

    isRejected.value = false
    currentStep.value = 1

    ElMessage.success('重新提交成功')

  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('重新提交失败: ' + error.message)
    }
  } finally {
    loading.value = false
  }
}

// 撤回申请
const handleWithdraw = async () => {
  try {
    await ElMessageBox.confirm(
        '确定要撤回申请吗？撤回后可以重新编辑提交。',
        '确认撤回',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          center: true
        }
    )

    await new Promise(resolve => setTimeout(resolve, 1000))

    currentStep.value = 0
    ElMessage.success('申请已撤回')

  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('撤回失败: ' + error.message)
    }
  }
}

// 返回列表
const goBack = () => {
  router.push('/copyright/list')
}

// 预览对话框标题
const previewDialogTitle = computed(() => {
  return previewFileType.value === 'certificate'
      ? '著作权证书预览'
      : '作品文件预览'
})
</script>

<style lang="scss" scoped>
.approval-process-container {
  min-height: 100vh;
  background-color: #f8f9fa;
  padding: 20px;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;

  .page-header {
    margin-bottom: 30px;
    padding-bottom: 20px;
    border-bottom: 1px solid #e9ecef;

    .page-title {
      font-size: 28px;
      font-weight: 600;
      color: #1a1a1a;
      margin: 0 0 8px 0;
      letter-spacing: -0.5px;
    }

    .page-subtitle {
      font-size: 16px;
      color: #6c757d;
      font-weight: 400;
    }
  }

  .content-wrapper {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 24px;
    margin-bottom: 30px;

    @media (max-width: 1200px) {
      grid-template-columns: 1fr;
    }

    .left-panel,
    .right-panel {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }

    .info-card {
      background: white;
      border-radius: 12px;
      padding: 24px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
      border: 1px solid #e9ecef;
      transition: box-shadow 0.2s ease, transform 0.2s ease;

      &:hover {
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
        transform: translateY(-1px);
      }

      &.basic {
        border-top: 4px solid #4dabf7;
      }

      &.detail {
        border-top: 4px solid #40c057;
      }

      &.status {
        border-top: 4px solid #ff922b;
      }

      &.file {
        border-top: 4px solid #7950f2;
      }

      .card-header {
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid #e9ecef;

        .card-title {
          font-size: 18px;
          font-weight: 600;
          color: #1a1a1a;
          margin: 0 0 4px 0;
        }

        .card-subtitle {
          font-size: 14px;
          color: #6c757d;
        }
      }

      .info-grid {
        display: flex;
        flex-direction: column;
        gap: 16px;
      }

      .info-row {
        display: grid;
        grid-template-columns: 1fr 1fr;
        gap: 20px;

        @media (max-width: 768px) {
          grid-template-columns: 1fr;
        }
      }

      .info-item {
        display: flex;
        align-items: center;
        min-height: 40px;

        .label {
          min-width: 100px;
          color: #495057;
          font-size: 14px;
          font-weight: 500;
        }

        .value {
          flex: 1;
          color: #1a1a1a;
          font-size: 15px;
          word-break: break-word;
        }
      }

      .authors-section {
        margin-top: 20px;
        padding-top: 20px;
        border-top: 1px solid #e9ecef;

        .section-title {
          font-size: 15px;
          font-weight: 600;
          color: #495057;
          margin-bottom: 12px;
        }

        .authors-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .author-item {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 8px 12px;
          background: #f8f9fa;
          border-radius: 6px;
          font-size: 14px;

          .author-index {
            color: #6c757d;
            font-weight: 500;
          }

          .author-name {
            color: #1a1a1a;
            font-weight: 500;
          }

          .author-type {
            color: #6c757d;
            font-size: 13px;
          }

          .author-id {
            color: #868e96;
            font-size: 12px;
            margin-left: auto;
          }
        }
      }

      .status-info {
        display: flex;
        flex-direction: column;
        gap: 16px;
      }

      .status-item {
        display: flex;
        align-items: center;
        min-height: 40px;

        .label {
          min-width: 100px;
          color: #495057;
          font-size: 14px;
          font-weight: 500;
        }

        .status-tag,
        .expire-tag {
          padding: 4px 12px;
          font-size: 13px;
          font-weight: 500;
        }
      }

      .remark-section {
        margin-top: 20px;
        padding-top: 20px;
        border-top: 1px solid #e9ecef;

        .section-title {
          font-size: 15px;
          font-weight: 600;
          color: #495057;
          margin-bottom: 12px;
        }

        .remark-content {
          color: #495057;
          font-size: 14px;
          line-height: 1.6;
          padding: 12px;
          background: #f8f9fa;
          border-radius: 6px;
        }
      }

      .timeline-info {
        margin-top: 20px;
        padding-top: 20px;
        border-top: 1px solid #e9ecef;
        display: flex;
        flex-direction: column;
        gap: 8px;
      }

      .timeline-item {
        display: flex;
        align-items: center;
        font-size: 13px;

        .timeline-label {
          color: #6c757d;
          min-width: 80px;
        }

        .timeline-value {
          color: #495057;
          font-weight: 500;
        }
      }

      .file-list {
        .file-item {
          display: flex;
          align-items: center;
          padding: 16px;
          background: #f8f9fa;
          border-radius: 8px;
          transition: all 0.2s ease;
          cursor: pointer;
          border: 1px solid transparent;

          &:hover {
            background: #e9ecef;
            border-color: #dee2e6;
            transform: translateX(2px);
          }

          .file-icon-container {
            display: flex;
            align-items: center;
            justify-content: center;
            width: 40px;
            height: 40px;
            background: white;
            border-radius: 8px;
            margin-right: 16px;
            border: 1px solid #e9ecef;
          }

          .file-icon {
            font-size: 20px;
            color: #4dabf7;
          }

          .file-details {
            flex: 1;
          }

          .file-name {
            font-size: 15px;
            font-weight: 500;
            color: #1a1a1a;
            margin-bottom: 4px;
          }

          .file-time {
            font-size: 12px;
            color: #6c757d;
          }

          .preview-btn {
            padding: 6px 16px;
            font-size: 13px;
          }
        }
      }

      .card-footer {
        margin-top: 20px;
        padding-top: 16px;
        border-top: 1px solid #e9ecef;
        text-align: right;

        .update-time {
          font-size: 12px;
          color: #868e96;
        }
      }
    }

    .process-card {
      background: white;
      border-radius: 12px;
      padding: 24px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
      border: 1px solid #e9ecef;
      border-top: 4px solid #7950f2;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 24px;
        padding-bottom: 16px;
        border-bottom: 1px solid #e9ecef;

        .card-title {
          font-size: 18px;
          font-weight: 600;
          color: #1a1a1a;
          margin: 0;
        }

        .current-step {
          font-size: 14px;
          color: #7950f2;
          font-weight: 500;
          padding: 4px 12px;
          background: #f3f0ff;
          border-radius: 20px;
        }
      }

      .process-flow {
        display: flex;
        justify-content: space-between;
        position: relative;
        padding: 20px 0;
        overflow-x: auto;

        &::-webkit-scrollbar {
          height: 4px;
        }

        &::-webkit-scrollbar-track {
          background: #f1f3f5;
          border-radius: 2px;
        }

        &::-webkit-scrollbar-thumb {
          background: #adb5bd;
          border-radius: 2px;
        }

        .step-container {
          display: flex;
          flex-direction: column;
          align-items: center;
          min-width: 120px;
          position: relative;
          z-index: 1;
          padding: 0 10px;

          &.active {
            .step-icon {
              border-color: #7950f2;
              background-color: white;
              box-shadow: 0 0 0 4px rgba(121, 80, 242, 0.1);

              .step-number {
                color: #7950f2;
                font-weight: 600;
              }
            }

            .step-title {
              color: #7950f2;
              font-weight: 600;
            }
          }

          &.completed {
            .step-icon {
              border-color: #40c057;
              background-color: white;

              .completed-icon {
                color: #40c057;
              }
            }

            .step-title {
              color: #40c057;
            }
          }

          &.rejected {
            .step-icon {
              border-color: #fa5252;
              background-color: white;

              .rejected-icon {
                color: #fa5252;
              }
            }

            .step-title {
              color: #fa5252;
            }
          }

          .step-icon {
            width: 48px;
            height: 48px;
            border-radius: 50%;
            border: 2px solid #e9ecef;
            display: flex;
            align-items: center;
            justify-content: center;
            margin-bottom: 12px;
            background: white;
            transition: all 0.3s ease;

            .completed-icon,
            .rejected-icon {
              font-size: 24px;
            }

            .step-number {
              font-size: 18px;
              font-weight: 500;
              color: #adb5bd;
            }
          }

          .step-info {
            text-align: center;
            min-height: 80px;

            .step-title {
              font-size: 14px;
              font-weight: 500;
              color: #495057;
              margin-bottom: 6px;
              transition: all 0.3s;
              white-space: nowrap;
            }

            .step-desc {
              font-size: 12px;
              color: #868e96;
              margin-bottom: 6px;
              min-height: 20px;
              white-space: nowrap;
            }

            .step-time,
            .step-approver {
              font-size: 11px;
              color: #adb5bd;
              white-space: nowrap;
            }
          }

          .step-connector {
            position: absolute;
            top: 24px;
            right: -20px;
            width: 40px;
            height: 2px;
            background: linear-gradient(to right, #40c057, #e9ecef);
            z-index: 0;
          }

          &:last-child {
            .step-connector {
              display: none;
            }
          }
        }
      }

      .process-legend {
        display: flex;
        justify-content: center;
        gap: 20px;
        margin-top: 20px;
        padding-top: 20px;
        border-top: 1px solid #e9ecef;
        flex-wrap: wrap;

        .legend-item {
          display: flex;
          align-items: center;
          gap: 8px;

          .legend-icon {
            width: 12px;
            height: 12px;
            border-radius: 50%;

            &.current {
              background-color: #7950f2;
              border: 2px solid #d0bfff;
            }

            &.completed {
              background-color: #40c057;
            }

            &.pending {
              background-color: #e9ecef;
            }

            &.rejected {
              background-color: #fa5252;
            }
          }

          span {
            font-size: 12px;
            color: #495057;
          }
        }
      }
    }

    .action-card {
      background: white;
      border-radius: 12px;
      padding: 24px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
      border: 1px solid #e9ecef;
      border-top: 4px solid #ff922b;

      .card-header {
        margin-bottom: 20px;
        padding-bottom: 16px;
        border-bottom: 1px solid #e9ecef;

        .card-title {
          font-size: 18px;
          font-weight: 600;
          color: #1a1a1a;
          margin: 0 0 4px 0;
        }

        .card-subtitle {
          font-size: 14px;
          color: #6c757d;
        }
      }

      .approval-form {
        .action-buttons {
          display: flex;
          justify-content: flex-end;
          gap: 12px;
          margin-top: 20px;

          .reject-btn,
          .approve-btn {
            min-width: 120px;
            padding: 10px 24px;
            font-weight: 500;
            transition: all 0.2s ease;

            &:hover {
              transform: translateY(-1px);
              box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
            }
          }
        }
      }
    }
  }

  .footer-actions {
    display: flex;
    justify-content: center;
    gap: 12px;
    padding: 20px;
    background-color: white;
    border-radius: 12px;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
    border: 1px solid #e9ecef;

    .el-button {
      min-width: 120px;
      padding: 10px 24px;
      font-weight: 500;
      transition: all 0.2s ease;

      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
    }
  }

  .preview-content {
    .file-preview {
      min-height: 400px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f8f9fa;
      border-radius: 8px;
      padding: 40px;

      .preview-placeholder {
        text-align: center;
        color: #6c757d;

        .el-icon {
          font-size: 80px;
          color: #adb5bd;
          margin-bottom: 20px;
        }

        p {
          font-size: 16px;
          margin: 0 0 8px 0;

          &.preview-hint {
            font-size: 14px;
            color: #868e96;
          }
        }
      }
    }
  }
}
</style>