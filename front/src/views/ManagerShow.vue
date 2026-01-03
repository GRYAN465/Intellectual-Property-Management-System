<template>
  <!-- 新根容器：支撑侧边栏+主内容区网格布局 -->
  <div class="ip-dashboard">
    <!-- 1. 新增：左侧侧边导航栏（样式与之前一致） -->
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

    <!-- 2. 新增：主内容区（包裹顶部栏+原有核心内容） -->
    <main class="main">
      <!-- 新增：顶部栏（面包屑+页面标题+用户信息） -->
      <header class="topbar">
        <div class="topbar-left">
          <div class="crumb">首页 / 管理员仪表盘</div>
          <h2 class="page-title">管理员仪表盘</h2>
        </div>
        <div class="topbar-right">
          <button class="icon-btn" aria-label="search">
            <span>🔍</span>
          </button>
          <button class="icon-btn" aria-label="notification">
            <span>🔔</span>
          </button>
          <div class="user">
            <div class="user-avatar">A</div>
            <div class="user-name">Admin</div>
          </div>
        </div>
      </header>

      <!-- 3. 原有核心内容：保留不变，外层保留 dashboard-container 容器 -->
      <div class="dashboard-container">
        <!-- 1. 顶部核心统计卡片区域：总产权数、活跃用户、总维护成本 -->
        <div class="dashboard-section dashboard-section-top">
          <!-- 总产权数卡片 -->
          <el-card shadow="hover" class="dashboard-card dashboard-card-primary">
            <div class="dashboard-card-header">
              <span class="dashboard-card-label">总产权数(个)</span>
              <span class="dashboard-card-value">{{ coreStats.totalIpCount || 0 }}</span>
            </div>
          </el-card>

          <!-- 活跃用户卡片 -->
          <el-card shadow="hover" class="dashboard-card dashboard-card-default">
            <div class="dashboard-card-header">
              <span class="dashboard-card-label">活跃用户(个)</span>
              <span class="dashboard-card-value">{{ coreStats.activeUserCount || 0 }}</span>
            </div>
          </el-card>

          <!-- 总计维护成本卡片 -->
          <el-card shadow="hover" class="dashboard-card dashboard-card-default">
            <div class="dashboard-card-header">
              <span class="dashboard-card-label">总计维护成本(元)</span>
              <span class="dashboard-card-value">{{ coreStats.totalMaintainCost || 0 }}</span>
            </div>
          </el-card>
        </div>

        <!-- 2. 待审批产权 + 产权状态区域 -->
        <div class="dashboard-section dashboard-section-middle">
          <!-- 待审批产权列表（宽占比） -->
          <el-card shadow="hover" class="dashboard-card dashboard-card-wide">
            <div class="dashboard-card-title-wrapper">
              <span class="dashboard-card-title">待审批产权</span>
            </div>
            <div class="pending-table-container">
              <el-table
                  :data="coreStats.pendingPatentsList"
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
              </el-table>
            </div>
            <div style="text-align: right; margin-top: 10px;">
              <el-button type="primary" size="small" @click="goToPend">前往审批</el-button>
            </div>
          </el-card>

          <!-- 产权状态饼图（窄占比） -->
          <el-card shadow="hover" class="dashboard-card dashboard-card-narrow">
            <div class="dashboard-card-title-wrapper">
              <span class="dashboard-card-title">产权状态</span>
              <span class="dashboard-tag">2025</span>
            </div>
            <div id="ipStatusChart" class="dashboard-chart"></div>
          </el-card>
        </div>

        <!-- 3. 年报统计大模块（核心交互：年份选择 + 产权分类选择） -->
        <el-card shadow="hover" class="dashboard-card dashboard-card-full-width">
          <!-- 年报标题 + 年份下拉选择框 + 产权分类下拉框 -->
          <div class="dashboard-annual-header">
            <span class="dashboard-annual-title">年报统计</span>
            <!-- 新增：产权分类下拉框 -->
            <el-select
                v-model="selectedIpType"
                placeholder="请选择产权类型"
                size="small"
                class="dashboard-iptype-select"
                @change="handleIpTypeChange"
            >
              <el-option
                  v-for="type in ipTypeList"
                  :key="type.value"
                  :label="type.label"
                  :value="type.value"
              />
            </el-select>
            <el-select
                v-model="selectedYear"
                placeholder="请选择年份"
                size="small"
                class="dashboard-year-select"
                @change="handleYearChange"
            >
              <el-option
                  v-for="year in yearList"
                  :key="year.value"
                  :label="year.label"
                  :value="year.value"
              />
            </el-select>
          </div>

          <!-- 3.1 年报子模块：三年趋势 + 年度核心统计卡片 -->
          <div class="dashboard-annual-submodule dashboard-annual-submodule-white">
            <div class="dashboard-annual-chart-row">
              <!-- 三年新申请数折线图 -->
              <div class="dashboard-annual-chart-item">
                <span class="dashboard-chart-subtitle">三年{{selectedIpType}}新申请数</span>
                <div id="annualApplyChart" class="dashboard-chart"></div>
              </div>

              <!-- 三年维护成本柱状图 -->
              <div class="dashboard-annual-chart-item">
                <span class="dashboard-chart-subtitle">三年{{selectedIpType}}维护成本走势</span>
                <div id="annualCostChart" class="dashboard-chart"></div>
              </div>

              <!-- 年度核心统计卡片 -->
              <div class="dashboard-annual-stats-card">
                <div class="dashboard-stats-item">
                  <span class="dashboard-stats-label">{{selectedYear}}年新申请产权数</span>
                  <span class="dashboard-stats-value">{{ annualReport.newApplyCount || 0 }}</span>
                </div>
                <div class="dashboard-stats-item">
                  <span class="dashboard-stats-label">{{selectedYear}}年续订订单数</span>
                  <span class="dashboard-stats-value">{{ annualReport.renewOrderCount || 0 }}</span>
                </div>
                <div class="dashboard-stats-item">
                  <span class="dashboard-stats-label">{{selectedYear}}年续费维护成本</span>
                  <span class="dashboard-stats-value">{{ annualReport.annualMaintainCost || 0 }} 元</span>
                </div>
                <div class="dashboard-stats-item">
                  <span class="dashboard-stats-label">{{selectedYear}}年登记成本</span>
                  <span class="dashboard-stats-value">{{ annualReport.annualRegisterCost || 0 }} 元</span>
                </div>
              </div>
            </div>
          </div>

          <!-- 3.2 年报子模块：月数据走势 -->
          <div class="dashboard-annual-submodule dashboard-annual-submodule-white">
            <span class="dashboard-chart-subtitle">{{selectedIpType}}月数据走势</span>
            <div id="monthlyTrendChart" class="dashboard-chart"></div>
          </div>

          <!-- 3.3 年报子模块：团队数据 + 产权分类数据 -->
          <div class="dashboard-section dashboard-annual-submodule-row">
            <!-- 团队数据（仅表格滚动，外层无滚动） -->
            <el-card shadow="hover" class="dashboard-card dashboard-card-team">
              <span class="dashboard-chart-subtitle">团队数据</span>
              <!-- 仅表格容器滚动，外层卡片无滚动 -->
              <div class="dashboard-team-table-container">
                <el-table
                    :data="annualReport.teamData || []"
                    border
                    size="small"
                    style="width: 100%;"
                    :cell-style="{ padding: '8px 10px' }"
                >
                  <el-table-column prop="teamName" label="团队名称" width="130" />
                  <el-table-column prop="applyCount" label="申请数" width="140" />
                  <el-table-column prop="renewCount" label="续费数" width="140" />
                  <el-table-column prop="cost" label="成本"  />
                </el-table>
              </div>
            </el-card>

            <!-- 产权分类数据（表格 + 饼图，无滚动） -->
            <el-card shadow="hover" class="dashboard-card dashboard-card-ratio">
              <span class="dashboard-chart-subtitle">分类数据</span>
              <div class="dashboard-ip-ratio-module">
                <el-table
                    :data="annualReport.ipRatioData || []"
                    border
                    size="small"
                    style="width: 75%;"
                    :cell-style="{ padding: '8px 10px' }"
                >
                  <el-table-column prop="ipType" label="知识产权" width="120" />
                  <el-table-column prop="count" label="数量" width="120"  />
                  <el-table-column prop="fee" label="续费额"  />
                </el-table>
                <div id="ipRatioChart" class="dashboard-chart-small"></div>
              </div>
            </el-card>
          </div>
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import * as echarts from 'echarts';
// 导入 Element Plus 组件（局部注册，按需引入）
import {ElCard, ElTable, ElTableColumn, ElSelect, ElOption, ElLoading, ElButton} from 'element-plus';
// 导入仪表盘接口（匹配managerShow.js的导出格式）
import request from '../utils/request'

