import React, { useEffect, useState, useContext } from 'react';
import { UserContext } from './Layout';

function DownloadRequests() {
  const { user } = useContext(UserContext);
  const [requests, setRequests] = useState([]);
  const [msg, setMsg] = useState('');

  const fetchRequests = async () => {
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch('http://localhost:8080/api/download-requests/pending', {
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

  const handleRespond = async (requestId, approve) => {
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch('http://localhost:8080/api/files/respond-download-request', {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded', Authorization: `Bearer ${token}` },
        body: `requestId=${requestId}&approve=${approve}`
      });
      const data = await res.json();
      setMsg(data.message || (approve ? 'Approved' : 'Rejected'));
      fetchRequests();
    } catch {
      setMsg('Failed to respond');
    }
  };

  return (
    <div>
      <h3>Pending Download Requests</h3>
      {msg && <div>{msg}</div>}
      <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: 8 }}>
        <thead>
          <tr>
            <th>Filename</th>
            <th>Requester</th>
            <th>Requested At</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {requests.map(req => (
            <tr key={req.id}>
              <td>{req.originalFilename || req.filename}</td>
              <td>{req.requester}</td>
              <td>{req.requestDate ? new Date(req.requestDate).toLocaleString() : ''}</td>
              <td>
                <button onClick={() => handleRespond(req.id, true)}>Approve</button>
                <button onClick={() => handleRespond(req.id, false)} style={{ marginLeft: 8 }}>Reject</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default DownloadRequests;
