<template>
  <DashboardLayout pageTitle="个人仪表盘">
    <!-- 3. 原有个人端核心内容：添加滚动容器 -->
    <div class="dashboard-container">
      <!-- 1. 顶部核心统计卡片区域 -->
      <div class="dashboard-section dashboard-section-top">
        <!-- 个人申请专利数 -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-primary">
          <div class="dashboard-card-header">
            <span class="dashboard-card-label">个人申请专利数(个)</span>
            <span class="dashboard-card-value">{{ personalStats.personalApplyCount || 0 }}</span>
          </div>
        </el-card>

        <!-- 团队申请专利数 -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-default">
          <div class="dashboard-card-header">
            <span class="dashboard-card-label">团队申请专利数(个)</span>
            <span class="dashboard-card-value">{{ personalStats.teamApplyCount || 0 }}</span>
          </div>
        </el-card>

        <!-- 个人续费金额 -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-default">
          <div class="dashboard-card-header">
            <span class="dashboard-card-label">个人续费金额(元)</span>
            <span class="dashboard-card-value">{{ personalStats.personalRenewAmount || 0 }}</span>
          </div>
        </el-card>
      </div>

      <!-- 2. 个人申请产权 + 消息提示区域 -->
      <div class="dashboard-section dashboard-section-middle">
        <!-- 个人申请产权表格 -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-wide">
          <div class="dashboard-card-title-wrapper">
            <span class="dashboard-card-title">个人申请产权</span>
          </div>
          <div class="personal-apply-table-container">
            <el-table
                :data="personalApplyList.data"
                border
                size="small"
                style="width: 100%;"
                :cell-style="{ padding: '8px 10px' }"

            :header-cell-style="{ position: 'sticky', top: 0, background: '#fff', zIndex: 1 }"
            >
            <el-table-column prop="propertyName" label="产权名称" width="130" />
            <el-table-column prop="propertyType" label="产权分类" width="130" />
            <el-table-column
                prop="approvalStatus"
                label="审批状态"
                width="130"
            >
              <template #default="scope">
                <el-tag
                    :style="getApprovalTagStyle(scope.row.approvalStatus)"
                    border="none"
                >
                  {{ getApprovalStatusText(scope.row.approvalStatus) }}
                </el-tag>
              </template>
            </el-table-column>
              <el-table-column label="操作" align="center">
                <template #default="scope">
                  <!-- 始终显示“详情”按钮 -->
                  <el-button type="text" size="small" @click="handleDetail(scope.row)">详情</el-button>

                  <!-- 当审批状态是5（已驳回）时，显示“撤销”和“重申请” -->
                  <template v-if="scope.row.approvalStatus === 5">
                    <!-- 撤销按钮（红色字） -->
                    <el-button
                        type="text"
                        size="small"
                        text
                        style="color: #F56C6C;"
                        @click="handleCancel(scope.row)"
                    >
                      撤销
                    </el-button>

                    <!-- 重申请按钮（黄色字） -->
                    <el-button
                        type="text"
                        size="small"
                        text
                        style="color: #F59E0B;"
                        @click="handleReapply(scope.row)"
                    >
                      重申请
                    </el-button>
                  </template>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>

        <!-- 消息提示框（优化样式） -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-narrow">
          <div class="notification-card">
            <div class="notification-item">
              <el-icon class="notification-icon" color="#409EFF">
                <InfoFilled />
              </el-icon>
              <div class="notification-content">
                <div class="notification-title">
                  <span>{{ personalApplyList.pendingCount }}</span> 个产权待组长审核
                </div>
                <div class="notification-desc">请关注审批动态</div>
              </div>
            </div>
            <div class="notification-item">
              <el-icon class="notification-icon" color="#409EFF">
                <InfoFilled />
              </el-icon>
              <div class="notification-content">
                <div class="notification-title">
                  <span>{{ personalApplyList.waitingCount }}</span> 个产权待管理员审批
                </div>
                <div class="notification-desc">请关注审批动态</div>
              </div>
            </div>
            <div class="notification-item">
              <el-icon class="notification-icon" color="#F56C6C">
                <WarningFilled />
              </el-icon>
              <div class="notification-content">
                <div class="notification-title">
                  <span>{{ personalApplyList.rejectedCount }}</span> 个产权被驳回
                </div>
                <div class="notification-desc">请关注审批动态</div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 3. 待续费产权 + 操作按钮区域 -->
      <div class="dashboard-section dashboard-section-bottom">
        <!-- 待续费产权表格 -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-wide">
          <div class="dashboard-card-title-wrapper">
            <span class="dashboard-card-title">待续费产权</span>
          </div>
          <!-- 新增：待续费产权表格滚动容器 -->
          <div class="pending-renew-table-container">
            <el-table
                :data="pendingRenewList.data"
                border
                size="small"
                style="width: 100%;"
                :cell-style="{ padding: '8px 10px' }"
            :header-cell-style="{ position: 'sticky', top: 0, background: '#fff', zIndex: 1 }"
            >
            <el-table-column prop="propertyName" label="产权名称" width="300" />
            <el-table-column
                prop="renewStatus"
                label="续费状态"
                width="300"
            >
              <template #default="scope">
                <el-tag
                    :style="getRenewTagStyle(scope.row.renewStatus)"
                    border="none"
                >
                  {{ getRenewStatusText(scope.row.renewStatus) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="renewDeadline" label="续费截止日期"  />
            </el-table>
          </div>
          <div style="text-align: right; margin-top: 10px;">
            <el-button type="primary" size="small" @click="goToRenew()">前往续费</el-button>
          </div>
        </el-card>

        <!-- 待续费消息提示框（优化样式） -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-narrow">
          <div class="notification-card">
            <div class="notification-item">
              <el-icon class="notification-icon" color="#409EFF">
                <InfoFilled />
              </el-icon>
              <div class="notification-content">
                <div class="notification-title">
                  <span>{{ pendingRenewList.pendingCount }}</span> 个专利待续费
                </div>
                <div class="notification-desc">请及时续费</div>
              </div>
            </div>
            <div class="notification-item" style="margin-top: 16px;">
              <el-icon class="notification-icon" color="#F56C6C">
                <WarningFilled />
              </el-icon>
              <div class="notification-content">
                <div class="notification-title">
                  <span>{{ pendingRenewList.cancelledCount }}</span> 个专利被撤销
                </div>
                <div class="notification-desc">请重新申请</div>
              </div>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 新增：待审批产权表格（仅管理员可见） -->
      <div v-if=" personalStats.isAdmin===1" class="dashboard-section dashboard-section-pending">
        <el-card shadow="hover" class="dashboard-card dashboard-card-wide">
          <div class="dashboard-card-title-wrapper">
            <span class="dashboard-card-title">待审批产权</span>
          </div>
          <div class="pending-table-container">
            <el-table
                :data="pendingPatentsList"
                border
                size="small"
                style="width: 100%;"
                :cell-style="{ padding: '8px 10px' }"
                :header-cell-style="{ position: 'sticky', top: 0, background: '#fff' }"
            >
              <el-table-column prop="patentName" label="专利名称" width="200" />
              <el-table-column prop="applicant" label="申请人"  />
              <el-table-column prop="applyTime" label="申请时间"  />
              <el-table-column prop="status" label="状态" />
              <el-table-column label="操作" align="center">
                <template #default="scope">
                  <el-button type="text" size="small" @click="goToPend(scope.row)">审批</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
<!--          <div style="text-align: right; margin-top: 10px;">-->
<!--            <el-button type="primary" size="small" @click="goToPend">前往审批</el-button>-->
<!--          </div>-->
        </el-card>
      </div>
    </div>
  </DashboardLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import {useUserStore} from '@/store/userStore'
import {ElCard, ElTable, ElTableColumn, ElButton, ElIcon, ElTag, ElMessage, ElMessageBox} from 'element-plus';
import { InfoFilled, WarningFilled } from '@element-plus/icons-vue';
import request from '../utils/request';
import DashboardLayout from '../components/DashboardLayout.vue'

const userStore = useUserStore();
const router = useRouter();
const userId = userStore.userInfo.userId;
// ========== 响应式数据定义 ==========
// 1. 顶部核心统计数据
const personalStats = ref({
  personalApplyCount: 0,
  teamApplyCount: 0,
  personalRenewAmount: 0,
  isAdmin: 0
});

// 2. 个人申请产权列表 + 消息统计
const personalApplyList = ref({
  data: [],
  pendingCount: 0,
  waitingCount:0,
  rejectedCount: 0
});

// 3. 待续费产权列表 + 消息统计
const pendingRenewList = ref({
  data: [],
  pendingCount: 0,
  cancelledCount: 0
});

const pendingPatentsList = ref([]);
// ========== 工具方法 ==========

/**
 * 数字状态转审批状态文字（1=待审批 2=已通过 3=已驳回）
 */
const getApprovalStatusText = (status) => {
  switch (status) {
    case 1: return "申请中";
    case 2: return "组长审批";
    case 3: return "管理员审批";
    case 4: return "已通过";
    case 5: return "已驳回"
    default: return "未知状态";
  }
};
/**
 * 审批状态标签样式（适配数字1/2/3）
 */
const getApprovalTagStyle = (status) => {
  let bgColor = "#888";
  switch (status) {
    case 1: bgColor = "#409EFF"; break;
    case 2: bgColor = "#F59E0B"; break;
    case 3: bgColor = "#c1a63c"; break;
    case 4: bgColor = "#10B981"; break;
    case 5: bgColor = "#F56C6C"; break;
  }
  return {
    backgroundColor: bgColor,
    color: "#fff",
    borderRadius: "4px",
    padding: "4px 8px"
  };
};
/**
 * 格式化续费状态（保留你原有的逻辑）
 */
const getRenewStatusText = (status) => {
  switch (status) {
    case 1: return "未到期";
    case 2: return "待续费";
    case 3: return "已过期";
    default: return "未知状态";
  }
};
/**
 * 续费状态标签样式（适配数字1）
 */
const getRenewTagStyle = (status) => {
  let bgColor = "#888";
  switch (status) {
    case 1: bgColor = "#10B981"; break;
    case 2: bgColor = "#F59E0B"; break;
    case 3: bgColor = "#F56C6C"; break;
  }
  return {
    backgroundColor: bgColor,
    color: "#fff",
    borderRadius: "4px",
    padding: "4px 8px"
  };
};

// ========== 交互方法 ==========
/**
 * 详情按钮点击事件
 */
const handleDetail = (row) => {
  if (!row.applicationId || !row.ipType) {
    console.error('无法跳转：缺少ID或类型', row);
    return;
  }
  let path = '';
  switch (row.ipType) {
    case 1: path = `/patent/detail/${row.applicationId}`; break;
    case 2: path = `/trademark/detail/${row.applicationId}`; break;
    case 3: path = `/copyright/detail/${row.applicationId}`; break;
  }
  if (path) {
    router.push(path);
  }
};
/**
 * 撤销按钮点击事件
 * @param {Object} row - 当前行数据
 */
const handleCancel = async (row) => {
  // 1. 校验必要参数
  if (!row.applicationId) {
    ElMessage.error('撤销失败：缺少产权ID');
    return;
  }

  // 2. 二次确认（防止误操作）
  try {
    await ElMessageBox.confirm(
        '确定要撤销该产权申请吗？撤销后将无法恢复，请谨慎操作！',
        '撤销确认',
        {
          confirmButtonText: '确认撤销',
          cancelButtonText: '取消',
          type: 'warning', // 警告类型弹窗
          center: true // 弹窗居中
        }
    );

    // 3. 调用撤销接口
    const data = await request.post(
        `api/UserShow/cancelApplication?applicationId=${row.applicationId}`,
    );
    // 4. 接口调用成功处理
    if (data.code === 200) { // 假设后端返回200表示成功
      ElMessage.success('撤销成功！');
      // 刷新个人申请列表数据（无需刷新整个页面）
      await loadPersonalApplyList();
    } else {
      ElMessage.error(`撤销失败：${data.msg || '服务器异常'}`);
    }
  } catch (error) {
    // 5. 异常处理（取消操作/接口报错）
    if (error.type !== 'cancel') { // 排除用户点击“取消”的情况
      console.error('撤销接口调用失败：', error);
      ElMessage.error('撤销失败：异常，请稍后重试');
    }
  }
};

/**
 * 重申请按钮点击事件（预留跳转/接口逻辑）
 */
const handleReapply = (row) => {
  // 强化校验：确保applicationId是有效数字
  if (!row || !row.applicationId || isNaN(Number(row.applicationId)) || !row.ipType) {
    console.error('无法跳转：缺少有效ID或类型', row);
    ElMessage.warning('重申请失败：缺少有效申请ID');
    return;
  }
  const appId = Number(row.applicationId); // 转换为数字
  let path = '';
  switch (row.ipType) {
    case 1: path = `/PatentApplication?applicationId=${appId}`; break;
    case 2: path = `/TrademarkApplication?applicationId=${appId}`; break;
    case 3: path = `/CopyrightApplication?applicationId=${appId}`; break;
  }
  if (path) {
    router.push(path);
  }
};
/**
 * 前往续费按钮点击事件
 */
const goToRenew = () => {
  router.push('/ipRenew');
};


const goToPend = (row) => {
  if (!row.id) {
    console.error('无法跳转：缺少ID', row);
    return;
  }
  router.push(`/ApprovalProcess/${row.id}`);
};
// ========== 数据请求方法 ==========
/**
 * 加载顶部核心统计数据
 */
const loadPersonalStats = async () => {
  try {
    const { data } = await request.get('api/UserShow/userStats',{params:{userId}});
    personalStats.value = data;
    if (data.isAdmin === 1) {
      await loadPendingPatents();
    }
  } catch (error) {
    console.error('加载核心统计数据失败：', error);
  }
};

/**
 * 加载个人申请产权列表及消息统计
 */
const loadPersonalApplyList = async () => {
  try {
    const { data } = await request.get('api/UserShow/userApplyList',{params:{userId}});
    personalApplyList.value = data;
  } catch (error) {
    console.error('加载个人申请产权列表失败：', error);
  }
};

/**
 * 加载待续费产权列表及消息统计
 */
const loadPendingRenewList = async () => {
  try {
    const { data } = await request.get('api/UserShow/userRenewList',{params:{userId}});
    pendingRenewList.value = data;
  } catch (error) {
    console.error('加载待续费产权列表失败：', error);
  }
};
/**
 * 加载待审批产权列表
 */
const loadPendingPatents = async () => {
  try {
    const { data } = await request.get('api/UserShow/pendingPatents', {
      params: { userId }
    });
    pendingPatentsList.value = data;
  } catch (error) {
    console.error('加载待审批产权列表失败：', error);
  }
};

// ========== 生命周期钩子 ==========
onMounted(async () => {
  try {
    await Promise.all([
      loadPersonalStats(),
      loadPersonalApplyList(),
      loadPendingRenewList()
    ]);
  } catch (error) {
    console.error('页面初始化数据加载失败：', error);
  }
});
</script>

<style scoped>
/* 复用原样式基础上补充新样式 */
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
}

.dashboard-section {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.dashboard-section-top, .dashboard-section-middle, .dashboard-section-bottom {
  flex-wrap: wrap;
}

.dashboard-card {
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08) !important;
  box-sizing: border-box;
}

.dashboard-card-primary {
  flex: 1;
  min-width: 200px;
  background: #2563eb;
  color: #fff;
}

.dashboard-card-default {
  flex: 1;
  min-width: 200px;
}

.dashboard-card-wide {
  flex: 3;
  min-width: 400px;
}

/* 调整窄卡片样式，移除居中，适配新消息框 */
.dashboard-card-narrow {
  flex: 1;
  min-width: 200px;
  padding: 16px;
  display: block;
}

.dashboard-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 20px;
  margin-bottom: 0;
}