// ========== 响应式数据定义（统一命名，清晰分类） ==========
// 1. 核心统计数据（总产权数、活跃用户、总维护成本、产权状态）
const coreStats = ref({
  totalIpCount: 2568,
  activeUserCount: 136,
  totalMaintainCost: 98765,
  ipStatusRatio: {
    valid: 1926,
    expired: 642,
    waiter:230
  },
  pendingPatentsList: [
    {
      id: 1,
      patentName: "一种智能终端数据加密方法",
      applicant: "张三",
      applyTime: "2025-11-20",
      status: "待审核"
    },
    {
      id: 2,
      patentName: "新能源汽车电池续航优化装置",
      applicant: "李四",
      applyTime: "2025-11-15",
      status: "待审核"
    },
    {
      id: 3,
      patentName: "人工智能图像识别算法",
      applicant: "王五",
      applyTime: "2025-11-10",
      status: "待审核"
    },
    {
      id: 4,
      patentName: "物联网设备远程控制系统",
      applicant: "赵六",
      applyTime: "2025-11-05",
      status: "待审核"
    }
  ]
});
// 2. 产权类型列表 + 选中类型（新增核心）
const ipTypeList = ref([
  { value: "专利", label: "专利" },
  { value: "著作权", label: "著作权" },
  { value: "商标", label: "商标" }
]);
const selectedIpType = ref('专利'); // 默认选中专利
// 3. 年份列表初始值 + 选中年份
const yearList = ref([
  { value: "2024", label: "2024年" },
  { value: "2023", label: "2023年" },
  { value: "2022", label: "2022年" }
]);
const selectedYear = ref('2024');
// 4. 年报数据初始值（按年份+产权类型默认返回2024年-专利数据）
const annualReport = ref({
  newApplyCount: 2100,
  renewOrderCount: 1850,
  annualMaintainCost: 52000,
  annualRegisterCost:9929,
  threeYearTrend: {
    newApply: [1800, 1950, 2100],
    maintainCost: [45000, 48000, 52000],
    years: ["2022", "2023", "2024"]
  },
  monthlyTrend: {
    monthApply: [10, 20, 30, 25, 40, 50, 45, 60, 55, 70, 65, 80],
    monthCost: [500, 800, 1200, 1000, 1500, 2000, 1800, 2500, 2200, 3000, 2800, 3500],
    months: ["1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12"]
  },
  teamData: [
    {
      teamName: "研发一组",
      applyCount: 356,
      renewCount: 289,
      cost: 15600
    },
    {
      teamName: "研发二组",
      applyCount: 298,
      renewCount: 245,
      cost: 12800
    },
    {
      teamName: "市场组",
      applyCount: 102,
      renewCount: 89,
      cost: 5600
    },
    {
      teamName: "研发三组",
      applyCount: 280,
      renewCount: 220,
      cost: 11500
    },
    {
      teamName: "运营组",
      applyCount: 95,
      renewCount: 80,
      cost: 4800
    },
    {
      teamName: "测试组",
      applyCount: 78,
      renewCount: 65,
      cost: 3200
    }
  ],
  ipRatioData: [
    {
      ipType: "专利",
      count: 7052,
      fee: 21943,
      color: "#003366"
    },
    {
      ipType: "著作权",
      count: 6437,
      fee: 21943,
      color: "#0066CC"
    },
    {
      ipType: "商标",
      count: 4221,
      fee: 21943,
      color: "#66B2FF"
    },
  ]
});
// ECharts 实例缓存（用于销毁和自适应）
const chartsInstance = ref({});
// 加载状态
const loadingInstance = ref(null);

