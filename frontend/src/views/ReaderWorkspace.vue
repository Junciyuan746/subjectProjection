<template>
  <div class="page">
    <aside class="sidebar">
      <div class="brand">
        <p class="eyebrow">Library Console</p>
        <h2>预约系统</h2>
        <p>{{ roleText(currentUser.role) }} · {{ currentUser.username }}</p>
        <p class="muted">信用分：{{ currentUser.creditScore }}</p>
      </div>
      <nav class="menu">
        <button
          v-for="item in menuItems"
          :key="item.key"
          class="menu-item"
          :class="{ active: state.activeMenu === item.key }"
          @click="state.activeMenu = item.key"
        >
          <span class="menu-item-inner">
            <span class="menu-icon">{{ item.icon }}</span>
            <span>{{ item.label }}</span>
          </span>
        </button>
      </nav>
      <button class="btn btn-ghost logout" @click="emit('logout')">退出登录</button>
    </aside>

    <main class="workspace">
      <header class="header">
        <div>
          <p class="eyebrow">Library Booking Console</p>
          <h1>{{ currentMenuTitle }}</h1>
        </div>
        <div class="header-actions">
          <button class="btn btn-ghost" @click="refreshCurrent">刷新当前页面</button>
          <button class="btn btn-primary" @click="openModal('readerBooking')">提交预约</button>
        </div>
      </header>

      <section class="panel" v-if="state.activeMenu === 'home'">
        <div class="panel-head">
          <h2>首页概览</h2>
        </div>
        <section class="overview">
          <article class="metric-card">
            <p>研讨间总数</p>
            <h3>{{ state.rooms.length }}</h3>
          </article>
          <article class="metric-card">
            <p>可用研讨间</p>
            <h3>{{ availableRooms }}</h3>
          </article>
          <article class="metric-card">
            <p>维修中</p>
            <h3>{{ maintenanceRooms }}</h3>
          </article>
          <article class="metric-card">
            <p>我的预约</p>
            <h3>{{ state.myBookings.length }}</h3>
          </article>
          <article class="metric-card">
            <p>当前信用</p>
            <h3>{{ currentUser.creditScore }}</h3>
          </article>
        </section>
      </section>

      <section class="panel" v-if="state.activeMenu === 'rooms'">
        <div class="panel-head">
          <div class="panel-title-group">
            <h2>研讨间列表</h2>
            <p class="hint-inline">
              <span>排序：</span>
              <label class="inline-control">
                楼层
                <select v-model="state.roomSort.floor" class="inline-select">
                  <option value="none">默认</option>
                  <option value="asc">从低到高</option>
                  <option value="desc">从高到低</option>
                </select>
              </label>
              <label class="inline-control">
                容量
                <select v-model="state.roomSort.capacity" class="inline-select">
                  <option value="none">默认</option>
                  <option value="asc">从小到大</option>
                  <option value="desc">从大到小</option>
                </select>
              </label>
              <label class="inline-control">
                状态
                <select v-model="state.roomSort.status" class="inline-select">
                  <option value="none">默认</option>
                  <option value="asc">可用优先</option>
                  <option value="desc">维修优先</option>
                </select>
              </label>
            </p>
          </div>
          <div class="toolbar">
            <input v-model="state.search.rooms" placeholder="搜索名称 / 位置" />
            <button class="btn btn-ghost" @click="run(refreshRooms, '房间列表已刷新')">刷新</button>
          </div>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr><th>名称</th><th>位置</th><th>容量</th><th>状态</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="room in roomPage.items" :key="room.id">
                <td>{{ room.name }}</td>
                <td>{{ room.location }}</td>
                <td>{{ room.capacity }}</td>
                <td><span class="status" :class="statusClass(room.status)">{{ roomStatusText(room.status) }}</span></td>
                <td><button class="btn btn-ghost" @click="openRoomDetail(room.id)">详细信息</button></td>
              </tr>
              <tr v-if="!roomPage.items.length"><td colspan="5" class="empty">暂无数据</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <span>共 {{ roomPage.total }} 条</span>
          <button class="btn btn-ghost" :disabled="roomPage.page <= 1" @click="state.pagination.rooms = roomPage.page - 1">上一页</button>
          <span>{{ roomPage.page }} / {{ roomPage.totalPages }}</span>
          <button class="btn btn-ghost" :disabled="roomPage.page >= roomPage.totalPages" @click="state.pagination.rooms = roomPage.page + 1">下一页</button>
          <span>跳至</span>
          <input v-model.number="state.pageJump.rooms" type="number" min="1" :max="roomPage.totalPages" class="page-input" />
          <button class="btn btn-ghost" @click="goPage('rooms', roomPage.totalPages)">跳转</button>
        </div>
      </section>

      <section class="panel" v-if="state.activeMenu === 'visualBooking'">
        <div class="panel-head">
          <div class="panel-title-group">
            <h2>预约管理</h2>
          </div>
          <div class="toolbar">
            <label class="inline-control">
              楼层
              <select v-model="state.visualFloor" class="inline-select">
                <option v-for="floor in visualFloorOptions" :key="floor" :value="floor">{{ floor }}</option>
              </select>
            </label>
            <button class="btn btn-ghost" @click="run(refreshRooms, '预约管理已刷新')">刷新</button>
          </div>
        </div>
        <div class="visual-booking-layout">
          <div class="section-map">
            <div class="section-map-header">
              <strong>图书馆剖面示意图</strong>
            </div>
            <div class="library-section-illustration">
              <svg viewBox="0 0 1000 600" class="section-svg" role="img" aria-label="图书馆布局示意图">
                <text x="500" y="35" text-anchor="middle" class="section-title">{{ currentFloorLayout.title }}</text>
                <rect x="10" y="50" width="980" height="530" class="section-building" />
                <g
                  v-for="space in currentFloorSpaces"
                  :key="space.id"
                  class="section-space"
                  :class="{
                    clickable: Boolean(space.room),
                    available: space.room?.status === 'available',
                    maintenance: space.room?.status === 'maintenance',
                    selected: space.room?.id === state.selectedVisualRoomId
                  }"
                  @click="space.room && selectVisualRoom(space.room.id)"
                >
                  <rect
                    :x="space.x"
                    :y="space.y"
                    :width="space.w"
                    :height="space.h"
                    :class="space.type === 'seminar' ? 'section-seminar-bg' : space.type === 'vertical-core' ? 'section-core' : 'section-zone'"
                  />
                  <text
                    :x="space.x + space.w / 2"
                    :y="space.y + space.h / 2 + (space.room ? 0 : 5)"
                    text-anchor="middle"
                    class="section-label"
                  >
                    {{ space.room?.name || space.label }}
                  </text>
                  <text
                    v-if="space.room"
                    :x="space.x + space.w / 2"
                    :y="space.y + space.h / 2 + 20"
                    text-anchor="middle"
                    class="section-status-label"
                  >
                    {{ roomStatusText(space.room.status) }}
                  </text>
                </g>
              </svg>
            </div>
            <div class="map-legend">
              <span><i class="legend-dot available"></i>可预约</span>
              <span><i class="legend-dot maintenance"></i>维护中</span>
              <span><i class="legend-dot selected"></i>已选中</span>
            </div>
          </div>
          <aside class="visual-room-detail">
            <template v-if="selectedVisualRoom">
              <div class="panel-head">
                <h3>{{ selectedVisualRoom.name }}</h3>
                <span class="status" :class="statusClass(selectedVisualRoom.status)">{{ roomStatusText(selectedVisualRoom.status) }}</span>
              </div>
              <p><strong>位置：</strong>{{ selectedVisualRoom.location }}</p>
              <p><strong>容量：</strong>{{ selectedVisualRoom.capacity }} 人</p>
              <p><strong>设备：</strong>{{ (selectedVisualRoom.equipment || []).join("、") || "暂无" }}</p>
              <button
                class="btn btn-primary"
                :disabled="selectedVisualRoom.status !== 'available'"
                @click="bookVisualRoom(selectedVisualRoom)"
              >
                预约该研讨间
              </button>
            </template>
            <p v-else class="empty">请选择图上的研讨间查看详情</p>
          </aside>
        </div>
      </section>

      <section class="panel" v-if="state.activeMenu === 'myBookings'">
        <div class="panel-head">
          <h2>我的预约</h2>
          <div class="toolbar">
            <span class="muted">信用 {{ currentUser.creditScore }} · 取消 {{ currentUser.cancelCount }} 次 · 已扣 {{ currentUser.totalCreditDeducted }}</span>
            <input v-model="state.search.myBookings" placeholder="搜索房间 / 状态" />
            <button class="btn btn-ghost" @click="run(refreshMyBookings, '我的预约已刷新')">刷新</button>
          </div>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr><th>房间</th><th>状态</th><th>开始时间</th><th>结束时间</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="booking in myBookingPage.items" :key="booking.id">
                <td>{{ booking.room?.name || "未知房间" }}</td>
                <td><span class="status" :class="statusClass(booking.status)">{{ bookingStatusText(booking.status) }}</span></td>
                <td>{{ formatTime(booking.startTime) }}</td>
                <td>{{ formatTime(booking.endTime) }}</td>
                <td>
                  <button
                    v-if="canCancelBooking(booking)"
                    class="btn btn-ghost"
                    @click="cancelMyBooking(booking)"
                  >
                    取消预约
                  </button>
                  <span v-else class="muted">--</span>
                </td>
              </tr>
              <tr v-if="!myBookingPage.items.length"><td colspan="5" class="empty">暂无数据</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <span>共 {{ myBookingPage.total }} 条</span>
          <button class="btn btn-ghost" :disabled="myBookingPage.page <= 1" @click="state.pagination.myBookings = myBookingPage.page - 1">上一页</button>
          <span>{{ myBookingPage.page }} / {{ myBookingPage.totalPages }}</span>
          <button class="btn btn-ghost" :disabled="myBookingPage.page >= myBookingPage.totalPages" @click="state.pagination.myBookings = myBookingPage.page + 1">下一页</button>
          <span>跳至</span>
          <input v-model.number="state.pageJump.myBookings" type="number" min="1" :max="myBookingPage.totalPages" class="page-input" />
          <button class="btn btn-ghost" @click="goPage('myBookings', myBookingPage.totalPages)">跳转</button>
        </div>
      </section>
    </main>

    <div class="toast-stack">
      <p v-if="state.message" class="toast toast-success">{{ state.message }}</p>
      <p v-if="state.error" class="toast toast-error">{{ state.error }}</p>
    </div>

    <div v-if="state.modals.readerBooking" class="modal-mask" @mousedown.self="closeModal('readerBooking')">
      <div class="modal">
        <h3>提交预约申请</h3>
        <form class="form" @submit.prevent="createReaderBooking">
          <label class="field">
            <span>或输入研讨间名称（支持提示）</span>
            <input v-model="state.readerBookingForm.roomQuery" placeholder="输入名称后，下方会出现匹配结果" />
          </label>
          <ul v-if="suggestedReaderRooms.length" class="suggestion-list">
            <li v-for="room in suggestedReaderRooms" :key="room.id" @click="chooseReaderRoom(room)">
              <strong>{{ room.name }}</strong>
              <span class="muted">{{ room.location }} · 容量 {{ room.capacity }}</span>
            </li>
          </ul>
          <p class="hint-text" v-if="resolvedReaderRoom">当前选择：{{ resolvedReaderRoom.name }}</p>
          <label class="field">
            <span>预约开始时间</span>
            <input v-model="state.readerBookingForm.startTime" type="datetime-local" required />
          </label>
          <label class="field">
            <span>预约结束时间</span>
            <input v-model="state.readerBookingForm.endTime" type="datetime-local" required />
          </label>
          <label class="field"><span>用途</span><input v-model="state.readerBookingForm.purpose" /></label>
          <div class="modal-actions">
            <button type="button" class="btn btn-ghost" @click="closeModal('readerBooking')">取消</button>
            <button class="btn btn-primary" type="submit">提交</button>
          </div>
        </form>
      </div>
    </div>

    <div v-if="state.modals.roomDetail && selectedRoomDetail" class="modal-mask" @mousedown.self="closeModal('roomDetail')">
      <div class="modal">
        <h3>研讨间详细信息</h3>
        <p><strong>名称：</strong>{{ selectedRoomDetail.name }}</p>
        <p><strong>位置：</strong>{{ selectedRoomDetail.location }}</p>
        <p><strong>容量：</strong>{{ selectedRoomDetail.capacity }} 人</p>
        <p><strong>状态：</strong>{{ roomStatusText(selectedRoomDetail.status) }}</p>
        <p><strong>设备：</strong>{{ (selectedRoomDetail.equipment || []).join("、") || "暂无" }}</p>
        <div class="modal-actions">
          <button type="button" class="btn btn-ghost" @click="closeModal('roomDetail')">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, watch } from "vue";
