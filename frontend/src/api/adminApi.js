export function createAdminApi(request) {
  return {
    async getBookings() {
      return request("/admin/bookings");
    },
    async createBooking(payload) {
      return request("/admin/bookings", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    },
    async reviewBooking(bookingId, payload) {
      return request(`/admin/bookings/${bookingId}/review`, {
        method: "PATCH",
        body: JSON.stringify(payload)
      });
    },
    async getReaders() {
      return request("/admin/users/readers");
    },
    async getLogs() {
      return request("/admin/logs");
    },
    async createRoom(payload) {
      return request("/admin/rooms", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    },
    async updateRoom(roomId, payload) {
      return request(`/admin/rooms/${roomId}`, {
        method: "PUT",
        body: JSON.stringify(payload)
      });
    },
    async updateRoomStatus(roomId, payload) {
      return request(`/admin/rooms/${roomId}/status`, {
        method: "PATCH",
        body: JSON.stringify(payload)
      });
    },
    async deleteRoom(roomId) {
      return request(`/admin/rooms/${roomId}`, {
        method: "DELETE"
      });
    }
  };
}
