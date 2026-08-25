<template>
  <div ref="wrapperRef" class="digital-human-wrapper" :class="{ expanded: panelOpen, dragging }" :style="wrapperPositionStyle">
    <transition name="narrator-panel">
      <div v-if="panelOpen" class="narrator-panel" @pointerdown="startDragHeader">
        <header class="narrator-header">
          <div class="human-info">
            <span class="human-avatar">
              <img :src="mascotUrl" alt="小职" />
              <span v-if="isSpeaking" class="speaking-indicator"></span>
            </span>
            <div>
              <strong>数据讲解员 · 小职</strong>
              <small>
                <i class="status-dot"></i>
                {{ isSpeaking ? '正在为您讲解...' : '在线 · 点击下方脚本开始讲解' }}
              </small>
            </div>
          </div>
          <div class="header-actions" @pointerdown.stop>
            <button type="button" title="清空进度" @click="resetScripts">
              <i class="fas fa-rotate-left"></i>
            </button>
            <button type="button" title="收起" @click="closePanel">
              <i class="fas fa-minus"></i>
            </button>
          </div>
        </header>

        <div class="narrator-body">
          <div class="current-script">
            <div class="script-label">
              <i class="fas fa-quote-left"></i>
              当前讲解内容
              <i class="fas fa-quote-right"></i>
            </div>
            <div class="script-content" :class="{ typing: isTyping }">
              {{ displayText || '点击下方脚本开始听我讲解数据治理全流程' }}
              <span v-if="isTyping" class="caret"></span>
            </div>
            <div v-if="activeScriptIndex >= 0 && !isTyping && speechSupported" class="speak-row">
              <button type="button" class="speak-button" :class="{ active: isSpeaking }" @click="toggleSpeechCurrent">
                <i :class="isSpeaking ? 'fas fa-volume-high' : 'fas fa-play'"></i>
                {{ isSpeaking ? '播放中' : '重新朗读' }}
              </button>
            </div>
          </div>

          <div class="script-list">
            <div class="list-title">
              <i class="fas fa-list-ul"></i>
              讲解脚本目录
            </div>
            <div class="script-items">
              <div
                v-for="(item, index) in scripts"
                :key="item.id"
                :class="['script-item', { active: activeScriptId === item.id, completed: completedScripts.has(item.id) }]"
                @click="playScript(index)"
              >
                <span class="item-index">{{ index + 1 }}</span>
                <div class="item-body">
                  <h4>{{ item.title }}</h4>
                  <p>{{ item.summary }}</p>
                </div>
                <span class="item-action">
                  <i v-if="activeScriptId === item.id && isSpeaking" class="fas fa-wave-square pulse"></i>
                  <i v-else-if="activeScriptId === item.id && isTyping" class="fas fa-keyboard pulse"></i>
                  <i v-else-if="completedScripts.has(item.id)" class="fas fa-check-circle"></i>
                  <i v-else class="fas fa-play-circle"></i>
                </span>
              </div>
            </div>
          </div>
        </div>

        <footer class="narrator-footer">
          <div v-if="isSpeaking || isTyping" class="progress-section">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: `${speechProgress}%` }"></div>
            </div>
            <div class="progress-info">
              <span>{{ scriptProgressText }}</span>
              <button type="button" class="stop-btn" @click="stopSpeaking">
                <i class="fas fa-stop"></i>
                停止
              </button>
            </div>
          </div>
          <div class="action-row">
            <button type="button" class="secondary-btn" @click="resetScripts">
              <i class="fas fa-redo"></i>
              重置进度
            </button>
            <button type="button" class="primary-btn" @click="playAllScripts" :disabled="isSpeaking || isTyping">
              <i class="fas fa-play"></i>
              {{ autoPlayMode ? '连续播放全部' : '播放全部' }}
            </button>
          </div>
          <div class="mode-switch">
            <label>
              <input type="checkbox" v-model="autoPlayMode" />
              <span>自动连续播放</span>
            </label>
            <label>
              <input type="checkbox" v-model="typingEffectEnabled" />
              <span>打字机效果</span>
            </label>
          </div>
        </footer>
      </div>
    </transition>

    <button
      class="human-trigger"
      :class="{ mascot: !panelOpen, 'bounce-attention': showAttentionBounce }"
      type="button"
      :aria-label="panelOpen ? '收起讲解员小职' : '打开讲解员小职'"
      @pointerdown="startDragTrigger"
      @click="togglePanel"
    >
      <i v-if="panelOpen" class="fas fa-xmark"></i>
      <img v-else :src="mascotUrl" alt="小职数据讲解员" />
      <span v-if="!panelOpen && unreadCount > 0" class="unread-badge">{{ unreadCount }}</span>
    </button>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, ref, watch } from 'vue';
