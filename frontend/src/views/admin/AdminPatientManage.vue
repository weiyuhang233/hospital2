<template>
  <div class="page">
    <el-card shadow="never" class="panel">
      <div class="header">
        <div class="title">患者管理</div>
        <div class="actions">
          <el-input
            v-model="query.keyword"
            placeholder="搜索姓名/学号/手机号/账号"
            clearable
            style="width: 280px"
            @keyup.enter.native="onSearch"
            @clear="onSearch"
          />
          <el-button type="primary" class="primary-btn" @click="onSearch">查询</el-button>
        </div>
      </div>

      <el-table :data="patients" v-loading="loading" style="width: 100%" height="520">
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column prop="studentNo" label="学号" min-width="140" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="username" label="账号" min-width="140" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button size="mini" @click="openDetail(row)">详情</el-button>
            <el-button size="mini" type="danger" plain @click="removePatient(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          background
          layout="prev, pager, next"
          :page-size="page.pageSize"
          :current-page.sync="page.pageNo"
          :total="page.total"
          @current-change="fetchPatients"
        />
      </div>
    </el-card>

    <el-drawer title="患者详情" :visible.sync="detail.visible" size="70%">
      <div v-loading="detail.loading" style="padding: 0 12px 12px 12px">
        <el-descriptions :column="3" border size="small" style="margin-bottom: 12px">
          <el-descriptions-item label="用户ID">{{ detail.data?.user?.userId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="姓名">{{ detail.data?.user?.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="账号">{{ detail.data?.user?.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="学号">{{ detail.data?.user?.studentNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ detail.data?.user?.phone || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-tabs v-model="detail.activeTab">
          <el-tab-pane label="历史预约" name="appointments">
            <el-table :data="detail.data?.appointments || []" size="mini" border stripe style="width: 100%">
              <el-table-column prop="id" label="预约ID" width="90" />
              <el-table-column prop="status" label="状态" width="110" />
              <el-table-column label="就诊时间" min-width="220">
                <template #default="{ row }">
                  <span>{{ formatApptTime(row) }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" min-width="160" />
              <el-table-column prop="signTime" label="签到时间" min-width="160" />
              <el-table-column prop="finishTime" label="完成时间" min-width="160" />
            </el-table>
          </el-tab-pane>

          <el-tab-pane label="历史病历" name="records">
            <el-table :data="detail.data?.records || []" size="mini" border stripe style="width: 100%">
              <el-table-column prop="id" label="病历ID" width="90" />
              <el-table-column prop="appointmentId" label="预约ID" width="90" />
              <el-table-column prop="createdAt" label="创建时间" min-width="160" />
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="{ row }">
                  <el-button size="mini" @click="openRecordDetail(row)">查看</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>

      </div>
    </el-drawer>

    <el-dialog title="病历详情" :visible.sync="recordDetail.visible" width="760px" :append-to-body="true">
      <div v-if="recordDetail.data">
        <el-form label-width="80px">
          <el-form-item label="诊断">
            <el-input type="textarea" :rows="3" :value="recordDetail.data.diagnosis" disabled />
          </el-form-item>
          <el-form-item label="建议">
            <el-input type="textarea" :rows="3" :value="recordDetail.data.advice" disabled />
          </el-form-item>
          <el-form-item label="附件">
            <el-input :value="recordDetail.data.attachments" disabled />
          </el-form-item>
        </el-form>

        <el-divider>处方明细</el-divider>
        <el-table :data="recordDetail.data.prescriptionItems || []" size="mini" border stripe style="width: 100%">
          <el-table-column prop="drugNameSnapshot" label="药品" min-width="220" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="usageText" label="用法" min-width="200" />
          <el-table-column prop="remark" label="备注" min-width="160" />
        </el-table>
      </div>
      <div v-else class="empty">暂无数据</div>
      <span slot="footer">
        <el-button @click="recordDetail.visible = false">关闭</el-button>
        <el-button type="primary" plain @click="exportRecordWord" :disabled="!recordDetail.data?.appointmentId">导出Word</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import adminPatientApi from '@/api/adminPatient';
import recordApi from '@/api/record';
import request from '@/api/request';

export default {
  name: 'AdminPatientManage',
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
        return row?.scheduleId ? `排班ID:${row.scheduleId}` : '-';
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
        const { data } = await adminPatientApi.page({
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
        const { data } = await adminPatientApi.detail(row.userId);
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
    async removePatient(row) {
      try {
        await this.$confirm(`确认删除患者“${row.realName || row.username || row.userId}”？`, '提示', { type: 'warning' });
        await adminPatientApi.delete(row.userId);
        this.$message.success('删除成功');
        if (this.page.pageNo > 1 && this.patients.length === 1) {
          this.page.pageNo -= 1;
        }
        this.fetchPatients();
      } catch (err) {
        if (err === 'cancel' || err === 'close') return;
        const msg = err.response?.data?.message || err.message || '删除失败';
        this.$message.error(msg);
      }
    },
    async exportRecordWord() {
      const appointmentId = this.recordDetail.data?.appointmentId;
      if (!appointmentId) {
        this.$message.warning('没有可导出的预约');
        return;
      }
      try {
        const response = await request({
          url: `/api/records/appointment/${appointmentId}/export-word`,
          method: 'GET',
          responseType: 'blob',
        });

        const blob = new Blob([response.data], { type: response.headers['content-type'] });
        const link = document.createElement('a');
        link.href = window.URL.createObjectURL(blob);

        let filename = `病历_${appointmentId}.docx`;
        const disposition = response.headers['content-disposition'];
        if (disposition) {
          const filenameMatch = disposition.match(/filename="(.+)"/);
          if (filenameMatch && filenameMatch.length > 1) {
            filename = decodeURIComponent(filenameMatch[1]);
          }
        }

        link.setAttribute('download', filename);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(link.href);
      } catch (_) {
        this.$message.error('导出失败，请重试');
      }
    }
  }
};
</script>

<style scoped>
.page {
  padding: 24px;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}
.title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
}
.actions {
  display: flex;
  gap: 16px;
  align-items: center;
}
.pagination {
  margin-top: 20px;
  text-align: right;
}
.primary-btn {
  background: #0b3a82;
  border-color: #0b3a82;
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}
.primary-btn:hover,
.primary-btn:focus {
  background: #0a3476;
  border-color: #0a3476;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.3);
  transform: translateY(-2px);
}
.empty {
  padding: 24px;
  color: #909399;
  text-align: center;
}
.el-table {
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}
.el-table th {
  background: linear-gradient(135deg, #f5f7fb 0%, #eef0f3 100%);
  color: #1f2d3d;
  font-weight: 700;
  border-bottom: 2px solid #eef0f3;
}
.el-table tr {
  transition: all 0.3s ease;
}
.el-table tr:hover {
  background-color: rgba(11, 58, 130, 0.05);
}
.el-button {
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
}
.el-button:hover {
  transform: translateY(-2px);
}
.el-drawer {
  border-radius: 16px;
}
.el-drawer__header {
  background: linear-gradient(135deg, #0b3a82 0%, #1a57b8 100%);
  color: #fff;
  border-radius: 16px 16px 0 0;
  padding: 20px 24px;
}
.el-drawer__title {
  font-weight: 700;
  color: #fff;
}
.el-drawer__body {
  padding: 24px;
}
.el-dialog {
  border-radius: 16px;
}
.el-dialog__header {
  background: linear-gradient(135deg, #0b3a82 0%, #1a57b8 100%);
  color: #fff;
  border-radius: 16px 16px 0 0;
  padding: 20px 24px;
}
.el-dialog__title {
  font-weight: 700;
  color: #fff;
}
.el-dialog__body {
  padding: 24px;
}
</style>
