<template>
  <div class="my-schedule">
    <el-card class="panel-card">
      <div class="card-header">
        <h3>
          <svg class="header-icon" viewBox="0 0 1024 1024" width="24" height="24">
            <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
            <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#409eff"/>
          </svg>
          我的排班管理
        </h3>
        <el-button type="primary" @click="openScheduleDialog(null)">新增排班</el-button>
      </div>
      <el-form :inline="true" :model="filters" style="margin-bottom: 16px">
        <el-form-item label="日期">
          <el-date-picker
            v-model="filters.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="yyyy-MM-dd"
            clearable
            @change="fetchSchedules"
          />
        </el-form-item>
        <el-form-item label="班次">
          <el-select v-model="filters.period" placeholder="全部" clearable @change="fetchSchedules">
            <el-option label="上午" value="MORNING" />
            <el-option label="下午" value="AFTERNOON" />
            <el-option label="晚上" value="EVENING" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="全部" clearable @change="fetchSchedules">
            <el-option label="开放" value="OPEN" />
            <el-option label="关闭" value="CLOSED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchSchedules">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table :data="schedules" v-loading="loading" style="width:100%">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="scheduleDate" label="日期" width="120" />
        <el-table-column prop="period" label="班次" width="100">
          <template #default="{ row }">
            <span v-if="row.period === 'MORNING'">上午</span>
            <span v-else-if="row.period === 'AFTERNOON'">下午</span>
            <span v-else-if="row.period === 'EVENING'">晚上</span>
            <span v-else>{{ row.period }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="120" />
        <el-table-column prop="endTime" label="结束时间" width="120" />
        <el-table-column prop="totalSlots" label="总号源" width="100" />
        <el-table-column prop="remainingSlots" label="剩余号源" width="100">
          <template #default="{ row }">
            <span :style="{ color: row.remainingSlots === 0 ? 'red' : 'green' }">
              {{ row.remainingSlots }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'OPEN' ? 'success' : 'info'">
              {{ row.status === 'OPEN' ? '开放' : '关闭' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="signDeadline" label="签到截止" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="mini" @click="openScheduleDialog(row)">编辑</el-button>
            <el-button
              size="mini"
              :type="row.status === 'OPEN' ? 'warning' : 'success'"
              @click="toggleStatus(row)"
            >
              {{ row.status === 'OPEN' ? '关闭' : '开启' }}
            </el-button>
            <el-button size="mini" type="danger" @click="deleteSchedule(row)">删除</el-button>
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
          @current-change="fetchSchedules"
        />
      </div>
    </el-card>

    <!-- 排班表单对话框 -->
    <el-dialog
      :title="scheduleForm.id ? '编辑排班' : '新增排班'"
      :visible.sync="scheduleDialogVisible"
      width="560px"
    >
      <el-form :model="scheduleForm" :rules="scheduleRules" ref="scheduleFormRef" label-width="100px">
        <el-form-item label="科室" prop="deptId">
          <el-input :value="deptName || `科室ID: ${currentDoctor?.deptId || ''}`" disabled />
        </el-form-item>
        <el-form-item label="日期" prop="scheduleDate">
          <el-date-picker
            v-model="scheduleForm.scheduleDate"
            type="date"
            placeholder="选择日期"
            value-format="yyyy-MM-dd"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="班次" prop="period">
          <el-select v-model="scheduleForm.period" placeholder="选择班次" style="width: 100%">
            <el-option label="上午" value="MORNING" />
            <el-option label="下午" value="AFTERNOON" />
            <el-option label="晚上" value="EVENING" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-picker
            v-model="scheduleForm.startTime"
            placeholder="选择时间"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-picker
            v-model="scheduleForm.endTime"
            placeholder="选择时间"
            value-format="HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="总号源" prop="totalSlots">
          <el-input-number v-model="scheduleForm.totalSlots" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="签到截止">
          <el-date-picker
            v-model="scheduleForm.signDeadline"
            type="datetime"
            placeholder="选择时间"
            value-format="yyyy-MM-ddTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="scheduleForm.status" style="width: 100%">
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
  </div>
</template>

<script>
import scheduleApi from '@/api/schedule';
import doctorApi from '@/api/doctor';
import deptApi from '@/api/dept';

export default {
  name: 'MySchedule',
  data() {
    return {
      currentDoctor: null,
      deptName: '',
      filters: {
        dateRange: [],
        period: null,
        status: null
      },
      schedules: [],
      loading: false,
      page: {
        pageNo: 1,
        pageSize: 10,
        total: 0
      },
      scheduleDialogVisible: false,
      scheduleSaving: false,
      scheduleForm: {
        id: null,
        doctorId: null,
        deptId: null,
        scheduleDate: null,
        period: null,
        startTime: null,
        endTime: null,
        totalSlots: 10,
        signDeadline: null,
        status: 'OPEN'
      },
      scheduleRules: {
        scheduleDate: [{ required: true, message: '请选择日期', trigger: 'change' }],
        period: [{ required: true, message: '请选择班次', trigger: 'change' }],
        totalSlots: [{ required: true, message: '请输入总号源', trigger: 'blur' }]
      }
    };
  },
  created() {
    this.loadCurrentDoctor();
  },
  methods: {

    async loadCurrentDoctor() {
      try {
        const { data } = await doctorApi.getCurrent();
        this.currentDoctor = data.data;
        this.scheduleForm.doctorId = this.currentDoctor.id;
        this.scheduleForm.deptId = this.currentDoctor.deptId;
        // 加载科室名称
        if (this.currentDoctor.deptId) {
          try {
            const deptRes = await deptApi.page({ pageNo: 1, pageSize: 1000 });
            const dept = deptRes.data.data?.records?.find(d => d.id === this.currentDoctor.deptId);
            if (dept) {
              this.deptName = dept.name;
            }
          } catch (_) {
            // ignore
          }
        }
        this.fetchSchedules();
      } catch (err) {
        this.$message.error('获取医生信息失败');
      }
    },
    async fetchSchedules() {
      if (!this.currentDoctor) return;
      this.loading = true;
      try {
        const params = {
          pageNo: this.page.pageNo,
          pageSize: this.page.pageSize,
          doctorId: this.currentDoctor.id
        };
        if (this.filters.dateRange && this.filters.dateRange.length === 2) {
          params.startDate = this.filters.dateRange[0];
          params.endDate = this.filters.dateRange[1];
        }
        if (this.filters.period) params.period = this.filters.period;
        if (this.filters.status) params.status = this.filters.status;
        const { data } = await scheduleApi.page(params);
        this.schedules = data.data.records || [];
        this.page.total = data.data.total || 0;
      } catch (err) {
        this.$message.error('加载排班列表失败');
      } finally {
        this.loading = false;
      }
    },
    openScheduleDialog(row) {
      if (row) {
        this.scheduleForm = {
          id: row.id,
          doctorId: this.currentDoctor.id,
          deptId: this.currentDoctor.deptId,
          scheduleDate: row.scheduleDate,
          period: row.period,
          startTime: row.startTime,
          endTime: row.endTime,
          totalSlots: row.totalSlots,
          signDeadline: row.signDeadline,
          status: row.status
        };
      } else {
        this.scheduleForm = {
          id: null,
          doctorId: this.currentDoctor.id,
          deptId: this.currentDoctor.deptId,
          scheduleDate: null,
          period: null,
          startTime: null,
          endTime: null,
          totalSlots: 10,
          signDeadline: null,
          status: 'OPEN'
        };
      }
      this.scheduleDialogVisible = true;
    },
    async saveSchedule() {
      this.$refs.scheduleFormRef.validate(async (valid) => {
        if (!valid) return;
        this.scheduleSaving = true;
        try {
          if (this.scheduleForm.id) {
            await scheduleApi.update(this.scheduleForm.id, this.scheduleForm);
            this.$message.success('更新成功');
          } else {
            await scheduleApi.create(this.scheduleForm);
            this.$message.success('创建成功');
          }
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
    async toggleStatus(row) {
      const newStatus = row.status === 'OPEN' ? 'CLOSED' : 'OPEN';
      try {
        await scheduleApi.changeStatus(row.id, newStatus);
        this.$message.success('操作成功');
        this.fetchSchedules();
      } catch (err) {
        const msg = err.response?.data?.message || '操作失败';
        this.$message.error(msg);
      }
    },
    async deleteSchedule(row) {
      try {
        await this.$confirm('确定要删除该排班吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        await scheduleApi.delete(row.id);
        this.$message.success('删除成功');
        this.fetchSchedules();
      } catch (err) {
        if (err !== 'cancel') {
          const msg = err.response?.data?.message || '删除失败';
          this.$message.error(msg);
        }
      }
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

.schedule-page {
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
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  color: #0b3a82;
  font-weight: 700;
  border-bottom: 2px solid #e2e8f0;
}

.data-table :deep(tr) {
  transition: all 0.3s ease;
}

.data-table :deep(tr:hover) {
  background-color: rgba(64, 158, 255, 0.05);
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.primary-btn {
  background: linear-gradient(135deg, #409eff 0%, #0b3a82 100%);
  border-color: #409eff;
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.primary-btn:hover,
.primary-btn:focus {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.el-button {
  border-radius: 8px;
  font-weight: 600;
  transition: all 0.3s ease;
}

.el-button:hover {
  transform: translateY(-2px);
}

.el-dialog {
  border-radius: 16px;
  overflow: hidden;
}

.el-dialog__header {
  background: linear-gradient(135deg, #409eff 0%, #0b3a82 100%);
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
