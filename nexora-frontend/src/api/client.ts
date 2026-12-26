import axios from "axios";
export const TOKEN_KEY = "nexora_access_token";
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api/v1",
  timeout: 20000,
  headers: { "Content-Type": "application/json" },
});
api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
api.interceptors.response.use(
  (r) => r,
  (e) => {
    if (e.response?.status === 401) {
      sessionStorage.removeItem(TOKEN_KEY);
      if (
        !location.pathname.startsWith("/login") &&
        !location.pathname.startsWith("/register")
      )
        location.assign("/login");
    }
    return Promise.reject(e);
  },
);
export function unwrap<T>(value: {
  data: import("../types").ApiResponse<T>;
}): T {
  return value.data.data;
}
export function errorMessage(e: unknown) {
  if (axios.isAxiosError(e)) {
    const data = e.response?.data;
    return data?.message || data?.errors?.[0]?.defaultMessage || e.message;
  }
  return e instanceof Error ? e.message : "Something went wrong";
}
