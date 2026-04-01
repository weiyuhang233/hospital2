<template>
  <div class="page">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="预约列表" name="appointments">
        <el-card>
          <div class="card-header">
            <h3>预约列表（管理员）</h3>
            <el-form :inline="true" :model="filters">
              <el-form-item label="医生ID">
                <el-input v-model="filters.doctorId" placeholder="医生ID" style="width: 140px" />
              </el-form-item>
              <el-form-item label="学生ID">
                <el-input v-model="filters.userId" placeholder="学生ID" style="width: 140px" />
              </el-form-item>
              <el-form-item label="状态">
                <el-select v-model="filters.status" placeholder="全部" clearable @change="fetchAppointments">
                  <el-option v-for="s in statusOptions" :key="s.value" :label="s.label" :value="s.value" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="fetchAppointments">查询</el-button>
              </el-form-item>
            </el-form>
          </div>
          <el-table :data="appointments" v-loading="loading" style="width: 100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="doctorId" label="医生ID" width="90" />
            <el-table-column prop="userId" label="学生ID" width="90" />
            <el-table-column prop="scheduleId" label="排班ID" width="90" />
            <el-table-column prop="status" label="状态" width="100" />
            <el-table-column prop="createdAt" label="创建时间" />
            <el-table-column label="操作" width="140" fixed="right">
              <template #default="{ row }">
                <el-button size="mini" @click="openRecord(row)">病历</el-button>
                <el-button size="mini" type="danger" plain @click="removeAppointment(row)">删除</el-button>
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
              @current-change="fetchAppointments"
            />
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="科室管理" name="dept">
        <el-card>
          <div class="card-header">
            <div>
              <h3>科室管理</h3>
            </div>
            <el-button type="primary" @click="openDeptDialog()">新增科室</el-button>
          </div>
          <el-table :data="depts" v-loading="loadingDept" style="width: 100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="名称" />
            <el-table-column prop="description" label="描述" />
            <el-table-column prop="enabled" label="启用" width="90">
              <template #default="{ row }">
                <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button type="text" @click="openDeptDialog(row)">编辑</el-button>
                <el-switch v-model="row.enabled" @change="toggleDept(row)" active-text="启用" inactive-text="停用" />
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="医生管理" name="doctor">
        <el-card>
          <div class="card-header">
            <h3>医生管理</h3>
            <el-button type="primary" @click="openDoctorDialog()">新增医生</el-button>
          </div>
          <el-table :data="doctors" v-loading="loadingDoctor" style="width: 100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="name" label="姓名" />
            <el-table-column prop="deptId" label="科室ID" width="90" />
            <el-table-column prop="userId" label="用户ID" width="90" />
            <el-table-column prop="title" label="职称" />
            <el-table-column prop="enabled" label="启用" width="90">
              <template #default="{ row }">
                <el-switch v-model="row.enabled" @change="toggleDoctor(row)" active-text="启用" inactive-text="停用" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220">
              <template #default="{ row }">
                <el-button type="text" @click="openDoctorDialog(row)">编辑</el-button>
                <el-button type="text" style="color:red" @click="removeDoctor(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="排班管理" name="schedule">
        <el-card>
          <div class="card-header">
            <h3>排班管理</h3>
            <el-form :inline="true" :model="scheduleFilters">
              <el-form-item label="日期">
                <el-date-picker
                  v-model="scheduleFilters.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  value-format="yyyy-MM-dd"
                  clearable
                  @change="fetchSchedules"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="fetchSchedules">查询</el-button>
              </el-form-item>
            </el-form>
            <el-button type="primary" @click="openScheduleDialog()">新增排班</el-button>
          </div>
          <el-table :data="schedules" v-loading="loadingSchedule" style="width: 100%">
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="doctorId" label="医生ID" width="90" />
            <el-table-column prop="deptId" label="科室ID" width="90" />
            <el-table-column prop="scheduleDate" label="日期" width="110" />
            <el-table-column prop="period" label="班次" width="90" />
            <el-table-column prop="totalSlots" label="总号源" width="90" />
            <el-table-column prop="remainingSlots" label="剩余" width="80" />
            <el-table-column prop="status" label="状态" width="90" />
            <el-table-column label="操作" width="180">
              <template #default="{ row }">
                <el-button type="text" @click="openScheduleDialog(row)">编辑</el-button>
                <el-button type="text" @click="changeScheduleStatus(row, row.status === 'OPEN' ? 'CLOSED' : 'OPEN')">
                  {{ row.status === 'OPEN' ? '关闭' : '开启' }}
                </el-button>
                <el-button type="text" style="color:red" @click="removeSchedule(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="数据统计" name="stats">
        <el-card>
          <div class="card-header">
            <h3>预约/就诊统计</h3>
            <el-button type="primary" @click="exportCSV" :loading="statLoading">导出 CSV</el-button>
          </div>
          <el-table :data="statRows" v-loading="statLoading" style="width: 100%">
            <el-table-column prop="status" label="状态" />
            <el-table-column prop="count" label="数量" />
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <!-- 科室表单 -->
    <el-dialog :title="deptForm.id ? '编辑科室' : '新增科室'" :visible.sync="deptDialogVisible" width="480px">
      <el-form :model="deptForm" :rules="deptRules" ref="deptFormRef" label-width="80px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="deptForm.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="deptForm.description" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="deptForm.sort" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="deptForm.enabled" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="deptDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="deptSaving" @click="saveDept">保存</el-button>
      </div>
    </el-dialog>

    <!-- 医生表单 -->
    <el-dialog :title="doctorForm.id ? '编辑医生' : '新增医生'" :visible.sync="doctorDialogVisible" width="520px">
      <el-form :model="doctorForm" :rules="doctorRules" ref="doctorFormRef" label-width="90px">
        <el-form-item label="登录用户名" prop="username">
          <el-input v-model="doctorForm.username" :disabled="!!doctorForm.id" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="doctorForm.phone" />
        </el-form-item>
        <el-form-item label="工号" prop="staffNo">
          <el-input v-model="doctorForm.staffNo" />
        </el-form-item>
        <el-form-item label="科室" prop="deptId">
          <el-select v-model="doctorForm.deptId" placeholder="选择科室" style="width: 100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="doctorForm.name" />
        </el-form-item>
        <el-form-item label="职称">
          <el-input v-model="doctorForm.title" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input type="textarea" rows="3" v-model="doctorForm.intro" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="doctorForm.enabled" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="doctorDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="doctorSaving" @click="saveDoctor">保存</el-button>
      </div>
    </el-dialog>

    <!-- 排班表单 -->
    <el-dialog :title="scheduleForm.id ? '编辑排班' : '新增排班'" :visible.sync="scheduleDialogVisible" width="560px">
      <el-form :model="scheduleForm" :rules="scheduleRules" ref="scheduleFormRef" label-width="100px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="scheduleForm.doctorId" placeholder="选择医生" style="width: 100%" @change="onDoctorSelect">
            <el-option v-for="d in doctors" :key="d.id" :label="`${d.name}（科室${d.deptId}）`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="科室" prop="deptId">
          <el-select v-model="scheduleForm.deptId" placeholder="选择科室" style="width: 100%">
            <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="scheduleDate">
          <el-date-picker v-model="scheduleForm.scheduleDate" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" />
        </el-form-item>
        <el-form-item label="班次" prop="period">
          <el-select v-model="scheduleForm.period" placeholder="选择班次">
            <el-option label="上午" value="MORNING" />
            <el-option label="下午" value="AFTERNOON" />
            <el-option label="晚上" value="EVENING" />
          </el-select>
        </el-form-item>
        <el-form-item label="总号源" prop="totalSlots">
          <el-input-number v-model="scheduleForm.totalSlots" :min="1" />
        </el-form-item>
        <el-form-item label="签到截止">
          <el-date-picker
            v-model="scheduleForm.signDeadline"
            type="datetime"
            placeholder="选择时间"
            value-format="yyyy-MM-ddTHH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="scheduleForm.status">
            <el-option label="开放" value="OPEN" />
            <el-option label="关闭" value="CLOSED" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="scheduleSaving" @click="saveSchedule">保存</el-button>
      </div>
    </el-dialog>

    <el-dialog title="病历详情" :visible.sync="recordDialog.visible" width="860px" :append-to-body="true">
      <div v-if="recordDetail">
        <el-form label-width="80px">
          <el-form-item label="诊断">
            <el-input type="textarea" :rows="3" :value="recordDetail.diagnosis" disabled />
          </el-form-item>
          <el-form-item label="建议">
            <el-input type="textarea" :rows="3" :value="recordDetail.advice" disabled />
          </el-form-item>
          <el-form-item label="附件">
            <el-input :value="recordDetail.attachments" disabled />
          </el-form-item>
        </el-form>

        <el-divider>处方明细</el-divider>
        <el-table :data="recordDetail.prescriptionItems || []" size="mini" border stripe style="width: 100%">
          <el-table-column prop="drugNameSnapshot" label="药品" min-width="220" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="usageText" label="用法" min-width="200" />
          <el-table-column prop="remark" label="备注" min-width="160" />
        </el-table>
      </div>
      <div v-else class="empty" style="padding: 16px; color: #909399">暂无数据</div>
      <span slot="footer">
        <el-button @click="recordDialog.visible = false">关闭</el-button>
        <el-button type="danger" plain @click="deleteRecord" :disabled="!recordAppointmentId">删除病历</el-button>
        <el-button type="primary" plain @click="exportRecordWord" :disabled="!recordAppointmentId">导出Word</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import appointmentApi from '@/api/appointment';
