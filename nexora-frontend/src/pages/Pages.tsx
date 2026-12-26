import { lazy } from "react";
export const Products = lazy(() =>
  import("./Catalog").then((m) => ({ default: m.Products })),
);
export const Categories = lazy(() =>
  import("./Catalog").then((m) => ({ default: m.Categories })),
);
export const Orders = lazy(() =>
  import("./Orders").then((m) => ({ default: m.Orders })),
);
export const Customers = lazy(() =>
  import("./Customers").then((m) => ({ default: m.Customers })),
);
export const Settings = lazy(() =>
  import("./Customers").then((m) => ({ default: m.Settings })),
);
export const Dashboard = lazy(() =>
  import("./Overview").then((m) => ({ default: m.Dashboard })),
);
export const Reports = lazy(() =>
  import("./Overview").then((m) => ({ default: m.Reports })),
);
export const Inventory = lazy(() =>
  import("./Operations").then((m) => ({ default: m.Inventory })),
);
export const Staff = lazy(() =>
  import("./Operations").then((m) => ({ default: m.Staff })),
);
