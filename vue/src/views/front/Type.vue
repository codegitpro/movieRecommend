<template>
  <div class="main-content">
    <div
      style="
        display: flex;
        width: 70%;
        background-color: white;
        margin: 30px auto;
        border-radius: 20px;
      "
    >
      <div style="flex: 1; padding: 0 20px">
        <div
          style="
            font-size: 18px;
            color: #000000ff;
            line-height: 80px;
            border-bottom: #cccccc 1px solid;
          "
        >
          {{ typeData.name }}类型电影（共{{ movieData.length }}部）
        </div>
        <div style="margin: 20px 0">
          <el-row :gutter="20">
            <el-col
              :span="4"
              style="margin-bottom: 20px"
              v-for="item in movieData"
              :key="item.id"
            >
              <img
                :src="item.img"
                alt=""
                style="
                  width: 115px;
                  height: 161px;
                  border-radius: 2px;
                  border: #cccccc 1px solid;
                "
              />
              <div
                style="
                  margin-top: 10px;
                  font-weight: 500;
                  text-align: center;
                  font-size: 16px;
                  width: 115px;
                  color: #000000ff;
                  text-overflow: ellipsis;
                  overflow: hidden;
                  white-space: nowrap;
                "
              >
                <a href="#" @click="navTo('/front/detail?id=' + item.id)">{{
                  item.name
                }}</a>
              </div>
              <div class="score" style="width: 115px" v-if="item.score">
                <div class="score-content">
                  <rankstar :score="Number(item.score)" />
                  <span class="score-text">{{ item.score }}</span>
                </div>
              </div>
              <div class="no-score" v-else>暂无评分</div>
            </el-col>
          </el-row>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import rankstar from '@/components/rankstar/rankstar.vue'

export default {
  components: {
    rankstar,
  },
  data() {
    let typeId = this.$route.query.id
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      typeId: typeId,
      movieData: [],
      typeData: {},
      recommendData: [],
    }
  },
  mounted() {
    this.loadMovie()
    this.loadType()
    this.loadRecommend()
  },
  // methods：本页面所有的点击事件或者其他函数定义区
  methods: {
    loadRecommend() {
      this.$request.get('/movie/recommend').then((res) => {
        if (res.code === '200') {
          this.recommendData = res.data
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    loadType() {
      this.$request.get('/type/selectById/' + this.typeId).then((res) => {
        if (res.code === '200') {
          this.typeData = res.data
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    loadMovie() {
      this.$request
        .get('/movie/selectByTypeId?id=' + this.typeId)
        .then((res) => {
          if (res.code === '200') {
            this.movieData = res.data
          } else {
            this.$message.error(res.msg)
          }
        })
    },
    navTo(url) {
      location.href = url
    },
  },
}
</script>
<style scoped lang="less">
.score-content {
  display: flex;
  width: 80px;
  margin: 0 auto;
  margin-top: 5px;
}
.score-text {
  color: #e09015;
  font-size: 12px;
  margin-left: 6px;
}
.no-score {
  margin-top: 2px;
  text-align: center;
}
</style>
