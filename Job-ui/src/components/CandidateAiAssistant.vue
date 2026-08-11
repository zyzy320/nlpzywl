<template>
  <div ref="assistantRootRef" class="candidate-assistant" :class="{ open: panelOpen, dragging }" :style="assistantPositionStyle">
    <transition name="assistant-panel">
      <aside v-if="panelOpen" class="assistant-panel" aria-label="求职智能助手">
        <header class="assistant-head" @pointerdown="startDrag">
          <div class="assistant-identity">
            <span class="assistant-avatar"><img :src="mascotUrl" alt="小职助手" /></span>
            <div><strong>小职助手</strong><small><i></i> 在线 · 可询问页面与求职问题</small></div>
          </div>
          <div class="head-actions" @pointerdown.stop>
            <button type="button" title="清空对话" @click="clearMessages"><i class="fas fa-rotate-left"></i></button>
            <button type="button" title="收起" @click="panelOpen = false"><i class="fas fa-minus"></i></button>
          </div>
        </header>

        <div ref="messageListRef" class="assistant-messages">
          <div v-for="message in messages" :key="message.id" class="assistant-message" :class="message.role">
            <span v-if="message.role === 'assistant'" class="message-avatar"><img :src="mascotUrl" alt="" /></span>
            <div class="message-body">
              <p>{{ message.content }}</p>
              <button v-if="message.target" type="button" class="navigate-button" @click="navigateTo(message.target)">
                带我前往 <i class="fas fa-arrow-right"></i>
              </button>
              <button v-if="message.role === 'assistant' && speechSupported" type="button" class="speak-button" :class="{ active: spokenMessageId === message.id }" @click="speak(message.content, message.id)">
                <i :class="spokenMessageId === message.id ? 'fas fa-wave-square' : 'fas fa-play'"></i>
                {{ spokenMessageId === message.id ? '播放中' : '朗读' }}
              </button>
            </div>
          </div>
          <div v-if="loading" class="assistant-message assistant"><span class="message-avatar"><img :src="mascotUrl" alt="" /></span><div class="thinking"><i></i><i></i><i></i></div></div>
          <div v-if="messages.length <= 1" class="assistant-suggestions">
            <small>你可以这样问我</small>
            <button v-for="suggestion in suggestions" :key="suggestion" type="button" @click="sendSuggestion(suggestion)"><i class="fas fa-arrow-up-right"></i>{{ suggestion }}</button>
          </div>
        </div>

        <footer class="assistant-composer">
          <div v-if="recognizing" class="listening"><i></i> 正在听，请说话…</div>
          <div class="composer-row">
            <button class="voice-button" :class="{ active: recognizing }" type="button" :title="recognitionSupported ? '语音输入' : '当前浏览器不支持语音输入'" @click="toggleRecognition">
              <i :class="recognizing ? 'fas fa-stop' : 'fas fa-microphone'"></i>
            </button>
            <textarea v-model="draft" rows="1" placeholder="问我某个功能在哪里…" @keydown.enter.exact.prevent="send"></textarea>
            <button class="send-button" type="button" :disabled="loading || !draft.trim()" @click="send"><i class="fas fa-arrow-up"></i></button>
          </div>
          <div class="composer-note"><span>当前页面：{{ currentPageName }}</span><button v-if="speaking" type="button" @click="stopSpeaking"><i class="fas fa-volume-xmark"></i> 停止播报</button></div>
        </footer>
      </aside>
    </transition>

    <button class="assistant-trigger" :class="{ mascot: !panelOpen }" type="button" :aria-label="panelOpen ? '收起求职助手' : '打开求职助手'" @pointerdown="startDrag" @click="togglePanel">
      <i v-if="panelOpen" class="fas fa-xmark"></i>
      <img v-else :src="mascotUrl" alt="小职助手" />
      <span v-if="!panelOpen && unread">{{ unread }}</span>
    </button>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { askAgent } from '@/api/agents';
import mascotUrl from '@/assets/images/assistant/xiaozhi-robot.png';

