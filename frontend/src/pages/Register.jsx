import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { errorMessage } from "../services/api";

export default function Register() {
  const [form, setForm] = useState({
    name: "",
    email: "",
    password: "",
    phone: "",
  });
  const [error, setError] = useState("");
  const [success, setSuccess] = useState("");
  const [busy, setBusy] = useState(false);
  const { register } = useAuth();
  const navigate = useNavigate();
  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

const submit = async e => {
  e.preventDefault()
  setError('')
  setSuccess('')
  setBusy(true)

  try {
    const parts = form.name.trim().split(/\s+/)

    const registerData = {
      firstName: parts[0],
      lastName: parts.slice(1).join(' '),
      email: form.email,
      phone: form.phone,
      password: form.password
    }

    await register(registerData)

    setSuccess('Registration successful. You can now login.')

    setTimeout(() => navigate('/login'), 900)

  } catch (err) {
    setError(errorMessage(err))
  } finally {
    setBusy(false)
  }
}

  return (
    <main className="auth-wrap">
      <form className="auth-card" onSubmit={submit}>
        <h2 className="fw-bold text-center mb-4">Create Account</h2>
        {error && <div className="alert alert-danger">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}
        <label className="form-label">Full name</label>
        <input
          className="form-control mb-3"
          name="name"
          required
          value={form.name}
          onChange={change}
        />
        <label className="form-label">Email</label>
        <input
          className="form-control mb-3"
          name="email"
          type="email"
          required
          value={form.email}
          onChange={change}
        />
        <label className="form-label">Phone</label>
        <input
          className="form-control mb-3"
          name="phone"
          value={form.phone}
          onChange={change}
        />
        <label className="form-label">Password</label>
        <input
          className="form-control mb-4"
          name="password"
          type="password"
          minLength="8"
          required
          value={form.password}
          onChange={change}
        />
        <button className="btn btn-primary w-100" disabled={busy}>
          {busy ? "Creating..." : "Register"}
        </button>
        <p className="text-center mt-3 mb-0">
          Already registered? <Link to="/login">Login</Link>
        </p>
      </form>
    </main>
  );
}
