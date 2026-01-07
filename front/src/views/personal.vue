<template>
  <DashboardLayout pageTitle="个人中心">
    <div class="personal-grid">
      <!-- 欢迎栏（动态计算入职天数） -->
      <div class="welcome-bar">
        <span>Hi, {{ userStore.userInfo.name }}</span>
        <span class="welcome-desc">
          {{ getGreeting() }}，今天是你加入公司的第 {{ getJoinDays() }} 天～
        </span>
      </div>

      <!-- 个人信息卡片 -->
      <div class="info-card">
        <div class="card-header">
          <h3>个人信息</h3>
          <button class="edit-btn" aria-label="编辑信息" @click="openEditModal">✏️</button>
        </div>
        <div class="info-grid">
          <div class="info-item">
            <label>真实姓名</label>
            <span>{{ userStore.userInfo.name }}</span>
          </div>
          <div class="info-item">
            <label>职位</label>
            <span>{{ userStore.userInfo.position || '未填写'}}</span>
          </div>
          <div class="info-item">
            <label>手机号码</label>
            <span>{{ userStore.userInfo.phone || '未填写' }}</span>
          </div>
          <div class="info-item">
            <label>办公邮箱</label>
            <span>{{ userStore.userInfo.email || '未填写' }}</span>
          </div>
          <div class="info-item">
            <label>账号权限</label>
            <span>{{userStore.userInfo.role === "admin" ? '管理员' : userStore.userInfo.role === "leader" ? '领导' : '普通用户' }}