import mascotUrl from '@/assets/images/assistant/xiaozhi-robot.png';

const props = defineProps({
  overview: {
    type: Object,
    default: () => ({}),
  },
  pipeline: {
    type: Array,
    default: () => [],
  },
  sourceTypes: {
    type: Array,
    default: () => [],
  },
});

const POSITION_KEY = 'digital-human-narrator-position-v1';

const wrapperRef = ref(null);
const panelOpen = ref(false);
const isSpeaking = ref(false);
const isTyping = ref(false);
const activeScriptId = ref(null);
const activeScriptIndex = ref(-1);
const completedScripts = ref(new Set());
const displayText = ref('');
const speechProgress = ref(0);
const autoPlayMode = ref(true);
const typingEffectEnabled = ref(true);
const unreadCount = ref(3);
const showAttentionBounce = ref(true);
const dragging = ref(false);
const wrapperPosition = ref(loadPosition());

let typingTimer = null;
let fullScriptText = '';
let typingIndex = 0;
let utterance = null;
let dragStart = null;
let dragMoved = false;

const scripts = computed(() => [
  {
    id: 'welcome',
    title: '欢迎语',
    summary: '介绍多源岗位智能治理与图谱构建定位',
    content: `您好！我是小职！欢迎来到多源岗位智能治理中心！

接下来由我为您讲解系统如何把招聘 JD、企业官网与行业趋势汇聚为岗位知识。数据经过清洗、标准化、交叉验证与人工审核，最终形成可追溯的岗位—能力图谱。

请跟随我的讲解，一起看数据如何从采集走向图谱，从岗位发现走向能力标准与动态演化。`,
  },
  {
    id: 'datasource',
    title: '数据来源概览',
    summary: '介绍系统对接的几大数据来源渠道',
    content: `首先，让我们了解数据从哪里来。

系统目前接入了${props.overview?.sourceCount || '多'}个数据源，其中${props.overview?.enabledSourceCount || '全部'}个处于启用状态。数据来源分为四大类：

第一类是招聘网站数据，这是岗位信息的主要来源，覆盖主流招聘平台的真实招聘需求；
第二类是企业官网数据，直接从企业官方招聘渠道获取一手岗位信息，保证数据真实性；
第三类是新闻媒体数据，用于捕捉行业趋势关键词，为新兴岗位判断提供背景支撑；
第四类是政策报告与API数据，作为补充数据源提供行业宏观视角。

这些多源数据相互交叉验证，共同构成了可靠的数据基础。`,
  },
  {
    id: 'pipeline',
    title: '数据处理流水线',
    summary: '讲解多源数据如何沉淀为岗位知识与能力图谱',
    content: `接下来是核心的数据处理流水线，一共分为五个关键步骤：

第一步，趋势采集。系统会定期爬取新闻媒体和行业报告，提取热点关键词形成趋势信号库，目前已积累${props.overview?.trendSignalCount || '大量'}条趋势信号。

第二步，原始爬取。针对招聘网站和企业官网进行岗位数据抓取，累计已采集${props.overview?.rawCount || '海量'}条原始数据。

第三步，清洗结构化。对原始HTML、JSON、文本等不同格式数据进行噪声清理、字段抽取、格式规范，提取出公司、地点、薪资、职责、要求等结构化字段。

第四步，质量与新兴度评分。从关键词命中、字段完整度、多源交叉验证、标准化去重四个维度进行综合评分，计算新兴度得分和质量分。

第五步，审核入库。经过评分筛选后的数据进入岗位库待审核，经管理员确认后形成可发布的岗位画像，并继续进入岗位—能力图谱与演化分析。

每一步都保留完整的来源追溯链，让岗位结论可信、可查、可修正。`,
  },
  {
    id: 'cleaning',
    title: '数据清洗详解',
    summary: '说明原始数据如何变成标准化岗位数据',
    content: `数据清洗是保障数据质量的关键环节，让我详细为您说明。

面对不同格式的原始数据，系统会执行以下清洗步骤：

首先是噪声清理，去除HTML标签、广告植入、无效字符等干扰信息；
然后是字段抽取，利用正则、模板匹配和NLP技术从非结构化文本中提取结构化字段；
接下来进行字段规范，将公司名、地点、薪资等统一格式，比如地点统一为"城市-区域"格式；
然后执行岗位去重，通过公司名+岗位名+地点生成去重键，避免同一岗位重复入库；
最后打上标签体系，从技能、行业、职级等多维度为岗位打标。

清洗前后的对照可以让您直观看到：一段杂乱的原始文本，最终会被整理成公司、地点、薪资、状态、标签一应俱全的标准化岗位数据。`,
  },
  {
    id: 'scoring',
    title: '评分逻辑揭秘',
    summary: '解析新兴度和质量分的计算规则',
    content: `您可能很好奇，岗位的"新兴度"是如何计算的？其实背后有一套透明的评分规则。

评分体系主要考虑四个维度：

第一个维度是关键词权重。当新闻趋势关键词、岗位标题、岗位标签中出现AI、大模型、芯片、低空经济等新兴词汇时，会提高新兴度得分。

第二个维度是字段完整度。公司、地点、薪资、职责、要求、标签越完整，质量分越高，低质量原始数据不会直接展示给用户。

第三个维度是多源交叉验证。同一岗位如果在多个数据源同时出现，说明市场需求真实存在，可信度会更高。

第四个维度是标准化与去重。经过归一化处理和去重验证的数据，会获得额外的质量加成。

通过这套综合评分体系，系统能够自动识别出真正的高潜力新兴岗位，辅助您做出更精准的判断。`,
  },
  {
    id: 'summary',
    title: '总结与建议',
    summary: '总结从多源数据到岗位—能力图谱的闭环价值',
    content: `最后，让我为您总结一下这套数据治理体系的核心价值。

从趋势发现到岗位标准发布，我们构建了完整的闭环治理链条：新闻媒体提供趋势前瞻性，招聘网站反映市场真实需求，企业官网确保数据权威性，三者互为补充、交叉验证，最终沉淀为岗位—能力图谱。

对于您作为管理员，我有几点建议：

第一，定期关注"原始数据状态"面板，及时排查解析失败的数据，调整爬虫策略；
第二，重点关注"新兴度分布"中的高分岗位，这些是最有价值的新兴方向；
第三，经常查看"最近原始数据"，可以直接跳转到采集来源进行人工核验；
第四，如果发现某些关键词热度异常，可以在采集来源管理中调整关键词策略。

感谢您的聆听！如果还有疑问，可以随时点击我重新讲解。祝您使用愉快！`,
  },
]);

