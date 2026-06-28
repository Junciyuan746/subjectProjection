<template>
  <div class="page">
    <aside class="sidebar">
      <div class="brand">
        <p class="eyebrow">Library Console</p>
        <h2>预约系统</h2>
        <p>{{ roleText(user.role) }} · {{ user.username }}</p>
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
          <button v-if="hasPrimaryAction" class="btn btn-primary" @click="openPrimaryModal">{{ currentPrimaryAction }}</button>
        </div>
      </header>

      <section class="panel" v-if="state.activeMenu === 'home'">
        <div class="panel-head">
          <h2>首页概览</h2>
        </div>
        <section class="overview">
          <article class="metric-card"><p>研讨间总数</p><h3>{{ state.rooms.length }}</h3></article>
          <article class="metric-card"><p>可用研讨间</p><h3>{{ availableRooms }}</h3></article>
          <article class="metric-card"><p>维修中</p><h3>{{ maintenanceRooms }}</h3></article>
          <article class="metric-card"><p>待审核预约</p><h3>{{ pendingAdminBookings }}</h3></article>
          <article class="metric-card"><p>设备种类</p><h3>{{ equipmentRows.length }}</h3></article>
        </section>
      </section>

      <section class="panel" v-if="state.activeMenu === 'rooms'">
        <div class="panel-head">
          <div class="panel-title-group">
            <h2>研讨间管理</h2>
            <p class="hint-inline">
              <span>排序：</span>
              <label class="inline-control">楼层
                <select v-model="state.roomSort.floor" class="inline-select">
                  <option value="none">默认</option><option value="asc">从低到高</option><option value="desc">从高到低</option>
                </select>
              </label>
              <label class="inline-control">容量
                <select v-model="state.roomSort.capacity" class="inline-select">
                  <option value="none">默认</option><option value="asc">从小到大</option><option value="desc">从大到小</option>
                </select>
              </label>
              <label class="inline-control">状态
                <select v-model="state.roomSort.status" class="inline-select">
                  <option value="none">默认</option><option value="asc">可用优先</option><option value="desc">维修优先</option>
                </select>
              </label>
            </p>
          </div>
          <div class="toolbar">
            <input v-model="state.search.rooms" placeholder="搜索名称 / 位置" />
            <button class="btn btn-ghost" @click="run(refreshRooms, '研讨间管理已刷新')">刷新</button>
          </div>
        </div>
        <div v-if="selectedRoomIdsCount" class="toolbar">
          <span class="muted">已选 {{ selectedRoomIdsCount }} 间</span>
          <button class="btn btn-ghost" :disabled="!selectedRoomIdsCount" @click="bulkUpdateRoomsStatus('available')">批量设为可用</button>
          <button class="btn btn-ghost" :disabled="!selectedRoomIdsCount" @click="bulkUpdateRoomsStatus('maintenance')">批量设为维护</button>
          <button class="btn btn-ghost review-reject" :disabled="!selectedRoomIdsCount" @click="bulkDeleteRooms">批量删除</button>
          <button class="btn btn-ghost" :disabled="!selectedRoomIdsCount" @click="clearRoomSelection">清空选择</button>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>
                  <input
                    type="checkbox"
                    :checked="allRoomsOnPageSelected"
                    @change="togglePageRoomSelection($event.target.checked)"
                  />
                </th>
                <th>名称</th>
                <th>位置</th>
                <th>容量</th>
                <th>状态</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="room in roomPage.items" :key="room.id">
                <td>
                  <input
                    type="checkbox"
                    :checked="isRoomSelected(room.id)"
                    @change="setRoomSelected(room.id, $event.target.checked)"
                  />
                </td>
                <td>{{ room.name }}</td><td>{{ room.location }}</td><td>{{ room.capacity }}</td>
                <td><span class="status" :class="statusClass(room.status)">{{ roomStatusText(room.status) }}</span></td>
                <td>
                  <div class="booking-card-actions">
                    <button
                      class="btn btn-ghost"
                      @click="toggleRoomStatus(room)"
                    >
                      {{ room.status === "available" ? "设为维护" : "设为可用" }}
                    </button>
                    <button class="btn btn-ghost review-reject" @click="deleteRoom(room)">删除研讨间</button>
                    <button class="btn btn-ghost" @click="openRoomDetail(room.id)">详细信息</button>
                  </div>
                </td>
              </tr>
              <tr v-if="!roomPage.items.length"><td colspan="6" class="empty">暂无数据</td></tr>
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

      <section class="panel" v-if="state.activeMenu === 'equipment'">
        <div class="panel-head">
          <div class="panel-title-group">
            <h2>设备管理</h2>
          </div>
          <div class="toolbar">
            <input v-model="state.search.equipment" placeholder="搜索设备 / 研讨间 / 状态" />
            <button class="btn btn-ghost" @click="run(refreshRooms, '设备数据已刷新')">刷新</button>
          </div>
        </div>
        <section class="overview">
          <article class="metric-card"><p>设备种类</p><h3>{{ equipmentRows.length }}</h3></article>
          <article class="metric-card"><p>设备配置总数</p><h3>{{ equipmentTotalUsages }}</h3></article>
          <article class="metric-card"><p>可用设备配置</p><h3>{{ equipmentAvailableUsages }}</h3></article>
          <article class="metric-card"><p>维护中设备配置</p><h3>{{ equipmentMaintenanceUsages }}</h3></article>
        </section>
        <div class="table-wrap">
          <table class="table">
            <thead>
              <tr><th>设备名称</th><th>配置数量</th><th>可用数量</th><th>维护数量</th><th>当前状态</th><th>操作</th></tr>
            </thead>
            <tbody>
              <tr v-for="equipment in equipmentPage.items" :key="equipment.name">
                <td>{{ equipment.name }}</td>
                <td>{{ equipment.roomCount }}</td>
                <td>{{ equipment.availableCount }}</td>
                <td>{{ equipment.maintenanceCount }}</td>
                <td><span class="status" :class="equipmentStatusClass(equipment)">{{ equipmentStatusText(equipment) }}</span></td>
                <td><button class="btn btn-ghost" @click="openEquipmentDetail(equipment.name)">查看研讨间</button></td>
              </tr>
              <tr v-if="!equipmentPage.items.length"><td colspan="6" class="empty">暂无设备数据</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <span>共 {{ equipmentPage.total }} 条</span>
          <button class="btn btn-ghost" :disabled="equipmentPage.page <= 1" @click="state.pagination.equipment = equipmentPage.page - 1">上一页</button>
          <span>{{ equipmentPage.page }} / {{ equipmentPage.totalPages }}</span>
          <button class="btn btn-ghost" :disabled="equipmentPage.page >= equipmentPage.totalPages" @click="state.pagination.equipment = equipmentPage.page + 1">下一页</button>
          <span>跳至</span>
          <input v-model.number="state.pageJump.equipment" type="number" min="1" :max="equipmentPage.totalPages" class="page-input" />
          <button class="btn btn-ghost" @click="goPage('equipment', equipmentPage.totalPages)">跳转</button>
        </div>
      </section>

      <section class="panel" v-if="state.activeMenu === 'adminBookings'">
        <div class="panel-head">
          <h2>全部预约</h2>
          <div class="toolbar">
            <input v-model="state.search.adminBookings" placeholder="搜索读者 / 房间 / 状态" />
            <button class="btn btn-ghost" @click="run(refreshAdminBookings, '预约列表已刷新')">刷新</button>
          </div>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>读者</th><th>房间</th><th>状态</th><th>时间段</th><th>操作</th></tr></thead>
            <tbody>
              <tr v-for="booking in adminBookingPage.items" :key="booking.id">
                <td>{{ booking.user?.username || "未知读者" }}</td>
                <td>{{ booking.room?.name || "未知房间" }}</td>
                <td><span class="status" :class="statusClass(booking.status)">{{ bookingStatusText(booking.status) }}</span></td>
                <td>{{ formatTime(booking.startTime) }} - {{ formatTime(booking.endTime) }}</td>
                <td>
                  <div class="booking-card-actions">
                    <button
                      class="btn btn-ghost review-pass"
                      :disabled="booking.status !== 'pending'"
                      @click="quickReview(booking.id, 'approve')"
                    >
                      通过审核
                    </button>
                    <button
                      class="btn btn-ghost review-reject"
                      :disabled="booking.status !== 'pending'"
                      @click="quickReview(booking.id, 'reject')"
                    >
                      拒绝预约
                    </button>
                    <button class="btn btn-ghost" @click="openBookingDetail(booking.id)">详细</button>
                  </div>
                </td>
              </tr>
              <tr v-if="!adminBookingPage.items.length"><td colspan="5" class="empty">暂无数据</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <span>共 {{ adminBookingPage.total }} 条</span>
          <button class="btn btn-ghost" :disabled="adminBookingPage.page <= 1" @click="state.pagination.adminBookings = adminBookingPage.page - 1">上一页</button>
          <span>{{ adminBookingPage.page }} / {{ adminBookingPage.totalPages }}</span>
          <button class="btn btn-ghost" :disabled="adminBookingPage.page >= adminBookingPage.totalPages" @click="state.pagination.adminBookings = adminBookingPage.page + 1">下一页</button>
          <span>跳至</span>
          <input v-model.number="state.pageJump.adminBookings" type="number" min="1" :max="adminBookingPage.totalPages" class="page-input" />
          <button class="btn btn-ghost" @click="goPage('adminBookings', adminBookingPage.totalPages)">跳转</button>
        </div>
      </section>

      <section class="panel" v-if="state.activeMenu === 'readers'">
        <div class="panel-head">
          <h2>读者列表</h2>
          <div class="toolbar">
            <input v-model="state.search.readers" placeholder="搜索读者用户名" />
            <button class="btn btn-ghost" @click="run(refreshReaders, '读者列表已刷新')">刷新</button>
          </div>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>用户名</th><th>角色</th><th>当前信用</th><th>取消次数</th><th>累计扣分</th><th>信用状态</th></tr></thead>
            <tbody>
              <tr v-for="reader in readersPage.items" :key="reader.id">
                <td>{{ reader.username }}</td>
                <td>{{ roleText(reader.role) }}</td>
                <td>{{ reader.creditScore }}</td>
                <td>{{ reader.cancelCount }}</td>
                <td>{{ reader.totalCreditDeducted }}</td>
                <td>
                  <span class="status" :class="reader.creditScore <= 60 ? 'status-bad' : 'status-ok'">
                    {{ reader.creditScore <= 60 ? "已限制新增预约" : "正常" }}
                  </span>
                </td>
              </tr>
              <tr v-if="!readersPage.items.length"><td colspan="6" class="empty">暂无数据</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <span>共 {{ readersPage.total }} 条</span>
          <button class="btn btn-ghost" :disabled="readersPage.page <= 1" @click="state.pagination.readers = readersPage.page - 1">上一页</button>
          <span>{{ readersPage.page }} / {{ readersPage.totalPages }}</span>
          <button class="btn btn-ghost" :disabled="readersPage.page >= readersPage.totalPages" @click="state.pagination.readers = readersPage.page + 1">下一页</button>
          <span>跳至</span>
          <input v-model.number="state.pageJump.readers" type="number" min="1" :max="readersPage.totalPages" class="page-input" />
          <button class="btn btn-ghost" @click="goPage('readers', readersPage.totalPages)">跳转</button>
        </div>
      </section>

      <section class="panel" v-if="state.activeMenu === 'logs'">
        <div class="panel-head">
          <h2>操作日志</h2>
          <div class="toolbar">
            <input v-model="state.search.logs" placeholder="搜索动作日志" />
            <button class="btn btn-ghost" @click="run(refreshLogs, '日志已刷新')">刷新</button>
          </div>
        </div>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>时间</th><th>动作</th><th>管理员</th><th>目标</th></tr></thead>
            <tbody>
              <tr v-for="log in logsPage.items" :key="log.id">
                <td>{{ formatTime(log.createdAt) }}</td><td>{{ log.action }}</td>
                <td class="muted">{{ log.adminUserId }}</td><td class="muted">{{ log.targetId }}</td>
              </tr>
              <tr v-if="!logsPage.items.length"><td colspan="4" class="empty">暂无数据</td></tr>
            </tbody>
          </table>
        </div>
        <div class="pagination">
          <span>共 {{ logsPage.total }} 条</span>
          <button class="btn btn-ghost" :disabled="logsPage.page <= 1" @click="state.pagination.logs = logsPage.page - 1">上一页</button>
          <span>{{ logsPage.page }} / {{ logsPage.totalPages }}</span>
          <button class="btn btn-ghost" :disabled="logsPage.page >= logsPage.totalPages" @click="state.pagination.logs = logsPage.page + 1">下一页</button>
          <span>跳至</span>
          <input v-model.number="state.pageJump.logs" type="number" min="1" :max="logsPage.totalPages" class="page-input" />
          <button class="btn btn-ghost" @click="goPage('logs', logsPage.totalPages)">跳转</button>
        </div>
      </section>

      <section class="panel" v-if="state.activeMenu === 'reports'">
        <div class="panel-head">
          <h2>每日预约操作报表</h2>
          <div class="toolbar">
            <label class="field-inline">
              <span>开始日期</span>
              <input v-model="state.reportRange.startDate" type="date" />
            </label>
            <label class="field-inline">
              <span>结束日期</span>
              <input v-model="state.reportRange.endDate" type="date" />
            </label>
            <button class="btn btn-ghost" @click="resetReportRange">重置区间</button>
            <button class="btn btn-ghost" @click="state.showReportDetails = !state.showReportDetails">
              {{ state.showReportDetails ? "隐藏具体信息" : "显示具体信息" }}
            </button>
            <button class="btn btn-ghost" @click="run(refreshLogs, '报表数据已刷新')">刷新报表</button>
          </div>
        </div>
        <div class="toolbar">
          <label class="field-inline">
            <span>图表指标</span>
            <select v-model="state.reportChartMetric">
              <option value="total">操作总计</option>
              <option value="approved">通过审核</option>
              <option value="rejected">拒绝预约</option>
              <option value="cancelledByAdmin">管理员取消</option>
            </select>
          </label>
          <div class="field-inline">
            <span>图表类型</span>
            <button
              type="button"
              class="btn btn-ghost"
              :class="{ 'btn-active': state.reportChartType === 'line' }"
              @click="state.reportChartType = 'line'"
            >
              折线图
            </button>
            <button
              type="button"
              class="btn btn-ghost"
              :class="{ 'btn-active': state.reportChartType === 'bar' }"
              @click="state.reportChartType = 'bar'"
            >
              柱状图
            </button>
          </div>
        </div>
        <section class="overview">
          <article class="metric-card"><p>✅ 通过审核</p><h3>{{ reportSummary.approved }}</h3></article>
          <article class="metric-card"><p>⛔ 拒绝预约</p><h3>{{ reportSummary.rejected }}</h3></article>
          <article class="metric-card"><p>🛑 管理员取消</p><h3>{{ reportSummary.cancelledByAdmin }}</h3></article>
          <article class="metric-card"><p>📊 操作总计</p><h3>{{ reportSummary.total }}</h3></article>
        </section>
        <div class="chart-panel">
          <div class="panel-head">
            <h3>{{ reportChartMetricLabel }}趋势（{{ state.reportChartType === "line" ? "折线图" : "柱状图" }}）</h3>
          </div>
          <div v-if="reportChartRowsAsc.length >= 2" class="report-chart-wrap">
            <svg class="report-chart" viewBox="0 0 760 240" preserveAspectRatio="none">
              <template v-if="state.reportChartType === 'line'">
                <polyline class="report-chart-line" :points="reportChartPoints" />
                <circle
                  v-for="point in reportChartRowsAsc"
                  :key="point.dateKey"
                  class="report-chart-dot"
                  :cx="reportChartPointX(point)"
                  :cy="reportChartPointY(point)"
                  r="3"
                />
              </template>
              <template v-else>
                <rect
                  v-for="point in reportChartRowsAsc"
                  :key="point.dateKey"
                  class="report-chart-bar"
                  :x="reportChartBarX(point)"
                  :y="reportChartPointY(point)"
                  :width="reportChartBarWidth"
                  :height="210 - reportChartPointY(point)"
                  rx="2"
                />
              </template>
            </svg>
            <div class="report-chart-labels">
              <span v-for="item in reportChartRowsAsc" :key="item.dateKey">{{ item.date }}</span>
            </div>
          </div>
          <p v-else class="empty">至少需要两天数据才能生成折线图</p>
        </div>
        <div v-if="state.showReportDetails" class="table-wrap">
          <table class="table">
            <thead>
              <tr>
                <th>日期</th>
                <th>通过审核</th>
                <th>拒绝预约</th>
                <th>管理员取消</th>
                <th>合计</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in bookingDailyReportRows" :key="row.date">
                <td>{{ row.date }}</td>
                <td>{{ row.approved }}</td>
                <td>{{ row.rejected }}</td>
                <td>{{ row.cancelledByAdmin }}</td>
                <td>{{ row.total }}</td>
              </tr>
              <tr v-if="!bookingDailyReportRows.length">
                <td colspan="5" class="empty">暂无预约操作数据</td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-else class="empty">具体信息已隐藏</p>
      </section>
    </main>

    <div class="toast-stack">
      <p v-if="state.message" class="toast toast-success">{{ state.message }}</p>
      <p v-if="state.error" class="toast toast-error">{{ state.error }}</p>
    </div>

    <div v-if="state.modals.createRoom" class="modal-mask" @mousedown.self="closeModal('createRoom')">
      <div class="modal">
        <h3>新增房间</h3>
        <form class="form" @submit.prevent="createRoom">
          <label class="field"><span>房间名称</span><input v-model="state.roomForm.name" required /></label>
          <label class="field">
            <span>位置</span>
            <select v-model="state.roomForm.location" required>
              <option value="图书馆1层">图书馆1层</option>
              <option value="图书馆2层">图书馆2层</option>
              <option value="图书馆3层">图书馆3层</option>
            </select>
          </label>
          <label class="field"><span>容量</span><input v-model.number="state.roomForm.capacity" type="number" required /></label>
          <label class="field"><span>状态</span><select v-model="state.roomForm.status"><option value="available">可用</option><option value="maintenance">维修中</option></select></label>
          <div class="field">
            <span>设备</span>
            <div class="checkbox-grid">
              <label v-for="equipment in equipmentOptions" :key="equipment" class="checkbox-item">
                <input v-model="state.roomForm.equipment" type="checkbox" :value="equipment" />
                <span>{{ equipment }}</span>
              </label>
            </div>
          </div>
          <div class="modal-actions"><button type="button" class="btn btn-ghost" @click="closeModal('createRoom')">取消</button><button class="btn btn-primary" type="submit">保存</button></div>
        </form>
      </div>
    </div>

    <div v-if="state.modals.roomDetail && selectedRoom" class="modal-mask" @mousedown.self="closeModal('roomDetail')">
      <div class="modal">
        <h3>研讨间详细信息</h3>
        <template v-if="!state.roomDetailEditing">
          <p><strong>名称：</strong>{{ selectedRoom.name }}</p>
          <p><strong>位置：</strong>{{ selectedRoom.location }}</p>
          <p><strong>容量：</strong>{{ selectedRoom.capacity }}</p>
          <p><strong>状态：</strong>{{ roomStatusText(selectedRoom.status) }}</p>
          <p><strong>设备：</strong>{{ (selectedRoom.equipment || []).join("、") || "暂无" }}</p>
          <div class="modal-actions">
            <button type="button" class="btn btn-primary" @click="startEditRoomDetail">修改</button>
            <button type="button" class="btn btn-ghost" @click="closeModal('roomDetail')">关闭</button>
          </div>
        </template>
        <form v-else class="form" @submit.prevent="saveRoomDetail">
          <label class="field"><span>房间名称</span><input v-model="state.roomDetailForm.name" required /></label>
          <label class="field"><span>位置</span><input v-model="state.roomDetailForm.location" required /></label>
          <label class="field"><span>容量</span><input v-model.number="state.roomDetailForm.capacity" type="number" required /></label>
          <label class="field"><span>状态</span><select v-model="state.roomDetailForm.status"><option value="available">可用</option><option value="maintenance">维修中</option></select></label>
          <div class="field">
            <span>设备</span>
            <div class="checkbox-grid">
              <label v-for="equipment in equipmentOptions" :key="equipment" class="checkbox-item">
                <input v-model="state.roomDetailForm.equipment" type="checkbox" :value="equipment" />
                <span>{{ equipment }}</span>
              </label>
            </div>
          </div>
          <div class="modal-actions">
            <button type="button" class="btn btn-ghost" @click="cancelEditRoomDetail">取消</button>
            <button type="submit" class="btn btn-primary">保存</button>
          </div>
        </form>
      </div>
    </div>

    <div v-if="state.modals.equipmentDetail && selectedEquipment" class="modal-mask" @mousedown.self="closeModal('equipmentDetail')">
      <div class="modal">
        <h3>{{ selectedEquipment.name }} 设备明细</h3>
        <p><strong>配置数量：</strong>{{ selectedEquipment.roomCount }}</p>
        <p><strong>可用：</strong>{{ selectedEquipment.availableCount }}，<strong>维护：</strong>{{ selectedEquipment.maintenanceCount }}</p>
        <div class="table-wrap">
          <table class="table">
            <thead><tr><th>研讨间</th><th>位置</th><th>设备状态</th></tr></thead>
            <tbody>
              <tr v-for="room in selectedEquipment.rooms" :key="room.id">
                <td>{{ room.name }}</td>
                <td>{{ room.location }}</td>
                <td><span class="status" :class="statusClass(room.status)">{{ roomStatusText(room.status) }}</span></td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="modal-actions">
          <button type="button" class="btn btn-ghost" @click="closeModal('equipmentDetail')">关闭</button>
        </div>
      </div>
    </div>

    <div v-if="state.modals.bookingDetail && selectedDetailBooking" class="modal-mask" @mousedown.self="closeModal('bookingDetail')">
      <div class="modal">
        <h3>预约详情</h3>
        <p><strong>预约ID：</strong>{{ selectedDetailBooking.id }}</p>
        <p><strong>读者：</strong>{{ selectedDetailBooking.user?.username || "未知读者" }}</p>
        <p><strong>房间：</strong>{{ selectedDetailBooking.room?.name || "未知房间" }}</p>
        <p><strong>开始时间：</strong>{{ formatTime(selectedDetailBooking.startTime) }}</p>
        <p><strong>结束时间：</strong>{{ formatTime(selectedDetailBooking.endTime) }}</p>
        <p><strong>用途：</strong>{{ selectedDetailBooking.purpose || "无" }}</p>
        <p v-if="selectedDetailBooking.status !== 'pending'">
          <strong>状态：</strong>{{ bookingStatusText(selectedDetailBooking.status) }}
        </p>
        <p v-if="selectedDetailBooking.status === 'rejected'">
          <strong>拒绝原因：</strong>{{ selectedDetailBooking.rejectReason || "未填写" }}
        </p>
        <p v-if="selectedDetailBooking.status === 'cancelled'">
          <strong>取消：</strong>该预约已取消
        </p>
        <label v-if="selectedDetailBooking.status === 'pending'" class="field">
          <span>拒绝原因（仅拒绝时生效）</span>
          <input v-model="state.reviewRejectReason" />
        </label>
        <div class="modal-actions">
          <button
            v-if="selectedDetailBooking.status === 'pending'"
            type="button"
            class="btn btn-primary"
            @click="reviewFromDetail('approve')"
          >
            通过审核
          </button>
          <button
            v-if="selectedDetailBooking.status === 'pending'"
            type="button"
            class="btn btn-ghost review-reject"
            @click="reviewFromDetail('reject')"
          >
            拒绝预约
          </button>
          <button type="button" class="btn btn-ghost" @click="closeModal('bookingDetail')">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, watch } from "vue";