const SESSION_KEY = 'candidate-ai-assistant-session-v1';
const POSITION_KEY = 'candidate-ai-assistant-position-v1';
const route = useRoute();
const router = useRouter();
const panelOpen = ref(false);
const draft = ref('');
const loading = ref(false);
const recognizing = ref(false);
const speaking = ref(false);
const spokenMessageId = ref(null);
const unread = ref(0);
const messageListRef = ref(null);
const assistantRootRef = ref(null);
const dragging = ref(false);
const assistantPosition = ref(loadPosition());
let dragStart = null;
let dragMoved = false;
let recognition = null;

const pages = [
  { name: '首页', path: '/candidate', keywords: ['首页', '主页'], description: '查看综合匹配分、补强技能、推荐岗位和学习计划。' },
  { name: '简历中心', path: '/candidate/resume-intent', keywords: ['简历中心', '简历', '上传简历', '生成简历', '当前简历'], description: '上传、生成、管理简历，并设置当前用于匹配的简历。' },
  { name: '个人画像', path: '/candidate/profile-beta', keywords: ['个人画像', '技能画像', '画像', '技能图谱'], description: '查看从当前简历解析出的经历、技能结构与推荐岗位。' },
  { name: '性格测试', path: '/candidate/personality', keywords: ['性格测试', '性格', 'mbti', '人格'], description: '完成简版 MBTI 测试并查看职业偏好岗位。' },
  { name: '岗位列表', path: '/jobs', keywords: ['岗位列表', '找工作', '岗位', '职位', '工作机会'], description: '浏览、筛选岗位并查看岗位详情。' },
  { name: '人岗匹配', path: '/candidate/jobParse', keywords: ['人岗匹配', '匹配', '匹配度', '能力差距', '学习计划'], description: '选择简历和岗位，查看匹配评估、技能差距及学习计划。' },
  { name: '课程学习', path: '/candidate/course-learning', keywords: ['课程学习', '课程', '学习进度', '视频'], description: '查看学习任务、课程视频与阶段完成进度。' },
  { name: 'AI 智能体', path: '/candidate/agents', keywords: ['ai智能体', '智能体', '职业规划'], description: '使用职业规划等专项 AI Agent。' },
  { name: '个人中心', path: '/candidate-center/profile', keywords: ['个人中心', '账户信息', '投递记录', '已投递'], description: '查看账户、求职信息和已投递岗位。' },
];

function initialMessages() {
  try {
    const saved = JSON.parse(sessionStorage.getItem(SESSION_KEY) || '[]');
    if (Array.isArray(saved) && saved.length) {
      return saved.slice(-30).map((message) => ({
        ...message,
        content: message.role === 'assistant' ? cleanAssistantText(message.content) : message.content,
      }));
    }
  } catch { /* 使用欢迎语 */ }
  return [{ id: Date.now(), role: 'assistant', content: '你好，我是小职助手。你可以问我“人岗匹配在哪里”，也可以咨询简历、岗位和学习计划。' }];
}
const messages = ref(initialMessages());
const suggestions = ['人岗匹配在哪里？', '怎么设置当前简历？', '在哪里看已投递岗位？'];
const currentPage = computed(() => {
  const exact = pages.find((page) => route.path === page.path);
  if (exact) return exact;
  return [...pages]
    .sort((left, right) => right.path.length - left.path.length)
    .find((page) => route.path.startsWith(`${page.path}/`));
});
const currentPageName = computed(() => currentPage.value?.name || route.meta?.title || '求职者端');
const recognitionSupported = computed(() => Boolean(window.SpeechRecognition || window.webkitSpeechRecognition));
const speechSupported = computed(() => 'speechSynthesis' in window);
const assistantPositionStyle = computed(() => ({ right: `${assistantPosition.value.right}px`, bottom: `${assistantPosition.value.bottom}px` }));

watch(messages, (value) => {
  sessionStorage.setItem(SESSION_KEY, JSON.stringify(value.slice(-30)));
  nextTick(scrollToBottom);
}, { deep: true });
watch(panelOpen, (open) => { if (open) { unread.value = 0; nextTick(scrollToBottom); } });

