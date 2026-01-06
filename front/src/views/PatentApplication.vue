<template>
  <DashboardLayout pageTitle="专利申请页">
  <div class="patent-application-container">
<!--    &lt;!&ndash; 顶部标题区域 &ndash;&gt;-->
<!--    <header class="application-header">-->
<!--      <div class="header-content">-->
<!--        <h1 class="title">专利登记申请报表</h1>-->
<!--      </div>-->
<!--    </header>-->

    <!-- 中间表单区域 -->
    <main class="application-form-area">
      <div class="form-container">
        <el-form
            ref="formRef"
            :model="formData"
            :rules="formRules"
            label-width="140px"
            class="patent-form"
        >
          <!-- 专利信息区块 -->
          <div class="form-section">
            <h2 class="section-title">专利信息</h2>

            <!-- 第一行：知识产权名称 -->
            <div class="form-row">
              <el-form-item
                  label="知识产权名称"
                  prop="ipName"
                  class="form-item"
              >
                <el-input
                    v-model="formData.ipName"
                    placeholder="请输入知识产权名称，如：一种智能办公系统V1.0"
                    clearable
                />
              </el-form-item>

              <el-form-item
                  label="申请号"
                  prop="applicationNumber"
                  class="form-item"
              >
                <el-input
                    v-model="formData.applicationNumber"
                    placeholder="请输入申请号，如：CN2026XXXXXX.X"
                    clearable
                />
              </el-form-item>
            </div>

            <!-- 第二行：公开号、公开日 -->
            <div class="form-row">
              <el-form-item
                  label="公开号"
                  prop="publicationNumber"
                  class="form-item"
              >
                <el-input
                    v-model="formData.publicationNumber"
                    placeholder="请输入公开号（授权前公开的编号）"
                    clearable
                />
              </el-form-item>

              <el-form-item
                  label="公开日"
                  prop="publicationDate"
                  class="form-item"
              >
                <el-date-picker
                    v-model="formData.publicationDate"
                    type="date"
                    placeholder="请选择公开日期（授权前公开日期）"
                    format="YYYY-MM-DD"
                    value-format="YYYY-MM-DD"
                    style="width: 100%"
                />
              </el-form-item>
            </div>

            <!-- 第三行：专利分类号、专利证书号 -->
            <div class="form-row">
              <el-form-item
                  label="专利分类号（IPC）"
                  prop="classificationCode"
                  class="form-item"
              >
                <el-input
                    v-model="formData.classificationCode"
                    placeholder="请输入专利分类号（IPC分类号）"
                    clearable
                />
              </el-form-item>

              <el-form-item
                  label="专利证书号"
                  prop="certificateNumber"
                  class="form-item"
              >
                <el-input
                    v-model="formData.certificateNumber"
                    placeholder="请输入专利证书号（授权后颁发的证书编号）"
                    clearable
                />
              </el-form-item>
            </div>

            <!-- 第四行：申请费、年费金额 -->
            <div class="form-row">
              <el-form-item
                  label="申请费"
                  prop="applicationFee"
                  class="form-item"
              >
                <el-input
                    v-model="formData.applicationFee"
                    placeholder="请输入申请费金额"
                    type="number"
                    min="0"
                    step="0.01"
                    clearable
                >
                  <template #append>元</template>
                </el-input>
              </el-form-item>

              <el-form-item
                  label="年费金额"
                  prop="annualFeeAmount"
                  class="form-item"
              >
                <el-input
                    v-model="formData.annualFeeAmount"
                    placeholder="请输入上次缴费金额"
                    clearable
                    type="number"
                    min="0"
                    step="0.01"
                >
                  <template #append>元</template>
                </el-input>
              </el-form-item>
            </div>

            <!-- 第五行：法律状态、代理状态 -->
            <div class="form-row">
              <el-form-item
                  label="法律状态"
                  prop="legalStatus"
                  class="form-item"
              >
                <el-select
                    v-model="formData.legalStatus"
                    placeholder="请选择法律状态"
                    clearable
                    class="full-width"
                >
                  <el-option label="受理" value="受理" />
                  <el-option label="实审" value="实审" />
                  <el-option label="授权" value="授权" />
                  <el-option label="无效" value="无效" />
                </el-select>
              </el-form-item>

              <el-form-item
                  label="代理状态"
                  prop="agencyState"
                  class="form-item"
              >
                <el-select
                    v-model="formData.agencyState"
                    placeholder="请选择代理状态"
                    clearable
                    class="full-width"
                >
                  <el-option label="正常" :value="1" />
                  <el-option label="未过期待缴费" :value="2" />
                  <el-option label="过期" :value="3" />
                </el-select>
              </el-form-item>
            </div>

            <!-- 第六行：国别/地区、知识产权状态 -->
            <div class="form-row">
              <el-form-item
                  label="国别/地区"
                  prop="countryRegion"
                  class="form-item"
              >
                <el-select
                    v-model="formData.countryRegion"
                    placeholder="请选择国别/地区"
                    clearable
                    filterable
                    class="full-width"
                >
                  <el-option label="中国 (CN)" value="CN" />
                  <el-option label="美国 (US)" value="US" />
                  <el-option label="日本 (JP)" value="JP" />
                  <el-option label="欧洲专利局 (EP)" value="EP" />
                  <el-option label="世界知识产权组织 (WO)" value="WO" />
                  <el-option label="韩国 (KR)" value="KR" />
                  <el-option label="德国 (DE)" value="DE" />
                  <el-option label="英国 (GB)" value="GB" />
                  <el-option label="法国 (FR)" value="FR" />
                  <el-option label="其他" value="其他" />
                </el-select>
              </el-form-item>
              <el-form-item
                  label="到期日"
                  prop="expireDate"
                  class="form-item"
              >
                <el-date-picker
                    v-model="formData.expireDate"
                    type="date"
                    placeholder="请选择到期日期"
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
            <div class="form-row">
            <el-form-item
                label="专利类型"
                prop="patentType"
                class="form-item"
            >
              <el-select
                  v-model="formData.patentType"
                  placeholder="请选择专利类型"
                  clearable
                  style="width: 100%;"
              >
                <el-option label="发明专利" value=1 />
                <el-option label="实用新型专利" value=2 />
                <el-option label="外观设计专利" value=3 />
              </el-select>
            </el-form-item>
            </div>
          </div>
          <!-- 专利认证文件上传区块 -->
          <div class="form-section">
            <h2 class="section-title">专利认证文件上传</h2>
            <div class="upload-tip">
              请在此处上传经过国家认证的专利文件，以备审批查验
            </div>

            <el-form-item
                label="认证文件"
                prop="certificationFile"
                class="file-upload-item"
            >
              <el-upload
                  class="upload-demo"
                  drag
                  :action="uploadAction"
                  :on-success="handleCertificationSuccess"
                  :on-error="handleUploadError"
                  :before-upload="beforeCertificationUpload"
                  :show-file-list="false"
                  accept=".pdf,.doc,.docx,.xls,.xlsx"
              >
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  将文件拖到此处，或<em>点击上传</em>
                </div>
                <div class="el-upload__tip">
                  支持上传PDF、Word、Excel文件，最大10MB
                </div>
              </el-upload>

              <!-- 文件列表显示 -->
              <div v-if="formData.certificationFile" class="file-list">
                <div class="file-item">
                  <el-icon><Document /></el-icon>
                  <span class="file-name">{{ formData.certificationFile.name }}</span>
                  <span class="file-size">{{ formatFileSize(formData.certificationFile.size) }}</span>
                  <el-icon
                      class="delete-icon"
                      @click="removeCertificationFile"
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
                    placeholder="请选择权限"
                    clearable
                >
                  <el-option label="私密" value="1" />
                  <el-option label="组内公开" value="2" />
                  <el-option label="公开" value="3" />
                </el-select>
              </el-form-item>
            </div>

            <el-form-item label="备注" prop="remark">
              <el-input
                  v-model="formData.remark"
                  type="textarea"
                  :rows="4"
                  placeholder="请输入内容"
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
import {ref, reactive, onMounted, onUnmounted, computed} from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/userStore'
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
import { submitForm} from '@/api/patentApi'
import DashboardLayout from "@/components/DashboardLayout.vue";

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const savingDraft = ref(false)

