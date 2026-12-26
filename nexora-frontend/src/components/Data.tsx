import { useState, type ReactNode } from "react";
import {
  useMutation,
  useQueryClient,
  type UseQueryResult,
} from "@tanstack/react-query";
import { errorMessage } from "../api/client";
import { Empty, Loading, ErrorState, Button } from "./ui";
import { format } from "date-fns";
export const money = (n: number) =>
  n.toLocaleString("en-IN", {
    style: "currency",
    currency: import.meta.env.VITE_CURRENCY || "INR",
  });
export const date = (d: string) => format(new Date(d), "dd MMM yyyy, HH:mm");
export function Result<T>({
  q,
  children,
}: {
  q: UseQueryResult<T>;
  children: (data: T) => ReactNode;
}) {
  if (q.isError)
    return (
      <>
        <ErrorState message={errorMessage(q.error)} />
        <Button onClick={() => q.refetch()}>Retry</Button>
      </>
    );
  if (!q.isSuccess) return <Loading />;
  return <>{children(q.data)}</>;
}
export function Table({
  headers,
  children,
}: {
  headers: string[];
  children: ReactNode;
}) {
  if (Array.isArray(children) && !children.length) return <Empty />;
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr>
            {headers.map((x) => (
              <th key={x}>{x}</th>
            ))}
          </tr>
        </thead>
        <tbody>{children}</tbody>
      </table>
    </div>
  );
}
export function Pager({
  page,
  set,
  total,
}: {
  page: number;
  set: (n: number) => void;
  total: number;
}) {
  if (total <= 1 && !page) return null;
  return (
    <div className="pager">
      <Button
        variant="secondary"
        disabled={!page}
        onClick={() => set(page - 1)}
      >
        Previous
      </Button>{" "}
      Page {page + 1} of {total}{" "}
      <Button
        variant="secondary"
        disabled={page + 1 >= total}
        onClick={() => set(page + 1)}
      >
        Next
      </Button>
    </div>
  );
}
export function useSave<T>(
  fn: () => Promise<T>,
  after: (value: T) => void,
  msg = "Changes saved",
) {
  const qc = useQueryClient(),
    [note, setNote] = useState("");
  const m = useMutation({
    mutationFn: fn,
    onMutate: () => setNote(""),
    onSuccess: (v) => {
      qc.invalidateQueries();
      after(v);
      setNote(msg);
    },
  });
  return {
    save: () => m.mutate(),
    busy: m.isPending,
    reset: () => {
      setNote("");
      m.reset();
    },
    error: m.error && (
      <p role="alert" className="form-error">
        {errorMessage(m.error)}
      </p>
    ),
    notice: note && (
      <p role="status" className="success-text">
        {note}
      </p>
    ),
  };
}
