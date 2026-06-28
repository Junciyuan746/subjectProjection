<template>
  <div class="page attendance-page">
    <header class="attendance-header">
      <div>
        <p class="eyebrow">Library Check-in Terminal</p>
        <h1>线下签到签退</h1>
        <p class="muted">读者 {{ currentUser.username }} · 当前信用 {{ currentUser.creditScore }}</p>
      </div>
      <div class="header-actions">
        <button class="btn btn-ghost" @click="run(refreshSessions, '数据已刷新')">刷新</button>
        <button class="btn btn-ghost" @click="emit('logout')">退出登录</button>
      </div>
    </header>

    <main class="attendance-main">
      <section class="panel">
        <div class="panel-head">
          <div class="panel-title-group">
            <h2>我的已通过预约</h2>
            <p class="hint-inline muted">迟到签到，信用不变 · 开始后30分钟内未签到 -10</p>
          </div>
          <div class="toolbar">
            <label class="field-inline">
              <span>模拟时间</span>
              <input v-model="state.simulatedAt" type="datetime-local" />
            </label>
            <button class="btn btn-ghost" @click="state.simulatedAt = ''">使用当前时间</button>
            <select v-model="state.filter" class="inline-select">
              <option value="actionable">可操作</option>
              <option value="today">今日时段</option>
              <option value="all">全部</option>
            </select>
          </div>
        </div>

        <section class="overview">
          <article class="metric-card"><p>已通过预约</p><h3>{{ state.sessions.length }}</h3></article>
          <article class="metric-card"><p>待签到</p><h3>{{ pendingCount }}</h3></article>
          <article class="metric-card"><p>使用中</p><h3>{{ checkedInCount }}</h3></article>
          <article class="metric-card"><p>当前信用</p><h3>{{ currentUser.creditScore }}</h3></article>
        </section>

        <section class="sim-late-checkin">
          <div class="sim-late-checkin-head">
            <h3>超时未签到模拟</h3>
            <p class="muted">独立测试：模拟「开始后超过 30 分钟仍未签到」，触发信用 -10（不会完成签到）</p>
          </div>
          <div class="sim-late-checkin-bar">
            <label class="field-inline sim-late-field">
              <span>选择预约</span>
              <select v-model="state.lateSimBookingId" class="inline-select">
                <option value="">请选择待签到预约</option>
                <option
                  v-for="session in lateCheckInCandidates"
                  :key="session.booking.id"
                  :value="session.booking.id"
                >
                  {{ session.booking.room?.name || "研讨间" }} · {{ formatTime(session.booking.startTime) }}
                </option>
              </select>
            </label>
            <p v-if="lateSimPreviewTime" class="sim-late-preview muted">
              模拟判定时间：{{ lateSimPreviewTime }}
            </p>
            <button
              type="button"
              class="btn btn-ghost sim-late-btn review-reject"
              :disabled="!state.lateSimBookingId"
              @click="simulateMissedCheckIn"
            >
              模拟30分钟后未签到
            </button>
          </div>
        </section>

        <div class="attendance-cards">
          <article
            v-for="session in filteredSessions"
            :key="session.booking.id"
            class="attendance-card"
          >
            <div class="attendance-card-head">
              <div>
                <h3>{{ session.booking.room?.name || "未知研讨间" }}</h3>
                <p class="muted">{{ session.booking.room?.location || "-" }}</p>
              </div>
              <span class="status" :class="attendanceStatusClass(session.attendance?.status)">
                {{ attendanceStatusText(session.attendance?.status) }}
              </span>
            </div>
            <p><strong>时段：</strong>{{ formatTime(session.booking.startTime) }} — {{ formatTime(session.booking.endTime) }}</p>
            <p v-if="session.booking.purpose"><strong>用途：</strong>{{ session.booking.purpose }}</p>
            <p v-if="session.attendance?.checkInAt"><strong>签到：</strong>{{ formatTime(session.attendance.checkInAt) }}</p>
            <p v-if="session.attendance?.checkOutAt"><strong>签退：</strong>{{ formatTime(session.attendance.checkOutAt) }}</p>
            <p v-if="session.attendance?.note" class="muted">{{ session.attendance.note }}</p>
            <p v-if="session.attendance"><strong>信用变动：</strong>{{ formatCreditDelta(session.attendance.creditDelta) }}</p>
            <div class="attendance-card-actions">
              <button
                class="btn btn-primary attendance-action-btn"
                :disabled="!canCheckIn(session)"
                @click="checkIn(session)"
              >
                签到
              </button>
              <button
                class="btn btn-ghost attendance-action-btn"
                :disabled="!canCheckOut(session)"
                @click="checkOut(session)"
              >
                签退
              </button>
            </div>
          </article>
          <p v-if="!filteredSessions.length" class="empty attendance-empty">暂无可操作的预约记录</p>
        </div>
      </section>
    </main>

    <div class="toast-stack">
      <p v-if="state.message" class="toast toast-success">{{ state.message }}</p>
      <p v-if="state.error" class="toast toast-error">{{ state.error }}</p>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, watch } from "vue";
