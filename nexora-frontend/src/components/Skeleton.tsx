// Adapted from shadcn/ui (New York v4), MIT.

function Skeleton({ className, ...props }: React.ComponentProps<"div">) {
  return (
    <div
      data-slot="skeleton"
      className={["animate-pulse rounded-md bg-slate-100", className].join(" ")}
      {...props}
    />
  );
}

export { Skeleton };
