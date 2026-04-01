<template>
  <div class="page my-appointments">
    <!-- 顶部筛选区域 -->
    <div class="appointments-header">
      <div class="header-content">
        <h1 class="page-title">
          <svg class="title-icon" viewBox="0 0 1024 1024" width="28" height="28">
            <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
            <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#409eff"/>
          </svg>
          我的预约
        </h1>
        <p class="page-desc">查看和管理您的所有预约记录</p>
      </div>
      <div class="filter-actions">
        <el-button type="primary" class="reserve-btn" @click="$router.push('/student/dashboard')">
          <i class="el-icon-plus"></i> 新增预约
        </el-button>
      </div>
    </div>

    <!-- 状态筛选标签 -->
    <div class="status-tabs">
      <el-tabs v-model="currentStatus" @tab-click="handleStatusChange">
        <el-tab-pane label="全部" name="ALL" />
        <el-tab-pane label="待就诊" name="PENDING" />
        <el-tab-pane label="已签到" name="SIGNED_IN" />
        <el-tab-pane label="已完成" name="COMPLETED" />
        <el-tab-pane label="已取消" name="CANCELLED" />
      </el-tabs>
    </div>

    <!-- 预约卡片列表 -->
    <div class="appointments-list" v-loading="loadingMy">
      <div v-for="item in myAppointments" :key="item.id" class="appointment-card" :class="'status-' + item.status.toLowerCase()">
        <div class="card-header">
          <div class="card-left">
            <div class="appointment-id">REG{{ String(item.id).padStart(4, '0') }}</div>
            <el-tag :type="getStatusType(item.status)" size="small" effect="light">{{ getStatusText(item.status) }}</el-tag>
          </div>
          <div class="card-date" v-if="item.signTime">
            <i class="el-icon-time"></i>
            <span>签到：{{ formatDateTime(item.signTime) }}</span>
          </div>
        </div>

        <div class="card-body">
          <div class="info-grid">
            <div class="info-item">
              <div class="info-label">
                <i class="el-icon-office-building"></i>
                <span>科室</span>
              </div>
              <div class="info-value">{{ getDeptName(item.deptId) }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">
                <i class="el-icon-user"></i>
                <span>医生</span>
              </div>
              <div class="info-value">{{ getDoctorName(item.doctorId) }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">
                <i class="el-icon-date"></i>
                <span>就诊时间</span>
              </div>
              <div class="info-value">{{ formatAppointmentTime(item) }}</div>
            </div>
            <div class="info-item">
              <div class="info-label">
                <i class="el-icon-s-order"></i>
                <span>排队号</span>
              </div>
              <div class="info-value">
                <span v-if="item.queueNum" class="queue-num">{{ String(item.queueNum).padStart(3, '0') }}</span>
                <span v-else class="placeholder">待分配</span>
              </div>
            </div>
          </div>

          <div class="card-footer">
            <div class="create-time">
              <i class="el-icon-time"></i>
              <span>预约时间：{{ formatDate(item.createdAt) }}</span>
            </div>
            <div class="action-buttons">
              <el-button v-if="item.status === 'PENDING'" size="small" type="primary" plain @click="sign(item)">签到</el-button>
              <el-button v-if="item.status === 'PENDING'" size="small" type="danger" plain @click="cancel(item)">取消</el-button>
              <el-button v-if="item.status === 'COMPLETED'" size="small" type="success" plain @click="openCostDialog(item)">查看费用</el-button>
              <el-button size="small" type="primary" plain @click="viewDetail(item)">详情</el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loadingMy && myAppointments.length === 0" class="empty-state">
        <svg viewBox="0 0 1024 1024" width="120" height="120">
          <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f5f7fa"/>
          <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#c0c4cc"/>
        </svg>
        <p class="empty-text">暂无预约记录</p>
        <el-button type="primary" class="primary-btn" @click="$router.push('/student/dashboard')">去预约</el-button>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="myPage.total > 0" class="pagination">
      <el-pagination
        background
        layout="prev, pager, next"
        :page-size="myPage.pageSize"
        :current-page.sync="myPage.pageNo"
        :total="myPage.total"
        @current-change="fetchMyAppointments"
      />
    </div>

    <el-dialog title="费用详情" :visible.sync="costDialog.visible" width="760px">
      <div v-if="costDialog.detail">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="挂号费">¥ {{ costDialog.detail.registrationFee | currency }}</el-descriptions-item>
          <el-descriptions-item label="药品费">¥ {{ costDialog.detail.drugFee | currency }}</el-descriptions-item>
          <el-descriptions-item label="总计"><strong>¥ {{ costDialog.detail.totalFee | currency }}</strong></el-descriptions-item>
        </el-descriptions>

        <el-divider>药品费用明细</el-divider>
        <el-table
          :data="costDialog.detail.prescriptionItems"
          size="mini"
          border
          stripe
          class="data-table"
          style="width: 100%"
        >
          <el-table-column prop="drugNameSnapshot" label="药品名称" min-width="200" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="unitPrice" label="单价" width="100">
            <template #default="{ row }">¥ {{ row.unitPrice | currency }}</template>
          </el-table-column>
          <el-table-column prop="itemTotal" label="小计" width="100">
            <template #default="{ row }">¥ {{ row.itemTotal | currency }}</template>
          </el-table-column>
        </el-table>
      </div>
      <div v-else class="el-loading-mask" style="position: relative;"><div class="el-loading-spinner"><svg viewBox="25 25 50 50" class="circular"><circle cx="50" cy="50" r="20" fill="none" class="path"></circle></svg></div></div>
      <span slot="footer">
        <el-button @click="costDialog.visible = false">关闭</el-button>
      </span>
    </el-dialog>

    <!-- 预约详情对话框 -->
    <el-dialog title="预约详情" :visible.sync="detailDialog.visible" width="760px">
      <div v-if="detailDialog.data" class="detail-content">
        <!-- 基本信息 -->
        <div class="detail-section">
          <h3 class="detail-title">
            <i class="el-icon-info-circle"></i>
            基本信息
          </h3>
          <div class="detail-grid">
            <div class="detail-item">
              <div class="detail-label">预约编号</div>
              <div class="detail-value">REG{{ String(detailDialog.data.id).padStart(4, '0') }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">就诊科室</div>
              <div class="detail-value">{{ detailDialog.data.deptName }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">就诊医生</div>
              <div class="detail-value">{{ detailDialog.data.doctorName }}</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">预约状态</div>
              <div class="detail-value">
                <el-tag :type="getStatusType(detailDialog.data.status)" size="small" effect="light">
                  {{ getStatusText(detailDialog.data.status) }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>

        <!-- 排班信息 -->
        <div class="detail-section">
          <h3 class="detail-title">
            <i class="el-icon-date"></i>
            排班信息
          </h3>
          <div class="detail-info-block">
            <div class="info-row">
              <span class="info-label">就诊时间：</span>
              <span class="info-value">{{ detailDialog.data.scheduleInfo }}</span>
            </div>
            <div v-if="detailDialog.data.queueNum" class="info-row">
              <span class="info-label">排队号：</span>
              <span class="info-value queue-num">{{ String(detailDialog.data.queueNum).padStart(3, '0') }}</span>
            </div>
            <div v-if="detailDialog.data.remark" class="info-row">
              <span class="info-label">备注：</span>
              <span class="info-value">{{ detailDialog.data.remark }}</span>
            </div>
          </div>
        </div>

        <!-- 时间信息 -->
        <div class="detail-section">
          <h3 class="detail-title">
            <i class="el-icon-time"></i>
            时间信息
          </h3>
          <div class="detail-info-block">
            <div class="info-row">
              <span class="info-label">预约时间：</span>
              <span class="info-value">{{ formatDateTime(detailDialog.data.createdAt) }}</span>
            </div>
            <div v-if="detailDialog.data.signTime" class="info-row">
              <span class="info-label">签到时间：</span>
              <span class="info-value">{{ formatDateTime(detailDialog.data.signTime) }}</span>
            </div>
            <div v-if="detailDialog.data.finishTime" class="info-row">
              <span class="info-label">完成时间：</span>
              <span class="info-value">{{ formatDateTime(detailDialog.data.finishTime) }}</span>
            </div>
            <div v-if="detailDialog.data.cancelTime" class="info-row">
              <span class="info-label">取消时间：</span>
              <span class="info-value">{{ formatDateTime(detailDialog.data.cancelTime) }}</span>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="el-loading-mask" style="position: relative;"><div class="el-loading-spinner"><svg viewBox="25 25 50 50" class="circular"><circle cx="50" cy="50" r="20" fill="none" class="path"></circle></svg></div></div>
      <span slot="footer">
        <el-button @click="detailDialog.visible = false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import deptApi from '@/api/dept';
import doctorApi from '@/api/doctor';
import appointmentApi from '@/api/appointment';
import scheduleApi from '@/api/schedule';
import costApi from '@/api/cost';

export default {
  name: 'MyAppointments',
  filters: {
    currency(value) {
      if (typeof value !== 'number') {
        return value;
      }
      return value.toFixed(2);
    }
  },
  data() {
    return {
      depts: [],
      allDoctors: [],
      scheduleMap: {},
      myAppointments: [],
      myPage: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      loadingMy: false,
      currentStatus: 'ALL',
      costDialog: {
        visible: false,
        detail: null
      },
      detailDialog: {
        visible: false,
        data: null
      }
    };
  },
  created() {
    this.loadBaseData();
    this.fetchMyAppointments();
  },
  methods: {
    handleStatusChange() {
      this.myPage.pageNo = 1;
      this.fetchMyAppointments();
    },
    getStatusType(status) {
      const map = {
        PENDING: 'warning',
        SIGNED_IN: 'success',
        COMPLETED: 'success',
        CANCELLED: 'info',
        EXPIRED: 'danger'
      };
      return map[status] || 'info';
    },
    getStatusText(status) {
      const map = {
        PENDING: '待就诊',
        SIGNED_IN: '已签到',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      return map[status] || status || '';
    },
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      const mm = String(date.getMonth() + 1).padStart(2, '0');
      const dd = String(date.getDate()).padStart(2, '0');
      return `${date.getFullYear()}-${mm}-${dd}`;
    },
    formatDateTime(dateTimeStr) {
      if (!dateTimeStr) return '';
      const date = new Date(dateTimeStr);
      const now = new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const appointmentDate = new Date(date.getFullYear(), date.getMonth(), date.getDate());
      
      let datePart;
      if (appointmentDate.getTime() === today.getTime()) {
        datePart = '今天';
      } else {
        const mm = String(date.getMonth() + 1).padStart(2, '0');
        const dd = String(date.getDate()).padStart(2, '0');
        datePart = `${mm}-${dd}`;
      }
      
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${datePart} ${hours}:${minutes}`;
    },
    async loadBaseData() {
      const deptRes = await deptApi.page({ pageNo: 1, pageSize: 100, enabled: true });
      this.depts = deptRes.data.data.records || [];
      const docRes = await doctorApi.page({ pageNo: 1, pageSize: 1000, enabled: true });
      this.allDoctors = docRes.data.data.records || [];
    },
    getDeptName(id) {
      const dept = this.depts.find(d => d.id === id);
      return dept ? dept.name : `科室ID:${id}`;
    },
    getDoctorName(id) {
      const doc = this.allDoctors.find(d => d.id === id);
      return doc ? doc.name : `医生ID:${id}`;
    },
    async ensureScheduleMap(ids) {
      const uniq = Array.from(new Set((ids || []).filter(Boolean)));
      if (uniq.length === 0) return;
      const missing = uniq.filter((id) => !this.scheduleMap[id]);
      if (missing.length === 0) return;

      try {
        const { data } = await scheduleApi.page({ pageNo: 1, pageSize: 200 });
        const records = data.data.records || [];
        records.forEach((s) => {
          if (s && s.id) this.scheduleMap[s.id] = s;
        });
      } catch (e) {
        // ignore
      }
    },
    formatAppointmentTime(row) {
      const sch = row && row.scheduleId ? this.scheduleMap[row.scheduleId] : null;
      if (!sch) return row && row.scheduleId ? `排班ID:${row.scheduleId}` : '-';

      const date = sch.scheduleDate || '-';
      const period = this.periodText(sch.period);
      const start = sch.startTime ? String(sch.startTime).slice(0, 5) : '';
      const end = sch.endTime ? String(sch.endTime).slice(0, 5) : '';
      const timeRange = start && end ? `${start}-${end}` : '';
      return `${date} ${period}${timeRange ? `（${timeRange}）` : ''}`;
    },
    periodText(period) {
      const map = {
        MORNING: '上午',
        AFTERNOON: '下午',
        EVENING: '晚上'
      };
      return map[period] || period || '-';
    },
    async fetchMyAppointments() {
      this.loadingMy = true;
      try {
        const { data } = await appointmentApi.pageMy({ pageNo: this.myPage.pageNo, pageSize: this.myPage.pageSize });
        let allAppointments = data.data.records || [];
        this.myPage.total = data.data.total || 0;

        // 根据状态筛选
        if (this.currentStatus !== 'ALL') {
          allAppointments = allAppointments.filter(item => item.status === this.currentStatus);
        }

        this.myAppointments = allAppointments;

        const scheduleIds = (this.myAppointments || []).map((a) => a.scheduleId).filter(Boolean);
        await this.ensureScheduleMap(scheduleIds);
      } finally {
        this.loadingMy = false;
      }
    },
    async cancel(row) {
      try {
        await appointmentApi.cancel(row.id);
        this.$message.success('已取消');
        this.fetchMyAppointments();
      } catch (err) {
        const msg = err.response?.data?.message || '操作失败';
        this.$message.error(msg);
      }
    },
    async sign(row) {
      try {
        await appointmentApi.sign(row.id);
        this.$message.success('签到成功');
        this.fetchMyAppointments();
      } catch (err) {
        const msg = err.response?.data?.message || '操作失败';
        this.$message.error(msg);
      }
    },
    async openCostDialog(row) {
      this.costDialog.detail = null;
      this.costDialog.visible = true;
      try {
        const { data } = await costApi.getByAppointmentId(row.id);
        this.costDialog.detail = data.data;
      } catch (err) {
        this.$message.error('获取费用失败');
        this.costDialog.visible = false;
      }
    },
    viewDetail(item) {
      this.detailDialog.visible = true;
      this.detailDialog.data = {
        ...item,
        deptName: this.getDeptName(item.deptId),
        doctorName: this.getDoctorName(item.doctorId),
        scheduleInfo: this.formatAppointmentTime(item)
      };
    }
  }
};
</script>

<style scoped>
.page {
  padding: 0;
  background: #f5f9ff;
  min-height: calc(100vh - 120px);
}

.my-appointments {
  padding: 24px;
}

/* 顶部头部区域 */
.appointments-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #409eff 0%, #0b3a82 100%);
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.2);
}

.header-content {
  color: #ffffff;
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  margin: 0 0 8px 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-desc {
  font-size: 16px;
  opacity: 0.95;
  margin: 0;
}

.filter-actions {
  display: flex;
  gap: 12px;
}

.reserve-btn {
  height: 44px;
  padding: 0 24px;
  border-radius: 22px;
  background: #ffffff;
  color: #409eff;
  font-size: 15px;
  font-weight: 600;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.reserve-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.reserve-btn i {
  margin-right: 6px;
}

/* 状态筛选标签 */
.status-tabs {
  margin-bottom: 24px;
  background: #ffffff;
  border-radius: 16px;
  padding: 0 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.status-tabs :deep(.el-tabs__header) {
  margin-bottom: 0;
}

.status-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
  padding: 16px 24px;
  color: #64748b;
  transition: all 0.3s ease;
}

.status-tabs :deep(.el-tabs__item.is-active) {
  color: #409eff;
  font-weight: 600;
}

.status-tabs :deep(.el-tabs__item:hover) {
  color: #409eff;
}

.status-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(135deg, #409eff, #0b3a82);
  height: 3px;
}

/* 预约卡片列表 */
.appointments-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.appointment-card {
  background: #ffffff;
  border: 1px solid #e8eef5;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
}

.appointment-card:hover {
  border-color: #409eff;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.12);
  transform: translateY(-2px);
}

.appointment-card.status-pending {
  border-left: 4px solid #f59e0b;
}

.appointment-card.status-signed_in {
  border-left: 4px solid #10b981;
}

.appointment-card.status-completed {
  border-left: 4px solid #3b82f6;
}

.appointment-card.status-cancelled,
.appointment-card.status-expired {
  border-left: 4px solid #9ca3af;
  opacity: 0.8;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #f0f3f8;
}

.card-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.appointment-id {
  font-size: 16px;
  font-weight: 700;
  color: #0b3a82;
  letter-spacing: 0.5px;
}

.card-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #64748b;
  background: #f8fafc;
  padding: 6px 12px;
  border-radius: 8px;
}

.card-date i {
  color: #409eff;
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.info-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #94a3b8;
}

.info-label i {
  color: #409eff;
  font-size: 16px;
}

.info-value {
  font-size: 15px;
  color: #0b3a82;
  font-weight: 500;
}

.info-value .queue-num {
  background: linear-gradient(135deg, #409eff, #0b3a82);
  color: #ffffff;
  padding: 4px 12px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  display: inline-block;
}

.info-value .placeholder {
  color: #94a3b8;
  font-size: 13px;
  font-style: italic;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16px;
  margin-top: 8px;
  border-top: 1px solid #f0f3f8;
}

.create-time {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #64748b;
}

.create-time i {
  color: #409eff;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-buttons .el-button {
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 8px;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px 20px;
}

.empty-state svg {
  opacity: 0.5;
  margin-bottom: 24px;
}

.empty-text {
  font-size: 16px;
  color: #64748b;
  margin-bottom: 24px;
}

.primary-btn {
  background: linear-gradient(135deg, #409eff, #0b3a82);
  border: none;
  border-radius: 10px;
  font-weight: 600;
  padding: 12px 32px;
  color: #ffffff;
  transition: all 0.3s ease;
}

.primary-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(64, 158, 255, 0.35);
}

/* 分页 */
.pagination {
  text-align: right;
  margin-top: 20px;
}

/* 响应式 */
@media (max-width: 1200px) {
  .info-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .appointments-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .page-title {
    justify-content: center;
  }
}
</style>
  border-radius: 10px;
  border-color: #dfe9ff;
  transition: all 0.3s ease;
  background: #fff;
}

.el-input__inner:focus {
  border-color: #2f6cff;
  box-shadow: 0 0 0 2px rgba(47, 108, 255, 0.12);
}

.el-select .el-input__inner {
  border-radius: 10px;
}

.el-tag {
  border-radius: 8px;
  font-weight: 600;
}

/* 详情对话框样式 */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.detail-section {
  background: #f8fafc;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.detail-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  color: #0b3a82;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #e2e8f0;
}

.detail-title i {
  color: #409eff;
  font-size: 18px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-label {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.detail-value {
  font-size: 15px;
  color: #0b3a82;
  font-weight: 600;
}

.detail-info-block {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  line-height: 1.6;
}

.info-label {
  font-size: 14px;
  color: #64748b;
  font-weight: 500;
  flex-shrink: 0;
  min-width: 100px;
}

.info-value {
  font-size: 14px;
  color: #0b3a82;
  font-weight: 600;
}

.info-value .queue-num {
  background: linear-gradient(135deg, #409eff, #0b3a82);
  color: #ffffff;
  padding: 4px 12px;
  border-radius: 8px;
  font-weight: 600;
  font-size: 14px;
  display: inline-block;
}
</style>
