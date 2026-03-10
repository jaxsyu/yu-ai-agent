import { createRouter, createWebHistory } from 'vue-router';
import Home from '../pages/Home.vue';
import LoveChat from '../pages/LoveChat.vue';
import ManusChat from '../pages/ManusChat.vue';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home,
    meta: {
      title: 'Yu AI Agent｜赛博极客 AI 应用集',
      description: '狂拽酷炫的 AI 应用集：恋爱大师与超级智能体，SSE 流式对话，实时逐步展示。'
    }
  },
  {
    path: '/love',
    name: 'LoveChat',
    component: LoveChat,
    meta: {
      title: 'AI 恋爱大师｜Yu AI Agent',
      description: '聊天室风格的 AI 恋爱大师：SSE 流式输出，实时对话与情感建议。'
    }
  },
  {
    path: '/manus',
    name: 'ManusChat',
    component: ManusChat,
    meta: {
      title: 'AI 超级智能体｜Yu AI Agent',
      description: '超级智能体分步骤执行：每一步 SSE 返回，聊天界面分段展示。'
    }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

const upsertMeta = (nameOrProp, value, isProperty = false) => {
  const attr = isProperty ? 'property' : 'name';
  let el = document.head.querySelector(`meta[${attr}="${nameOrProp}"]`);
  if (!el) {
    el = document.createElement('meta');
    el.setAttribute(attr, nameOrProp);
    document.head.appendChild(el);
  }
  el.setAttribute('content', value);
};

router.afterEach((to) => {
  const title = to.meta?.title || 'Yu AI Agent';
  const description = to.meta?.description || 'Yu AI Agent：AI 恋爱大师与 AI 超级智能体的流式对话体验。';

  document.title = title;
  upsertMeta('description', description);
  upsertMeta('og:title', title, true);
  upsertMeta('og:description', description, true);
});

export default router;

