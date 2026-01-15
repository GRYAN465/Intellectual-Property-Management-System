<template>
  <div class="ip-detail-page" :data-loading="loading">
    <div class="page-header">
      <button class="back-btn" @click="goBack">
        <span class="arrow">←</span> 返回上一页
      </button>
    </div>

    <div class="hero-card">
      <div class="hero-left">
        <div class="chip-row">
          <span class="chip type-chip">{{ statusLabel }}</span>
          <span class="chip tone-chip">{{ previewLabel }}</span>
        </div>
        <h1 class="hero-title">{{ detail.ipName || '未命名知识产权' }}</h1>
        <p class="hero-sub">编号 {{ detail.applicationId || '—' }} · {{ formatDate(detail.expireDate) ? '到期 ' + formatDate(detail.expireDate) : '到期日未填' }}</p>
        <div class="hero-meta">
          <div class="meta-item">
            <p class="meta-label">申请人</p>
            <p class="meta-value">{{ detail.applicantName || '—' }}</p>
          </div>
          <div class="meta-item">
            <p class="meta-label">所属团队</p>
            <p class="meta-value">{{ detail.deptName || '—' }}</p>
          </div>
          <div class="meta-item">
            <p class="meta-label">审批状态</p>
            <p class="meta-value">{{ approvalDesc(detail.approvalStatus) }}</p>
          </div>
        </div>
      </div>
      <div class="hero-right">
        <div class="stat-card">
          <p class="stat-label">可见范围</p>
          <p class="stat-value">{{ previewLabel }}</p>
          <p class="stat-desc">私密 / 组员 / 公开</p>
        </div>
        <div class="stat-card">
          <p class="stat-label">当前状态</p>
          <p class="stat-value">{{ currentAgencyState }}</p>
          <p class="stat-desc">依据代理状态与到期日</p>
        </div>
        <div class="stat-card">
          <p class="stat-label">提交时间</p>
          <p class="stat-value">{{ formatDate(detail.applyTime) || '—' }}</p>
          <p class="stat-desc">创建并进入流程的时间戳</p>
        </div>
      </div>
    </div>

    <div class="panel-grid">
      <section class="panel">
        <header class="panel-head">
          <div>
            <h2>基础信息</h2>
            <p class="panel-desc">申请人 / 团队 / 流程状态</p>
          </div>
          <span class="pill">{{ statusLabel }}</span>
        </header>
        <div class="field-grid">
          <div v-for="item in baseFields" :key="item.label" class="field-item">
            <p class="field-label">{{ item.label }}</p>
            <p class="field-value">{{ item.value || '—' }}</p>
          </div>
        </div>
      </section>

      <section v-for="group in typeGroups" :key="group.title" class="panel">
        <header class="panel-head">
          <div>
            <h2>{{ group.title }}</h2>
            <p class="panel-desc">{{ group.subtitle }}</p>
          </div>
          <span class="pill">{{ group.badge }}</span>
        </header>
        <div class="field-grid columns-3">
          <div v-for="item in group.items" :key="item.label" class="field-item">
            <p class="field-label">{{ item.label }}</p>
            <p class="field-value">{{ item.value || '—' }}</p>
            <p v-if="item.desc" class="field-desc">{{ item.desc }}</p>
          </div>
        </div>
      </section>

      <section class="panel">
        <header class="panel-head">
          <div>
            <h2>备注与补充</h2>
            <p class="panel-desc">将重要的审查意见、评审结论、授权节点放在此处</p>
          </div>
          <span class="pill pill-ghost">自由编辑区</span>
        </header>
        <div class="remark-box">
          <p>{{ detail.remark || '暂无备注，可用于记录代理反馈或评审要点。' }}</p>
        </div>
      </section>

      <section class="panel">
        <header class="panel-head">
          <div>
            <h2>相关文件</h2>
            <p class="panel-desc">查看并下载与该申请关联的各类证明、证书等文件</p>
          </div>
          <span class="pill pill-ghost">{{ (detail.documents && detail.documents.length) || 0 }} 个文件</span>
        </header>
        <div v-if="detail.documents && detail.documents.length" class="document-list">
          <div v-for="doc in detail.documents" :key="doc.docId" class="doc-card">
            <div class="doc-icon">{{ getFileIcon(doc.docType) }}</div>
            <div class="doc-info">
              <p class="doc-name">{{ doc.docName }}</p>
              <p class="doc-meta">{{ doc.docType }} · {{ formatSize(doc.docSize) }}</p>
            </div>
            <div class="doc-actions">
              <button class="preview-link" @click="handlePreview(doc)">预览</button>
              <button class="download-link" @click="downloadFile(doc)">下载</button>
            </div>
          </div>
        </div>
        <div v-else class="empty-docs">
          <span class="empty-icon">📂</span>
          <p>暂无相关附件</p>
        </div>
      </section>
    </div>

    <!-- 文件预览对话框 -->
    <el-dialog
        v-model="previewVisible"
        :title="previewTitle"
        width="80%"
        top="5vh"
        @close="closePreview"
    >
      <div class="preview-container">
        <template v-if="previewUrl">
          <img v-if="['jpg', 'jpeg', 'png', 'gif'].some(ext => previewFileType.includes(ext))" 
               :src="previewUrl" alt="预览内容" class="preview-img" />
          <iframe v-else-if="previewFileType.includes('pdf')" 
                  :src="previewUrl" class="preview-iframe"></iframe>
          <div v-else-if="previewFileType.includes('docx')" ref="docxContainer" class="docx-container"></div>
          <div v-else class="preview-placeholder">
            <div class="icon-box">📄</div>
            <p>该文件格式暂不支持直接预览</p>
            <p class="sub-hint">您可以直接点击下方按钮下载后查看</p>
          </div>
        </template>
        <div v-else class="loading-box">
          <p>加载中...</p>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="closePreview">关闭</el-button>
          <el-button type="primary" @click="downloadFile(currentPreviewDoc)">
            下载文件
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request, { BASE_URL } from '@/utils/request'
import { downloadDocument, previewDocument } from '@/api/ipDocumentApi'
import { renderAsync } from 'docx-preview'

