<template>
  <div class="page-shell">
    <h2 class="head">帮助中心</h2>
    <el-collapse accordion>
      <el-collapse-item title="这是真实商城吗？" name="1">
        <p>不是。本项目用于学习 Vue 3 与 Spring Boot 对接，无支付、无物流、无数据库持久化。</p>
      </el-collapse-item>
      <el-collapse-item title="购物车数据保存在哪里？" name="2">
        <p>后端使用内存 Map，以请求头 <code>X-Mall-Session</code>（由前端生成 UUID 并存入 localStorage）区分用户。</p>
      </el-collapse-item>
      <el-collapse-item title="为什么刷新后订单不见了？" name="3">
        <p>若你重启了 Java 服务，内存数据会清空。仅刷新浏览器不会丢失会话，除非点击「重置会话」。</p>
      </el-collapse-item>
      <el-collapse-item title="图片加载慢怎么办？" name="4">
        <p>商品图片来自 Unsplash CDN，依赖外网访问质量。可替换为本地静态资源。</p>
      </el-collapse-item>
    </el-collapse>
  </div>
</template>

<style scoped>
.head {
  margin: 0 0 16px;
  font-size: 22px;
}
code {
  background: #f1f5f9;
  padding: 2px 6px;
  border-radius: 4px;
}
</style>