</span>
          </div>
          <div class="info-item">
            <label>性别</label>
            <span>{{ getGenderDesc(userStore.userInfo.gender) }}</span>
          </div>
        </div>
        <button class="pwd-btn" @click="openPwdModal">修改密码</button>
      </div>

      <!-- 已有知识产权模块 -->
      <div class="ip-card">
        <div class="card-header">
          <h3>已有知识产权</h3>
          <div class="ip-filter-group">
            <!-- 知识产权类型筛选 -->
            <div ref="ipTypeSelect" class="select" @click.stop="toggleIpTypeDropdown">
              <span>{{ currentIpType.label || '全部类型' }}</span>
              <span class="caret">▾</span>
              <div v-if="ipTypeDropdownVisible" class="select-menu">
                <div class="select-item" @click.stop="setIpType({ value: 0, label: '全部类型' })">
                  全部类型
                </div>
                <div class="select-item" @click.stop="setIpType({ value: 1, label: '专利' })">
                  专利
                </div>
                <div class="select-item" @click.stop="setIpType({ value: 2, label: '商标' })">
                  商标
                </div>
                <div class="select-item" @click.stop="setIpType({ value: 3, label: '著作权' })">
                  著作权
                </div>
              </div>
            </div>
            <!-- 团队筛选 -->
            <div ref="ipDeptSelect" class="select" @click.stop="toggleIpDeptDropdown">
              <span>{{ currentIpDept.deptName || '选择团队' }}</span>
              <span class="caret">▾</span>
              <div v-if="ipDeptDropdownVisible" class="select-menu">
                <div
                    v-for="option in deptList"
                    :key="option.deptId"
                    class="select-item"
                    @click.stop="setIpDept(option)"
                >
                  {{ option.deptName }}
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="table-card" v-loading="ipLoading">
          <!-- 新增这层容器 -->
          <div class="table-content">
            <table>
              <thead>
              <tr>
                <th>知识产权名称</th>
                <th>类型</th>
                <th>申请人</th>
                <th>申请团队</th>
                <th>审批状态</th>
                <th class="align-right">操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="ip in ipList" :key="ip.applicationId">
                <td>{{ ip.ipName }}</td>
                <td>{{ getIpTypeDesc(ip.ipType) }}</td>
                <td>{{ ip.applicantName }}</td>
                <td>{{ ip.deptName }}</td>
                <td>{{ getApprovalStatusDesc(ip.approvalStatus) }}</td>
                <td class="align-right">
                  <a href="javascript:" class="link" @click="viewIpDetail(ip.applicationId, ip.ipType)">详情</a>
                </td>
              </tr>
              <tr v-if="ipList.length === 0 && !ipLoading">
                <td colspan="6" style="text-align: center; color: #999;">暂无知识产权数据</td>
              </tr>
              </tbody>
            </table>
          </div>
          <!-- 分页 -->
          <div class="table-footer" v-if="ipList.length > 0">
            <div class="info">共 {{ ipTotal }} 项数据</div>
            <div class="pagination">
              <button class="pager" :disabled="ipPage === 1" @click="fetchIpList(ipPage - 1)">‹</button>
              <button class="pager" :class="{ active: p === ipPage }" v-for="p in ipPages" :key="p" @click="fetchIpList(p)">{{ p }}</button>
              <button class="pager" @click="fetchIpList(ipPage + 1)" :disabled="ipPage === ipTotalPages">›</button>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧区域 -->
      <div class="right-section">
        <!-- 蓝色个人卡片（动态展示所属团队） -->
        <div class="user-profile-card">
          <div class="profile-header-actions">
            <button class="icon-btn-transparent">⋮</button>
          </div>
          <div class="avatar-container">
            <img :src="userStore.userInfo.avatar || 'https://picsum.photos/200/200?random=' + userStore.userInfo.userId" alt="头像" class="big-avatar" />
            <button class="avatar-add-btn" @click="uploadAvatar">+</button>
          </div>
          <div class="profile-name">{{ userStore.userInfo.name }}</div>
          <div class="profile-desc">
            {{ userStore.userInfo.position || '暂无职位' }} | {{ userDeptNames.join('、') }}
          </div>
        </div>

        <!-- 团队成员列表 -->
        <div class="team-members-list">
          <div class="list-header">
            <h3>团队成员</h3>
            <div ref="memberTeamSelect" class="select" @click.stop="toggleMemberTeamDropdown">
              <span>{{ currentMemberTeam.deptName || '选择团队' }}</span>
              <span class="caret">▾</span>
              <div v-if="memberTeamDropdownVisible" class="select-menu">
                <div
                    v-for="option in deptList"
                    :key="option.deptId"
                    class="select-item"
                    @click.stop="setMemberTeam(option)"
                >
                  {{ option.deptName }}
                </div>
              </div>
            </div>
          </div>
          <div class="members" v-loading="memberLoading">
            <div class="member-item" v-for="member in memberList" :key="member.userId">
              <img :src="member.avatar || 'https://picsum.photos/200/200?random=' + member.userId" alt="头像" class="member-avatar" />
              <div class="member-info">
                <div class="member-name">{{ member.realName }}</div>
                <div class="member-role">{{ member.position || '暂无职位' }}</div>
              </div>
            </div>
            <div v-if="memberList.length === 0 && !memberLoading" style="text-align: center; color: #999; padding: 20px 0;">
              暂无团队成员数据
            </div>
          </div>
        </div>

        <!-- 底部按钮 -->
        <div class="bottom-actions">
          <button class="action-btn" @click="joinDept">加入团队</button>
          <button class="action-btn" @click="quitDept">退出团队</button>
          <button class="action-btn" @click="inviteMember">邀请新成员</button>
        </div>
      </div>
    </div>

    <!-- 编辑个人信息弹窗 -->
    <el-dialog v-model="editModalVisible" title="编辑个人信息" width="400px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" disabled />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="editForm.phone" maxlength="11" />
        </el-form-item>
        <el-form-item label="办公邮箱">
          <el-input v-model="editForm.email" />
        </el-form-item>
        <el-form-item label="职位">
          <el-input v-model="editForm.position" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="editForm.gender">
            <el-option label="男" :value="1" />
            <el-option label="女" :value="2" />
            <el-option label="未知" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editModalVisible = false">取消</el-button>
        <el-button type="primary" @click="saveUserInfo">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码弹窗 -->
    <el-dialog v-model="pwdModalVisible" title="修改密码" width="400px">
      <el-form :model="pwdForm" label-width="80px" :rules="pwdRules" ref="pwdFormRef">
        <el-form-item label="原密码" prop="oldPwd">
          <el-input v-model="pwdForm.oldPwd" type="password" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPwd">
          <el-input v-model="pwdForm.newPwd" type="password" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPwd">
          <el-input v-model="pwdForm.confirmPwd" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdModalVisible = false">取消</el-button>
        <el-button type="primary" @click="savePassword">保存</el-button>
      </template>
    </el-dialog>
  </DashboardLayout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, reactive } from 'vue'