const props = defineProps({
  applicationId: { type: [String, Number], default: '' },
  ipType: { type: Number, default: 1 }
})

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const goBack = () => {
  router.back()
}

const previewVisible = ref(false)
const previewUrl = ref('')
const previewTitle = ref('')
const previewFileType = ref('')
const currentPreviewDoc = ref(null)
const docxContainer = ref(null)

const handlePreview = async (doc) => {
  try {
    currentPreviewDoc.value = doc
    previewTitle.value = doc.docName
    const type = (doc.docType || '').toLowerCase()
    previewFileType.value = type
    
    const url = await previewDocument(doc.docId)
    previewUrl.value = url
    previewVisible.value = true
    
    if (type.includes('docx')) {
      const response = await fetch(url)
      const blob = await response.blob()
      nextTick(() => {
        if (docxContainer.value) {
           docxContainer.value.innerHTML = ''
           renderAsync(blob, docxContainer.value, docxContainer.value, {
             className: 'docx-wrapper',
             inWrapper: true,
             ignoreWidth: false,
             ignoreHeight: false, 
             breakPages: true
           })
        }
      })
    }
  } catch (err) {
    console.error(err)
    ElMessage.error('文件预览请求失败')
  }
}

const closePreview = () => {
  if (previewUrl.value) {
    window.URL.revokeObjectURL(previewUrl.value)
    previewUrl.value = ''
  }
  previewVisible.value = false
}