function scrollToBottom() {
  if (messageListRef.value) messageListRef.value.scrollTop = messageListRef.value.scrollHeight;
}
function loadPosition() {
  try {
    const saved = JSON.parse(sessionStorage.getItem(POSITION_KEY) || '{}');
    if (Number.isFinite(saved.right) && Number.isFinite(saved.bottom)) return saved;
  } catch { /* 使用默认位置 */ }
  return { right: 22, bottom: 24 };
}
function togglePanel() {
  if (dragMoved) {
    dragMoved = false;
    return;
  }
  panelOpen.value = !panelOpen.value;
  nextTick(keepInsideViewport);
}
function startDrag(event) {
  if (event.button !== 0) return;
  const rect = assistantRootRef.value?.getBoundingClientRect();
  if (!rect) return;
  event.preventDefault();
  dragging.value = true;
  dragMoved = false;
  dragStart = {
    pointerX: event.clientX,
    pointerY: event.clientY,
    right: window.innerWidth - rect.right,
    bottom: window.innerHeight - rect.bottom,
  };
  window.addEventListener('pointermove', moveDrag);
  window.addEventListener('pointerup', endDrag, { once: true });
}
function moveDrag(event) {
  if (!dragStart || !assistantRootRef.value) return;
  const dx = event.clientX - dragStart.pointerX;
  const dy = event.clientY - dragStart.pointerY;
  if (Math.abs(dx) + Math.abs(dy) > 4) dragMoved = true;
  const rect = assistantRootRef.value.getBoundingClientRect();
  assistantPosition.value = {
    right: Math.min(Math.max(8, window.innerWidth - rect.width - 8), Math.max(8, dragStart.right - dx)),
    bottom: Math.min(Math.max(8, window.innerHeight - rect.height - 8), Math.max(8, dragStart.bottom - dy)),
  };
}
function endDrag() {
  dragging.value = false;
  dragStart = null;
  window.removeEventListener('pointermove', moveDrag);
  sessionStorage.setItem(POSITION_KEY, JSON.stringify(assistantPosition.value));
}
function keepInsideViewport() {
  const rect = assistantRootRef.value?.getBoundingClientRect();
  if (!rect) return;
  assistantPosition.value = {
    right: Math.min(Math.max(8, window.innerWidth - rect.width - 8), Math.max(8, assistantPosition.value.right)),
    bottom: Math.min(Math.max(8, window.innerHeight - rect.height - 8), Math.max(8, assistantPosition.value.bottom)),
  };
}
function addMessage(role, content, target = '') {
  const displayContent = role === 'assistant' ? cleanAssistantText(content) : content;
  messages.value.push({ id: `${Date.now()}-${Math.random()}`, role, content: displayContent, target });
  if (role === 'assistant' && !panelOpen.value) unread.value += 1;
}
function cleanAssistantText(value) {
  return String(value || '')
    .replace(/\r\n/g, '\n')
    .replace(/^\s{0,3}#{1,6}\s*/gm, '')
    .replace(/\*\*([\s\S]*?)\*\*/g, '$1')
    .replace(/__([\s\S]*?)__/g, '$1')
    .replace(/~~([\s\S]*?)~~/g, '$1')
    .replace(/`{1,3}([^`]+)`{1,3}/g, '$1')
    .replace(/\[([^\]]+)]\(([^)]+)\)/g, '$1（$2）')
    .replace(/^\s*>\s?/gm, '')
    .replace(/^\s*[-*+]\s+/gm, '• ')
    .replace(/\\([#*_`~>])/g, '$1')
    .replace(/\n{3,}/g, '\n\n')
    .trim();
}
function findNavigationIntent(content) {
  const normalized = content.toLowerCase().replace(/\s+/g, '');
  const locationIntent = /哪里|在哪|怎么去|打开|进入|跳转|找到/.test(normalized);
  const page = pages
    .map((item) => ({
      item,
      score: Math.max(0, ...item.keywords
        .map((keyword) => keyword.toLowerCase().replace(/\s+/g, ''))
        .filter((keyword) => normalized.includes(keyword))
        .map((keyword) => keyword.length)),
    }))
    .sort((left, right) => right.score - left.score)
    .find((entry) => entry.score > 0)?.item;
  return page && locationIntent ? page : null;
}
function findHelpIntent(content) {
  const normalized = content.toLowerCase();
  if (/当前简历|默认简历/.test(normalized) && /怎么|如何|设置/.test(normalized)) {
    return { content: '进入“简历中心”，在“我的简历”列表中找到目标简历，点击“设为当前简历”。设置后，顶部会优先展示这份简历，人岗匹配也会默认使用它。', target: '/candidate/resume-intent' };
  }
  if (/已投递|投递记录/.test(normalized)) {
    return { content: '已投递岗位位于“个人中心”页面下方，卡片中会显示投递岗位、使用的简历和投递状态。', target: '/candidate-center/profile' };
  }
  return null;
}
async function send() {
  const content = draft.value.trim();
  if (!content || loading.value) return;
  addMessage('user', content);
  draft.value = '';
  const navigation = findNavigationIntent(content);
  if (navigation) {
    addMessage('assistant', `${navigation.name}在顶部导航对应入口中。${navigation.description}`, navigation.path);
    return;
  }
  const localHelp = findHelpIntent(content);
  if (localHelp) {
    addMessage('assistant', localHelp.content, localHelp.target);
    return;
  }
  loading.value = true;
  try {
    const response = await askAgent('career-planner', {
      message: content,
      context: {
        currentPath: route.fullPath,
        currentPage: currentPageName.value,
        responseStyle: '使用简洁中文纯文本回答，不使用 Markdown，不输出井号、星号、反引号或代码块标记。',
        availablePages: pages.map(({ name, path, description }) => ({ name, path, description })),
      },
      history: messages.value.slice(-8).map(({ role, content: text }) => ({ role, content: text })),
    });
    const answer = response?.content || response?.answer || response?.message || '我暂时没有得到有效回答，请换一种方式描述。';
    addMessage('assistant', String(answer));
  } catch {
    addMessage('assistant', '智能问答服务暂时没有响应。你仍可以问我某个页面在哪里，我会直接带你前往。');
  } finally {
    loading.value = false;
  }
}
function sendSuggestion(text) { draft.value = text; send(); }
async function navigateTo(path) {
  if (route.path === path) {
    ElMessage.success('你已经在这个页面了');
    return;
  }
  await router.push(path);
  ElMessage.success(`已为你打开${pages.find((page) => page.path === path)?.name || '目标页面'}`);
}
function toggleRecognition() {
  if (!recognitionSupported.value) {
    ElMessage.warning('当前浏览器不支持语音输入，建议使用最新版 Chrome 或 Edge');
    return;
  }
  if (recognizing.value) { recognition?.stop(); return; }
  const Recognition = window.SpeechRecognition || window.webkitSpeechRecognition;
  recognition = new Recognition();
  recognition.lang = 'zh-CN';
  recognition.interimResults = true;
  recognition.continuous = false;
  recognition.onstart = () => { recognizing.value = true; };
  recognition.onresult = (event) => { draft.value = Array.from(event.results).map((result) => result[0].transcript).join(''); };
  recognition.onerror = () => { recognizing.value = false; ElMessage.warning('没有识别到有效语音，请重试'); };
  recognition.onend = () => { recognizing.value = false; };
  recognition.start();
}
function speak(text, messageId) {
  if (!speechSupported.value) return;
  if (spokenMessageId.value === messageId) {
    stopSpeaking();
    return;
  }
  window.speechSynthesis.cancel();
  const utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = 'zh-CN';
  const voices = window.speechSynthesis.getVoices();
  utterance.voice = voices.find((voice) => /Xiaoxiao|晓晓|Tingting|婷婷|Huihui|Chinese/i.test(`${voice.name} ${voice.lang}`))
    || voices.find((voice) => /^zh(-|_)/i.test(voice.lang))
    || null;
  utterance.rate = 0.94;
  utterance.pitch = 1.04;
  utterance.volume = 1;
  utterance.onstart = () => { speaking.value = true; spokenMessageId.value = messageId; };
  utterance.onend = () => { speaking.value = false; spokenMessageId.value = null; };
  utterance.onerror = () => { speaking.value = false; spokenMessageId.value = null; };
  window.speechSynthesis.speak(utterance);
}
function stopSpeaking() { window.speechSynthesis?.cancel(); speaking.value = false; spokenMessageId.value = null; }
async function clearMessages() {
  try {
    await ElMessageBox.confirm('确定清空当前客服对话吗？', '清空对话', { type: 'warning' });
    messages.value = [{ id: Date.now(), role: 'assistant', content: '对话已经清空。请问你想找哪个功能？' }];
    sessionStorage.removeItem(SESSION_KEY);
  } catch { /* 用户取消 */ }
}
onBeforeUnmount(() => {
  recognition?.stop();
  stopSpeaking();
  window.removeEventListener('pointermove', moveDrag);
  window.removeEventListener('pointerup', endDrag);
});
</script>