const scriptProgressText = computed(() => {
  const total = scripts.value.length;
  const current = activeScriptIndex.value + 1;
  return activeScriptIndex.value >= 0 ? `第 ${current} / ${total} 条` : '';
});

const speechSupported = computed(() => 'speechSynthesis' in window);

const wrapperPositionStyle = computed(() => ({
  right: `${wrapperPosition.value.right}px`,
  bottom: `${wrapperPosition.value.bottom}px`,
}));

watch(panelOpen, (open) => {
  if (open) {
    unreadCount.value = 0;
    showAttentionBounce.value = false;
    nextTick(keepInsideViewport);
  }
});

function loadPosition() {
  try {
    const saved = JSON.parse(sessionStorage.getItem(POSITION_KEY) || '{}');
    if (Number.isFinite(saved.right) && Number.isFinite(saved.bottom)) return saved;
  } catch { /* 使用默认位置 */ }
  return { right: 22, bottom: 24 };
}

function savePosition() {
  sessionStorage.setItem(POSITION_KEY, JSON.stringify(wrapperPosition.value));
}

function togglePanel() {
  if (dragMoved) {
    dragMoved = false;
    return;
  }
  panelOpen.value = !panelOpen.value;
}

function closePanel() {
  stopSpeaking();
  panelOpen.value = false;
}

