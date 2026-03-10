<template>
  <div class="chat-page">
    <div class="chat-card">
      <header class="chat-header">
        <div>
          <h1 class="chat-title">{{ title }}</h1>
          <p class="chat-subtitle">{{ subtitle }}</p>
        </div>
        <div class="chat-id">
          会话 ID：
          <span>{{ enableChatId ? chatId : '—' }}</span>
        </div>
      </header>

      <section class="chat-body" ref="messageContainer">
        <div v-if="messages.length === 0" class="chat-empty">
          <p>还没有对话，先发一句话开始吧～</p>
        </div>
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="chat-message-row"
          :class="msg.role === 'user' ? 'is-user' : 'is-ai'"
        >
          <div class="avatar" :class="msg.role === 'user' ? 'avatar-user' : 'avatar-ai'">
            <img
              v-if="msg.role === 'user' && userAvatar"
              class="avatar-img"
              :src="userAvatar"
              :alt="userLabel"
              loading="lazy"
            />
            <img
              v-else-if="msg.role !== 'user' && aiAvatar"
              class="avatar-img"
              :src="aiAvatar"
              :alt="aiLabel"
              loading="lazy"
            />
            <span v-else>{{ msg.role === 'user' ? userLabel : aiLabel }}</span>
          </div>
          <div class="bubble">
            <div class="bubble-content">
              <pre>{{ msg.content }}</pre>
            </div>
          </div>
        </div>
      </section>

      <footer class="chat-footer">
        <form class="chat-input-row" @submit.prevent="handleSend">
          <textarea
            v-model="input"
            class="chat-input"
            :placeholder="placeholder"
            rows="2"
            @keydown.enter.exact.prevent="handleSend"
          />
          <div class="chat-actions">
            <button
              type="button"
              class="secondary-btn"
              @click="handleReset"
              :disabled="loading"
            >
              新建会话
            </button>
            <button type="submit" class="primary-btn" :disabled="!input.trim() || loading">
              {{ loading ? 'AI 思考中…' : '发送' }}
            </button>
          </div>
        </form>
      </footer>
    </div>
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue';

const props = defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' },
  placeholder: { type: String, default: '请输入你的消息，回车发送' },
  userAvatar: { type: String, default: '' },
  aiAvatar: { type: String, default: '' },
  userLabel: { type: String, default: '我' },
  aiLabel: { type: String, default: 'AI' },
  /**
   * SSE 请求函数，由具体页面注入
   * (message: string, chatId: string, onChunk: (chunk: string) => void, onComplete: () => void, onError: (e: any) => void) => void
   */
  sendBySse: { type: Function, required: true },
  enableChatId: { type: Boolean, default: true }
});

const messageContainer = ref(null);
const messages = ref([]);
const input = ref('');
const chatId = ref('');
const loading = ref(false);
let currentEventSource = null;

const generateChatId = () => {
  if (window.crypto && window.crypto.randomUUID) {
    return window.crypto.randomUUID();
  }
  return 'chat_' + Date.now() + '_' + Math.random().toString(16).slice(2);
};

const scrollToBottom = () => {
  requestAnimationFrame(() => {
    if (messageContainer.value) {
      messageContainer.value.scrollTop = messageContainer.value.scrollHeight;
    }
  });
};

const handleSend = () => {
  const text = input.value.trim();
  if (!text || loading.value) return;

  // 关闭上一次 SSE
  if (currentEventSource) {
    currentEventSource.close();
    currentEventSource = null;
  }

  const cid = props.enableChatId ? chatId.value : '';

  const userMsg = {
    id: Date.now() + '_u',
    role: 'user',
    content: text
  };
  messages.value.push(userMsg);

  const aiMsg = {
    id: Date.now() + '_ai',
    role: 'ai',
    content: ''
  };
  messages.value.push(aiMsg);
  // 一定要通过响应式数组里的元素来更新内容，保证 Vue 能追踪到变更
  const aiIndex = messages.value.length - 1;

  input.value = '';
  loading.value = true;
  scrollToBottom();

  const onChunk = (chunk) => {
    if (!chunk) return;
    // 通过响应式数组元素来更新，确保触发视图刷新
    const target = messages.value[aiIndex];
    if (!target) return;
    target.content += chunk;
    scrollToBottom();
  };

  const onComplete = () => {
    loading.value = false;
    currentEventSource = null;
  };

  const onError = () => {
    loading.value = false;
    currentEventSource = null;
  };

  currentEventSource = props.sendBySse(text, cid, onChunk, onComplete, onError);
};

const handleReset = () => {
  messages.value = [];
  if (props.enableChatId) {
    chatId.value = generateChatId();
  }
};

onMounted(() => {
  if (props.enableChatId) {
    chatId.value = generateChatId();
  }
});

onBeforeUnmount(() => {
  if (currentEventSource) {
    currentEventSource.close();
    currentEventSource = null;
  }
});

watch(
  () => props.enableChatId,
  (val) => {
    if (val && !chatId.value) {
      chatId.value = generateChatId();
    }
  }
);
</script>