import { createApiClient } from "../api/httpClient";
import { createAdminApi } from "../api/adminApi";
import { createCommonApi } from "../api/commonApi";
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
  statusWeight
} from "../utils/viewFormatters";

const props = defineProps({
  token: { type: String, required: true },
  user: { type: Object, required: true }
});
const emit = defineEmits(["logout"]);
const DEFAULT_EQUIPMENT_OPTIONS = ["白板", "投影", "显示屏", "无线投屏", "视频会议设备", "电子白板", "音响"];

const state = reactive({
  activeMenu: "home",
  rooms: [],
  readers: [],
  adminBookings: [],
  logs: [],
  message: "",
  error: "",
  roomForm: { name: "", location: "图书馆1层", capacity: 4, equipment: [], status: "available" },
  roomDetailForm: { name: "", location: "", capacity: 4, equipment: [], status: "available" },
  roomDetailEditing: false,
  selectedRoomIds: [],
  selectedRoomId: "",
  selectedEquipmentName: "",
  selectedDetailBookingId: "",
  reviewRejectReason: "",
  reportRange: { startDate: "", endDate: "" },
  reportChartMetric: "total",
  reportChartType: "line",
  showReportDetails: true,
  search: { rooms: "", equipment: "", adminBookings: "", readers: "", logs: "" },
  roomSort: { floor: "none", capacity: "none", status: "none" },
  pagination: { rooms: 1, equipment: 1, adminBookings: 1, readers: 1, logs: 1 },
  pageJump: { rooms: 1, equipment: 1, adminBookings: 1, readers: 1, logs: 1 },
  modals: { createRoom: false, roomDetail: false, equipmentDetail: false, bookingDetail: false }
});
const TOAST_DURATION_MS = 3000;
let toastTimer = null;