import { createApiClient } from "../api/httpClient";
import { createCommonApi } from "../api/commonApi";
import { createReaderApi } from "../api/readerApi";
import {
  bookingStatusText,
  compareByOrder,
  extractFloor,
  formatTime,
  norm,
  paginate,
  roleText,
  roomStatusText,
  statusClass,
  statusWeight,
  toIso
} from "../utils/viewFormatters";

const props = defineProps({
  token: { type: String, required: true },
  user: { type: Object, required: true }
});
const emit = defineEmits(["logout"]);
const FLOOR_LAYOUTS = {
  1: {
    title: "图书馆一层",
    spaces: [
      { id: "seminar_01", type: "seminar", label: "研讨室01", x: 20, y: 70, w: 220, h: 80 },
      { id: "seminar_02", type: "seminar", label: "研讨室02", x: 260, y: 70, w: 220, h: 80 },
      { id: "seminar_03", type: "seminar", label: "研讨室03", x: 500, y: 70, w: 220, h: 80 },
      { id: "seminar_04", type: "seminar", label: "研讨室04", x: 740, y: 70, w: 240, h: 80 },
      { id: "book_stack_1", type: "book-stack", label: "书库区", x: 20, y: 180, w: 180, h: 220 },
      { id: "reading_hall", type: "reading-area", label: "开放阅览区", x: 220, y: 180, w: 560, h: 220 },
      { id: "computer_zone", type: "computer-area", label: "电脑检索区", x: 800, y: 180, w: 180, h: 220 },
      { id: "wc", type: "restroom", label: "卫生间", x: 20, y: 430, w: 180, h: 80 },
      { id: "service", type: "service-desk", label: "服务台", x: 220, y: 430, w: 300, h: 80 },
      { id: "core", type: "vertical-core", label: "电梯+楼梯", x: 540, y: 430, w: 240, h: 80 },
      { id: "accessible_wc", type: "accessible-restroom", label: "无障碍WC", x: 800, y: 430, w: 180, h: 80 }
    ]
  },
  2: {
    title: "图书馆二层",
    spaces: [
      { id: "seminar_05", type: "seminar", label: "研讨室05", x: 20, y: 70, w: 220, h: 80 },
      { id: "seminar_06", type: "seminar", label: "研讨室06", x: 260, y: 70, w: 220, h: 80 },
      { id: "seminar_07", type: "seminar", label: "研讨室07", x: 500, y: 70, w: 220, h: 80 },
      { id: "seminar_08", type: "seminar", label: "研讨室08", x: 740, y: 70, w: 240, h: 80 },
      { id: "study_a", type: "study", label: "自习区 A", x: 20, y: 180, w: 300, h: 220 },
      { id: "study_b", type: "study", label: "自习区 B", x: 340, y: 180, w: 300, h: 220 },
      { id: "office", type: "office", label: "办公室", x: 660, y: 180, w: 320, h: 220 },
      { id: "humanities", type: "book-stack", label: "人文书库", x: 20, y: 430, w: 220, h: 80 },
      { id: "quiet_reading", type: "reading", label: "安静阅览区", x: 260, y: 430, w: 260, h: 80 },
      { id: "core", type: "vertical-core", label: "电梯+楼梯", x: 540, y: 430, w: 240, h: 80 },
      { id: "digital", type: "digital-resource", label: "数字资源区", x: 800, y: 430, w: 180, h: 80 }
    ]
  },
  3: {
    title: "图书馆三层",
    spaces: [
      { id: "seminar_09", type: "seminar", label: "研讨室09", x: 20, y: 70, w: 220, h: 80 },
      { id: "seminar_10", type: "seminar", label: "研讨室10", x: 260, y: 70, w: 220, h: 80 },
      { id: "seminar_11", type: "seminar", label: "研讨室11", x: 500, y: 70, w: 220, h: 80 },
      { id: "seminar_12", type: "seminar", label: "研讨室12", x: 740, y: 70, w: 240, h: 80 },
      { id: "digital_learning", type: "digital-learning", label: "数字学习区", x: 20, y: 180, w: 300, h: 220 },
      { id: "maker_space", type: "maker-space", label: "创客空间", x: 340, y: 180, w: 300, h: 220 },
      { id: "equipment", type: "equipment-room", label: "设备间", x: 660, y: 180, w: 320, h: 220 },
      { id: "science_stack", type: "book-stack", label: "理科书库", x: 20, y: 430, w: 220, h: 80 },
      { id: "multimedia", type: "multimedia", label: "多媒体区", x: 260, y: 430, w: 260, h: 80 },
      { id: "core", type: "vertical-core", label: "电梯+楼梯", x: 540, y: 430, w: 240, h: 80 },
      { id: "research", type: "research-area", label: "研究区", x: 800, y: 430, w: 180, h: 80 }
    ]
  }
};