// ========== ECharts 相关方法（统一封装，便于维护） ==========
/**
 * 初始化产权状态饼图
 */
const initIpStatusChart = () => {
  const dom = document.getElementById('ipStatusChart');
  if (!dom) return;

  chartsInstance.value.ipStatusChart = echarts.init(dom);
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    series: [{
      type: 'pie',
      radius: ['10%', '70%'],
      center: ['50%', '50%'],
      data: [
        { value: coreStats.value.ipStatusRatio?.valid || 0, name: '有效' },
        { value: coreStats.value.ipStatusRatio?.expired || 0, name: '过期' },
        { value: coreStats.value.ipStatusRatio?.waiter || 0, name: '待续费' }
      ],
      color: ['#1890ff', '#ccc','#003366'],
      label: { show: true, formatter: '{d}%' }
    }]
  };
  chartsInstance.value.ipStatusChart.setOption(option);
};

/**
 * 初始化三年趋势图表（新申请折线图 + 维护成本柱状图）
 */
const initThreeYearTrendCharts = () => {
  // 三年新申请数折线图
  const applyDom = document.getElementById('annualApplyChart');
  if (applyDom) {
    chartsInstance.value.annualApplyChart = echarts.init(applyDom);
    const applyOption = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'axis' },
      grid: { left: '10%', right: '10%', bottom: '10%' },
      xAxis: {
        type: 'category',
        data: annualReport.value.threeYearTrend.years || [],
        axisLine: { lineStyle: { color: '#ebeef5' } }
      },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#ebeef5' } } },
      series: [{
        type: 'line',
        data: annualReport.value.threeYearTrend.newApply || [],
        lineStyle: { color: '#1890ff', width: 2 },
        symbol: 'circle',
        itemStyle: { color: '#1890ff' }
      }]
    };
    chartsInstance.value.annualApplyChart.setOption(applyOption);
  }

  // 三年维护成本柱状图
  const costDom = document.getElementById('annualCostChart');
  if (costDom) {
    chartsInstance.value.annualCostChart = echarts.init(costDom);
    const costOption = {
      backgroundColor: 'transparent',
      tooltip: { trigger: 'item' },
      grid: { left: '10%', right: '10%', bottom: '10%' },
      xAxis: {
        type: 'category',
        data: annualReport.value.threeYearTrend.years || [],
        axisLine: { lineStyle: { color: '#ebeef5' } }
      },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#ebeef5' } } },
      series: [{
        type: 'bar',
        data: annualReport.value.threeYearTrend.maintainCost || [],
        itemStyle: { color: '#1890ff' }
      }]
    };
    chartsInstance.value.annualCostChart.setOption(costOption);
  }
};

