<template>
  <div class="doctor-dashboard">
    <el-tabs v-model="activeTab" @tab-click="handleTabClick" class="dashboard-tabs">
      <el-tab-pane label="预约列表" name="appointments">
        <el-card class="section-card" shadow="hover">
          <div class="card-header">
            <div class="header-title">
              <i class="el-icon-calendar"></i>
              <span>预约列表</span>
            </div>
            <el-form :inline="true" :model="filters" class="filter-form">
              <el-form-item label="状态">
                <el-select v-model="filters.status" placeholder="全部" clearable @change="fetchAppointments">
                  <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="fetchAppointments">
                  <i class="el-icon-search"></i>
                  查询
                </el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <el-table :data="appointments" v-loading="loading" class="data-table" style="width:100%">
            <el-table-column type="index" label="序号" width="70" align="center" />
            <el-table-column prop="userName" label="患者姓名" width="120" align="center" />
            <el-table-column prop="userId" label="患者 ID" width="100" align="center" />
            <el-table-column prop="status" label="状态" width="110" align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)" size="medium">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="scheduleDate" label="就诊日期" width="120" align="center">
              <template #default="{ row }">
                <div class="date-cell">
                  <i class="el-icon-calendar"></i>
                  <span>{{ row.scheduleDate }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="period" label="时段" width="100" align="center">
              <template #default="{ row }">
                <span class="period-tag">{{ periodLabel(row.period) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="signTime" label="签到时间" width="160" align="center">
              <template #default="{ row }">
                <span v-if="row.signTime">{{ row.signTime }}</span>
                <span v-else class="no-sign">未签到</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right" align="center">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="openRecord(row)">
                  <i class="el-icon-document"></i>
                  病历
                </el-button>
                <el-button v-if="row.status === 'SIGNED_IN'" type="success" size="small" @click="complete(row)">
                  <i class="el-icon-circle-check"></i>
                  完成
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-container">
            <el-pagination
              background
              layout="prev, pager, next, total"
              :page-size="page.pageSize"
              :current-page.sync="page.pageNo"
              :total="page.total"
              @current-change="fetchAppointments"
            />
          </div>
        </el-card>
      </el-tab-pane>
      <el-tab-pane label="我的排班" name="schedule">
        <MySchedule />
      </el-tab-pane>
      <el-tab-pane label="数据统计" name="statistics">
        <StatisticsDashboard />
      </el-tab-pane>
    </el-tabs>

    <el-dialog title="病历" :visible.sync="recordDialog.visible" width="90%" top="5vh">
      <el-form label-width="80px">
        <el-form-item label="诊断">
          <el-input type="textarea" rows="3" v-model="recordForm.diagnosis" />
        </el-form-item>

        <el-divider>处方明细</el-divider>
        <el-table :data="recordForm.prescriptionItems" size="mini" border style="width: 100%; margin-bottom: 10px" class="prescription-table">
          <el-table-column label="药品" min-width="320">
            <template slot-scope="scope">
              <el-select
                v-model="scope.row.drugId"
                filterable
                remote
                reserve-keyword
                placeholder="搜索/选择药品"
                :remote-method="remoteDrugSearch"
                :loading="drugLoading"
                :popper-append-to-body="false"
                style="width: 100%"
                @visible-change="(v) => v && preloadDrugOptions()"
              >
                <el-option
                  v-for="d in drugOptions"
                  :key="d.id"
                  :label="`${d.name}${d.spec ? ' ' + d.spec : ''}${d.unit ? '/' + d.unit : ''}`"
                  :value="d.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="120">
            <template slot-scope="scope">
              <el-input-number v-model="scope.row.quantity" :min="1" style="width: 100%" />
            </template>
          </el-table-column>
          <el-table-column label="用法" min-width="200">
            <template slot-scope="scope">
              <el-input v-model="scope.row.usageText" placeholder="如：每日三次，每次1片" />
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="160">
            <template slot-scope="scope">
              <el-input v-model="scope.row.remark" placeholder="可选" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template slot-scope="scope">
              <el-button type="text" @click="removeDrugRow(scope.$index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-button size="mini" type="primary" plain @click="addDrugRow">添加药品</el-button>

        <el-divider></el-divider>

        <el-form-item label="建议">
          <el-input type="textarea" rows="3" v-model="recordForm.advice" />
        </el-form-item>
        <el-form-item label="附件">
          <el-input v-model="recordForm.attachments" placeholder="可填URL或说明" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="recordDialog.visible = false">取消</el-button>
        <el-button type="danger" plain @click="deleteRecord" :disabled="!recordForm.appointmentId">删除病历</el-button>
        <el-button @click="exportRecordWord" :disabled="!recordForm.appointmentId">导出Word</el-button>
        <el-button type="primary" :loading="recordDialog.loading" @click="saveRecord">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import appointmentApi from '@/api/appointment';
import recordApi from '@/api/record';
import drugApi from '@/api/drug';
import request from '@/api/request';
import MySchedule from './MySchedule.vue';
import StatisticsDashboard from './StatisticsDashboard.vue';

export default {
  name: 'DoctorDashboard',
  components: {
    MySchedule,
    StatisticsDashboard
  },
  data() {
    return {
      activeTab: 'appointments',
      statusOptions: [
        { label: '全部', value: null },
        { label: '待就诊', value: 'PENDING' },
        { label: '已签到', value: 'SIGNED_IN' },
        { label: '已完成', value: 'COMPLETED' },
        { label: '已取消', value: 'CANCELLED' },
        { label: '已过期', value: 'EXPIRED' }
      ],
      filters: {
        status: null
      },
      appointments: [],
      loading: false,
      page: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      recordDialog: {
        visible: false,
        loading: false
      },
      recordForm: {
        appointmentId: null,
        diagnosis: '',
        advice: '',
        attachments: '',
        prescriptionItems: []
      },
      drugOptions: [],
      drugLoading: false
    };
  },
  created() {
    const tab = this.$route.query?.tab;
    if (tab && ['appointments', 'schedule', 'statistics'].includes(tab)) {
      this.activeTab = tab;
    }
    this.fetchAppointments();

    const recordApptId = this.$route.query?.recordApptId;
    if (recordApptId) {
      this.$nextTick(() => {
        const id = Number(recordApptId);
        if (!Number.isNaN(id)) {
          this.openRecord({ id });
        }
      });
    }
  },
  methods: {
    async preloadDrugOptions() {
      if (this.drugOptions && this.drugOptions.length > 0) return;
      this.drugLoading = true;
      try {
        const { data } = await drugApi.page({ pageNo: 1, pageSize: 50, enabled: true });
        this.drugOptions = data.data.records || [];
      } catch (_) {
        // ignore
      } finally {
        this.drugLoading = false;
      }
    },
    handleTabClick(tab) {
      // Tab切换时不需要特殊处理，组件会自动加载
    },
    async fetchAppointments() {
      this.loading = true;
      try {
        const { data } = await appointmentApi.pageDoctor({
          pageNo: this.page.pageNo,
          pageSize: this.page.pageSize,
          status: this.filters.status
        });
        this.appointments = data.data.records || [];
        this.page.total = data.data.total || 0;
      } finally {
        this.loading = false;
      }
    },
    emptyDrugRow() {
      return { drugId: null, quantity: 1, usageText: '', remark: '' };
    },
    addDrugRow() {
      this.recordForm.prescriptionItems.push(this.emptyDrugRow());
    },
    removeDrugRow(index) {
      this.recordForm.prescriptionItems.splice(index, 1);
    },
    async remoteDrugSearch(query) {
      const q = (query || '').trim();
      if (!q) {
        this.drugOptions = [];
        return;
      }
      this.drugLoading = true;
      try {
        const { data } = await drugApi.page({ pageNo: 1, pageSize: 20, keyword: q, enabled: true });
        this.drugOptions = data.data.records || [];
      } catch (_) {
        // ignore
      } finally {
        this.drugLoading = false;
      }
    },
    async openRecord(row) {
      this.recordForm = {
        appointmentId: row.id,
        diagnosis: '',
        advice: '',
        attachments: '',
        prescriptionItems: []
      };
      // 预置一行
      this.addDrugRow();
      try {
        const { data } = await recordApi.getByAppointment(row.id);
        if (data.data) {
          this.recordForm = {
            appointmentId: row.id,
            diagnosis: data.data.diagnosis || '',
            advice: data.data.advice || '',
            attachments: data.data.attachments || '',
            prescriptionItems: (data.data.prescriptionItems || []).map((x) => ({
              drugId: x.drugId,
              quantity: x.quantity,
              usageText: x.usageText,
              remark: x.remark
            }))
          };
          if (!this.recordForm.prescriptionItems.length) {
            this.addDrugRow();
          }
        }
      } catch (_) {
        // ignore fetch error for new record
      }
      this.recordDialog.visible = true;
    },
    async saveRecord() {
      this.recordDialog.loading = true;
      try {
        const items = (this.recordForm.prescriptionItems || []).filter((x) => x.drugId);
        await recordApi.upsert({
          appointmentId: this.recordForm.appointmentId,
          diagnosis: this.recordForm.diagnosis,
          advice: this.recordForm.advice,
          attachments: this.recordForm.attachments,
          prescriptionItems: items
        });
        this.$message.success('保存成功');
        this.recordDialog.visible = false;
        this.fetchAppointments();
      } catch (err) {
        const msg = err.response?.data?.message || '保存失败';
        this.$message.error(msg);
      } finally {
        this.recordDialog.loading = false;
      }
    },
    async deleteRecord() {
      const appointmentId = this.recordForm.appointmentId;
      if (!appointmentId) {
        this.$message.warning('没有可删除的病历');
        return;
      }
      try {
        await this.$confirm('确认删除该预约的病历？删除后预约状态将从已完成回退为已签到。', '提示', { type: 'warning' });
        await recordApi.deleteByAppointment(appointmentId);
        this.$message.success('病历已删除');
        this.recordDialog.visible = false;
        this.fetchAppointments();
      } catch (err) {
        if (err === 'cancel' || err === 'close') return;
        const msg = err.response?.data?.message || '删除失败';
        this.$message.error(msg);
      }
    },
    async exportRecordWord() {
      if (!this.recordForm.appointmentId) {
        this.$message.warning('没有病历可以导出');
        return;
      }
      const appointmentId = this.recordForm.appointmentId;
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
      } catch (err) {
        this.$message.error('导出失败，请重试');
      }
    },

    async complete(row) {
      try {
        await appointmentApi.complete(row.id);
        this.$message.success('已完成');
        this.fetchAppointments();
      } catch (err) {
        const msg = err.response?.data?.message || '操作失败';
        this.$message.error(msg);
      }
    },
    periodLabel(period) {
      const map = { MORNING: '上午', AFTERNOON: '下午', EVENING: '晚上' };
      return map[period] || period || '-';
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
  }
};
</script>

<style scoped>
.page {
  padding: 24px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  min-height: 100vh;
}

.doctor-tabs /deep/ .el-tabs__header {
  background: #ffffff;
  padding: 0 24px;
  border-radius: 16px 16px 0 0;
  box-shadow: 0 2px 8px rgba(11, 58, 130, 0.05);
}

.doctor-tabs /deep/ .el-tabs__item {
  font-size: 16px;
  font-weight: 600;
  color: #64748b;
  transition: all 0.3s ease;
}

.doctor-tabs /deep/ .el-tabs__item.is-active {
  color: #409eff;
}

.doctor-tabs /deep/ .el-tabs__active-bar {
  background: linear-gradient(90deg, #409eff, #0b3a82);
  height: 3px;
}

.doctor-dashboard {
  padding: 0;
}

.panel-card {
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.08);
  transition: all 0.3s ease;
  background: #ffffff;
}

.panel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 30px rgba(11, 58, 130, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f1f5f9 100%);
  border-radius: 16px 16px 0 0;
  margin: -20px -24px 20px -24px;
}

.card-header h3 {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 20px;
  font-weight: 700;
  color: #0b3a82;
  margin: 0;
}

.header-icon {
  flex-shrink: 0;
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  border-radius: 16px 16px 0 0;
}

.panel-title {
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
}
.data-table :deep(th) {
  background: linear-gradient(135deg, #f5f7fb 0%, #eef0f3 100%);
  color: #1f2d3d;
  font-weight: 700;
  border-bottom: 2px solid #eef0f3;
}
.data-table :deep(tr) {
  transition: all 0.3s ease;
}
.doctor-dashboard {
  padding: 20px;
  background: #f5f7fa;
  min-height: calc(100vh - 84px);
}

.dashboard-tabs :deep(.el-tabs__header) {
  background: #fff;
  padding: 0 20px;
  border-radius: 12px 12px 0 0;
  margin-bottom: 0;
}

.dashboard-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 600;
  padding: 0 24px;
  height: 56px;
  line-height: 56px;
}

.dashboard-tabs :deep(.el-tabs__item.is-active) {
  color: #409eff;
}

.dashboard-tabs :deep(.el-tabs__active-bar) {
  background: linear-gradient(90deg, #409eff 0%, #337ecc 100%);
  height: 3px;
}

.section-card {
  border-radius: 12px;
  border: none;
  overflow: hidden;
}

.section-card :deep(.el-card__body) {
  padding: 20px;
  background: #fff;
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

.filter-form {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-left: 12px;
}

.filter-form :deep(.el-select) {
  width: 150px;
}

/* 数据表格 */
.data-table {
  border-radius: 8px;
  overflow: hidden;
}

.data-table :deep(th.el-table__cell) {
  background: linear-gradient(135deg, #f5f7fb 0%, #eef0f3 100%);
  color: #1f2d3d;
  font-weight: 700;
  border-bottom: 2px solid #eef0f3;
  font-size: 14px;
}

.data-table :deep(td.el-table__cell) {
  padding: 12px 0;
  font-size: 14px;
}

.data-table :deep(.el-table__body tr) {
  transition: all 0.3s ease;
}

.data-table :deep(.el-table__body tr:hover) {
  background-color: rgba(64, 158, 255, 0.05);
}

.date-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  color: #606266;
}

.date-cell i {
  color: #409eff;
}

.period-tag {
  display: inline-block;
  padding: 4px 12px;
  background: #ecf5ff;
  color: #409eff;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 500;
}

.no-sign {
  color: #909399;
  font-size: 13px;
}

/* 分页 */
.pagination-container {
  margin-top: 20px;
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

/* 病历对话框 */
.el-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.el-dialog__header {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  color: #fff;
  padding: 20px 24px;
}

.el-dialog__title {
  font-weight: 600;
  color: #fff;
  font-size: 16px;
}

.el-dialog__body {
  padding: 24px;
  background: #f5f7fa;
}

.prescription-table {
  border-radius: 8px;
  overflow: hidden;
}

.prescription-table :deep(.el-input-number) {
  width: 100% !important;
}

.prescription-table :deep(.el-input-number .el-input__inner) {
  text-align: center;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

/* 按钮样式 */
.el-button {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.el-button:hover {
  transform: translateY(-2px);
}

.el-button--primary {
  background: linear-gradient(135deg, #409eff 0%, #337ecc 100%);
  border: none;
}

.el-button--success {
  background: linear-gradient(135deg, #67c23a 0%, #529b2e 100%);
  border: none;
}

/* 标签样式 */
.el-tag {
  border-radius: 6px;
  font-weight: 500;
  padding: 4px 12px;
}

.el-tag--primary {
  background: #ecf5ff;
  border-color: #b3d8ff;
  color: #409eff;
}

.el-tag--success {
  background: #f0f9eb;
  border-color: #c2e7b0;
  color: #67c23a;
}

.el-tag--warning {
  background: #fdf6ec;
  border-color: #faecd8;
  color: #e6a23c;
}

.el-tag--info {
  background: #f4f4f5;
  border-color: #e9e9eb;
  color: #909399;
}

.el-tag--danger {
  background: #fef0f0;
  border-color: #fde2e2;
  color: #f56c6c;
}
</style>
