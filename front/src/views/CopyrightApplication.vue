<template>
  <DashboardLayout pageTitle="著作权申请页">
  <div class="copyright-application-container">
    <!-- 顶部标题区域 -->
    <header class="application-header">
      <div class="header-content">
        <h1 class="title">著作权登记申请报表</h1>
      </div>
    </header>

    <!-- 中间表单区域 -->
    <main class="application-form-area">
      <div class="form-container">
        <el-form
            ref="formRef"
            :model="formData"
            :rules="formRules"
            label-width="140px"
            class="copyright-form"
        >
          <!-- 作品信息区块 -->
          <div class="form-section">
            <h2 class="section-title">作品信息</h2>

            <!-- 第一行：作品名称、作品类型 -->
            <div class="form-row">
              <el-form-item
                  label="作品名称"
                  prop="ipName"
                  class="form-item"
              >
                <el-input
                    v-model="formData.ipName"
                    placeholder="请输入作品名称"
                    clearable
                />
              </el-form-item>

              <el-form-item
                  label="作品类型"
                  prop="workType"
                  class="form-item"
              >
                <el-select
                    v-model="formData.workType"
                    placeholder="请选择作品类型"
                    clearable
                >
                  <el-option
                      v-for="item in workTypeOptions"
                      :key="item.value"
                      :label="item.label"
                      :value="item.value"
                  />
                </el-select>
              </el-form-item>
            </div>

            <!-- 第二行：作者数量、第一作者 -->
            <div class="form-row">
              <el-form-item
                  label="作者数量"
                  prop="authorCount"
                  class="form-item"
              >
                <el-input-number
                    v-model="formData.authorCount"
                    :min="1"
                    :max="50"
                    placeholder="请输入作者数量"
                    controls-position="right"
                    style="width: 100%"
                />
              </el-form-item>

              <el-form-item
                  label="第一作者"
                  prop="firstAuthor"
                  class="form-item"
              >
                <el-input
                    v-model="formData.firstAuthor"
                    placeholder="请输入第一作者姓名"
                    clearable
                />
              </el-form-item>
            </div>

            <!-- 第三行：著作权人、权利人类型 -->
            <div class="form-row">
              <el-form-item
                  label="著作权人"
                  prop="copyrightOwner"
                  class="form-item"
              >
                <el-input
                    v-model="formData.copyrightOwner"
                    placeholder="请输入著作权人（权利主体）"
                    clearable
                />
              </el-form-item>

              <el-form-item
                  label="权利人类型"
                  prop="ownerType"
                  class="form-item"
              >
                <el-select
                    v-model="formData.ownerType"
                    placeholder="请选择权利人类型"
                    clearable
                >
                  <el-option label="自然人" :value="1" />
                  <el-option label="法人" :value="2" />
                  <el-option label="其他组织" :value="3" />
                </el-select>
              </el-form-item>
            </div>

            <!-- 第四行：保护期限、代理机构 -->
            <div class="form-row">
              <el-form-item
                  label="保护期限（年）"
                  prop="protectionPeriod"
                  class="form-item"
              >
                <el-input-number
                    v-model="formData.protectionPeriod"
                    :min="1"
                    :max="100"
                    placeholder="请输入保护期限"
                    controls-position="right"
                    style="width: 100%"
                >
                  <template #append>年</template>
                </el-input-number>
              </el-form-item>

              <el-form-item
                  label="代理机构"
                  prop="agencyName"
                  class="form-item"
              >
                <el-input
                    v-model="formData.agencyName"
                    placeholder="请输入代理机构名称"
                    clearable
                />
              </el-form-item>
            </div>

            <!-- 第五行：代理人、登记费 -->
            <div class="form-row">
              <el-form-item
                  label="代理人"
                  prop="agentName"
                  class="form-item"
              >
                <el-input
                    v-model="formData.agentName"
                    placeholder="请输入代理人姓名"
                    clearable
                />
              </el-form-item>

              <el-form-item
                  label="登记费"
                  prop="registrationFee"
                  class="form-item"
              >
                <el-input
                    v-model="formData.registrationFee"
                    placeholder="请输入登记费用"
                    type="number"
                    min="0"
                    step="0.01"
                    clearable
                >
                  <template #append>元</template>
                </el-input>
              </el-form-item>
            </div>

            <!-- 第六行：发表日、到期日 -->
            <div class="form-row">
              <el-form-item
                  label="发表日"
                  prop="publishDate"
                  class="form-item"
              >
                <el-date-picker
                    v-model="formData.publishDate"
                    type="date"
                    placeholder="请选择发表日期"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                />
              </el-form-item>

              <el-form-item
                  label="到期日"
                  prop="expireDate"
                  class="form-item"
              >
                <el-date-picker
                    v-model="formData.expireDate"
                    type="date"
                    placeholder="请选择保护期截止日期"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                />
              </el-form-item>
            </div>
            <div class="form-row">
              <el-form-item
                  label="申请人ID"
                  prop="applicantId"
                  class="form-item"
              >
                <el-input
                    v-model="formData.applicantId"
                    placeholder="请输入内容"
                    clearable
                />
              </el-form-item>
              <el-form-item
                  label="所属团队ID"
                  prop="applyDeptId"
                  class="form-item"
              >
                <el-input
                    v-model="formData.applyDeptId"
                    placeholder="请输入内容"
                    clearable
                />
              </el-form-item>

              <div class="form-item-spacer"></div>
            </div>
            <!-- 作者列表 -->
            <el-form-item
                label="作者列表"
                prop="authors"
                class="full-width-item"
            >
              <div class="authors-input-hint">
                请按按格式输入作者信息，例如：张三，李四，王五
              </div>
              <el-input
                  v-model="formData.authors"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入作者列表"
                  maxlength="2000"
                  show-word-limit
              />
            </el-form-item>
          </div>

          <!-- 著作权文件上传区块 -->
          <div class="form-section">
            <h2 class="section-title">著作权文件上传</h2>
            <div class="upload-tip">
              请在此处上传著作权相关文件，以备审批查验
            </div>

            <el-form-item
                label="著作权相关文件"
                prop="certificateFile"
                class="file-upload-item"
            >
              <el-upload
                  class="upload-demo"
                  drag
                  :action="uploadAction"
                  :on-success="handleCertificateSuccess"
                  :on-error="handleUploadError"
                  :before-upload="beforeCertificateUpload"
                  :show-file-list="false"
                  accept=".pdf,.jpg,.jpeg,.png"
              >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  将文件拖到此处，或<em>点击上传</em>
                </div>
                <div class="el-upload__tip">
                  支持上传PDF、JPG、PNG格式的著作权证书，最大10MB
                </div>
              </el-upload>

              <!-- 文件列表显示 -->
              <div v-if="formData.certificateFile" class="file-list">
                <div class="file-item">
                  <el-icon><Document /></el-icon>
                  <span class="file-name">{{ formData.certificateFile.name }}</span>
                  <span class="file-size">{{ formatFileSize(formData.certificateFile.size) }}</span>
                  <el-icon
                      class="delete-icon"
                      @click="removeCertificateFile"
                  >
                    <Close />
                  </el-icon>
                </div>
              </div>
            </el-form-item>
          </div>

          <!-- 预览权限和备注区块 -->
          <div class="form-section">
            <div class="form-row">
              <el-form-item
                  label="预览权限"
                  prop="previewStatus"
                  class="form-item"
              >
                <el-select
                    v-model="formData.previewStatus"
                    placeholder="请选择预览权限"
                    clearable
                >
                  <el-option label="私密" :value="1" />
                  <el-option label="组员可查看" :value="2" />
                  <el-option label="公开" :value="3" />
                </el-select>
              </el-form-item>

              <el-form-item
                  label="是否过期"
                  prop="copyrightState"
                  class="form-item"
              >
                <el-radio-group v-model="formData.copyrightState">
                  <el-radio :label="0">未过期</el-radio>
                  <el-radio :label="1">已过期</el-radio>
                </el-radio-group>
              </el-form-item>
            </div>

            <el-form-item label="备注" prop="remark">
              <el-input
                  v-model="formData.remark"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入备注信息（可选）"
                  maxlength="500"
                  show-word-limit
              />
            </el-form-item>
          </div>
        </el-form>
      </div>
    </main>

    <!-- 底部固定按钮区域 -->
    <footer class="application-footer">
      <div class="footer-content">
        <div class="button-group">
          <el-button
              type="default"
              class="cancel-btn"
              @click="handleCancel"
              :disabled="loading"
          >
            取消
          </el-button>
          <el-button
              type="info"
              class="draft-btn"
              @click="handleSaveDraft"
              :loading="savingDraft"
              :disabled="loading"
          >
            暂存
          </el-button>
          <el-button
              type="primary"
              class="submit-btn"
              @click="handleSubmit"
              :loading="loading"
          >
            提交
          </el-button>
        </div>
      </div>
    </footer>
  </div>
  </DashboardLayout>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import {
  ElMessage,
  ElMessageBox,
  ElLoading
} from 'element-plus'
import {
  UploadFilled,
  Document,
  Close
} from '@element-plus/icons-vue'
import DashboardLayout from "@/components/DashboardLayout.vue";

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const savingDraft = ref(false)

