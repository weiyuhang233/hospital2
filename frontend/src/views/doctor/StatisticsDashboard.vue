<template>
  <div class="statistics-dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card class="stat-card stat-card-total">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="36" height="36">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e3f2fd"/>
              <path d="M682.7 298.7v512H341.3v-512h341.4z m-85.4 85.3H426.7v85.3h170.6v-85.3z m0 170.7H426.7v85.3h170.6v-85.3z m0 170.6H426.7v85.4h170.6v-85.4z" fill="#409eff"/>
            </svg>
          </div>
          <div class="stat-item">
            <div class="stat-label">今日总预约</div>
            <div class="stat-value">{{ statistics.todayTotal || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-pending">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="36" height="36">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#fdf6ec"/>
              <path d="M512 256c35.3 0 64 28.7 64 64v192h192c35.3 0 64 28.7 64 64s-28.7 64-64 64H576v192c0 35.3-28.7 64-64 64s-64-28.7-64-64V640H256c-35.3 0-64-28.7-64-64s28.7-64 64-64h192V320c0-35.3 28.7-64 64-64z" fill="#e6a23c"/>
            </svg>
          </div>
          <div class="stat-item">
            <div class="stat-label">今日待就诊</div>
            <div class="stat-value" style="color: #e6a23c">{{ statistics.todayPending || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-signed">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="36" height="36">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#f0f9eb"/>
              <path d="M436.2 739.8L187.3 490.9c-7.8-7.8-7.8-20.5 0-28.3l35.3-35.3c7.8-7.8 20.5-7.8 28.3 0l199.4 199.4 368.8-368.8c7.8-7.8 20.5-7.8 28.3 0l35.3 35.3c7.8 7.8 7.8 20.5 0 28.3L464.5 739.8c-7.8 7.8-20.5 7.8-28.3 0z" fill="#67c23a"/>
            </svg>
          </div>
          <div class="stat-item">
            <div class="stat-label">今日已签到</div>
            <div class="stat-value" style="color: #67c23a">{{ statistics.todaySignedIn || 0 }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card stat-card-completed">
          <div class="stat-icon">
            <svg viewBox="0 0 1024 1024" width="36" height="36">
              <path d="M512 938.7c-235.6 0-426.7-191-426.7-426.7S276.4 85.3 512 85.3s426.7 191.1 426.7 426.7-191.1 426.7-426.7 426.7z" fill="#e8f5e9"/>
              <path d="M512 85.3c235.6 0 426.7 191.1 426.7 426.7S747.6 938.7 512 938.7 85.3 747.6 85.3 512 276.4 85.3 512 85.3z m0 85.4c-188.5 0-341.3 152.8-341.3 341.3S323.5 853.3 512 853.3 853.3 700.5 853.3 512 700.5 170.7 512 170.7z" fill="#67c23a" opacity="0.5"/>
              <path d="M554.7 298.7v170.6h170.6v85.4H554.7v170.6h-85.4V554.7H298.7v-85.4h170.6V298.7h85.4z" fill="#67c23a"/>
            </svg>
          </div>
          <div class="stat-item">
            <div class="stat-label">今日已完成</div>
            <div class="stat-value" style="color: #67c23a">{{ statistics.todayCompleted || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-card>
          <div slot="header">
            <span>本周统计</span>
          </div>
          <div class="week-stat">
            <div class="week-item">
              <span class="week-label">本周总预约：</span>
              <span class="week-value">{{ statistics.weekTotal || 0 }}</span>
            </div>
            <div class="week-item">
              <span class="week-label">本周已完成：</span>
              <span class="week-value" style="color: #67C23A">{{ statistics.weekCompleted || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div slot="header">
            <span>本月统计</span>
          </div>
          <div class="week-stat">
            <div class="week-item">
              <span class="week-label">本月总预约：</span>
              <span class="week-value">{{ statistics.monthTotal || 0 }}</span>
            </div>
            <div class="week-item">
              <span class="week-label">本月已完成：</span>
              <span class="week-value" style="color: #67C23A">{{ statistics.monthCompleted || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <div slot="header">
            <span>今日取消</span>
          </div>
          <div class="week-stat">
            <div class="week-item">
              <span class="week-label">今日已取消：</span>
              <span class="week-value" style="color: #F56C6C">{{ statistics.todayCancelled || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- ECharts 图表（替换原进度条分布） -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>近 7 天预约趋势</span>
          </div>
          <div ref="lineChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span>今日状态分布</span>
          </div>
          <div ref="pieChart" style="height: 300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import appointmentApi from '@/api/appointment';
import * as echarts from 'echarts';
import statsApi from '@/api/stats';
import store from '@/store';

export default {
  name: 'StatisticsDashboard',
  data() {
    return {
      statistics: {},
      loading: false,
      lineChart: null,
      pieChart: null
    };
  },
  mounted() {
    this.fetchStatistics();
    window.addEventListener('resize', this.resizeCharts);
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.resizeCharts);
    if (this.lineChart) this.lineChart.dispose();
    if (this.pieChart) this.pieChart.dispose();
  },
  methods: {
    async fetchStatistics() {
      this.loading = true;
      try {
        const roles = store.getters['auth/profile']?.roles || [];
        const res = roles.includes('ADMIN') ? await statsApi.overall() : await statsApi.doctor();
        this.statistics = res.data.data || {};
        this.$nextTick(() => {
          this.initCharts();
          this.renderCharts();
        });
      } catch (err) {
        this.$message.error('加载统计数据失败');
      } finally {
        this.loading = false;
      }
    },
    initCharts() {
      if (!this.lineChart && this.$refs.lineChart) {
        this.lineChart = echarts.init(this.$refs.lineChart);
      }
      if (!this.pieChart && this.$refs.pieChart) {
        this.pieChart = echarts.init(this.$refs.pieChart);
      }
    },
    resizeCharts() {
      if (this.lineChart) this.lineChart.resize();
      if (this.pieChart) this.pieChart.resize();
    },
    renderCharts() {
      if (!this.lineChart || !this.pieChart) return;

      const trend = this.statistics.dailyTrend || [];
      this.lineChart.setOption({
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: trend.map((i) => i.date) },
        yAxis: { type: 'value' },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        series: [{ type: 'line', smooth: true, data: trend.map((i) => i.count) }]
      });

      const dist = this.statistics.statusDistribution || {};
      const pieData = Object.entries(dist).map(([k, v]) => ({ name: this.getStatusLabel(k), value: v }));
      this.pieChart.setOption({
        tooltip: { trigger: 'item' },
        legend: { top: '5%', left: 'center' },
        series: [
          {
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            data: pieData
          }
        ]
      });
    },
    getStatusLabel(status) {
      const map = {
        PENDING: '待就诊',
        SIGNED_IN: '已签到',
        COMPLETED: '已完成',
        CANCELLED: '已取消',
        EXPIRED: '已过期'
      };
      return map[status] || status;
    },
    getStatusColor(status) {
      const map = {
        PENDING: '#409EFF',
        SIGNED_IN: '#67C23A',
        COMPLETED: '#67C23A',
        CANCELLED: '#F56C6C',
        EXPIRED: '#909399'
      };
      return map[status] || '#409EFF';
    },
    getStatusPercentage(status) {
      if (!this.statistics.statusDistribution) return 0;
      const total = Object.values(this.statistics.statusDistribution).reduce((sum, val) => sum + val, 0);
      if (total === 0) return 0;
      return Math.round((this.statistics.statusDistribution[status] / total) * 100);
    },
    getPeriodLabel(period) {
      const map = {
        MORNING: '上午',
        AFTERNOON: '下午',
        EVENING: '晚上'
      };
      return map[period] || period;
    },
    getPeriodPercentage(period) {
      if (!this.statistics.periodDistribution) return 0;
      const total = Object.values(this.statistics.periodDistribution).reduce((sum, val) => sum + val, 0);
      if (total === 0) return 0;
      return Math.round((this.statistics.periodDistribution[period] / total) * 100);
    }
  }
};
</script>

<style scoped>
.statistics-dashboard {
  padding: 24px;
  background: linear-gradient(135deg, #f6f9ff 0%, #f3f5f9 100%);
  min-height: 100vh;
}

.stat-card {
  text-align: center;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.08);
  transition: all 0.3s ease;
  background: linear-gradient(135deg, #ffffff 0%, #f7f9fc 100%);
  position: relative;
  overflow: hidden;
  padding: 24px;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
}

.stat-card-total::before {
  background: linear-gradient(90deg, #409eff, #66b1ff);
}

.stat-card-pending::before {
  background: linear-gradient(90deg, #e6a23c, #ebb563);
}

.stat-card-signed::before {
  background: linear-gradient(90deg, #67c23a, #85ce61);
}

.stat-card-completed::before {
  background: linear-gradient(90deg, #67c23a, #85ce61);
}

.stat-card:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 30px rgba(11, 58, 130, 0.15);
}

.stat-icon {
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

.stat-card:hover .stat-icon {
  transform: scale(1.1) rotate(5deg);
}

.stat-item {
  padding: 20px;
}

.stat-label {
  font-size: 15px;
  color: #64748b;
  margin-bottom: 12px;
  font-weight: 600;
}

.stat-value {
  font-size: 36px;
  font-weight: 800;
  color: #0b3a82;
}

.week-stat {
  padding: 20px;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.08);
  background: linear-gradient(135deg, #ffffff 0%, #f7f9fc 100%);
  transition: all 0.3s ease;
}

.week-stat:hover {
  box-shadow: 0 12px 30px rgba(11, 58, 130, 0.15);
}

.week-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.week-item:hover {
  background-color: rgba(64, 158, 255, 0.05);
}

.week-label {
  font-size: 15px;
  color: #64748b;
  font-weight: 600;
}

.week-value {
  font-size: 24px;
  font-weight: 700;
  color: #0b3a82;
}

.chart-container {
  min-height: 240px;
  padding: 24px;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.08);
  background: linear-gradient(135deg, #ffffff 0%, #f7f9fc 100%);
}

.empty-chart {
  text-align: center;
  color: #909399;
  padding: 80px 0;
  font-size: 16px;
}

.status-chart,
.period-chart {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 20px;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(11, 58, 130, 0.08);
  background: linear-gradient(135deg, #ffffff 0%, #f7f9fc 100%);
}

.status-item,
.period-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
}

.status-item:hover,
.period-item:hover {
  background-color: rgba(64, 158, 255, 0.05);
}

.status-label,
.period-label {
  width: 100px;
  font-size: 15px;
  color: #64748b;
  font-weight: 600;
}
.status-bar,
.period-bar {
  flex: 1;
  height: 16px;
  background: #f0f0f0;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.05);
}
.status-fill,
.period-fill {
  height: 100%;
  border-radius: 8px;
  transition: width 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
.status-count,
.period-count {
  width: 60px;
  text-align: right;
  font-size: 15px;
  font-weight: 700;
  color: #0b3a82;
}
</style>
