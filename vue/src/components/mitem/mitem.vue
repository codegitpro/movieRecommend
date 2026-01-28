<template>
  <div class="mv-item" @click="goDetail('/front/detail?id=' + itemData.id)">
    <img
      class="top-img"
      :src="itemData.img"
      style="
        background-color: #ccc;
        border-radius: 5px;
        border: #cccccc 1px solid;
      "
    />
    <div class="title">{{ itemData.name }}</div>
    <div class="score" v-if="itemData.score">
      <div class="score-content">
        <rankstar :score="Number(itemData.score)" />
        <span class="score-text">{{ itemData.score.toFixed(1) }}</span>
      </div>
    </div>
    <div class="no-score" v-else>暂无评分</div>
  </div>
</template>

<script>
import rankstar from '@/components/rankstar/rankstar.vue'

export default {
  name: 'mitem',
  components: {
    rankstar,
  },
  props: {
    itemData: {
      type: Object, // 接收父组件传递的数据
    },
  },
  methods: {
    goDetail(url) {
      location.href = url
    },
  },
}
</script>

<style scoped lang="less">
.mv-item {
  margin-left: 10px;
  margin-right: 10px;
  width: 115px;
  display: inline-block;
  margin-bottom: 10px;
  cursor: pointer;
}
.top-img {
  width: 115px;
  height: 161px;
  background-color: #ccc;
}
.title {
  text-align: center;
  color: #333;
  max-width: 100px;
  margin: 0 auto;
  font-size: 14px;
  overflow: hidden; /* 隐藏超出元素框的内容 */
  text-overflow: ellipsis; /* 当内容溢出时显示省略号 */
  white-space: nowrap; /* 防止文本换行 */
}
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
