import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useQuery } from "@tanstack/react-query";
import {
  BarChart,
  Bar,
  CartesianGrid,
  XAxis,
  YAxis,
  ResponsiveContainer,
  Tooltip,
} from "recharts";
import { Boxes, Layers, TriangleAlert, ClipboardList } from "lucide-react";
import { reportApi, orderApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import { Result, money, date } from "../components/Data";
import { PageTitle, Panel, Empty } from "../components/ui";
import { OrderTable } from "./Orders";
import type { Stats } from "../types";
function Stock({ data: d }: { data: Stats }) {
  return (
    <Panel
      title="Latest stock changes"
      action={
        <Link className="text-link" to="/inventory">
          Inventory →
        </Link>
      }
    >
      {!d.recent?.length ? (
        <Empty message="No stock changes yet" />
      ) : (
        d.recent.map((r, i) => (
          <div className="pair" key={i}>
            <span>
              <b>{r.name}</b>
              <small>
                {r.reason} · {date(r.time)}
              </small>
            </span>
            <b className={r.delta > 0 ? "success-text" : "danger-text"}>
              {r.delta > 0 ? "+" : ""}
              {r.delta}
            </b>
          </div>
        ))
      )}
    </Panel>
  );
}
function Activity({ data: d }: { data: Stats }) {
  return (
    <div className="two-col">
      <Panel title="Orders by day">
        <p className="hint">Last 30 days with orders · UTC</p>
        {d.trend?.length ? (
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={d.trend}>
              <CartesianGrid vertical={false} stroke="#edf1f7" />
              <XAxis
                dataKey="day"
                tickFormatter={(v) => v.slice(5)}
                fontSize={11}
              />
              <YAxis allowDecimals={false} width={30} />
              <Tooltip />
              <Bar
                dataKey="orders"
                fill="#3563E9"
                maxBarSize={38}
                radius={[5, 5, 0, 0]}
              />
            </BarChart>
          </ResponsiveContainer>
        ) : (
          <Empty message="No orders in this period" />
        )}
      </Panel>
      <Panel title="Order status">
        {Object.entries(d.ordersByStatus || {}).map(([s, n]) => (
          <div className="dist" key={s}>
            <span>{s.toLowerCase()}</span>
            <progress max={d.orderCount || 1} value={n} />
            <b>{n}</b>
          </div>
        ))}
      </Panel>
    </div>
  );
}
function Cards({
  values,
}: {
  values: Record<string, number | string | undefined>;
}) {
  return (
    <div className="stats-grid">
      {Object.entries(values).map(([label, value], i) => {
        const Icon = [Boxes, Layers, TriangleAlert, ClipboardList][i % 4];
        return (
          <div className="stat-card" key={label}>
            <div className="stat-icon">
              <Icon size={17} />
            </div>
            <span>{label}</span>
            <strong>{value ?? "—"}</strong>
          </div>
        );
      })}
    </div>
  );
}
function StockCards({ data: d }: { data: Stats }) {
  return (
    <Cards
      values={{
        Products: d.productCount,
        "Units on hand": d.stockUnits,
        "Low stock (1–9)": d.low,
        "Out of stock": d.empty,
      }}
    />
  );
}
export function Dashboard() {
  const role = useAuth().user!.role,
    admin = role === "ADMIN",
    manager = role === "INVENTORY_MANAGER",
    go = useNavigate();
  const q = useQuery({
    queryKey: ["summary", role],
    queryFn: () =>
      reportApi.stats(admin ? "summary" : manager ? "inventory" : "orders"),
  });
  const recent = useQuery({
    queryKey: ["recent"],
    queryFn: () => orderApi.list({ size: 5 }),
    enabled: !manager,
  });
  return (
    <>
      <PageTitle
        title={
          manager
            ? "Stock overview"
            : admin
              ? "Business overview"
              : "My overview"
        }
        description={
          manager
            ? "Stock levels across the catalogue"
            : admin
              ? "Order activity and inventory across your workspace"
              : "Track purchases and browse the catalogue"
        }
        action={
          <Link
            className="btn primary"
            to={manager ? "/inventory" : admin ? "/products" : "/orders?new=1"}
          >
            {manager
              ? "Adjust stock"
              : admin
                ? "Manage products"
                : "+ New order"}
          </Link>
        }
      />
      <Result q={q}>
        {(d) => (
          <>
            {role !== "CUSTOMER" && <StockCards data={d} />}
            {!manager && (
              <>
                <Cards
                  values={{
                    ...(admin ? { Customers: d.customerCount } : {}),
                    Orders: d.orderCount,
                    Pending: d.ordersByStatus?.PENDING,
                    Delivered: d.ordersByStatus?.DELIVERED,
                    ...(!admin
                      ? { "Delivered value": money(d.deliveredValue!) }
                      : {}),
                  }}
                />
                <Activity data={d} />
              </>
            )}
            {admin && (
              <p className="hint">
                Delivered order value · {money(d.deliveredValue!)}
              </p>
            )}
            {!manager && (
              <Panel
                title="Recent orders"
                action={
                  <Link className="text-link" to="/orders">
                    All orders →
                  </Link>
                }
              >
                <Result q={recent}>
                  {(r) => (
                    <OrderTable
                      rows={r.content}
                      select={(id) => go("/orders?id=" + id)}
                    />
                  )}
                </Result>
              </Panel>
            )}
            {role !== "CUSTOMER" ? (
              <Stock data={d} />
            ) : (
              <Link className="btn secondary" to="/products">
                Browse products
              </Link>
            )}
          </>
        )}
      </Result>
    </>
  );
}
export function Reports() {
  const admin = useAuth().user!.role === "ADMIN",
    [from, start] = useState(""),
    [to, end] = useState("");
  const stock = useQuery({
    queryKey: ["inventory-report"],
    queryFn: () => reportApi.stats("inventory"),
  });
  const q = useQuery({
    queryKey: ["period", from, to],
    queryFn: () =>
      reportApi.stats("orders", {
        from: from || undefined,
        to: to || undefined,
      }),
    enabled: admin,
  });
  return (
    <>
      <PageTitle
        title="Reports"
        description="Current inventory and recent movements"
      />
      <Result q={stock}>
        {(d) => (
          <>
            <StockCards data={d} />
            <Stock data={d} />
          </>
        )}
      </Result>
      {admin && (
        <>
          <Panel title="Orders by placement date · UTC">
            <div className="actions wrap">
              <label>
                From{" "}
                <input
                  type="date"
                  value={from}
                  onChange={(e) => start(e.target.value)}
                />
              </label>
              <label>
                Through{" "}
                <input
                  type="date"
                  value={to}
                  onChange={(e) => end(e.target.value)}
                />
              </label>
            </div>
          </Panel>
          <Result q={q}>
            {(d) => (
              <>
                <p className="pair">
                  {d.orderCount} orders · Delivered value{" "}
                  {money(d.deliveredValue!)}
                </p>
                <Activity data={d} />
              </>
            )}
          </Result>
        </>
      )}
    </>
  );
}