const request = createApiClient("/api", () => props.token);
const commonApi = createCommonApi(request);
const adminApi = createAdminApi(request);

const menuItems = [
  { key: "home", label: "首页", icon: "🏠" },
  { key: "rooms", label: "研讨间管理", icon: "🏢" },
  { key: "equipment", label: "设备管理", icon: "🛠️" },
  { key: "adminBookings", label: "预约管理", icon: "📅" },
  { key: "readers", label: "读者管理", icon: "👥" },
  { key: "logs", label: "操作日志", icon: "🧾" },
  { key: "reports", label: "报表", icon: "📊" }
];
const currentMenuTitle = computed(() => menuItems.find((item) => item.key === state.activeMenu)?.label || "工作台");
const currentPrimaryAction = computed(() => {
  if (state.activeMenu === "rooms") return "新增房间";
  return "";
});
const hasPrimaryAction = computed(() => Boolean(currentPrimaryAction.value));

const availableRooms = computed(() => state.rooms.filter((item) => item.status === "available").length);
const maintenanceRooms = computed(() => state.rooms.filter((item) => item.status === "maintenance").length);
const pendingAdminBookings = computed(() => state.adminBookings.filter((item) => item.status === "pending").length);
const selectedRoomIdsCount = computed(() => state.selectedRoomIds.length);
const selectedRoom = computed(() => state.rooms.find((item) => item.id === state.selectedRoomId) || null);
const selectedDetailBooking = computed(() => state.adminBookings.find((item) => item.id === state.selectedDetailBookingId) || null);
const equipmentOptions = computed(() => {
  const options = new Set(DEFAULT_EQUIPMENT_OPTIONS);
  state.rooms.forEach((room) => (room.equipment || []).forEach((equipment) => options.add(equipment)));
  return [...options].sort((a, b) => norm(a).localeCompare(norm(b)));
});
const equipmentRows = computed(() => {
  const map = new Map();
  state.rooms.forEach((room) => {
    const roomEquipment = [...new Set(room.equipment || [])];
    roomEquipment.forEach((equipment) => {
      if (!map.has(equipment)) {
        map.set(equipment, { name: equipment, roomCount: 0, availableCount: 0, maintenanceCount: 0, rooms: [] });
      }
      const row = map.get(equipment);
      row.roomCount += 1;
      if (room.status === "maintenance") row.maintenanceCount += 1;
      else row.availableCount += 1;
      row.rooms.push(room);
    });
  });
  return [...map.values()].sort((a, b) => norm(a.name).localeCompare(norm(b.name)));
});
const selectedEquipment = computed(() => equipmentRows.value.find((item) => item.name === state.selectedEquipmentName) || null);
const equipmentTotalUsages = computed(() => equipmentRows.value.reduce((total, item) => total + item.roomCount, 0));
const equipmentAvailableUsages = computed(() => equipmentRows.value.reduce((total, item) => total + item.availableCount, 0));
const equipmentMaintenanceUsages = computed(() => equipmentRows.value.reduce((total, item) => total + item.maintenanceCount, 0));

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
const filterAdminBookings = computed(() => {
  const q = norm(state.search.adminBookings);
  return state.adminBookings.filter((item) =>
    [item.id, item.status, item.user?.username || item.userId, item.room?.name || item.roomId].some((v) => norm(v).includes(q))
  );
});
const filterReaders = computed(() => {
  const q = norm(state.search.readers);
  return state.readers.filter((item) =>
    [item.id, item.username, item.creditScore, item.cancelCount, item.totalCreditDeducted].some((v) => norm(v).includes(q))
  );
});
const filterEquipment = computed(() => {
  const q = norm(state.search.equipment);
  return equipmentRows.value.filter((item) =>
    [
      item.name,
      equipmentStatusText(item),
      ...item.rooms.flatMap((room) => [room.name, room.location, roomStatusText(room.status)])
    ].some((v) => norm(v).includes(q))
  );
});
const filterLogs = computed(() => {
  const q = norm(state.search.logs);
  return state.logs.filter((item) => [item.action, item.targetId, item.adminUserId].some((v) => norm(v).includes(q)));
});

