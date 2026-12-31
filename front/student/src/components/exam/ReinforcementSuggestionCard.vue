<template>
  <el-card v-if="submitted && suggestion?.status !== 'DISMISSED'" shadow="never" class="reinforcement-card">
    <template #header>
      <div class="reinforcement-card__header">
        <strong>同知识点强化</strong>
        <el-tag size="small" effect="plain">题库练习</el-tag>
      </div>
    </template>
    <div v-if="loadFailed" role="alert">
      <p>暂时无法获取强化建议。</p>
      <el-button @click="refresh">重新加载</el-button>
    </div>
    <el-skeleton v-else-if="!suggestion || suggestion.status === 'PREPARING'" :rows="2" animated />
    <el-alert
      v-else-if="suggestion.status === 'UNAVAILABLE'"
      title="题库中暂无更多可用的同知识点题目"
      type="info"
      :closable="false"
      show-icon
    />
    <template v-else>
      <p class="reinforcement-card__knowledge">{{ knowledgeNames }}</p>
      <p>{{ suggestion.recommendationReason }}</p>
      <p v-if="suggestion.status === 'READY'" class="reinforcement-card__meta">
        最多 {{ suggestion.estimatedCount }} 题，题目来自正式题库。
      </p>
      <div class="reinforcement-card__actions">
        <el-button v-if="suggestion.status === 'READY'" type="primary" :loading="working" @click="start">
          开始强化
        </el-button>
        <el-button v-if="suggestion.status === 'READY'" :disabled="working" @click="dismiss">暂不练习</el-button>
        <el-button v-if="suggestion.status === 'STARTED' && suggestion.answerPath" type="primary" @click="enter">
          进入强化练习
        </el-button>
        <el-button v-if="suggestion.status === 'COMPLETED'" type="primary" @click="viewResult">查看强化结果</el-button>
      </div>
    </template>
  </el-card>
</template>

<script setup lang="ts">
import { ElMessage } from 'element-plus';
import { computed, onBeforeUnmount, ref, watch } from 'vue';
import { useRouter } from 'vue-router';
import type { AxiosPromise } from '@/utils/api-types';

interface ReinforcementSuggestion {
  roundId: string;
  status: 'PREPARING' | 'UNAVAILABLE' | 'READY' | 'DISMISSED' | 'STARTED' | 'COMPLETED';
  knowledgePoints: Array<{ id: string; name: string }>;
  recommendationReason: string;
  estimatedCount: number;
  reinforcementSessionId?: string | null;
  answerPath?: string | null;
}

interface ReinforcementRound {
  roundId: string;
  reinforcementSessionId: string;
  answerPath: string;
  actualCount: number;
}

// The host supplies these operations only where reinforcement is supported.
const props = defineProps<{
  sessionId: string;
  questionOrder: number;
  submitted: boolean;
  api: {
    getSuggestion(sessionId: string, questionOrder: number): AxiosPromise<ReinforcementSuggestion>;
    createRound(sessionId: string, questionOrder: number, requestId: string): AxiosPromise<ReinforcementRound>;
    dismiss(sessionId: string, questionOrder: number): Promise<unknown>;
  };
}>();
const router = useRouter();
const suggestion = ref<ReinforcementSuggestion>();
const working = ref(false);
const loadFailed = ref(false);
let pollTimer: ReturnType<typeof setTimeout> | undefined;
let generation = 0;
const knowledgeNames = computed(() => suggestion.value?.knowledgePoints.map(item => item.name).join('、') ?? '');

watch(() => [props.sessionId, props.questionOrder, props.submitted, props.api], refresh, { immediate: true });
onBeforeUnmount(stopPolling);

function stopPolling() {
  generation++;
  clearTimeout(pollTimer);
}

function refresh() {
  stopPolling();
  working.value = false;
  suggestion.value = undefined;
  loadFailed.value = false;
  if (props.submitted) void load(generation, 0);
}

async function load(request: number, attempt: number) {
  try {
    const response = await props.api.getSuggestion(props.sessionId, props.questionOrder);
    if (request !== generation) return;
    suggestion.value = response.data;
    if (response.data && response.data.status !== 'PREPARING') return;
  } catch {
    if (request !== generation) return;
  }
  if (attempt >= 4) loadFailed.value = true;
  else pollTimer = setTimeout(() => void load(request, attempt + 1), 1500);
}
async function start() {
  if (working.value || suggestion.value?.status !== 'READY') return;
  const request = generation;
  working.value = true;
  try {
    const response = await props.api.createRound(
      props.sessionId,
      props.questionOrder,
      crypto.randomUUID().toLowerCase()
    );
    if (request !== generation) return;
    if (!response.data?.answerPath) throw new Error('未取得强化练习入口');
    suggestion.value = {
      ...suggestion.value,
      status: 'STARTED',
      roundId: response.data.roundId,
      reinforcementSessionId: response.data.reinforcementSessionId,
      answerPath: response.data.answerPath,
      estimatedCount: response.data.actualCount
    };
    ElMessage.success('强化练习已准备好，可在方便时进入。');
  } catch {
    if (request === generation) ElMessage.error('强化练习暂时无法创建，请稍后重试。');
  } finally {
    if (request === generation) working.value = false;
  }
}
async function dismiss() {
  if (working.value || suggestion.value?.status !== 'READY') return;
  const request = generation;
  working.value = true;
  try {
    await props.api.dismiss(props.sessionId, props.questionOrder);
    if (request === generation) suggestion.value.status = 'DISMISSED';
  } catch {
    if (request === generation) ElMessage.error('暂时无法忽略强化建议，请稍后重试。');
  } finally {
    if (request === generation) working.value = false;
  }
}
function enter() {
  if (suggestion.value?.answerPath) void router.push(suggestion.value.answerPath);
}
function viewResult() {
  if (suggestion.value)
    void router.push({
      path: '/learning/session/practice',
      query: {
        sessionId: props.sessionId,
        reinforcementRoundId: suggestion.value.roundId,
        reinforcementResult: '1'
      }
    });
}
</script>

<style scoped lang="scss">
.reinforcement-card {
  margin-top: 12px;
  border-color: var(--el-color-primary-light-7);
}
.reinforcement-card__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}
.reinforcement-card__knowledge {
  color: var(--el-color-primary);
  font-weight: 600;
}
.reinforcement-card__meta {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}
.reinforcement-card__actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
</style>