import request from '../utils/request'
import { useUserStore } from '@/store/userStore'
import { useRouter } from 'vue-router'
import DashboardLayout from '../components/DashboardLayout.vue'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'

const userStore = useUserStore()
const router = useRouter()

// ========== 基础变量 ==========
const deptList = ref([]) // 当前用户所属团队/部门列表
const userDeptNames = ref([]) // 当前用户所属团队名称
const editModalVisible = ref(false) // 编辑信息弹窗
const pwdModalVisible = ref(false) // 修改密码弹窗

// ========== 团队成员下拉菜单 ==========
const memberTeamSelect = ref(null)
const memberTeamDropdownVisible = ref(false)
const currentMemberTeam = ref({})

// ========== 知识产权模块核心变量 ==========
// 知识产权类型筛选
const ipTypeSelect = ref(null)
const ipTypeDropdownVisible = ref(false)
const currentIpType = ref({ value: 0, label: '全部类型' })

// 知识产权团队筛选
const ipDeptSelect = ref(null)
const ipDeptDropdownVisible = ref(false)
const currentIpDept = ref({})

// 知识产权列表
const ipList = ref([])
const ipLoading = ref(false)
const ipPage = ref(1)
const ipSize = ref(10)
const ipTotal = ref(0)
const ipTotalPages = computed(() => Math.ceil(ipTotal.value / ipSize.value))
const ipPages = computed(() => {
  const pages = []
  const start = Math.max(1, ipPage.value - 2)
  const end = Math.min(ipTotalPages.value, ipPage.value + 2)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

// ========== 团队成员列表 ==========
const memberList = ref([])
const memberLoading = ref(false)

// ========== 表单数据 ==========
const editForm = ref({
  realName: '',
  phone: '',
  email: '',
  position: '',
  gender: 0
})
const pwdForm = ref({
  oldPwd: '',
  newPwd: '',
  confirmPwd: ''
})
const pwdRules = ref({
  oldPwd: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPwd: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
  confirmPwd: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
        if (value !== pwdForm.value.newPwd) callback(new Error('两次输入密码不一致'))
        else callback()
      }, trigger: 'blur' }
  ]
})
const pwdFormRef = ref(null)

// ========== 工具方法 ==========
// 获取问候语
const getGreeting = () => {
  const hour = new Date().getHours()
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 18) return '下午好'
  return '晚上好'
}

// 计算入职天数
const getJoinDays = () => {
  if (!userStore.userInfo.createTime) return '0'
  const iso = userStore.userInfo.createTime.replace(/-/g, '/')
  const createTime = new Date(iso)
  const now = new Date()
  const days = Math.floor((now - createTime) / (1000 * 60 * 60 * 24))
  return days > 0 ? days : '0'
}

// 性别转换
const getGenderDesc = (gender) => {
  if (gender === null || gender === undefined) return '未知'
  return gender === 1 ? '男' : (gender === 2 ? '女' : '未知')
}

// 审批状态转换
const getApprovalStatusDesc = (status) => {
  const map = {
    0: '待审核',
    1: '已提交',
    2: '已通过',
    3: '已驳回'
  }
  return map[status] || '未知状态'
}

