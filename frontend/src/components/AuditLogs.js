import React, { useEffect, useState, useMemo } from 'react';
import axios from 'axios';

const AuditLogs = () => {
  const [loginLogs, setLoginLogs] = useState([]);
  const [adminLogs, setAdminLogs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Filters
  const [searchText, setSearchText] = useState('');
  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');

  useEffect(() => {
    const fetchLogs = async () => {
      setLoading(true);
      setError(null);
      try {
        const token = localStorage.getItem('jwt');
        const headers = { Authorization: `Bearer ${token}` };
        const backendUrl = 'http://localhost:8080';

        const [loginRes, adminRes] = await Promise.all([
          axios.get(`${backendUrl}/api/audit/logins`, { headers }),
          axios.get(`${backendUrl}/api/audit/admin-actions`, { headers })
        ]);

        setLoginLogs(loginRes.data || []);
        setAdminLogs(adminRes.data || []);
      } catch (err) {
        setError('Failed to fetch audit logs.');
      } finally {
        setLoading(false);
      }
    };

    fetchLogs();
  }, []);

  // Filter Logic
  const filterLogs = (logs) => {
    return logs.filter((log) => {
      const matchesSearch =
        log.performedBy?.toLowerCase().includes(searchText.toLowerCase()) ||
        log.details?.toLowerCase().includes(searchText.toLowerCase());

      const logDate = new Date(log.timestamp);
      const from = fromDate ? new Date(fromDate) : null;
      const to = toDate ? new Date(toDate + 'T23:59:59') : null;

      const matchesFrom = from ? logDate >= from : true;
      const matchesTo = to ? logDate <= to : true;

      return matchesSearch && matchesFrom && matchesTo;
    });
  };

  const filteredLoginLogs = useMemo(() => filterLogs(loginLogs), [loginLogs, searchText, fromDate, toDate]);
  const filteredAdminLogs = useMemo(() => filterLogs(adminLogs), [adminLogs, searchText, fromDate, toDate]);

  if (loading) return <div>Loading audit logs...</div>;
  if (error) return <div style={{ color: 'red' }}>{error}</div>;

  return (
    <div style={{ padding: '2rem' }}>
      <h2>Audit Logs</h2>

      {/* Filter Section */}
      <div style={{ marginBottom: '2rem', display: 'flex', gap: '1rem', flexWrap: 'wrap' }}>
        <input
          type="text"
          placeholder="Search user or details..."
          value={searchText}
          onChange={(e) => setSearchText(e.target.value)}
          style={{ padding: '8px', minWidth: '220px' }}
        />

        <div>
          <label>From: </label>
          <input
            type="date"
            value={fromDate}
            onChange={(e) => setFromDate(e.target.value)}
          />
        </div>

        <div>
          <label>To: </label>
          <input
            type="date"
            value={toDate}
            onChange={(e) => setToDate(e.target.value)}
          />
        </div>

        <button
          onClick={() => {
            setSearchText('');
            setFromDate('');
            setToDate('');
          }}
          style={{ padding: '8px 16px', cursor: 'pointer' }}
        >
          Clear Filters
        </button>
      </div>

      {/* Login Logs */}
      <h3>User Login Logs</h3>
      <table border="1" cellPadding="6" style={{ marginBottom: '2rem', width: '100%' }}>
        <thead>
          <tr>
            <th>Timestamp</th>
            <th>User</th>
            <th>Details</th>
          </tr>
        </thead>
        <tbody>
          {filteredLoginLogs.map((log) => (
            <tr key={log.id}>
              <td>{log.timestamp}</td>
              <td>{log.performedBy}</td>
              <td>{log.details}</td>
            </tr>
          ))}
        </tbody>
      </table>

      {/* Admin Logs */}
      <h3>Admin Action Logs</h3>
      <table border="1" cellPadding="6" style={{ width: '100%' }}>
        <thead>
          <tr>
            <th>Timestamp</th>
            <th>Admin</th>
            <th>Details</th>
          </tr>
        </thead>
        <tbody>
          {filteredAdminLogs.map((log) => (
            <tr key={log.id}>
              <td>{log.timestamp}</td>
              <td>{log.performedBy}</td>
              <td>{log.details}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default AuditLogs;