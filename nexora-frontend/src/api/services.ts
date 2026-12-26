import type { ProductInput, Contact, Stats, Params } from "../types";
import { api, unwrap } from "./client";
import type {
  ApiResponse,
  Product,
  Category,
  Inventory,
  StockMovement,
  Order,
  Customer,
  Page,
  ReportSummary,
  User,
} from "../types";
export const authApi = {
  login: async (body: { email: string; password: string }) =>
    unwrap<{ accessToken: string; role: string; email: string }>(
      await api.post("/auth/login", body),
    ),
  register: async (body: {
    fullName: string;
    email: string;
    password: string;
  }) => unwrap<{ accessToken: string }>(await api.post("/auth/register", body)),
  me: async () => unwrap<User>(await api.get("/users/me")),
};
export const productApi = {
  list: async (params: Params = {}) =>
    unwrap<Page<Product>>(await api.get("/products", { params })),
  get: async (id: number) => unwrap<Product>(await api.get(`/products/${id}`)),
  create: async (body: ProductInput) =>
    unwrap<Product>(await api.post("/products", body)),
  update: async (id: number, body: ProductInput) =>
    unwrap<Product>(await api.put(`/products/${id}`, body)),
  deactivate: async (id: number) => api.delete(`/products/${id}`),
};
export const categoryApi = {
  update: async (id: number, b: Omit<Category, "id">) =>
    unwrap<Category>(await api.put("/categories/" + id, b)),
  list: async () => unwrap<Category[]>(await api.get("/categories")),
  create: async (body: Omit<Category, "id">) =>
    unwrap<Category>(await api.post("/categories", body)),
};
export const inventoryApi = {
  list: async (params: Params) =>
    unwrap<Page<Inventory>>(await api.get("/inventory", { params })),
  get: async (id: number) =>
    unwrap<Inventory>(await api.get(`/inventory/${id}`)),
  adjust: async (body: {
    productId: number;
    quantityDelta: number;
    reason: string;
  }) => unwrap<Inventory>(await api.post("/inventory/adjustments", body)),
  movements: async (id: number) =>
    unwrap<StockMovement[]>(await api.get(`/inventory/${id}/movements`)),
};
export const customerApi = {
  list: async (params: Params) =>
    unwrap<Page<Customer>>(await api.get("/customers", { params })),
  create: async (b: Contact & { email: string }) =>
    unwrap<Customer>(await api.post("/customers", b)),
  mine: async () => unwrap<Customer>(await api.get("/customers/me")),
  edit: async (b: Contact) =>
    unwrap<Customer>(await api.put("/customers/me", b)),
  get: async (id: number) =>
    unwrap<Customer>(await api.get(`/customers/${id}`)),
  update: async (id: number, body: Contact) =>
    unwrap<Customer>(await api.put(`/customers/${id}`, body)),
  orders: async (id: number, params: Params = {}) =>
    unwrap<Page<Order>>(await api.get(`/customers/${id}/orders`, { params })),
};
export const orderApi = {
  list: async (params: Params) =>
    unwrap<Page<Order>>(await api.get("/orders", { params })),
  create: async (body: { items: { productId: number; quantity: number }[] }) =>
    unwrap<Order>(await api.post("/orders", body)),
  get: async (id: number) => unwrap<Order>(await api.get(`/orders/${id}`)),
  cancel: async (id: number) =>
    unwrap<Order>(await api.post(`/orders/${id}/cancellation`)),
  status: async (id: number, status: string) =>
    unwrap<Order>(await api.patch(`/orders/${id}/status`, { status })),
};
export const reportApi = {
  stats: async (
    type: "inventory" | "orders" | "summary",
    params: Params = {},
  ) => unwrap<Stats>(await api.get("/reports/" + type, { params })),
  summary: async () => unwrap<ReportSummary>(await api.get("/reports/summary")),
};
export const userApi = {
  list: async () => unwrap<User[]>(await api.get("/admin/users")),
  createStaff: async (body: {
    fullName: string;
    email: string;
    password: string;
    role: string;
  }) => unwrap<User>(await api.post("/admin/users", body)),
};