const state = reactive({
  activeMenu: "home",
  rooms: [],
  myBookings: [],
  message: "",
  error: "",
  readerBookingForm: { roomId: "", roomQuery: "", startTime: "", endTime: "", purpose: "" },
  visualFloor: "1层",
  selectedVisualRoomId: "",
  selectedRoomDetailId: "",
  search: { rooms: "", myBookings: "" },
  roomSort: { floor: "none", capacity: "none", status: "none" },
  pagination: { rooms: 1, myBookings: 1 },
  pageJump: { rooms: 1, myBookings: 1 },
  modals: { readerBooking: false, roomDetail: false }
});
const TOAST_DURATION_MS = 3000;
let toastTimer = null;
const currentUser = reactive({
  id: props.user.id,
  username: props.user.username,
  role: props.user.role,
  creditScore: props.user.creditScore ?? 100,
  cancelCount: props.user.cancelCount ?? 0,
  totalCreditDeducted: props.user.totalCreditDeducted ?? 0
});

const request = createApiClient("/api", () => props.token);
const commonApi = createCommonApi(request);
const readerApi = createReaderApi(request);

const menuItems = [
  { key: "home", label: "首页", icon: "🏠" },
  { key: "rooms", label: "研讨间列表", icon: "🏢" },
  { key: "visualBooking", label: "预约管理", icon: "🗺️" },
  { key: "myBookings", label: "我的预约", icon: "📌" }
];
const currentMenuTitle = computed(() => menuItems.find((item) => item.key === state.activeMenu)?.label || "工作台");
const availableRooms = computed(() => state.rooms.filter((item) => item.status === "available").length);
const maintenanceRooms = computed(() => state.rooms.filter((item) => item.status === "maintenance").length);

