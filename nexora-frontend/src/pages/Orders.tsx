import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { useSearchParams } from "react-router-dom";
import { orderApi, productApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import {
  Button,
  Panel,
  PageTitle,
  Modal,
  SearchBox,
  Status,
} from "../components/ui";
import { Result, Table, Pager, money, useSave, date } from "../components/Data";
import type { Product, Order } from "../types";
export const next: Record<string, string> = {
  PENDING: "CONFIRMED",
  CONFIRMED: "PROCESSING",
  PROCESSING: "SHIPPED",
  SHIPPED: "DELIVERED",
};
export function OrderTable({
  rows,
  select,
}: {
  rows: Order[];
  select: (id: number) => void;
}) {
  return (
    <Table headers={["Order", "Customer", "Placed", "Status", "Total"]}>
      {rows.map((o) => (
        <tr key={o.id}>
          <td>
            <button className="text-link" onClick={() => select(o.id)}>
              #{o.id}
            </button>
          </td>
          <td>{o.customerName}</td>
          <td>{date(o.createdAt)}</td>
          <td>
            <Status value={o.status} />
          </td>
          <td>{money(o.totalAmount)}</td>
        </tr>
      ))}
    </Table>
  );
}
export function Detail({ id, close }: { id: number; close: () => void }) {
  const role = useAuth().user!.role;
  const q = useQuery({
    queryKey: ["order", id],
    queryFn: () => orderApi.get(id),
  });
  const m = useSave(
    () => orderApi.status(id, next[q.data!.status]),
    () => {},
    "Status updated",
  );
  const cancel = useSave(
    () => orderApi.cancel(id),
    () => {},
    "Order cancelled and stock released",
  );
  return (
    <Modal title={"Order #" + id} onClose={close}>
      <Result q={q}>
        {(o) => (
          <>
            <Status value={o.status} />
            <p>
              {o.customerName} · {date(o.createdAt)}
            </p>
            {o.items.map((i) => (
              <div className="pair" key={i.productId}>
                <span>
                  {i.productName} × {i.quantity} · {money(i.unitPrice)}
                </span>
                <b>{money(i.lineTotal)}</b>
              </div>
            ))}
            <div className="pair">
              <b>Order total</b>
              <b>{money(o.totalAmount)}</b>
            </div>
            <div className="actions wrap">
              {role !== "CUSTOMER" && next[o.status] && (
                <Button disabled={m.busy || cancel.busy} onClick={m.save}>
                  Move to {next[o.status]}
                </Button>
              )}
              {role !== "INVENTORY_MANAGER" &&
                ["CONFIRMED", "PENDING"].includes(o.status) && (
                  <Button
                    variant="danger"
                    disabled={m.busy || cancel.busy}
                    onClick={() => {
                      if (confirm("Cancel this order and return its stock?"))
                        cancel.save();
                    }}
                  >
                    Cancel order
                  </Button>
                )}
            </div>
            {m.error}
            {cancel.error}
            {cancel.notice || m.notice}
          </>
        )}
      </Result>
    </Modal>
  );
}
function Checkout({
  product,
  done,
  close,
}: {
  product: number;
  done: (id: number) => void;
  close: () => void;
}) {
  const [search, set] = useState(""),
    [page, go] = useState(0);
  const q = useQuery({
    queryKey: ["picker", search, page],
    queryFn: () => productApi.list({ search, page, size: 5 }),
  });
  const [cart, change] = useState<Record<number, number>>(
    product ? { [product]: 1 } : {},
  );
  const lead = useQuery({
    queryKey: ["product", product],
    queryFn: () => productApi.get(product),
    enabled: !!product,
  });
  const [names, label] = useState<Record<number, string>>({});
  function add(p: Product) {
    label({ ...names, [p.id]: p.name });
    change({ ...cart, [p.id]: (cart[p.id] || 0) + 1 });
  }
  const items = Object.entries(cart).map(([id, quantity]) => ({
    productId: +id,
    quantity,
  }));
  const m = useSave(
    () => orderApi.create({ items }),
    (v) => done(v.id),
  );
  return (
    <Modal title="New order" onClose={close}>
      <SearchBox
        value={search}
        onChange={(v) => {
          set(v);
          go(0);
        }}
        placeholder="Find product or SKU"
      />
      <Result q={q}>
        {(d) => (
          <>
            {!d.content.length && <p>No products found</p>}
            {d.content.map((p) => (
              <div className="pair" key={p.id}>
                <span>
                  {p.name} · {p.sku} · {money(p.unitPrice)}
                </span>
                <button className="table-action" onClick={() => add(p)}>
                  + Add
                </button>
              </div>
            ))}
            <Pager page={page} set={go} total={d.totalPages} />
          </>
        )}
      </Result>
      <form
        onSubmit={(e) => {
          e.preventDefault();
          m.save();
        }}
      >
        <h3>Order items</h3>
        {items.map(({ productId: id, quantity }) => (
          <div key={id} className="pair">
            <b>{names[id] || lead.data?.name || "#" + id}</b>
            <input
              aria-label={"Quantity " + id}
              type="number"
              min={1}
              max={1000000}
              required
              value={quantity || ""}
              onChange={(e) => change({ ...cart, [id]: +e.target.value })}
            />
            <button
              type="button"
              className="danger-text"
              onClick={() => {
                const c = { ...cart };
                delete c[id];
                change(c);
              }}
            >
              Remove
            </button>
          </div>
        ))}
        <p className="hint">
          Prices and availability are checked when you place the order.
        </p>
        {m.error}
        <Button type="submit" disabled={!items.length || m.busy}>
          Place order
        </Button>
      </form>
    </Modal>
  );
}
export function Orders() {
  const [params, set] = useSearchParams(),
    [status, filter] = useState(""),
    [page, go] = useState(0);
  const customer = useAuth().user?.role === "CUSTOMER";
  const q = useQuery({
    queryKey: ["orders", page, status],
    queryFn: () =>
      orderApi.list({ page, status: status || undefined, size: 12 }),
  });
  const select = (id: number) => set({ id: String(id) });
  return (
    <>
      <PageTitle
        title={customer ? "My orders" : "Orders"}
        description="Select an order number to review its items and progress."
        action={
          customer && (
            <Button onClick={() => set({ new: "1" })}>+ New order</Button>
          )
        }
      />
      <Panel
        title="Order history"
        action={
          <select
            aria-label="Status"
            value={status}
            onChange={(e) => {
              filter(e.target.value);
              go(0);
            }}
          >
            <option value="">All statuses</option>
            {[...Object.keys(next), "DELIVERED", "CANCELLED"].map((s) => (
              <option key={s}>{s}</option>
            ))}
          </select>
        }
      >
        <Result q={q}>
          {(d) => (
            <>
              <OrderTable rows={d.content} select={select} />
              <Pager page={page} set={go} total={d.totalPages} />
            </>
          )}
        </Result>
      </Panel>
      {customer && (params.has("new") || params.has("product")) && (
        <Checkout
          product={Number(params.get("product"))}
          done={(id) => {
            filter("");
            go(0);
            select(id);
          }}
          close={() => set({})}
        />
      )}
      {!!Number(params.get("id")) && (
        <Detail id={Number(params.get("id"))} close={() => set({})} />
      )}
    </>
  );
}