const roomPage = computed(() => paginate(sortedRooms.value, state.pagination.rooms));
const equipmentPage = computed(() => paginate(filterEquipment.value, state.pagination.equipment));
const adminBookingPage = computed(() => paginate(filterAdminBookings.value, state.pagination.adminBookings));
const readersPage = computed(() => paginate(filterReaders.value, state.pagination.readers));
const logsPage = computed(() => paginate(filterLogs.value, state.pagination.logs));
const bookingReportFilteredLogs = computed(() => {
  const bookingActions = new Set([
    "booking_approved",
    "booking_rejected",
    "booking_cancelled_by_admin"
  ]);
  const start = state.reportRange.startDate;
  const end = state.reportRange.endDate;
  return state.logs.filter((item) => {
    if (!bookingActions.has(item.action)) return false;
    const dayKey = toLocalDateKey(item.createdAt);
    if (start && dayKey < start) return false;
    if (end && dayKey > end) return false;
    return true;
  });
});
const bookingDailyReportRows = computed(() => {
  const grouped = new Map();
  bookingReportFilteredLogs.value.forEach((item) => {
    const dateKey = toLocalDateKey(item.createdAt);
    if (!grouped.has(dateKey)) {
      grouped.set(dateKey, {
        dateKey,
        date: formatDateFromKey(dateKey),
        approved: 0,
        rejected: 0,
        cancelledByAdmin: 0,
        total: 0
      });
    }
    const row = grouped.get(dateKey);
    if (item.action === "booking_approved") row.approved += 1;
    if (item.action === "booking_rejected") row.rejected += 1;
    if (item.action === "booking_cancelled_by_admin") row.cancelledByAdmin += 1;
    row.total += 1;
  });
  return [...grouped.values()].sort((a, b) => b.dateKey.localeCompare(a.dateKey));
});
const reportSummary = computed(() =>
  bookingDailyReportRows.value.reduce(
    (acc, row) => {
      acc.approved += row.approved;
      acc.rejected += row.rejected;
      acc.cancelledByAdmin += row.cancelledByAdmin;
      acc.total += row.total;
      return acc;
    },
    { approved: 0, rejected: 0, cancelledByAdmin: 0, total: 0 }
  )
);
const reportChartRowsAsc = computed(() =>
  [...bookingDailyReportRows.value].sort((a, b) => a.dateKey.localeCompare(b.dateKey))
);
const reportChartMetricLabel = computed(() => {
  const map = {
    total: "操作总计",
    approved: "通过审核",
    rejected: "拒绝预约",
    cancelledByAdmin: "管理员取消"
  };
  return map[state.reportChartMetric] || "操作总计";
});
const reportChartMaxValue = computed(() => {
  const values = reportChartRowsAsc.value.map((item) => Number(item[state.reportChartMetric]) || 0);
  return Math.max(1, ...values);
});
const reportChartPoints = computed(() =>
  reportChartRowsAsc.value
    .map((item) => `${reportChartPointX(item)},${reportChartPointY(item)}`)
    .join(" ")
);
const reportChartBarWidth = computed(() => {
  const count = reportChartRowsAsc.value.length;
  if (count <= 1) return 80;
  return Math.max(12, Math.min(80, (700 / count) * 0.62));
});
const roomPageIds = computed(() => roomPage.value.items.map((item) => item.id));
const allRoomsOnPageSelected = computed(() =>
  roomPageIds.value.length > 0 && roomPageIds.value.every((id) => state.selectedRoomIds.includes(id))
);

