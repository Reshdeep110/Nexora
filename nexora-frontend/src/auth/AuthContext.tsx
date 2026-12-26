import { createContext, useContext, useEffect, useState } from "react";
import { authApi } from "../api/services";
import { TOKEN_KEY } from "../api/client";
import type { User } from "../types";
type AuthValue = {
  user: User | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (v: {
    fullName: string;
    email: string;
    password: string;
  }) => Promise<void>;
  logout: () => void;
};
const C = createContext<AuthValue | null>(null);
export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(true);
  useEffect(() => {
    if (sessionStorage.getItem(TOKEN_KEY))
      authApi
        .me()
        .then(setUser)
        .catch(() => {
          sessionStorage.removeItem(TOKEN_KEY);
          setUser(null);
        })
        .finally(() => setLoading(false));
    else setLoading(false);
  }, []);
  useEffect(() => {
    if (!user) return;
    const token = sessionStorage.getItem(TOKEN_KEY);
    if (!token) return;
    const exp =
      JSON.parse(
        atob(token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")),
      ).exp * 1000;
    const expire = () => {
      if (Date.now() >= exp) logout();
    };
    const timer = setInterval(expire, 10000);
    window.addEventListener("focus", expire);
    return () => {
      clearInterval(timer);
      window.removeEventListener("focus", expire);
    };
  }, [user]);
  const login = async (email: string, password: string) => {
    const t = await authApi.login({ email, password });
    sessionStorage.setItem(TOKEN_KEY, t.accessToken);
    const me = await authApi.me();
    setUser(me);
  };
  const register = async (v: {
    fullName: string;
    email: string;
    password: string;
  }) => {
    const t = await authApi.register(v);
    sessionStorage.setItem(TOKEN_KEY, t.accessToken);
    setUser(await authApi.me());
  };
  const logout = () => {
    sessionStorage.removeItem(TOKEN_KEY);
    setUser(null);
    location.assign("/login");
  };
  return (
    <C.Provider value={{ user, loading, login, register, logout }}>
      {children}
    </C.Provider>
  );
}
export function useAuth() {
  const v = useContext(C);
  if (!v) throw new Error("useAuth must be used within AuthProvider");
  return v;
}