import { createApiClient } from "../api/httpClient";
import { createCommonApi } from "../api/commonApi";
import { createReaderApi } from "../api/readerApi";
import {
  attendanceStatusClass,
  attendanceStatusText,
  formatCreditDelta,
  formatTime,
  toIso
} from "../utils/viewFormatters";

const props = defineProps({
  token: { type: String, required: true },
  user: { type: Object, required: true }
});
const emit = defineEmits(["logout", "user-updated"]);

const state = reactive({
  sessions: [],
  simulatedAt: "",
  lateSimBookingId: "",
  filter: "actionable",
  message: "",
  error: ""
});
const TOAST_DURATION_MS = 3000;
let toastTimer = null;

const request = createApiClient("/api", () => props.token);
const commonApi = createCommonApi(request);
const readerApi = createReaderApi(request);

const currentUser = computed(() => props.user);
const pendingCount = computed(() => state.sessions.filter((session) => !session.attendance).length);
const checkedInCount = computed(() =>
  state.sessions.filter((session) => session.attendance?.status === "checked_in").length
);
const filteredSessions = computed(() => {
  const todayKey = toLocalDateKey(new Date().toISOString());
  return state.sessions.filter((session) => {
    const attendance = session.attendance;
    const booking = session.booking;
    if (state.filter === "actionable") {
      return !attendance || attendance.status === "checked_in";
    }
    if (state.filter === "today") {
      const startKey = toLocalDateKey(booking.startTime);
      const endKey = toLocalDateKey(booking.endTime);
      return startKey <= todayKey && endKey >= todayKey;
    }
    return true;
  });
});
const lateCheckInCandidates = computed(() =>
  state.sessions.filter((session) => !session.attendance)
);
const lateSimPreviewTime = computed(() => {
  const session = state.sessions.find((item) => item.booking.id === state.lateSimBookingId);
  if (!session) return "";
  return formatTime(addMinutesToIso(session.booking.startTime, 31));
});

watch(
  () => props.token,
  async () => {
    if (!props.token) return;
    await run(refreshSessions);
  },
  { immediate: true }
);

watch(
  () => [state.message, state.error],
  () => scheduleToastClear()
);

async function run(fn, successMessage = "") {
  try {
    state.error = "";
    await fn();
    if (successMessage) state.message = successMessage;
  } catch (error) {
    state.message = "";
    state.error = error.message;
  }
}

function scheduleToastClear() {
  if (toastTimer) window.clearTimeout(toastTimer);
  if (!state.message && !state.error) return;
  toastTimer = window.setTimeout(() => {
    state.message = "";
    state.error = "";
    toastTimer = null;
  }, TOAST_DURATION_MS);
}