/**
 * 初始化月数据走势双折线图
 */
const initMonthlyTrendChart = () => {
  const dom = document.getElementById('monthlyTrendChart');
  if (!dom) return;

  chartsInstance.value.monthlyTrendChart = echarts.init(dom);
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'axis' },
    legend: { data: ['月申请数', '维护成本'], top: 0 },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: annualReport.value.monthlyTrend.months || [],
      axisLine: { lineStyle: { color: '#ebeef5' } }
    },
    yAxis: [
      { type: 'value', name: '数量', axisLine: { lineStyle: { color: '#ebeef5' } } },
      { type: 'value', name: '成本（元）', position: 'right', axisLine: { lineStyle: { color: '#ebeef5' } } }
    ],
    series: [
      {
        name: '月申请数',
        type: 'line',
        yAxisIndex: 0,
        data: annualReport.value.monthlyTrend.monthApply || [],
        lineStyle: { color: '#1890ff' },
        areaStyle: { color: 'rgba(24, 144, 255, 0.1)' }
      },
      {
        name: '维护成本',
        type: 'line',
        yAxisIndex: 1,
        data: annualReport.value.monthlyTrend.monthCost || [],
        lineStyle: { color: '#66B2FF', type: 'dashed' }
      }
    ]
  };
  chartsInstance.value.monthlyTrendChart.setOption(option);
};

