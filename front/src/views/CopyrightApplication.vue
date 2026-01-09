<template>
  <DashboardLayout pageTitle="著作权申请页">
  <div class="copyright-application-container">
    <!-- 顶部标题区域 -->
<!--    <header class="application-header">-->
<!--      <div class="header-content">-->
<!--        <h1 class="title">著作权登记申请报表</h1>-->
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
                  required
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
import { submitForm} from '@/api/copyrightApi'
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
import {useUserStore} from "@/store/userStore";
import {submitFile} from "@/api/patentApi";
import {getIpInfo} from "@/api/ipRenew";
import {getIpDetail} from "@/api/approveApi";
import { useRoute } from 'vue-router' // 新增：引入useRoute获取路由参数

// 新增：获取路由实例和路由参数
const router = useRouter()
const route = useRoute() // 新增：用于读取URL参数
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
  certificateFile: null,
  docName: '',    // 文档名（完整文件名）
  docType: '',    // 文档扩展名（如 .pdf 或 pdf）
  docSize: 0      // 文档大小（字节，int 类型）
})

// 表单验证规则
const formRules = {
  ipName: [
    { required: true, message: '请输入作品名称', trigger: 'blur' },
    { min: 1, max: 200, message: '作品名称长度在1到200个字符之间', trigger: 'blur' }
  ],
  workType: [
    { required: true, message: '请选择作品类型', trigger: 'blur' }
  ],
  protectionPeriod: [
    { required: true, message: '请输入保护期限', trigger: 'blur' }
  ],
  publishDate: [
    { required: true, message: '请选择发表日期', trigger: 'blur' }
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
  previewStatus: [
    {
      required: true, message: '请选择预览状态', trigger: 'blur'}
  ],
  registrationFee: [
    { pattern: /^\d+(\.\d{1,2})?$/, message: '请输入正确的金额格式（最多两位小数）', trigger: 'blur' }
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
        // 如果有文件，这里可以添加文件ID或路径
        certificateFileId: formData.certificateFile ? formData.certificateFile.name : '',
      }

      // 调用API提交数据
      await submitForm(submitData)
      await submitFile(patentFile.value)
      // 提交成功
      ElMessage.success({
        message: '著作权申请提交成功',
        duration: 3000
      })

      // 清除本地草稿
      localStorage.removeItem('copyrightDraft')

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
const removePatentFile = () => {
  patentFile.value = null
  ElMessage.info('已移除专利文件')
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
    await router.push('/copyright/list')
  } catch (error) {
    // 用户取消操作
    console.log('用户取消操作')
  }
}
/**
 * 将后端返回的 IpDetailVO 数据填充到表单中
 * @param {Object} ipDetailVO 后端返回的知识产权详情数据
 */
const fillFormWithIpDetailVO = (ipDetailVO) => {
  if (!ipDetailVO) return; // 空数据直接返回，避免报错

  // 基础信息字段
  formData.ipName = ipDetailVO.ipName || '';
  formData.applicantId = ipDetailVO.applicantId || '';
  formData.applyDeptId = ipDetailVO.applyDeptId || '';

  // 著作权特有字段
  formData.workType = ipDetailVO.workType ?? undefined; // 数字转 undefined（兼容空值）
  formData.authors = ipDetailVO.authors || '';
  formData.authorCount = ipDetailVO.authorCount || 1; // 默认值 1
  formData.firstAuthor = ipDetailVO.firstAuthor || '';
  formData.copyrightOwner = ipDetailVO.copyrightOwner || '';
  formData.ownerType = ipDetailVO.ownerType ?? undefined;
  formData.protectionPeriod = ipDetailVO.protectionPeriod || 50; // 默认值 50
  formData.copyrightState = ipDetailVO.copyrightState || 0; // 默认值 0

  // 费用相关（BigDecimal 转字符串，避免精度丢失）
  formData.registrationFee = ipDetailVO.registrationFee
      ? ipDetailVO.registrationFee.toString()
      : '';

  // 日期字段（LocalDate/Date 转字符串，适配表单日期选择器）
  formData.publishDate = ipDetailVO.publishDate || '';
  formData.expireDate = ipDetailVO.expireDate
      ? formatDate(ipDetailVO.expireDate) // 需根据实际日期格式适配
      : '';

  // 代理相关字段
  formData.agencyName = ipDetailVO.agencyName || '';
  formData.agentName = ipDetailVO.agentName || '';
  formData.previewStatus = ipDetailVO.previewStatus || 3; // 默认值 3
  formData.remark = ipDetailVO.remark || '';
};

/**
 * 辅助函数：将 Date 对象格式化为表单可用的字符串（如 'YYYY-MM-DD'）
 * @param {Date} date 日期对象
 * @returns {String} 格式化后的日期字符串
 */
const formatDate = (date) => {
  if (!date) return '';
  const d = new Date(date);
  return d.toISOString().split('T')[0]; // 转为 'YYYY-MM-DD' 格式
};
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
    applicantId:'',
    applyDeptId:'',
    copyrightState: 0,
    previewStatus: 3,
    remark: '',
    certificateFile: null,
    docName: '',    // 文档名（完整文件名）
    docType: '',    // 文档扩展名（如 .pdf 或 pdf）
    docSize: 0
  })
  if (formRef.value) {
    formRef.value.resetFields()
  }
}
// 页面加载时检查是否有草稿或重申请的ID
onMounted(async () => {
  // 1. 优先读取路由参数中的applicationId（重申请场景）
  const applicationId = route.query.applicationId;
  if (applicationId) {
    try {
      // 调用接口根据ID获取原有数据（复用你已有的getIpDetail接口）
      const ipDetailData = await getIpDetail(applicationId);
      // 填充表单数据
      fillFormWithIpDetailVO(ipDetailData);
    } catch (error) {
      console.error('根据ID加载重申请数据失败：', error);
      ElMessage.warning('未查询到该申请的原有数据，将新建申请');
    }
  }
  // 2. 若无重申请ID，检查本地草稿（保留原有逻辑）
  else {
    const draft = localStorage.getItem('copyrightDraft');
    if (draft) {
      try {
        const draftData = JSON.parse(draft);
        Object.assign(formData, draftData);
      } catch (error) {
        console.error('加载草稿失败：', error);
      }
    }
    // 自动填充申请人ID（保留原有逻辑）
    if (userStore.userInfo.userId) {
      formData.applicantId = userStore.userInfo.userId;
    }
  }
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
          }

          &:deep(.el-form-item.is-required .el-form-item__label)::before {
            content: '*';
            color: #f56c6c;
            margin-right: 4px;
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