// 知识产权类型转换
const getIpTypeDesc = (type) => {
  const map = {
    1: '专利',
    2: '商标',
    3: '著作权'
  }
  return map[type] || '未知类型'
}

// ========== 下拉菜单逻辑 ==========
// 知识产权类型筛选
const toggleIpTypeDropdown = () => {
  ipTypeDropdownVisible.value = !ipTypeDropdownVisible.value
}
const setIpType = (option) => {
  currentIpType.value = option
  ipTypeDropdownVisible.value = false
  ipPage.value = 1
  fetchIpList()
}

// 知识产权团队筛选
const toggleIpDeptDropdown = () => {
  ipDeptDropdownVisible.value = !ipDeptDropdownVisible.value
}
const setIpDept = (option) => {
  currentIpDept.value = option
  ipDeptDropdownVisible.value = false
  ipPage.value = 1
  fetchIpList()
}

// 团队成员筛选
const toggleMemberTeamDropdown = () => {
  memberTeamDropdownVisible.value = !memberTeamDropdownVisible.value
}
const setMemberTeam = (option) => {
  currentMemberTeam.value = option
  memberTeamDropdownVisible.value = false
  fetchMemberList()
}

// 点击外部关闭所有下拉菜单
const handleOutside = (event) => {
  // 知识产权类型下拉
  if (ipTypeSelect.value && !ipTypeSelect.value.contains(event.target)) {
    ipTypeDropdownVisible.value = false
  }
  // 知识产权团队下拉
  if (ipDeptSelect.value && !ipDeptSelect.value.contains(event.target)) {
    ipDeptDropdownVisible.value = false
  }
  // 团队成员下拉
  if (memberTeamSelect.value && !memberTeamSelect.value.contains(event.target)) {
    memberTeamDropdownVisible.value = false
  }
}

// ========== 接口请求 ==========
// 获取当前用户所属团队列表
const fetchDeptList = async () => {
  try {
    // 调用修改后的后端接口，传入userId参数
    const res = await request.get('/api/dept/list', {
      params: { userId: userStore.userInfo.userId }
    })
    deptList.value = res.data || []
    // 默认选中第一个团队
    if (deptList.value.length > 0) {
      currentIpDept.value = deptList.value[0]
      currentMemberTeam.value = deptList.value[0]
    } else {
      // 无所属团队时清空选中状态
      currentIpDept.value = {}
      currentMemberTeam.value = {}
      ElMessage.warning('你暂无所属团队，请先加入')
    }
  } catch (err) {
    ElMessage.error('获取团队列表失败：' + err.message)
  }
}

const fetchUserDept = async () => {
  try {
    // 直接从deptList中提取团队名称
    userDeptNames.value = deptList.value.map(item => item.deptName) || []
  } catch (err) {
    ElMessage.error('获取所属团队失败：' + err.message)
  }
}

// 获取知识产权列表
const fetchIpList = async (page = 1) => {
  if (!currentIpDept.value.deptId) return
  ipLoading.value = true
  try {
    const params = {
      deptId: currentIpDept.value.deptId,
      ipType: currentIpType.value.value, // 0=全部，1=专利，2=商标，3=著作权
      page: page,
      size: ipSize.value
    }
    const res = await request.get('/api/ip/list', { params })
    ipList.value = res.data.records || []
    ipTotal.value = res.data.total || 0
    ipPage.value = page
  } catch (err) {
    ElMessage.error('获取知识产权列表失败：' + err.message)
  } finally {
    ipLoading.value = false
  }
}

// 获取团队成员列表
const fetchMemberList = async () => {
  if (!currentMemberTeam.value.deptId) return
  memberLoading.value = true
  try {
    const res = await request.get('/api/user/dept/members', {
      params: { deptId: currentMemberTeam.value.deptId }
    })
    memberList.value = res.data || []
  } catch (err) {
    ElMessage.error('获取团队成员失败：' + err.message)
  } finally {
    memberLoading.value = false
  }
}