function toggleAutoPlay() {
  autoPlayMode.value = !autoPlayMode.value;
}

function playScript(index) {
  if (index < 0 || index >= scripts.value.length) return;

  stopSpeaking();
  activeScriptIndex.value = index;
  activeScriptId.value = scripts.value[index].id;
  fullScriptText = scripts.value[index].content;

  if (typingEffectEnabled.value) {
    startTypingEffect();
  } else {
    displayText.value = fullScriptText;
    startSpeech(fullScriptText);
  }
}

function startTypingEffect() {
  isTyping.value = true;
  displayText.value = '';
  typingIndex = 0;

  clearInterval(typingTimer);
  typingTimer = setInterval(() => {
    if (typingIndex < fullScriptText.length) {
      displayText.value += fullScriptText[typingIndex];
      typingIndex++;
      speechProgress.value = Math.floor((typingIndex / fullScriptText.length) * 100);
    } else {
      clearInterval(typingTimer);
      isTyping.value = false;
      if (speechSupported.value) {
        startSpeech(fullScriptText);
      } else {
        markScriptComplete();
      }
    }
  }, 18);
}

function startSpeech(text) {
  if (!speechSupported.value) {
    markScriptComplete();
    return;
  }

  window.speechSynthesis.cancel();
  utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = 'zh-CN';

  const voices = window.speechSynthesis.getVoices();
  utterance.voice = voices.find((voice) => /Xiaoxiao|晓晓|Tingting|婷婷|Huihui|Chinese|Yunxi|云希/i.test(`${voice.name} ${voice.lang}`))
    || voices.find((voice) => /^zh(-|_)/i.test(voice.lang))
    || null;

  utterance.rate = 1.02;
  utterance.pitch = 1.12;
  utterance.volume = 1;

  utterance.onstart = () => {
    isSpeaking.value = true;
  };

  utterance.onboundary = (event) => {
    if (event.charIndex) {
      speechProgress.value = Math.floor((event.charIndex / text.length) * 100);
    }
  };

  utterance.onend = () => {
    isSpeaking.value = false;
    speechProgress.value = 100;
    markScriptComplete();

    if (autoPlayMode.value && activeScriptIndex.value < scripts.value.length - 1) {
      setTimeout(() => {
        playScript(activeScriptIndex.value + 1);
      }, 1200);
    }
  };

  utterance.onerror = () => {
    isSpeaking.value = false;
    markScriptComplete();
  };

  window.speechSynthesis.speak(utterance);
}

function toggleSpeechCurrent() {
  if (activeScriptIndex.value < 0) return;
  if (isSpeaking.value) {
    stopSpeaking();
  } else {
    stopSpeaking();
    startSpeech(fullScriptText);
  }
}

function markScriptComplete() {
  if (activeScriptId.value) {
    completedScripts.value.add(activeScriptId.value);
  }
}

function stopSpeaking() {
  clearInterval(typingTimer);
  isTyping.value = false;
  window.speechSynthesis?.cancel();
  isSpeaking.value = false;
  speechProgress.value = 0;
}

function resetScripts() {
  stopSpeaking();
  completedScripts.value.clear();
  activeScriptId.value = null;
  activeScriptIndex.value = -1;
  displayText.value = '';
  speechProgress.value = 0;
}

function playAllScripts() {
  if (scripts.value.length > 0) {
    playScript(0);
  }
}

function startDragHeader(event) {
  startDrag(event);
}

function startDragTrigger(event) {
  startDrag(event);
}

