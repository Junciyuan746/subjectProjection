export function createReaderApi(request) {
  return {
    async createBooking(payload) {
      return request("/bookings", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    },
    async getMyBookings() {
      return request("/bookings/my");
    },
    async cancelBooking(bookingId) {
      return request(`/bookings/${bookingId}`, {
        method: "DELETE"
      });
    },
    async getAttendanceSessions() {
      return request("/attendance/sessions");
    },
    async checkInAttendance(payload) {
      return request("/attendance/check-in", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    },
    async checkOutAttendance(payload) {
      return request("/attendance/check-out", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    },
    async simulateMissedCheckIn(payload) {
      return request("/attendance/simulate-missed", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    }
  };
}
