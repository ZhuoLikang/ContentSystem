<template>
  <header class="topbar">
    <div class="topbar-container">
      <!-- 左侧部分 -->
      <div class="topbar-section part-a">
        <slot name="partA">
          <span class="default-text">左侧内容</span>
        </slot>
      </div>

      <!-- 中间部分 -->
      <div class="topbar-section part-b">
        <slot name="partB">
          <span class="default-text">中间内容</span>
        </slot>
      </div>

      <!-- 右侧部分 -->
      <div class="topbar-section part-c">
        <slot name="partC">
          <span class="default-text">右侧内容</span>
        </slot>
      </div>
    </div>
  </header>
</template>

<script setup>



// 提供组件可用的方法（如果需要的话）
const scrollToTop = () => {
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 暴露方法给父组件
defineExpose({
  scrollToTop
})
</script>

<style scoped>
.topbar {
  
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, sans-serif;
  

}

.topbar-container {
  width: 60%;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-sizing: border-box;
}

.topbar-section {
  flex: 1;
  display: flex;
  align-items: center;
  height: 100%;
  padding: 0 10px;
  /* 添加以下两行确保直接子元素在容器中居中 */
  justify-content: center;
}



.default-text {
  opacity: 0.7;
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .topbar-container {
    padding: 0 10px;
  }
  
  .topbar-section {
    padding: 0 5px;
  }
  
  .default-text {
    font-size: 12px;
  }
}
</style>