// 作品类型选项
const workTypeOptions = [
  { label: '文字作品', value: 1 },
  { label: '口述作品', value: 2 },
  { label: '音乐作品', value: 3 },
  { label: '戏剧作品', value: 4 },
  { label: '曲艺作品', value: 5 },
  { label: '舞蹈作品', value: 6 },
  { label: '杂技艺术作品', value: 7 },
  { label: '美术作品', value: 8 },
  { label: '建筑作品', value: 9 },
  { label: '摄影作品', value: 10 },
  { label: '电影作品', value: 11 },
  { label: '图形作品', value: 12 },
  { label: '模型作品', value: 13 },
  { label: '软件作品', value: 14 }
]

// 表单数据
const formData = reactive({
  ipName: '',
  workType: undefined,
  authors: '',
  authorCount: 1,
  firstAuthor: '',
  copyrightOwner: '',
  ownerType: undefined,
  protectionPeriod: 50,
  agencyName: '',
  agentName: '',
  registrationFee: '',
  publishDate: '',
  expireDate: '',
  applicantId:'',
  applyDeptId:'',
  copyrightState: 0,
  previewStatus: 3,
  remark: '',
  // certificateFile: null,
})

// 表单验证规则
const formRules = {
  ipName: [
    { required: true, message: '请输入作品名称', trigger: 'blur' },
    { min: 1, max: 200, message: '作品名称长度在1到200个字符之间', trigger: 'blur' }
  ],
  workType: [
    { required: true, message: '请选择作品类型', trigger: 'change' }
  ],
  authorCount: [
    { required: true, message: '请输入作者数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '作者数量至少为1', trigger: 'blur' }
  ],
  firstAuthor: [
    { required: true, message: '请输入第一作者', trigger: 'blur' }
  ],
  copyrightOwner: [
    { required: true, message: '请输入著作权人', trigger: 'blur' }
  ],
  ownerType: [
    { required: true, message: '请选择权利人类型', trigger: 'change' }
  ],
  protectionPeriod: [
    { required: true, message: '请输入保护期限', trigger: 'blur' }
  ],
  publishDate: [
    { required: true, message: '请选择发表日期', trigger: 'change' }
  ],
  expireDate: [
    { required: true, message: '请选择到期日期', trigger: 'change' }
  ],
  certificateFile: [
    { required: true, message: '请上传著作权证书', trigger: 'change' }
  ],
  authors: [
    {
      validator: (rule, value, callback) => {
        if (!value || value.trim() === '') {
          callback(new Error('请输入作者列表'))
        } else {
          try {
            JSON.parse(value)
            callback()
          } catch (e) {
            callback(new Error('作者列表必须为有效的JSON格式'))
          }
        }
      },
      trigger: 'blur'
    }
  ],
  registrationFee: [
    { pattern: /^\d+(\.\d{1,2})?$/, message: '请输入正确的金额格式（最多两位小数）', trigger: 'blur' }
  ]
}

// 计算属性：根据发表日期和保护期限自动计算到期日
const expireDateComputed = computed(() => {
  if (formData.publishDate && formData.protectionPeriod) {
    const publishDate = new Date(formData.publishDate)
    const expireDate = new Date(publishDate)
    expireDate.setFullYear(expireDate.getFullYear() + formData.protectionPeriod)
    return expireDate.toISOString().split('T')[0]
  }
  return ''
})


// 上传配置
const uploadAction = '/api/upload' // 替换为实际的上传接口

// 文件大小格式化
const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

// 著作权证书上传前的校验
const beforeCertificateUpload = (file) => {
  const allowedTypes = ['application/pdf', 'image/jpeg', 'image/png']
  const maxSize = 10 * 1024 * 1024 // 10MB

  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('证书文件格式错误，请上传PDF、JPG或PNG文件')
    return false
  }

  if (file.size > maxSize) {
    ElMessage.error('证书文件大小不能超过10MB')
    return false
  }

  return true
}

