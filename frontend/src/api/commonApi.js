export function createCommonApi(request) {
  return {
    async login(payload) {
      return request("/auth/login", {
        method: "POST",
        body: JSON.stringify(payload)
      });
    },
    async getMe() {
      return request("/me");
    },
    async getRooms() {
      return request("/rooms");
    }
  };
}
