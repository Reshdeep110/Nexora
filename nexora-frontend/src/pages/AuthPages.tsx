import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { Field, Button } from "../components/ui";
import { errorMessage } from "../api/client";
import { Boxes } from "lucide-react";
export function Login() {
  const { login } = useAuth(),
    go = useNavigate();
  const [email, setEmail] = useState(""),
    [password, setPassword] = useState(""),
    [error, setError] = useState(""),
    [busy, setBusy] = useState(false);
  async function submit(e: React.FormEvent) {
    e.preventDefault();
    setBusy(true);
    setError("");
    try {
      await login(email, password);
      go("/");
    } catch (x) {
      setError(errorMessage(x));
    } finally {
      setBusy(false);
    }
  }
  return (
    <AuthFrame title="Welcome back" subtitle="Sign in to your NEXORA workspace">
      <form onSubmit={submit}>
        <Field
          label="Work email"
          name="email"
          type="email"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <Field
          label="Password"
          name="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        {error && <p className="form-error">{error}</p>}
        <Button type="submit" disabled={busy}>
          {" "}
          {busy ? "Signing in…" : "Sign in"}{" "}
        </Button>
      </form>
      <p className="auth-foot">
        New to NEXORA? <Link to="/register">Create customer account</Link>
      </p>
    </AuthFrame>
  );
}
export function Register() {
  const [busy, setBusy] = useState(false);
  const { register } = useAuth(),
    go = useNavigate();
  const [v, setV] = useState({ fullName: "", email: "", password: "" }),
    [error, setError] = useState("");
  async function submit(e: React.FormEvent) {
    e.preventDefault();
    try {
      setBusy(true);
      await register(v);
      go("/");
    } catch (x) {
      setError(errorMessage(x));
      setBusy(false);
    }
  }
  return (
    <AuthFrame
      title="Create your account"
      subtitle="Register as a NEXORA customer"
    >
      <form onSubmit={submit}>
        <Field
          label="Full name"
          name="fullName"
          value={v.fullName}
          onChange={(e) => setV({ ...v, fullName: e.target.value })}
          required
        />
        <Field
          label="Email"
          name="email"
          type="email"
          value={v.email}
          onChange={(e) => setV({ ...v, email: e.target.value })}
          required
        />
        <Field
          label="Password (minimum 8 characters)"
          name="password"
          type="password"
          value={v.password}
          onChange={(e) => setV({ ...v, password: e.target.value })}
          required
        />
        {error && <p className="form-error">{error}</p>}
        <Button disabled={busy} type="submit">
          Create account
        </Button>
      </form>
      <p className="auth-foot">
        Already registered? <Link to="/login">Sign in</Link>
      </p>
    </AuthFrame>
  );
}
function AuthFrame({
  children,
  title,
  subtitle,
}: {
  children: React.ReactNode;
  title: string;
  subtitle: string;
}) {
  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="brand auth-brand">
          <div className="brand-mark">
            <Boxes />
          </div>
          <div>
            <b>NEXORA</b>
            <small>BUSINESS OPERATIONS</small>
          </div>
        </div>
        <h1>{title}</h1>
        <p>{subtitle}</p>
        {children}
        <small className="security-note">
          Secure access · JWT authentication
        </small>
      </div>
      <div className="auth-side">
        <div className="side-content">
          <span>OPERATIONS, IN SYNC.</span>
          <h2>Clarity for every moving part of your business.</h2>
          <p>
            Manage products, inventory and orders from one connected workspace.
          </p>
        </div>
      </div>
    </div>
  );
}