// 作品文件上传前的校验
const beforeWorkFileUpload = (file) => {
  const allowedTypes = [
    'application/pdf',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'text/plain',
    'application/zip',
    'application/x-rar-compressed',
    'image/jpeg',
    'image/png',
    'audio/mpeg',
    'video/mp4',
    'video/x-msvideo'
  ]
  const maxSize = 100 * 1024 * 1024 // 100MB

  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('不支持的文件格式，请上传文档、图片、压缩包或音视频文件')
    return false
  }

  if (file.size > maxSize) {
    ElMessage.error('作品文件大小不能超过100MB')
    return false
  }

  return true
}

// 著作权证书上传成功
const handleCertificateSuccess = (response, file) => {
  formData.certificateFile = file
  ElMessage.success('著作权证书上传成功')
}

// 作品文件上传成功
const handleWorkFileSuccess = (response, file) => {
  formData.workFile = file
  ElMessage.success('作品文件上传成功')
}

// 上传失败处理
const handleUploadError = (error) => {
  ElMessage.error(`文件上传失败: ${error.message}`)
}

// 移除著作权证书文件
const removeCertificateFile = () => {
  formData.certificateFile = null
  ElMessage.info('已移除著作权证书')
}

// 移除作品文件
const removeWorkFile = () => {
  formData.workFile = null
  ElMessage.info('已移除作品文件')
}