function startDrag(event) {
  if (event.button !== 0) return;
  const rect = wrapperRef.value?.getBoundingClientRect();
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
  if (!dragStart || !wrapperRef.value) return;
  const dx = event.clientX - dragStart.pointerX;
  const dy = event.clientY - dragStart.pointerY;
  if (Math.abs(dx) + Math.abs(dy) > 4) dragMoved = true;
  const rect = wrapperRef.value.getBoundingClientRect();
  wrapperPosition.value = {
    right: Math.min(Math.max(8, window.innerWidth - rect.width - 8), Math.max(8, dragStart.right - dx)),
    bottom: Math.min(Math.max(8, window.innerHeight - rect.height - 8), Math.max(8, dragStart.bottom - dy)),
  };
}

function endDrag() {
  dragging.value = false;
  dragStart = null;
  window.removeEventListener('pointermove', moveDrag);
  savePosition();
}

function keepInsideViewport() {
  const rect = wrapperRef.value?.getBoundingClientRect();
  if (!rect) return;
  wrapperPosition.value = {
    right: Math.min(Math.max(8, window.innerWidth - rect.width - 8), Math.max(8, wrapperPosition.value.right)),
    bottom: Math.min(Math.max(8, window.innerHeight - rect.height - 8), Math.max(8, wrapperPosition.value.bottom)),
  };
}

onBeforeUnmount(() => {
  stopSpeaking();
  clearInterval(typingTimer);
  window.removeEventListener('pointermove', moveDrag);
  window.removeEventListener('pointerup', endDrag);
});

defineExpose({
  togglePanel,
  playAllScripts,
  playScript,
  stopSpeaking,
  resetScripts,
});
</script>

<style scoped lang="scss">
.digital-human-wrapper {
  position: fixed;
  right: 22px;
  bottom: 24px;
  z-index: 3000;
  color: #183f4d;
  font-family: "Microsoft YaHei", sans-serif;
}

.digital-human-wrapper.dragging {
  user-select: none;
}

.digital-human-wrapper .human-trigger {
  position: relative;
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  color: #fff;
  background: #0f879b;
  border: 0;
  border-radius: 50%;
  box-shadow: 0 12px 30px rgba(12, 86, 101, 0.28);
  cursor: pointer;
  transition: 0.25s ease;
  touch-action: none;
}

.digital-human-wrapper.expanded .human-trigger {
  margin: 10px 7px 0 auto;
  background: #fff;
  color: #0f879b;
  width: 36px;
  height: 36px;
  border: 1px solid #d8e9ec;
  box-shadow: 0 4px 12px rgba(20, 62, 75, 0.08);
}

.human-trigger {
  cursor: grab;
}

.digital-human-wrapper.dragging .human-trigger,
.digital-human-wrapper.dragging .narrator-header {
  cursor: grabbing;
}

.human-trigger:hover {
  transform: translateY(-3px);
  background: #0b7285;
}

.human-trigger > i {
  font-size: 18px;
}

.unread-badge {
  position: absolute;
  top: -3px;
  right: -2px;
  display: grid;
  place-items: center;
  min-width: 19px;
  height: 19px;
  padding: 0 4px;
  color: #fff;
  background: #ef725f;
  border: 2px solid #fff;
  border-radius: 10px;
  font-size: 9px;
  font-weight: 800;
}

.human-trigger.bounce-attention {
  animation: bounceAttention 2.5s ease-in-out infinite;
}

.human-trigger.mascot {
  width: 80px;
  height: 80px;
  overflow: visible;
  background: transparent;
  border: 0;
  box-shadow: none;
}

.human-trigger.mascot:hover {
  background: transparent;
}

.human-trigger.mascot > img {
  width: 90px;
  height: 90px;
  object-fit: contain;
  pointer-events: none;
  filter: drop-shadow(0 8px 12px rgba(24, 83, 139, 0.25));
}

.digital-human-wrapper.expanded .human-trigger img {
  display: none;
}

.narrator-panel {
  display: flex;
  flex-direction: column;
  width: min(410px, calc(100vw - 28px));
  height: min(610px, calc(100vh - 92px));
  overflow: hidden;
  background: #fff;
  border: 1px solid rgba(187, 215, 221, 0.78);
  border-radius: 24px;
  box-shadow: 0 24px 70px rgba(25, 65, 80, 0.22), 0 3px 12px rgba(20, 91, 107, 0.08);
}

