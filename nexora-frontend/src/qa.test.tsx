// @vitest-environment jsdom
import { test, expect, afterEach } from "vitest";
import { cleanup, render, screen, fireEvent } from "@testing-library/react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { MemoryRouter } from "react-router-dom";
import App from "./App";
import { schema } from "./pages/Catalog";
import { Pager, Table } from "./components/Data";
import { Loading, ErrorState } from "./components/ui";
afterEach(cleanup);
test("signed out order URL redirects to login", async () => {
  render(
    <MemoryRouter initialEntries={["/orders"]}>
      <QueryClientProvider client={new QueryClient()}>
        <App />
      </QueryClientProvider>
    </MemoryRouter>,
  );
  expect(await screen.findByText("Welcome back")).toBeTruthy();
  fireEvent.click(screen.getByText("Create customer account"));
  expect(await screen.findByText("Create your account")).toBeTruthy();
});
test("catalogue rejects invalid money and empty names", () => {
  const product = {
    name: "Cable",
    sku: "CAB",
    categoryId: 1,
    unitPrice: 12.95,
  };
  expect(schema.safeParse(product).success).toBe(true);
  for (const patch of [
    { name: "  " },
    { unitPrice: 0 },
    { unitPrice: 1.234 },
    { sku: "" },
  ])
    expect(schema.safeParse({ ...product, ...patch }).success).toBe(false);
});
test("empty, error and loading states are distinct", () => {
  const v = render(<Loading />);
  expect(screen.getByRole("status")).toBeTruthy();
  v.rerender(<Table headers={["SKU"]}>{[]}</Table>);
  expect(screen.getByText("No records found")).toBeTruthy();
  v.rerender(<ErrorState message="Access denied" />);
  expect(screen.getByText("Access denied")).toBeTruthy();
});
test("pagination respects first and last page", () => {
  let n = 0;
  const v = render(<Pager page={0} set={(x) => (n = x)} total={2} />);
  fireEvent.click(screen.getByText("Previous"));
  expect(n).toBe(0);
  fireEvent.click(screen.getByText("Next"));
  expect(n).toBe(1);
  v.rerender(<Pager page={1} set={(x) => (n = x)} total={2} />);
  fireEvent.click(screen.getByText("Next"));
  expect(n).toBe(1);
});