// 处理暂存
const handleSaveDraft = async () => {
  try {
    savingDraft.value = true

    // 验证必填字段
    await formRef.value.validateField([
      'ipName',
      'workType',
      'authorCount',
      'firstAuthor',
      'copyrightOwner',
      'ownerType',
      'certificateFile'
    ])

    // 验证作者列表JSON格式
    if (formData.authors) {
      try {
        JSON.parse(formData.authors)
      } catch (e) {
        throw new Error('作者列表必须是有效的JSON格式')
      }
    }

    // 这里可以调用API保存草稿
    // await saveCopyrightDraft(formData)

    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))

    // 保存草稿到本地存储
    localStorage.setItem('copyrightDraft', JSON.stringify({
      ...formData,
      certificateFile: null, // 文件对象不保存到本地存储
      workFile: null
    }))

    ElMessage.success('草稿保存成功')

  } catch (error) {
    if (error.message !== '请上传著作权证书') {
      ElMessage.error(`暂存失败: ${error.message}`)
    }
  } finally {
    savingDraft.value = false
  }
}

// 处理提交
const handleSubmit = async () => {
  try {
    loading.value = true

    // 验证所有字段
    const valid = await formRef.value.validate()
    if (!valid) return

    // 如果保护期限和发表日期已填，自动计算到期日
    if (formData.publishDate && formData.protectionPeriod && !formData.expireDate) {
      formData.expireDate = expireDateComputed.value
    }

    // 验证日期逻辑
    if (formData.publishDate && formData.expireDate) {
      const publishDate = new Date(formData.publishDate)
      const expireDate = new Date(formData.expireDate)

      if (expireDate <= publishDate) {
        ElMessage.error('到期日必须晚于发表日')
        return
      }
    }

    // 显示加载动画
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在提交著作权申请，请稍候...',
      background: 'rgba(0, 0, 0, 0.7)'
    })

    try {
      // 准备提交数据
      const submitData = {
        ...formData,
        // 移除文件对象，实际提交时通过单独的接口上传
        certificateFile: undefined,
        workFile: undefined,
        // 如果有文件，这里可以添加文件ID或路径
        certificateFileId: formData.certificateFile ? formData.certificateFile.name : '',
        workFileId: formData.workFile ? formData.workFile.name : ''
      }

      // 这里可以调用API提交数据
      // const result = await submitCopyrightApplication(submitData)

      // 模拟API调用延迟
      await new Promise(resolve => setTimeout(resolve, 1500))

      // 提交成功
      ElMessage.success({
        message: '著作权申请提交成功',
        duration: 3000
      })

      // 清除本地草稿
      localStorage.removeItem('copyrightDraft')

      // 重置表单
      resetForm()

      // 延迟跳转，让用户看到成功提示
      setTimeout(() => {
        router.push('/copyright/list')
      }, 1000)

    } finally {
      loadingInstance.close()
    }

  } catch (error) {
    console.error('提交错误:', error)
    ElMessage.error('提交失败，请检查表单填写是否正确')
  } finally {
    loading.value = false
  }
}