// ========== 操作方法 ==========
// 打开编辑信息弹窗
const openEditModal = () => {
  // 初始化表单数据（修复：name -> realName）
  editForm.value = {
    realName: userStore.userInfo.name || '',
    phone: userStore.userInfo.phone || '',
    email: userStore.userInfo.email || '',
    position: userStore.userInfo.position || '',
    gender: userStore.userInfo.gender || 0
  }
  editModalVisible.value = true
}

// 保存个人信息
const saveUserInfo = async () => {
  try {
    await request.put(
        '/api/user/change-info',
        editForm.value,                 // 第 2 位：JSON 请求体
        { params: { userId: userStore.userInfo.userId } }  // 第 3 位：配置
    )
    ElMessage.success('个人信息修改成功')
    editModalVisible.value = false
    userStore.userInfo = { ...userStore.userInfo, ...editForm.value }
    localStorage.setItem('userInfo', JSON.stringify(userStore.userInfo))
  } catch (err) {
    ElMessage.error('修改失败：' + err.message)
  }
}

// 打开修改密码弹窗
const openPwdModal = () => {
  pwdForm.value = { oldPwd: '', newPwd: '', confirmPwd: '' }
  pwdModalVisible.value = true
}

// 保存密码
const savePassword = async () => {
  try {
    await pwdFormRef.value.validate()
    await request.post('/api/user/change-pwd', pwdForm.value, {
      params: { userId: userStore.userInfo.userId }
    })
    ElMessage.success('密码修改成功，请重新登录')
    pwdModalVisible.value = false
    // 退出登录
    userStore.logout()
    router.push('/auth/login')
  } catch (err) {
    ElMessage.error('修改密码失败：' + (err.message || '请检查表单填写'))
  }
}

// 查看知识产权详情
const viewIpDetail = (applicationId, ipType) => {
  // 根据类型跳转不同详情页
  let path = ''
  switch (ipType) {
    case 1: path = `/patent/detail/${applicationId}`; break
    case 2: path = `/trademark/detail/${applicationId}`; break
    case 3: path = `/copyright/detail/${applicationId}`; break
    default: path = `/ip/detail/${applicationId}`
  }
  router.push(path)
}

// 上传头像（示例）
const uploadAvatar = () => {
  ElMessage.info('头像上传功能待实现')
}

// 加入团队（修复：接口路径+参数）
const joinDept = () => {
  ElMessageBox.prompt('请输入要加入的团队ID', '加入团队', {
    confirmButtonText: '确认',
    cancelButtonText: '取消'
  }).then(async ({ value }) => {
    try {
      await request.post('/api/dept/join', {}, {
        params: {
          userId: userStore.userInfo.userId,
          deptId: value
        }
      })
      ElMessage.success('加入团队成功')
      // 重新加载用户所属团队列表
      await fetchDeptList()
      fetchUserDept()
      // 重新加载知识产权和成员列表
      if (currentIpDept.value.deptId) fetchIpList()
      if (currentMemberTeam.value.deptId) fetchMemberList()
    } catch (err) {
      ElMessage.error('加入失败：' + err.message)
    }
  })
}

// 退出团队
const quitDept = () => {
  if (deptList.value.length === 0) { // 改为判断deptList
    ElMessage.warning('你暂无所属团队')
    return
  }
  ElMessageBox.confirm('确定要退出当前团队吗？', '退出团队', {
    type: 'warning'
  }).then(async () => {
    try {
      await request.post('/api/dept/quit', {}, {
        params: {
          userId: userStore.userInfo.userId,
          deptId: currentMemberTeam.value.deptId
        }
      })
      ElMessage.success('退出团队成功')
      // 重新加载用户所属团队列表
      await fetchDeptList()
      fetchUserDept()
      // 重新加载成员列表
      fetchMemberList()
      // 清空知识产权列表（退出后无权限查看）
      ipList.value = []
      ipTotal.value = 0
    } catch (err) {
      ElMessage.error('退出失败：' + err.message)
    }
  })
}

