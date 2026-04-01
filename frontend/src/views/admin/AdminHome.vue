<template>
  <div class="page admin-home">
    <el-row :gutter="16" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card class="kpi kpi-appointments" shadow="never">
          <div class="kpi-icon">
            <svg viewBox="0 0 1024 1024" width="48" height="48">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#409eff"/>
            </svg>
          </div>
          <div class="kpi-title">预约总数</div>
          <div class="kpi-value">{{ totalAll || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="kpi kpi-pending" shadow="never">
          <div class="kpi-icon">
            <svg viewBox="0 0 1024 1024" width="48" height="48">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e8f4ff"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#409eff"/>
            </svg>
          </div>
          <div class="kpi-title">待就诊总数</div>
          <div class="kpi-value" style="color:#409eff">{{ (stats.overallStatusDistribution && stats.overallStatusDistribution.PENDING) || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="kpi kpi-signed" shadow="never">
          <div class="kpi-icon">
            <svg viewBox="0 0 1024 1024" width="48" height="48">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#fdf6ec"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#e6a23c"/>
            </svg>
          </div>
          <div class="kpi-title">已签到总数</div>
          <div class="kpi-value" style="color:#e6a23c">{{ stats.todaySignedIn || 0 }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="kpi kpi-completed" shadow="never">
          <div class="kpi-icon">
            <svg viewBox="0 0 1024 1024" width="48" height="48">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f0f9eb"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#67c23a"/>
            </svg>
          </div>
          <div class="kpi-title">已完成总数</div>
          <div class="kpi-value" style="color:#67c23a">{{ stats.todayCompleted || 0 }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-bottom: 20px">
      <el-col :span="24">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header" slot="header">
            <div class="panel-title">
              <svg class="header-icon" viewBox="0 0 1024 1024" width="24" height="24">
                <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
                <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#409eff"/>
              </svg>
              快捷入口
            </div>
          </div>
          <div class="quick-grid">
            <div class="quick-item">
              <el-button type="primary" plain @click="$router.push('/admin/manage')">
                <svg class="quick-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
                  <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#409eff"/>
                </svg>
                后台管理
              </el-button>
            </div>
            <div class="quick-item">
              <el-button type="success" plain @click="$router.push('/admin/manage')">
                <svg class="quick-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f0f9eb"/>
                  <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#67c23a"/>
                </svg>
                预约管理
              </el-button>
            </div>
            <div class="quick-item">
              <el-button type="warning" plain @click="$router.push('/admin/manage')">
                <svg class="quick-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#fdf6ec"/>
                  <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#e6a23c"/>
                </svg>
                科室管理
              </el-button>
            </div>
            <div class="quick-item">
              <el-button type="info" plain @click="$router.push('/admin/manage')">
                <svg class="quick-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f4f4f5"/>
                  <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#909399"/>
                </svg>
                医生管理
              </el-button>
            </div>
            <div class="quick-item">
              <el-button type="danger" plain @click="$router.push('/admin/manage')">
                <svg class="quick-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#fef0f0"/>
                  <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#f56c6c"/>
                </svg>
                排班管理
              </el-button>
            </div>
            <div class="quick-item">
              <el-button type="primary" plain @click="$router.push('/admin/drugs')">
                <svg class="quick-icon" viewBox="0 0 1024 1024" width="20" height="20">
                  <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
                  <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#409eff"/>
                </svg>
                药品管理
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-bottom: 16px">
      <el-col :span="24">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header" slot="header">
            <div class="panel-title">筛选条件</div>
          </div>
          <el-form :inline="true" :model="filters" size="small">
            <el-form-item label="时间范围">
              <el-select v-model="filters.rangeType" style="width: 160px" @change="onRangeTypeChange">
                <el-option label="近7天" value="7d" />
                <el-option label="近30天" value="30d" />
                <el-option label="自定义" value="custom" />
              </el-select>
            </el-form-item>
            <el-form-item v-if="filters.rangeType === 'custom'" label="日期范围">
              <el-date-picker
                v-model="filters.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd"
                clearable
              />
            </el-form-item>
            <el-form-item label="Top数量">
              <el-input-number v-model="filters.limit" :min="1" :max="50" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="load">查询</el-button>
              <el-button @click="resetFilters">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header" slot="header">
            <div class="panel-title">预约趋势</div>
          </div>
          <div ref="lineChart" style="height: 320px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header" slot="header">
            <div class="panel-title">总状态分布</div>
          </div>
          <div ref="pieChart" style="height: 320px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header" slot="header">
            <div class="panel-title">医生预约量 Top</div>
          </div>
          <el-table :data="stats.topDoctors || []" size="mini" stripe style="width: 100%">
            <el-table-column type="index" label="#" width="60" />
            <el-table-column prop="name" label="医生" />
            <el-table-column prop="count" label="数量" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card class="panel-card" shadow="never">
          <div class="panel-header" slot="header">
            <div class="panel-title">科室预约量 Top</div>
          </div>
          <el-table :data="stats.topDepts || []" size="mini" stripe style="width: 100%">
            <el-table-column type="index" label="#" width="60" />
            <el-table-column prop="name" label="科室" />
            <el-table-column prop="count" label="数量" width="100" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import statsApi from '@/api/stats';

const defaultFilters = () => ({
  rangeType: '7d',
  dateRange: [],
  limit: 10
});

export default {
  name: 'AdminHome',
  computed: {
    totalAll() {
      const dist = this.stats && this.stats.overallStatusDistribution ? this.stats.overallStatusDistribution : {};
      return Object.values(dist).reduce((sum, v) => sum + Number(v || 0), 0);
    }
  },
  data() {
    return {
      stats: {},
      filters: defaultFilters(),
      line: null,
      pie: null
    };
  },
  mounted() {
    this.initCharts();
    this.load();
    window.addEventListener('resize', this.resize);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resize);
    this.line && this.line.dispose();
    this.pie && this.pie.dispose();
  },
  methods: {
    initCharts() {
      this.line = echarts.init(this.$refs.lineChart);
      this.pie = echarts.init(this.$refs.pieChart);
    },
    resize() {
      this.line && this.line.resize();
      this.pie && this.pie.resize();
    },
    async load() {
      try {
        const params = {
          rangeType: this.filters.rangeType,
          limit: this.filters.limit
        };
        if (this.filters.rangeType === 'custom' && this.filters.dateRange && this.filters.dateRange.length === 2) {
          params.startDate = this.filters.dateRange[0];
          params.endDate = this.filters.dateRange[1];
        }
        const res = await statsApi.adminDashboard(params);
        this.stats = res.data.data || {};
        this.renderCharts();
      } catch (_) {
        this.$message.error('加载统计失败');
      }
    },
    onRangeTypeChange(val) {
      if (val !== 'custom') {
        this.filters.dateRange = [];
        this.load();
      }
    },
    resetFilters() {
      this.filters = defaultFilters();
      this.load();
    },
    renderCharts() {
      const trend = this.stats.dailyTrend || [];
      this.line.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: trend.map((i) => i.date) },
        yAxis: { type: 'value' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        series: [{ type: 'line', smooth: true, data: trend.map((i) => i.count) }]
      });
      const dist = this.stats.overallStatusDistribution || {};
      const labelMap = {
        PENDING: '待就诊',
        SIGNED_IN: '已签到',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      const pieData = Object.entries(dist).map(([k, v]) => ({ name: labelMap[k] || k, value: v }));
      this.pie.setOption({
        tooltip: { trigger: 'item' },
        legend: { top: '5%', left: 'center' },
        series: [{ type: 'pie', radius: ['40%', '70%'], data: pieData }]
      });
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

.kpi {
  text-align: center;
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  border-radius: 16px;
  padding: 28px 24px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.kpi::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
}

.kpi-appointments::before {
  background: linear-gradient(90deg, #409eff, #66b1ff);
}

.kpi-pending::before {
  background: linear-gradient(90deg, #409eff, #66b1ff);
}

.kpi-signed::before {
  background: linear-gradient(90deg, #e6a23c, #ebb563);
}

.kpi-completed::before {
  background: linear-gradient(90deg, #67c23a, #85ce61);
}

.kpi:hover {
  transform: translateY(-6px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
}

.kpi-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 50%;
  transition: all 0.3s ease;
}

.kpi:hover .kpi-icon {
  transform: scale(1.1) rotate(5deg);
}

.kpi-title {
  font-size: 15px;
  color: #606266;
  margin-bottom: 12px;
  font-weight: 600;
}

.kpi-value {
  font-size: 36px;
  font-weight: 700;
  color: #1f2d3d;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 20px;
  margin-top: 24px;
}

.quick-item {
  display: flex;
  justify-content: center;
}

.quick-grid .el-button {
  border-radius: 12px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 6px 14px rgba(64, 158, 255, 0.18);
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 24px;
}

.quick-grid .el-button:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 24px rgba(64, 158, 255, 0.25);
}

.quick-icon {
  flex-shrink: 0;
}

.panel-card {
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  background: #ffffff;
}

.panel-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 24px 0;
}

.panel-title {
  font-size: 20px;
  font-weight: 700;
  color: #1f2d3d;
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  flex-shrink: 0;
}
</style>