// 表单数据
const formData = reactive({
  // 必填字段
  ipName: '',               // 知识产权名称
  agencyState: '',          // 代理状态
  patentType:'',
  applyDeptId: '',             // 部门名称
  applicantId: '',               // 用户ID
  previewStatus: '1', // 预览权限
  annualFeeAmount: '',      // 年费金额
  expireDate: '',           // 有效期
  // 可选字段
  applicationNumber: '',    // 申请号
  publicationNumber: '',    // 公开号
  publicationDate: '',      // 公开日期
  classificationCode: '',   // 分类号
  certificateNumber: '',    // 证书号
  countryRegion: 'CN',      // 默认中国
  legalStatus: '',          // 法律状态
  applicationFee: '',       // 申请费
  remark: '',                // 备注
  patentFile: null
})

const userStore = useUserStore()
// 创建计算属性来自动设置申请人ID
const applicantId = computed({
  get: () => {
    // 优先使用userStore中的用户ID
    return formData.applicantId || userStore.userInfo.userId || ''
  },
  set: (value) => {
    // 禁止外部修改，只有在初始设置时允许
    if (!formData.applicantId && value) {
      formData.applicantId = value
    }
  }
})
onMounted(() => {
  // 组件挂载时自动设置当前用户ID
  if (userStore.userInfo.userId) {
    formData.applicantId = userStore.userInfo.userId
  }
})
// 表单验证规则
const formRules = {
  ipName: [
    { required: true, message: '知识产权名称不能为空', trigger: 'blur' },
    { required: true, message: '知识产权名称不能为空', trigger: 'submit' }
  ],
  expireDate: [
    { required: true, message: '请选择到期日期', trigger: 'blur' }
  ],
  applicantId: [
    {
      required: true, message: '请输入申请人ID', trigger: 'blur'}
  ],
  applyDeptId: [
    {
      required: true, message: '请输入申请部门ID', trigger: 'blur'}
  ],
  patentType: [
    {
      required: true, message: '请选择专利类型', trigger: 'blur'}
  ],
  agencyState: [
    {
      required: true, message: '请选择代理状态', trigger: 'blur'}
  ],
  previewStatus: [
    {
      required: true, message: '请选择预览状态', trigger: 'blur'}
  ],
  annualFeeAmount: [
    {
      required: true, message: '请输入年费金额', trigger: 'blur'}
  ],
}

