<template>
  <div class="app">
    <header class="app-header">
      <div class="app-logo">
        <span class="logo-mark" aria-hidden="true">▰</span>
        <span class="logo-text">Yu AI Agent</span>
      </div>
      <nav class="app-nav">
        <RouterLink to="/" class="nav-link">主页</RouterLink>
        <RouterLink to="/love" class="nav-link">AI 恋爱大师</RouterLink>
        <RouterLink to="/manus" class="nav-link">AI 超级智能体</RouterLink>
      </nav>
    </header>
    <main class="app-main">
      <RouterView />
    </main>
    <footer class="app-footer">
      <div class="footer-inner">
        <div class="footer-left">
          <span class="footer-brand">Yu AI Agent</span>
          <span class="footer-dot">•</span>
          <span>© {{ year }} All rights reserved.</span>
        </div>
        <div class="footer-right">
          <a class="footer-link" href="http://localhost:5173/" target="_self" rel="nofollow">主页</a>
          <span class="footer-sep">/</span>
          <a class="footer-link" href="http://localhost:8123/api" target="_blank" rel="noopener noreferrer nofollow">
            API
          </a>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
const year = new Date().getFullYear();
</script>

