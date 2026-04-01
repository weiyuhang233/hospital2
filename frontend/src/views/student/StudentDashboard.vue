<template>
  <div class="page student-dashboard">

    <el-row :gutter="16" class="stat-row">
      <el-col :span="8">
        <el-card class="stat-card stat-card-available" shadow="never">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="40" height="40">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
              <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#409eff"/>
            </svg>
          </div>
          <div class="stat-header">
            <div class="stat-label">今日可预约</div>
          </div>
          <div class="stat-value">{{ statTodayAvailable }}</div>
          <div class="stat-sub">可预约排班数量</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card stat-card-pending" shadow="never">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="40" height="40">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#fdf6ec"/>
              <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#e6a23c"/>
            </svg>
          </div>
          <div class="stat-header">
            <div class="stat-label">待就诊</div>
          </div>
          <div class="stat-value">{{ statPending }}</div>
          <div class="stat-sub">我的预约（待签到）</div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="stat-card stat-card-completed" shadow="never">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="40" height="40">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f0f9eb"/>
              <path d="M436.2 739.8L187.3 490.9c-7.8-7.8-7.8-20.5 0-28.3l35.3-35.3c7.8-7.8 20.5-7.8 28.3 0l199.4 199.4 368.8-368.8c7.8-7.8 20.5-7.8 28.3 0l35.3 35.3c7.8 7.8 7.8 20.5 0 28.3L464.5 739.8c-7.8 7.8-20.5 7.8-28.3 0z" fill="#67c23a"/>
            </svg>
          </div>
          <div class="stat-header">
            <div class="stat-label">已完成</div>
          </div>
          <div class="stat-value">{{ statCompleted }}</div>
          <div class="stat-sub">我的预约（已完成）</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="24" style="margin-bottom: 16px;">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header">
            <div class="panel-title">
              <svg class="header-icon" viewBox="0 0 1024 1024" width="24" height="24">
                <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
                <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#409eff"/>
              </svg>
              排班与预约
            </div>
          </div>

          <div class="filter-bar">
            <el-form :inline="true" :model="filters" class="filter-form">
              <el-form-item label="科室">
                <el-select v-model="filters.deptId" placeholder="全部科室" clearable @change="onDeptChange" style="width: 160px">
                  <el-option v-for="d in depts" :key="d.id" :label="d.name" :value="d.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="医生">
                <el-select v-model="filters.doctorId" placeholder="全部医生" clearable style="width: 160px">
                  <el-option v-for="d in doctors" :key="d.id" :label="d.name" :value="d.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="日期">
                <el-date-picker v-model="filters.date" type="date" placeholder="选择日期" value-format="yyyy-MM-dd" style="width: 170px" />
              </el-form-item>

              <el-form-item label="快速">
                <el-button-group>
                  <el-button size="mini" @click="setToday">今天</el-button>
                  <el-button size="mini" @click="setThisWeek">本周</el-button>
                </el-button-group>
              </el-form-item>


              <el-form-item>
                <el-button type="primary" class="primary-btn" @click="onQuery">查询</el-button>
                <el-button @click="onReset">重置</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="table-wrap">
            <el-table
              :data="schedules"
              v-loading="loadingSchedule"
              class="data-table"
              style="width: 100%"
              height="420"
              border="false"
              :empty-text="loadingSchedule ? '加载中...' : '暂无可展示的排班'"
            >
            <el-table-column prop="scheduleDate" label="日期" min-width="120" />
            <el-table-column prop="period" label="班次" min-width="100">
              <template #default="{ row }">
                <el-tag size="mini" :type="periodTagType(row.period)">{{ periodText(row.period) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="时段" min-width="120">
              <template #default="{ row }">
                <span>{{ row.startTime ? row.startTime.slice(0,5) : '' }} - {{ row.endTime ? row.endTime.slice(0,5) : '' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="科室" min-width="120">
              <template #default="{ row }">
                <span class="dept-name">{{ getDeptName(row.deptId) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="医生" min-width="120">
              <template #default="{ row }">
                <span class="doctor-name">{{ getDoctorName(row.doctorId) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="remainingSlots" label="剩余号源" min-width="120">
              <template #default="{ row }">
                <div class="slot-container">
                  <span :style="{ color: row.remainingSlots === 0 ? '#F56C6C' : '#67C23A', fontWeight: 600, fontSize: '16px' }">
                    {{ row.remainingSlots }}
                  </span>
                  <span class="slot-total">/{{ row.totalSlots }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="状态" min-width="100">
              <template #default="{ row }">
                <el-tag size="mini" :type="scheduleStatusType(row.status)">{{ scheduleStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" min-width="120">
              <template #default="{ row }">
                <el-tooltip 
                  :content="row.status !== 'OPEN' ? '排班未开放预约' : row.remainingSlots <=0 ? '号源已耗尽' : ''"
                  placement="top"
                  :disabled="!(row.status !== 'OPEN' || row.remainingSlots <=0)"
                >
                  <el-button type="primary" size="mini" :disabled="row.status !== 'OPEN' || row.remainingSlots <= 0" @click="openReserveDialog(row)">
                    预约
                  </el-button>
                </el-tooltip>
              </template>
            </el-table-column>
            </el-table>
          </div>

          <div class="pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :page-size="filters.pageSize"
              :current-page.sync="filters.pageNo"
              :total="totalSchedule"
              @current-change="fetchSchedules"
            />
          </div>
        </el-card>
      </el-col>

      <el-col :span="24">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header">
            <div class="panel-title">
              <svg class="header-icon" viewBox="0 0 1024 1024" width="24" height="24">
                <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#fdf6ec"/>
                <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#e6a23c"/>
              </svg>
              我的预约
            </div>
            <div class="panel-actions">
              <el-button type="text" @click="$router.push('/student/my-appointments')">进入我的预约</el-button>
            </div>
          </div>
          <div class="table-wrap">
            <el-table
              :data="myAppointments"
              v-loading="loadingMy"
              class="data-table"
              style="width: 100%"
              height="360"
              :empty-text="loadingMy ? '加载中...' : '暂无预约记录'"
            >
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="医生" width="120">
              <template #default="{ row }">{{ getDoctorName(row.doctorId) }}</template>
            </el-table-column>
            <el-table-column label="科室" width="120">
              <template #default="{ row }">{{ getDeptName(row.deptId) }}</template>
            </el-table-column>
            <el-table-column label="状态" width="110">
              <template #default="{ row }">
                <el-tag size="mini" :type="appointmentStatusType(row.status)">{{ appointmentStatusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="就诊时间" min-width="220">
              <template #default="{ row }">
                <span>{{ formatAppointmentTime(row) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" min-width="160" />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'PENDING'" size="mini" type="primary" class="primary-btn" plain @click="sign(row)">签到</el-button>
                <el-button v-if="row.status === 'PENDING'" size="mini" type="danger" plain @click="cancel(row)">取消</el-button>
                <el-button v-if="row.status === 'COMPLETED'" size="mini" type="success" plain @click="openCostDialog(row)">查看费用</el-button>
              </template>
            </el-table-column>
            </el-table>
          </div>
          <div class="pagination">
            <el-pagination
              background
              layout="prev, pager, next"
              :page-size="myPage.pageSize"
              :current-page.sync="myPage.pageNo"
              :total="myPage.total"
              @current-change="fetchMyAppointments"
            />
          </div>
        </el-card>
      </el-col>

    </el-row>

    <!-- 费用详情弹窗 -->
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

    <!-- 确认预约弹窗（方案A：带出挂号人信息） -->
    <el-dialog title="确认预约" :visible.sync="reserveDialog.visible" width="620px">
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="姓名">{{ $store.getters['auth/profile']?.realName || $store.getters['auth/profile']?.username || '-' }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ $store.getters['auth/profile']?.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ $store.getters['auth/profile']?.studentNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ reserveDialog.schedule ? getDeptName(reserveDialog.schedule.deptId) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="医生">{{ reserveDialog.schedule ? getDoctorName(reserveDialog.schedule.doctorId) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="日期">{{ reserveDialog.schedule?.scheduleDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="班次">{{ reserveDialog.schedule?.period || '-' }}</el-descriptions-item>
        <el-descriptions-item label="剩余号源">{{ reserveDialog.schedule?.remainingSlots ?? '-' }}</el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 12px;">
        <el-form :model="reserveDialog.form" label-width="90px">
          <el-form-item label="症状描述">
            <el-input
              type="textarea"
              :rows="3"
              maxlength="200"
              show-word-limit
              v-model="reserveDialog.form.remark"
              placeholder="可选：简要描述症状或需求（最多200字）"
            />
          </el-form-item>
        </el-form>
      </div>

      <span slot="footer">
        <el-button @click="reserveDialog.visible = false">取消</el-button>
        <el-button type="primary" class="primary-btn" :loading="reserveDialog.submitting" @click="submitReserve">确认预约</el-button>
      </span>
    </el-dialog>

  </div>
</template>

<script>
import deptApi from '@/api/dept';
import doctorApi from '@/api/doctor';
import scheduleApi from '@/api/schedule';
import appointmentApi from '@/api/appointment';
import costApi from '@/api/cost';

export default {
  name: 'StudentDashboard',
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
      doctors: [],
      allDoctors: [],
      scheduleMap: {},
      filters: {
        deptId: null,
        doctorId: null,
        date: '',
        pageNo: 1,
        pageSize: 10
      },
      schedules: [],
      totalSchedule: 0,
      loadingSchedule: false,
      myAppointments: [],
      myPage: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      loadingMy: false,
      reserveDialog: {
        visible: false,
        submitting: false,
        schedule: null,
        form: {
          scheduleId: null,
          remark: ''
        }
      },
      // 费用
      costDialog: {
        visible: false,
        detail: null
      }
    };
  },
  created() {
    this.setToday();
    this.loadBaseData();
    this.fetchSchedules();
    this.fetchMyAppointments();
  },
  computed: {
    statPending() {
      return (this.myAppointments || []).filter((a) => a.status === 'PENDING').length;
    },
    statCompleted() {
      return (this.myAppointments || []).filter((a) => a.status === 'COMPLETED').length;
    },
    statTodayAvailable() {
      if (!this.schedules || this.schedules.length === 0) return 0;
      const today = new Date();
      const yyyy = today.getFullYear();
      const mm = String(today.getMonth() + 1).padStart(2, '0');
      const dd = String(today.getDate()).padStart(2, '0');
      const todayStr = `${yyyy}-${mm}-${dd}`;
      return this.schedules.filter((s) => s.scheduleDate === todayStr && s.status === 'OPEN' && (s.remainingSlots || 0) > 0).length;
    },
  },
  methods: {
    appointmentStatusText(status) {
      const map = {
        PENDING: '待签到',
        SIGNED_IN: '已签到',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      return map[status] || status || '-';
    },
    appointmentStatusType(status) {
      if (status === 'PENDING') return 'warning';
      if (status === 'SIGNED_IN') return 'primary';
      if (status === 'COMPLETED') return 'success';
      if (status === 'CANCELLED') return 'info';
      if (status === 'EXPIRED') return 'danger';
      return '';
    },
    async ensureScheduleMap(ids) {
      const uniq = Array.from(new Set((ids || []).filter(Boolean)));
      if (uniq.length === 0) return;
      const missing = uniq.filter((id) => !this.scheduleMap[id]);
      if (missing.length === 0) return;

      // 后端目前没有“按ID批量查询排班”的接口，这里用分页兜底：尽量拉取未来一段时间的排班，补全 map。
      // 如果你愿意我也可以把后端补一个 /api/schedules/ids 批量接口，前端会更干净。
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
    periodTagType(period) {
      if (period === 'MORNING') return 'warning';
      if (period === 'AFTERNOON') return 'success';
      if (period === 'EVENING') return 'info';
      return '';
    },
    scheduleStatusText(status) {
      const map = {
        OPEN: '开放',
        CLOSED: '关闭'
      };
      return map[status] || status || '-';
    },
    scheduleStatusType(status) {
      if (status === 'OPEN') return 'success';
      if (status === 'CLOSED') return 'info';
      return 'warning';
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
    onQuery() {
      this.filters.pageNo = 1;
      this.fetchSchedules();
    },
    onReset() {
      this.filters.deptId = null;
      this.filters.doctorId = null;
      this.setToday();
      this.filters.pageNo = 1;
      this.fetchSchedules();
    },
    setToday() {
      const d = new Date();
      const yyyy = d.getFullYear();
      const mm = String(d.getMonth() + 1).padStart(2, '0');
      const dd = String(d.getDate()).padStart(2, '0');
      this.filters.date = `${yyyy}-${mm}-${dd}`;
    },
    setThisWeek() {
      const now = new Date();
      const day = now.getDay();
      const diffToMonday = (day + 6) % 7;
      const monday = new Date(now);
      monday.setDate(now.getDate() - diffToMonday);
      const yyyy = monday.getFullYear();
      const mm = String(monday.getMonth() + 1).padStart(2, '0');
      const dd = String(monday.getDate()).padStart(2, '0');
      this.filters.date = `${yyyy}-${mm}-${dd}`;
    },
    async onDeptChange() {
      this.filters.doctorId = null;
      if (!this.filters.deptId) {
        this.doctors = [];
        return;
      }
      this.doctors = this.allDoctors.filter(d => d.deptId === this.filters.deptId);
    },
    async fetchSchedules() {
      this.loadingSchedule = true;
      try {
        const today = new Date();
        const yyyy = today.getFullYear();
        const mm = String(today.getMonth() + 1).padStart(2, '0');
        const dd = String(today.getDate()).padStart(2, '0');
        const todayStr = `${yyyy}-${mm}-${dd}`;
        const params = Object.fromEntries(
          Object.entries(this.filters).filter(([_, v]) => v !== null && v !== undefined && v !== '')
        );
        const { data } = await scheduleApi.page(params);
        const records = data.data.records || [];
        // 过滤掉过期的排班
        this.schedules = records.filter(s => s.scheduleDate >= todayStr);
        this.totalSchedule = this.schedules.length;
      } catch (err) {
        this.$message.error('加载排班列表失败');
      } finally {
        this.loadingSchedule = false;
      }
    },
    openReserveDialog(row) {
      this.reserveDialog.form = {
        scheduleId: row.id,
        remark: ''
      };
      this.reserveDialog.schedule = { ...row };
      this.reserveDialog.visible = true;
    },
    async submitReserve() {
      this.reserveDialog.submitting = true;
      try {
        await appointmentApi.create({
          scheduleId: this.reserveDialog.form.scheduleId,
          remark: this.reserveDialog.form.remark
        });
        this.$message.success('预约成功');
        this.reserveDialog.visible = false;
        this.fetchSchedules();
        this.fetchMyAppointments();
      } catch (err) {
        const msg = err.response?.data?.message || '预约失败';
        this.$message.error(msg);
      } finally {
        this.reserveDialog.submitting = false;
      }
    },
    async fetchMyAppointments() {
      this.loadingMy = true;
      try {
        const { data } = await appointmentApi.pageMy({ pageNo: this.myPage.pageNo, pageSize: this.myPage.pageSize });
        this.myAppointments = data.data.records || [];
        this.myPage.total = data.data.total || 0;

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
        this.fetchSchedules();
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
    }
  }
};
</script>

<style scoped>
.page {
  padding: 24px;
  background: linear-gradient(135deg, #f7faff 0%, #eef4ff 100%);
  min-height: 100vh;
}

.stat-row {
  margin-bottom: 24px;
}

.stat-card {
  text-align: center;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #ffffff 0%, #f4f8ff 100%);
  border-radius: 18px;
  border: 1px solid #dbe7ff;
  box-shadow: 0 8px 24px rgba(11, 58, 130, 0.12);
  position: relative;
  overflow: hidden;
  padding: 26px 24px;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
}

.stat-card-available::before {
  background: linear-gradient(90deg, #2f6cff, #7fb0ff);
}

.stat-card-pending::before {
  background: linear-gradient(90deg, #5aa6ff, #9cc8ff);
}

.stat-card-completed::before {
  background: linear-gradient(90deg, #58a9ff, #86c5ff);
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 14px 34px rgba(11, 58, 130, 0.2);
  border-color: #2f6cff;
}

.stat-icon {
  width: 72px;
  height: 72px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(47, 108, 255, 0.12);
  border-radius: 22px;
  transition: all 0.3s ease;
}

.stat-card:hover .stat-icon {
  transform: scale(1.08);
}

.stat-label {
  font-size: 16px;
  color: #5a6b8f;
  font-weight: 600;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 40px;
  font-weight: 700;
  color: #0b3a82;
  margin-bottom: 4px;
  animation: countUp 0.8s ease-out;
}

@keyframes countUp {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.stat-sub {
  font-size: 14px;
  color: #8a9ab8;
}

.panel-card {
  margin-bottom: 20px;
  background: #ffffff;
  border-radius: 18px;
  border: 1px solid #dfe9ff;
  box-shadow: 0 8px 24px rgba(11, 58, 130, 0.08);
  transition: all 0.3s ease;
}

.panel-card:hover {
  box-shadow: 0 12px 28px rgba(11, 58, 130, 0.14);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 18px;
  padding-bottom: 16px;
  border-bottom: 1px dashed #dbe7ff;
}

.panel-title {
  font-size: 20px;
  font-weight: 700;
  color: #0b3a82;
  display: flex;
  align-items: center;
  gap: 10px;
}

.header-icon {
  flex-shrink: 0;
}

.panel-title::before {
  content: '';
  width: 4px;
  height: 22px;
  background: linear-gradient(180deg, #2f6cff, #0b3a82);
  border-radius: 2px;
}

.panel-actions {
  display: flex;
  gap: 12px;
}

.filter-bar {
  margin-bottom: 20px;
  padding: 18px 20px;
  background: linear-gradient(135deg, #f5f9ff 0%, #eaf2ff 100%);
  border-radius: 14px;
  border: 1px solid #dbe7ff;
}

.filter-form {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
}

.table-wrap {
  margin-bottom: 20px;
}

.data-table {
  --el-table-header-text-color: #0b3a82;
  --el-table-row-hover-bg: #f2f7ff;
  --el-table-border-color: #dfe9ff;
  border-radius: 14px;
  overflow: hidden;
}

.data-table th {
  background: linear-gradient(135deg, #f3f7ff 0%, #eaf2ff 100%);
  font-weight: 700;
}

.pagination {
  text-align: right;
  margin-top: 20px;
}

.el-button--primary {
  background: linear-gradient(135deg, #2f6cff 0%, #0b3a82 100%);
  border: none;
  border-radius: 10px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(47, 108, 255, 0.35);
}

.el-input__inner {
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

.dept-name {
  font-weight: 600;
  color: #0b3a82;
}

.doctor-name {
  font-weight: 600;
  color: #1f2d3d;
}

.slot-container {
  display: flex;
  align-items: center;
  gap: 4px;
}

.slot-total {
  font-size: 12px;
  color: #8a9ab8;
}
</style>
