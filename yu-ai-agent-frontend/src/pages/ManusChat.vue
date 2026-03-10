<template>
  <ChatLayout
    title="AI 超级智能体"
    subtitle="具备工具调用与推理能力的通用智能体"
    placeholder="请输入你的问题或任务描述…"
    :user-avatar="userAvatar"
    :ai-avatar="aiAvatar"
    user-label="我"
    ai-label="智能体"
    :send-by-sse="sendBySse"
    :enable-chat-id="false"
  />
</template>

<script setup>
import ChatLayout from '../components/ChatLayout.vue';
import userAvatar from '../assets/avatars/user.svg';
import aiAvatar from '../assets/avatars/manus.svg';

const sendBySse = (message, _chatId, onChunk, onComplete, onError) => {
  if (!message) return null;

  const params = new URLSearchParams();
  params.append('message', message);

  const url = `http://localhost:8123/api/ai/manus/chat?${params.toString()}`;

  const es = new EventSource(url);

  es.onmessage = (event) => {
    if (event.data === '[DONE]') {
      es.close();
      onComplete && onComplete();
      return;
    }
    const text = event.data || '';
    if (!text) return;
    // 每个智能体步骤之间增加一个空行作为视觉间隔
    onChunk && onChunk(text + '\n\n');
  };

  es.onerror = () => {
    es.close();
    onError && onError();
  };

  return es;
};
</script>