watch(
  () => props.token,
  async () => {
    if (!props.token) return;
    state.activeMenu = "home";
    await run(async () => {
      await refreshRooms();
      await refreshReaders();
      await refreshAdminBookings();
      await refreshLogs();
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
  () => state.search.equipment,
  () => {
    state.pagination.equipment = 1;
    state.pageJump.equipment = 1;
  }
);
watch(
  () => [state.message, state.error],
  () => scheduleToastClear()
);
watch(
  () => state.rooms,
  () => {
    const roomIdSet = new Set(state.rooms.map((room) => room.id));
    state.selectedRoomIds = state.selectedRoomIds.filter((id) => roomIdSet.has(id));
  }
);

function openModal(name) {
  state.modals[name] = true;
}
function closeModal(name) {
  state.modals[name] = false;
  if (name === "roomDetail") {
    state.roomDetailEditing = false;
  }
  if (name === "equipmentDetail") {
    state.selectedEquipmentName = "";
  }
}
function goPage(key, totalPages) {
  const raw = Number(state.pageJump[key]);
  if (!Number.isFinite(raw)) return;
  const target = Math.min(Math.max(Math.trunc(raw), 1), Math.max(totalPages, 1));
  state.pagination[key] = target;
  state.pageJump[key] = target;
}
function openPrimaryModal() {
  if (state.activeMenu === "rooms") return openModal("createRoom");
}
function openBookingDetail(bookingId) {
  state.selectedDetailBookingId = bookingId;
  state.reviewRejectReason = "";
  openModal("bookingDetail");
}
function openRoomDetail(roomId) {
  state.selectedRoomId = roomId;
  state.roomDetailEditing = false;
  openModal("roomDetail");
}
function openEquipmentDetail(equipmentName) {
  state.selectedEquipmentName = equipmentName;
  openModal("equipmentDetail");
}
function isRoomSelected(roomId) {
  return state.selectedRoomIds.includes(roomId);
}
function setRoomSelected(roomId, checked) {
  if (checked) {
    if (!state.selectedRoomIds.includes(roomId)) state.selectedRoomIds.push(roomId);
    return;
  }
  state.selectedRoomIds = state.selectedRoomIds.filter((id) => id !== roomId);
}
function togglePageRoomSelection(checked) {
  if (checked) {
    const merged = new Set([...state.selectedRoomIds, ...roomPageIds.value]);
    state.selectedRoomIds = [...merged];
    return;
  }
  const pageIdSet = new Set(roomPageIds.value);
  state.selectedRoomIds = state.selectedRoomIds.filter((id) => !pageIdSet.has(id));
}
function clearRoomSelection() {
  state.selectedRoomIds = [];
}
function resetReportRange() {
  state.reportRange.startDate = "";
  state.reportRange.endDate = "";
}
function startEditRoomDetail() {
  if (!selectedRoom.value) return;
  state.roomDetailForm.name = selectedRoom.value.name || "";
  state.roomDetailForm.location = selectedRoom.value.location || "";
  state.roomDetailForm.capacity = Number(selectedRoom.value.capacity) || 4;
  state.roomDetailForm.status = selectedRoom.value.status || "available";
  state.roomDetailForm.equipment = normalizeEquipmentList(selectedRoom.value.equipment || []);
  state.roomDetailEditing = true;
}
function cancelEditRoomDetail() {
  state.roomDetailEditing = false;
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
}
async function refreshReaders() {
  state.readers = (await adminApi.getReaders()).readers || [];
}
async function refreshAdminBookings() {
  state.adminBookings = (await adminApi.getBookings()).bookings || [];
}
async function refreshLogs() {
  state.logs = (await adminApi.getLogs()).logs || [];
}
async function refreshCurrent() {
  if (state.activeMenu === "home") {
    return run(async () => {
      await refreshRooms();
      await refreshAdminBookings();
    }, "首页数据已刷新");
  }
  if (state.activeMenu === "rooms") return run(refreshRooms, "研讨间管理已刷新");
  if (state.activeMenu === "equipment") return run(refreshRooms, "设备数据已刷新");
  if (state.activeMenu === "adminBookings") return run(refreshAdminBookings, "预约列表已刷新");
  if (state.activeMenu === "readers") return run(refreshReaders, "读者列表已刷新");
  if (state.activeMenu === "logs") return run(refreshLogs, "日志已刷新");
  if (state.activeMenu === "reports") return run(refreshLogs, "报表数据已刷新");
}

async function createRoom() {
  await run(async () => {
    const normalizedName = normalizeRoomName(state.roomForm.name);
    if (!normalizedName) {
      throw new Error("房间名称不能为空。");
    }
    const duplicated = state.rooms.some((room) => normalizeRoomName(room.name) === normalizedName);
    if (duplicated) {
      throw new Error("房间名称已存在，请更换名称。");
    }
    await adminApi.createRoom({
      ...state.roomForm,
      name: normalizedRoomName(state.roomForm.name),
      equipment: normalizeEquipmentList(state.roomForm.equipment)
    });
    state.roomForm = { name: "", location: "图书馆1层", capacity: 4, equipment: [], status: "available" };
    closeModal("createRoom");
    await refreshRooms();
  }, "新增房间成功");
}
async function toggleRoomStatus(room) {
  await run(async () => {
    const nextStatus = room.status === "available" ? "maintenance" : "available";
    await adminApi.updateRoomStatus(room.id, { status: nextStatus });
    await refreshRooms();
  }, "研讨间状态更新成功");
}
async function deleteRoom(room) {
  const ok = window.confirm(`确认删除研讨间「${room.name}」吗？该操作不可撤销。`);
  if (!ok) return;
  await run(async () => {
    await adminApi.deleteRoom(room.id);
    state.selectedRoomIds = state.selectedRoomIds.filter((id) => id !== room.id);
    if (state.selectedRoomId === room.id) {
      state.selectedRoomId = "";
      closeModal("roomDetail");
    }
    await refreshRooms();
  }, "研讨间已删除");
}
async function bulkUpdateRoomsStatus(status) {
  const ids = [...state.selectedRoomIds];
  if (!ids.length) return;
  const statusText = status === "available" ? "可用" : "维护";
  const ok = window.confirm(`确认将已选 ${ids.length} 间研讨间批量设为${statusText}吗？`);
  if (!ok) return;
  await run(async () => {
    await Promise.all(ids.map((id) => adminApi.updateRoomStatus(id, { status })));
    clearRoomSelection();
    await refreshRooms();
  }, `已批量更新为${statusText}`);
}
async function bulkDeleteRooms() {
  const ids = [...state.selectedRoomIds];
  if (!ids.length) return;
  const ok = window.confirm(`确认批量删除已选 ${ids.length} 间研讨间吗？该操作不可撤销。`);
  if (!ok) return;
  await run(async () => {
    await Promise.all(ids.map((id) => adminApi.deleteRoom(id)));
    clearRoomSelection();
    if (state.selectedRoomId && ids.includes(state.selectedRoomId)) {
      state.selectedRoomId = "";
      closeModal("roomDetail");
    }
    await refreshRooms();
  }, "已批量删除研讨间");
}
async function saveRoomDetail() {
  if (!selectedRoom.value) return;
  await run(async () => {
    const targetStatus = state.roomDetailForm.status;
    const normalizedName = normalizeRoomName(state.roomDetailForm.name);
    if (!normalizedName) {
      throw new Error("房间名称不能为空。");
    }
    const duplicated = state.rooms.some(
      (room) => room.id !== selectedRoom.value.id && normalizeRoomName(room.name) === normalizedName
    );
    if (duplicated) {
      throw new Error("房间名称已存在，请更换名称。");
    }
    await adminApi.updateRoom(selectedRoom.value.id, {
      name: normalizedRoomName(state.roomDetailForm.name),
      location: state.roomDetailForm.location,
      capacity: Number(state.roomDetailForm.capacity),
      equipment: normalizeEquipmentList(state.roomDetailForm.equipment)
    });
    if (targetStatus !== selectedRoom.value.status) {
      await adminApi.updateRoomStatus(selectedRoom.value.id, { status: targetStatus });
    }
    state.roomDetailEditing = false;
    await refreshRooms();
  }, "研讨间信息更新成功");
}
async function quickReview(bookingId, decision) {
  await run(async () => {
    const rejectReason = decision === "reject" ? "Rejected by admin." : "";
    await adminApi.reviewBooking(bookingId, { decision, rejectReason });
    await refreshAdminBookings();
    if (state.selectedDetailBookingId === bookingId) closeModal("bookingDetail");
  }, decision === "approve" ? "预约已通过" : "预约已拒绝");
}
async function reviewFromDetail(decision) {
  if (!selectedDetailBooking.value) {
    state.error = "请先选择一条待审核预约。";
    return;
  }
  await run(async () => {
    await adminApi.reviewBooking(selectedDetailBooking.value.id, {
      decision,
      rejectReason: decision === "reject" ? state.reviewRejectReason : ""
    });
    state.reviewRejectReason = "";
    state.selectedDetailBookingId = "";
    closeModal("bookingDetail");
    await refreshAdminBookings();
  }, decision === "approve" ? "预约已通过" : "预约已拒绝");
}
function normalizedRoomName(value) {
  return String(value || "").trim().replace(/\s+/g, " ");
}
function normalizeRoomName(value) {
  return normalizedRoomName(value).toLowerCase();
}
function normalizeEquipmentList(value) {
  const list = Array.isArray(value) ? value : String(value || "").split(",");
  return [...new Set(list.map((item) => String(item || "").trim()).filter(Boolean))];
}
function equipmentStatusText(equipment) {
  if (!equipment?.availableCount) return "维护";
  if (equipment.maintenanceCount > 0) return "部分维护";
  return "可用";
}
function equipmentStatusClass(equipment) {
  if (!equipment?.availableCount) return "status-bad";
  if (equipment.maintenanceCount > 0) return "status-warn";
  return "status-ok";
}
function reportChartPointX(item) {
  const points = reportChartRowsAsc.value;
  const idx = points.findIndex((row) => row.dateKey === item.dateKey);
  if (idx < 0) return 30;
  if (points.length === 1) return 380;
  return 30 + (700 * idx) / (points.length - 1);
}
function reportChartPointY(item) {
  const value = Number(item[state.reportChartMetric]) || 0;
  const max = reportChartMaxValue.value;
  return 210 - (170 * value) / max;
}
function reportChartBarX(item) {
  return reportChartPointX(item) - reportChartBarWidth.value / 2;
}
function toLocalDateKey(value) {
  const date = new Date(value);
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}
function formatDateFromKey(dateKey) {
  const [year, month, day] = dateKey.split("-");
  return `${year}/${month}/${day}`;
}
</script>
