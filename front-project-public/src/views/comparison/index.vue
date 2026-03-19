<template>
  <div class="app-container">
    <!-- 筛选栏 -->
    <el-card class="filter-card">
      <el-form :inline="true" :model="filterForm" class="filter-form">
        <el-form-item label="对比系统">
          <el-select
            v-model="filterForm.systemIds"
            multiple
            placeholder="请选择系统（最多5个）"
            style="width: 400px"
            :multiple-limit="5"
            clearable
            filterable
          >
            <el-option
              v-for="system in systemList"
              :key="system.id"
              :label="system.systemName"
              :value="system.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="对比周期">
          <el-date-picker
            v-model="filterForm.period"
            type="month"
            placeholder="选择周期"
            format="yyyy-MM"
            value-format="yyyy-MM"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleCompare" :disabled="filterForm.systemIds.length < 2">
            开始对比
          </el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 对比结果 -->
    <template v-if="comparisonResult">
      <!-- 雷达图对比 -->
      <el-card class="chart-card">
        <div slot="header" class="clearfix">
          <span>多系统雷达图对比</span>
          <el-button style="float: right; padding: 3px 0" type="text" icon="el-icon-refresh" @click="handleCompare">刷新</el-button>
        </div>
        <radar-chart
          v-if="radarData.length > 0"
          :data="radarData"
          :dimensions="dimensions"
          title="系统对比分析"
          style="height: 500px"
        />
        <div v-else class="empty-container">
          <i class="el-icon-data-analysis" />
          <span>请选择至少两个系统进行对比</span>
        </div>
      </el-card>

      <!-- 对比表格 -->
      <el-card class="table-card">
        <div slot="header" class="clearfix">
          <span>对比详情</span>
          <el-button style="float: right; padding: 3px 0" type="text" icon="el-icon-download" @click="handleExport">导出Excel</el-button>
        </div>
        <el-table :data="tableData" border stripe style="width: 100%">
          <el-table-column prop="rank" label="排名" width="80" align="center">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.rank === 1" type="success">{{ scope.row.rank }}</el-tag>
              <el-tag v-else-if="scope.row.rank === 2" type="warning">{{ scope.row.rank }}</el-tag>
              <el-tag v-else-if="scope.row.rank === 3" type="danger">{{ scope.row.rank }}</el-tag>
              <span v-else>{{ scope.row.rank }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="systemName" label="系统名称" min-width="150" />
          <el-table-column prop="totalScore" label="综合得分" width="120" align="center">
            <template slot-scope="scope">
              <el-progress :percentage="scope.row.totalScore" :color="getScoreColor(scope.row.totalScore)" />
            </template>
          </el-table-column>
          <el-table-column v-for="dim in dimensions" :key="dim" :label="getDimensionName(dim)" width="120" align="center">
            <template slot-scope="scope">
              <el-tag size="small" :type="getDimensionScoreType(scope.row.dimensionScores[dim])">
                {{ scope.row.dimensionScores[dim] ? scope.row.dimensionScores[dim].toFixed(2) : '-' }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 维度平均分 -->
      <el-card class="average-card">
        <div slot="header" class="clearfix">
          <span>维度平均分</span>
        </div>
        <el-row :gutter="20">
          <el-col v-for="(score, dim) in comparisonResult.averageDimensionScores" :key="dim" :span="4">
            <div class="dimension-score">
              <div class="score-value">{{ score.toFixed(2) }}</div>
              <div class="score-label">{{ getDimensionName(dim) }}</div>
            </div>
          </el-col>
        </el-row>
      </el-card>
    </template>

    <!-- 空状态 -->
    <el-card v-else class="empty-card">
      <div class="empty-container">
        <i class="el-icon-data-analysis" />
        <span>请选择2-5个系统进行对比分析</span>
      </div>
    </el-card>
  </div>
</template>

<script>
import { compareSystems } from '@/api/comparison'
import { getSystemList } from '@/api/system'
import RadarChart from '@/components/RadarChart'

export default {
  name: 'Comparison',
  components: {
    RadarChart
  },
  data() {
    return {
      loading: false,
      systemList: [],
      filterForm: {
        systemIds: [],
        period: ''
      },
      comparisonResult: null,
      radarData: [],
      dimensions: []
    }
  },
  computed: {
    tableData() {
      if (!this.comparisonResult || !this.comparisonResult.systemDataList) {
        return []
      }
      return this.comparisonResult.systemDataList
    }
  },
  created() {
    this.loadSystemList()
    // 默认选择当前月份
    this.filterForm.period = new Date().toISOString().slice(0, 7)
  },
  methods: {
    async loadSystemList() {
      try {
        const res = await getSystemList({ page: 1, size: 999 })
        if (res.code === 200) {
          this.systemList = res.data.content || []
        }
      } catch (error) {
        this.$message.error('加载系统列表失败')
      }
    },
    async handleCompare() {
      if (this.filterForm.systemIds.length < 2) {
        this.$message.warning('请选择至少两个系统进行对比')
        return
      }

      if (!this.filterForm.period) {
        this.$message.warning('请选择对比周期')
        return
      }

      this.loading = true
      try {
        const res = await compareSystems(this.filterForm)
        if (res.code === 200) {
          this.comparisonResult = res.data
          this.prepareRadarData()
          this.extractDimensions()
        } else {
          this.$message.error(res.message || '对比分析失败')
        }
      } catch (error) {
        this.$message.error('对比分析失败')
      } finally {
        this.loading = false
      }
    },
    prepareRadarData() {
      if (!this.comparisonResult || !this.comparisonResult.systemDataList) {
        this.radarData = []
        return
      }

      this.radarData = this.comparisonResult.systemDataList.map(systemData => {
        const values = Object.keys(systemData.dimensionScores).map(dim => ({
          name: dim,
          value: systemData.dimensionScores[dim]
        }))
        return {
          name: systemData.systemName,
          value: values
        }
      })
    },
    extractDimensions() {
      if (!this.comparisonResult || !this.comparisonResult.systemDataList || this.comparisonResult.systemDataList.length === 0) {
        this.dimensions = []
        return
      }

      const dimensionSet = new Set()
      this.comparisonResult.systemDataList.forEach(systemData => {
        Object.keys(systemData.dimensionScores).forEach(dim => dimensionSet.add(dim))
      })
      this.dimensions = Array.from(dimensionSet)
    },
    handleReset() {
      this.filterForm = {
        systemIds: [],
        period: new Date().toISOString().slice(0, 7)
      }
      this.comparisonResult = null
      this.radarData = []
      this.dimensions = []
    },
    handleExport() {
      if (!this.comparisonResult) {
        this.$message.warning('暂无数据可导出')
        return
      }

      const header = ['排名', '系统名称', '综合得分', ...this.dimensions.map(dim => this.getDimensionName(dim))]
      const data = this.tableData.map(row => [
        row.rank,
        row.systemName,
        row.totalScore.toFixed(2),
        ...this.dimensions.map(dim => row.dimensionScores[dim] ? row.dimensionScores[dim].toFixed(2) : '-')
      ])

      import('@/utils/excel').then(({ exportExcel }) => {
        exportExcel({
          header,
          data,
          filename: `系统对比分析_${this.filterForm.period}`,
          autoWidth: true
        })
      })
    },
    getDimensionName(code) {
      const dimensionMap = {
        'SAFETY': '安全维度',
        'STABILITY': '稳定维度',
        'PRACTICALITY': '实用维度',
        'USABILITY': '好用维度',
        'INTELLIGENCE': '智能维度'
      }
      return dimensionMap[code] || code
    },
    getScoreColor(score) {
      if (score >= 90) return '#67c23a'
      if (score >= 70) return '#e6a23c'
      if (score >= 60) return '#f56c6c'
      return '#909399'
    },
    getDimensionScoreType(score) {
      if (score >= 90) return 'success'
      if (score >= 70) return 'warning'
      if (score >= 60) return 'danger'
      return 'info'
    }
  }
}
</script>

<style lang="scss" scoped>
.filter-card, .chart-card, .table-card, .average-card {
  margin-bottom: 20px;
}

.dimension-score {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;

  .score-value {
    font-size: 24px;
    font-weight: bold;
    color: #409EFF;
    margin-bottom: 8px;
  }

  .score-label {
    font-size: 14px;
    color: #606266;
  }
}

.empty-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  color: #909399;
  font-size: 14px;

  i {
    font-size: 48px;
    margin-bottom: 16px;
  }
}

.clearfix {
  &::before,
  &::after {
    content: '';
    display: table;
  }

  &::after {
    clear: both;
  }
}
</style>
