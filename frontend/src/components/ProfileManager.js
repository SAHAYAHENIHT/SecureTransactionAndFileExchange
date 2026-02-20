import React, { useState } from "react";

export default function ProfileManager({ onProfileUpdate }) {
  const [newUsername, setNewUsername] = useState("");
  const [oldPassword, setOldPassword] = useState("");
  const [newPassword, setNewPassword] = useState("");
  const [message, setMessage] = useState("");

  const token = localStorage.getItem("jwt");

  const handleUsernameUpdate = async (e) => {
    e.preventDefault();
    setMessage("");
    const res = await fetch("http://localhost:8080/api/auth/update-username", {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ newUsername }),
    });
    const text = await res.text();
    setMessage(text);
    if (res.ok && onProfileUpdate) onProfileUpdate();
  };

  const handlePasswordUpdate = async (e) => {
    e.preventDefault();
    setMessage("");
    const res = await fetch("http://localhost:8080/api/auth/update-password", {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
      body: JSON.stringify({ oldPassword, newPassword }),
    });
    const text = await res.text();
    setMessage(text);
    if (res.ok && onProfileUpdate) onProfileUpdate();
  };

  return (
    <div style={{ marginTop: 32, background: "#f9f9f9", padding: 24, borderRadius: 8, maxWidth: 400 }}>
      <h3>Profile Management</h3>
      <form onSubmit={handleUsernameUpdate} style={{ marginBottom: 16 }}>
        <label>New Username:</label>
        <input
          type="text"
          value={newUsername}
          onChange={e => setNewUsername(e.target.value)}
          style={{ marginLeft: 8 }}
        />
        <button type="submit" style={{ marginLeft: 8 }}>Update Username</button>
      </form>
      <form onSubmit={handlePasswordUpdate}>
        <label>Old Password:</label>
        <input
          type="password"
          value={oldPassword}
          onChange={e => setOldPassword(e.target.value)}
          style={{ marginLeft: 8 }}
        />
        <br />
        <label>New Password:</label>
        <input
          type="password"
          value={newPassword}
          onChange={e => setNewPassword(e.target.value)}
          style={{ marginLeft: 8 }}
        />
        <button type="submit" style={{ marginLeft: 8 }}>Update Password</button>
      </form>
      {message && <div style={{ marginTop: 12, color: message.includes("success") ? "green" : "red" }}>{message}</div>}
    </div>
  );
}
