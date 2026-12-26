import { NavLink, useNavigate, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import {
  LayoutDashboard,
  Boxes,
  Tags,
  Warehouse,
  Users,
  ShoppingCart,
  ChartNoAxesCombined,
  UserPlus,
  LogOut,
  Settings,
  ChevronRight,
} from "lucide-react";
const nav = [
  {
    to: "/",
    label: "Overview",
    icon: LayoutDashboard,
    roles: ["ADMIN", "INVENTORY_MANAGER", "CUSTOMER"],
  },
  {
    to: "/products",
    label: "Products",
    icon: Boxes,
    roles: ["ADMIN", "INVENTORY_MANAGER", "CUSTOMER"],
  },
  {
    to: "/categories",
    label: "Categories",
    icon: Tags,
    roles: ["ADMIN", "INVENTORY_MANAGER"],
  },
  {
    to: "/inventory",
    label: "Inventory",
    icon: Warehouse,
    roles: ["ADMIN", "INVENTORY_MANAGER"],
  },
  {
    to: "/customers",
    label: "Customers",
    icon: Users,
    roles: ["ADMIN", "INVENTORY_MANAGER"],
  },
  {
    to: "/orders",
    label: "Orders",
    icon: ShoppingCart,
    roles: ["ADMIN", "INVENTORY_MANAGER", "CUSTOMER"],
  },
  {
    to: "/reports",
    label: "Reports",
    icon: ChartNoAxesCombined,
    roles: ["ADMIN", "INVENTORY_MANAGER"],
  },
  { to: "/staff", label: "Staff access", icon: UserPlus, roles: ["ADMIN"] },
  {
    to: "/settings",
    label: "Settings",
    icon: Settings,
    roles: ["ADMIN", "CUSTOMER", "INVENTORY_MANAGER"],
  },
];
export default function Shell() {
  const navigate = useNavigate();
  const { user, logout } = useAuth();
  const loc = useLocation();
  const current = nav.find((n) => n.to === loc.pathname);
  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">N</div>
          <div>
            <b>NEXORA</b>
            <small>BUSINESS OPERATIONS</small>
          </div>
        </div>
        <div className="workspace">
          <span className="workspace-dot" /> Workspace{" "}
          <span className="workspace-tag">LIVE</span>
        </div>
        <nav>
          {nav
            .filter((n) => n.roles.includes(user?.role || "CUSTOMER"))
            .map((n) => (
              <NavLink
                key={n.to}
                to={n.to}
                end={n.to === "/"}
                className={({ isActive }) =>
                  isActive ? "nav-link active" : "nav-link"
                }
              >
                <n.icon size={18} />
                {n.label}
              </NavLink>
            ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="user-mini">
            <div className="avatar">
              {user?.fullName?.slice(0, 1).toUpperCase()}
            </div>
            <div className="user-info">
              <b>{user?.fullName}</b>
              <small>{user?.role?.replace("_", " ")}</small>
            </div>
            <button className="logout" onClick={logout} title="Sign out">
              <LogOut size={17} />
            </button>
          </div>
        </div>
      </aside>
      <main className="main-area">
        <header className="topbar">
          <div className="crumb">
            Workspace <ChevronRight size={14} />
            <b>{current?.label || "Overview"}</b>
          </div>
          <form
            className="quick"
            onSubmit={(e) => {
              e.preventDefault();
              navigate(
                "/products?q=" +
                  encodeURIComponent(
                    String(new FormData(e.currentTarget).get("q")),
                  ),
              );
              e.currentTarget.reset();
            }}
          >
            <input
              name="q"
              placeholder="Search catalogue"
              aria-label="Search catalogue"
            />
          </form>
          <NavLink to="/settings" className="top-user">
            <span className="online-dot" /> {user?.role?.replace("_", " ")}{" "}
            <div className="avatar small">
              {user?.fullName?.slice(0, 1).toUpperCase()}
            </div>
          </NavLink>
        </header>
        <div className="content">
          <Outlet
            key={
              loc.pathname + (loc.pathname === "/products" ? loc.search : "")
            }
          />
        </div>
        <footer>
          © {new Date().getFullYear()} NEXORA · Enterprise operations platform
        </footer>
      </main>
    </div>
  );
}
