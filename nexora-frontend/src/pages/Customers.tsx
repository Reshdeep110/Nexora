import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { customerApi } from "../api/services";
import { useAuth } from "../auth/AuthContext";
import { Button, Panel, PageTitle, Modal, SearchBox } from "../components/ui";
import { Result, Table, Pager, useSave } from "../components/Data";
import { OrderTable, Detail } from "./Orders";
import type { Customer } from "../types";
function Contact({
  data,
  mine = false,
  close,
}: {
  data: Customer;
  mine?: boolean;
  close?: () => void;
}) {
  const [fullName, name] = useState(data.fullName),
    [email, mail] = useState(data.email),
    [phone, tel] = useState(data.phone || "");
  const m = useSave(
    () =>
      mine
        ? customerApi.edit({ fullName, phone })
        : data.id
          ? customerApi.update(data.id, { fullName, phone })
          : customerApi.create({ fullName, phone, email }),
    () => close?.(),
  );
  return (
    <form
      onSubmit={(e) => {
        e.preventDefault();
        m.save();
      }}
    >
      <label className="field">
        Full name
        <input
          required
          maxLength={120}
          value={fullName}
          onChange={(e) => name(e.target.value)}
        />
      </label>
      <label className="field">
        Email
        <input
          required
          type="email"
          disabled={!!data.id}
          value={email}
          onChange={(e) => mail(e.target.value)}
        />
      </label>
      <label className="field">
        Phone
        <input
          maxLength={40}
          value={phone}
          onChange={(e) => tel(e.target.value)}
        />
      </label>
      {!data.id && (
        <p className="hint">
          This creates a contact only. Customers who need online access should
          register themselves with an unused email.
        </p>
      )}
      {m.error}
      {m.notice}
      <Button type="submit" disabled={m.busy}>
        Save profile
      </Button>
    </form>
  );
}
export function Settings() {
  const { user, logout } = useAuth(),
    mine = user?.role === "CUSTOMER";
  const q = useQuery({
    queryKey: ["profile"],
    queryFn: customerApi.mine,
    enabled: mine,
  });
  return (
    <>
      <PageTitle
        title="Settings"
        description="Account and contact information"
        action={
          <Button variant="secondary" onClick={logout}>
            Sign out
          </Button>
        }
      />
      <Panel title={user?.role.replace("_", " ")}>
        {mine ? (
          <Result q={q}>{(c) => <Contact data={c} mine />}</Result>
        ) : (
          <p>
            {user?.fullName} · {user?.email}
          </p>
        )}
      </Panel>
    </>
  );
}
function Profile({ id, close }: { id: number; close: () => void }) {
  const [page, go] = useState(0),
    [order, set] = useState<number>();
  const q = useQuery({
    queryKey: ["customer", id],
    queryFn: () => customerApi.get(id),
  });
  const orders = useQuery({
    queryKey: ["history", id, page],
    queryFn: () => customerApi.orders(id, { page, size: 5 }),
  });
  return (
    <Modal title={"Customer #" + id} onClose={close}>
      <Result q={q}>{(d) => <Contact data={d} />}</Result>
      <h3>Order history</h3>
      <Result q={orders}>
        {(d) => (
          <>
            <OrderTable rows={d.content} select={set} />
            <Pager page={page} total={d.totalPages} set={go} />
          </>
        )}
      </Result>
      {order && <Detail id={order} close={() => set(undefined)} />}
    </Modal>
  );
}
export function Customers() {
  const [search, set] = useState(""),
    [page, go] = useState(0),
    [id, view] = useState<number>();
  const q = useQuery({
    queryKey: ["customers", search, page],
    queryFn: () => customerApi.list({ search, page, size: 12 }),
  });
  return (
    <>
      <PageTitle
        title="Customers"
        description="Manage contact details and review order history."
        action={<Button onClick={() => view(0)}>+ Add contact</Button>}
      />
      <Panel
        title="Directory"
        action={
          <SearchBox
            placeholder="Name or email"
            value={search}
            onChange={(v) => {
              set(v);
              go(0);
            }}
          />
        }
      >
        <Result q={q}>
          {(d) => (
            <>
              <Table headers={["Name", "Email", "Phone", "Action"]}>
                {d.content.map((c) => (
                  <tr key={c.id}>
                    <td>{c.fullName}</td>
                    <td>{c.email}</td>
                    <td>{c.phone || "—"}</td>
                    <td>
                      <button
                        className="table-action"
                        onClick={() => view(c.id)}
                      >
                        View profile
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
      {id === 0 ? (
        <Modal title="New contact" onClose={() => view(undefined)}>
          <Contact
            data={{ id: 0, email: "", fullName: "" }}
            close={() => view(undefined)}
          />
        </Modal>
      ) : (
        id && <Profile id={id} close={() => view(undefined)} />
      )}
    </>
  );
}
