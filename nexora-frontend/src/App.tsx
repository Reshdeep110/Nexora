import { Suspense } from "react";
import { Navigate, Route, Routes } from "react-router-dom";
import { AuthProvider, useAuth } from "./auth/AuthContext";
import Shell from "./layout/Shell";
import { Login, Register } from "./pages/AuthPages";
import {
  Dashboard,
  Settings,
  Products,
  Categories,
  Inventory,
  Customers,
  Orders,
  Reports,
  Staff,
} from "./pages/Pages";
import { Loading } from "./components/ui";
function Guard({
  children,
  roles,
}: {
  children: React.ReactNode;
  roles?: string[];
}) {
  const { user, loading } = useAuth();
  if (loading) return <Loading />;
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Navigate to="/" replace />;
  return <>{children}</>;
}
function AppRoutes() {
  const { user } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={user ? <Navigate to="/" /> : <Login />} />
      <Route
        path="/register"
        element={user ? <Navigate to="/" /> : <Register />}
      />
      <Route
        element={
          <Guard>
            <Shell />
          </Guard>
        }
      >
        <Route index element={<Dashboard />} />
        <Route path="settings" element={<Settings />} />
        <Route path="products" element={<Products />} />
        <Route
          path="categories"
          element={
            <Guard roles={["ADMIN", "INVENTORY_MANAGER"]}>
              <Categories />
            </Guard>
          }
        />
        <Route
          path="inventory"
          element={
            <Guard roles={["ADMIN", "INVENTORY_MANAGER"]}>
              <Inventory />
            </Guard>
          }
        />
        <Route
          path="customers"
          element={
            <Guard roles={["ADMIN", "INVENTORY_MANAGER"]}>
              <Customers />
            </Guard>
          }
        />
        <Route path="orders" element={<Orders />} />
        <Route
          path="reports"
          element={
            <Guard roles={["ADMIN", "INVENTORY_MANAGER"]}>
              <Reports />
            </Guard>
          }
        />
        <Route
          path="staff"
          element={
            <Guard roles={["ADMIN"]}>
              <Staff />
            </Guard>
          }
        />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
export default function App() {
  return (
    <AuthProvider>
      <Suspense fallback={<Loading />}>
        <AppRoutes />
      </Suspense>
    </AuthProvider>
  );
}
