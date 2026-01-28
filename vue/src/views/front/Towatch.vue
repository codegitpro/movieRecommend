<template>
  <div class="main-content">
    <div
      style="
        width: 70%;
        background-color: white;
        margin: 30px auto;
        border-radius: 20px;
      "
    >
      <div style="padding-bottom: 10px">
        <div
          style="
            display: flex;
            font-size: 18px;
            color: #000000ff;
            line-height: 80px;
            border-bottom: #cccccc 1px solid;
          "
        >
          <div style="margin-left: 20px; flex: 2">想看列表</div>
          <div
            style="
              flex: 2;
              font-size: 16px;
              text-align: right;
              padding-right: 20px;
              margin-right: 40px;
            "
          >
            <el-button type="danger" round @click="delBatch"
              >批量移除</el-button
            >
          </div>
        </div>
        <div style="margin: 20px 0; padding: 0 50px">
          <div class="table">
            <el-table
              :data="movieData"
              strip
              @selection-change="handleSelectionChange"
            >
              <el-table-column
                type="selection"
                width="55"
                align="center"
              ></el-table-column>
              <el-table-column width="120px">
                <template v-slot="scope">
                  <el-image
                    style="width: 115px; height: 161px; border-radius: 3px"
                    v-if="scope.row.movieImg"
                    :src="scope.row.movieImg"
                    :preview-src-list="[scope.row.movieImg]"
                  ></el-image>
                </template>
              </el-table-column>
              <el-table-column prop="movieName" label="电影名称">
                <template v-slot="scope">
                  <a :href="'/front/detail?id=' + scope.row.movieId">{{
                    scope.row.movieName
                  }}</a>
                </template>
              </el-table-column>
              <el-table-column
                prop="directorName"
                label="所属导演"
                width="100px"
              >
                <template v-slot="scope">
                  <a :href="'/front/director?id=' + scope.row.directorId">{{
                    scope.row.directorName
                  }}</a>
                </template>
              </el-table-column>
              <el-table-column prop="typeName" label="电影分类">
                <template v-slot="scope">
                  <a :href="'/front/type?id=' + scope.row.typeId">{{
                    scope.row.typeName
                  }}</a>
                </template>
              </el-table-column>
              <el-table-column align="center">
                <template v-slot="scope">
                  <el-button
                    plain
                    type="primary"
                    size="mini"
                    @click="markWatch(scope.row)"
                    >标记为看过</el-button
                  >
                  <el-button
                    plain
                    type="danger"
                    size="mini"
                    @click="del(scope.row.id)"
                    >移出我想看</el-button
                  >
                </template>
              </el-table-column>
            </el-table>

            <div class="pagination" style="margin-top: 20px">
              <el-pagination
                background
                @current-change="handleCurrentChange"
                :current-page="pageNum"
                :page-sizes="[5, 10, 20]"
                :page-size="pageSize"
                layout="total, prev, pager, next"
                :total="total"
              >
              </el-pagination>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      movieData: [],
      pageNum: 1, // 当前的页码
      pageSize: 10, // 每页显示的个数
      total: 0,
    }
  },
  mounted() {
    this.loadMovie(1)
  },
  // methods：本页面所有的点击事件或者其他函数定义区
  methods: {
    loadMovie(pageNum) {
      if (pageNum) this.pageNum = pageNum
      this.$request
        .get('/towatch/selectPage', {
          params: {
            pageNum: this.pageNum,
            pageSize: this.pageSize,
          },
        })
        .then((res) => {
          if (res.code === '200') {
            this.movieData = res.data?.list
            this.total = res.data?.total
          } else {
            this.$message.error(res.msg)
          }
        })
    },
    navTo(url) {
      location.href = url
    },
    del(id) {
      this.$request.delete('/towatch/delete/' + id).then((res) => {
        if (res.code === '200') {
          this.$message.success('移除成功')
          this.loadMovie(1)
        } else {
          this.$message.error(res.msg)
        }
      })
    },
    delBatch() {
      // 批量删除
      if (!this.ids.length) {
        this.$message.warning('请选择数据')
        return
      }
      this.$confirm('您确定批量删除这些数据吗？', '确认删除', {
        type: 'warning',
      })
        .then((response) => {
          this.$request
            .delete('/towatch/delete/batch', { data: this.ids })
            .then((res) => {
              if (res.code === '200') {
                // 表示操作成功
                this.$message.success('操作成功')
                this.loadMovie(1)
              } else {
                this.$message.error(res.msg) // 弹出错误的信息
              }
            })
        })
        .catch(() => {})
    },
    markWatch(row) {
      let data = {
        userId: row.userId,
        directorId: row.directorId,
        movieId: row.movieId,
        typeId: row.typeId,
        status: '未评价',
      }
      this.$confirm('确定看过该影片吗？', '移入我看过的', { type: 'warning' })
        .then((response) => {
          this.$request.post('/seen/add', data).then((res) => {
            if (res.code === '200') {
              this.$message.success('已标记为看过')
              this.loadMovie(1)
            } else {
              this.$message.error(res.msg)
            }
          })
        })
        .catch(() => {})
    },
    handleCurrentChange(pageNum) {
      this.loadMovie(pageNum)
    },
    handleSelectionChange(rows) {
      // 当前选中的所有的行数据
      this.ids = rows.map((v) => v.id) //  [1,2]
    },
  },
}
</script>