const ipTypeMap = { 1: '专利', 2: '商标', 3: '著作权' }
const previewMap = { 1: '私密', 2: '组员可查看', 3: '公开' }
const agencyStateMap = { 1: '正常', 2: '未过期待缴费', 3: '已过期' }
const ownerTypeMap = { 1: '自然人', 2: '法人', 3: '其他组织' }
const workTypeMap = {
  1: '文字', 2: '口述', 3: '音乐', 4: '戏剧', 5: '曲艺', 6: '舞蹈', 7: '杂技',
  8: '美术', 9: '建筑', 10: '摄影', 11: '电影', 12: '图形', 13: '模型', 14: '软件'
}
const patentTypeMap = { 1: '发明专利', 2: '实用新型', 3: '外观设计' }

const templates = {
  1: {
    ipType: 1,
    applicationId: '',
    ipName: '自适应降噪耳机算法',
    applicantName: '陈立',
    deptName: '声学实验室',
    applyTime: '2025-12-04',
    approvalStatus: 1,
    previewStatus: 2,
    expireDate: '2034-12-04',
    agencyState: 1,
    annualFeeAmount: '1500',
    applicationFee: '900',
    legalStatus: '实质审查中',
    classificationCode: 'H04R',
    applicationNumber: 'CN2025****01',
    publicationNumber: 'CN115****A',
    publicationDate: '2025-12-21',
    certificateNumber: 'ZL2025****',
    countryRegion: 'CN',
    patentType: 1,
    remark: '覆盖主动降噪、芯片协同优化的核心算法。'
  },
  2: {
    ipType: 2,
    applicationId: '',
    ipName: 'CRESCENT 圆弧',
    applicantName: '李南',
    deptName: '品牌战略部',
    applyTime: '2025-10-18',
    approvalStatus: 1,
    previewStatus: 3,
    expireDate: '2035-10-18',
    agencyState: 1,
    annualFeeAmount: '1200',
    applicationFee: '800',
    trademarkNo: '第 72438910 号',
    approvalRegDate: '2025-11-03',
    legalValidityPeriod: 10,
    rightSubject: '上海玥光科技有限公司',
    agentName: '黄璇',
    agencyName: '启点知识产权代理所',
    remark: '视觉元素已覆盖 12 类、35 类商品。'
  },
  3: {
    ipType: 3,
    applicationId: '',
    ipName: '数据可视化控件库',
    applicantName: '周芷',
    deptName: '数字产品组',
    applyTime: '2025-09-06',
    approvalStatus: 2,
    previewStatus: 2,
    expireDate: '2031-09-06',
    copyrightState: 0,
    workType: 14,
    authors: '周芷，王潇，刘楚',
    authorCount: 3,
    firstAuthor: '周芷',
    copyrightOwner: '杭州联登科技有限公司',
    ownerType: 2,
    protectionPeriod: 6,
    agencyName: '晟安版权代理',
    agentName: '彭珊',
    registrationFee: '600',
    publishDate: '2025-08-21',
    remark: '包含 28 个高性能 Web 组件及 Storybook 示例。'
  }
}

const resolvedType = computed(() => {
  const hinted = Number(props.ipType || route.meta.ipType || route.query.type)
  if ([1, 2, 3].includes(hinted)) return hinted
  if (route.path.includes('/trademark/')) return 2
  if (route.path.includes('/copyright/')) return 3
  return 1
})

const resolvedId = computed(() => props.applicationId || route.params.id || route.query.id || '—')

const detail = reactive({ ...templates[resolvedType.value], applicationId: resolvedId.value })

const statusLabel = computed(() => ipTypeMap[detail.ipType] || '知识产权')
const previewLabel = computed(() => previewMap[detail.previewStatus] || '未设置')
const currentAgencyState = computed(() => agencyStateMap[detail.agencyState] || '未填写')