// 邀请成员
const inviteMember = () => {
  // 1. 校验：必须先选中要邀请到的目标团队
  if (!currentMemberTeam.value.deptId) {
    ElMessage.warning('请先选择要邀请成员加入的团队')
    return
  }

  // 2. 弹窗输入被邀请人的用户ID
  ElMessageBox.prompt('请输入被邀请人的用户ID', '邀请成员', {
    confirmButtonText: '确认邀请',
    cancelButtonText: '取消',
    placeholder: '请输入用户ID（数字）'
  }).then(async ({ value }) => {
    // 校验输入的用户ID是否为有效数字
    if (!/^\d+$/.test(value)) {
      ElMessage.error('请输入有效的用户ID（数字）')
      return
    }

    try {
      // 3. 复用加入团队的接口，仅调整参数方向：
      // - userId：被邀请人的ID（输入的value）
      // - deptId：当前选中的团队ID
      await request.post('/api/dept/join', {}, {
        params: {
          userId: Number(value), // 转为数字类型，避免字符串传递
          deptId: currentMemberTeam.value.deptId
        }
      })
      ElMessage.success('邀请成员成功，请等待对方确认')
      // 4. 重新加载成员列表，实时展示邀请结果
      await fetchMemberList()
    } catch (err) {
      ElMessage.error('邀请失败：' + (err.message || '服务器异常'))
    }
  })
}
// ========== 生命周期 ==========
onMounted(async () => {
  document.addEventListener('click', handleOutside)
  // 初始化表单数据（修复：name -> realName）
  editForm.value = {
    realName: userStore.userInfo.realName || '',
    phone: userStore.userInfo.phone || '',
    email: userStore.userInfo.email || '',
    position: userStore.userInfo.position || '',
    gender: userStore.userInfo.gender || 0
  }
  // 加载基础数据（先加载用户所属团队）
  await fetchDeptList()
  fetchUserDept()
  // 加载业务数据
  if (currentIpDept.value.deptId) {
    await fetchIpList()
  }
  if (currentMemberTeam.value.deptId) {
    await fetchMemberList()
  }
})

onUnmounted(() => {
  document.removeEventListener('click', handleOutside)
})
</script>

<style lang="less" scoped>
.personal-grid {
  display: grid;
  grid-template-columns: 1fr 280px;
  grid-template-areas:
    "welcome welcome"
    "info team"
    "patent team";
  gap: 20px;
}

/* 个人中心基础样式 */
.welcome-bar {
  grid-area: welcome;
  padding: 16px 20px;
  background: #f9fafb;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.welcome-desc {
  color: #6b7280;
  font-size: 14px;
}

.info-card {
  grid-area: info;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.card-header h3 {
  font-size: 16px;
  font-weight: 700;
}
.edit-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 16px;
}
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px 24px;
  margin-bottom: 20px;
}
.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.info-item label {
  font-size: 13px;
  color: #6b7280;
}
.info-item span {
  font-size: 14px;
  color: #1f2937;
}
.pwd-btn {
  padding: 8px 16px;
  border: none;
  background: #eef2ff;
  color: #2563eb;
  border-radius: 8px;
  cursor: pointer;
}

/* 已有知识产权模块样式 */
.ip-card {
  grid-area: patent;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
  /* 限定ip-card的最大高度，防止整体溢出 */
  max-height: 700px;
  display: flex;
  flex-direction: column;
}

.ip-filter-group {
  display: flex;
  gap: 12px;
}

.table-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow: hidden;
  margin-top: 12px;
  /* 限定表格容器高度 + 垂直滚动 */
  max-height: 500px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

