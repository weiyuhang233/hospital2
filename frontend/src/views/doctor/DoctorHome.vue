<template>
  <div class="doctor-home">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon blue">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">今日患者</div>
              <div class="stat-value">{{ stats.todayTotal || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon orange">
              <i class="el-icon-time"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">待接诊</div>
              <div class="stat-value">{{ stats.todayPending || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon green">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">已完成</div>
              <div class="stat-value">{{ stats.todayCompleted || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon purple">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-info">
              <div class="stat-label">病历总数</div>
              <div class="stat-value">{{ stats.totalRecords || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 中间内容区 -->
    <el-row :gutter="20" class="content-row">
      <!-- 左侧：今日预约 -->
      <el-col :span="16">
        <el-card class="section-card" shadow="hover">
          <div class="card-header">
            <div class="header-title">
              <i class="el-icon-calendar"></i>
              <span>今日预约</span>
            </div>
            <el-tag type="success" size="small">工作中</el-tag>
          </div>
          
          <div class="schedule-list">
            <div class="schedule-item" v-for="(item, index) in todayAppointments" :key="item.id">
              <div class="schedule-time">
                <i class="el-icon-time"></i>
                <span>{{ periodLabel(item.period) }} {{ item.startTime ? formatTime(item.startTime) : '' }}</span>
              </div>
              <div class="schedule-info">
                <span class="patient-name">{{ item.userName }}</span>
                <el-tag :type="getStatusType(item.status)" size="small">{{ statusLabel(item.status) }}</el-tag>
              </div>
            </div>
            <div v-if="todayAppointments.length === 0" class="empty-data">
              <i class="el-icon-info"></i>
              <p>暂无预约记录</p>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：待接诊患者 -->
      <el-col :span="8">
        <el-card class="section-card" shadow="hover">
          <div class="card-header">
            <div class="header-title">
              <i class="el-icon-user-solid"></i>
              <span>待接诊患者</span>
            </div>
            <el-button type="text" class="view-all" @click="goToManage('appointments')">
              查看全部 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>
          
          <div class="patient-queue">
            <div class="queue-item" v-for="(item, index) in pendingPatients" :key="item.id">
              <div class="queue-number">
                <span class="number-label">排队号</span>
                <span class="number-value">A{{ String(index + 1).padStart(3, '0') }}</span>
              </div>
              <div class="queue-info">
                <div class="patient-name">{{ item.userName }}</div>
                <div class="queue-time">
                  <i class="el-icon-time"></i>
                  <span>{{ periodLabel(item.period) }}</span>
                </div>
              </div>
              <div class="queue-actions">
                <el-button type="primary" size="mini" @click="callPatient(item)">接诊</el-button>
              </div>
            </div>
            <div v-if="pendingPatients.length === 0" class="empty-data">
              <i class="el-icon-info"></i>
              <p>暂无待接诊患者</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部：快捷操作 -->
    <el-row class="quick-actions-row">
      <el-card class="quick-actions-card" shadow="hover">
        <div class="quick-title">快捷操作</div>
        <el-row :gutter="20" class="quick-list">
          <el-col :span="8">
            <div class="quick-item" @click="goToManage('appointments')">
              <div class="quick-icon blue">
                <i class="el-icon-user"></i>
              </div>
              <div class="quick-label">患者管理</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="quick-item" @click="goToManage('appointments')">
              <div class="quick-icon green">
                <i class="el-icon-document"></i>
              </div>
              <div class="quick-label">病历管理</div>
            </div>
          </el-col>
          <el-col :span="8">
            <div class="quick-item" @click="$router.push('/profile')">
              <div class="quick-icon purple">
                <i class="el-icon-user-solid"></i>
              </div>
              <div class="quick-label">个人中心</div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </el-row>
  </div>
</template>

<script>
import statsApi from '@/api/stats';
import appointmentApi from '@/api/appointment';

export default {
  name: 'DoctorHome',
  data() {
    return {
      stats: {},
      todayAppointments: [],
      pendingPatients: [],
      loading: false
    };
  },
  mounted() {
    this.loadData();
  },
  methods: {
    async loadData() {
      this.loading = true;
      try {
        const statsRes = await statsApi.doctor();
        this.stats = statsRes.data.data || {};

        const today = new Date().toISOString().slice(0, 10);
        const apptRes = await appointmentApi.pageDoctor({ 
          pageNo: 1, 
          pageSize: 10, 
          date: today 
        });
        this.todayAppointments = apptRes.data.data.records || [];
        
        // 筛选待接诊患者
        this.pendingPatients = this.todayAppointments.filter(item => item.status === 'PENDING');
      } catch (err) {
        this.$message.error('加载首页数据失败');
      } finally {
        this.loading = false;
      }
    },
    goToManage(tab) {
      this.$router.push({ path: '/doctor/manage', query: { tab } });
    },
    callPatient(row) {
      this.$router.push({ path: '/doctor/manage', query: { tab: 'appointments', recordApptId: row.id } });
    },
    periodLabel(period) {
      const map = { MORNING: '上午', AFTERNOON: '下午', EVENING: '晚上' };
      return map[period] || period || '-';
    },
    formatTime(timeStr) {
      if (!timeStr) return '';
      const time = String(timeStr);
      return time.slice(0, 5);
    },
    statusLabel(status) {
      const map = { 
        PENDING: '待就诊', 
        SIGNED_IN: '已签到', 
        COMPLETED: '已完成', 
        CANCELLED: '已取消', 
        EXPIRED: '已过期' 
      };
      return map[status] || status || '-';
    },
    getStatusType(status) {
      if (status === 'COMPLETED') return 'success';
      if (status === 'SIGNED_IN') return 'warning';
      if (status === 'PENDING') return 'primary';
      if (status === 'CANCELLED' || status === 'EXPIRED') return 'info';
      return '';
    }
  },
};
</script>

<style scoped>
.doctor-home {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  border: none;
  overflow: hidden;
}

.stat-card :deep(.el-card__body) {
  padding: 0;
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 24px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 28px;
  color: #fff;
}

.stat-icon.blue {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
}

.stat-icon.orange {
  background: linear-gradient(135deg, #e6a23c 0%, #d48806 100%);
}

.stat-icon.green {
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
}

.stat-icon.purple {
  background: linear-gradient(135deg, #909399 0%, #73767a 100%);
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

/* 内容卡片 */
.content-row {
  margin-bottom: 20px;
}

.section-card {
  border-radius: 12px;
  border: none;
}

.section-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.header-title {
  display: flex;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.header-title i {
  margin-right: 8px;
  color: #409eff;
  font-size: 18px;
}

.view-all {
  color: #409eff;
  font-size: 13px;
}

.view-all:hover {
  color: #67c23a;
}

/* 今日预约列表 */
.schedule-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.schedule-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.schedule-item:hover {
  background: #ecf5ff;
  transform: translateX(4px);
}

.schedule-time {
  display: flex;
  align-items: center;
  color: #606266;
  font-size: 14px;
}

.schedule-time i {
  margin-right: 8px;
  color: #409eff;
}

.schedule-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.patient-name {
  font-weight: 500;
  color: #303133;
  font-size: 15px;
}

/* 待接诊队列 */
.patient-queue {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.queue-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  border-left: 3px solid #409eff;
  transition: all 0.3s;
}

.queue-item:hover {
  background: #ecf5ff;
  box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
}

.queue-number {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 80px;
  padding: 8px 12px;
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border-radius: 8px;
  color: #fff;
  margin-right: 16px;
}

.number-label {
  font-size: 12px;
  opacity: 0.9;
}

.number-value {
  font-size: 20px;
  font-weight: bold;
  margin-top: 2px;
}

.queue-info {
  flex: 1;
}

.queue-info .patient-name {
  font-size: 15px;
  margin-bottom: 6px;
}

.queue-time {
  display: flex;
  align-items: center;
  color: #909399;
  font-size: 13px;
}

.queue-time i {
  margin-right: 4px;
}

.queue-actions {
  margin-left: 16px;
}

/* 快捷操作 */
.quick-actions-row {
  margin-bottom: 20px;
}

.quick-actions-card {
  border-radius: 12px;
  border: none;
}

.quick-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.quick-list {
  text-align: center;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px 16px;
  background: #f5f7fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.quick-item:hover {
  background: #ecf5ff;
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.quick-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 12px;
  font-size: 24px;
  color: #fff;
}

.quick-icon.blue {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
}

.quick-icon.green {
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
}

.quick-icon.purple {
  background: linear-gradient(135deg, #909399 0%, #73767a 100%);
}

.quick-label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

/* 空数据 */
.empty-data {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-data i {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.empty-data p {
  margin: 0;
  font-size: 14px;
}
</style>
