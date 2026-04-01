<template>
  <div class="page student-records">
    <!-- 顶部头部区域 -->
    <div class="records-header">
      <div class="header-content">
        <h1 class="page-title">
          <svg class="title-icon" viewBox="0 0 1024 1024" width="28" height="28">
            <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
            <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#409eff"/>
          </svg>
          我的病历
        </h1>
        <p class="page-desc">查看您的就诊记录和处方信息</p>
      </div>
      <div class="filter-actions">
        <el-button type="primary" class="refresh-btn" @click="refresh" :loading="loadingRecord">
          <i class="el-icon-refresh"></i> 刷新
        </el-button>
      </div>
    </div>

    <div class="records-container">
      <!-- 左侧病历列表 -->
      <div class="records-list" v-loading="loadingRecord">
        <div v-if="records.length" class="record-cards">
          <div
            v-for="row in records"
            :key="row.appointmentId"
            class="record-card"
            :class="{ active: selectedRecord && selectedRecord.appointmentId === row.appointmentId }"
            @click="openRecord(row)"
          >
            <div class="card-top">
              <div class="dept-badge">
                <i class="el-icon-office-building"></i>
                <span>{{ getDeptName(row.deptId) }}</span>
              </div>
              <div class="record-date">
                <i class="el-icon-date"></i>
                <span>{{ formatDate(row.updatedAt) }}</span>
              </div>
            </div>
            <div class="card-middle">
              <div class="doctor-info">
                <i class="el-icon-user"></i>
                <span>{{ getDoctorName(row.doctorId) }}</span>
              </div>
              <div class="diagnosis-text">
                <i class="el-icon-document"></i>
                <span>{{ row.diagnosis || '暂无诊断信息' }}</span>
              </div>
            </div>
            <div class="card-bottom">
              <div class="appointment-id">
                <i class="el-icon-s-order"></i>
                <span>预约 ID: {{ row.appointmentId }}</span>
              </div>
              <el-button type="text" class="view-btn">
                查看详情 <i class="el-icon-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </div>
        <div v-else class="empty-state">
          <svg viewBox="0 0 1024 1024" width="120" height="120">
            <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f5f7fa"/>
            <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#c0c4cc"/>
          </svg>
          <p class="empty-text">暂无病历记录</p>
        </div>

        <!-- 分页 -->
        <div v-if="page.total > 0" class="pagination">
          <el-pagination
            background
            layout="prev, pager, next"
            :page-size="page.pageSize"
            :current-page.sync="page.pageNo"
            :total="page.total"
            @current-change="refresh"
          />
        </div>
      </div>

      <!-- 右侧病历详情 -->
      <div class="records-detail" v-loading="!selectedRecord">
        <div v-if="selectedRecord" class="detail-container">
          <div class="detail-header">
            <h2 class="detail-title">
              <i class="el-icon-document-copy"></i>
              病历详情
            </h2>
            <el-button type="info" plain size="small" @click="selectedRecord = null">
              <i class="el-icon-close"></i> 关闭
            </el-button>
          </div>

          <div class="detail-content">
            <!-- 基本信息卡片 -->
            <div class="info-card">
              <div class="info-card-title">
                <i class="el-icon-info-circle"></i>
                基本信息
              </div>
              <div class="info-grid">
                <div class="info-item">
                  <div class="info-label">就诊科室</div>
                  <div class="info-value">{{ getDeptName(selectedRecord.deptId) }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">就诊医生</div>
                  <div class="info-value">{{ getDoctorName(selectedRecord.doctorId) }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">预约 ID</div>
                  <div class="info-value">REG{{ String(selectedRecord.appointmentId).padStart(4, '0') }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">更新时间</div>
                  <div class="info-value">{{ formatDateTime(selectedRecord.updatedAt) }}</div>
                </div>
              </div>
            </div>

            <!-- 诊断信息卡片 -->
            <div class="info-card">
              <div class="info-card-title">
                <i class="el-icon-notebook-2"></i>
                诊断信息
              </div>
              <div class="diagnosis-content">
                <div class="diagnosis-section">
                  <div class="section-title">
                    <i class="el-icon-document"></i>
                    诊断结果
                  </div>
                  <div class="section-text">{{ selectedRecord.diagnosis || '暂无' }}</div>
                </div>
                <div class="diagnosis-section">
                  <div class="section-title">
                    <i class="el-icon-chat-line-square"></i>
                    医生建议
                  </div>
                  <div class="section-text">{{ selectedRecord.advice || '暂无' }}</div>
                </div>
                <div v-if="selectedRecord.attachments" class="diagnosis-section">
                  <div class="section-title">
                    <i class="el-icon-paperclip"></i>
                    附件
                  </div>
                  <div class="section-text">{{ selectedRecord.attachments }}</div>
                </div>
              </div>
            </div>

            <!-- 处方明细卡片 -->
            <div v-if="selectedRecord.prescriptionItems && selectedRecord.prescriptionItems.length" class="info-card">
              <div class="info-card-title">
                <i class="el-icon-s-order"></i>
                处方明细
              </div>
              <el-table
                :data="selectedRecord.prescriptionItems"
                class="prescription-table"
                :header-cell-style="{ background: 'linear-gradient(135deg, #f3f7ff 0%, #eaf2ff 100%)', color: '#0b3a82', fontWeight: '700' }"
              >
                <el-table-column prop="drugNameSnapshot" label="药品名称" min-width="200" />
                <el-table-column prop="quantity" label="数量" width="80" align="center" />
                <el-table-column prop="usageText" label="用法用量" min-width="220" />
                <el-table-column prop="remark" label="备注" min-width="140" />
              </el-table>
            </div>
          </div>
        </div>
        <div v-else class="detail-empty">
          <svg viewBox="0 0 1024 1024" width="140" height="140">
            <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f5f7fa"/>
            <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#c0c4cc"/>
          </svg>
          <p class="empty-title">请选择一条病历</p>
          <p class="empty-sub">点击左侧卡片查看详细信息</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import deptApi from '@/api/dept';
import doctorApi from '@/api/doctor';
import appointmentApi from '@/api/appointment';
import recordApi from '@/api/record';

export default {
  name: 'StudentRecords',
  data() {
    return {
      depts: [],
      allDoctors: [],
      records: [],
      loadingRecord: false,
      page: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      selectedRecord: null
    };
  },
  created() {
    this.loadBaseData();
    this.refresh();
  },
  methods: {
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
      return doc ? doc.name : `医生 ID:${id}`;
    },
    formatDate(dateStr) {
      if (!dateStr) return '';
      const date = new Date(dateStr);
      const now = new Date();
      const today = new Date(now.getFullYear(), now.getMonth(), now.getDate());
      const recordDate = new Date(date.getFullYear(), date.getMonth(), date.getDate());
      
      if (recordDate.getTime() === today.getTime()) {
        return '今天';
      }
      
      const mm = String(date.getMonth() + 1).padStart(2, '0');
      const dd = String(date.getDate()).padStart(2, '0');
      return `${date.getFullYear()}-${mm}-${dd}`;
    },
    formatDateTime(dateStr) {
      if (!dateStr) return '-';
      const date = new Date(dateStr);
      const mm = String(date.getMonth() + 1).padStart(2, '0');
      const dd = String(date.getDate()).padStart(2, '0');
      const hours = String(date.getHours()).padStart(2, '0');
      const minutes = String(date.getMinutes()).padStart(2, '0');
      return `${date.getFullYear()}-${mm}-${dd} ${hours}:${minutes}`;
    },
    async refresh() {
      this.loadingRecord = true;
      try {
        const { data } = await appointmentApi.pageMy({ pageNo: this.page.pageNo, pageSize: this.page.pageSize });
        const rows = data.data.records || [];
        this.page.total = data.data.total || 0;

        const eligible = rows.filter((a) => ['SIGNED_IN', 'COMPLETED'].includes(a.status));
        const fetches = eligible.map((a) =>
          recordApi
            .getByAppointment(a.id)
            .then((res) => ({ appointmentId: a.id, doctorId: a.doctorId, deptId: a.deptId, ...res.data.data }))
            .catch(() => null)
        );
        const results = await Promise.all(fetches);
        this.records = results.filter(Boolean);
      } finally {
        this.loadingRecord = false;
      }
    },
    openRecord(row) {
      this.selectedRecord = {
        ...row,
        prescriptionItems: row.prescriptionItems || []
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

.student-records {
  padding: 24px;
}

/* 顶部头部区域 */
.records-header {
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

.refresh-btn {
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

.refresh-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.15);
}

.refresh-btn i {
  margin-right: 6px;
}

/* 主容器 */
.records-container {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 20px;
}

@media (max-width: 1200px) {
  .records-container {
    grid-template-columns: 1fr;
  }
}

/* 左侧病历列表 */
.records-list {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  min-height: 600px;
}

.record-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.record-card {
  border: 1px solid #e8eef5;
  border-radius: 14px;
  padding: 18px;
  background: linear-gradient(135deg, #fafcff 0%, #f5f9ff 100%);
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.record-card::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 4px;
  background: linear-gradient(180deg, #409eff, #0b3a82);
  opacity: 0;
  transition: all 0.3s ease;
}

.record-card:hover::before {
  opacity: 1;
}

.record-card:hover {
  border-color: #409eff;
  box-shadow: 0 8px 24px rgba(64, 158, 255, 0.12);
  transform: translateY(-2px);
}

.record-card.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #eef4ff 0%, #e3f0ff 100%);
  box-shadow: 0 10px 28px rgba(64, 158, 255, 0.18);
}

.record-card.active::before {
  opacity: 1;
}

.card-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.dept-badge {
  display: flex;
  align-items: center;
  gap: 8px;
  background: linear-gradient(135deg, #409eff, #0b3a82);
  color: #ffffff;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.dept-badge i {
  font-size: 16px;
}

.record-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
  background: #f1f5f9;
  padding: 4px 10px;
  border-radius: 8px;
}

.record-date i {
  color: #409eff;
}

.card-middle {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 14px;
}

.doctor-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #0b3a82;
  font-weight: 500;
}

.doctor-info i {
  color: #409eff;
  font-size: 16px;
}

.diagnosis-text {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 14px;
  color: #334155;
  line-height: 1.5;
}

.diagnosis-text i {
  color: #409eff;
  font-size: 16px;
  flex-shrink: 0;
  margin-top: 2px;
}

.card-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px dashed #e2e8f0;
}

.appointment-id {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #64748b;
}

.appointment-id i {
  color: #409eff;
}

.view-btn {
  color: #409eff;
  font-weight: 600;
  font-size: 14px;
  padding: 0;
}

.view-btn:hover {
  color: #0b3a82;
}

.view-btn i {
  margin-left: 4px;
  transition: transform 0.3s ease;
}

.view-btn:hover i {
  transform: translateX(4px);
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
}

/* 分页 */
.pagination {
  margin-top: 20px;
  text-align: right;
}

/* 右侧病历详情 */
.records-detail {
  background: #ffffff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  min-height: 600px;
}

.detail-container {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  margin-bottom: 20px;
  border-bottom: 2px solid #f1f5f9;
}

.detail-title {
  font-size: 20px;
  font-weight: 700;
  color: #0b3a82;
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
}

.detail-title i {
  color: #409eff;
  font-size: 24px;
}

.detail-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  background: #f8fafc;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e2e8f0;
}

.info-card-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 700;
  color: #0b3a82;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #e2e8f0;
}

.info-card-title i {
  color: #409eff;
  font-size: 18px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.info-label {
  font-size: 13px;
  color: #64748b;
  font-weight: 500;
}

.info-value {
  font-size: 15px;
  color: #0b3a82;
  font-weight: 600;
}

.diagnosis-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.diagnosis-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #0b3a82;
}

.section-title i {
  color: #409eff;
  font-size: 16px;
}

.section-text {
  font-size: 14px;
  color: #334155;
  line-height: 1.6;
  background: #ffffff;
  padding: 12px;
  border-radius: 8px;
  border: 1px solid #e2e8f0;
}

.prescription-table {
  margin-top: 12px;
}

.prescription-table :deep(th) {
  background: linear-gradient(135deg, #f3f7ff 0%, #eaf2ff 100%);
  color: #0b3a82;
  font-weight: 700;
}

.prescription-table :deep(tr:hover) {
  background-color: rgba(64, 158, 255, 0.06);
}

/* 详情空状态 */
.detail-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  min-height: 500px;
  text-align: center;
}

.detail-empty svg {
  opacity: 0.5;
  margin-bottom: 24px;
}

.empty-title {
  font-size: 18px;
  font-weight: 700;
  color: #0b3a82;
  margin-bottom: 8px;
}

.empty-sub {
  font-size: 14px;
  color: #64748b;
}

/* 响应式 */
@media (max-width: 1200px) {
  .records-header {
    flex-direction: column;
    gap: 16px;
    text-align: center;
  }
  
  .page-title {
    justify-content: center;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
  }
}
</style>
  font-weight: 600;
  transition: all 0.3s ease;
}

.el-button:hover {
  transform: translateY(-2px);
}
</style>