import deptApi from '@/api/dept';
import doctorApi from '@/api/doctor';

import scheduleApi from '@/api/schedule';
import recordApi from '@/api/record';
import request from '@/api/request';

export default {
  name: 'AdminDashboard',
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
        doctorId: '',
        userId: '',
        status: null
      },
      appointments: [],
      loading: false,
      page: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      // dept
      depts: [],
      loadingDept: false,
      deptDialogVisible: false,
      deptSaving: false,
      deptForm: {
        id: null,
        name: '',
        description: '',
        sort: 0,
        enabled: true
      },
      deptRules: {
        name: [{ required: true, message: '请输入科室名称', trigger: 'blur' }]
      },
      // doctor
      doctors: [],
      loadingDoctor: false,
      doctorDialogVisible: false,
      doctorSaving: false,
      doctorForm: {
        id: null,
        username: '',
        phone: '',
        staffNo: '',
        deptId: '',
        name: '',
        title: '',
        intro: '',
        enabled: true
      },
      doctorRules: {
        deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        staffNo: [{ pattern: /^[a-zA-Z0-9]{4,12}$/, message: '工号必须是4-12位数字或字母', trigger: 'blur' }]
      },
      // schedule
      schedules: [],
      loadingSchedule: false,
      scheduleDialogVisible: false,
      scheduleSaving: false,
      scheduleForm: {
        id: null,
        doctorId: '',
        deptId: '',
        scheduleDate: '',
        period: 'MORNING',
        totalSlots: 10,
        signDeadline: '',
        status: 'OPEN'
      },
      scheduleFilters: {
        dateRange: []
      },
      scheduleRules: {
        doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
        deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
        scheduleDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
        period: [{ required: true, message: '请选择班次', trigger: 'change' }],
        totalSlots: [{ required: true, message: '请输入号源总数', trigger: 'change' }]
      },
      // stats
      statLoading: false,
      statRows: [],
      recordDialog: {
        visible: false,
        loading: false
      },
      recordDetail: null,
      recordAppointmentId: null
    };
  },
  created() {
    this.fetchAppointments();
    this.fetchDepts();
    this.fetchDoctors();
    this.fetchSchedules();
    this.fetchStats();
  },
  watch: {
    activeTab(val) {
      if (val === 'appointments') this.fetchAppointments();
      if (val === 'dept') this.fetchDepts();
      if (val === 'doctor') this.fetchDoctors();
      if (val === 'schedule') this.fetchSchedules();
      if (val === 'stats') this.fetchStats();
    }
  },
  methods: {

    async openRecord(row) {
      this.recordAppointmentId = row.id;
      this.recordDetail = null;
      this.recordDialog.visible = true;
      this.recordDialog.loading = true;
      try {
        const { data } = await recordApi.getByAppointment(row.id);
        this.recordDetail = data.data;
        if (!this.recordDetail) {
          this.$message.warning('该预约暂无病历');
          this.recordDialog.visible = false;
        }
      } catch (err) {
        const msg = err.response?.data?.message || '获取病历失败';
        this.$message.error(msg);
        this.recordDialog.visible = false;
      } finally {
        this.recordDialog.loading = false;
      }
    },
    async deleteRecord() {
      if (!this.recordAppointmentId) {
        this.$message.warning('没有可删除的预约');
        return;
      }
      const appointmentId = this.recordAppointmentId;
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
      if (!this.recordAppointmentId) {
        this.$message.warning('没有可导出的预约');
        return;
      }
      const appointmentId = this.recordAppointmentId;
      try {
        const response = await request({
          url: `/api/records/appointment/${appointmentId}/export-word`,
          method: 'GET',
          responseType: 'blob'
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
    },
    // 预约
    async fetchAppointments() {
      if (this.activeTab !== 'appointments') return;
      this.loading = true;
      try {
        const params = {
          pageNo: this.page.pageNo,
          pageSize: this.page.pageSize,
          doctorId: this.filters.doctorId || null,
          userId: this.filters.userId || null,
          status: this.filters.status
        };
        const { data } = await appointmentApi.pageAdmin(params);
        this.appointments = data.data.records || [];
        this.page.total = data.data.total || 0;
      } finally {
        this.loading = false;
      }
    },
    // 统计
    async fetchStats() {
      if (this.activeTab !== 'stats') return;
      this.statLoading = true;
      try {
        const { data } = await appointmentApi.pageAdmin({ pageNo: 1, pageSize: 1000 });
        const records = data.data.records || [];
        const map = {};
        records.forEach((r) => {
          map[r.status] = (map[r.status] || 0) + 1;
        });
        this.statRows = Object.keys(map).map((k) => ({ status: k, count: map[k] }));
      } finally {
        this.statLoading = false;
      }
    },
    exportCSV() {
      if (!this.statRows.length) {
        this.$message.warning('暂无数据可导出');
        return;
      }
      const header = ['状态', '数量'];
      const rows = this.statRows.map((r) => [r.status, r.count]);
      const csv = [header, ...rows].map((line) => line.join(',')).join('\n');
      const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'stats.csv';
      link.click();
      URL.revokeObjectURL(url);
    },
    // 科室
    async fetchDepts() {
      this.loadingDept = true;
      try {
        const { data } = await deptApi.page({ pageNo: 1, pageSize: 200 });
        this.depts = data.data.records || [];
      } finally {
        this.loadingDept = false;
      }
    },
    openDeptDialog(row) {
      this.deptForm = row
        ? { ...row }
        : { id: null, name: '', description: '', sort: 0, enabled: true };
      this.deptDialogVisible = true;
    },
    async saveDept() {
      this.$refs.deptFormRef.validate(async (valid) => {
        if (!valid) return;
        this.deptSaving = true;
        try {
          const payload = { ...this.deptForm };
          if (this.deptForm.id) {
            await request.put(`/api/depts/${this.deptForm.id}`, payload);
          } else {
            await request.post('/api/depts', payload);
          }
          this.$message.success('保存成功');
          this.deptDialogVisible = false;
          this.fetchDepts();
        } catch (err) {
          const msg = err.response?.data?.message || '保存失败';
          this.$message.error(msg);
        } finally {
          this.deptSaving = false;
        }
      });
    },
    async toggleDept(row) {
      try {
        await request.put(`/api/depts/${row.id}/enabled?enabled=${row.enabled}`);
        this.$message.success('已更新状态');
      } catch (err) {
        row.enabled = !row.enabled;
        const msg = err.response?.data?.message || '更新失败';
        this.$message.error(msg);
      }
    },
    // 医生
    async fetchDoctors() {
      this.loadingDoctor = true;
      try {
        const { data } = await doctorApi.page({ pageNo: 1, pageSize: 200 });
        this.doctors = data.data.records || [];
      } finally {
        this.loadingDoctor = false;
      }
    },
    openDoctorDialog(row) {
      this.doctorForm = row
        ? { ...row }
        : { id: null, userId: '', deptId: '', name: '', title: '', intro: '', enabled: true };
      this.doctorDialogVisible = true;
    },
    async saveDoctor() {
      this.$refs.doctorFormRef.validate(async (valid) => {
        if (!valid) return;
        this.doctorSaving = true;
        try {
          const payload = { ...this.doctorForm };
          if (this.doctorForm.id) {
            await request.put(`/api/doctors/${this.doctorForm.id}`, payload);
          } else {
            await request.post('/api/doctors', payload);
          }
          this.$message.success('保存成功');
          this.doctorDialogVisible = false;
          this.fetchDoctors();
        } catch (err) {
          const msg = err.response?.data?.message || '保存失败';
          this.$message.error(msg);
        } finally {
          this.doctorSaving = false;
        }
      });
    },
    async toggleDoctor(row) {
      try {
        await request.put(`/api/doctors/${row.id}/enabled?enabled=${row.enabled}`);
        this.$message.success('已更新状态');
      } catch (err) {
        row.enabled = !row.enabled;
        const msg = err.response?.data?.message || '更新失败';
        this.$message.error(msg);
      }
    },
    async removeDoctor(row) {
      try {
        await this.$confirm(`确认删除医生“${row.name}”？`, '提示', { type: 'warning' });
        await doctorApi.delete(row.id);
        this.$message.success('删除成功');
        this.fetchDoctors();
      } catch (err) {
        if (err === 'cancel' || err === 'close') return;
        const msg = err.response?.data?.message || '删除失败';
        this.$message.error(msg);
      }
    },
    async removeAppointment(row) {
      try {
        await this.$confirm(`确认删除预约 #${row.id}？`, '提示', { type: 'warning' });
        await appointmentApi.delete(row.id);
        this.$message.success('删除成功');
        if (this.page.pageNo > 1 && this.appointments.length === 1) {
          this.page.pageNo -= 1;
        }
        this.fetchAppointments();
      } catch (err) {
        if (err === 'cancel' || err === 'close') return;
        const msg = err.response?.data?.message || '删除失败';
        this.$message.error(msg);
      }
    },
    // 排班
    async fetchSchedules() {
      this.loadingSchedule = true;
      try {
        const params = { pageNo: 1, pageSize: 200 };
        if (this.scheduleFilters.dateRange && this.scheduleFilters.dateRange.length === 2) {
          params.startDate = this.scheduleFilters.dateRange[0];
          params.endDate = this.scheduleFilters.dateRange[1];
        }
        const { data } = await scheduleApi.page(params);
        this.schedules = data.data.records || [];
      } finally {
        this.loadingSchedule = false;
      }
    },
    onDoctorSelect(val) {
      const found = this.doctors.find((d) => d.id === val);
      if (found) {
        this.scheduleForm.deptId = found.deptId;
      }
    },
    openScheduleDialog(row) {
      this.scheduleForm = row
        ? { ...row, signDeadline: row.signDeadline?.replace(' ', 'T') }
        : {
            id: null,
            doctorId: '',
            deptId: '',
            scheduleDate: '',
            period: 'MORNING',
            totalSlots: 10,
            signDeadline: '',
            status: 'OPEN'
          };
      this.scheduleDialogVisible = true;
    },
    async saveSchedule() {
      this.$refs.scheduleFormRef.validate(async (valid) => {
        if (!valid) return;
        this.scheduleSaving = true;
        try {
          const payload = { ...this.scheduleForm };
          if (this.scheduleForm.id) {
            await request.put(`/api/schedules/${this.scheduleForm.id}`, payload);
          } else {
            await request.post('/api/schedules', payload);
          }
          this.$message.success('保存成功');
          this.scheduleDialogVisible = false;
          this.fetchSchedules();
        } catch (err) {
          const msg = err.response?.data?.message || '保存失败';
          this.$message.error(msg);
        } finally {
          this.scheduleSaving = false;
        }
      });
    },
    async changeScheduleStatus(row, status) {
      try {
        await request.put(`/api/schedules/${row.id}/status?status=${status}`);
        this.$message.success('已更新状态');
        this.fetchSchedules();
      } catch (err) {
        const msg = err.response?.data?.message || '更新失败';
        this.$message.error(msg);
      }
    },
    async removeSchedule(row) {
      try {
        await request.delete(`/api/schedules/${row.id}`);
        this.$message.success('已删除');
        this.fetchSchedules();
      } catch (err) {
        const msg = err.response?.data?.message || '删除失败';
        this.$message.error(msg);
      }
    }
  }
};
</script>

<style scoped>
.page {
  padding: 24px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
}
.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #1f2d3d;
}
.pagination {
  margin-top: 20px;
  text-align: right;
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
