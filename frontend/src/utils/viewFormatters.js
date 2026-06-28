export const PAGE_SIZE = 8;

export function paginate(list, currentPage) {
  const total = list.length;
  const totalPages = Math.max(1, Math.ceil(total / PAGE_SIZE));
  const page = Math.min(Math.max(currentPage, 1), totalPages);
  const start = (page - 1) * PAGE_SIZE;
  return { items: list.slice(start, start + PAGE_SIZE), total, totalPages, page };
}

export function norm(v) {
  return String(v || "").toLowerCase();
}

export function extractFloor(location) {
  const text = String(location || "");
  const floorMatch = text.match(/(\d+)\s*层/);
  if (floorMatch) return Number(floorMatch[1]);
  const firstNumber = text.match(/\d+/);
  if (firstNumber) return Number(firstNumber[0]);
  return Number.MAX_SAFE_INTEGER;
}

export function statusWeight(status) {
  if (status === "available") return 0;
  if (status === "maintenance") return 1;
  return 99;
}

export function compareByOrder(a, b, order) {
  if (order === "none" || a === b) return 0;
  const result = a > b ? 1 : -1;
  return order === "desc" ? -result : result;
}

export function roomStatusText(status) {
  return status === "maintenance" ? "维修中" : "可用";
}

export function bookingStatusText(status) {
  const map = { pending: "待审核", approved: "已通过", rejected: "已拒绝", cancelled: "已取消" };
  return map[status] || status;
}

export function statusClass(status) {
  if (status === "available" || status === "approved") return "status-ok";
  if (status === "maintenance" || status === "rejected" || status === "cancelled") return "status-bad";
  return "status-warn";
}

export function roleText(role) {
  return role === "admin" ? "管理员" : "读者";
}

export function formatTime(value) {
  if (!value) return "-";
  return new Date(value).toLocaleString("zh-CN", { hour12: false });
}

export function attendanceStatusText(status) {
  const map = {
    checked_in: "已签到",
    checked_out: "已签退",
    no_show: "未到场"
  };
  return status ? map[status] || status : "待处理";
}

export function attendanceStatusClass(status) {
  if (status === "checked_out") return "status-ok";
  if (status === "checked_in") return "status-warn";
  if (status === "no_show") return "status-bad";
  return "status-warn";
}

export function formatCreditDelta(value) {
  const delta = Number(value) || 0;
  if (delta > 0) return `+${delta}`;
  if (delta < 0) return String(delta);
  return "0";
}

export function toIso(localDatetime) {
  return new Date(localDatetime).toISOString();
}
