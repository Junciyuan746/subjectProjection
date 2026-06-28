<template>
  <div class="page">
    <div v-if="!state.user" class="auth-shell">
      <section class="auth-card">
        <p class="eyebrow">Library Booking Console</p>
        <h1>图书馆研讨间预约系统</h1>
        <p class="auth-hint">账号示例：reader1 / reader123，admin1 / admin123</p>
        <form class="form" @submit.prevent="onLogin">
          <label class="field">
            <span>用户名</span>
            <input v-model="state.loginForm.username" required />
          </label>
          <label class="field">
            <span>密码</span>
            <input v-model="state.loginForm.password" type="password" required />
          </label>
          <button type="submit" class="btn btn-primary">登录系统</button>
        </form>
      </section>
    </div>

    <ReaderWorkspace
      v-else-if="state.user.role === 'reader'"
      :token="state.token"
      :user="state.user"
      @logout="onLogout"
    />
    <AdminWorkspace
      v-else
      :token="state.token"
      :user="state.user"
      @logout="onLogout"
    />

    <div class="toast-stack">
      <p v-if="state.message" class="toast toast-success">{{ state.message }}</p>
      <p v-if="state.error" class="toast toast-error">{{ state.error }}</p>
    </div>
  </div>
</template>

<script setup>
import { reactive, watch } from "vue";
import { createApiClient } from "./api/httpClient";
import { createCommonApi } from "./api/commonApi";
import ReaderWorkspace from "./views/ReaderWorkspace.vue";
import AdminWorkspace from "./views/AdminWorkspace.vue";

const state = reactive({
  token: "",
  user: null,
  message: "",
  error: "",
  loginForm: { username: "", password: "" }
});
const TOAST_DURATION_MS = 3000;
let toastTimer = null;

const request = createApiClient("/api", () => state.token);
const commonApi = createCommonApi(request);

watch(
  () => [state.message, state.error],
  () => scheduleToastClear()
);

async function onLogin() {
  try {
    state.error = "";
    const data = await commonApi.login(state.loginForm);
    state.token = data.token;
    state.user = data.user;
    state.message = "登录成功";
  } catch (error) {
    state.message = "";
    state.error = error.message;
  }
}

function onLogout() {
  state.token = "";
  state.user = null;
  state.error = "";
  state.message = "已退出登录";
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
</script>
