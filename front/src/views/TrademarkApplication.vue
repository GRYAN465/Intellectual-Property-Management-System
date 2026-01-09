<template>
  <DashboardLayout pageTitle="商标申请页">
    <div class="trademark-application-container">
      <!-- 顶部标题区域 -->
<!--      <header class="application-header">-->
<!--        <div class="header-content">-->
<!--          <h1 class="title">商标登记申请报表</h1>-->
<!--        </div>-->
<!--      </header>-->

      <!-- 中间表单区域 -->
      <main class="application-form-area">
        <div class="form-container">
          <el-form
              ref="formRef"
              :model="formData"
              :rules="formRules"
              label-width="140px"
              class="trademark-form"
          >
            <!-- 商标信息区块 -->
            <div class="form-section">
              <h2 class="section-title">商标信息</h2>

              <!-- 第一行：知识产权名称、商标注册号 -->
              <div class="form-row">
                <el-form-item
                    label="商标名称"
                    prop="ipName"
                    class="form-item"
                >
                  <el-input
                      v-model="formData.ipName"
                      placeholder="请输入商标名称，如：XX品牌商标"
                      clearable
                  />
                </el-form-item>

                <el-form-item
                    label="商标注册号"
                    prop="trademarkNo"
                    class="form-item"
                >
                  <el-input
                      v-model="formData.trademarkNo"
                      placeholder="请输入商标注册号，如：第 12345678 号"
                      clearable
                  />
                </el-form-item>
              </div>

              <!-- 第二行：权利主体、代理机构名称 -->
              <div class="form-row">
                <el-form-item
                    label="商标权人"
                    prop="rightSubject"
                    class="form-item"
                >
                  <el-input
                      v-model="formData.rightSubject"
                      placeholder="请输入商标权人名称"
                      clearable
                  />
                </el-form-item>

                <el-form-item
                    label="代理机构名称"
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

              <!-- 第三行：代理人姓名、申请费 -->
              <div class="form-row">
                <el-form-item
                    label="代理人姓名"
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
              </div>

              <!-- 第四行：核准注册日、到期日 -->
              <div class="form-row">
                <el-form-item
                    label="核准注册日"
                    prop="approvalRegDate"
                    class="form-item"
                >
                  <el-date-picker
                      v-model="formData.approvalRegDate"
                      type="date"
                      placeholder="请选择核准注册日期"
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
                      placeholder="请选择到期日期"
                      format="YYYY-MM-DD"
                      value-format="YYYY-MM-DD"
                      style="width: 100%"
                  />
                </el-form-item>
              </div>

              <!-- 第五行：法定有效期、年费金额 -->
              <div class="form-row">
                <el-form-item
                    label="法定有效期（年）"
                    prop="legalValidityPeriod"
                    class="form-item"
                >
                  <el-input-number
                      v-model="formData.legalValidityPeriod"
                      :min="1"
                      :max="50"
                      :step="1"
                      controls-position="right"
                      placeholder="请输入法定有效期"
                      style="width: 100%"
                  />
                </el-form-item>

                <el-form-item
                    label="年费金额"
                    prop="annualFeeAmount"
                    class="form-item"
                >
                  <el-input
                      v-model="formData.annualFeeAmount"
                      placeholder="请输入上次缴费金额"
                      type="number"
                      min="0"
                      step="0.01"
                      clearable
                  >
                    <template #append>元</template>
                  </el-input>
                </el-form-item>
              </div>

              <!-- 第六行：代理状态、申请人ID -->
              <div class="form-row">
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

                <el-form-item
                    label="申请人ID"
                    prop="applicantId"
                    class="form-item"
                >
                  <el-input
                      v-model="formData.applicantId"
                      placeholder="请输入申请人ID"
                      clearable
                  />
                </el-form-item>
              </div>

              <!-- 第七行：申请部门ID -->
              <div class="form-row">
                <el-form-item
                    label="申请部门ID"
                    prop="applyDeptId"
                    class="form-item"
                >
                  <el-input
                      v-model="formData.applyDeptId"
                      placeholder="请输入申请部门ID"
                      clearable
                  />
                </el-form-item>
                <div class="form-item-spacer"></div>
              </div>
            </div>

            <!-- 商标认证文件上传区块 -->
            <div class="form-section">
              <h2 class="section-title">商标认证文件上传</h2>
              <el-form-item
                  label="认证文件"
                  prop="certificationFile"
                  class="file-upload-item"
              >
                <el-upload
                    class="upload-demo"
                    drag
                    :auto-upload="false"
                    :on-change="handleFileChange"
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
                <div v-if="patentFile" class="file-list">
                  <div class="file-item">
                    <el-icon><Document /></el-icon>
                    <span class="file-name">{{ patentFile.name }}</span>
                    <el-icon
                        class="delete-icon"
                        @click="removePatentFile"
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
                    <el-option label="私密" :value="1" />
                    <el-option label="组内公开" :value="2" />
                    <el-option label="公开" :value="3" />
                  </el-select>
                </el-form-item>
              </div>

              <el-form-item label="备注" prop="remark">
                <el-input
                    v-model="formData.remark"
                    type="textarea"
                    :rows="4"
                    placeholder="请输入备注信息"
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
import {useRoute, useRouter} from 'vue-router'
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
import { submitForm} from '@/api/trademarkApi'
import {useUserStore} from "@/store/userStore";
import {submitFile} from "@/api/patentApi";
import {getIpDetail} from "@/api/approveApi";
const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const savingDraft = ref(false)

