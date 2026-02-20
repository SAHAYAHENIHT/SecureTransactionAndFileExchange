import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import TransferForm from "../components/TransferForm";


export default function UserDashboard() {
  const [balance, setBalance] = useState(0);
  const [transactions, setTransactions] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [userRole, setUserRole] = useState(null);

  const fetchData = async () => {
    const token = localStorage.getItem("jwt");
    // Fetch balance and role
    const resUser = await fetch("http://localhost:8080/api/auth/me", {
      headers: { Authorization: `Bearer ${token}` }
    });
    const user = await resUser.json();
    setBalance(user.balance);
    setUserRole(user.role);
    // Fetch last 5 transactions only for USER role
    if (user.role === "USER") {
      const resTx = await fetch("http://localhost:8080/api/transactions/history", {
        headers: { Authorization: `Bearer ${token}` }
      });
      const txs = await resTx.json();
      setTransactions(txs.slice(0, 5));
    } else {
      setTransactions([]);
    }
  };

  useEffect(() => { fetchData(); }, []);

  if (userRole !== "USER") {
    return <div>Access denied. This page is only for regular users.</div>;
  }

  return (
    <div>
      <h2>Dashboard</h2>
      <div><b>Balance:</b> ${balance.toFixed(2)}</div>
      <h3 style={{ marginTop: 24, marginBottom: 12 }}>Last 5 Transactions</h3>
      <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: 0, background: '#fff', boxShadow: '0 2px 8px #eee', borderRadius: 8, overflow: 'hidden', marginBottom: 16 }}>
        <thead style={{ background: '#f5f5f5' }}>
          <tr>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Date/Time</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>From → To</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Amount</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Status</th>
          </tr>
        </thead>
        <tbody>
          {transactions.map(tx => (
            <tr key={tx.id} style={{ borderBottom: '1px solid #f0f0f0' }}>
              <td style={{ padding: 10 }}>{tx.timestamp ? new Date(tx.timestamp).toLocaleString() : ''}</td>
              <td style={{ padding: 10 }}>{tx.fromUser.username} → {tx.toUser.username}</td>
              <td style={{ padding: 10 }}>${tx.amount}</td>
              <td style={{ padding: 10 }}>
                {tx.status === 'SUCCESS' && <span style={{ background: '#d4edda', color: '#155724', padding: '2px 8px', borderRadius: 8, fontWeight: 500 }}>SUCCESS</span>}
                {tx.status === 'FAILED' && <span style={{ background: '#f8d7da', color: '#721c24', padding: '2px 8px', borderRadius: 8, fontWeight: 500 }}>FAILED</span>}
                {tx.status !== 'SUCCESS' && tx.status !== 'FAILED' && <span>{tx.status}</span>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      <button onClick={() => setShowForm(f => !f)}>Transfer Money</button>
      {showForm && <TransferForm onSuccess={fetchData} />}
      <div style={{ marginTop: 16 }}>
        <Link to="/transactions">View all transactions</Link>
      </div>
    </div>
  );
}
