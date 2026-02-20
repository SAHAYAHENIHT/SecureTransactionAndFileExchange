import React, { useEffect, useState } from "react";

const cardStyle = {
  boxShadow: "0 2px 8px rgba(0,0,0,0.1)",
  borderRadius: "8px",
  padding: "1.5em",
  marginBottom: "2em",
  background: "#fff",
  maxWidth: "700px",
  margin: "1.5em auto"
};
const tableStyle = {
  width: "100%",
  borderCollapse: "collapse",
  marginTop: "0.5em"
};
const thtd = {
  border: "1px solid #ddd",
  padding: "0.5em",
  textAlign: "left"
};
const sectionTitle = {
  margin: "1em 0 0.5em 0",
  color: "#333"
};

export default function AdminDashboard() {
  const [userDetails, setUserDetails] = useState([]);
  const [message, setMessage] = useState("");
  const [filterUsername, setFilterUsername] = useState("");
  const token = localStorage.getItem("jwt");
  const authHeader = token ? { Authorization: `Bearer ${token}` } : {};

  // Admin actions
  const handleUserAction = (id, action) => {
    let url = `http://localhost:8080/api/admin/users/${id}`;
    let method = "POST";
    if (action === "approve") url += "/approve";
    else if (action === "deactivate") url += "/deactivate";
    else if (action === "activate") url += "/activate";
    else if (action === "delete") method = "DELETE";
    fetch(url, { method, headers: authHeader })
      .then(res => {
        if (!res.ok) throw new Error();
        return res.text();
      })
      .then(msg => {
        setMessage(msg);
        // Refresh user list
        fetch("http://localhost:8080/api/admin/users-details", { headers: authHeader })
          .then(res => res.json())
          .then(setUserDetails);
      })
      .catch(() => setMessage("Action failed."));
  };

  useEffect(() => {
    const token = localStorage.getItem("jwt");
    const authHeader = token ? { Authorization: `Bearer ${token}` } : {};
    fetch("http://localhost:8080/api/admin/users-details", { headers: authHeader })
      .then(res => {
        if (!res.ok) throw new Error();
        return res.json();
      })
      .then(setUserDetails)
      .catch(() => setMessage("Failed to load user details."));
  }, []);

  // Filter users by username
  const filteredUsers = filterUsername
    ? userDetails.filter(u => u.username.toLowerCase().includes(filterUsername.toLowerCase()))
    : userDetails;

  return (
    <div style={{background: "#fff", minHeight: "100vh", paddingBottom: "2em"}}>
      <h2 style={{textAlign: "center", marginTop: "1em", color: "#2d3a4b"}}>Admin Dashboard</h2>
      {message && <div style={{color: "red", textAlign: "center"}}>{message}</div>}
      <div style={{textAlign: 'center', margin: '1.5em 0'}}>
        <input
          type="text"
          placeholder="Filter by Username"
          value={filterUsername}
          onChange={e => setFilterUsername(e.target.value)}
          style={{ padding: '0.7em 1em', borderRadius: 8, border: '1px solid #b3c6e0', fontSize: 16, minWidth: 220 }}
        />
      </div>
      <section>
        {filteredUsers.length === 0 ? (
          <div style={{textAlign: "center", marginTop: "2em"}}>No users found.</div>
        ) : filteredUsers.map((u, idx) => (
          <div key={idx} style={cardStyle}>
            <h3 style={{marginBottom: "0.5em", color: "#1a2233"}}>
              <span role="img" aria-label="user">👤</span> {u.username}
              <span style={{fontWeight: 400, fontSize: "0.9em", marginLeft: 10, color: "#888"}}>
                ({u.role})
              </span>
              <span style={{fontWeight: 400, fontSize: "0.9em", marginLeft: 10, color: u.status === "ACTIVE" ? "#2e7d32" : u.status === "PENDING" ? "#ff9800" : "#d32f2f"}}>
                [{u.status}]
              </span>
            </h3>
            <div style={{marginBottom: "0.5em"}}>
              {/* Admin action buttons */}
              {u.status === "PENDING" && (
                <button onClick={() => handleUserAction(u.id, "approve")} style={{marginRight: 8}}>Approve</button>
              )}
              {u.status === "ACTIVE" && (
                <button onClick={() => handleUserAction(u.id, "deactivate")} style={{marginRight: 8}}>Deactivate</button>
              )}
              {u.status === "INACTIVE" && (
                <button onClick={() => handleUserAction(u.id, "activate")} style={{marginRight: 8, background: "#2e7d32", color: "#fff"}}>Activate</button>
              )}
              <button onClick={() => handleUserAction(u.id, "delete")} style={{background: "#d32f2f", color: "#fff"}}>Delete</button>
            </div>
            <div style={{marginBottom: "0.5em"}}>
              <b>Balance:</b> <span style={{color: "#2e7d32"}}>${u.balance}</span>
            </div>
            <div>
              <div style={sectionTitle}>Files</div>
              {u.files && u.files.length > 0 ? (
                <div style={{overflowX: 'auto'}}>
                  <table style={{...tableStyle, maxWidth: '100%'}}>
                  <thead>
                    <tr>
                      <th style={thtd}>Filename</th>
                      <th style={thtd}>Type</th>
                      <th style={thtd}>Size (bytes)</th>
                    </tr>
                  </thead>
                  <tbody>
                    {u.files.map((f, i) => (
                      <tr key={i}>
                        <td style={thtd}>{f.filename}</td>
                        <td style={thtd}>{f.type}</td>
                        <td style={thtd}>{f.size}</td>
                      </tr>
                    ))}
                  </tbody>
                  </table>
                </div>
              ) : <div style={{color: "#888"}}>No files</div>}
            </div>
            <div>
              <div style={sectionTitle}>Transactions</div>
              {u.transactions && u.transactions.length > 0 ? (
                <div style={{overflowX: 'auto'}}>
                  <table style={{...tableStyle, maxWidth: '100%'}}>
                  <thead>
                    <tr>
                      <th style={thtd}>From</th>
                      <th style={thtd}>To</th>
                      <th style={thtd}>Amount</th>
                    </tr>
                  </thead>
                  <tbody>
                    {u.transactions.map((t, j) => (
                      <tr key={j}>
                        <td style={thtd}>{t.from}</td>
                        <td style={thtd}>{t.to}</td>
                        <td style={thtd}>${t.amount}</td>
                      </tr>
                    ))}
                  </tbody>
                  </table>
                </div>
              ) : <div style={{color: "#888"}}>No transactions</div>}
            </div>
            <div>
              <div style={sectionTitle}>File Transfers</div>
              {u.fileTransfers && u.fileTransfers.length > 0 ? (
                <div style={{overflowX: 'auto'}}>
                  <table style={{...tableStyle, maxWidth: '100%'}}>
                  <thead>
                    <tr>
                      <th style={thtd}>Sender</th>
                      <th style={thtd}>Recipient</th>
                      <th style={thtd}>Filename</th>
                      <th style={thtd}>Date</th>
                    </tr>
                  </thead>
                  <tbody>
                    {u.fileTransfers.map((ft, k) => (
                      <tr key={k}>
                        <td style={thtd}>{ft.sender}</td>
                        <td style={thtd}>{ft.recipient}</td>
                        <td style={thtd}>{ft.filename}</td>
                        <td style={thtd}>{ft.transferDate ? new Date(ft.transferDate).toLocaleString() : ''}</td>
                      </tr>
                    ))}
                  </tbody>
                  </table>
                </div>
              ) : <div style={{color: "#888"}}>No file transfers</div>}
            </div>
          </div>
        ))}
      </section>
    </div>
  );
}