const availableRoomOptions = computed(() => state.rooms.filter((item) => item.status === "available"));
const suggestedReaderRooms = computed(() => {
  const query = norm(state.readerBookingForm.roomQuery);
  if (!query) return [];
  return availableRoomOptions.value.filter((item) => norm(item.name).includes(query)).slice(0, 6);
});
const resolvedReaderRoom = computed(() => {
  const exactName = availableRoomOptions.value.find((item) => item.name === state.readerBookingForm.roomQuery);
  return exactName || null;
});
const visualFloorOptions = computed(() => {
  const floors = [...new Set(state.rooms.map(roomFloorLabel))].sort((a, b) => floorOrder(a) - floorOrder(b));
  return floors;
});
const visualRooms = computed(() => {
  const rooms = state.rooms
    .filter((room) => roomFloorLabel(room) === state.visualFloor)
    .sort(compareRoomSpatialOrder);
  return rooms.map((room) => {
    const position = roomSectionPosition(room);
    return { ...room, sectionX: position.x, sectionY: position.y };
  });
});
const currentFloorLayout = computed(() => FLOOR_LAYOUTS[floorOrder(state.visualFloor)] || FLOOR_LAYOUTS[1]);
const currentFloorSpaces = computed(() => {
  let seminarIndex = 0;
  return currentFloorLayout.value.spaces.map((space) => {
    if (space.type !== "seminar") return { ...space, room: null };
    const room = visualRooms.value[seminarIndex] || null;
    seminarIndex += 1;
    return { ...space, room };
  });
});
const selectedVisualRoom = computed(() => {
  if (state.selectedVisualRoomId) {
    return visualRooms.value.find((room) => room.id === state.selectedVisualRoomId) || null;
  }
  return visualRooms.value[0] || null;
});
const selectedRoomDetail = computed(() => state.rooms.find((room) => room.id === state.selectedRoomDetailId) || null);