// 处理取消
const handleCancel = async () => {
  try {
    await ElMessageBox.confirm(
        '确认要取消申请吗？未保存的数据将会丢失。',
        '提示',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
          center: true
        }
    )

    // 清除本地草稿
    localStorage.removeItem('copyrightDraft')

    resetForm()
    router.push('/copyright/list')
  } catch (error) {
    // 用户取消操作
    console.log('用户取消操作')
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    ipName: '',
    workType: undefined,
    authors: '',
    authorCount: 1,
    firstAuthor: '',
    copyrightOwner: '',
    ownerType: undefined,
    protectionPeriod: 50,
    agencyName: '',
    agentName: '',
    registrationFee: '',
    publishDate: '',
    expireDate: '',
    copyrightState: 0,
    previewStatus: 3,
    remark: '',
    certificateFile: null,
    workFile: null
  })

  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 页面加载时检查是否有草稿
onMounted(() => {
  // 加载本地存储的草稿
  const draft = localStorage.getItem('copyrightDraft')
  if (draft) {
    try {
      const parsedDraft = JSON.parse(draft)
      // 合并数据，但保留文件字段为空
      Object.keys(parsedDraft).forEach(key => {
        if (key !== 'certificateFile' && key !== 'workFile') {
          formData[key] = parsedDraft[key]
        }
      })

      ElMessage.info('检测到未保存的草稿，已自动加载')
    } catch (error) {
      console.error('加载草稿失败:', error)
    }
  }

  // 添加页面离开提示
  window.addEventListener('beforeunload', handleBeforeUnload)
})

// 页面卸载时清理
onUnmounted(() => {
  window.removeEventListener('beforeunload', handleBeforeUnload)
})

// 页面离开前的处理
const handleBeforeUnload = (e) => {
  // 如果有已填写的数据，提示用户
  if (formData.ipName || formData.workType || formData.certificateFile) {
    e.preventDefault()
    e.returnValue = '您有未保存的数据，确定要离开吗？'
  }
}
</script>

