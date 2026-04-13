<template>
  <div ref="chartRef" class="sparkline-chart" :style="{ width: width + 'px', height: height + 'px' }"></div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  data: {
    type: Array,
    default: () => []
  },
  color: {
    type: String,
    default: '#0071e3'
  },
  width: {
    type: Number,
    default: 80
  },
  height: {
    type: Number,
    default: 30
  },
  smooth: {
    type: Boolean,
    default: true
  }
})

const chartRef = ref(null)
let chart = null

function initChart() {
  if (!chartRef.value || chart) return

  chart = echarts.init(chartRef.value)
  updateChart()
}

function updateChart() {
  if (!chart) return

  // Resolve CSS variable or use default color
  let lineColor = props.color
  let gradientOpacity = '40'
  let gradientEnd = '00'

  // If color is a CSS var string, get actual color for ECharts
  if (typeof props.color === 'string' && props.color.startsWith('var(')) {
    // Map CSS variables to actual colors for ECharts
    const cssVarMap = {
      'var(--color-accent)': '#0071e3',
      'var(--color-success)': '#30d158',
      'var(--color-danger)': '#ff3b30',
      'var(--color-warning)': '#ff9f0a',
      'var(--color-info)': '#5e5ce6'
    }
    lineColor = cssVarMap[props.color] || '#0071e3'
  }

  chart.setOption({
    backgroundColor: 'transparent',
    grid: {
      left: 0,
      right: 0,
      top: 2,
      bottom: 2
    },
    xAxis: {
      type: 'category',
      show: false,
      data: props.data.map((_, i) => i)
    },
    yAxis: {
      type: 'value',
      show: false
    },
    series: [{
      type: 'line',
      smooth: props.smooth,
      symbol: 'none',
      lineStyle: {
        width: 2,
        color: lineColor
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: lineColor + gradientOpacity },
          { offset: 1, color: lineColor + gradientEnd }
        ])
      },
      data: props.data
    }],
    animation: true,
    animationDuration: 500,
    animationEasing: 'cubicOut'
  })
}

watch(() => props.data, updateChart, { deep: true })

onMounted(() => {
  initChart()
})

onUnmounted(() => {
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.sparkline-chart {
  display: inline-block;
}
</style>