// 处理提交
const handleSubmit = async () => {
  try {
    loading.value = true
    // 验证所有字段
    const valid = await formRef.value.validate()
    if (!valid) return

    // 显示加载动画
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在提交申请，请稍候...',
      background: 'rgba(0, 0, 0, 0.7)'
    })

    try {
      await submitForm(formData)
      // 提交成功
      ElMessage.success({
        message: '专利申请提交成功',
        duration: 3000
      })

      // 重置表单
      resetForm()

      // 延迟跳转，让用户看到成功提示
      // setTimeout(() => {
      //   router.push('/patent/list')
      // }, 1000)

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


// 专利文件上传前的校验
const beforePatentUpload = (file) => {
  const allowedTypes = ['application/pdf', 'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    'image/png', 'image/jpeg']
  const maxSize = 60 * 1024 * 1024 // 60MB

  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('文件格式错误，请上传PDF、Word、PNG或JPG文件')
    return false
  }

  if (file.size > maxSize) {
    ElMessage.error('文件大小不能超过60MB')
    return false
  }

  return true
}


// 专利文件上传成功
const handlePatentFileSuccess = (response, file) => {
  formData.patentFile = file
  ElMessage.success('专利文件上传成功')
}

// 上传失败处理
const handleUploadError = (error) => {
  ElMessage.error(`文件上传失败: ${error.message}`)
}


// 移除专利文件
const removePatentFile = () => {
  formData.patentFile = null
  ElMessage.info('已移除专利文件')
}

// 处理暂存
const handleSaveDraft = async () => {
  try {
    savingDraft.value = true

    // 验证必填字段
    await formRef.value.validateField(['patentName', 'patentType', 'department', 'certificationFile'])

    // 这里可以调用API保存草稿
    // await savePatentDraft(formData)

    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))

    ElMessage.success('草稿保存成功')

  } catch (error) {
    if (error.message !== '请上传专利认证文件' &&
        error.message !== '请输入专利名称' &&
        error.message !== '请选择专利类型' &&
        error.message !== '请输入所属团队') {
      ElMessage.error(`暂存失败: ${error.message}`)
    }
  } finally {
    savingDraft.value = false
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

    resetForm()
    router.push('/patent/list')
  } catch (error) {
    // 用户取消操作
    console.log('用户取消操作')
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    patentName: '',
    patentType: '',
    feeAmount: '',
    signingDate: '',
    expirationDate: '',
    applicantName: '',
    department: '',
    certificationFile: null,
    previewPermission: 'public',
    remark: '',
    patentFile: null
  })

  if (formRef.value) {
    formRef.value.resetFields()
  }
}

// 页面加载时检查是否有草稿
onMounted(() => {
  // 这里可以加载本地存储的草稿
  const draft = localStorage.getItem('patentDraft')
  if (draft) {
    try {
      const parsedDraft = JSON.parse(draft)
      Object.assign(formData, parsedDraft)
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
  if (formData.patentName || formData.patentType || formData.certificationFile) {
    e.preventDefault()
    e.returnValue = '您有未保存的数据，确定要离开吗？'
  }
}
</script>

<style lang="scss" scoped>
.patent-application-container {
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

    .patent-form {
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
          }

          &:deep(.el-form-item.is-required .el-form-item__label)::before {
            content: '*';
            color: #f56c6c;
            margin-right: 4px;
          }
        }

        .form-item-spacer {
          flex: 0 0 calc(50% - 12px);
          margin-right: 24px;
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

      .file-upload-section {
        background-color: #fafafa;
        border-radius: 4px;
        padding: 20px;
        margin-top: 24px;
        border: 1px solid #e8e8e8;

        .upload-section-title {
          font-size: 16px;
          font-weight: 600;
          color: #303133;
          margin-bottom: 8px;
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
  .patent-application-container {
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

      .patent-form {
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

          .form-item-spacer {
            display: none;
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