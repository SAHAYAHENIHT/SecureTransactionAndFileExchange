import React, { useEffect, useState, useContext } from 'react';
import { UserContext } from './Layout';

function MyDownloadRequests() {
  const { user } = useContext(UserContext);
  const [requests, setRequests] = useState([]);
  const [msg, setMsg] = useState('');

  // Fetch all download requests for the current user (as recipient)
  const fetchRequests = async () => {
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch('http://localhost:8080/api/download-requests/my', {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (res.ok) {
        setRequests(await res.json());
      } else {
        setRequests([]);
        setMsg('Failed to fetch requests');
      }
    } catch {
      setRequests([]);
      setMsg('Failed to fetch requests');
    }
  };

  useEffect(() => { if (user) fetchRequests(); }, [user]);

  // Download file using token
  const handleDownloadWithToken = async (token, filename) => {
    try {
      const res = await fetch(`http://localhost:8080/api/tokens/download?token=${encodeURIComponent(token)}`);
      if (!res.ok) throw new Error('Download failed');
      const blob = await res.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch {
      setMsg('Download failed or token expired');
    }
  };

  return (
    <div>
      <h3 style={{ marginBottom: 16 }}>My Download Requests</h3>
      {msg && <div style={{ color: 'red', marginBottom: 8 }}>{msg}</div>}
      <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: 8, background: '#fff', boxShadow: '0 2px 8px #eee', borderRadius: 8, overflow: 'hidden' }}>
        <thead style={{ background: '#f5f5f5' }}>
          <tr>
            <th style={{ padding: 8, borderBottom: '2px solid #eee', textAlign: 'left' }}>Filename</th>
            <th style={{ padding: 8, borderBottom: '2px solid #eee', textAlign: 'left' }}>Owner</th>
            <th style={{ padding: 8, borderBottom: '2px solid #eee', textAlign: 'left' }}>Status</th>
          </tr>
        </thead>
        <tbody>
          {requests.map(req => (
            <tr key={req.id} style={{ borderBottom: '1px solid #f0f0f0' }}>
              <td style={{ padding: 8 }}>{req.originalFilename || req.filename}</td>
              <td style={{ padding: 8 }}>{req.owner}</td>
              <td style={{ padding: 8 }}>
                {req.status === 'APPROVED' && <span style={{ background: '#d4edda', color: '#155724', padding: '2px 8px', borderRadius: 8, fontWeight: 500 }}>APPROVED</span>}
                {req.status === 'PENDING' && <span style={{ background: '#fff3cd', color: '#856404', padding: '2px 8px', borderRadius: 8, fontWeight: 500 }}>PENDING</span>}
                {req.status === 'REJECTED' && <span style={{ background: '#f8d7da', color: '#721c24', padding: '2px 8px', borderRadius: 8, fontWeight: 500 }}>REJECTED</span>}
              </td>
              <td style={{ padding: 8, fontSize: 12 }}>
              </td>
              <td style={{ padding: 8 }}>
                {req.status === 'APPROVED' && req.token && (
                  <button style={{ background: '#007bff', color: '#fff', border: 'none', borderRadius: 4, padding: '4px 12px', cursor: 'pointer' }} onClick={() => handleDownloadWithToken(req.token, req.originalFilename || req.filename)}>Download</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default MyDownloadRequests;
