const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  devServer: {
    port: 8080,
  },
  chainWebpack: (config) => {
    config.plugin('html').tap((args) => {
      args[0].title = '影视推荐和评分系统'
      return args
    })
  },
})
