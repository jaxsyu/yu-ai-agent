<template>
  <ChatLayout
    title="AI 恋爱大师"
    subtitle="专注情感交流与分析的对话助手"
    placeholder="请输入你的感情困惑或想说的话…"
    :user-avatar="userAvatar"
    :ai-avatar="aiAvatar"
    user-label="我"
    ai-label="恋爱大师"
    :send-by-sse="sendBySse"
    :enable-chat-id="true"
  />
</template>

<script setup>
import ChatLayout from '../components/ChatLayout.vue';
import userAvatar from '../assets/avatars/user.svg';
import aiAvatar from '../assets/avatars/love.svg';

const sendBySse = (message, chatId, onChunk, onComplete, onError) => {
  if (!message) return null;

  const params = new URLSearchParams();
  params.append('message', message);
  if (chatId) {
    params.append('chatId', chatId);
  }

  const url = `http://localhost:8123/api/ai/love_app/chat/sse?${params.toString()}`;

  const es = new EventSource(url);

  es.onmessage = (event) => {
    // Spring WebFlux 默认将 Flux<String> 的每个元素作为一条 SSE 消息发送
    if (event.data === '[DONE]') {
      es.close();
      onComplete && onComplete();
      return;
    }
    onChunk && onChunk(event.data || '');
  };

  es.onerror = () => {
    es.close();
    onError && onError();
  };

  return es;
};
</script>

