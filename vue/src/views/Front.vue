<template>
  <div>
    <!--头部-->
    <div class="front-header">
      <div class="front-header-left" @click="navTo('/front/home')">
        <img src="@/assets/imgs/logo.png" alt="" />
        <div
          style="
            color: #2277aa;
            font: bold 25px Helvetica, Arial, sans-serif;
            padding-left: 10px;
          "
        >
          电影之家
        </div>
      </div>
      <div class="front-header-center" style="text-align: right">
        <el-input
          style="width: 200px"
          placeholder="请输入电影名"
          v-model="name"
        ></el-input>
        <el-button type="primary" style="margin-left: 5px" @click="search"
          >搜索</el-button
        >
      </div>
      <div class="front-header-right">
        <div v-if="!user.username">
          <el-button @click="$router.push('/login')">登录</el-button>
          <el-button @click="$router.push('/register')">注册</el-button>
        </div>
        <div v-else>
          <el-dropdown>
            <div class="front-header-dropdown">
              <img @click="navTo('/front/person')" :src="user.avatar" alt="" />
              <div style="margin-left: 10px">
                <span>{{ user.name }}</span
                ><i class="el-icon-arrow-down" style="margin-left: 5px"></i>
              </div>
            </div>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item>
                <div
                  style="text-decoration: none"
                  @click="navTo('/front/collect')"
                >
                  我的收藏
                </div>
              </el-dropdown-item>
              <el-dropdown-item>
                <div
                  style="text-decoration: none"
                  @click="navTo('/front/towatch')"
                >
                  我的想看
                </div>
              </el-dropdown-item>
              <el-dropdown-item>
                <div
                  style="text-decoration: none"
                  @click="navTo('/front/seen')"
                >
                  我看过的
                </div>
              </el-dropdown-item>
              <el-dropdown-item>
                <div style="text-decoration: none" @click="logout">退出</div>
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </div>
    </div>
    <!--主体-->
    <div class="main-body">
      <router-view ref="child" @update:user="updateUser" />
    </div>
  </div>
</template>

<script>
export default {
  name: 'FrontLayout',

  data() {
    return {
      top: '',
      user: JSON.parse(localStorage.getItem('xm-user') || '{}'),
      name: null,
    }
  },

  mounted() {},
  methods: {
    updateUser() {
      this.user = JSON.parse(localStorage.getItem('xm-user') || '{}') // 重新获取下用户的最新信息
    },
    navTo(url) {
      location.href = url
    },
    search() {
      let name = this.name
      if (this.name === null) {
        this.$message({
          message: '请输入搜索内容',
          type: 'warning',
        })
        return // 阻止继续执行后面的代码，即不执行重定向
      }
      location.href = '/front/search?name=' + name
    },
    // 退出登录
    logout() {
      localStorage.removeItem('xm-user')
      this.$router.push('/login')
    },
  },
}
</script>

<style scoped>
@import '@/assets/css/front.css';
</style>