// 表单数据
const formData = reactive({
  // 必填字段
  ipName: '',               // 知识产权名称
  rightSubject: '',         // 权利主体（商标权人）
  expireDate: '',           // 到期日
  agencyState: '',          // 代理状态
  previewStatus: 1,         // 预览状态
  applicantId: '',          // 申请人ID
  applyDeptId: '',          // 申请部门ID
  annualFeeAmount: '',      // 上次缴费金额
  trademarkNo: '',          // 商标注册号
  approvalRegDate: '',      // 核准注册日
  // 可选字段
  agentName: '',            // 代理人姓名
  applicationFee: '',       // 申请费
  legalValidityPeriod: 10,  // 法定有效期，默认10年
  agencyName: '',           // 代理机构名称
  remark: '',               // 备注

  docName: '',    // 文档名（完整文件名）
  docType: '',    // 文档扩展名（如 .pdf 或 pdf）
  docSize: 0      // 文档大小（字节，int 类型）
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
// 删掉原有的两个 onMounted，替换为这个完整的
onMounted(async () => {
  // 1. 自动填充申请人ID（保留原有逻辑）
  if (userStore.userInfo.userId) {
    formData.applicantId = userStore.userInfo.userId
  }

  // 2. 读取路由参数中的 applicationId（重申请场景）
  const applicationId = route.query.applicationId;
  if (applicationId && !isNaN(Number(applicationId))) {
    try {
      // 调用接口获取数据（await 确保异步执行）
      const ipDetailData = await getIpDetail(Number(applicationId));
      // 填充到商标表单（调用正确的函数名 fillTrademarkForm）
      fillTrademarkForm(ipDetailData);
    } catch (error) {
      console.error('加载商标历史数据失败：', error);
      ElMessage.warning('未查询到该商标的原有数据，将新建申请');
    }
  }
  // 3. 无有效ID时，加载本地草稿（和著作权/专利页保持一致）
  else {
    const draft = localStorage.getItem('trademarkDraft');
    if (draft) {
      try {
        const draftData = JSON.parse(draft);
        Object.assign(formData, draftData);
      } catch (err) {
        console.error('加载商标草稿失败', err);
      }
    }
  }

  // 4. 添加页面离开提示（保留原有逻辑）
  window.addEventListener('beforeunload', handleBeforeUnload)
})
// 表单验证规则
const formRules = {
  ipName: [
    { required: true, message: '商标名称不能为空', trigger: 'blur' },
    { max: 200, message: '商标名称长度不能超过200个字符', trigger: 'blur' }
  ],
  approvalRegDate:[
    { required: true, message: '核准注册日不能为空', trigger: 'blur' },
  ],
  trademarkNo:[
      { required: true, message: '商标注册号不能为空', trigger: 'blur' },
  ],
  annualFeeAmount:[
    { required: true, message: '年费金额不能为空', trigger: 'blur' },
  ],
  rightSubject: [
    { required: true, message: '权利主体（商标权人）不能为空', trigger: 'blur' }
  ],
  expireDate: [
    { required: true, message: '请选择到期日期', trigger: 'blur' }
  ],
  agencyState: [
    { required: true, message: '请选择代理状态', trigger: 'blur' }
  ],
  previewStatus: [
    { required: true, message: '请选择预览状态', trigger: 'blur' }
  ],
  applicantId: [
    { required: true, message: '请输入申请人ID', trigger: 'blur' }
  ],
  applyDeptId: [
    { required: true, message: '请输入申请部门ID', trigger: 'blur' }
  ],
  legalValidityPeriod: [
    { required: true, message: '请输入法定有效期', trigger: 'blur' },
    { type: 'number', min: 1, max: 50, message: '法定有效期应在1-50年之间', trigger: 'blur' }
  ]
}
const patentFile = ref()
// 文件选择时的处理
const handleFileChange = (uploadFile) => {
  // 保存文件对象
  patentFile.value = uploadFile.raw
  console.log('文件已暂存在浏览器:', patentFile.value)

  // 可以在这里进行文件预览等操作
}

// 从文件名中提取不带点的后缀名
const getFileExtension = (fileName) => {
  // 空值校验：文件名不存在/为空时返回空字符串
  if (!fileName || typeof fileName !== 'string') {
    return '';
  }
  // 找到最后一个点的位置
  const lastDotIndex = fileName.lastIndexOf('.');
  // 校验：点不能是最后一个字符（如文件名为 ".gitignore" 也能正确提取），且点存在
  if (lastDotIndex === -1 || lastDotIndex === fileName.length - 1) {
    return ''; // 无后缀名时返回空
  }
  // 提取点之后的部分（不带点）
  return fileName.substring(lastDotIndex + 1);
};
// 处理提交
const handleSubmit = async () => {
  try {
    loading.value = true
    if (!patentFile.value) {
      ElMessage.warning('请先选择文件')
      return
    }
    formData.docName = patentFile.value.name
    formData.docType = getFileExtension(formData.docName)
    formData.docSize = patentFile.value.size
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
      // 调用商标申请的API
      await submitForm(formData)
      await submitFile(patentFile.value)
      // 提交成功
      ElMessage.success({
        message: '商标申请提交成功',
        duration: 3000
      })

      // 重置表单
      resetForm()

      //延迟跳转，让用户看到成功提示
      setTimeout(() => {
        router.push('/UserShow')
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

// 处理暂存
const handleSaveDraft = async () => {
  try {
    savingDraft.value = true

    // 验证必填字段
    const fieldsToValidate = ['ipName', 'rightSubject', 'expireDate', 'applicantId', 'applyDeptId']
    await Promise.all(fieldsToValidate.map(field =>
        formRef.value.validateField(field)
    ))

    // 这里可以调用API保存草稿
    // await saveTrademarkDraft(formData)

    // 模拟API调用
    await new Promise(resolve => setTimeout(resolve, 1000))

    // 保存到本地存储
    localStorage.setItem('trademarkDraft', JSON.stringify(formData))

    ElMessage.success('草稿保存成功')

  } catch (error) {
    console.error('暂存失败:', error)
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
    router.push('/trademark/list')
  } catch (error) {
    // 用户取消操作
    console.log('用户取消操作')
  }
}
const removePatentFile = () => {
  patentFile.value = null
  ElMessage.info('已移除专利文件')
}
// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    ipName: '',               // 知识产权名称
    rightSubject: '',         // 权利主体（商标权人）
    expireDate: '',           // 到期日
    agencyState: '',          // 代理状态
    previewStatus: 1,         // 预览状态
    applicantId: '',          // 申请人ID
    applyDeptId: '',          // 申请部门ID
    annualFeeAmount: '',      // 上次缴费金额
    trademarkNo: '',          // 商标注册号
    approvalRegDate: '',      // 核准注册日
    // 可选字段
    agentName: '',            // 代理人姓名
    applicationFee: '',       // 申请费
    legalValidityPeriod: 10,  // 法定有效期，默认10年
    agencyName: '',           // 代理机构名称
    remark: '',               // 备注

    docName: '',    // 文档名（完整文件名）
    docType: '',    // 文档扩展名（如 .pdf 或 pdf）
    docSize: 0      // 文档大小（字节，int 类型）
  })

  if (formRef.value) {
    formRef.value.resetFields()
  }
}
/**
 * 日期格式化辅助函数：统一处理 LocalDate/Date 转为 "YYYY-MM-DD" 格式字符串
 * @param {Date|LocalDate|String} date 后端返回的日期（支持对象/字符串格式）
 * @returns {String} 格式化后的日期字符串，空值返回空字符串
 */
const formatDateToString = (date) => {
  if (!date) return '';
  // 兼容后端 LocalDate 字符串（如 "2026-01-08"）和 Date 对象
  return typeof date === 'string' ? date : new Date(date).toISOString().split('T')[0];
};

/**
 * 将 IpDetailVO 数据填充到商标相关表单中
 * @param {Object} ipDetailVO 后端返回的知识产权详情数据
 */
const fillTrademarkForm = (ipDetailVO) => {
  if (!ipDetailVO) return; // 空数据直接返回，避免报错

  // ========== 核心商标字段 ==========
  formData.ipName = ipDetailVO.ipName || '';               // 知识产权名称
  formData.rightSubject = ipDetailVO.rightSubject || '';   // 权利主体（商标权人）
  formData.expireDate = formatDateToString(ipDetailVO.expireDate); // 到期日（Date 转字符串）
  formData.agencyState = ipDetailVO.agencyState || '';     // 代理状态（Integer 转字符串）
  // 预览状态：后端 Integer 优先，默认值 1（数字类型）
  formData.previewStatus = ipDetailVO.previewStatus ?? 1;
  formData.applicantId = ipDetailVO.applicantId || '';     // 申请人ID（Long 转字符串）
  formData.applyDeptId = ipDetailVO.applyDeptId || '';     // 申请部门ID（Long 转字符串）
  // 上次缴费金额：BigDecimal 转字符串，避免精度丢失
  formData.annualFeeAmount = ipDetailVO.annualFeeAmount ? ipDetailVO.annualFeeAmount.toString() : '';
  formData.trademarkNo = ipDetailVO.trademarkNo || '';     // 商标注册号
  formData.approvalRegDate = formatDateToString(ipDetailVO.approvalRegDate); // 核准注册日（LocalDate 转字符串）

  // ========== 可选字段 ==========
  formData.agentName = ipDetailVO.agentName || '';         // 代理人姓名
  // 申请费：BigDecimal 转字符串
  formData.applicationFee = ipDetailVO.applicationFee ? ipDetailVO.applicationFee.toString() : '';
  // 法定有效期：后端值优先，默认 10（数字类型）
  formData.legalValidityPeriod = ipDetailVO.legalValidityPeriod ?? 10;
  formData.agencyName = ipDetailVO.agencyName || '';       // 代理机构名称
  formData.remark = ipDetailVO.remark || '';               // 备注
};
// 页面加载时检查是否有草稿
onMounted(() => {
  if(!router.applicationId){
    try {
      fillFormWithIpDetailVO(getIpDetail(router.applicationId))
    } catch (error) {
      console.error('加载失败:', error)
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
  if (formData.ipName || formData.rightSubject || formData.certificationFile) {
    e.preventDefault()
    e.returnValue = '您有未保存的数据，确定要离开吗？'
  }
}
</script>

<style lang="scss" scoped>
.trademark-application-container {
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

    .trademark-form {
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
  .trademark-application-container {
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

      .trademark-form {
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