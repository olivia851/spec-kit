<template>
  <div class="dashboard-evaluation">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">系统评价仪表板</h2>
      <div class="page-actions">
        <el-select v-model="selectedSystem" placeholder="选择系统" clearable style="margin-right: 10px;">
          <el-option
            v-for="system in systemList"
            :key="system.id"
            :label="system.name"
            :value="system.id"
          />
        </el-select>
        <el-select v-model="selectedPeriod" placeholder="选择周期" clearable style="margin-right: 10px;">
          <el-option label="2024年Q1" value="2024-Q1" />
          <el-option label="2024年Q2" value="2024-Q2" />
          <el-option label="2024年Q3" value="2024-Q3" />
          <el-option label="2024年Q4" value="2024-Q4" />
        </el-select>
        <el-button type="primary" icon="el-icon-refresh" @click="refreshData">刷新数据</el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-icon safety">
              <i class="el-icon-shield"></i>
            </div>
            <div class="stat-card-info">
              <div class="stat-card-title">安全维度</div>
              <div class="stat-card-value">{{ safetyScore.toFixed(1) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-icon stability">
              <i class="el-icon-medal"></i>
            </div>
            <div class="stat-card-info">
              <div class="stat-card-title">稳定维度</div>
              <div class="stat-card-value">{{ stabilityScore.toFixed(1) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-icon usability">
              <i class="el-icon-thumb"></i>
            </div>
            <div class="stat-card-info">
              <div class="stat-card-title">实用维度</div>
              <div class="stat-card-value">{{ usabilityScore.toFixed(1) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-icon overall">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-card-info">
              <div class="stat-card-title">综合得分</div>
              <div class="stat-card-value">{{ overallScore.toFixed(1) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 雷达图 -->
    <el-card shadow="hover" class="chart-card">
      <div slot="header">
        <span>系统评价雷达图</span>
      </div>
      <div class="chart-container">
        <div ref="radarChart" style="width: 100%; height: 500px;"></div>
      </div>
    </el-card>

    <!-- 指标明细表格 -->
    <el-card shadow="hover" class="table-card">
      <div slot="header">
        <span>指标明细</span>
        <el-button type="primary" size="small" icon="el-icon-refresh" @click="fetchIndicatorDetails" style="float: right;">刷新</el-button>
      </div>
      <el-table
        :data="indicatorDetails"
        :loading="tableLoading"
        border
        stripe
        height="400px"
      >
        <el-table-column prop="dimension" label="评价维度" width="100" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="getDimensionTagType(row.dimension)">
              {{ formatDimension(row.dimension) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="indicatorName" label="指标名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="actualValue" label="实际值" width="100" align="center" />
        <el-table-column prop="normalizedScore" label="归一化得分" width="100" align="center" />
        <el-table-column prop="weight" label="权重" width="80" align="center" />
        <el-table-column prop="weightedScore" label="加权得分" width="100" align="center" />
        <el-table-column prop="score" label="维度得分" width="100" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="getScoreTagType(row.score)">
              {{ row.score.toFixed(1) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'DashboardEvaluation',
  data() {
    return {
      // 选择器
      selectedSystem: '',
      selectedPeriod: '2024-Q3',
      
      // 系统列表
      systemList: [
        { id: 1, name: '核心交易系统' },
        { id: 2, name: '风控管理系统' },
        { id: 3, name: '数据分析平台' }
      ],
      
      // 统计数据
      safetyScore: 85.6,
      stabilityScore: 92.3,
      usabilityScore: 78.9,
      overallScore: 85.6,
      
      // 雷达图数据
      radarChart: null,
      
      // 指标明细
      indicatorDetails: [],
      
      // 加载状态
      tableLoading: false
    }
  },
  mounted() {
    this.$nextTick(() => {
      this.initChart()
    })
    this.fetchIndicatorDetails()
  },
  beforeDestroy() {
    if (this.radarChart) {
      this.radarChart.dispose()
      this.radarChart = null
    }
  },
  methods: {
    // 初始化图表
    initChart() {
      const chartDom = this.$refs.radarChart
      if (!chartDom) return
      
      this.radarChart = echarts.init(chartDom)
      this.updateChart()
    },
    
    // 更新图表
    updateChart() {
      if (!this.radarChart) return
      
      const option = {
        title: {
          text: '系统评价指标雷达图',
          left: 'center',
          textStyle: {
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          data: ['当前系统', '行业平均'],
          bottom: 10
        },
        radar: {
          indicator: [
            { name: '安全维度', max: 100 },
            { name: '稳定维度', max: 100 },
            { name: '实用维度', max: 100 },
            { name: '好用维度', max: 100 },
            { name: '智能维度', max: 100 }
          ],
          center: ['50%', '50%'],
          radius: '60%'
        },
        series: [{
          type: 'radar',
          data: [
            {
              value: [85.6, 92.3, 78.9, 88.4, 79.2],
              name: '当前系统',
              areaStyle: {
                opacity: 0.3
              }
            },
            {
              value: [75.2, 80.1, 72.5, 76.8, 70.3],
              name: '行业平均',
              areaStyle: {
                opacity: 0.3
              }
            }
          ]
        }]
      }
      
      this.radarChart.setOption(option)
    },
    
    // 获取指标明细
    fetchIndicatorDetails() {
      this.tableLoading = true
      
      // 模拟数据
      setTimeout(() => {
        this.indicatorDetails = [
          {
            dimension: 'SAFETY',
            indicatorName: '安全事件响应时间',
            actualValue: '15分钟',
            normalizedScore: 92.5,
            weight: 1.0,
            weightedScore: 92.5,
            score: 85.6
          },
          {
            dimension: 'STABILITY',
            indicatorName: '系统可用率',
            actualValue: '99.95%',
            normalizedScore: 95.0,
            weight: 1.0,
            weightedScore: 95.0,
            score: 92.3
          },
          {
            dimension: 'PRACTICALITY',
            indicatorName: '功能完整性',
            actualValue: '85%',
            normalizedScore: 78.9,
            weight: 1.0,
            weightedScore: 78.9,
            score: 78.9
          }
        ]
        this.tableLoading = false
      }, 500)
    },
    
    // 刷新数据
    refreshData() {
      this.updateChart()
      this.fetchIndicatorDetails()
      this.$message.success('数据已刷新')
    },
    
    // 格式化维度
    formatDimension(dimension) {
      const dimensionMap = {
        'SAFETY': '安全',
        'STABILITY': '稳定',
        'PRACTICALITY': '实用',
        'USABILITY': '好用',
        'INTELLIGENCE': '智能'
      }
      return dimensionMap[dimension] || dimension
    },
    
    // 获取维度标签类型
    getDimensionTagType(dimension) {
      const typeMap = {
        'SAFETY': 'danger',
        'STABILITY': 'success',
        'PRACTICALITY': 'primary',
        'USABILITY': 'warning',
        'INTELLIGENCE': 'info'
      }
      return typeMap[dimension] || 'info'
    },
    
    // 获取得分标签类型
    getScoreTagType(score) {
      if (score >= 90) return 'success'
      if (score >= 80) return 'primary'
      if (score >= 60) return 'warning'
      return 'danger'
    }
  }
}
</script>

<style scoped>
.dashboard-evaluation {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 24px;
  font-weight: 500;
  color: #303133;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  height: 100%;
}

.stat-card-content {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-card-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: #fff;
}

.stat-card-icon.safety {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-card-icon.stability {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-card-icon.usability {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-card-icon.overall {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-card-info {
  flex: 1;
}

.stat-card-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.stat-card-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-container {
  padding: 20px;
}

.table-card {
  margin-bottom: 20px;
}
</style>