.narrator-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px 17px;
  background: linear-gradient(135deg, #f1fbfb 0%, #e7f5f7 58%, #edf5fb 100%);
  border-bottom: 1px solid rgba(189, 219, 224, 0.75);
  cursor: grab;
  touch-action: none;
}

.human-info,
.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.human-info {
  gap: 12px;
  flex: 1;
  min-width: 0;
}

.human-avatar,
.message-avatar {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  overflow: hidden;
  background: #e8f4fb;
}

.human-avatar {
  position: relative;
  width: 46px;
  height: 46px;
  background: transparent;
  border-radius: 14px;
}

.human-avatar img {
  width: 118%;
  height: 118%;
  object-fit: contain;
}

.speaking-indicator {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 14px;
  height: 14px;
  background: #2daf7d;
  border: 2px solid #fff;
  border-radius: 50%;
  animation: speakingPulse 1s ease-in-out infinite;

  &::after {
    content: '';
    position: absolute;
    inset: -4px;
    border-radius: 50%;
    border: 2px solid rgba(45, 175, 125, 0.35);
    animation: speakingRing 1s ease-out infinite;
  }
}

.human-info strong {
  display: block;
  font-size: 15px;
  letter-spacing: 0.2px;
  color: #17324d;
}

.human-info small {
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 4px;
  color: #708890;
  font-size: 10px;
}

.status-dot {
  width: 6px;
  height: 6px;
  background: #2daf7d;
  border-radius: 50%;
  display: inline-block;
}

.header-actions button {
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  color: #55717b;
  background: rgba(255, 255, 255, 0.55);
  border: 0;
  border-radius: 50%;
  cursor: pointer;
}

.header-actions button:hover {
  color: #0e8297;
  background: #fff;
}

.narrator-body {
  flex: 1;
  padding: 20px 18px 16px;
  overflow-y: auto;
  background: linear-gradient(180deg, #f8fbfc 0%, #f4f9fa 100%);
}

.current-script {
  padding: 16px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #dbe8eb;
  box-shadow: 0 5px 15px rgba(29, 75, 90, 0.045);
  margin-bottom: 16px;
}

.script-label {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin-bottom: 10px;
  color: #0d7d91;
  font-size: 11px;
  font-weight: 900;
  letter-spacing: 0.3px;

  i {
    font-size: 9px;
    opacity: 0.75;
  }
}

.script-content {
  color: #304e5a;
  font-size: 12.5px;
  line-height: 1.85;
  white-space: pre-wrap;
  min-height: 108px;

  &.typing .caret {
    display: inline-block;
    width: 2px;
    height: 15px;
    margin-left: 2px;
    background: #117f93;
    animation: caretBlink 1s steps(1) infinite;
    vertical-align: text-bottom;
  }
}

.speak-row {
  margin-top: 10px;
  display: flex;
}

.speak-button {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 10px;
  color: #6c8790;
  background: transparent;
  border: 1px solid #dbe8eb;
  border-radius: 9px;
  font-size: 10px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.15s;

  &:hover,
  &.active {
    color: #0e8297;
    background: #e4f2f4;
    border-color: #b3dde3;
  }

  &.active i {
    animation: soundWave 0.8s ease-in-out infinite alternate;
  }
}

.script-list {
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.list-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  color: #344d65;
  font-size: 12px;
  font-weight: 800;

  i {
    color: #0f879b;
  }
}

.script-items {
  display: grid;
  gap: 8px;
}

.script-item {
  display: grid;
  grid-template-columns: 32px 1fr auto;
  gap: 10px;
  align-items: center;
  padding: 12px;
  border: 1px solid #dbe8eb;
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.86);
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    border-color: #79bdc7;
    transform: translateX(3px);
    background: #fff;
  }

  &.active {
    border-color: #117f93;
    background: linear-gradient(135deg, #f0fbfc 0%, #e6f5f7 100%);
    box-shadow: 0 4px 14px rgba(17, 127, 147, 0.12);
  }

  &.completed {
    border-color: #8ed5b5;
    background: #f0fbf5;
  }
}

.item-index {
  width: 32px;
  height: 32px;
  display: grid;
  place-items: center;
  border-radius: 9px;
  background: #edf4f7;
  color: #58717a;
  font-size: 13px;
  font-weight: 900;
}