const filterRooms = computed(() => {
  const q = norm(state.search.rooms);
  return state.rooms.filter((item) => [item.name, item.location, item.id].some((v) => norm(v).includes(q)));
});
const sortedRooms = computed(() => {
  const list = [...filterRooms.value];
  list.sort((a, b) => {
    const byFloor = compareByOrder(extractFloor(a.location), extractFloor(b.location), state.roomSort.floor);
    if (byFloor !== 0) return byFloor;
    const byCapacity = compareByOrder(Number(a.capacity) || 0, Number(b.capacity) || 0, state.roomSort.capacity);
    if (byCapacity !== 0) return byCapacity;
    const byStatus = compareByOrder(statusWeight(a.status), statusWeight(b.status), state.roomSort.status);
    if (byStatus !== 0) return byStatus;
    return norm(a.name).localeCompare(norm(b.name));
  });
  return list;
});
const filterMyBookings = computed(() => {
  const q = norm(state.search.myBookings);
  return state.myBookings.filter((item) => [item.status, item.room?.name || item.roomId].some((v) => norm(v).includes(q)));
});

const roomPage = computed(() => paginate(sortedRooms.value, state.pagination.rooms));
const myBookingPage = computed(() => paginate(filterMyBookings.value, state.pagination.myBookings));

