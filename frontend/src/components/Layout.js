
import React, { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import "../App.css";

// Sidebar link style for modern pleasant UI
const sidebarLinkStyle = {
  color: '#fff',
  background: 'rgba(255,255,255,0.08)',
  margin: 0,
  padding: '0.7rem 1.2rem',
  borderRadius: 18,
  textDecoration: 'none',
  fontWeight: 500,
  fontSize: 17,
  display: 'flex',
  alignItems: 'center',
  transition: 'background 0.2s, color 0.2s, box-shadow 0.2s',
  boxShadow: '0 2px 8px rgba(58,141,222,0.08)',
  border: 'none',
  outline: 'none',
};

export const UserContext = React.createContext();

export default function Layout({ children }) {
  const [user, setUser] = useState(null);
  const navigate = useNavigate();

  useEffect(() => {
    const token = localStorage.getItem("jwt");
    if (token) {
      fetch("http://localhost:8080/api/auth/me", {
        headers: { Authorization: `Bearer ${token}` },
      })
        .then((res) => (res.ok ? res.json() : null))
        .then((data) => setUser(data))
        .catch(() => setUser(null));
    } else {
      setUser(null);
    }
  }, []);

  function handleLogout() {
    localStorage.removeItem("jwt");
    setUser(null);
    navigate("/login");
  }

  return (
    <UserContext.Provider value={{ user, setUser }}>
      <div className="layout" style={{ display: 'flex', minHeight: '100vh', background: '#f4f8fb' }}>
        <aside className="sidebar">
          <h2 style={{ fontWeight: 700, fontSize: 22, marginBottom: 32, letterSpacing: 0.5 }}>Secure App</h2>
          <nav style={{ width: '100%', display: 'flex', flexDirection: 'column', gap: 18 }}>
            {!user && <Link to="/register" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>📝</span>Register</Link>}
            {!user && <Link to="/login" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>🔑</span>Login</Link>}
            {user && user.role === "USER" && <Link to="/dashboard" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>🏠</span>Dashboard</Link>}
            {user && user.role === "USER" && <Link to="/transactions" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>💸</span>Transactions</Link>}
            {user && user.role === "USER" && <Link to="/file-manager" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>📁</span>File Manager</Link>}
            {user && user.role === "USER" && <Link to="/upload-file" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>⬆️</span>Upload File</Link>}
            {user && user.role === "USER" && <Link to="/send-file" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>📤</span>Send File</Link>}
            {user && user.role === "USER" && <Link to="/download-requests" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>⬇️</span>Download Requests</Link>}
            {user && user.role === "USER" && <Link to="/my-download-requests" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>📨</span>My Download Requests</Link>}
            {user && (
              <Link to="/profile" title="Profile" style={{
                ...sidebarLinkStyle,
                fontSize: 18,
                marginTop: 18,
                marginBottom: 8,
                textAlign: 'center',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                gap: 10
              }}>
                <span role="img" aria-label="profile" style={{ fontSize: 22 }}>👤</span>
                <span style={{ fontWeight: 600, fontSize: 16 }}>{user.username}</span>
              </Link>
            )}
            {user && user.role === "ADMIN" && (
              <Link to="/admin/dashboard" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>🛠️</span>Admin Dashboard</Link>
            )}
            {user && user.role === "AUDITOR" && (
              <Link to="/audit-logs" style={sidebarLinkStyle}><span style={{ marginRight: 10 }}>🕵️‍♂️</span>Audit Logs</Link>
            )}
            {user && (
              <button onClick={handleLogout} style={{ ...sidebarLinkStyle, background: '#fff', color: '#3a8dde', marginTop: 24, fontWeight: 700, border: 'none', cursor: 'pointer', fontSize: 16 }}>
                Logout
              </button>
            )}
          </nav>
        </aside>
        <div style={{ flex: 1, display: 'flex', flexDirection: 'column' }}>
          <header className="header" style={{ background: 'none', color: '#3a8dde', boxShadow: 'none', padding: '2rem 2rem 0.5rem 2rem', textAlign: 'center' }}>
            <h1 style={{ fontWeight: 700, fontSize: 28, letterSpacing: 0.5 }}>Secure Transaction & File Exchange App</h1>
          </header>
          <main className="main-content">{children}</main>
          <footer className="footer">
            &copy; 2026 Secure Transaction & File Exchange App
          </footer>
        </div>
      </div>
    </UserContext.Provider>
  );
}
