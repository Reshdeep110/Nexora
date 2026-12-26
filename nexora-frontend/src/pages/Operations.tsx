import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { inventoryApi, userApi } from "../api/services";
import { errorMessage } from "../api/client";
import {
  Button,
  Field,
  SelectField,
  Panel,
  PageTitle,
  Status,
  ErrorState,
  Empty,
  Loading,
  SearchBox,
} from "../components/ui";
import { RefreshCw } from "lucide-react";
import { Result, Pager, Table } from "../components/Data";
export function Inventory() {
  const [search, set] = useState(""),
    [page, go] = useState(0);
  const q = useQuery({
    queryKey: ["stock", search, page],
    queryFn: () => inventoryApi.list({ search, page, size: 8 }),
  });
  const [id, setId] = useState(""),
    [selected, setSelected] = useState<number | null>(null),
    [delta, setDelta] = useState(""),
    [reason, setReason] = useState(""),
    qc = useQueryClient();
  const stock = useQuery({
      queryKey: ["inventory", selected],
      queryFn: () => inventoryApi.get(selected!),
      enabled: !!selected,
    }),
    moves = useQuery({
      queryKey: ["movements", selected],
      queryFn: () => inventoryApi.movements(selected!),
      enabled: !!selected,
    });
  const adjust = useMutation({
    mutationFn: () =>
      inventoryApi.adjust({
        productId: selected!,
        quantityDelta: Number(delta),
        reason,
      }),
    onSuccess: () => {
      qc.invalidateQueries();
      qc.invalidateQueries({ queryKey: ["movements", selected] });
      setDelta("");
      setReason("");
    },
  });
  return (
    <>
      <PageTitle
        title="Inventory"
        description="Monitor stock availability and record controlled adjustments."
      />
      <Panel
        title="On hand"
        action={
          <SearchBox
            placeholder="Name or SKU"
            value={search}
            onChange={(s) => {
              set(s);
              go(0);
            }}
          />
        }
      >
        <Result q={q}>
          {(d) => (
            <>
              <Table headers={["Product", "SKU", "Units", "Stock", "Action"]}>
                {d.content.map((r) => (
                  <tr key={r.productId}>
                    <td>{r.productName}</td>
                    <td>{r.sku}</td>
                    <td>{r.availableQuantity}</td>
                    <td>
                      <Status
                        value={
                          !r.availableQuantity
                            ? "OUT_OF_STOCK"
                            : r.availableQuantity < 10
                              ? "LOW_STOCK"
                              : "IN_STOCK"
                        }
                      />
                    </td>
                    <td>
                      <button
                        className="table-action"
                        disabled={adjust.isPending}
                        onClick={() => {
                          setSelected(r.productId);
                          setDelta("");
                          setReason("");
                          adjust.reset();
                          document.getElementById("adjust")?.scrollIntoView();
                        }}
                      >
                        Adjust / history
                      </button>
                    </td>
                  </tr>
                ))}
              </Table>
              <Pager page={page} total={d.totalPages} set={go} />
            </>
          )}
        </Result>
      </Panel>
      <div id="adjust" className="two-col">
        <Panel title="Selected product">
          {!selected && <Empty message="Select a product above" />}
          {stock.isLoading && <Loading />}
          {stock.isError && <ErrorState message={errorMessage(stock.error)} />}
          {stock.data && (
            <div className="stock-result">
              <span className="eyebrow">AVAILABLE QUANTITY</span>
              <strong>{stock.data.availableQuantity}</strong>
              <b>{stock.data.productName}</b>
              <small>
                {stock.data.sku} · Product #{stock.data.productId}
              </small>
              <Status
                value={
                  stock.data.availableQuantity === 0
                    ? "OUT_OF_STOCK"
                    : stock.data.availableQuantity < 10
                      ? "LOW_STOCK"
                      : "IN_STOCK"
                }
              />
            </div>
          )}
        </Panel>
        <Panel title="Adjust stock">
          <p className="muted">
            Select a product first. Positive values add stock; negative values
            reduce it.
          </p>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              adjust.mutate();
            }}
          >
            <Field
              label="Quantity change"
              name="quantityDelta"
              type="number"
              value={delta}
              onChange={(e) => setDelta(e.target.value)}
              required
            />
            <Field
              label="Reason"
              name="reason"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
              required
            />
            <Button
              type="submit"
              disabled={
                !stock.data ||
                !Number(delta) ||
                !reason.trim() ||
                adjust.isPending
              }
            >
              <RefreshCw size={16} /> Apply adjustment
            </Button>
            {adjust.isError && (
              <p className="form-error">{errorMessage(adjust.error)}</p>
            )}
            {adjust.isSuccess && (
              <p className="success-text">Stock adjustment recorded.</p>
            )}
          </form>
        </Panel>
      </div>
      <Panel title="Recent stock movements">
        {!selected ? (
          <Empty message="Select a product to view movement history." />
        ) : moves.isLoading ? (
          <Loading />
        ) : moves.isError ? (
          <ErrorState message={errorMessage(moves.error)} />
        ) : !moves.data?.length ? (
          <Empty />
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Movement</th>
                  <th>Quantity change</th>
                  <th>Reason</th>
                  <th>Date</th>
                </tr>
              </thead>
              <tbody>
                {moves.data.map((m) => (
                  <tr key={m.id}>
                    <td className="mono">#{m.id}</td>
                    <td
                      className={
                        m.quantityDelta > 0 ? "success-text" : "danger-text"
                      }
                    >
                      {m.quantityDelta > 0 ? "+" : ""}
                      {m.quantityDelta}
                    </td>
                    <td>{m.reason}</td>
                    <td>{new Date(m.createdAt).toLocaleString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Panel>
    </>
  );
}
export function Staff() {
  const qc = useQueryClient(),
    staff = useQuery({ queryKey: ["staff"], queryFn: userApi.list });
  const [v, setV] = useState({
      fullName: "",
      email: "",
      password: "",
      role: "INVENTORY_MANAGER",
    }),
    [message, setMessage] = useState("");
  const m = useMutation({
    mutationFn: () => userApi.createStaff(v),
    onSuccess: () => {
      qc.invalidateQueries();
      setMessage("Staff account created.");
      setV({
        fullName: "",
        email: "",
        password: "",
        role: "INVENTORY_MANAGER",
      });
    },
  });
  return (
    <>
      <PageTitle
        title="Staff access"
        description="Create privileged staff accounts for your workspace."
      />
      <div className="two-col">
        <Panel title="Create staff account">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              setMessage("");
              m.mutate();
            }}
          >
            <Field
              label="Full name"
              name="fullName"
              value={v.fullName}
              onChange={(e) => setV({ ...v, fullName: e.target.value })}
              required
            />
            <Field
              label="Email address"
              name="email"
              type="email"
              value={v.email}
              onChange={(e) => setV({ ...v, email: e.target.value })}
              required
            />
            <Field
              label="Password (12–72 characters)"
              name="password"
              type="password"
              value={v.password}
              onChange={(e) => setV({ ...v, password: e.target.value })}
              required
            />
            <SelectField
              label="Role"
              name="role"
              value={v.role}
              onChange={(e) => setV({ ...v, role: e.target.value })}
            >
              <option value="INVENTORY_MANAGER">Inventory manager</option>
              <option value="ADMIN">Administrator</option>
            </SelectField>
            <Button type="submit" disabled={m.isPending}>
              Create staff user
            </Button>
            {m.isError && <p className="form-error">{errorMessage(m.error)}</p>}
            {message && <p className="success-text">{message}</p>}
          </form>
        </Panel>
        <Panel title="Access policy">
          <div className="policy-row">
            <b>ADMIN</b>
            <p>
              Full administrative access, reporting and staff account creation.
            </p>
          </div>
          <div className="policy-row">
            <b>INVENTORY_MANAGER</b>
            <p>Product, category, inventory and order operations.</p>
          </div>
          <div className="policy-row">
            <b>CUSTOMER</b>
            <p>Product browsing, order placement and own order access.</p>
          </div>
        </Panel>
      </div>
      <Panel title="Staff directory">
        <Result q={staff}>
          {(d) => (
            <Table headers={["Name", "Email", "Role"]}>
              {d.map((u) => (
                <tr key={u.id}>
                  <td>{u.fullName}</td>
                  <td>{u.email}</td>
                  <td>{u.role}</td>
                </tr>
              ))}
            </Table>
          )}
        </Result>
      </Panel>
    </>
  );
}
