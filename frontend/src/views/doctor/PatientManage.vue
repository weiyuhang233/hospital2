<template>
  <div class="patient-manage">
    <!-- 顶部筛选区 -->
    <el-card class="filter-card" shadow="hover">
      <div class="filter-header">
        <div class="header-title">
          <i class="el-icon-search"></i>
          <span>患者查询</span>
        </div>
        <div class="search-box">
          <el-input
            v-model="query.keyword"
            placeholder="搜索姓名、学号、手机号或账号"
            clearable
            @keyup.enter.native="onSearch"
            @clear="onSearch"
          >
            <i slot="prefix" class="el-input__icon el-icon-search"></i>
          </el-input>
          <el-button type="primary" @click="onSearch">搜索</el-button>
        </div>
      </div>
    </el-card>

    <!-- 患者列表 -->
    <div class="patient-list" v-loading="loading">
      <div class="patient-card" v-for="(patient, index) in patients" :key="patient.userId">
        <div class="card-left">
          <div class="patient-avatar">
            <i class="el-icon-user"></i>
          </div>
          <div class="patient-info">
            <div class="info-row">
              <span class="patient-name">{{ patient.realName }}</span>
              <span class="patient-gender" :class="patient.gender === '男' ? 'male' : 'female'">
                {{ patient.gender || '男' }}
              </span>
            </div>
            <div class="info-row">
              <i class="el-icon-iphone"></i>
              <span>{{ patient.phone || '-' }}</span>
            </div>
            <div class="info-row">
              <i class="el-icon-user-solid"></i>
              <span>账号：{{ patient.username }}</span>
            </div>
            <div class="info-row" v-if="patient.studentNo">
              <i class="el-icon-reading"></i>
              <span>学号：{{ patient.studentNo }}</span>
            </div>
          </div>
        </div>
        <div class="card-right">
          <div class="queue-number" v-if="patient.queueNo">
            <span class="number-label">排队号</span>
            <span class="number-value">{{ patient.queueNo }}</span>
          </div>
          <el-button type="primary" plain @click="openDetail(patient)">查看详情</el-button>
        </div>
      </div>
      
      <div v-if="patients.length === 0 && !loading" class="empty-data">
        <i class="el-icon-info"></i>
        <p>暂无患者数据</p>
      </div>
    </div>

    <!-- 分页 -->
    <el-card class="pagination-card" shadow="hover" v-if="page.total > 0">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :page-size="page.pageSize"
        :current-page.sync="page.pageNo"
        :total="page.total"
        @current-change="fetchPatients"
      />
    </el-card>

    <!-- 患者详情抽屉 -->
    <el-drawer title="患者详情" :visible.sync="detail.visible" size="60%">
      <div v-loading="detail.loading" class="detail-content">
        <el-card class="detail-card" shadow="never">
          <div slot="header" class="detail-header">
            <div class="patient-basic">
              <div class="patient-avatar-large">
                <i class="el-icon-user"></i>
              </div>
              <div class="patient-detail-info">
                <h3>{{ detail.data?.user?.realName }}</h3>
                <p>{{ detail.data?.user?.gender || '男' }} · {{ detail.data?.user?.age || '-' }}岁</p>
              </div>
            </div>
          </div>
          
          <el-descriptions :column="2" border size="medium">
            <el-descriptions-item label="用户 ID">
              <el-tag size="small">{{ detail.data?.user?.userId || '-' }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="账号">{{ detail.data?.user?.username || '-' }}</el-descriptions-item>
            <el-descriptions-item label="手机号">
              <i class="el-icon-iphone"></i> {{ detail.data?.user?.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="学号" v-if="detail.data?.user?.studentNo">
              <i class="el-icon-reading"></i> {{ detail.data?.user?.studentNo }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>

        <el-tabs v-model="detail.activeTab" class="detail-tabs">
          <el-tab-pane label="历史预约" name="appointments">
            <div class="timeline-container">
              <div class="timeline-item" v-for="(item, idx) in detail.data?.appointments" :key="item.id">
                <div class="timeline-marker"></div>
                <div class="timeline-content">
                  <div class="timeline-header">
                    <span class="timeline-title">预约 #{{ item.id }}</span>
                    <el-tag :type="getStatusType(item.status)" size="small">{{ statusLabel(item.status) }}</el-tag>
                  </div>
                  <div class="timeline-body">
                    <div class="timeline-row">
                      <i class="el-icon-calendar"></i>
                      <span>就诊时间：{{ formatApptTime(item) }}</span>
                    </div>
                    <div class="timeline-row" v-if="item.createdAt">
                      <i class="el-icon-time"></i>
                      <span>预约时间：{{ item.createdAt }}</span>
                    </div>
                    <div class="timeline-row" v-if="item.signTime">
                      <i class="el-icon-circle-check"></i>
                      <span>签到时间：{{ item.signTime }}</span>
                    </div>
                    <div class="timeline-row" v-if="item.finishTime">
                      <i class="el-icon-success"></i>
                      <span>完成时间：{{ item.finishTime }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-if="(!detail.data?.appointments || detail.data.appointments.length === 0)" class="empty-tip">
                <i class="el-icon-info"></i>
                <p>暂无预约记录</p>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="历史病历" name="records">
            <div class="timeline-container">
              <div class="timeline-item" v-for="(item, idx) in detail.data?.records" :key="item.id">
                <div class="timeline-marker green"></div>
                <div class="timeline-content">
                  <div class="timeline-header">
                    <span class="timeline-title">病历 #{{ item.id }}</span>
                    <el-button type="text" size="small" @click="openRecordDetail(item)">查看详情</el-button>
                  </div>
                  <div class="timeline-body">
                    <div class="timeline-row">
                      <i class="el-icon-document"></i>
                      <span>诊断：{{ item.diagnosis || '暂无诊断' }}</span>
                    </div>
                    <div class="timeline-row" v-if="item.createdAt">
                      <i class="el-icon-time"></i>
                      <span>创建时间：{{ item.createdAt }}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div v-if="(!detail.data?.records || detail.data.records.length === 0)" class="empty-tip">
                <i class="el-icon-info"></i>
                <p>暂无病历记录</p>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-drawer>

    <!-- 病历详情对话框 -->
    <el-dialog title="病历详情" :visible.sync="recordDetail.visible" width="800px" :append-to-body="true">
      <div v-if="recordDetail.data" class="record-detail">
        <el-descriptions :column="2" border size="small" class="mb-3">
          <el-descriptions-item label="病历 ID">{{ recordDetail.data.id }}</el-descriptions-item>
          <el-descriptions-item label="预约 ID">{{ recordDetail.data.appointmentId }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ recordDetail.data.createdAt }}</el-descriptions-item>
        </el-descriptions>

        <el-card class="section-card" shadow="never">
          <div slot="header" class="section-header">
            <i class="el-icon-document"></i>
            <span>诊断信息</span>
          </div>
          <el-form label-width="80px">
            <el-form-item label="诊断">
              <el-input type="textarea" :rows="3" :value="recordDetail.data.diagnosis" disabled />
            </el-form-item>
            <el-form-item label="建议">
              <el-input type="textarea" :rows="3" :value="recordDetail.data.advice" disabled />
            </el-form-item>
            <el-form-item label="附件">
              <el-input :value="recordDetail.data.attachments" disabled placeholder="无" />
            </el-form-item>
          </el-form>
        </el-card>

        <el-card class="section-card" shadow="never">
          <div slot="header" class="section-header">
            <i class="el-icon-reading"></i>
            <span>处方明细</span>
          </div>
          <el-table :data="recordDetail.data.prescriptionItems || []" size="medium" border stripe>
            <el-table-column prop="drugNameSnapshot" label="药品名称" min-width="200" />
            <el-table-column prop="quantity" label="数量" width="80" align="center" />
            <el-table-column prop="usageText" label="用法用量" min-width="200" />
            <el-table-column prop="remark" label="备注" min-width="150" />
          </el-table>
          <div v-if="(!recordDetail.data.prescriptionItems || recordDetail.data.prescriptionItems.length === 0)" class="empty-tip">
            <p>暂无处方药品</p>
          </div>
        </el-card>
      </div>
      <div v-else class="empty-tip">
        <i class="el-icon-info"></i>
        <p>暂无数据</p>
      </div>
      <span slot="footer">
        <el-button @click="recordDetail.visible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import patientApi from '@/api/patient';
import recordApi from '@/api/record';

export default {
  name: 'PatientManage',
  data() {
    return {
      query: {
        keyword: ''
      },
      patients: [],
      loading: false,
      page: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      detail: {
        visible: false,
        loading: false,
        activeTab: 'appointments',
        userId: null,
        data: null
      },
      recordDetail: {
        visible: false,
        data: null
      }
    };
  },
  created() {
    this.fetchPatients();
  },
  methods: {
    periodLabel(period) {
      const map = { MORNING: '上午', AFTERNOON: '下午', EVENING: '晚上' };
      return map[period] || period || '-';
    },
    formatApptTime(row) {
      const rawDate = row?.scheduleDate;
      let date = '-';
      if (rawDate) {
        if (typeof rawDate === 'string') {
          date = rawDate;
        } else if (typeof rawDate === 'object') {
          const y = rawDate.year;
          const m = rawDate.monthValue || rawDate.month;
          const d = rawDate.dayOfMonth || rawDate.day;
          if (y && m && d) {
            date = `${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
          }
        }
      }

      const period = this.periodLabel(row?.period);
      const start = row?.startTime ? String(row.startTime).slice(0, 5) : '';
      const end = row?.endTime ? String(row.endTime).slice(0, 5) : '';
      const range = start && end ? `${start}-${end}` : '';

      if (date === '-' && !range && (!row?.period)) {
        return row?.scheduleId ? `排班 ID:${row.scheduleId}` : '-';
      }
      return `${date} ${period}${range ? `（${range}）` : ''}`;
    },
    onSearch() {
      this.page.pageNo = 1;
      this.fetchPatients();
    },
    async fetchPatients() {
      this.loading = true;
      try {
        const { data } = await patientApi.page({
          pageNo: this.page.pageNo,
          pageSize: this.page.pageSize,
          keyword: this.query.keyword
        });
        this.patients = data.data.records || [];
        this.page.total = data.data.total || 0;
      } finally {
        this.loading = false;
      }
    },
    async openDetail(row) {
      this.detail.visible = true;
      this.detail.loading = true;
      this.detail.activeTab = 'appointments';
      this.detail.userId = row.userId;
      this.detail.data = null;
      try {
        const { data } = await patientApi.detail(row.userId);
        this.detail.data = data.data;
      } catch (e) {
        this.$message.error('获取患者详情失败');
        this.detail.visible = false;
      } finally {
        this.detail.loading = false;
      }
    },
    async openRecordDetail(row) {
      this.recordDetail.data = null;
      this.recordDetail.visible = true;
      try {
        const { data } = await recordApi.getByAppointment(row.appointmentId);
        this.recordDetail.data = data.data;
      } catch (_) {
        this.$message.error('获取病历失败');
        this.recordDetail.visible = false;
      }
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
      return 'info';
    }
  }
};
</script>

<style scoped>
.patient-manage {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

/* 筛选卡片 */
.filter-card {
  border-radius: 12px;
  border: none;
  margin-bottom: 20px;
}

.filter-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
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

.search-box {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-box .el-input {
  width: 320px;
}

/* 患者列表 */
.patient-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.patient-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  border: 1px solid #ebeef5;
}

.patient-card:hover {
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.12);
  transform: translateY(-2px);
}

.card-left {
  display: flex;
  align-items: center;
  gap: 16px;
  flex: 1;
}

.patient-avatar {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  flex-shrink: 0;
}

.patient-info {
  flex: 1;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
  color: #606266;
  font-size: 14px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.info-row i {
  color: #409eff;
  font-size: 16px;
}

.patient-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-right: 12px;
}

.patient-gender {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.patient-gender.male {
  background: #ecf5ff;
  color: #409eff;
}

.patient-gender.female {
  background: #fef0f0;
  color: #f56c6c;
}

.card-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.queue-number {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-width: 70px;
  padding: 8px 12px;
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
  border-radius: 8px;
  color: #fff;
}

.number-label {
  font-size: 11px;
  opacity: 0.9;
}

.number-value {
  font-size: 18px;
  font-weight: bold;
  margin-top: 2px;
}

/* 分页卡片 */
.pagination-card {
  border-radius: 12px;
  border: none;
  padding: 16px;
}

.pagination-card :deep(.el-pagination) {
  text-align: center;
}

/* 详情抽屉 */
.detail-content {
  padding: 0;
}

.detail-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.detail-header {
  padding: 20px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  border-radius: 12px 12px 0 0;
}

.patient-basic {
  display: flex;
  align-items: center;
  gap: 16px;
}

.patient-avatar-large {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.patient-detail-info h3 {
  margin: 0 0 4px 0;
  font-size: 20px;
  color: #303133;
}

.patient-detail-info p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.detail-tabs {
  margin-top: 20px;
}

/* 时间轴样式 */
.timeline-container {
  padding: 20px 0;
}

.timeline-item {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  position: relative;
}

.timeline-marker {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: #409eff;
  flex-shrink: 0;
  margin-top: 8px;
  position: relative;
}

.timeline-marker.green {
  background: #67c23a;
}

.timeline-marker::after {
  content: '';
  position: absolute;
  top: 12px;
  left: 50%;
  transform: translateX(-50%);
  width: 2px;
  height: calc(100% + 12px);
  background: #e0e0e0;
}

.timeline-item:last-child .timeline-marker::after {
  display: none;
}

.timeline-content {
  flex: 1;
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
}

.timeline-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.timeline-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.timeline-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.timeline-row {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.timeline-row i {
  color: #409eff;
  font-size: 16px;
}

/* 病历详情 */
.record-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-card {
  border-radius: 12px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.section-header i {
  color: #409eff;
}

.mb-3 {
  margin-bottom: 16px;
}

/* 空数据 */
.empty-data {
  text-align: center;
  padding: 60px 20px;
  color: #909399;
}

.empty-data i {
  font-size: 64px;
  display: block;
  margin-bottom: 16px;
}

.empty-data p {
  margin: 0;
  font-size: 14px;
}

.empty-tip {
  text-align: center;
  padding: 30px;
  color: #909399;
}

.empty-tip i {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.empty-tip p {
  margin: 0;
  font-size: 14px;
}
</style>
