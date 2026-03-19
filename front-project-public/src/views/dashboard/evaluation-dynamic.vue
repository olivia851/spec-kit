<template>
  <div class="dashboard-evaluation">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2 class="page-title">系统评价仪表板</h2>
      <div class="page-actions">
        <el-select v-model="selectedSystem" placeholder="选择系统" clearable style="margin-right: 10px;" :loading="systemLoading">
          <el-option
            v-for="system in systemList"
            :key="system.id"
            :label="system.name"
            :value="system.id"
          />
        </el-select>
        <el-select v-model="selectedPeriod" placeholder="选择周期" clearable style="margin-right: 10px;" :loading="periodLoading">
          <el-option
            v-for="period in periodOptions"
            :key="period.value"
            :label="period.label"
            :value="period.value"
          />
        </el-select>
        <el-button type="primary" icon="el-icon-refresh" @click="refreshData" :loading="loading">刷新数据</el-button>
      </div>
    </div>

    <!-- 加载状态 -->
    <el-row v-if="loading" class="loading-row">
      <el-col :span="24">
        <el-skeleton :rows="5" animated />
      </el-col>
    </el-row>

    <!-- 统计卡片 -->
    <el-row v-else :gutter="20" class="stat-cards">
      <el-col v-for="dimension in dimensionScores" :key="dimension.code" :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-card-content">
            <div class="stat-card-icon" :class="dimension.code.toLowerCase()">
              <i :class="dimension.icon || 'el-icon-data-line'"></i>
            </div>
            <div class="stat-card-info">
              <div class="stat-card-title">{{ dimension.name }}</div>
              <div class="stat-card-value">{{ (dimension.score || 0).toFixed(1) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 雷达图 -->
    <el-card shadow="hover" class="chart-card">
      <div slot="header">
        <span>系统评价雷达图</span>
        <el-tag v-if="selectedSystem" type="success" style="float: right;">
          {{ getSystemName(selectedSystem) }}
        </el-tag>
        <el-tag v-if="selectedPeriod" type="info" style="float: right; margin-right: 10px;">
          {{ selectedPeriod }}
        </el-tag>
      </div>
      <div class="chart-container">
        <div v-if="radarLoading" class="chart-loading">
          <i class="el-icon-loading"></i>
          正在加载雷达图数据...
        </div>
        <div v-else ref="radarChart" style="width: 100%; height: 500px;"></div>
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
        <el-table-column prop="dimension" label="评价维度" width="120" align="center">
          <template slot-scope="{ row }">
            <el-tag :type="getDimensionTagType(row.dimension)">
              {{ formatDimension(row.dimension) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="indicatorName" label="指标名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="actualValue" label="实际值" width="120" align="center" />
        <el-table-column prop="normalizedScore" label="归一化得分" width="120" align="center">
          <template slot-scope="{ row }">
            {{ row.normalizedScore.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column prop="weight" label="权重" width="100" align="center">
          <template slot-scope="{ row }">
            {{ (row.weight * 100).toFixed(1) }}%
          </template>
        </el-table-column>
        <el-table-column prop="score" label="维度得分" width="120" align="center">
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
import { systemApi, dashboardApi, dimensionApi } from '@/api/evaluation'

export default {
  name: 'DashboardEvaluationDynamic',
  data() {
    return {
      // 选择器
      selectedSystem: '',
      selectedPeriod: '',
      
      // 加载状态
      loading: false,
      radarLoading: false,
      systemLoading: false,
      periodLoading: false,
      tableLoading: false,
      
      // 数据
      systemList: [],
      periodOptions: [],
      dimensionScores: [],
      indicatorDetails: [],
      radarData: {},
      
      // 雷达图
      radarChart: null,
      
      // 维度配置
      dimensionConfigs: []
    }
  },
  computed: {
    // 计算综合得分
    overallScore() {
      if (!this.dimensionScores || this.dimensionScores.length === 0) return 0
      const total = this.dimensionScores.reduce((sum, dim) => sum + (dim.score || 0), 0)
      return total / this.dimensionScores.length
    }
  },
  watch: {
    selectedSystem() {
      this.loadDashboardData()
    },
    selectedPeriod() {
      this.loadDashboardData()
    }
  },
  async created() {
    await this.loadInitialData()
    this.$nextTick(() => {
      this.initChart()
    })
  },
  beforeDestroy() {
    if (this.radarChart) {
      this.radarChart.dispose()
      this.radarChart = null
    }
  },
  methods: {
    // 加载初始数据
    async loadInitialData() {
      this.loading = true
      try {
        await Promise.all([
          this.loadSystems(),
          this.loadPeriods(),
          this.loadDimensions()
        ])
      } catch (error) {
        console.error('加载初始数据失败:', error)
        this.$message.error('加载初始数据失败')
      } finally {
        this.loading = false
      }
    },
    
    // 加载系统列表
    async loadSystems() {
      this.systemLoading = true
      try {
        const response = await systemApi.getSystemList({ page: 1, pageSize: 100 })
        this.systemList = response.data.list || []
      } catch (error) {
        console.error('加载系统列表失败:', error)
        this.$message.error('加载系统列表失败')
      } finally {
        this.systemLoading = false
      }
    },
    
    // 加载周期选项
    async loadPeriods() {
      this.periodLoading = true
      try {
        // 模拟周期选项，实际应从后端API获取
        // TODO: 创建后端API获取可用周期
        this.periodOptions = [
          { label: '2024年Q1', value: '2024-Q1' },
          { label: '2024年Q2', value: '2024-Q2' },
          { label: '2024年Q3', value: '2024-Q3' },
          { label: '2024年Q4', value: '2024-Q4' },
          { label: '2025年Q1', value: '2025-Q1' }
        ]
      } catch (error) {
        console.error('加载周期选项失败:', error)
      } finally {
        this.periodLoading = false
      }
    },
    
    // 加载维度配置
    async loadDimensions() {
      try {
        const response = await dimensionApi.getAllDimensions({ status: 'ACTIVE' })
        this.dimensionConfigs = response.data || []
        
        // 初始化维度得分数组
        this.dimensionScores = this.dimensionConfigs.map(config => ({
          code: config.dimensionCode,
          name: config.dimensionName,
          score: 0,
          weight: config.weight || 0.2,
          icon: this.getDimensionIcon(config.dimensionCode)
        }))
      } catch (error) {
        console.error('加载维度配置失败:', error)
        this.$message.error('加载维度配置失败')
      }
    },
    
    // 加载仪表板数据
    async loadDashboardData() {
      if (!this.selectedSystem || !this.selectedPeriod) return
      
      this.radarLoading = true
      this.tableLoading = true
      
      try {
        const params = {
          systemId: this.selectedSystem,
          period: this.selectedPeriod
        }
        
        const response = await dashboardApi.getDashboardData(params)
        const data = response.data
        
        // 更新维度得分
        if (data.dimensionScores) {
          this.dimensionScores = this.dimensionConfigs.map(config => {
            const scoreData = data.dimensionScores.find(ds => ds.dimensionCode === config.dimensionCode)
            return {
              code: config.dimensionCode,
              name: config.dimensionName,
              score: scoreData ? scoreData.score : 0,
              weight: config.weight || 0.2,
              icon: this.getDimensionIcon(config.dimensionCode)
            }
          })
        }
        
        // 更新雷达图
        if (data.radarData) {
          this.updateRadarChart(data.radarData)
        }
        
        // 更新指标明细
        if (data.indicators) {
          this.indicatorDetails = data.indicators
        }
      } catch (error) {
        console.error('加载仪表板数据失败:', error)
        this.$message.error('加载仪表板数据失败')
      } finally {
        this.radarLoading = false
        this.tableLoading = false
      }
    },
    
    // 初始化雷达图
    initChart() {
      const chartDom = this.$refs.radarChart
      if (!chartDom) return
      
      this.radarChart = echarts.init(chartDom)
      
      // 初始空图表
      const option = {
        title: {
          text: '请选择系统和周期',
          left: 'center',
          top: 'middle',
          textStyle: {
            fontSize: 16,
            color: '#909399'
          }
        }
      }
      this.radarChart.setOption(option)
    },
    
    // 更新雷达图
    updateRadarChart(radarData) {
      if (!this.radarChart || !radarData) return
      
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
          data: radarData.series ? radarData.series.map(s => s.name) : [],
          bottom: 10
        },
        radar: {
          indicator: this.dimensionConfigs.map(config => ({
            name: config.dimensionName,
            max: 100
          })),
          center: ['50%', '50%'],
          radius: '60%'
        },
        series: [{
          type: 'radar',
          data: radarData.series || []
        }]
      }
      
      this.radarChart.setOption(option, true)
    },
    
    // 刷新数据
    refreshData() {
      this.loadDashboardData()
      this.$message.success('数据已刷新')
    },
    
    // 获取系统名称
    getSystemName(systemId) {
      const system = this.systemList.find(s => s.id === systemId)
      return system ? system.name : ''
    },
    
    // 获取维度图标
    getDimensionIcon(dimensionCode) {
      const iconMap = {
        'SAFETY': 'el-icon-shield',
        'STABILITY': 'el-icon-medal',
        'PRACTICALITY': 'el-icon-thumb',
        'USABILITY': 'el-icon-user',
        'INTELLIGENCE': 'el-icon-cpu'
      }
      return iconMap[dimensionCode] || 'el-icon-data-line'
    },
    
    // 格式化维度
    formatDimension(dimension) {
      const config = this.dimensionConfigs.find(c => c.dimensionCode === dimension)
      return config ? config.dimensionName : dimension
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
    },
    
    // 获取指标明细（模拟）
    fetchIndicatorDetails() {
      this.tableLoading = true
      
      // 模拟API调用延迟
      setTimeout(() => {
        // 实际应该调用API获取数据
        // this.loadDashboardData() 已经加载了明细数据
        this.tableLoading = false
      }, 300)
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

.loading-row {
  margin-bottom: 20px;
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

.stat-card-icon.practicality {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-card-icon.usability {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-card-icon.intelligence {
  background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);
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

.chart-loading {
  text-align: center;
  padding: 60px;
  color: #909399;
}

.chart-loading i {
  font-size: 32px;
  margin-bottom: 10px;
  display: block;
}

.table-card {
  margin-bottom: 20px;
}

@media (max-width: 768px) {
  .stat-cards {
    margin-bottom: 10px;
  }
  
  .stat-card-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
  }
  
  .stat-card-value {
    font-size: 20px;
  }
}
</style>
