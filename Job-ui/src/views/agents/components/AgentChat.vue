<template>
  <section class="agent-chat">
    <div class="agent-chat__head">
      <div>
        <span class="agent-chat__avatar"><i class="fas fa-robot"></i></span>
        <div><strong>继续和 Agent 讨论</strong></div>
      </div>
      <span class="agent-chat__memory"
        ><i class="fas fa-circle-check"></i> 已关联任务上下文</span
      >
    </div>

    <div v-if="messages.length" class="agent-chat__messages">
      <div
        v-for="(message, index) in messages"
        :key="index"
        class="agent-chat__message"
        :class="message.role"
      >
        <span>{{ message.role === "user" ? "我" : "AI" }}</span>
        <p>{{ message.content }}</p>
      </div>
    </div>

    <div class="agent-chat__quick">
      <button
        v-for="item in suggestions"
        :key="item"
        type="button"
        @click="draft = item"
      >
        {{ item }}
      </button>
    </div>
    <div class="agent-chat__composer">
      <textarea
        v-model="draft"
        :placeholder="placeholder"
        rows="2"
        @keydown.enter.exact.prevent="send"
      ></textarea>
      <button type="button" :disabled="loading || !draft.trim()" @click="send">
        <i
          :class="loading ? 'fas fa-spinner fa-spin' : 'fas fa-paper-plane'"
        ></i>
        {{ loading ? "思考中" : "发送" }}
      </button>
    </div>
  </section>
</template>

<script setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import { askAgent } from "@/api/agents";

const props = defineProps({
  agentType: { type: String, required: true },
  context: { type: Object, default: () => ({}) },
  suggestions: { type: Array, default: () => [] },
  placeholder: { type: String, default: "继续追问，或让 Agent 调整方案…" },
});

const messages = ref([]);
const draft = ref("");
const loading = ref(false);

async function send() {
  const content = draft.value.trim();
  if (!content || loading.value) return;
  messages.value.push({ role: "user", content });
  draft.value = "";
  loading.value = true;
  try {
    const response = await askAgent(props.agentType, {
      message: content,
      context: props.context,
      history: messages.value.slice(-8),
    });
    messages.value.push({ role: "assistant", content: response.content });
  } catch (error) {
    ElMessage.error("追问失败，请稍后重试");
  } finally {
    loading.value = false;
  }
}
</script>

<style scoped>
.agent-chat {
  padding: 20px;
  background: #fff;
  border: 1px solid #dfe8ee;
  border-radius: 18px;
  box-shadow: 0 9px 28px rgba(34, 61, 76, 0.06);
}
.agent-chat__head,
.agent-chat__head > div {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 11px;
}
.agent-chat__head > div {
  justify-content: flex-start;
}
.agent-chat__avatar {
  display: grid;
  place-items: center;
  width: 39px;
  height: 39px;
  color: #fff;
  background: linear-gradient(145deg, #16869b, #38b2ac);
  border-radius: 12px;
}
.agent-chat__head strong {
  display: block;
  color: #213c4b;
  font-size: 15px;
}
.agent-chat__head p {
  margin: 2px 0 0;
  color: #84959f;
  font-size: 12px;
}
.agent-chat__memory {
  color: #3f8d70;
  font-size: 12px;
  font-weight: 700;
}
.agent-chat__messages {
  max-height: 340px;
  margin: 16px 0;
  padding: 13px;
  overflow-y: auto;
  background: #f7fafb;
  border-radius: 13px;
}
.agent-chat__message {
  display: flex;
  align-items: flex-start;
  gap: 9px;
  margin: 10px 0;
}
.agent-chat__message > span {
  display: grid;
  place-items: center;
  flex: 0 0 auto;
  width: 27px;
  height: 27px;
  color: #fff;
  font-size: 11px;
  font-weight: 800;
  background: #18849a;
  border-radius: 50%;
}
.agent-chat__message.user {
  flex-direction: row-reverse;
}
.agent-chat__message.user > span {
  background: #5e7180;
}
.agent-chat__message p {
  max-width: min(720px, 86%);
  margin: 0;
  padding: 10px 13px;
  color: #38505e;
  font-size: 13px;
  line-height: 1.7;
  white-space: pre-wrap;
  background: #fff;
  border: 1px solid #e2eaee;
  border-radius: 4px 13px 13px;
}
.agent-chat__message.user p {
  color: #fff;
  background: #287f92;
  border-color: #287f92;
  border-radius: 13px 4px 13px 13px;
}
.agent-chat__quick {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin: 14px 0 10px;
}
.agent-chat__quick button {
  padding: 7px 11px;
  color: #4c6c79;
  font-size: 12px;
  cursor: pointer;
  background: #f4f8fa;
  border: 1px solid #dbe7eb;
  border-radius: 999px;
}
.agent-chat__quick button:hover {
  color: #14788c;
  border-color: #7fc3cf;
}
.agent-chat__composer {
  display: flex;
  gap: 10px;
  padding: 9px;
  background: #f7fafb;
  border: 1px solid #dce6eb;
  border-radius: 14px;
}
.agent-chat__composer:focus-within {
  border-color: #61aeba;
  box-shadow: 0 0 0 3px rgba(55, 161, 177, 0.11);
}
.agent-chat__composer textarea {
  flex: 1;
  min-width: 0;
  padding: 5px 7px;
  color: #2e4856;
  font: inherit;
  font-size: 13px;
  line-height: 1.55;
  resize: none;
  background: transparent;
  border: 0;
  outline: 0;
}
.agent-chat__composer button {
  align-self: stretch;
  min-width: 86px;
  color: #fff;
  font-weight: 700;
  cursor: pointer;
  background: #167f94;
  border: 0;
  border-radius: 10px;
}
.agent-chat__composer button:disabled {
  cursor: not-allowed;
  opacity: 0.55;
}
@media (max-width: 680px) {
  .agent-chat__memory {
    display: none;
  }
  .agent-chat__composer button {
    min-width: 52px;
    font-size: 0;
  }
  .agent-chat__composer button i {
    font-size: 14px;
  }
}
</style>