const loadDetail = async () => {
  loading.value = true
  // 先重置为模板数据，防止残留
  Object.assign(detail, templates[resolvedType.value], { applicationId: resolvedId.value, ipType: resolvedType.value })
  try {
    // 调用新的详情接口
    const res = await request.get(`/api/ip/detail/${encodeURIComponent(resolvedId.value)}`)
    const data = res.data || res
    if (data) {
      // 覆盖所有字段
      Object.assign(detail, data)
      // 确保一些关键字段存在或格式正确
      detail.applicationId = data.applicationId || resolvedId.value
      detail.ipType = data.ipType || resolvedType.value
      // 处理日期格式（如果后端返回的是字符串或时间戳，formatDate会处理；如果是null则保持原样）
      if (data.expireDate) detail.expireDate = data.expireDate
    }
  } catch (err) {
    console.error(err)
    ElMessage.info('未获取到接口数据，当前展示示例内容')
  } finally {
    loading.value = false
  }
}

const baseFields = computed(() => [
  { label: '知识产权名称', value: detail.ipName },
  { label: '类型', value: statusLabel.value },
  { label: '申请编号', value: detail.applicationId },
  { label: '申请人', value: detail.applicantName },
  { label: '所属团队', value: detail.deptName },
  { label: '提交时间', value: formatDate(detail.applyTime) },
  { label: '审批状态', value: approvalDesc(detail.approvalStatus) },
  { label: '预览权限', value: previewLabel.value },
  { label: '到期日', value: formatDate(detail.expireDate) }
])

const typeGroups = computed(() => {
  if (detail.ipType === 1) {
    return [
      {
        title: '专利核心要素',
        subtitle: '申请号、分类号、公开号等关键信息',
        badge: 'PATENT',
        items: [
          { label: '申请号', value: detail.applicationNumber },
          { label: '公开号', value: detail.publicationNumber },
          { label: '公开日', value: formatDate(detail.publicationDate) },
          { label: '证书号', value: detail.certificateNumber },
          { label: '分类号 (IPC)', value: detail.classificationCode },
          { label: '专利类型', value: patentTypeMap[detail.patentType] || '—' },
          { label: '法律状态', value: detail.legalStatus },
          { label: '国别 / 地区', value: detail.countryRegion }
        ]
      },
      {
        title: '费用与维持',
        subtitle: '代理状态、年费及到期时间',
        badge: 'MAINTAIN',
        items: [
          { label: '申请费', value: money(detail.applicationFee) },
          { label: '上次年费', value: money(detail.annualFeeAmount) },
          { label: '代理状态', value: currentAgencyState.value },
          { label: '到期时间', value: formatDate(detail.expireDate) },
          { label: '可见范围', value: previewLabel.value },
          { label: '备注', value: detail.remark || '—' }
        ]
      }
    ]
  }
  if (detail.ipType === 2) {
    return [
      {
        title: '注册信息',
        subtitle: '注册号、权利主体与有效期',
        badge: 'TRADEMARK',
        items: [
          { label: '注册号', value: detail.trademarkNo },
          { label: '权利主体', value: detail.rightSubject },
          { label: '核准注册日', value: formatDate(detail.approvalRegDate) },
          { label: '法定有效期', value: detail.legalValidityPeriod ? `${detail.legalValidityPeriod} 年` : '—' },
          { label: '到期日', value: formatDate(detail.expireDate) },
          { label: '代理状态', value: currentAgencyState.value }
        ]
      },
      {
        title: '费用与代理',
        subtitle: '申请费、年费、代理机构信息',
        badge: 'FEE',
        items: [
          { label: '申请费', value: money(detail.applicationFee) },
          { label: '上次年费', value: money(detail.annualFeeAmount) },
          { label: '代理机构', value: detail.agencyName },
          { label: '代理人', value: detail.agentName },
          { label: '可见范围', value: previewLabel.value },
          { label: '备注', value: detail.remark || '—' }
        ]
      }
    ]
  }
  return [
    {
      title: '权属与作者',
      subtitle: '作品类型、作者及权利人信息',
      badge: 'COPYRIGHT',
      items: [
        { label: '作品类型', value: workTypeMap[detail.workType] || '—' },
        { label: '第一作者', value: detail.firstAuthor },
        { label: '作者数量', value: detail.authorCount },
        { label: '作者列表', value: detail.authors },
        { label: '著作权人', value: detail.copyrightOwner },
        { label: '权利人类型', value: ownerTypeMap[detail.ownerType] || '—' }
      ]
    },
    {
      title: '期限与费用',
      subtitle: '保护期、发表日、登记费及代理信息',
      badge: 'TERM',
      items: [
        { label: '保护期限', value: detail.protectionPeriod ? `${detail.protectionPeriod} 年` : '—' },
        { label: '发表日', value: formatDate(detail.publishDate) },
        { label: '到期日', value: formatDate(detail.expireDate) },
        { label: '登记费', value: money(detail.registrationFee) },
        { label: '代理机构', value: detail.agencyName },
        { label: '代理人', value: detail.agentName },
        { label: '到期状态', value: detail.copyrightState ? '已过期' : '未过期' },
        { label: '可见范围', value: previewLabel.value }
      ]
    }
  ]
})

