import React, { useEffect, useState } from "react";
import TransferForm from "../components/TransferForm";

function formatDate(dt) {
  return new Date(dt).toLocaleString();
}

export default function TransactionsPage() {
  const [transactions, setTransactions] = useState([]);
  const [filter, setFilter] = useState({ type: "all", min: "", max: "", date: "" });
  const [page, setPage] = useState(1);
  const [pageSize] = useState(10);

  const fetchTx = async () => {
    const token = localStorage.getItem("jwt");
    const res = await fetch("http://localhost:8080/api/transactions/history", {
      headers: { Authorization: `Bearer ${token}` }
    });
    let txs = await res.json();
    // Filter
    if (filter.type !== "all") {
      txs = txs.filter(tx =>
        (filter.type === "sent" && tx.fromUser.username === localStorage.getItem("username")) ||
        (filter.type === "received" && tx.toUser.username === localStorage.getItem("username"))
      );
    }
    if (filter.min) txs = txs.filter(tx => tx.amount >= parseFloat(filter.min));
    if (filter.max) txs = txs.filter(tx => tx.amount <= parseFloat(filter.max));
    if (filter.date) txs = txs.filter(tx => tx.timestamp.startsWith(filter.date));
    setTransactions(txs);
  };

  useEffect(() => { fetchTx(); }, [filter, fetchTx]);

  // Pagination
  const paged = transactions.slice((page - 1) * pageSize, page * pageSize);
  const totalPages = Math.ceil(transactions.length / pageSize);

  return (
    <div>
      <h2>Transactions</h2>
      <TransferForm onSuccess={fetchTx} />
      <div style={{ margin: '16px 0' }}>
        <label>Type: </label>
        <select value={filter.type} onChange={e => setFilter(f => ({ ...f, type: e.target.value }))}>
          <option value="all">All</option>
          <option value="sent">Sent</option>
          <option value="received">Received</option>
        </select>
        <label style={{ marginLeft: 8 }}>Min: </label>
        <input type="number" value={filter.min} onChange={e => setFilter(f => ({ ...f, min: e.target.value }))} style={{ width: 80 }} />
        <label style={{ marginLeft: 8 }}>Max: </label>
        <input type="number" value={filter.max} onChange={e => setFilter(f => ({ ...f, max: e.target.value }))} style={{ width: 80 }} />
        <label style={{ marginLeft: 8 }}>Date: </label>
        <input type="date" value={filter.date} onChange={e => setFilter(f => ({ ...f, date: e.target.value }))} />
      </div>
      <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: 0, marginTop: 12, background: '#fff', boxShadow: '0 2px 8px #eee', borderRadius: 8, overflow: 'hidden', marginBottom: 16 }}>
        <thead style={{ background: '#f5f5f5' }}>
          <tr>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Date</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>From</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>To</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Amount</th>
            <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Status</th>
          </tr>
        </thead>
        <tbody>
          {paged.map(tx => (
            <tr key={tx.id} style={{ borderBottom: '1px solid #f0f0f0' }}>
              <td style={{ padding: 10 }}>{formatDate(tx.timestamp)}</td>
              <td style={{ padding: 10 }}>{tx.fromUser.username}</td>
              <td style={{ padding: 10 }}>{tx.toUser.username}</td>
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
      <div>
        {Array.from({ length: totalPages }, (_, i) => (
          <button key={i} onClick={() => setPage(i + 1)} disabled={page === i + 1}>{i + 1}</button>
        ))}
      </div>
    </div>
  );
}
