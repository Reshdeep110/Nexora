import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useSearchParams } from "react-router-dom";
import { productApi, categoryApi } from "../api/services";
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
import type { Product, Category, ProductInput } from "../types";
export const schema = z.object({
  sku: z.string().trim().min(1).max(60),
  name: z.string().trim().min(1).max(150),
  description: z.string().max(2000).optional(),
  categoryId: z.number().int().positive(),
  unitPrice: z.number().positive().max(9999999999.99).multipleOf(0.01),
});
const useCategories = () =>
  useQuery({ queryKey: ["categories"], queryFn: categoryApi.list });
export function Products() {
  const { user } = useAuth(),
    staff = user?.role !== "CUSTOMER";
  const [params] = useSearchParams();
  const [search, set] = useState(params.get("q") || ""),
    [categoryId, category] = useState<number>(),
    [active, toggle] = useState(true),
    [sort, sortBy] = useState("name,asc"),
    [page, go] = useState(0);
  const [detail, view] = useState<Product>(),
    [edit, open] = useState<Product | null>(),
    [removed, remove] = useState<Product>();
  const cats = useCategories();
  const q = useQuery({
    queryKey: ["products", search, categoryId, active, sort, page],
    queryFn: () =>
      productApi.list({ search, categoryId, active, sort, page, size: 12 }),
  });
  const form = useForm<ProductInput>({ resolver: zodResolver(schema) });
  const m = useSave(
    () =>
      edit
        ? productApi.update(edit.id, schema.parse(form.getValues()))
        : productApi.create(schema.parse(form.getValues())),
    () => open(undefined),
  );
  const del = useSave(
    () => productApi.deactivate(removed!.id),
    () => {
      remove(undefined);
      go(0);
    },
    "Product deactivated",
  );
  function start(p: Product | null) {
    m.reset();
    del.reset();
    form.reset({
      name: p?.name || "",
      description: p?.description || "",
      sku: p?.sku || "",
      unitPrice: p?.unitPrice,
      categoryId: p?.categoryId,
    });
    open(p);
  }
  return (
    <>
      <PageTitle
        title="Products"
        description="Search the catalogue by product name or SKU."
        action={
          staff && <Button onClick={() => start(null)}>+ Add product</Button>
        }
      />
      {m.notice}
      {del.notice}
      <Panel>
        <div className="toolbar">
          <SearchBox
            value={search}
            onChange={(v) => {
              set(v);
              go(0);
            }}
            placeholder="Search products"
          />
          <select
            aria-label="Category filter"
            value={categoryId || ""}
            onChange={(e) => {
              category(Number(e.target.value) || undefined);
              go(0);
            }}
          >
            <option value="">All categories</option>
            {cats.data?.map((c) => (
              <option value={c.id} key={c.id}>
                {c.name}
              </option>
            ))}
          </select>
          <select
            aria-label="Sort products"
            value={sort}
            onChange={(e) => {
              sortBy(e.target.value);
              go(0);
            }}
          >
            <option value="name,asc">Name A–Z</option>
            <option value="unitPrice,asc">Lowest price</option>
            <option value="unitPrice,desc">Highest price</option>
            <option value="id,desc">Newest</option>
          </select>
          {staff && (
            <select
              aria-label="Product visibility"
              onChange={() => {
                toggle(!active);
                go(0);
              }}
            >
              <option>Active</option>
              <option>Inactive</option>
            </select>
          )}
        </div>
        <Result q={q}>
          {(d) => (
            <>
              <Table
                headers={[
                  "Product",
                  "SKU",
                  "Category",
                  "Unit price",
                  "Status",
                  "Actions",
                ]}
              >
                {d.content.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <button className="text-link" onClick={() => view(p)}>
                        {p.name}
                      </button>
                    </td>
                    <td className="mono">{p.sku}</td>
                    <td>{p.category}</td>
                    <td>{money(p.unitPrice)}</td>
                    <td>
                      <Status value={p.active ? "ACTIVE" : "INACTIVE"} />
                    </td>
                    <td>
                      <div className="actions">
                        {staff ? (
                          <>
                            <button
                              className="table-action"
                              onClick={() => start(p)}
                            >
                              Edit
                            </button>
                            {user?.role === "ADMIN" && p.active && (
                              <button
                                className="table-action danger-text"
                                onClick={() => {
                                  del.reset();
                                  remove(p);
                                }}
                              >
                                Deactivate
                              </button>
                            )}
                          </>
                        ) : (
                          <Link
                            className="text-link"
                            to={"/orders?product=" + p.id}
                          >
                            Order
                          </Link>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </Table>
              <Pager total={d.totalPages} page={page} set={go} />
            </>
          )}
        </Result>
      </Panel>
      {detail && (
        <Modal title={detail.name} onClose={() => view(undefined)}>
          <p>
            {detail.sku} · {detail.category} · {money(detail.unitPrice)}
          </p>
          <p>{detail.description}</p>
          <p className="hint">
            Product #{detail.id} · Updated {date(detail.updatedAt!)}
          </p>
        </Modal>
      )}
      {removed && (
        <Modal title="Deactivate product?" onClose={() => remove(undefined)}>
          <p>
            {removed.name} will disappear from the active catalogue. Existing
            orders will remain.
          </p>
          {del.error}
          <Button variant="danger" disabled={del.busy} onClick={del.save}>
            Confirm deactivation
          </Button>
        </Modal>
      )}
      {edit !== undefined && (
        <Modal
          title={edit ? "Edit product" : "New product"}
          onClose={() => open(undefined)}
        >
          <form onSubmit={form.handleSubmit(() => m.save())}>
            <label className="field">
              Product name
              <input {...form.register("name")} />
            </label>
            <label className="field">
              SKU
              <input {...form.register("sku")} />
            </label>
            <label className="field">
              Category
              <select {...form.register("categoryId", { valueAsNumber: true })}>
                <option value="">Select category</option>
                {cats.data?.map((c) => (
                  <option value={c.id} key={c.id}>
                    {c.name}
                  </option>
                ))}
              </select>
            </label>
            {cats.isError && <p>Unable to load categories.</p>}
            {cats.data?.length === 0 && (
              <Link className="text-link" to="/categories">
                Create a category first
              </Link>
            )}
            <label className="field">
              Unit price
              <input
                type="number"
                step=".01"
                {...form.register("unitPrice", { valueAsNumber: true })}
              />
            </label>
            <label className="field">
              Description
              <textarea {...form.register("description")} />
            </label>
            {Object.keys(form.formState.errors).map((k) => (
              <p role="alert" key={k} className="form-error">
                Check {k} ·{" "}
                {form.formState.errors[k as keyof ProductInput]?.message}
              </p>
            ))}
            {m.error}
            <Button type="submit" disabled={m.busy}>
              Save product
            </Button>
          </form>
        </Modal>
      )}
    </>
  );
}
export function Categories() {
  const q = useCategories(),
    [c, set] = useState<Category>();
  const m = useSave(
    () =>
      c!.id
        ? categoryApi.update(c!.id, {
            name: c!.name,
            description: c!.description,
          })
        : categoryApi.create({ name: c!.name, description: c!.description }),
    () => set(undefined),
  );
  return (
    <>
      <PageTitle
        title="Categories"
        description="Organize products into groups."
        action={
          <Button
            onClick={() => {
              m.reset();
              set({ id: 0, name: "" });
            }}
          >
            + Add category
          </Button>
        }
      />
      {m.notice}
      <Panel>
        <Result q={q}>
          {(rows) => (
            <Table headers={["Name", "Description", "Action"]}>
              {rows.map((r) => (
                <tr key={r.id}>
                  <td>{r.name}</td>
                  <td>{r.description}</td>
                  <td>
                    <button
                      className="table-action"
                      onClick={() => {
                        m.reset();
                        set(r);
                      }}
                    >
                      Edit
                    </button>
                  </td>
                </tr>
              ))}
            </Table>
          )}
        </Result>
      </Panel>
      {c && (
        <Modal title="Category" onClose={() => set(undefined)}>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              m.save();
            }}
          >
            <label className="field">
              Name
              <input
                required
                maxLength={100}
                value={c.name}
                onChange={(e) => set({ ...c, name: e.target.value })}
              />
            </label>
            <label className="field">
              Description
              <textarea
                maxLength={500}
                value={c.description || ""}
                onChange={(e) => set({ ...c, description: e.target.value })}
              />
            </label>
            {m.error}
            <Button type="submit" disabled={m.busy || !c.name.trim()}>
              Save category
            </Button>
          </form>
        </Modal>
      )}
    </>
  );
}