watch(
  () => props.token,
  async () => {
    if (!props.token) return;
    state.activeMenu = "home";
    await run(async () => {
      await refreshProfile();
      await refreshRooms();
      await refreshMyBookings();
    });
  },
  { immediate: true }
);

watch(
  () => [state.search.rooms, state.roomSort.floor, state.roomSort.capacity, state.roomSort.status],
  () => {
    state.pagination.rooms = 1;
    state.pageJump.rooms = 1;
  }
);

watch(
  () => [state.message, state.error],
  () => scheduleToastClear()
);

watch(
  () => state.visualFloor,
  () => {
    const visibleIds = new Set(visualRooms.value.map((room) => room.id));
    if (!visibleIds.has(state.selectedVisualRoomId)) {
      state.selectedVisualRoomId = visualRooms.value[0]?.id || "";
    }
  }
);

function openModal(name) {
  state.modals[name] = true;
}
function closeModal(name) {
  state.modals[name] = false;
  if (name === "roomDetail") state.selectedRoomDetailId = "";
}
function chooseReaderRoom(room) {
  state.readerBookingForm.roomQuery = room.name;
}
function selectVisualRoom(roomId) {
  state.selectedVisualRoomId = roomId;
}
function openRoomDetail(roomId) {
  state.selectedRoomDetailId = roomId;
  openModal("roomDetail");
}
function bookVisualRoom(room) {
  chooseReaderRoom(room);
  state.activeMenu = "visualBooking";
  openModal("readerBooking");
}
function resolveReaderRoomId() {
  const byName = availableRoomOptions.value.find((item) => item.name === state.readerBookingForm.roomQuery);
  if (byName) return byName.id;
  const byId = availableRoomOptions.value.find((item) => item.id === state.readerBookingForm.roomQuery);
  if (byId) return byId.id;
  return "";
}
function goPage(key, totalPages) {
  const raw = Number(state.pageJump[key]);
  if (!Number.isFinite(raw)) return;
  const target = Math.min(Math.max(Math.trunc(raw), 1), Math.max(totalPages, 1));
  state.pagination[key] = target;
  state.pageJump[key] = target;
}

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

async function refreshRooms() {
  state.rooms = (await commonApi.getRooms()).rooms || [];
  if (!visualFloorOptions.value.includes(state.visualFloor)) {
    state.visualFloor = "全部楼层";
  }
}
async function refreshProfile() {
  const data = await commonApi.getMe();
  const user = data.user || {};
  currentUser.id = user.id || currentUser.id;
  currentUser.username = user.username || currentUser.username;
  currentUser.role = user.role || currentUser.role;
  currentUser.creditScore = user.creditScore ?? 100;
  currentUser.cancelCount = user.cancelCount ?? 0;
  currentUser.totalCreditDeducted = user.totalCreditDeducted ?? 0;
}
async function refreshMyBookings() {
  state.myBookings = (await readerApi.getMyBookings()).bookings || [];
}
async function refreshCurrent() {
  if (state.activeMenu === "home") {
    return run(async () => {
      await refreshProfile();
      await refreshRooms();
      await refreshMyBookings();
    }, "首页数据已刷新");
  }
  if (state.activeMenu === "rooms") return run(refreshRooms, "房间列表已刷新");
  if (state.activeMenu === "visualBooking") return run(refreshRooms, "预约管理已刷新");
  if (state.activeMenu === "myBookings") {
    return run(async () => {
      await refreshProfile();
      await refreshMyBookings();
    }, "我的预约已刷新");
  }
}