/**
 * 初始化产权分类饼图
 */
const initIpRatioChart = () => {
  const dom = document.getElementById('ipRatioChart');
  if (!dom) return;

  chartsInstance.value.ipRatioChart = echarts.init(dom);
  const pieData = (annualReport.value.ipRatioData || []).map(item => ({
    name: item.ipType,
    value: item.count,
    itemStyle: { color: item.color }
  }));
  const option = {
    backgroundColor: 'transparent',
    tooltip: { trigger: 'item', formatter: '{b}: {c}' },
    series: [{
      type: 'pie',
      radius: ['20%', '70%'],
      center: ['50%', '50%'],
      data: pieData,
      label: { show: false }
    }]
  };
  chartsInstance.value.ipRatioChart.setOption(option);
};

/**
 * 统一初始化所有图表
 */
const initAllCharts = () => {
  initIpStatusChart();
  initThreeYearTrendCharts();
  initMonthlyTrendChart();
  initIpRatioChart();
};

/**
 * ECharts 窗口自适应
 */
const handleChartResize = () => {
  Object.values(chartsInstance.value).forEach(chart => chart?.resize());
};

// ========== 数据请求相关方法（整合 API，清晰流程） ==========
/**
 * 加载核心统计数据
 */
const loadCoreStats = async () => {
  try {
    const { data } = await request.get('api/ManagerShow/coreStats');
    coreStats.value = data;
  } catch (error) {
    console.error('加载核心统计数据失败：', error);
  }
};

/**
 * 加载待审批产权列表
 */
const loadPendingPatents = async () => {
  try {
    const { data } = await request.get('api/ManagerShow/coreStats');
    coreStats.value = data;
  } catch (error) {
    console.error('加载待审批产权列表失败：', error);
  }
};

/**
 * 加载年份列表
 */
const loadYearList = async () => {
  try {
    const { data } = await request.get('api/ManagerShow/yearList');
    yearList.value = data
    // 默认选中最新年份（列表第一个）
    if (data.length > 0) {
      selectedYear.value = data[0].value;
    }
  } catch (error) {
    console.error('加载年份列表失败：', error);
  }
};

/**
 * 按年份+产权类型加载年度报告数据（核心修改：新增ipType参数）
 * @param {string} year - 要查询的年份
 * @param {string} ipType - 要查询的产权类型（专利/著作权/商标）
 */
const loadAnnualReportByCondition = async (year, ipType) => {
  try {
    // 接口参数新增 ipType 字段，与年份一起传递
    const { data } = await request.get('api/ManagerShow/annualReport',{params:{ year:year,ipType: ipType }});
    annualReport.value = data;
    // 重新渲染图表
    initAllCharts();
  } catch (error) {
    console.error(`加载${year}年-${ipType}的年度报告数据失败：`, error);
  }
};
const goToPend = () => {
  console.log("前往审批页面");
};
/**
 * 年份选择变更事件处理
 */
const handleYearChange = async (year) => {
  if (!year) return;
  // 显示加载状态
  loadingInstance.value = ElLoading.service({
    lock: true,
    text: '正在加载数据...',
    background: 'rgba(0, 0, 0, 0.1)'
  });
  try {
    // 传递 年份 + 当前选中的产权类型
    await loadAnnualReportByCondition(year, selectedIpType.value);
  } finally {
    // 关闭加载状态
    loadingInstance.value?.close();
  }
};

/**
 * 产权类型选择变更事件处理（新增）
 */
const handleIpTypeChange = async (ipType) => {
  if (!ipType) return;
  // 显示加载状态
  loadingInstance.value = ElLoading.service({
    lock: true,
    text: '正在加载数据...',
    background: 'rgba(0, 0, 0, 0.1)'
  });
  try {
    // 传递 当前选中的年份 + 产权类型
    await loadAnnualReportByCondition(selectedYear.value, ipType);
  } finally {
    // 关闭加载状态
    loadingInstance.value?.close();
  }
};

