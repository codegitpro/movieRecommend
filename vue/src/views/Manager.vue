<template>
  <div class="manager-container">
    <!-- 头部区域 -->
    <div class="manager-header">
      <div class="manager-header-center">
        <el-button
          type="text"
          icon="el-icon-user-solid"
          @click="navTo('/admin')"
          v-if="user.role === 'ADMIN'"
          class="header-btn"
        >
          管理员管理
        </el-button>
      </div>
      <div class="manager-header-right">
        <el-dropdown trigger="click" placement="bottom">
          <div class="user-avatar-wrapper">
            <img
              :src="
                user.avatar ||
                'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
              "
              class="user-avatar"
            />
          </div>
          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item @click.native="goToPerson">
              <i class="el-icon-user"></i> 个人信息
            </el-dropdown-item>
            <el-dropdown-item @click.native="$router.push('/password')">
              <i class="el-icon-lock"></i> 修改密码
            </el-dropdown-item>
            <el-dropdown-item @click.native="logout" divided>
              <i class="el-icon-switch-button"></i> 退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </div>

    <!-- 主体区域：侧边菜单 + 内容区 -->
    <div class="manager-main">
      <el-menu
        :default-active="$route.path"
        class="manager-main-left"
        background-color="#2e3b4e"
        text-color="#fff"
        active-text-color="#ffd04b"
        router
      >
        <el-menu-item index="/home">
          <i class="el-icon-s-home"></i>
          <span slot="title">数据首页</span>
        </el-menu-item>
        <el-menu-item index="/director" v-if="user.role === 'ADMIN'">
          <i class="el-icon-user"></i>
          <span slot="title">导演管理</span>
        </el-menu-item>
        <el-menu-item index="/user" v-if="user.role === 'ADMIN'">
          <i class="el-icon-user-solid"></i>
          <span slot="title">用户管理</span>
        </el-menu-item>
        <el-menu-item index="/type" v-if="user.role === 'ADMIN'">
          <i class="el-icon-menu"></i>
          <span slot="title">分类管理</span>
        </el-menu-item>
        <el-menu-item index="/movie">
          <i class="el-icon-film"></i>
          <span slot="title">电影管理</span>
        </el-menu-item>
        <el-menu-item index="/comment">
          <i class="el-icon-chat-dot-round"></i>
          <span slot="title">评论管理</span>
        </el-menu-item>
      </el-menu>

      <div class="manager-main-right">
        <!-- 首页ECharts面板 -->
        <div v-if="$route.path === '/home'" class="echarts-container">
          <el-card shadow="hover" class="chart-card">
            <div slot="header" class="clearfix">
              <span>数据概览</span>
              <el-tag
                v-if="loading"
                type="info"
                size="mini"
                style="float: right"
                >数据加载中...</el-tag
              >
              <el-tag
                v-if="error"
                type="danger"
                size="mini"
                style="float: right"
                >数据加载失败</el-tag
              >
            </div>

            <!-- 加载占位 -->
            <el-skeleton v-if="loading" :loading="loading" animated>
              <div class="chart-row">
                <div class="chart-item" v-for="i in 2" :key="i">
                  <h3>&nbsp;</h3>
                  <div class="chart-box"></div>
                </div>
              </div>
              <div class="chart-row">
                <div class="chart-item" v-for="i in 2" :key="i">
                  <h3>&nbsp;</h3>
                  <div class="chart-box"></div>
                </div>
              </div>
            </el-skeleton>

            <!-- 图表容器：用v-show替代v-else，确保DOM始终存在 -->
            <div v-show="!loading && !error">
              <div class="chart-row">
                <div class="chart-item">
                  <h3>前十导演作品数量统计</h3>
                  <div id="directorChart" class="chart-box"></div>
                </div>
                <div class="chart-item">
                  <h3>电影数量统计</h3>
                  <div id="movieChart" class="chart-box"></div>
                </div>
              </div>
              <div class="chart-row">
                <div class="chart-item">
                  <h3>电影评分分布</h3>
                  <div id="scoreChart" class="chart-box"></div>
                </div>
                <div class="chart-item">
                  <h3>电影分类占比</h3>
                  <div id="typeChart" class="chart-box"></div>
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <!-- 其他路由内容 -->
        <router-view @update:user="updateUser" v-if="$route.path !== '/home'" />
      </div>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'Manager',
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      directorChart: null,
      movieChart: null,
      scoreChart: null,
      typeChart: null,
      loading: false,
      error: false,
      resizeHandler: null, // 存储resize监听函数
    }
  },
  created() {
    // 未登录跳转
    if (!this.user.id) {
      this.$router.push('/front/home')
    }
    // 提前绑定resize函数，避免重复创建
    this.resizeHandler = () => {
      this.directorChart?.resize()
      this.movieChart?.resize()
      this.scoreChart?.resize()
      this.typeChart?.resize()
    }
  },
  mounted() {
    // 监听路由变化（改用watch，更可靠）
    this.$watch('$route.path', (newPath) => {
      if (newPath === '/home') {
        // 延迟初始化，确保DOM渲染完成
        this.$nextTick(() => {
          setTimeout(() => {
            this.initEcharts()
          }, 200)
        })
      } else {
        this.destroyEcharts()
      }
    })

    // 初始进入首页时初始化
    if (this.$route.path === '/home') {
      this.$nextTick(() => {
        setTimeout(() => {
          this.initEcharts()
        }, 200)
      })
    }
  },
  beforeDestroy() {
    this.destroyEcharts()
  },
  methods: {
    // ========== 接口请求函数（强制格式转换） ==========
    async getDirectorMovieCount() {
      try {
        const res = await this.$request({
          url: '/statistics/getDirectorMovieCount',
          method: 'GET',
        })
        if (res.code === '200') {
          // 强制转换格式：确保返回 {name: string, count: number}
          return res.data
            .map((item) => ({
              name: item.name || item.directorName || '', // 兼容不同字段名
              count: Number(item.count) || Number(item.movieCount) || 0,
            }))
            .filter((item) => item.name && item.count > 0) // 过滤无效数据
        } else {
          this.$message.error(res.msg || '获取导演电影数量失败')
          throw new Error(res.msg)
        }
      } catch (err) {
        console.error('获取导演电影数量失败：', err)
        // 兜底数据
        return [
          { name: '张艺谋', count: 38 },
          { name: '陈凯歌', count: 32 },
          { name: '冯小刚', count: 28 },
          { name: '宁浩', count: 25 },
          { name: '徐峥', count: 22 },
          { name: '吴京', count: 18 },
          { name: '贾玲', count: 15 },
          { name: '郭帆', count: 14 },
          { name: '陈思诚', count: 30 },
          { name: '王家卫', count: 26 },
        ]
      }
    },

    async getYearMovieCount() {
      try {
        const res = await this.$request({
          url: '/statistics/getYearMovieCount',
          method: 'GET',
        })
        if (res.code === '200') {
          return res.data
            .map((item) => ({
              year: (item.year || item.time)?.toString() || '',
              count: Math.max(Number(item.count) || 0, 1), // 确保count≥1
            }))
            .filter((item) => item.year && item.count > 0)
        } else {
          this.$message.error(res.msg || '获取年度电影数量失败')
          throw new Error(res.msg)
        }
      } catch (err) {
        console.error('获取年度电影数量失败：', err)
        return [
          { year: '2020', count: 3 },
          { year: '2021', count: 5 },
          { year: '2022', count: 4 },
          { year: '2023', count: 6 },
          { year: '2024', count: 5 },
          { year: '2025', count: 7 },
        ]
      }
    },

    async getMovieScoreDistribution() {
      try {
        const res = await this.$request({
          url: '/statistics/getMovieScoreDistribution',
          method: 'GET',
        })
        if (res.code === '200') {
          // 1. 格式化原始数据为键值对，方便查找
          const scoreMap = {}
          res.data.forEach((item) => {
            const score = Number(item.score) || 0
            const ratio = Number(item.ratio) || 0
            if (score > 0 && ratio > 0) {
              scoreMap[score] = ratio
            }
          })

          // 2. 按固定维度顺序生成纯数字数组（关键修复！）
          // 维度顺序：9分、8分、7分、6分、5分及以下
          const radarValues = [
            scoreMap[9] || 0, // 9分
            scoreMap[8] || 0, // 8分
            scoreMap[7] || 0, // 7分
            scoreMap[6] || 0, // 6分
            scoreMap[5] || 0, // 5分及以下
          ]

          // 打印日志，方便调试
          console.log('雷达图最终数值：', radarValues)
          return radarValues
        } else {
          this.$message.error(res.msg || '获取评分分布失败')
          throw new Error(res.msg)
        }
      } catch (err) {
        console.error('获取评分分布失败：', err)
        // 兜底数据：纯数字数组（关键！）
        return [36, 50, 14, 0, 0]
      }
    },

    async getMovieTypeRatio() {
      try {
        const res = await this.$request({
          url: '/statistics/getMovieTypeRatio',
          method: 'GET',
        })
        if (res.code === '200') {
          // 强制转换格式：确保返回 {name: string, value: number}
          return res.data
            .map((item) => ({
              name: item.name || item.typeName || '',
              value: Number(item.value) || Number(item.count) || 0,
            }))
            .filter((item) => item.name && item.value > 0)
        } else {
          this.$message.error(res.msg || '获取分类占比失败')
          throw new Error(res.msg)
        }
      } catch (err) {
        console.error('获取分类占比失败：', err)
        // 兜底数据
        return [
          { name: '动作片', value: 35 },
          { name: '喜剧片', value: 25 },
          { name: '爱情片', value: 20 },
          { name: '科幻片', value: 10 },
          { name: '其他', value: 10 },
        ]
      }
    },

    // ========== ECharts初始化（修复渲染异常） ==========
    async initEcharts() {
      // 1. 前置校验：确保DOM存在
      const checkDomExist = () => {
        const directorDom = document.getElementById('directorChart')
        const movieDom = document.getElementById('movieChart')
        const scoreDom = document.getElementById('scoreChart')
        const typeDom = document.getElementById('typeChart')
        return directorDom && movieDom && scoreDom && typeDom
      }

      // 若DOM不存在，延迟重试（最多3次）
      let retryCount = 0
      while (!checkDomExist() && retryCount < 3) {
        await new Promise((resolve) => setTimeout(resolve, 100))
        retryCount++
      }

      // 仍不存在则抛出错误
      if (!checkDomExist()) {
        this.error = true
        this.loading = false
        this.$message.error('图表容器加载失败，请刷新页面')
        return
      }

      // 2. 开始初始化
      this.loading = true
      this.error = false

      try {
        this.destroyEcharts()

        // 并行请求数据
        const [directorData, yearData, radarValues, typeData] =
          await Promise.all([
            this.getDirectorMovieCount(),
            this.getYearMovieCount(),
            this.getMovieScoreDistribution(),
            this.getMovieTypeRatio(),
          ])

        // 3. 初始化各图表
        // 导演作品数量（柱状图）
        this.directorChart = echarts.init(
          document.getElementById('directorChart'),
        )
        this.directorChart.setOption({
          title: { text: '' },
          tooltip: { trigger: 'axis', formatter: '{b}: {c} 部' },
          grid: {
            left: '10%',
            right: '5%',
            bottom: '20%',
            top: '10%',
            containLabel: true,
          },
          xAxis: {
            type: 'category',
            data: directorData.map((item) => item.name),
            axisLabel: {
              color: '#666',
              rotate: 45, // 增大旋转角度，避免名字重叠
              fontSize: 12,
              interval: 0, // 强制显示所有标签
            },
            axisTick: { alignWithLabel: true },
            axisLine: { lineStyle: { color: '#e6e6e6' } },
          },
          yAxis: {
            type: 'value',
            axisLabel: { color: '#666', formatter: '{value}' },
            name: '电影数量（部）',
            nameTextStyle: { color: '#666', fontSize: 12 },
            axisLine: { lineStyle: { color: '#e6e6e6' } },
            splitLine: { lineStyle: { color: '#f5f5f5' } },
          },
          series: [
            {
              name: '电影数量',
              type: 'bar',
              data: directorData.map((item) => item.count),
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#83bff6' },
                  { offset: 0.5, color: '#188df0' },
                  { offset: 1, color: '#188df0' },
                ]),
                borderRadius: [4, 4, 0, 0],
              },
              emphasis: { focus: 'series' },
              barWidth: '50%', // 调整柱子宽度，避免过宽/过窄
            },
          ],
        })

        // 电影数量统计（折线图）
        this.movieChart = echarts.init(document.getElementById('movieChart'))
        this.movieChart.setOption({
          title: { text: '' },
          tooltip: { trigger: 'axis', formatter: '{b}: {c} 部' },
          grid: {
            left: '8%',
            right: '5%',
            bottom: '15%',
            top: '10%',
            containLabel: true,
          },
          xAxis: {
            type: 'category',
            data: yearData.map((item) => item.year),
            axisLabel: { color: '#666', fontSize: 12 },
            axisLine: { lineStyle: { color: '#e6e6e6' } },
            axisTick: { alignWithLabel: true },
          },
          yAxis: {
            type: 'value',
            axisLabel: {
              color: '#666',
              // 额外兜底：确保显示的是整数（防止极端情况）
              formatter: function (value) {
                return Math.round(value)
              },
            },
            axisLine: { lineStyle: { color: '#e6e6e6' } },
            splitLine: { lineStyle: { color: '#f5f5f5' } },
            min: 0, // 强制Y轴从0开始
            interval: 1, // 强制刻度间隔为1（只显示整数）
            minInterval: 1, // 限制最小刻度间隔为1（关键）
          },
          series: [
            {
              name: '新增电影数',
              type: 'line',
              data: yearData.map((item) => item.count),
              smooth: true,
              lineStyle: { width: 3, color: '#ff7f50' },
              itemStyle: { color: '#ff7f50' },
              symbol: 'circle',
              symbolSize: 6,
              areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: 'rgba(255,127,80,0.8)' },
                  { offset: 1, color: 'rgba(255,127,80,0.1)' },
                ]),
              },
            },
          ],
        })

        // 电影评分分布（雷达图）
        this.scoreChart = echarts.init(document.getElementById('scoreChart'))
        this.scoreChart.setOption({
          tooltip: {
            trigger: 'item', // 改为item触发单个数据点
            formatter: function (params) {
              console.log('11111111111' + JSON.stringify(params))
              return `${params.name}: ${params.value}%`
            },
            backgroundColor: 'rgba(0,0,0,0.7)',
            borderColor: '#fff',
            textStyle: { color: '#fff' },
            padding: [8, 12],
          },
          radar: {
            center: ['50%', '50%'],
            radius: '70%',
            indicator: [
              { name: '9分', max: 100 },
              { name: '8分', max: 100 },
              { name: '7分', max: 100 },
              { name: '6分', max: 100 },
              { name: '5分及以下', max: 100 },
            ],
            axisName: {
              color: '#666',
              fontSize: 12,
              formatter: function (value, indicator) {
                // 可以在这里添加更详细的显示
                return value
              },
            },
            splitLine: { lineStyle: { color: '#e6e6e6' } },
            splitArea: { areaStyle: { color: ['#fafafa', '#f5f5f5'] } },
            axisLine: { lineStyle: { color: '#999', width: 1 } },
          },
          series: [
            {
              name: '评分分布',
              type: 'radar',
              data: [
                {
                  value: radarValues,
                  name: '评分分布',
                  // 为每个数据点添加单独的itemStyle（可选）
                  itemStyle: {
                    emphasis: {
                      color: '#2a79ff',
                    },
                  },
                },
              ],
              areaStyle: { color: 'rgba(148,186,233,0.4)' },
              lineStyle: { width: 2, color: '#4895ef' },
              itemStyle: {
                color: '#4895ef',
                borderWidth: 0,
              },
              symbol: 'circle',
              symbolSize: 8,
              emphasis: {
                // 突出显示配置
                itemStyle: {
                  color: '#2a79ff',
                  shadowBlur: 10,
                  shadowColor: 'rgba(0, 0, 0, 0.5)',
                },
                lineStyle: {
                  width: 3,
                  color: '#2a79ff',
                },
                areaStyle: {
                  color: 'rgba(100,149,237,0.6)',
                },
              },
              // 关键：禁用全局标签显示，避免干扰
              label: {
                show: false,
              },
            },
          ],
        })
        // 电影分类占比（饼图）
        this.typeChart = echarts.init(document.getElementById('typeChart'))
        this.typeChart.setOption({
          title: { text: '' },
          tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
          legend: {
            orient: 'vertical',
            left: '80%',
            top: 'center',
            textStyle: { color: '#666', fontSize: 12 },
          },
          series: [
            {
              name: '分类占比',
              type: 'pie',
              radius: ['40%', '70%'],
              center: ['40%', '50%'],
              avoidLabelOverlap: true,
              itemStyle: {
                borderRadius: 8,
                borderColor: '#fff',
                borderWidth: 2,
              },
              label: {
                show: true,
                position: 'outside',
                formatter: '{b}: {d}%',
                fontSize: 11,
                overflow: 'truncate',
              },
              emphasis: {
                label: { show: true, fontSize: 14, fontWeight: 'bold' },
              },
              labelLine: {
                show: true,
                length: 10,
                lineStyle: { color: '#999' },
              },
              data: typeData,
              color: [
                '#ff9a9e',
                '#fad0c4',
                '#91d5ff',
                '#d4fc79',
                '#96ceb4',
                '#f9c74f',
                '#90be6d',
              ],
            },
          ],
        })

        // 添加窗口resize监听
        window.addEventListener('resize', this.resizeHandler)

        // 强制触发一次resize，确保图表适配容器
        this.resizeHandler()
      } catch (err) {
        console.error('初始化图表失败：', err)
        this.error = true
        this.$message.error('图表数据加载失败，请刷新页面重试')
      } finally {
        this.loading = false
        // 延迟再触发一次resize，解决渲染错位
        setTimeout(() => {
          this.resizeHandler()
        }, 300)
      }
    },

    // 销毁图表实例
    destroyEcharts() {
      // 移除resize监听
      window.removeEventListener('resize', this.resizeHandler)

      // 销毁各图表实例
      if (this.directorChart) {
        this.directorChart.dispose()
        this.directorChart = null
      }
      if (this.movieChart) {
        this.movieChart.dispose()
        this.movieChart = null
      }
      if (this.scoreChart) {
        this.scoreChart.dispose()
        this.scoreChart = null
      }
      if (this.typeChart) {
        this.typeChart.dispose()
        this.typeChart = null
      }
    },

    updateUser() {
      this.user = JSON.parse(localStorage.getItem('xm-user') || '{}')
    },
    navTo(url) {
      this.$router.push(url)
    },
    goToPerson() {
      if (this.user.role === 'ADMIN') {
        this.$router.push('/adminPerson')
      }
      if (this.user.role === 'DIRECTOR') {
        this.$router.push('/directorPerson')
      }
    },
    logout() {
      localStorage.removeItem('xm-user')
      this.$router.push('/login')
    },
  },
}
</script>

