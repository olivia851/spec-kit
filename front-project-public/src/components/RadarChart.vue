<template>
  <div class="radar-chart-container">
    <div v-if="loading" class="loading-container">
      <i class="el-icon-loading" />
      <span>加载中...</span>
    </div>

    <div v-else-if="!chartData || chartData.length === 0" class="empty-container">
      <i class="el-icon-data-analysis" />
      <span>暂无数据</span>
    </div>

    <div v-else ref="chart" class="radar-chart" />

    <!-- 图例 -->
    <div v-if="showLegend && chartData && chartData.length > 0" class="legend-container">
      <div
        v-for="(item, index) in chartData"
        :key="index"
        class="legend-item"
        @click="toggleSeries(index)"
      >
        <span
          class="legend-color"
          :style="{ backgroundColor: colors[index % colors.length] }"
        />
        <span class="legend-text">{{ item.name }}</span>
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'RadarChart',
  props: {
    // 图表数据
    data: {
      type: Array,
      default: () => []
    },
    // 维度列表
    dimensions: {
      type: Array,
      default: () => []
    },
    // 是否显示图例
    showLegend: {
      type: Boolean,
      default: true
    },
    // 标题
    title: {
      type: String,
      default: ''
    },
    // 主题颜色
    theme: {
      type: String,
      default: 'default'
    }
  },
  data() {
    return {
      chart: null,
      loading: false,
      colors: [
        '#5470c6',
        '#91cc75',
        '#fac858',
        '#ee6666',
        '#73c0de',
        '#3ba272',
        '#fc8452',
        '#9a60b4',
        '#ea7ccc'
      ],
      hiddenSeries: new Set()
    }
  },
  computed: {
    chartData() {
      if (!this.data || this.data.length === 0) {
        return []
      }
      return this.data.filter(item => !this.hiddenSeries.has(item.name))
    }
  },
  watch: {
    data: {
      handler() {
        this.$nextTick(() => {
          this.updateChart()
        })
      },
      deep: true
    },
    dimensions: {
      handler() {
        this.$nextTick(() => {
          this.updateChart()
        })
      },
      deep: true
    }
  },
  mounted() {
    this.initChart()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
  },
  methods: {
    initChart() {
      if (!this.$refs.chart) return

      this.chart = echarts.init(this.$refs.chart)
      this.updateChart()
    },

    updateChart() {
      if (!this.chart || !this.chartData || this.chartData.length === 0) return

      const option = this.getChartOption()
      this.chart.setOption(option, true)
    },

    getChartOption() {
      if (!this.chartData || this.chartData.length === 0) {
        return {}
      }

      // 提取所有维度
      let allDimensions = []
      if (this.dimensions && this.dimensions.length > 0) {
        allDimensions = [...this.dimensions]
      } else {
        // 从数据中提取维度
        const dimensionSet = new Set()
        this.chartData.forEach(item => {
          if (item.value && Array.isArray(item.value)) {
            item.value.forEach(val => {
              if (val.name) dimensionSet.add(val.name)
            })
          }
        })
        allDimensions = Array.from(dimensionSet)
      }

      // 构建雷达图数据
      const series = this.chartData.map((item, index) => {
        const values = allDimensions.map(dim => {
          const val = item.value?.find(v => v.name === dim)
          return val ? val.value : 0
        })

        return {
          name: item.name,
          type: 'radar',
          data: [{
            value: values,
            name: item.name,
            itemStyle: {
              color: this.colors[index % this.colors.length]
            },
            areaStyle: {
              opacity: 0.1
            }
          }]
        }
      })

      // 雷达图配置
      const radarConfig = {
        indicator: allDimensions.map(dim => ({
          name: this.getDimensionName(dim),
          max: 100
        })),
        center: ['50%', '50%'],
        radius: '70%',
        splitNumber: 5,
        name: {
          textStyle: {
            color: '#666',
            fontSize: 12
          }
        },
        splitLine: {
          lineStyle: {
            color: 'rgba(0, 0, 0, 0.1)'
          }
        },
        splitArea: {
          show: true,
          areaStyle: {
            color: ['rgba(250,250,250,0.3)', 'rgba(200,200,200,0.1)']
          }
        },
        axisLine: {
          lineStyle: {
            color: 'rgba(0, 0, 0, 0.1)'
          }
        }
      }

      return {
        title: {
          text: this.title,
          left: 'center',
          top: 10,
          textStyle: {
            fontSize: 16,
            fontWeight: 'normal'
          }
        },
        tooltip: {
          trigger: 'item',
          formatter: (params) => {
            const data = params.data || {}
            let result = `<strong>${data.name}</strong><br/>`
            if (Array.isArray(data.value)) {
              data.value.forEach((val, idx) => {
                result += `${allDimensions[idx]}: ${val.toFixed(2)}<br/>`
              })
            }
            return result
          }
        },
        legend: {
          show: false
        },
        radar: radarConfig,
        series: series
      }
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

    toggleSeries(seriesName) {
      if (this.hiddenSeries.has(seriesName)) {
        this.hiddenSeries.delete(seriesName)
      } else {
        this.hiddenSeries.add(seriesName)
      }
      this.updateChart()
    },

    handleResize() {
      if (this.chart) {
        this.chart.resize()
      }
    },

    showLoading() {
      this.loading = true
    },

    hideLoading() {
      this.loading = false
    },

    // 外部调用方法：高亮某个系列
    highlightSeries(seriesName) {
      if (this.chart) {
        this.chart.dispatchAction({
          type: 'highlight',
          seriesName: seriesName
        })
      }
    },

    // 外部调用方法：取消高亮
    downplaySeries(seriesName) {
      if (this.chart) {
        this.chart.dispatchAction({
          type: 'downplay',
          seriesName: seriesName
        })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.radar-chart-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;

  .radar-chart {
    flex: 1;
    min-height: 400px;
  }

  .loading-container,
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

  .legend-container {
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    margin-top: 16px;
    padding: 12px;
    background: #f5f7fa;
    border-radius: 4px;

    .legend-item {
      display: flex;
      align-items: center;
      margin: 4px 12px;
      cursor: pointer;
      transition: opacity 0.3s;

      &:hover {
        opacity: 0.8;
      }

      .legend-color {
        width: 12px;
        height: 12px;
        border-radius: 2px;
        margin-right: 8px;
      }

      .legend-text {
        font-size: 13px;
        color: #606266;
      }
    }
  }
}
</style>
