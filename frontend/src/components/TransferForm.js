import React, { useState } from "react";

export default function TransferForm({ onSuccess }) {
  const [toUsername, setToUsername] = useState("");
  const [amount, setAmount] = useState("");
  const [message, setMessage] = useState("");
  const handleSubmit = async (e) => {
    e.preventDefault();
    setMessage("");
    const token = localStorage.getItem("jwt");
    const res = await fetch("http://localhost:8080/api/transactions/transfer", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`
      },
      body: JSON.stringify({ toUsername, amount })
    });
    const text = await res.text();
    setMessage(text);
    if (res.ok && onSuccess) onSuccess();
  };
  return (
    <form onSubmit={handleSubmit}>
      <h3>Transfer Money</h3>
      <input type="text" placeholder="To Username" value={toUsername} onChange={e => setToUsername(e.target.value)} required />
      <input type="number" placeholder="Amount" value={amount} onChange={e => setAmount(e.target.value)} required min="1" step="0.01" />
      <button type="submit">Send</button>
      <div>{message}</div>
    </form>
  );
}