.script-item.active .item-index {
  background: linear-gradient(135deg, #0f879b, #0e7490);
  color: #fff;
}

.script-item.completed .item-index {
  background: #c7efdc;
  color: #0f766e;
}

.item-body {
  min-width: 0;

  h4 {
    margin: 0 0 3px;
    color: #17324d;
    font-size: 13px;
    font-weight: 800;
  }

  p {
    margin: 0;
    color: #7d8ea3;
    font-size: 11px;
    line-height: 1.4;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.item-action {
  width: 26px;
  height: 26px;
  display: grid;
  place-items: center;
  color: #8ba0a7;
  font-size: 17px;

  .pulse {
    animation: iconPulse 0.8s ease-in-out infinite alternate;
    color: #0f879b;
  }
}

.script-item.active .item-action {
  color: #0f879b;
}

.script-item.completed .item-action {
  color: #2daf7d;
}

.narrator-footer {
  padding: 12px 14px 13px;
  background: #fff;
  border-top: 1px solid #e2ecee;
}

.progress-section {
  margin-bottom: 10px;
}

.progress-bar {
  height: 6px;
  overflow: hidden;
  border-radius: 999px;
  background: #e3eef0;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #0ea5e9, #14b8a6);
  border-radius: inherit;
  transition: width 0.2s ease;
}

.progress-info {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 7px;
  color: #8a9ba1;
  font-size: 10px;
  font-weight: 800;
}

.stop-btn {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 9px;
  border: 0;
  border-radius: 7px;
  color: #d35d51;
  background: #fef1ef;
  font-size: 10px;
  font-weight: 800;
  cursor: pointer;

  &:hover {
    background: #fde1dd;
  }
}

.action-row {
  display: flex;
  gap: 10px;
}

.primary-btn,
.secondary-btn {
  flex: 1;
  height: 38px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  border: 0;
  border-radius: 11px;
  font-size: 12px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s;
}

.primary-btn {
  color: #fff;
  background: linear-gradient(145deg, #0f879b, #0c6e7f);
  box-shadow: 0 5px 12px rgba(15, 135, 155, 0.2);

  &:hover:not(:disabled) {
    transform: translateY(-1px);
    box-shadow: 0 7px 15px rgba(15, 135, 155, 0.25);
  }

  &:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }
}

.secondary-btn {
  color: #3f6b78;
  background: #e1eef1;
  border: 1px solid #d3e3e6;

  &:hover {
    background: #d4e5e9;
    border-color: #bdd5da;
  }
}

.mode-switch {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 10px;

  label {
    display: inline-flex;
    align-items: center;
    gap: 5px;
    color: #748b93;
    font-size: 10px;
    font-weight: 700;
    cursor: pointer;
  }

  input[type="checkbox"] {
    width: 13px;
    height: 13px;
    accent-color: #0f879b;
    cursor: pointer;
  }
}

.narrator-panel-enter-active,
.narrator-panel-leave-active {
  transition: 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  transform-origin: bottom right;
}

.narrator-panel-enter-from,
.narrator-panel-leave-to {
  opacity: 0;
  transform: translateY(15px) scale(0.97);
}

@keyframes bounceAttention {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-7px);
  }
}

@keyframes speakingPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.2);
  }
}

@keyframes speakingRing {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  100% {
    transform: scale(2.2);
    opacity: 0;
  }
}

@keyframes caretBlink {
  50% {
    opacity: 0;
  }
}

@keyframes iconPulse {
  to {
    transform: scaleY(0.5);
  }
}

@keyframes soundWave {
  to {
    transform: scaleY(0.65);
  }
}

@media (max-width: 600px) {
  .digital-human-wrapper {
    right: 12px;
    bottom: 14px;
  }

  .narrator-panel {
    width: calc(100vw - 24px);
    height: calc(100vh - 74px);
    border-radius: 18px;
  }

  .human-trigger.mascot {
    width: 68px;
    height: 68px;
  }

  .human-trigger.mascot > img {
    width: 78px;
    height: 78px;
  }
}
</style>