const approvalDesc = (status) => {
  const map = { 0: '待审核', 1: '已提交', 2: '已通过', 3: '已驳回' }
  return map[status] || '未设置'
}

const getFileIcon = (type) => {
  const t = (type || '').toLowerCase()
  if (t.includes('pdf')) return '📕'
  if (t.includes('doc')) return '📘'
  if (t.includes('xls')) return '📗'
  if (t.includes('ppt')) return '📙'
  if (t.includes('png') || t.includes('jpg')) return '🖼️'
  if (t.includes('zip') || t.includes('rar')) return '📦'
  return '📄'
}

const formatSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const downloadFile = async (doc) => {
  try {
    if (!doc) return;
    await downloadDocument(doc.docId, doc.docName, doc.docType)
  } catch (err) {
    console.error(err)
    ElMessage.error('文件下载失败')
  }
}

const formatDate = (date) => {
  if (!date) return ''
  const d = typeof date === 'string' || typeof date === 'number' ? new Date(date) : date
  if (Number.isNaN(d.getTime())) return ''
  return d.toISOString().slice(0, 10)
}

const money = (val) => {
  if (val === undefined || val === null || val === '') return '—'
  const num = Number(val)
  if (Number.isNaN(num)) return val
  return `¥ ${num.toLocaleString('zh-CN')}`
}

onMounted(() => {
  loadDetail()
})
</script>

