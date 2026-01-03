<template>
  <!-- 新根容器：支撑侧边栏+主内容区网格布局 -->
  <div class="ip-dashboard">
    <!-- 1. 新增：左侧侧边导航栏（统一样式） -->
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-mark">IP</div>
        <div class="logo-text">
          <p>智慧办公</p>
          <small>知识产权管理系统</small>
        </div>
      </div>

      <div class="nav-section">主导航</div>
      <nav class="nav-list">
        <a class="nav-item active" href="javascript:;"><span class="icon">🏠</span>仪表盘</a>
        <a class="nav-item" href="javascript:;"><span class="icon">📄</span>专利处理页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">🔍</span>搜索页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">📒</span>撤销记录页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">➕</span>更多</a>
      </nav>

      <div class="nav-section">个人中心</div>
      <nav class="nav-list">
        <a class="nav-item" href="javascript:;"><span class="icon">👤</span>个人中心</a>
      </nav>
    </aside>

    <!-- 2. 新增：主内容区（包裹顶部栏+原有个人端核心内容） -->
    <main class="main">
      <!-- 新增：顶部栏（面包屑+页面标题+个人用户信息） -->
      <header class="topbar">
        <div class="topbar-left">
          <div class="crumb">首页 / 个人仪表盘</div>
          <h2 class="page-title">个人仪表盘</h2>
        </div>
        <div class="topbar-right">
          <button class="icon-btn" aria-label="search">
            <span>🔍</span>
          </button>
          <button class="icon-btn" aria-label="notification">
            <span>🔔</span>
          </button>
          <div class="user">
            <div class="user-avatar">U</div>
            <div class="user-name">User</div>
          </div>
        </div>
      </header>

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
            <!-- 新增：个人申请产权表格滚动容器 -->
            <div class="personal-apply-table-container">
              <el-table
                  :data="personalApplyList.data"
                  border
                  size="small"
                  style="width: 100%;"
                  :cell-style="{ padding: '8px 10px' }"

              :header-cell-style="{ position: 'sticky', top: 0, background: '#fff', zIndex: 1 }"
              >
              <el-table-column prop="propertyName" label="产权名称" width="230" />
              <el-table-column prop="propertyType" label="产权分类" width="230" />
              <el-table-column
                  prop="approvalStatus"
                  label="审批状态"
                  width="230"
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
                <template #default>
                  <el-button type="text" size="small" @click="handleDetail">详情</el-button>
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
                    <span>{{ personalApplyList.rejectedCount }}</span> 个产权待管理员审批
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
              <el-button type="primary" size="small" @click="goToRenew">前往续费</el-button>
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
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import {useUserStore} from '@/store/userStore'
import { ElCard, ElTable, ElTableColumn, ElButton, ElIcon ,ElTag } from 'element-plus';
import { InfoFilled, WarningFilled } from '@element-plus/icons-vue';
import request from '../utils/request';

const userStore = useUserStore();
const userId = userStore.userInfo.userId;
// ========== 响应式数据定义 ==========
// 1. 顶部核心统计数据
const personalStats = ref({
  personalApplyCount: 100,
  teamApplyCount: 100,
  personalRenewAmount: 1250
});

// 2. 个人申请产权列表 + 消息统计
const personalApplyList = ref({
  data: [
    {
      propertyName: "专利二",
      propertyType: "发明专利",
      approvalStatus: 1 // 1-申请 2-组长审批 3-管理员审批 4-已通过
    },
    {
      propertyName: "专利三",
      propertyType: "实用新型",
      approvalStatus: 2
    },
    {
      propertyName: "专利四",
      propertyType: "外观设计",
      approvalStatus: 3
    },
    {
      propertyName: "专利四",
      propertyType: "外观设计",
      approvalStatus: 3
    },
    {
      propertyName: "专利四",
      propertyType: "外观设计",
      approvalStatus: 3
    }
  ],
  pendingCount: 2,
  rejectedCount: 1
});

// 3. 待续费产权列表 + 消息统计
const pendingRenewList = ref({
  data: [
    {
      propertyName: "专利二",
      renewStatus: 1, // 1-待续费 2-未到期 3-已过期
      renewDeadline: "2025-12-12"
    },
    {
      propertyName: "专利三",
      renewStatus: 2,
      renewDeadline: "2025-12-12"
    },
    {
      propertyName: "专利四",
      renewStatus: 3,
      renewDeadline: "2025-12-12"
    }
  ],
  pendingCount: 1,
  cancelledCount: 1
});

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
    case 3: bgColor = "#F59E0B"; break;
    case 4: bgColor = "#10B981"; break;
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
const handleDetail = () => {
  console.log("查看详情");
};

/**
 * 前往续费按钮点击事件
 */
const goToRenew = () => {
  console.log("前往续费页面");
};

// ========== 数据请求方法 ==========
/**
 * 加载顶部核心统计数据
 */
const loadPersonalStats = async () => {
  try {
    const { data } = await request.get('api/UserShow/userStats',{params:{userId}});
    personalStats.value = data;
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
  background: #1890ff;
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

.notification-badge {
  transform: scale(0.8);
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

.ip-dashboard {
  display: grid;
  grid-template-columns: 230px 1fr;
  min-height: 100vh;
  background: #f5f7fa;
  color: #1f2937;
}

/* 左侧侧边导航栏样式 */
.sidebar {
  background: #171c26;
  color: #e5e7eb;
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-mark {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #1f8ff4, #56d2ff);
  border-radius: 12px;
  display: grid;
  place-items: center;
  font-weight: 800;
  color: #fff;
  letter-spacing: 1px;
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

.nav-section {
  font-size: 12px;
  color: #6b7280;
  letter-spacing: 1px;
}

.nav-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  color: #d1d5db;
  text-decoration: none;
  transition: background 0.2s ease, color 0.2s ease;
  cursor: pointer;
}

.nav-item:hover {
  background: #232b3a;
}

.nav-item.active {
  background: #1f8ff4;
  color: #fff;
}

.icon {
  width: 20px;
  text-align: center;
}

/* 主内容区容器样式 */
.main {
  display: flex;
  flex-direction: column;
  padding: 20px 26px;
  gap: 18px;
}

/* 顶部栏样式 */
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.topbar-left {
  flex: 1;
}

.crumb {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 4px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
  margin: 0;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.icon-btn {
  width: 38px;
  height: 38px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  background: #fff;
  cursor: pointer;
  display: grid;
  place-items: center;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 6px 10px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1f8ff4, #56d2ff);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
}

/* 响应式适配：小屏幕隐藏侧边栏 */
@media (max-width: 1200px) {
  .ip-dashboard {
    grid-template-columns: 1fr;
  }

  .sidebar {
    display: none;
  }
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