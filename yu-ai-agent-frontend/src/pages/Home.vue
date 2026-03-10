<template>
  <div class="home-page">
    <transition name="intro-fade">
      <div v-if="showIntro" class="intro-overlay" @click="skipIntro">
        <div class="intro-inner">
          <div class="intro-logo">
            <span class="intro-mark">▰</span>
            <span class="intro-text">Yu AI Agent</span>
          </div>
          <div class="intro-sub">STREAMING · AGENT · SSE</div>
          <div class="intro-bar" aria-hidden="true"></div>
          <div class="intro-hint">点击或等待进入主页</div>
        </div>
      </div>
    </transition>
    <section class="hero hero-cyber hero-fx" ref="heroEl">
      <div class="hero-grid" aria-hidden="true"></div>
      <div class="hero-scanlines" aria-hidden="true"></div>
      <div class="hero-content">
        <div class="hero-badge">
          <span class="badge-dot"></span>
          <span>STREAMING · SSE · REALTIME</span>
        </div>
        <h1 class="hero-title">
          <span class="glow glitch" data-text="Yu">Yu</span>
          <span class="title-split glitch" data-text="AI Agent">AI Agent</span>
        </h1>
        <p class="hero-desc">
          狂拽酷炫的 AI 应用集：<b>恋爱大师</b> 与 <b>超级智能体</b>。
          支持 SSE 流式对话，所见即所得的实时输出。
        </p>
        <div class="hero-cta">
          <RouterLink to="/love" class="btn btn-primary">启动恋爱大师</RouterLink>
          <RouterLink to="/manus" class="btn btn-ghost">进入超级智能体</RouterLink>
        </div>
      </div>

      <div class="hero-panel" aria-hidden="true">
        <div class="panel-line"></div>
        <div class="panel-card">
          <div class="panel-kicker">LIVE OUTPUT</div>
          <div class="panel-code">
            <span class="code-dim">data:</span> 你好，我在。<br />
            <span class="code-dim">data:</span> 让我们开始吧…<br />
            <span class="code-dim">data:</span> █
          </div>
        </div>
        <div class="panel-card">
          <div class="panel-kicker">AGENT STEPS</div>
          <div class="panel-code">
            <span class="code-dim">step 1</span> 解析任务<br />
            <span class="code-dim">step 2</span> 选择工具<br />
            <span class="code-dim">step 3</span> 输出结果
          </div>
        </div>
      </div>
    </section>

    <section class="cards cards-cyber">
      <RouterLink to="/love" class="app-card app-card-love">
        <div class="card-top">
          <div class="card-icon">♥</div>
          <div class="card-title">
            <h2>AI 恋爱大师</h2>
            <p>情感咨询 · 关系分析 · 温柔但有边界</p>
          </div>
        </div>
        <div class="card-bottom">
          <span class="chip">SSE 流式</span>
          <span class="chip">会话 chatId</span>
          <span class="card-go">→</span>
        </div>
      </RouterLink>

      <RouterLink to="/manus" class="app-card app-card-manus">
        <div class="card-top">
          <div class="card-icon">▣</div>
          <div class="card-title">
            <h2>AI 超级智能体</h2>
            <p>分步骤执行 · 逐步回传 · 更复杂的任务</p>
          </div>
        </div>
        <div class="card-bottom">
          <span class="chip">步骤分隔</span>
          <span class="chip">实时输出</span>
          <span class="card-go">→</span>
        </div>
      </RouterLink>
    </section>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue';

const heroEl = ref(null);
let raf = 0;
const showIntro = ref(true);
let introTimer;

const setGlow = (ev) => {
  if (!heroEl.value) return;
  const rect = heroEl.value.getBoundingClientRect();
  const x = Math.max(0, Math.min(1, (ev.clientX - rect.left) / rect.width));
  const y = Math.max(0, Math.min(1, (ev.clientY - rect.top) / rect.height));

  // 用 rAF 降低频繁写样式的开销
  cancelAnimationFrame(raf);
  raf = requestAnimationFrame(() => {
    heroEl.value.style.setProperty('--mx', `${(x * 100).toFixed(2)}%`);
    heroEl.value.style.setProperty('--my', `${(y * 100).toFixed(2)}%`);
  });
};

const resetGlow = () => {
  if (!heroEl.value) return;
  heroEl.value.style.removeProperty('--mx');
  heroEl.value.style.removeProperty('--my');
};

const skipIntro = () => {
  showIntro.value = false;
  if (introTimer) {
    clearTimeout(introTimer);
    introTimer = undefined;
  }
};

onMounted(() => {
  introTimer = window.setTimeout(() => {
    showIntro.value = false;
  }, 1500);

  if (!heroEl.value) return;
  heroEl.value.addEventListener('mousemove', setGlow, { passive: true });
  heroEl.value.addEventListener('mouseleave', resetGlow, { passive: true });
});

onBeforeUnmount(() => {
  if (introTimer) {
    clearTimeout(introTimer);
    introTimer = undefined;
  }
  if (!heroEl.value) return;
  heroEl.value.removeEventListener('mousemove', setGlow);
  heroEl.value.removeEventListener('mouseleave', resetGlow);
  cancelAnimationFrame(raf);
});
</script>