async function createReaderBooking() {
  await run(async () => {
    const roomId = resolveReaderRoomId();
    if (!roomId) throw new Error("请选择可用研讨间，或输入准确的研讨间名称。");
    await readerApi.createBooking({
      roomId,
      startTime: toIso(state.readerBookingForm.startTime),
      endTime: toIso(state.readerBookingForm.endTime),
      purpose: state.readerBookingForm.purpose
    });
    state.readerBookingForm.roomId = "";
    state.readerBookingForm.roomQuery = "";
    state.readerBookingForm.startTime = "";
    state.readerBookingForm.endTime = "";
    state.readerBookingForm.purpose = "";
    closeModal("readerBooking");
    await refreshProfile();
    await refreshMyBookings();
  }, "预约申请已提交");
}

function canCancelBooking(booking) {
  return booking?.status === "pending" || booking?.status === "approved";
}

function roomFloorLabel(room) {
  const location = String(room?.location || "");
  const digit = location.match(/(\d+)\s*层/);
  if (digit) return `${Number(digit[1])}层`;
  const chineseMap = { 一: 1, 二: 2, 三: 3, 四: 4, 五: 5, 六: 6, 七: 7, 八: 8, 九: 9 };
  const chinese = location.match(/([一二三四五六七八九])层/);
  if (chinese) return `${chineseMap[chinese[1]]}层`;
  return "未标注楼层";
}

function floorOrder(label) {
  const value = Number(String(label).match(/\d+/)?.[0]);
  return Number.isFinite(value) ? value : 999;
}

function compareRoomSpatialOrder(a, b) {
  const floorDiff = floorOrder(roomFloorLabel(a)) - floorOrder(roomFloorLabel(b));
  if (floorDiff !== 0) return floorDiff;
  const aCode = extractRoomCode(a.name);
  const bCode = extractRoomCode(b.name);
  const prefixDiff = aCode.prefix.localeCompare(bCode.prefix);
  if (prefixDiff !== 0) return prefixDiff;
  if (aCode.number !== bCode.number) return aCode.number - bCode.number;
  return norm(a.name).localeCompare(norm(b.name));
}

function extractRoomCode(name) {
  const text = String(name || "");
  const match = text.match(/([A-Za-z])\s*(\d{2,4})/);
  if (!match) return { prefix: "", number: Number.MAX_SAFE_INTEGER };
  return { prefix: match[1].toUpperCase(), number: Number(match[2]) };
}

function roomSectionPosition(room) {
  const code = extractRoomCode(room.name);
  const floor = floorOrder(roomFloorLabel(room));
  const seminarRooms = (FLOOR_LAYOUTS[floor]?.spaces || []).filter((space) => space.type === "seminar");
  const roomNumber = Number.isFinite(code.number) ? code.number % 100 : 1;
  const slot = Math.max(0, Math.min(3, roomNumber - 1));
  const target = seminarRooms[slot];
  if (target) {
    return { x: ((target.x + target.w / 2) / 1000) * 100, y: ((target.y + target.h / 2) / 600) * 100 };
  }
  const floorY = { 1: 73, 2: 49, 3: 25 }[floor] || 73;
  const leftSlots = [17, 29, 41, 53];
  const rightSlots = [59, 71, 83, 89];
  const isRightWing = code.prefix >= "C";
  const fallbackSlots = floor % 2 === 0 ? rightSlots : leftSlots;
  return {
    x: (isRightWing ? rightSlots : code.prefix >= "B" ? fallbackSlots : leftSlots)[slot] || 17,
    y: floorY
  };
}

async function cancelMyBooking(booking) {
  if (!booking?.id) return;
  const roomName = booking.room?.name || "该预约";
  if (!window.confirm(`确认取消 ${roomName} 吗？`)) return;
  await run(async () => {
    await readerApi.cancelBooking(booking.id);
    await refreshProfile();
    await refreshMyBookings();
  }, "预约已取消");
}
</script>
