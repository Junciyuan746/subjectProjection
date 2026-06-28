<template>
  <div class="page">
    <div v-if="!state.user" class="auth-shell">
      <section class="auth-card">
        <p class="eyebrow">Check-in Terminal</p>
        <h1>线下签到签退</h1>
        <p class="auth-hint">请使用读者账号登录，例如 reader1 / reader123</p>
        <p v-if="state.error" class="toast toast-error attendance-login-error">{{ state.error }}</p>
        <form class="form" @submit.prevent="onLogin">
          <label class="field">
            <span>用户名</span>
            <input v-model="state.loginForm.username" required />
          </label>
          <label class="field">
            <span>密码</span>
            <input v-model="state.loginForm.password" type="password" required />
          </label>
          <button type="submit" class="btn btn-primary">进入签到终端</button>
        </form>
      </section>
    </div>

    <AttendanceWorkspace
      v-else
      :token="state.token"
      :user="state.user"
      @logout="onLogout"
      @user-updated="onUserUpdated"
    />
  </div>
</template>

<script setup>
import { reactive } from "vue";
import { createApiClient } from "../src/api/httpClient";
import { createCommonApi } from "../src/api/commonApi";
import AttendanceWorkspace from "../src/views/AttendanceWorkspace.vue";

const state = reactive({
  token: "",
  user: null,
  error: "",
  loginForm: { username: "", password: "" }
});

const request = createApiClient("/api", () => state.token);
const commonApi = createCommonApi(request);

async function onLogin() {
  try {
    state.error = "";
    const data = await commonApi.login(state.loginForm);
    if (data.user.role !== "reader") {
      throw new Error("请使用读者账号登录签到终端。");
    }
    state.token = data.token;
    state.user = data.user;
  } catch (error) {
    state.error = error.message || "登录失败";
  }
}

function onLogout() {
  state.token = "";
  state.user = null;
  state.error = "";
  state.loginForm = { username: "", password: "" };
}

function onUserUpdated(user) {
  state.user = user;
}
</script>

<style scoped>
.attendance-login-error {
  position: static;
  margin: 0 0 12px;
  padding: 10px 12px;
  border-radius: 8px;
}
</style>