<style scoped>
.candidate-assistant{position:fixed;right:22px;bottom:24px;z-index:3000;color:#183f4d;font-family:"Microsoft YaHei",sans-serif}.assistant-trigger{position:relative;display:grid;place-items:center;width:58px;height:58px;color:#fff;background:#0f879b;border:0;border-radius:50%;box-shadow:0 12px 30px rgba(12,86,101,.28);cursor:pointer;transition:.25s ease}.assistant-trigger:hover{transform:translateY(-3px);background:#0b7285}.assistant-trigger>i{font-size:21px}.assistant-trigger>span{position:absolute;top:-3px;right:-2px;display:grid;place-items:center;min-width:19px;height:19px;padding:0 4px;color:#fff;background:#ef725f;border:2px solid #fff;border-radius:10px;font-size:9px;font-weight:800}.assistant-trigger>em{position:absolute;right:68px;padding:7px 10px;color:#fff;background:#183f4d;border-radius:5px;font-size:10px;font-style:normal;font-weight:700;white-space:nowrap;opacity:0;transform:translateX(6px);transition:.2s ease}.assistant-trigger:hover>em{opacity:1;transform:none}.candidate-assistant.open .assistant-trigger{width:42px;height:42px;margin:10px 7px 0 auto}.assistant-panel{display:flex;flex-direction:column;width:min(390px,calc(100vw - 28px));height:min(650px,calc(100vh - 105px));overflow:hidden;background:#fff;border:1px solid #cfe1e5;border-radius:18px;box-shadow:0 22px 65px rgba(20,62,75,.2)}.assistant-head{display:flex;align-items:center;justify-content:space-between;padding:17px 18px;background:#edf8f8;border-bottom:1px solid #d8e9ec}.assistant-identity,.head-actions{display:flex;align-items:center;gap:10px}.assistant-avatar,.message-avatar{display:grid;place-items:center;flex:0 0 auto;color:#fff;background:#0f879b}.assistant-avatar{width:39px;height:39px;border-radius:12px}.assistant-identity strong{display:block;font-size:14px}.assistant-identity small{display:flex;align-items:center;gap:5px;margin-top:3px;color:#708890;font-size:9px}.assistant-identity small i{width:6px;height:6px;background:#2daf7d;border-radius:50%}.head-actions button{display:grid;place-items:center;width:30px;height:30px;color:#58717a;background:transparent;border:0;border-radius:50%;cursor:pointer}.head-actions button:hover{background:#dceff1}.assistant-messages{flex:1;padding:17px;overflow-y:auto;background:#f8fbfb}.assistant-message{display:flex;align-items:flex-start;gap:8px;margin-bottom:14px}.assistant-message.user{justify-content:flex-end}.message-avatar{width:25px;height:25px;border-radius:8px;font-size:9px}.message-body{position:relative;max-width:82%}.message-body p{margin:0;padding:10px 12px;color:#3b5964;background:#fff;border:1px solid #dce8eb;border-radius:4px 13px 13px;font-size:12px;line-height:1.65;white-space:pre-wrap}.assistant-message.user .message-body p{color:#fff;background:#117f93;border-color:#117f93;border-radius:13px 4px 13px}.navigate-button{margin-top:7px;padding:7px 10px;color:#0d7d91;background:#e6f5f6;border:0;border-radius:7px;font-size:10px;font-weight:800;cursor:pointer}.navigate-button i{margin-left:5px}.speak-button{position:absolute;right:-24px;bottom:2px;color:#8ba0a7;background:transparent;border:0;font-size:10px;cursor:pointer}.thinking{display:flex;gap:4px;padding:12px;background:#fff;border:1px solid #dce8eb;border-radius:4px 13px 13px}.thinking i{width:5px;height:5px;background:#71aab3;border-radius:50%;animation:thinking 1s infinite}.thinking i:nth-child(2){animation-delay:.15s}.thinking i:nth-child(3){animation-delay:.3s}@keyframes thinking{50%{transform:translateY(-4px)}}.assistant-suggestions{display:flex;flex-wrap:wrap;gap:6px;padding:0 17px 12px;background:#f8fbfb}.assistant-suggestions button{padding:7px 9px;color:#4c6d77;background:#fff;border:1px solid #d5e5e8;border-radius:12px;font-size:9px;cursor:pointer}.assistant-suggestions button:hover{color:#0d7d91;border-color:#79bdc7}.assistant-composer{padding:12px 14px;background:#fff;border-top:1px solid #e0ebed}.composer-row{display:flex;align-items:flex-end;gap:7px;padding:7px;background:#f3f8f9;border:1px solid #d5e4e7;border-radius:13px}.composer-row:focus-within{border-color:#66b3bf;box-shadow:0 0 0 3px rgba(37,155,173,.1)}.composer-row textarea{flex:1;max-height:80px;padding:6px 4px;color:#294955;font:inherit;font-size:12px;line-height:1.5;resize:none;background:transparent;border:0;outline:0}.voice-button,.send-button{display:grid;place-items:center;flex:0 0 auto;width:32px;height:32px;border:0;border-radius:9px;cursor:pointer}.voice-button{color:#54737e;background:#e3eef0}.voice-button.active{color:#fff;background:#e46e60}.send-button{color:#fff;background:#0f879b}.send-button:disabled{cursor:not-allowed;opacity:.4}.listening{margin-bottom:7px;color:#d65d50;font-size:9px;font-weight:700}.listening i{display:inline-block;width:7px;height:7px;margin-right:5px;background:#e46e60;border-radius:50%;animation:pulse 1s infinite}@keyframes pulse{50%{box-shadow:0 0 0 5px rgba(228,110,96,.15)}}.composer-note{display:flex;justify-content:space-between;margin-top:7px;color:#8a9ba1;font-size:8px}.composer-note button{padding:0;color:#d35d51;background:transparent;border:0;font-size:8px;cursor:pointer}.assistant-panel-enter-active,.assistant-panel-leave-active{transition:.3s cubic-bezier(.16,1,.3,1)}.assistant-panel-enter-from,.assistant-panel-leave-to{opacity:0;transform:translateY(15px) scale(.97);transform-origin:bottom right}@media(max-width:600px){.candidate-assistant{right:12px;bottom:14px}.assistant-panel{height:calc(100vh - 80px);border-radius:14px}.assistant-trigger{width:52px;height:52px}}
.candidate-assistant.dragging{user-select:none}.assistant-trigger,.assistant-head{cursor:grab;touch-action:none}.candidate-assistant.dragging .assistant-trigger,.candidate-assistant.dragging .assistant-head{cursor:grabbing}.assistant-trigger.mascot{width:80px;height:80px;overflow:visible;background:transparent;border:0;box-shadow:none}.assistant-trigger.mascot:hover{background:transparent}.assistant-trigger.mascot>img{width:90px;height:90px;object-fit:contain;pointer-events:none;filter:drop-shadow(0 8px 8px rgba(24,83,139,.25))}.assistant-avatar,.message-avatar{overflow:hidden;background:#e8f4fb}.assistant-avatar img,.message-avatar img{width:118%;height:118%;object-fit:contain}.message-avatar{width:31px;height:31px}.candidate-assistant.open .assistant-trigger img{display:none}
.assistant-panel{width:min(410px,calc(100vw - 28px));height:min(610px,calc(100vh - 92px));border:1px solid rgba(187,215,221,.78);border-radius:24px;box-shadow:0 24px 70px rgba(25,65,80,.22),0 3px 12px rgba(20,91,107,.08)}.assistant-head{padding:15px 17px;background:linear-gradient(135deg,#f1fbfb 0%,#e7f5f7 58%,#edf5fb 100%);border-bottom:1px solid rgba(189,219,224,.75)}.assistant-avatar{width:46px;height:46px;background:transparent;border-radius:14px}.assistant-identity{gap:12px}.assistant-identity strong{font-size:15px;letter-spacing:.2px}.assistant-identity small{margin-top:4px;color:#68828b;font-size:9px}.head-actions button{width:32px;height:32px;color:#55717b;background:rgba(255,255,255,.55)}.head-actions button:hover{color:#0e8297;background:#fff}.assistant-messages{padding:20px 18px 16px;background:linear-gradient(180deg,#f8fbfc 0%,#f4f9fa 100%)}.assistant-message{gap:10px;margin-bottom:16px}.message-avatar{width:34px;height:34px;background:transparent;border-radius:10px}.message-body{max-width:calc(100% - 48px)}.message-body p{padding:12px 14px;color:#304e5a;background:#fff;border:1px solid #dbe8eb;border-radius:5px 17px 17px 17px;font-size:12px;line-height:1.72;box-shadow:0 5px 15px rgba(29,75,90,.045)}.assistant-message.user .message-body p{background:linear-gradient(135deg,#12889c,#11798d);border:0;border-radius:17px 5px 17px 17px;box-shadow:0 6px 16px rgba(17,126,146,.16)}.speak-button{position:static;display:inline-flex;align-items:center;gap:5px;margin:7px 0 0 3px;padding:5px 8px;color:#6c8790;background:transparent;border:0;border-radius:9px;font-size:8px;cursor:pointer}.speak-button:hover,.speak-button.active{color:#0e8297;background:#e4f2f4}.speak-button.active i{animation:soundWave .8s ease-in-out infinite alternate}@keyframes soundWave{to{transform:scaleY(.65)}}.navigate-button{margin:8px 0 0 3px;padding:7px 10px;border-radius:9px}.assistant-suggestions{display:grid;grid-template-columns:1fr 1fr;gap:7px;margin:4px 0 0 44px;padding:0;background:transparent}.assistant-suggestions small{grid-column:1/-1;margin-bottom:2px;color:#81959c;font-size:8px;letter-spacing:.3px}.assistant-suggestions button{display:flex;align-items:center;gap:6px;padding:9px 10px;text-align:left;color:#496b77;background:rgba(255,255,255,.86);border:1px solid #d7e6e9;border-radius:11px;font-size:9px;line-height:1.35}.assistant-suggestions button:last-child{grid-column:1/-1}.assistant-suggestions button i{color:#1590a3;font-size:8px}.assistant-suggestions button:hover{color:#0d7d91;background:#fff;border-color:#77bec9;transform:translateY(-1px)}.assistant-composer{padding:12px 14px 11px;background:#fff;border-top:1px solid #e2ecee}.composer-row{padding:6px;background:#f3f8f9;border-color:#d3e3e6;border-radius:15px}.composer-row textarea{padding:7px 5px;font-size:12px}.voice-button,.send-button{width:35px;height:35px;border-radius:11px}.voice-button{color:#3f6b78;background:#e1eef1}.send-button{background:linear-gradient(145deg,#31a6b7,#16869b);box-shadow:0 5px 12px rgba(22,134,155,.2)}.composer-note{align-items:center;margin-top:8px}.composer-note>span{padding:4px 7px;color:#748b93;background:#f2f7f8;border-radius:7px}.thinking{border-radius:5px 17px 17px 17px;box-shadow:0 5px 15px rgba(29,75,90,.045)}@media(max-width:600px){.assistant-panel{width:calc(100vw - 24px);height:calc(100vh - 74px);border-radius:18px}.assistant-suggestions{grid-template-columns:1fr;margin-left:44px}.assistant-suggestions button:last-child{grid-column:auto}}
</style>