/* 表格内容区域滚动 */
.table-content {
  flex: 1;
  overflow-y: auto; /* 内容超出时显示垂直滚动条 */
}

table {
  width: 100%;
  border-collapse: collapse;
}

thead {
  background: #f9fafb;
  position: sticky;
  top: 0;
  z-index: 1;
}

/* 表头单元格*/
th {
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f1f5f9;
  text-align: left;
  font-weight: 600;
}

/* 内容单元格*/
td {
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f1f5f9;
  text-align: left;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 操作单独右对齐 */
th.align-right,
td.align-right {
  text-align: right;
}

.link {
  color: #2563eb;
  text-decoration: none;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-top: 1px solid #e5e7eb;
  background: #fff;
}

.table-content::-webkit-scrollbar {
  width: 6px;
}
.table-content::-webkit-scrollbar-track {
  background: #f1f5f9;
  border-radius: 3px;
}
.table-content::-webkit-scrollbar-thumb {
  background: #cbd5e1;
  border-radius: 3px;
}
.table-content::-webkit-scrollbar-thumb:hover {
  background: #94a3b8;
}

/* 右侧区域样式 */
.right-section {
  grid-area: team;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.user-profile-card {
  background: #0052d9; /* 腾讯蓝风格 */
  color: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  min-height: 200px;
}

.profile-header-actions {
  position: absolute;
  top: 16px;
  right: 16px;
}

.icon-btn-transparent {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 20px;
  cursor: pointer;
}

.avatar-container {
  position: relative;
  margin-bottom: 16px;
  margin-top: 10px;
}

.big-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.2);
}

.avatar-add-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 24px;
  height: 24px;
  background: #2563eb; /* 稍微亮一点的蓝 */
  border: 2px solid #fff;
  border-radius: 50%;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  cursor: pointer;
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.profile-desc {
  font-size: 12px;
  opacity: 0.8;
  text-align: center;
  line-height: 1.4;
}

.team-members-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  flex: 1; /* 占据剩余空间 */
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.list-header h3 {
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.members {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.member-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.member-info {
  display: flex;
  flex-direction: column;
}

.member-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.member-role {
  font-size: 12px;
  color: #999;
}

.bottom-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  flex: 1;
  background: #0052d9;
  color: #fff;
  border: none;
  padding: 10px 0;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  text-align: center;
}

.action-btn:hover {
  background: #003bb3;
}
/* 通用下拉选择器样式 */
.select {
  position: relative;
  min-width: 100px;
  padding: 6px 10px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  color: #374151;
  font-size: 14px;
}
.select-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  z-index: 10;
  overflow: hidden;
}
.select-item {
  padding: 8px 10px;
  cursor: pointer;
  font-size: 14px;
}
.select-item:hover {
  background: #eef2ff;
  color: #4338ca;
}

/* 分页样式 */
.pagination {
  display: flex;
  align-items: center;
  gap: 6px;
}
.pager {
  min-width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
  font-size: 13px;
}
.pager.active {
  background: #2563eb;
  color: #fff;
  border-color: #2563eb;
}
.pager:disabled {
  cursor: not-allowed;
  color: #9ca3af;
}
.pager.ghost {
  border: none;
  background: transparent;
  cursor: default;
}

/* Element Plus 样式穿透 */
:deep(.el-loading-mask) {
  border-radius: 8px;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-form-item) {
  margin-bottom: 16px;
}

/* 响应式适配 */
@media (max-width: 768px) {
  .personal-grid {
    grid-template-columns: 1fr;
    grid-template-areas:
      "welcome"
      "info"
      "patent"
      "team";
  }
  .info-grid {
    grid-template-columns: 1fr;
  }

  .ip-filter-group {
    flex-direction: column;
    gap: 8px;
  }

  .bottom-actions {
    flex-direction: column;
  }

  .table-footer {
    flex-direction: column;
    gap: 8px;
    align-items: flex-start;
  }
}
</style>