// ========== 生命周期钩子（统一管理，避免内存泄漏） ==========
onMounted(async () => {
  loadingInstance.value = ElLoading.service({
    lock: true,
    text: '初始化页面数据...',
    background: 'rgba(0, 0, 0, 0.1)'
  });

  try {
    await Promise.all([
      loadCoreStats(),
      loadPendingPatents(),
      loadYearList()
    ]);
    // 初始化加载：默认年份 + 默认产权类型
    if (selectedYear.value && selectedIpType.value) {
      await loadAnnualReportByCondition(selectedYear.value, selectedIpType.value);
    }
    window.addEventListener('resize', handleChartResize);

    // 关键修复：无论接口是否成功，都用当前数据（初始数据）初始化图表
    initAllCharts();
  } catch (error) {
    console.error('页面初始化数据加载失败：', error);
    // 即使接口报错，也用初始数据渲染图表
    initAllCharts();
  } finally {
    loadingInstance.value?.close();
  }
});

onUnmounted(() => {
  // 移除窗口 resize 事件监听
  window.removeEventListener('resize', handleChartResize);
  // 销毁所有 ECharts 实例（避免内存泄漏）
  Object.values(chartsInstance.value).forEach(chart => chart?.dispose());
  // 关闭加载实例
  loadingInstance.value?.close();
});
</script>

<style scoped>
/* 统一样式命名格式：dashboard-xxx，层级清晰 */
.dashboard-container {
  padding: 20px;
  background-color: #f5f7fa;
  /* 移除外层容器滚动 */
  overflow: visible;
}

/* 区域通用样式 */
.dashboard-section {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
  /* 移除外层区域滚动 */
  overflow: visible;
}

/* 顶部核心统计区域 */
.dashboard-section-top {
  flex-wrap: wrap;
}

/* 中间待审批+产权状态区域 */
.dashboard-section-middle {
  flex-wrap: wrap;
}

/* 卡片通用样式 */
.dashboard-card {
  border-radius: 8px;
  overflow: hidden;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08) !important;
  box-sizing: border-box;
  /* 移除卡片外层滚动 */
  overflow: visible;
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

.dashboard-card-narrow {
  flex: 1;
  min-width: 200px;
}

.dashboard-card-full-width {
  width: 100%;
  margin-bottom: 15px;
  background: #f5f7fa;
  border: none;
  box-shadow: none !important;
  /* 移除外层滚动 */
  overflow: visible;
}

/* 团队数据卡片：固定高度，内部表格滚动 */
.dashboard-card-team {
  flex: 1;
  min-width: 300px;
  margin-bottom: 0;
  height: 350px;
  padding: 12px 16px;
  /* 外层无滚动 */
  overflow: hidden;

}

/* 分类数据卡片：无滚动，尺寸适配 */
.dashboard-card-ratio {
  flex: 1;
  min-width: 300px;
  margin-bottom: 0;
  height: 350px;
  padding: 12px 16px;
  /* 外层无滚动 */
  overflow: visible;
}

/* 卡片内部样式 */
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
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  box-sizing: border-box;
}

.dashboard-card-title {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.dashboard-tag {
  color: #909399;
  font-size: 12px;
  padding: 2px 8px;
  background: #f5f7fa;
  border-radius: 4px;
}

/* 年报相关样式 */
.dashboard-annual-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px 16px;
  margin-bottom: 15px;
  box-sizing: border-box;
}

.dashboard-annual-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
}

/* 新增：产权类型下拉框样式 */
.dashboard-iptype-select {
  width: 120px;
}

.dashboard-year-select {
  width: 120px;
}

.dashboard-annual-submodule {
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 15px;
  box-sizing: border-box;
  /* 移除子模块滚动 */
  overflow: visible;
}

.dashboard-annual-submodule-white {
  background: #fff;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.05);
}