async function refreshSessions() {
  const result = await readerApi.getAttendanceSessions();
  state.sessions = result.sessions || [];
  const me = await commonApi.getMe();
  emit("user-updated", me.user);
}

function buildPayload(bookingId) {
  const payload = { bookingId };
  if (state.simulatedAt) {
    payload.simulatedAt = toIso(state.simulatedAt);
  }
  return payload;
}

function canCheckIn(session) {
  if (session.attendance) return false;
  const deadline = new Date(session.booking.startTime).getTime() + 30 * 60 * 1000;
  const actionAt = state.simulatedAt ? new Date(state.simulatedAt).getTime() : Date.now();
  return actionAt <= deadline;
}

function canCheckOut(session) {
  return session.attendance?.status === "checked_in";
}

async function checkIn(session) {
  const roomName = session.booking.room?.name || "研讨间";
  const ok = window.confirm(`确认为「${roomName}」签到吗？`);
  if (!ok) return;
  await run(async () => {
    await readerApi.checkInAttendance(buildPayload(session.booking.id));
    await refreshSessions();
  }, "签到成功");
}

async function checkOut(session) {
  const roomName = session.booking.room?.name || "研讨间";
  const ok = window.confirm(`确认为「${roomName}」签退吗？`);
  if (!ok) return;
  await run(async () => {
    await readerApi.checkOutAttendance(buildPayload(session.booking.id));
    await refreshSessions();
  }, "签退成功");
}

function addMinutesToIso(isoTime, minutes) {
  const next = new Date(isoTime);
  next.setMinutes(next.getMinutes() + minutes);
  return next.toISOString();
}

async function simulateMissedCheckIn() {
  const session = state.sessions.find((item) => item.booking.id === state.lateSimBookingId);
  if (!session) {
    state.error = "请选择一条待签到的预约。";
    return;
  }
  if (session.attendance) {
    state.error = "该预约已有签到记录。";
    return;
  }
  const simulatedAt = addMinutesToIso(session.booking.startTime, 31);
  const roomName = session.booking.room?.name || "研讨间";
  const ok = window.confirm(
    `将为「${roomName}」模拟超时未签到。\n判定时间：${formatTime(simulatedAt)}\n预计信用 -10，且不会完成签到。`
  );
  if (!ok) return;
  await run(async () => {
    await readerApi.simulateMissedCheckIn({
      bookingId: session.booking.id,
      simulatedAt
    });
    state.lateSimBookingId = "";
    await refreshSessions();
  }, "已模拟超时未签到，信用已扣减");
}

function toLocalDateKey(value) {
  const date = new Date(value);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}
</script>

<style scoped>
.attendance-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #eff6ff 0%, var(--bg) 220px);
}

.attendance-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  padding: 28px 32px 0;
}

.attendance-main {
  padding: 20px 32px 32px;
}

.sim-late-checkin {
  margin-bottom: 20px;
  padding: 16px 18px;
  border: 1px dashed #93c5fd;
  border-radius: 12px;
  background: #f8fbff;
}

.sim-late-checkin-head h3 {
  margin: 0 0 6px;
  font-size: 16px;
}

.sim-late-checkin-head p {
  margin: 0 0 12px;
}

.sim-late-checkin-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.sim-late-field {
  min-width: 280px;
}

.sim-late-preview {
  margin: 0;
}

.sim-late-btn {
  margin-left: auto;
}

.attendance-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.attendance-card {
  border: 1px solid var(--line);
  border-radius: 12px;
  padding: 18px;
  background: #fff;
  display: grid;
  gap: 8px;
}

.attendance-card-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
}

.attendance-card-actions {
  display: flex;
  gap: 10px;
  margin-top: 8px;
}

.attendance-action-btn {
  flex: 1;
}

.attendance-empty {
  grid-column: 1 / -1;
  text-align: center;
  padding: 32px;
}
</style>