<style lang="less" scoped>
.ip-detail-page {
  min-height: 100vh;
  padding: 28px 32px 40px;
  background: radial-gradient(circle at 20% 20%, #f0f5ff, #f7fafc 50%, #fdfdff 100%);
  font-family: 'Poppins', 'Helvetica Neue', sans-serif;
  color: #0f172a;
}

.page-header {
  margin-bottom: 16px;
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  background: transparent;
  border: none;
  color: #64748b;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  padding: 0;
  transition: color 0.2s;
}

.back-btn:hover {
  color: #3b82f6;
}

.arrow {
  font-size: 18px;
  line-height: 1;
  margin-bottom: 2px;
}

.hero-card {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 20px;
  padding: 24px;
  background: linear-gradient(120deg, #0f172a, #19324b 55%, #1f2f49);
  color: #e8ecf5;
  border-radius: 18px;
  box-shadow: 0 18px 40px rgba(15, 23, 42, 0.32);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.hero-left {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.chip-row { display: flex; gap: 8px; align-items: center; }

.chip {
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  letter-spacing: 0.3px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.type-chip { background: rgba(99, 179, 237, 0.25); color: #cfe5ff; }
.tone-chip { background: rgba(16, 185, 129, 0.28); color: #c9ffed; }

.hero-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 0.2px;
}

.hero-sub {
  margin: 0;
  color: #c7d2e6;
  font-size: 14px;
}

.hero-meta {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 14px;
  margin-top: 6px;
}

.meta-item { background: rgba(255, 255, 255, 0.06); border-radius: 12px; padding: 10px 12px; }
.meta-label { margin: 0; font-size: 12px; color: #cfd8eb; }
.meta-value { margin: 4px 0 0; font-size: 15px; font-weight: 600; color: #f8fbff; }

.hero-right {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 12px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 14px;
  padding: 12px 14px;
}

.stat-label { margin: 0; font-size: 12px; color: #cdd8ec; }
.stat-value { margin: 6px 0 2px; font-size: 18px; font-weight: 700; color: #f8fbff; }
.stat-desc { margin: 0; font-size: 12px; color: #b7c4dd; }

.panel-grid {
  margin-top: 22px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
}

.panel {
  background: #ffffff;
  border-radius: 16px;
  padding: 18px 18px 14px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 10px 30px rgba(15, 23, 42, 0.04);
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 12px;
}

.panel-head h2 {
  margin: 0;
  font-size: 18px;
  color: #0f172a;
}

.panel-desc { margin: 4px 0 0; color: #6b7280; font-size: 13px; }

.pill {
  padding: 6px 10px;
  background: #f1f5f9;
  border-radius: 999px;
  font-size: 12px;
  color: #0f172a;
  border: 1px solid #e2e8f0;
}

.pill-ghost { background: #fff; color: #475569; }

.field-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 12px 14px;
}

.field-grid.columns-3 {
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
}

.field-item {
  padding: 12px;
  border: 1px solid #eef1f6;
  border-radius: 12px;
  background: #f8fafc;
}

.field-label { margin: 0; font-size: 12px; color: #6b7280; }
.field-value { margin: 4px 0 0; font-size: 15px; font-weight: 600; color: #0f172a; word-break: break-word; }
.field-desc { margin: 4px 0 0; color: #94a3b8; font-size: 12px; }

.remark-box {
  border: 1px dashed #cbd5e1;
  border-radius: 12px;
  padding: 14px 16px;
  background: #f8fbff;
  color: #334155;
  line-height: 1.6;
}

.document-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 12px;
}

.doc-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  transition: all 0.2s;
}

.doc-card:hover {
  border-color: #3b82f6;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.08);
}

.doc-icon {
  font-size: 24px;
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f1f5f9;
  border-radius: 10px;
}

.doc-info {
  flex: 1;
  min-width: 0;
}

.doc-name {
  margin: 0;
  font-size: 14px;
  font-weight: 600;
  color: #1e293b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.doc-meta {
  margin: 2px 0 0;
  font-size: 12px;
  color: #64748b;
}

.download-link {
  padding: 6px 12px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
  background: #fff;
  color: #3b82f6;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.download-link:hover {
  background: #3b82f6;
  color: #fff;
  border-color: #3b82f6;
}

.empty-docs {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 30px 0;
  color: #94a3b8;
}

.empty-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.empty-docs p {
  margin: 0;
  font-size: 14px;
}

.doc-actions {
  display: flex;
  gap: 12px;
}

.preview-link {
  padding: 6px 12px;
  border-radius: 8px;
  border: 1px solid #3b82f6;
  background: #fff;
  color: #3b82f6;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.preview-link:hover {
  background: #ecf5ff;
}

/* 预览容器样式 */
.preview-container {
  min-height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f5f7fa;
  border-radius: 8px;
  overflow: hidden;
}

.preview-img {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}

.preview-iframe {
  width: 100%;
  height: 70vh;
  border: none;
}

.docx-container {
  width: 100%;
  height: 70vh;
  overflow-y: auto;
  background: white;
  padding: 20px;
}  

.docx-wrapper {
  background: white; 
  box-shadow: 0 0 10px rgba(0,0,0,0.1);
  margin-bottom: 20px;
}

.preview-placeholder {
  text-align: center;
  color: #909399;
}

.icon-box {
  font-size: 64px;
  margin-bottom: 16px;
}

.sub-hint {
  font-size: 13px;
  margin-top: 8px;
}

@media (max-width: 960px) {
  .hero-card { grid-template-columns: 1fr; }
  .ip-detail-page { padding: 18px 16px 28px; }
}
</style>