<style lang="scss" scoped>
.copyright-application-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #ffffff;

  .application-header {
    background-color: #ffffff;
    padding: 0 24px;
    border-bottom: 1px solid #e8e8e8;

    .header-content {
      display: flex;
      align-items: center;
      height: 64px;

      .title {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
        margin: 0;
      }
    }
  }

  .application-form-area {
    flex: 1;
    padding: 24px;
    background-color: #ffffff;

    .form-container {
      max-width: 1200px;
      margin: 0 auto;
      background-color: #ffffff;
      border-radius: 4px;
      border: 1px solid #e8e8e8;
      padding: 32px;
    }

    .copyright-form {
      .form-section {
        margin-bottom: 32px;
        padding-bottom: 24px;
        border-bottom: 1px solid #e8e8e8;

        &:last-of-type {
          border-bottom: none;
          margin-bottom: 0;
          padding-bottom: 0;
        }

        .section-title {
          font-size: 18px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 20px;
          padding-bottom: 12px;
          border-bottom: 2px solid #1890ff;
        }

        .upload-section-title {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 8px;
        }

        .upload-tip {
          font-size: 14px;
          color: #909399;
          margin-bottom: 16px;
          line-height: 1.5;
        }

        .authors-input-hint {
          font-size: 12px;
          color: #606266;
          margin-bottom: 8px;
          background-color: #f5f7fa;
          padding: 8px 12px;
          border-radius: 4px;
          border-left: 4px solid #409eff;
        }
      }

      .form-row {
        display: flex;
        flex-wrap: wrap;
        margin-bottom: 20px;

        .form-item {
          flex: 0 0 calc(50% - 12px);
          margin-right: 24px;

          &:nth-child(2n) {
            margin-right: 0;
          }

          &:deep(.el-form-item__label) {
            font-weight: 600;
            color: #303133;

            &::before {
              content: '*';
              color: #f56c6c;
              margin-right: 4px;
            }
          }

          &:not([required]) {
            &:deep(.el-form-item__label)::before {
              content: '';
              margin-right: 0;
            }
          }
        }

        .full-width-item {
          flex: 0 0 100%;
          margin-right: 0;
        }
      }

      .file-upload-item {
        margin-top: 8px;

        &:deep(.el-form-item__label) {
          font-weight: 600;
          color: #303133;
          padding-bottom: 8px;
          display: block;

          &::before {
            content: '*';
            color: #f56c6c;
            margin-right: 4px;
          }
        }

        .upload-demo {
          &:deep(.el-upload) {
            width: 100%;
          }

          &:deep(.el-upload-dragger) {
            width: 100%;
            height: 180px;
            border: 2px dashed #d9d9d9;
            border-radius: 4px;
            background-color: #fafafa;
            transition: border-color 0.3s;

            &:hover {
              border-color: #1890ff;
            }
          }

          .el-icon--upload {
            font-size: 48px;
            color: #c0c4cc;
            margin-bottom: 16px;
          }

          .el-upload__text {
            font-size: 14px;
            color: #606266;
            margin-bottom: 8px;

            em {
              color: #1890ff;
              font-style: normal;
            }
          }

          .el-upload__tip {
            font-size: 12px;
            color: #909399;
          }
        }

        .file-list {
          margin-top: 16px;

          .file-item {
            display: flex;
            align-items: center;
            padding: 12px;
            background-color: #fafafa;
            border-radius: 2px;
            border: 1px solid #e8e8e8;

            .el-icon {
              color: #1890ff;
              margin-right: 12px;
              font-size: 20px;
            }

            .file-name {
              flex: 1;
              font-size: 14px;
              color: #303133;
              overflow: hidden;
              text-overflow: ellipsis;
              white-space: nowrap;
            }

            .file-size {
              font-size: 12px;
              color: #909399;
              margin-right: 12px;
            }

            .delete-icon {
              cursor: pointer;
              color: #f56c6c;
              font-size: 16px;

              &:hover {
                color: #f78989;
              }
            }
          }
        }
      }
    }
  }

  .application-footer {
    background-color: #ffffff;
    padding: 24px;
    border-top: 1px solid #e8e8e8;
    margin-top: 24px;

    .footer-content {
      display: flex;
      justify-content: center;
      max-width: 1200px;
      margin: 0 auto;

      .button-group {
        display: flex;
        gap: 12px;

        .cancel-btn {
          min-width: 100px;
        }

        .draft-btn {
          min-width: 100px;
        }

        .submit-btn {
          min-width: 100px;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .copyright-application-container {
    .application-header {
      padding: 0 16px;

      .header-content {
        height: 56px;

        .title {
          font-size: 18px;
        }
      }
    }

    .application-form-area {
      padding: 16px;

      .form-container {
        padding: 20px;
        border: none;
      }

      .copyright-form {
        .form-row {
          flex-direction: column;
          margin-bottom: 0;

          .form-item {
            flex: 0 0 100%;
            margin-right: 0;
            margin-bottom: 20px;

            &:last-child {
              margin-bottom: 0;
            }
          }

          .full-width-item {
            flex: 0 0 100%;
          }
        }

        .file-upload-item {
          .upload-demo {
            &:deep(.el-upload-dragger) {
              height: 150px;
            }
          }
        }
      }
    }

    .application-footer {
      padding: 16px;

      .footer-content {
        .button-group {
          width: 100%;

          .cancel-btn,
          .draft-btn,
          .submit-btn {
            flex: 1;
          }
        }
      }
    }
  }
}
</style>