<style scoped>
/* 头部样式 */
.manager-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  height: 60px;
  background-color: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.header-btn {
  font-size: 14px;
  color: #333;
}
.user-avatar-wrapper {
  cursor: pointer;
}
.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

/* 主体样式 */
.manager-main {
  display: flex;
  height: calc(100vh - 60px);
}
.manager-main-left {
  width: 200px;
  height: 100%;
}
.manager-main-right {
  flex: 1;
  padding: 20px;
  background-color: #f5f5f5;
  overflow-y: auto;
  height: 100%; /* 确保高度继承 */
}

/* ElementUI 菜单样式覆盖 */
::v-deep .el-menu {
  border-right: none;
}
::v-deep .el-menu-item {
  height: 60px;
  line-height: 60px;
}

/* ECharts统计面板样式（核心修复） */
.echarts-container {
  width: 100%;
  height: 100%;
  min-height: 800px; /* 确保容器最小高度 */
}
.chart-card {
  height: 100%;
  padding: 20px;
  box-sizing: border-box;
}
.chart-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 30px; /* 增加间距 */
  height: 45%; /* 调整行高，避免挤压 */
}
.chart-item {
  width: calc(50% - 15px); /* 调整宽度，增加间距 */
  height: 100%;
  display: flex;
  flex-direction: column; /* 垂直布局，确保标题和图表不重叠 */
}
.chart-item h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #333;
  font-weight: 600;
}
.chart-box {
  flex: 1; /* 占满剩余高度 */
  width: 100%;
  min-height: 280px; /* 最小高度，确保渲染 */
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  background: #fff;
}

/* 响应式适配 */
@media (max-width: 1200px) {
  .chart-row {
    flex-direction: column;
    height: auto;
  }
  .chart-item {
    width: 100%;
    height: 350px;
    margin-bottom: 20px;
  }
}
@media (max-width: 768px) {
  .chart-item {
    height: 300px;
  }
  .chart-box {
    min-height: 240px;
  }
}
</style>