.dashboard-card-label {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.dashboard-card-primary .dashboard-card-label {
  color: rgba(255, 255, 255, 0.8);
}

.dashboard-card-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.dashboard-card-primary .dashboard-card-value {
  color: #fff;
}

.dashboard-card-title-wrapper {
  width: 100%;
  padding: 12px 16px;
  box-sizing: border-box;
  border-bottom: 1px solid #ebeef5;
}

.dashboard-card-title {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

/* 优化后的消息框样式（核心修改） */
.notification-card {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  background-color: #f8f9fa;
}

.notification-icon {
  font-size: 20px;
  margin-top: 2px;
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.notification-title span {
  font-weight: 700;
  color: inherit;
}

.notification-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* 表格样式（保留原有） */
.el-table__row:hover>td {
  background-color: #f5f7fa !important;
}

/* 新增：个人申请产权表格滚动容器样式 */
.personal-apply-table-container {
  width: 100%;
  height: 180px; /* 固定高度 */
  overflow-y: auto; /* 垂直滚动 */
  overflow-x: hidden; /* 隐藏水平滚动 */
  margin: 8px 0; /* 上下间距 */
}

/* 新增：待续费产权表格滚动容器样式 */
.pending-renew-table-container {
  width: 100%;
  height: 180px; /* 固定高度 */
  overflow-y: auto; /* 垂直滚动 */
  overflow-x: hidden; /* 隐藏水平滚动 */
  margin: 8px 0; /* 上下间距 */
}

/* 优化滚动条样式 */
.personal-apply-table-container::-webkit-scrollbar,
.pending-renew-table-container::-webkit-scrollbar {
  width: 6px;
}

.personal-apply-table-container::-webkit-scrollbar-track,
.pending-renew-table-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.personal-apply-table-container::-webkit-scrollbar-thumb,
.pending-renew-table-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.personal-apply-table-container::-webkit-scrollbar-thumb:hover,
.pending-renew-table-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}


.logo-text p {
  font-size: 15px;
  font-weight: 700;
  margin: 0;
}

.logo-text small {
  color: #9ca3af;
  display: block;
}


/* 响应式适配表格滚动容器 */
@media (max-width: 768px) {
  .dashboard-section {
    flex-direction: column;
  }

  .dashboard-card-wide, .dashboard-card-narrow {
    flex: 1 1 100%;
  }

  /* 小屏幕调整表格滚动容器高度 */
  .personal-apply-table-container,
  .pending-renew-table-container {
    height: 200px;
  }
}
</style>