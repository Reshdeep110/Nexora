export type Role = "ADMIN" | "INVENTORY_MANAGER" | "CUSTOMER";
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp?: string;
}
export interface User {
  id: number;
  fullName: string;
  email: string;
  role: Role;
}
export interface Product {
  categoryId: number;
  id: number;
  sku: string;
  name: string;
  description?: string;
  category: string;
  unitPrice: number;
  active: boolean;
  createdAt?: string;
  updatedAt?: string;
}
export interface Category {
  id: number;
  name: string;
  description?: string;
}
export interface Inventory {
  productId: number;
  sku: string;
  productName: string;
  availableQuantity: number;
}
export interface StockMovement {
  id: number;
  quantityDelta: number;
  reason: string;
  createdAt: string;
}
export interface OrderLine {
  productId: number;
  sku: string;
  productName: string;
  quantity: number;
  unitPrice: number;
  lineTotal: number;
}
export interface Order {
  customerId: number;
  customerName: string;
  id: number;
  status: string;
  totalAmount: number;
  items: OrderLine[];
  createdAt: string;
}
export interface Customer {
  id: number;
  fullName: string;
  email: string;
  phone?: string;
  createdAt?: string;
}
export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}
export interface ReportSummary {
  productCount: number;
  customerCount: number;
  orderCount: number;
  stockUnits: number;
  ordersByStatus: Record<string, number>;
}
export type ProductInput = Pick<
  Product,
  "sku" | "name" | "description" | "categoryId" | "unitPrice"
>;
export type Contact = Pick<Customer, "fullName" | "phone">;
export type Stats = Partial<ReportSummary> & {
  low?: number;
  empty?: number;
  recent?: { name: string; delta: number; reason: string; time: string }[];
  trend?: { day: string; orders: number }[];
  deliveredValue?: number;
};
export type Params = {
  page?: number;
  size?: number;
  search?: string;
  sort?: string;
  categoryId?: number;
  active?: boolean;
  status?: string;
  from?: string;
  to?: string;
};