.dashboard-annual-chart-row {
  display: flex;
  gap: 20px;
  align-items: flex-start;
  /* 移除图表行滚动 */
  overflow: visible;
}

.dashboard-annual-chart-item {
  flex: 1;
}

.dashboard-annual-submodule-row {
  flex-wrap: nowrap;
  gap: 20px;
  /* 移除行滚动 */
  overflow: visible;
}

/* 图表通用样式 */
.dashboard-chart {
  width: 100%;
  height: 200px;
  box-sizing: border-box;
}

.dashboard-chart-small {
  width: 120px;
  height: 120px;
}

.dashboard-chart-subtitle {
  display: block;
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
  padding-left: 5px;
  font-weight: 500;
}

/* 统计卡片样式 */
.dashboard-annual-stats-card {
  flex: 0 0 240px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  box-shadow: 0 1px 8px rgba(0, 0, 0, 0.05);
}

.dashboard-stats-item {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.dashboard-stats-label {
  font-size: 14px;
  color: #909399;
}

.dashboard-stats-value {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
}

/* 团队数据表格容器：仅表格滚动，固定高度 */
.dashboard-team-table-container {
  width: 100%;
  height: 240px; /* 适配卡片高度，预留标题空间 */
  overflow-y: auto; /* 仅垂直滚动 */
  overflow-x: hidden; /* 隐藏水平滚动 */
  box-sizing: border-box;
  margin-top: 8px;
}

/* 分类数据模块：无滚动，适配布局 */
.dashboard-ip-ratio-module {
  background: #fff;
  padding: 15px;
  border-radius: 8px;
  display: flex;
  gap: 10px;
  align-items: center;
  height: 240px;
  box-sizing: border-box;
  /* 移除滚动 */
  overflow: visible;
}

/* 待审批表格容器样式 */
.pending-table-container {
  width: 100%;
  height: 200px; /* 固定高度，可根据需求调整 */
  overflow-y: auto; /* 垂直方向溢出滚动 */
  overflow-x: hidden; /* 隐藏水平滚动（可选） */
  margin: 8px 0; /* 上下间距 */
}

/* 优化滚动条样式（统一风格） */
.pending-table-container::-webkit-scrollbar,
.dashboard-team-table-container::-webkit-scrollbar {
  width: 6px;
}
.pending-table-container::-webkit-scrollbar-track,
.dashboard-team-table-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}
.pending-table-container::-webkit-scrollbar-thumb,
.dashboard-team-table-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}
.pending-table-container::-webkit-scrollbar-thumb:hover,
.dashboard-team-table-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 表格 hover 高亮 */
.el-table__row:hover>td {
  background-color: #f5f7fa !important;
}

/* 根布局：侧边栏+主内容区网格布局 */
.ip-dashboard {
  display: grid;
  grid-template-columns: 230px 1fr;
  min-height: 100vh;
  background: #f5f7fa;
  color: #1f2937;
  /* 根容器无滚动 */
  overflow: visible;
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
  /* 主内容区无滚动 */
  overflow: visible;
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

  .toolbar,
  .toolbar-right {
    flex-wrap: wrap;
  }
}

/* 响应式适配（适配不同屏幕尺寸） */
@media (max-width: 1024px) {
  .dashboard-section, .dashboard-annual-chart-row {
    flex-wrap: wrap;
  }

  .dashboard-card-wide, .dashboard-card-narrow, .dashboard-annual-chart-item {
    flex: 1 1 100%;
  }

  .dashboard-annual-stats-card {
    flex: 1 1 100%;
  }
}

@media (max-width: 768px) {
  .pending-table-container {
    height: 200px; /* 小屏幕调整高度 */
  }

  .dashboard-section-top, .dashboard-section-middle, .dashboard-annual-chart-row {
    flex-direction: column;
  }

  .dashboard-annual-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .dashboard-chart {
    height: 180px;
  }

  .dashboard-ip-ratio-module {
    flex-direction: column;
    height: auto;
  }

  /* 移动端团队表格高度适配 */
  .dashboard-card-team {
    height: 350px;
  }
  .dashboard-team-table-container {
    height: 290px;
  }
}
</style>